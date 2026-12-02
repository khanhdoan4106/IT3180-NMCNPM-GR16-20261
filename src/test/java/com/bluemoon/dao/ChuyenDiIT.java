package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Hộ và nhân khẩu chuyển đi trên MySQL thật (AC-073, AC-074, AC-076,
 * AC-078, giả định 21). Mọi ngày tính theo hôm nay.
 */
class ChuyenDiIT {

    private static final LocalDate HOM_NAY = LocalDate.now();

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final HoGiaDinhDaoJdbc hoDao = new HoGiaDinhDaoJdbc(nguon);
    private final NhanKhauDaoJdbc nkDao = new NhanKhauDaoJdbc(nguon);
    private NguoiDung quanTri;

    @BeforeEach
    void datLaiCsdl() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
    }

    @Test
    void hoChuyenDiCungMoiNhanKhauVaGiuKhoanPhaiNop() throws SQLException {
        int hoId = themHo("A-101", "001090000001");
        themThanhVien(hoId, "Trần Thị B", "001092000002");
        themKhoanPhaiNop(hoId, "350000");
        int soNhatKy = dem("SELECT COUNT(*) FROM nhat_ky");

        assertEquals(0, new BigDecimal("350000")
                .compareTo(hoDao.tongNoCuaHo(hoId)));
        assertEquals(2, hoDao.chuyenDi(hoId, quanTri));

        assertEquals("DA_CHUYEN_DI", chu("SELECT trang_thai FROM ho_gia_dinh "
                + "WHERE id = " + hoId));
        assertEquals(0, dem("SELECT COUNT(*) FROM nhan_khau WHERE ho_id = "
                + hoId + " AND trang_thai = 'DANG_O'"));
        assertEquals(2, dem("SELECT COUNT(*) FROM bien_dong_nhan_khau "
                + "WHERE ho_id = " + hoId + " AND loai = 'CHUYEN_DI'"));
        assertEquals(1, dem("SELECT COUNT(*) FROM phai_nop WHERE ho_id = "
                + hoId));
        assertEquals(soNhatKy + 1, dem("SELECT COUNT(*) FROM nhat_ky"));
        NhatKy nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals(ThaoTac.HO_CHUYEN_DI, nk.thaoTac());
        assertEquals("Hộ A-101", nk.doiTuong());
        assertEquals("Hộ chuyển đi cùng 2 nhân khẩu: Nguyễn Văn A, "
                + "Trần Thị B; còn nợ 350.000 đ, khoản nợ giữ nguyên",
                nk.noiDung());

        assertTrue(hoDao.layDanhSachDangO().isEmpty());
        List<HoGiaDinh> daDi = hoDao.layDanhSachDaChuyenDi();
        assertEquals(1, daDi.size());
        assertEquals("Nguyễn Văn A", daDi.get(0).tenChuHo());
        assertEquals(2, daDi.get(0).soThanhVien());
        // Mã căn hộ, CCCD dùng lại được cho hộ mới chuyển đến.
        assertFalse(hoDao.tonTaiMaCanHoDangO("A-101"));
        themHo("A-101", "001090000001");
    }

    @Test
    void hoDaChuyenDiThiTuChoi() {
        int hoId = themHo("A-102", "001090000003");
        hoDao.chuyenDi(hoId, quanTri);

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class,
                () -> hoDao.chuyenDi(hoId, quanTri));
        assertEquals("Hộ A-102 đã chuyển đi trước đó.", loi.getMessage());
    }

    @Test
    void hoChuyenDiLoiNhatKyThiKhongLuuGi() throws SQLException {
        int hoId = themHo("A-103", "001090000004");
        themThanhVien(hoId, "Trần Thị C", "001092000005");
        HoGiaDinhDaoJdbc hoDaoLoi = new HoGiaDinhDaoJdbc(nguon, nhatKyLoi());

        assertThrows(LoiCsdl.class, () -> hoDaoLoi.chuyenDi(hoId, quanTri));

        assertEquals("DANG_O", chu("SELECT trang_thai FROM ho_gia_dinh "
                + "WHERE id = " + hoId));
        assertEquals(2, dem("SELECT COUNT(*) FROM nhan_khau WHERE ho_id = "
                + hoId + " AND trang_thai = 'DANG_O'"));
        assertEquals(0, dem("SELECT COUNT(*) FROM bien_dong_nhan_khau "
                + "WHERE loai = 'CHUYEN_DI'"));
    }

    @Test
    void thanhVienChuyenDiGhiBienDongVaNhatKy() throws SQLException {
        int hoId = themHo("B-201", "001090000006");
        int nkId = themThanhVien(hoId, "Lê Văn D", "001092000007");

        nkDao.chuyenDi(nkId, quanTri);

        assertEquals("DA_CHUYEN_DI", chu("SELECT trang_thai FROM nhan_khau "
                + "WHERE id = " + nkId));
        assertEquals(1, nkDao.layDanhSachTheoHo(hoId).size());
        assertEquals(nkId,
                nkDao.layDanhSachDaChuyenDiTheoHo(hoId).get(0).id());
        assertEquals(1, dem("SELECT COUNT(*) FROM bien_dong_nhan_khau "
                + "WHERE nhan_khau_id = " + nkId + " AND loai = 'CHUYEN_DI' "
                + "AND ngay = CURDATE()"));
        NhatKy nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals(ThaoTac.NHAN_KHAU_CHUYEN_DI, nk.thaoTac());
        assertEquals("Nhân khẩu Lê Văn D (hộ B-201)", nk.doiTuong());
        assertEquals("Chuyển đi khỏi hộ B-201", nk.noiDung());
        assertThrows(IllegalArgumentException.class,
                () -> nkDao.chuyenDi(nkId, quanTri));
    }

    @Test
    void chuHoKhongChuyenDiMotMinh() throws SQLException {
        int hoId = themHo("B-202", "001090000008");
        int chuHo = idChuHo(hoId);
        int nkId = themThanhVien(hoId, "Lê Thị E", "001092000009");

        IllegalArgumentException conNguoi = assertThrows(
                IllegalArgumentException.class,
                () -> nkDao.chuyenDi(chuHo, quanTri));
        assertEquals(NhanKhauDao.LOI_CHU_HO_CON_THANH_VIEN,
                conNguoi.getMessage());

        nkDao.chuyenDi(nkId, quanTri);
        IllegalArgumentException motMinh = assertThrows(
                IllegalArgumentException.class,
                () -> nkDao.chuyenDi(chuHo, quanTri));
        assertEquals(NhanKhauDao.LOI_CHU_HO_MOT_MINH, motMinh.getMessage());
        assertEquals("DANG_O", chu("SELECT trang_thai FROM nhan_khau "
                + "WHERE id = " + chuHo));
    }

    @Test
    void thanhVienChuyenDiLoiNhatKyThiKhongLuuGi() throws SQLException {
        int hoId = themHo("B-203", "001090000010");
        int nkId = themThanhVien(hoId, "Lê Văn F", "001092000011");
        NhanKhauDaoJdbc nkDaoLoi = new NhanKhauDaoJdbc(nguon, nhatKyLoi());

        assertThrows(LoiCsdl.class, () -> nkDaoLoi.chuyenDi(nkId, quanTri));

        assertEquals("DANG_O", chu("SELECT trang_thai FROM nhan_khau "
                + "WHERE id = " + nkId));
        assertEquals(0, dem("SELECT COUNT(*) FROM bien_dong_nhan_khau "
                + "WHERE loai = 'CHUYEN_DI'"));
    }

    @Test
    void doiChuHoRoiHoDungPhanChuyenDi() throws SQLException {
        int hoId = themHo("C-301", "001090000012");
        int chuHoCu = idChuHo(hoId);
        int nkMoi = themThanhVien(hoId, "Phạm Văn G", "001092000013");

        nkDao.doiChuHo(new YeuCauDoiChuHo(hoId, nkMoi, true, null), quanTri);

        assertEquals("DA_CHUYEN_DI", chu("SELECT trang_thai FROM nhan_khau "
                + "WHERE id = " + chuHoCu));
        assertEquals(QuanHe.KHAC.name(), chu("SELECT quan_he FROM nhan_khau "
                + "WHERE id = " + chuHoCu));
        assertEquals(1, dem("SELECT COUNT(*) FROM bien_dong_nhan_khau "
                + "WHERE nhan_khau_id = " + chuHoCu
                + " AND loai = 'CHUYEN_DI'"));
        List<NhatKy> nhatKy = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(2);
        assertTrue(nhatKy.stream().anyMatch(
                n -> n.thaoTac() == ThaoTac.DOI_CHU_HO));
        assertTrue(nhatKy.stream().anyMatch(
                n -> n.thaoTac() == ThaoTac.NHAN_KHAU_CHUYEN_DI
                        && n.noiDung().equals("Rời hộ khi đổi chủ hộ, "
                        + "chủ hộ mới Phạm Văn G")));
    }

    private int themHo(String maCanHo, String cccd) {
        return hoDao.themHoGiaDinh(new YeuCauThemHo(maCanHo,
                LoaiCanHo.CAN_HO, 2, new BigDecimal("70.00"), "0912345678",
                HOM_NAY.minusDays(30), "Nguyễn Văn A",
                HOM_NAY.minusYears(40), "NAM", cccd), quanTri);
    }

    private int themThanhVien(int hoId, String ten, String cccd) {
        return nkDao.themNhanKhau(new YeuCauThemNhanKhau(hoId, ten,
                HOM_NAY.minusYears(35), "NU", "VO_CHONG", cccd,
                null, null, null), quanTri);
    }

    private void themKhoanPhaiNop(int hoId, String soTien)
            throws SQLException {
        LocalDate thang = HOM_NAY.withDayOfMonth(1);
        int khoanId = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "don_gia, tu_ngay) VALUES ('Phí dịch vụ', 'BAT_BUOC', "
                + "'THEO_DIEN_TICH', 5000, '" + thang + "')");
        int dotId = chen("INSERT INTO dot_thu (thang, nguoi_chot) VALUES ('"
                + thang + "', " + quanTri.id() + ")");
        chen("INSERT INTO phai_nop (dot_thu_id, ho_id, khoan_phi_id, "
                + "dien_tich, don_gia, so_tien_goc, so_tien) VALUES ("
                + dotId + ", " + hoId + ", " + khoanId + ", 70, 5000, "
                + soTien + ", " + soTien + ")");
    }

    private int idChuHo(int hoId) throws SQLException {
        return dem("SELECT id FROM nhan_khau WHERE ho_id = " + hoId
                + " AND quan_he = 'CHU_HO'");
    }

    private static NhatKyDao nhatKyLoi() {
        return new NhatKyDao() {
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
    }

    private int chen(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql,
                        java.sql.Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql);
                ResultSet kq = ps.executeQuery()) {
            kq.next();
            return kq.getInt(1);
        }
    }

    private String chu(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql);
                ResultSet kq = ps.executeQuery()) {
            kq.next();
            return kq.getString(1);
        }
    }
}
