package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.KetQuaChotCongNo;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.DangNhapService;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.util.MatKhau;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Chốt công nợ trên MySQL thật (US-009, UC014): chốt trùng, rollback khi
 * ghi nhật ký lỗi, hộ đã chuyển đi.
 */
class ChotCongNoIT {

    private static final YearMonth THANG_11 = YearMonth.of(2026, 11);
    private static final Clock GIUA_THANG_11 = Clock.fixed(
            Instant.parse("2026-11-15T03:00:00Z"),
            ZoneId.of("Asia/Ho_Chi_Minh"));
    private static final String MAT_KHAU = "ChotCongNo@1";

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final HoGiaDinhDaoJdbc hoDao = new HoGiaDinhDaoJdbc(nguon);
    private final KhoanPhiDaoJdbc khoanDao = new KhoanPhiDaoJdbc(nguon);
    private final DangNhapService dangNhap =
            new DangNhapService(new TaiKhoanDaoJdbc(nguon));

    private NguoiDung thuQuy;
    private int hoA;
    private int hoB;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        NguoiDung quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        taoThuQuy();
        hoA = themHo(quanTri, "A-101", "72.50", "001");
        hoB = themHo(quanTri, "A-102", "100.00", "002");
        themKhoan("Phí dịch vụ", 5000);
        themKhoan("Phí quản lý", 7000);
        // Thủ quỹ được chốt (giả định 51).
        thuQuy = dangNhap.dangNhap("thuquy-test", MAT_KHAU);
    }

    @AfterEach
    void dangXuat() {
        dangNhap.dangXuat();
    }

    @Test
    void chotTaoKhoanChoHoDangOVaBoQuaHoDaChuyenDi() throws SQLException {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        "UPDATE ho_gia_dinh SET trang_thai = 'DA_CHUYEN_DI' "
                        + "WHERE id = ?")) {
            lenh.setInt(1, hoB);
            lenh.executeUpdate();
        }

        KetQuaChotCongNo kq = service(new PhaiNopDaoJdbc(nguon))
                .chot(THANG_11);

        assertEquals(1, kq.soHoCoKhoanMoi());
        assertEquals(2, kq.soKhoanTaoMoi());
        assertEquals(0, new BigDecimal("870000").compareTo(kq.tongTien()));
        assertEquals(0, dem("SELECT COUNT(*) FROM phai_nop WHERE ho_id = "
                + hoB));
        assertEquals(2, dem("SELECT COUNT(*) FROM phai_nop WHERE ho_id = "
                + hoA + " AND so_tien = so_tien_goc AND dien_tich = 72.50"));

        List<NhatKy> nhatKy = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(5);
        assertEquals(ThaoTac.CHOT_CONG_NO, nhatKy.get(0).thaoTac());
        assertEquals("Công nợ tháng 11/2026", nhatKy.get(0).doiTuong());
        assertEquals("Tạo 2 khoản phải nộp cho 1 hộ, 870.000 đ",
                nhatKy.get(0).noiDung());
        assertEquals(thuQuy.id(), dem("SELECT nguoi_chot FROM dot_thu"));
    }

    @Test
    void chotTrungThangKhongTaoTrung() throws SQLException {
        ChotCongNoService service = service(new PhaiNopDaoJdbc(nguon));
        service.chot(THANG_11);
        int nhatKySauLan1 = demNhatKy();

        KetQuaChotCongNo lan2 = service.chot(THANG_11);

        assertEquals(0, lan2.soKhoanTaoMoi());
        assertEquals(4, lan2.soKhoanBoQua());
        assertEquals(1, dem("SELECT COUNT(*) FROM dot_thu"));
        assertEquals(4, dem("SELECT COUNT(*) FROM phai_nop"));
        assertEquals(nhatKySauLan1, demNhatKy());
        assertEquals(1, service.danhSachPhaiNop(THANG_11).stream()
                .filter(p -> p.maCanHo().equals("A-101")
                        && p.tenKhoanPhi().equals("Phí dịch vụ")).count());
    }

    @Test
    void chotLaiChiDemHoCoKhoanMoi() throws SQLException {
        chay("UPDATE ho_gia_dinh SET trang_thai = 'DA_CHUYEN_DI' WHERE id = "
                + hoB);
        ChotCongNoService service = service(new PhaiNopDaoJdbc(nguon));
        service.chot(THANG_11);
        chay("UPDATE ho_gia_dinh SET trang_thai = 'DANG_O' WHERE id = "
                + hoB);

        KetQuaChotCongNo lan2 = service.chot(THANG_11);

        assertEquals(2, lan2.soKhoanTaoMoi());
        assertEquals(1, lan2.soHoCoKhoanMoi());
        assertEquals(2, lan2.soKhoanBoQua());
    }

    @Test
    void csdlChanTrungThangVaTrungKhoan() throws SQLException {
        service(new PhaiNopDaoJdbc(nguon)).chot(THANG_11);

        // uq_dt_thang: hai máy cùng chốt một tháng thì máy sau bị chặn.
        assertThrows(SQLException.class, () -> chay("INSERT INTO dot_thu "
                + "(thang, nguoi_chot) VALUES ('2026-11-01', " + thuQuy.id()
                + ")"));
        // uq_pn_dot_ho_khoan: một hộ không có hai khoản cùng loại trong tháng.
        assertThrows(SQLException.class, () -> chay("INSERT INTO phai_nop "
                + "(dot_thu_id, ho_id, khoan_phi_id, dien_tich, don_gia, "
                + "so_tien_goc, so_tien) SELECT dot_thu_id, ho_id, "
                + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, so_tien "
                + "FROM phai_nop LIMIT 1"));
        assertEquals(4, dem("SELECT COUNT(*) FROM phai_nop"));
    }

    @Test
    void ghiNhatKyLoiThiRollbackToanBo() throws SQLException {
        int nhatKyTruoc = demNhatKy();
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
        ChotCongNoService service =
                service(new PhaiNopDaoJdbc(nguon, nhatKyLoi));

        assertThrows(LoiCsdl.class, () -> service.chot(THANG_11));

        assertEquals(0, dem("SELECT COUNT(*) FROM dot_thu"));
        assertEquals(0, dem("SELECT COUNT(*) FROM phai_nop"));
        assertEquals(nhatKyTruoc, demNhatKy());
        assertTrue(service.xemDotThu(THANG_11).isEmpty());
    }

    @Test
    void ac025_suaSoTienGiuSoTienGocVaGhiNhatKy() throws SQLException {
        PhaiNopDaoJdbc dao = new PhaiNopDaoJdbc(nguon);
        ChotCongNoService service = service(dao);
        service.chot(THANG_11);
        PhaiNop muc = service.danhSachPhaiNop(THANG_11).stream()
                .filter(p -> p.maCanHo().equals("A-101")
                        && p.tenKhoanPhi().equals("Phí dịch vụ"))
                .findFirst().orElseThrow();

        PhaiNop sau = service.suaSoTien(muc.id(), BigDecimal.ZERO,
                "Hộ khó khăn được miễn");

        assertEquals(0, BigDecimal.ZERO.compareTo(sau.soTien()));
        assertEquals(0, new BigDecimal("362500").compareTo(sau.soTienGoc()));
        assertEquals(thuQuy.id(), sau.nguoiSua());
        assertTrue(sau.ngaySua() != null);
        assertEquals("Hộ khó khăn được miễn", sau.ghiChu());
        // Màn Chốt công nợ đọc lại danh sách và ghi ai đã sửa.
        PhaiNop trenMan = service.danhSachPhaiNop(THANG_11).stream()
                .filter(p -> p.id() == muc.id()).findFirst().orElseThrow();
        assertEquals(thuQuy.hoTen(), trenMan.tenNguoiSua());
        assertTrue(service.danhSachPhaiNop(THANG_11).stream()
                .filter(p -> p.id() != muc.id())
                .allMatch(p -> p.tenNguoiSua() == null));

        List<NhatKy> nhatKy = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(5);
        assertEquals(ThaoTac.SUA_SO_TIEN_PHAI_NOP, nhatKy.get(0).thaoTac());
        assertEquals("Hộ A-101 – Phí dịch vụ (11/2026)",
                nhatKy.get(0).doiTuong());
        assertEquals("Sửa số tiền từ 362.500 đ thành 0 đ (số tiền "
                + "ban đầu 362.500 đ); "
                + "ghi chú: Hộ khó khăn được miễn",
                nhatKy.get(0).noiDung());
    }

    @Test
    void giaDinh74_giamTienThieuLyDoThiKhongGhiGi() throws SQLException {
        ChotCongNoService service = service(new PhaiNopDaoJdbc(nguon));
        service.chot(THANG_11);
        PhaiNop muc = service.danhSachPhaiNop(THANG_11).get(0);
        int nhatKyTruoc = demNhatKy();

        assertThrows(LoiNhapLieu.class, () -> service.suaSoTien(muc.id(),
                muc.soTien().subtract(BigDecimal.ONE), " "));

        PhaiNop hienTai = service.danhSachPhaiNop(THANG_11).stream()
                .filter(p -> p.id() == muc.id()).findFirst().orElseThrow();
        assertEquals(0, muc.soTien().compareTo(hienTai.soTien()));
        assertEquals(null, hienTai.nguoiSua());
        assertEquals(nhatKyTruoc, demNhatKy());
    }

    @Test
    void suaSoTienGhiNhatKyLoiThiRollback() throws SQLException {
        ChotCongNoService serviceThuong = service(new PhaiNopDaoJdbc(nguon));
        serviceThuong.chot(THANG_11);
        PhaiNop muc = serviceThuong.danhSachPhaiNop(THANG_11).get(0);
        int nhatKyTruoc = demNhatKy();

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
        ChotCongNoService serviceLoi =
                service(new PhaiNopDaoJdbc(nguon, nhatKyLoi));

        assertThrows(LoiCsdl.class, () -> serviceLoi.suaSoTien(
                muc.id(), BigDecimal.ZERO, "Thử rollback"));

        PhaiNop hienTai = serviceThuong.danhSachPhaiNop(THANG_11).stream()
                .filter(p -> p.id() == muc.id()).findFirst().orElseThrow();
        assertEquals(0, muc.soTien().compareTo(hienTai.soTien()));
        assertEquals(null, hienTai.nguoiSua());
        assertEquals(null, hienTai.ghiChu());
        assertEquals(nhatKyTruoc, demNhatKy());
    }

    @Test
    void ac026_khoanDaCoPhieuThuBiChanVaHuyPhieuXongDuocSua()
            throws SQLException {
        ChotCongNoService service = service(new PhaiNopDaoJdbc(nguon));
        service.chot(THANG_11);
        PhaiNop muc = service.danhSachPhaiNop(THANG_11).stream()
                .filter(p -> p.maCanHo().equals("A-101")
                        && p.tenKhoanPhi().equals("Phí dịch vụ"))
                .findFirst().orElseThrow();

        PhieuThu phieu = new PhieuThuDaoJdbc(nguon).lapPhieu(
                new YeuCauLapPhieu(hoA, List.of(DongPhieuThu.khoanPhaiNop(
                        muc.khoanPhiId(), muc.id(), muc.soTien())),
                        HinhThucThanhToan.TIEN_MAT, "Chủ hộ A-101", null),
                thuQuy);

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.suaSoTien(muc.id(), BigDecimal.ZERO, "Thử sửa"));
        assertTrue(loi.getMessage().contains(phieu.soBienLai()));
        assertTrue(loi.getMessage().contains("hủy phiếu thu trước"));

        // Khi phiếu thu bị hủy (con_hieu_luc = FALSE), được phép sửa lại.
        chay("UPDATE phieu_thu SET da_huy = TRUE, nguoi_huy = "
                + thuQuy.id() + ", thoi_diem_huy = NOW(), "
                + "ly_do_huy = 'Nhập nhầm' WHERE id = " + phieu.id());
        chay("UPDATE phieu_thu_chi_tiet SET con_hieu_luc = FALSE "
                + "WHERE phieu_thu_id = " + phieu.id());

        PhaiNop sau = service.suaSoTien(muc.id(), BigDecimal.ZERO,
                "Sau hủy phiếu");
        assertEquals(0, BigDecimal.ZERO.compareTo(sau.soTien()));
    }

    private ChotCongNoService service(PhaiNopDao phaiNopDao) {
        return new ChotCongNoService(hoDao, khoanDao,
                new PhuongTienDaoJdbc(nguon), new DotThuDaoJdbc(nguon),
                phaiNopDao, GIUA_THANG_11);
    }

    private void taoThuQuy() throws SQLException {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_bam, "
                        + "ho_ten, vai_tro) VALUES ('thuquy-test', ?, "
                        + "'Thủ quỹ test', 'THU_QUY')")) {
            lenh.setString(1, MatKhau.bam(MAT_KHAU));
            lenh.executeUpdate();
        }
    }

    private int themHo(NguoiDung nguoi, String ma, String dienTich,
            String cccd) {
        return hoDao.themHoGiaDinh(new YeuCauThemHo(ma, LoaiCanHo.CAN_HO, 1,
                new BigDecimal(dienTich), "0912345678",
                LocalDate.of(2026, 1, 1), "Chủ hộ " + ma,
                LocalDate.of(1980, 1, 1), "NAM", "001090000" + cccd), nguoi);
    }

    private void themKhoan(String ten, long donGia) {
        khoanDao.them(new KhoanPhi(0, ten, LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.THEO_DIEN_TICH, BigDecimal.valueOf(donGia),
                LocalDate.of(2026, 1, 1), null, TrangThaiKhoanPhi.DANG_THU,
                null));
    }

    private int demNhatKy() throws SQLException {
        return dem("SELECT COUNT(*) FROM nhat_ky");
    }

    private int dem(String sql) throws SQLException {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql);
                ResultSet kq = lenh.executeQuery()) {
            kq.next();
            return kq.getInt(1);
        }
    }

    private void chay(String sql) throws SQLException {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.executeUpdate();
        }
    }
}
