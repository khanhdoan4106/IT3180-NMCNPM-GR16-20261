package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.model.YeuCauThemHo;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Sửa đợt tạm trú, tạm vắng trên MySQL thật (US-031, AC-094..AC-097). */
class SuaTamTruTamVangIT {

    private static final LocalDate TU = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEN = LocalDate.of(2026, 12, 10);

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final TamTruTamVangDaoJdbc dao = new TamTruTamVangDaoJdbc(nguon);
    private NguoiDung quanTri;
    private int nkId;
    private int dotId;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo("A-101",
                LoaiCanHo.CAN_HO, 1, new BigDecimal("70"), null, TU,
                "Chu Ho", LocalDate.of(1980, 1, 1), "NAM", "001080000001"),
                quanTri);
        nkId = dem("SELECT id FROM nhan_khau");
        dotId = dao.themKhaiBao(dot("G1", TU, DEN), quanTri);
    }

    private YeuCauKhaiBao dot(String soGiay, LocalDate tu, LocalDate den) {
        return new YeuCauKhaiBao(nkId, "TAM_VANG", soGiay, tu, den,
                "Công tác", "Huế");
    }

    @Test
    void ac094_ac097_suaDotThiLichSuVaBaoCaoDungNgayMoi()
            throws SQLException {
        int soDongLichSu = dem("SELECT COUNT(*) FROM bien_dong_nhan_khau");
        LocalDate tuMoi = TU.plusDays(20);

        assertTrue(dao.suaKhaiBao(dotId, dot("G2", tuMoi,
                tuMoi.plusDays(5)), quanTri));

        assertEquals(soDongLichSu,
                dem("SELECT COUNT(*) FROM bien_dong_nhan_khau"));
        assertEquals(1, dem("SELECT COUNT(*) FROM bien_dong_nhan_khau "
                + "WHERE loai = 'TAM_VANG' AND ngay = '2026-12-21' "
                + "AND ghi_chu = 'Từ 21/12/2026 đến 26/12/2026'"));
        BaoCaoNhanKhauDaoJdbc baoCao = new BaoCaoNhanKhauDaoJdbc(nguon);
        assertEquals(1, baoCao.layDanhSachTamVang(tuMoi).size());
        assertEquals(0, baoCao.layDanhSachTamVang(TU).size());
        NhatKy nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals(ThaoTac.SUA_TAM_TRU_TAM_VANG, nk.thaoTac());
        assertEquals("Nhân khẩu Chu Ho (hộ A-101)", nk.doiTuong());
        assertEquals("Từ ngày: 01/12/2026 → 21/12/2026; "
                + "Đến ngày: 10/12/2026 → 26/12/2026; Số giấy: G1 → G2",
                nk.noiDung());

        int nhatKy = dem("SELECT COUNT(*) FROM nhat_ky");
        assertFalse(dao.suaKhaiBao(dotId, dot("G2", tuMoi,
                tuMoi.plusDays(5)), quanTri));
        assertEquals(nhatKy, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void ac095_chongDotKhacHoacTrungSoGiayBiTuChoi() throws SQLException {
        dao.themKhaiBao(dot("G9", DEN.plusDays(5), DEN.plusDays(9)),
                quanTri);

        String chong = assertThrows(IllegalArgumentException.class,
                () -> dao.suaKhaiBao(dotId, dot("G1", TU, DEN.plusDays(5)),
                        quanTri)).getMessage();
        assertEquals(TamTruTamVangDao.LOI_CHONG_NGAY, chong);
        String trung = assertThrows(IllegalArgumentException.class,
                () -> dao.suaKhaiBao(dotId, dot("G9", TU, DEN), quanTri))
                .getMessage();
        assertEquals("Số giấy G9 đã dùng cho một đợt khác.", trung);
        // Sửa trong phạm vi của chính đợt thì không tính là chồng.
        assertTrue(dao.suaKhaiBao(dotId, dot("G1", TU.plusDays(1), DEN),
                quanTri));
    }

    @Test
    void ac095_khongDoiSangTamTruChoNguoiThuongTru() {
        YeuCauKhaiBao sai = new YeuCauKhaiBao(nkId, "TAM_TRU", "G1", TU, DEN,
                "Công tác", null);

        assertEquals(TamTruTamVangDao.LOI_THUONG_TRU, assertThrows(
                IllegalArgumentException.class,
                () -> dao.suaKhaiBao(dotId, sai, quanTri)).getMessage());
    }

    @Test
    void ac096_nguoiCuaDotKhongDoi() throws SQLException {
        assertTrue(dao.suaKhaiBao(dotId, new YeuCauKhaiBao(nkId + 100,
                "TAM_VANG", "G1", TU, DEN, "Lý do khác", "Huế"), quanTri));

        assertEquals(nkId,
                dem("SELECT nhan_khau_id FROM tam_tru_tam_vang"));
    }

    @Test
    void nguoiDaChuyenDiThiKhongSuaDuoc() throws SQLException {
        chay("UPDATE nhan_khau SET trang_thai = 'DA_CHUYEN_DI'");

        assertThrows(IllegalArgumentException.class,
                () -> dao.suaKhaiBao(dotId, dot("G2", TU, DEN), quanTri));
    }

    @Test
    void ac097_ghiNhatKyLoiThiRollbackCaLichSu() throws SQLException {
        NhatKyDao nhatKyLoi = new NhatKyDao() {
            @Override
            public void ghi(Connection ketNoi, int taiKhoanId,
                    ThaoTac thaoTac, String doiTuong, String noiDung)
                    throws SQLException {
                throw new SQLException("Lỗi giả lập khi ghi nhật ký.");
            }

            @Override
            public List<NhatKy> danhSachMoiNhat(int gioiHan) {
                return List.of();
            }
        };

        assertThrows(LoiCsdl.class,
                () -> new TamTruTamVangDaoJdbc(nguon, nhatKyLoi).suaKhaiBao(
                        dotId, dot("G2", TU.plusDays(2), DEN), quanTri));

        assertEquals(1, dem("SELECT COUNT(*) FROM tam_tru_tam_vang "
                + "WHERE tu_ngay = '2026-12-01' AND so_giay = 'G1'"));
        assertEquals(1, dem("SELECT COUNT(*) FROM bien_dong_nhan_khau "
                + "WHERE loai = 'TAM_VANG' AND ngay = '2026-12-01'"));
    }

    private void chay(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate(sql);
        }
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement();
                ResultSet kq = lenh.executeQuery(sql)) {
            return kq.next() ? kq.getInt(1) : 0;
        }
    }
}
