package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NhanKhauDaoJdbcIT {

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final NhanKhauDaoJdbc dao = new NhanKhauDaoJdbc(nguon);
    private final HoGiaDinhDaoJdbc hoDao = new HoGiaDinhDaoJdbc(nguon);
    private NguoiDung quanTri;

    @BeforeEach
    void datLaiCsdl() throws Exception {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
    }

    @Test
    void themVaLayNhanKhau_ThanhCong() throws SQLException {
        YeuCauThemHo ycHo = new YeuCauThemHo("A-101", LoaiCanHo.CAN_HO, 1,
                new BigDecimal("70.00"), "090", LocalDate.now(),
                "Chu Ho", LocalDate.of(1980, 1, 1), "NAM", "001");
        int hoId = hoDao.themHoGiaDinh(ycHo, quanTri);

        YeuCauThemNhanKhau ycNk = taoYeuCau(hoId, "Vo Chu Ho", "002");
        int nkId = dao.themNhanKhau(ycNk, quanTri);
        assertTrue(nkId > 0);

        List<NhanKhau> ds = dao.layDanhSachTheoHo(hoId);
        assertEquals(2, ds.size());
        assertEquals("Vo Chu Ho", ds.get(1).hoTen());
        assertTrue(dao.tonTaiCccdDangO("002"));
        assertEquals(2, demNhatKy()); // THEM_HO + THEM_NHAN_KHAU
        assertEquals("THEM_NHAN_KHAU", thaoTacNhatKyCuoi());
        assertEquals("Nhân khẩu Vo Chu Ho (hộ A-101)",
                cotNhatKyCuoi("doi_tuong"));
        assertTrue(cotNhatKyCuoi("noi_dung")
                .startsWith("Thêm Vo Chu Ho ("));
        assertTrue(cotNhatKyCuoi("noi_dung").endsWith(") vào hộ A-101"));
    }

    @Test
    void ghiNhatKyThatBaiRollbackNhanKhau() throws SQLException {
        YeuCauThemHo ycHo = new YeuCauThemHo("B-202", LoaiCanHo.CAN_HO, 2,
                new BigDecimal("68.00"), "091", LocalDate.now(),
                "Chu Ho B", LocalDate.of(1980, 1, 1), "NAM", "003");
        int hoId = hoDao.themHoGiaDinh(ycHo, quanTri);
        int soNhatKyTruoc = demNhatKy();

        NhatKyDao daoNhatKyLoi = new NhatKyDao() {
            @Override
            public void ghi(Connection ketNoi, int taiKhoanId,
                    ThaoTac thaoTac, String doiTuong, String noiDung)
                    throws SQLException {
                throw new SQLException("Lỗi giả lập khi ghi nhật ký.");
            }

            @Override
            public List<com.bluemoon.model.NhatKy> danhSachMoiNhat(
                    int gioiHan) {
                return List.of();
            }
        };
        NhanKhauDaoJdbc daoCoLoi = new NhanKhauDaoJdbc(nguon, daoNhatKyLoi);

        assertThrows(LoiCsdl.class, () -> daoCoLoi.themNhanKhau(
                taoYeuCau(hoId, "Nhan Khau Loi", "004"), quanTri));
        assertEquals(1, demSoNhanKhau(hoId));
        assertEquals(soNhatKyTruoc, demNhatKy());
        assertFalse(dao.tonTaiCccdDangO("004"));
    }
    @Test
    void doiChuHo_ThanhCongVaGhiBienDongNhatKy() throws SQLException {
        int hoId = hoDao.themHoGiaDinh(new YeuCauThemHo("C-301",
                LoaiCanHo.CAN_HO, 3, new BigDecimal("72.00"), "092",
                LocalDate.now(), "Chu Ho Cu", LocalDate.of(1980, 1, 1),
                "NAM", "001080000011"), quanTri);
        int nkMoiId = dao.themNhanKhau(
                taoYeuCau(hoId, "Thanh Vien Moi", "001085000012"), quanTri);

        dao.doiChuHo(new YeuCauDoiChuHo(
                hoId, nkMoiId, false, QuanHe.VO_CHONG), quanTri);

        List<NhanKhau> ds = dao.layDanhSachTheoHo(hoId);
        assertEquals(2, ds.size());
        long soChuHo = ds.stream()
                .filter(n -> "CHU_HO".equals(n.quanHe())).count();
        assertEquals(1, soChuHo);
        assertTrue(ds.stream().anyMatch(n -> n.id() == nkMoiId
                && "CHU_HO".equals(n.quanHe())));
        assertEquals("DOI_CHU_HO", thaoTacNhatKyCuoi());
    }

    @Test
    void doiChuHo_HoChiCoMotNguoi_TuChoi() {
        int hoId = hoDao.themHoGiaDinh(new YeuCauThemHo("C-302",
                LoaiCanHo.CAN_HO, 3, new BigDecimal("60.00"), "093",
                LocalDate.now(), "Chu Ho Don Than", LocalDate.of(1990, 1, 1),
                "NAM", "001090000013"), quanTri);

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class,
                () -> dao.doiChuHo(new YeuCauDoiChuHo(
                        hoId, 999, true, null), quanTri));
        assertEquals(NhanKhauDao.LOI_KHONG_CON_THANH_VIEN, loi.getMessage());
    }

    @Test
    void doiChuHo_ChuHoCuRoiHo_DanhDauChuyenDi() {
        int hoId = hoDao.themHoGiaDinh(new YeuCauThemHo("C-303",
                LoaiCanHo.CAN_HO, 3, new BigDecimal("65.00"), "094",
                LocalDate.now(), "Chu Ho Roi", LocalDate.of(1982, 1, 1),
                "NAM", "001082000014"), quanTri);
        int nkMoiId = dao.themNhanKhau(
                taoYeuCau(hoId, "Con Trai", "001005000015"), quanTri);

        dao.doiChuHo(new YeuCauDoiChuHo(hoId, nkMoiId, true, null), quanTri);

        List<NhanKhau> ds = dao.layDanhSachTheoHo(hoId);
        assertEquals(1, ds.size());
        assertEquals(nkMoiId, ds.get(0).id());
        assertEquals("CHU_HO", ds.get(0).quanHe());
    }

    @Test
    void ac075_chonThanhVienDaChuyenDiThiGiuNguyenChuHo() {
        int hoId = hoDao.themHoGiaDinh(new YeuCauThemHo("C-304",
                LoaiCanHo.CAN_HO, 3, new BigDecimal("70.00"), "095",
                LocalDate.now(), "Chu Ho Giu", LocalDate.of(1984, 1, 1),
                "NAM", "001084000016"), quanTri);
        int daDiId = dao.themNhanKhau(
                taoYeuCau(hoId, "Con Da Di", "001006000017"), quanTri);
        dao.themNhanKhau(taoYeuCau(hoId, "Con O Lai", "001006000018"),
                quanTri);
        dao.chuyenDi(daDiId, quanTri);

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class,
                () -> dao.doiChuHo(new YeuCauDoiChuHo(
                        hoId, daDiId, true, null), quanTri));

        assertEquals("Thành viên được chọn không còn ở trong hộ.",
                loi.getMessage());
        NhanKhau chuHo = dao.layDanhSachTheoHo(hoId).stream()
                .filter(nk -> "CHU_HO".equals(nk.quanHe()))
                .findFirst().orElseThrow();
        assertEquals("Chu Ho Giu", chuHo.hoTen());
    }

    private YeuCauThemNhanKhau taoYeuCau(
            int hoId, String hoTen, String cccd) {
        return new YeuCauThemNhanKhau(hoId, hoTen,
                LocalDate.of(1982, 1, 1), "NU", "VO_CHONG", cccd,
                null, null, null);
    }

    private int demNhatKy() throws SQLException {
        return dem("SELECT COUNT(*) FROM nhat_ky");
    }

    private int demSoNhanKhau(int hoId) throws SQLException {
        return dem("SELECT COUNT(*) FROM nhan_khau WHERE ho_id = " + hoId);
    }

    private int dem(String sql) throws SQLException {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql);
                ResultSet kq = lenh.executeQuery()) {
            kq.next();
            return kq.getInt(1);
        }
    }

    private String thaoTacNhatKyCuoi() {
        String sql = "SELECT thao_tac FROM nhat_ky "
                + "ORDER BY id DESC LIMIT 1";
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql);
                ResultSet kq = lenh.executeQuery()) {
            return kq.next() ? kq.getString(1) : null;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private String cotNhatKyCuoi(String cot) {
        String sql = "SELECT " + cot + " FROM nhat_ky "
                + "ORDER BY id DESC LIMIT 1";
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql);
                ResultSet kq = lenh.executeQuery()) {
            return kq.next() ? kq.getString(1) : null;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private int taoHo(String ma) {
        return hoDao.themHoGiaDinh(new YeuCauThemHo(ma, LoaiCanHo.CAN_HO, 1,
                new BigDecimal("70.00"), null, LocalDate.now(), "Chu Ho",
                LocalDate.of(1980, 1, 1), "NAM", "001"), quanTri);
    }

    /** Máy khác vừa cho hộ chuyển đi thì không thêm người vào hộ đó. */
    @Test
    void hoDaChuyenDiThiKhongThemDuocNguoi() throws SQLException {
        int hoId = taoHo("A-101");
        hoDao.chuyenDi(hoId, quanTri);

        assertEquals("Hộ A-101 đã chuyển đi nên không thể thêm nhân khẩu. "
                + "Vui lòng bấm “Tải lại”.", assertThrows(
                        IllegalArgumentException.class,
                        () -> dao.themNhanKhau(taoYeuCau(hoId, "Vo Chu Ho",
                                "002"), quanTri)).getMessage());
        assertEquals(1, demSoNhanKhau(hoId));
    }

    @Test
    void matKetNoiLucCommitThiNhacKiemTraTruocKhiLuuLai()
            throws SQLException {
        int hoId = taoHo("A-101");
        NguonDutMang mang = new NguonDutMang(nguon);
        NhanKhauDaoJdbc daoDut = new NhanKhauDaoJdbc(mang);
        YeuCauThemNhanKhau yc = taoYeuCau(hoId, "Be An", null);
        for (NguonDutMang.Luc luc : List.of(NguonDutMang.Luc.TRUOC_COMMIT,
                NguonDutMang.Luc.SAU_COMMIT)) {
            mang.dut(luc, 0);
            assertEquals("Chưa rõ nhân khẩu đã được lưu hay chưa. Vui lòng "
                    + "bấm “Tải lại” và kiểm tra danh sách trước khi lưu "
                    + "lại.", assertThrows(LoiCsdl.class,
                            () -> daoDut.themNhanKhau(yc, quanTri))
                            .getMessage());
        }
        assertEquals(2, demSoNhanKhau(hoId));

        // Lỗi trước lúc commit thì chắc chắn chưa lưu, giữ câu báo cũ.
        mang.dut(NguonDutMang.Luc.TRUOC_COMMIT, 1);
        assertThrows(LoiCsdl.class, () -> daoDut.themNhanKhau(yc, quanTri));
        assertEquals(LoaiLoiCsdl.KHONG_TOI_MAY_CHU.thongDiep(),
                assertThrows(LoiCsdl.class,
                        () -> daoDut.themNhanKhau(yc, quanTri)).getMessage());

        // Đã commit, lỗi lúc đóng kết nối: người đã lưu xong.
        mang.dut(NguonDutMang.Luc.LUC_DONG, 0);
        assertTrue(daoDut.themNhanKhau(yc, quanTri) > 0);
        assertEquals(3, demSoNhanKhau(hoId));
    }
}
