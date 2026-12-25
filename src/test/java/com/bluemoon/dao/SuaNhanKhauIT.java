package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.LyLichBoSung;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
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

/** Sửa thông tin nhân khẩu trên MySQL thật (US-029, AC-084..AC-088). */
class SuaNhanKhauIT {

    private static final LocalDate SINH = LocalDate.of(2000, 1, 1);
    private static final LyLichBoSung LY_LICH = new LyLichBoSung("Tí",
            "Nam Định", "Thái Bình", "Nhà máy A", LocalDate.of(2020, 5, 6),
            "Cục CS QLHC", "Ghi chú thử");

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final NhanKhauDaoJdbc dao = new NhanKhauDaoJdbc(nguon);
    private NguoiDung quanTri;
    private int hoId;
    private int conId;
    private int chuHoId;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        hoId = new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo(
                "A-101", LoaiCanHo.CAN_HO, 1, new BigDecimal("70"), null,
                LocalDate.of(2026, 11, 1), "Chu Ho",
                LocalDate.of(1980, 1, 1), "NAM", "001080000001"), quanTri);
        conId = dao.themNhanKhau(yeuCau("Con", "CON", "001200000002",
                LyLichBoSung.TRONG), quanTri);
        chuHoId = dem("SELECT id FROM nhan_khau WHERE quan_he = 'CHU_HO'");
    }

    private YeuCauThemNhanKhau yeuCau(String ten, String quanHe, String cccd,
            LyLichBoSung lyLich) {
        return new YeuCauThemNhanKhau(hoId, ten, SINH, "NAM", quanHe, cccd,
                null, null, null, LoaiCuTru.THUONG_TRU, null, null, null,
                lyLich);
    }

    @Test
    void ac084_ac088_luuDuBayTruongVaGhiMotDongNhatKy()
            throws SQLException {
        int bienDong = dem("SELECT COUNT(*) FROM bien_dong_nhan_khau");
        int nhatKy = dem("SELECT COUNT(*) FROM nhat_ky");

        assertTrue(dao.suaNhanKhau(conId, yeuCau("Con Sửa", "KHAC",
                "001200000002", LY_LICH), quanTri));

        assertEquals(LY_LICH,
                dao.layThongTin(conId).orElseThrow().lyLich());
        assertEquals("Con Sửa",
                dao.layThongTin(conId).orElseThrow().hoTen());
        assertEquals(nhatKy + 1, dem("SELECT COUNT(*) FROM nhat_ky"));
        assertEquals(bienDong,
                dem("SELECT COUNT(*) FROM bien_dong_nhan_khau"));
        NhatKy moiNhat =
                new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals(ThaoTac.SUA_NHAN_KHAU, moiNhat.thaoTac());
        assertEquals("Nhân khẩu Con (hộ A-101)", moiNhat.doiTuong());
        assertEquals("Họ và tên: Con → Con Sửa; Quan hệ: Con → Khác; "
                + "Ngày cấp CCCD: (trống) → 06/05/2020; "
                + "Nơi cấp CCCD: (trống) → Cục CS QLHC; "
                + "Nơi làm việc: (trống) → Nhà máy A; "
                + "Bí danh: (trống) → Tí; Nơi sinh: (trống) → Nam Định; "
                + "Quê quán: (trống) → Thái Bình; "
                + "Ghi chú: (trống) → Ghi chú thử", moiNhat.noiDung());
    }

    @Test
    void xemLaiLyLichCuaNguoiDaChuyenDi() throws SQLException {
        dao.suaNhanKhau(conId, yeuCau("Con", "CON", "001200000002", LY_LICH),
                quanTri);
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE nhan_khau SET trang_thai = "
                    + "'DA_CHUYEN_DI' WHERE id = " + conId);
        }

        assertEquals(LY_LICH,
                dao.layThongTin(conId).orElseThrow().lyLich());
    }

    @Test
    void khongThayDoiThiKhongGhi() throws SQLException {
        int nhatKy = dem("SELECT COUNT(*) FROM nhat_ky");

        assertFalse(dao.suaNhanKhau(conId, yeuCau("Con", "CON",
                "001200000002", LyLichBoSung.TRONG), quanTri));

        assertEquals(nhatKy, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void ac085_cccdTrungNguoiKhacBiCsdlChan() throws SQLException {
        assertTrue(dao.cccdCuaNguoiKhac("001080000001", conId));
        assertFalse(dao.cccdCuaNguoiKhac("001200000002", conId));

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class, () -> dao.suaNhanKhau(conId,
                        yeuCau("Con", "CON", "001080000001",
                                LyLichBoSung.TRONG), quanTri));
        assertEquals("Số CCCD 001080000001 đã thuộc về một người đang ở.",
                loi.getMessage());
        assertEquals("001200000002",
                dao.layThongTin(conId).orElseThrow().soCccd());
    }

    @Test
    void ac086_khongDoiDuocChuHoQuaChucNangSua() throws SQLException {
        assertThrows(IllegalArgumentException.class, () -> dao.suaNhanKhau(
                conId, yeuCau("Con", "CHU_HO", "001200000002",
                        LyLichBoSung.TRONG), quanTri));
        assertThrows(IllegalArgumentException.class, () -> dao.suaNhanKhau(
                chuHoId, yeuCau("Chu Ho", "CON", "001080000001",
                        LyLichBoSung.TRONG), quanTri));
        assertEquals(1, dem("SELECT COUNT(*) FROM nhan_khau "
                + "WHERE quan_he = 'CHU_HO'"));
        assertTrue(dao.suaNhanKhau(chuHoId, yeuCau("Chu Ho Moi Ten",
                "CHU_HO", "001080000001", LyLichBoSung.TRONG), quanTri));
    }

    @Test
    void nguoiDaChuyenDiThiTuChoi() throws SQLException {
        dao.chuyenDi(conId, quanTri);

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class, () -> dao.suaNhanKhau(conId,
                        yeuCau("Khác tên", "CON", "001200000002",
                                LyLichBoSung.TRONG), quanTri));
        assertEquals("Nhân khẩu này đã chuyển đi nên không thể sửa.",
                loi.getMessage());
    }

    @Test
    void ghiNhatKyLoiThiRollback() throws SQLException {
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

        assertThrows(LoiCsdl.class, () -> new NhanKhauDaoJdbc(nguon,
                nhatKyLoi).suaNhanKhau(conId, yeuCau("Đổi tên", "CON",
                        "001200000002", LY_LICH), quanTri));

        assertEquals("Con", dao.layThongTin(conId).orElseThrow().hoTen());
        assertEquals(LyLichBoSung.TRONG,
                dao.layThongTin(conId).orElseThrow().lyLich());
    }

    @Test
    void biDoiVaiTroGiuaChungThiKhongSuaDuoc() throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE tai_khoan SET vai_tro = 'THU_QUY'");
        }

        assertThrows(LoiTaiKhoanHetQuyen.class, () -> dao.suaNhanKhau(conId,
                yeuCau("Đổi tên", "CON", "001200000002",
                        LyLichBoSung.TRONG), quanTri));
        assertEquals("Con", dao.layThongTin(conId).orElseThrow().hoTen());
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement();
                ResultSet kq = lenh.executeQuery(sql)) {
            kq.next();
            return kq.getInt(1);
        }
    }
}
