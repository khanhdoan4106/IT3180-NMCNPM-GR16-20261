package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.TrangThaiKhoanPhi;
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

/** Sửa, đóng, mở lại khoản tự nguyện trên MySQL thật (US-030). */
class SuaKhoanTuNguyenIT {

    private static final LocalDate TU = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEN = LocalDate.of(2026, 12, 31);

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final KhoanPhiDaoJdbc dao = new KhoanPhiDaoJdbc(nguon);
    private NguoiDung quanTri;
    private int quyId;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        quyId = dao.them(quy(0, "Quỹ A", TU, DEN), quanTri);
    }

    private static KhoanPhi quy(int id, String ten, LocalDate tu,
            LocalDate den) {
        return new KhoanPhi(id, ten, LoaiKhoanPhi.TU_NGUYEN,
                CachTinhPhi.KHONG_CO_DINH, null, tu, den,
                TrangThaiKhoanPhi.DANG_THU, null);
    }

    /** Một phiếu 100.000 đ cho quỹ, ngày 10/12. */
    private void lapPhieu() throws SQLException {
        new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo("A-101",
                LoaiCanHo.CAN_HO, 1, new BigDecimal("70"), null, TU,
                "Chu Ho", LocalDate.of(1980, 1, 1), "NAM", "001080000001"),
                quanTri);
        chay("INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, hinh_thuc, "
                + "nguoi_thu, thoi_diem) SELECT 2026, 1, id, 100000, "
                + "'TIEN_MAT', " + quanTri.id()
                + ", '2026-12-10 09:00:00' FROM ho_gia_dinh");
        chay("INSERT INTO phieu_thu_chi_tiet (phieu_thu_id, khoan_phi_id, "
                + "so_tien) SELECT id, " + quyId + ", 100000 FROM phieu_thu");
    }

    @Test
    void ac089_ac093_suaDuThongTinVaGhiCuMoi() throws SQLException {
        KhoanPhi moi = new KhoanPhi(quyId, "Quỹ B", LoaiKhoanPhi.TU_NGUYEN,
                CachTinhPhi.CO_DINH_THEO_HO, new BigDecimal("50000"), TU,
                DEN.plusMonths(1), TrangThaiKhoanPhi.DANG_THU, "Gia hạn");

        assertTrue(dao.suaTuNguyen(moi, quanTri));

        KhoanPhi daLuu = dao.timTheoId(quyId).orElseThrow();
        assertEquals("Quỹ B", daLuu.ten());
        assertEquals(DEN.plusMonths(1), daLuu.denNgay());
        NhatKy nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals(ThaoTac.SUA_KHOAN_TU_NGUYEN, nk.thaoTac());
        assertEquals("Khoản thu: Quỹ A", nk.doiTuong());
        assertEquals("Tên: Quỹ A → Quỹ B; Hình thức: "
                + CachTinhPhi.KHONG_CO_DINH.getTen() + " → "
                + CachTinhPhi.CO_DINH_THEO_HO.getTen()
                + "; Số tiền cố định: (trống) → 50.000; "
                + "Ngày kết thúc: 31/12/2026 → 31/01/2027; "
                + "Ghi chú: (trống) → Gia hạn", nk.noiDung());

        int soDong = dem("SELECT COUNT(*) FROM nhat_ky");
        assertFalse(dao.suaTuNguyen(moi, quanTri));
        assertEquals(soDong, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void ac090_trungTenCungDotBiCsdlChan() {
        dao.them(quy(0, "Quỹ B", TU, DEN), quanTri);

        assertTrue(dao.tonTaiTenKhac("quỹ b", TU, quyId));
        assertFalse(dao.tonTaiTenKhac("Quỹ A", TU, quyId));
        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class, () -> dao.suaTuNguyen(
                        quy(quyId, "Quỹ B", TU, DEN), quanTri));
        assertEquals("Tên khoản thu “Quỹ B” đã tồn tại trong đợt này.",
                loi.getMessage());
    }

    @Test
    void ac091_thoiGianPhaiGomNgayPhieuChuaHuy() throws SQLException {
        lapPhieu();
        LocalDate ngayPhieu = LocalDate.of(2026, 12, 10);

        String loiDen = assertThrows(IllegalArgumentException.class,
                () -> dao.suaTuNguyen(quy(quyId, "Quỹ A", TU,
                        ngayPhieu.minusDays(1)), quanTri)).getMessage();
        assertEquals("Đã có phiếu thu ngày 10/12/2026 nên ngày kết thúc "
                + "không được trước ngày này.", loiDen);
        String loiTu = assertThrows(IllegalArgumentException.class,
                () -> dao.suaTuNguyen(quy(quyId, "Quỹ A",
                        ngayPhieu.plusDays(1), DEN), quanTri)).getMessage();
        assertEquals("Đã có phiếu thu ngày 10/12/2026 nên ngày bắt đầu "
                + "không được sau ngày này.", loiTu);

        assertTrue(dao.suaTuNguyen(quy(quyId, "Quỹ A", ngayPhieu, ngayPhieu),
                quanTri));
        assertEquals(100000, dem("SELECT so_tien FROM phieu_thu_chi_tiet"));
    }

    @Test
    void ac091_phieuDaHuyKhongChan() throws SQLException {
        lapPhieu();
        chay("UPDATE phieu_thu SET da_huy = TRUE, nguoi_huy = "
                + quanTri.id() + ", thoi_diem_huy = '2026-12-10 10:00:00', "
                + "ly_do_huy = 'Nhầm'");

        assertTrue(dao.suaTuNguyen(quy(quyId, "Quỹ A", TU,
                LocalDate.of(2026, 12, 5)), quanTri));
    }

    @Test
    void ac092_dongRoiMoLaiVaKhongSuaKhoanDaDong() throws SQLException {
        dao.doiTrangThai(quyId, TrangThaiKhoanPhi.DA_DONG, quanTri);
        assertEquals(TrangThaiKhoanPhi.DA_DONG,
                dao.timTheoId(quyId).orElseThrow().trangThai());
        assertThrows(IllegalArgumentException.class, () -> dao.suaTuNguyen(
                quy(quyId, "Khác", TU, DEN), quanTri));
        assertThrows(IllegalArgumentException.class, () -> dao.doiTrangThai(
                quyId, TrangThaiKhoanPhi.DA_DONG, quanTri));

        dao.doiTrangThai(quyId, TrangThaiKhoanPhi.DANG_THU, quanTri);

        NhatKy nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals("Trạng thái: Đã ngừng thu → Đang thu", nk.noiDung());
    }

    @Test
    void ac093_khoanBatBuocKhongSuaODay() throws SQLException {
        int batBuoc = dem("SELECT id FROM khoan_phi WHERE loai = 'BAT_BUOC' "
                + "LIMIT 1");

        assertThrows(IllegalArgumentException.class, () -> dao.suaTuNguyen(
                quy(batBuoc, "Đổi tên", TU, DEN), quanTri));
        assertThrows(IllegalArgumentException.class, () -> dao.doiTrangThai(
                batBuoc, TrangThaiKhoanPhi.DA_DONG, quanTri));
    }

    @Test
    void ac093_ghiNhatKyLoiThiRollback() {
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
        KhoanPhiDaoJdbc daoLoi = new KhoanPhiDaoJdbc(nguon, nhatKyLoi);

        assertThrows(LoiCsdl.class, () -> daoLoi.suaTuNguyen(
                quy(quyId, "Đổi tên", TU, DEN), quanTri));
        assertThrows(LoiCsdl.class, () -> daoLoi.doiTrangThai(quyId,
                TrangThaiKhoanPhi.DA_DONG, quanTri));

        KhoanPhi kp = dao.timTheoId(quyId).orElseThrow();
        assertEquals("Quỹ A", kp.ten());
        assertEquals(TrangThaiKhoanPhi.DANG_THU, kp.trangThai());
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
