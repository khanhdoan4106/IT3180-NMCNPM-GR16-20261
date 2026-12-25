package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.model.YeuCauThemHo;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.CountDownLatch;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Lập phiếu thu trên MySQL thật (US-007; phần dùng chung cho US-011):
 * nhiều quỹ một phiếu, 0 đ, số biên lai liên tục, nhật ký cùng giao dịch,
 * rollback, hộ đã chuyển đi. Mọi ngày tính theo hôm nay.
 */
class PhieuThuDaoJdbcIT {

    private static final LocalDate HOM_NAY = LocalDate.now();

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final PhieuThuDaoJdbc dao = new PhieuThuDaoJdbc(nguon);
    private final BienLaiDaoJdbc bienLaiDao = new BienLaiDaoJdbc(nguon);
    private NguoiDung thuNgan;
    private int hoId;
    private int quyNgheo;
    private int quyKhuyenHoc;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        thuNgan = CsdlKiemThu.taoQuanTriVien(nguon);
        hoId = new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo(
                "A-101", LoaiCanHo.CAN_HO, 1, new BigDecimal("70.00"),
                "0912345678", HOM_NAY.minusDays(30), "Nguyễn Văn A",
                HOM_NAY.minusYears(40), "NAM", "001090000001"), thuNgan);
        quyNgheo = themQuy("Quỹ vì người nghèo");
        quyKhuyenHoc = themQuy("Quỹ khuyến học");
    }

    @Test
    void ac024_nhieuQuyMotPhieuLuuRiengTungDong() throws SQLException {
        PhieuThu phieu = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.dongGop(quyNgheo, new BigDecimal("150000")),
                DongPhieuThu.dongGop(quyKhuyenHoc, new BigDecimal("50000"))),
                HinhThucThanhToan.TIEN_MAT, "Trần Thị B", "Nộp tại quầy"),
                thuNgan);

        assertEquals(dem("SELECT YEAR(NOW())"), phieu.nam());
        assertEquals(1, phieu.so());
        assertEquals("PT-" + phieu.nam() + "-00001", phieu.soBienLai());
        assertEquals(2, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet "
                + "WHERE phieu_thu_id = " + phieu.id()
                + " AND phai_nop_id IS NULL"));
        assertEquals(150000, dem("SELECT so_tien FROM phieu_thu_chi_tiet "
                + "WHERE khoan_phi_id = " + quyNgheo));
        assertEquals(200000, dem("SELECT tong_tien FROM phieu_thu WHERE id = "
                + phieu.id()));
        assertEquals("TIEN_MAT", chu("SELECT hinh_thuc FROM phieu_thu "
                + "WHERE id = " + phieu.id()));
        assertEquals("Trần Thị B", chu("SELECT nguoi_nop FROM phieu_thu "
                + "WHERE id = " + phieu.id()));
        assertEquals(thuNgan.id(), dem("SELECT nguoi_thu FROM phieu_thu "
                + "WHERE id = " + phieu.id()));
        assertEquals(phieu.thoiDiem(), thoiDiem("SELECT thoi_diem "
                + "FROM phieu_thu WHERE id = " + phieu.id()));

        NhatKy nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals(ThaoTac.LAP_PHIEU_THU, nk.thaoTac());
        assertEquals("Phiếu " + phieu.soBienLai() + " (hộ A-101)",
                nk.doiTuong());
        assertEquals("Quỹ vì người nghèo 150.000 đ; Quỹ khuyến học 50.000 đ; "
                + "tổng 200.000 đ, tiền mặt", nk.noiDung());

        Map<Integer, TrangThaiDongGop> tt = dao.dongGopCuaHo(hoId);
        assertEquals(0, new BigDecimal("150000")
                .compareTo(tt.get(quyNgheo).tong()));
    }

    @Test
    void giaDinh49_deTrongNguoiNopThiLuuTenChuHoLucThu()
            throws SQLException {
        PhieuThu phieu = dao.lapPhieu(yc(quyNgheo, "25000"), thuNgan);
        PhieuThu trang = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.dongGop(quyNgheo, new BigDecimal("1000"))),
                HinhThucThanhToan.TIEN_MAT, "   ", null), thuNgan);
        // Đổi tên chủ hộ sau khi thu thì phiếu vẫn ghi người lúc đó.
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE nhan_khau SET ho_ten = 'Người khác' "
                    + "WHERE ho_id = " + hoId);
        }

        for (PhieuThu p : List.of(phieu, trang)) {
            assertEquals("Nguyễn Văn A", chu("SELECT nguoi_nop "
                    + "FROM phieu_thu WHERE id = " + p.id()));
            assertEquals("Nguyễn Văn A", bienLaiDao.tim(p.id())
                    .orElseThrow().nguoiNop());
        }
    }

    @Test
    void ac036_ac037_luuChuyenKhoanNguoiThuVaThoiDiemMayChu()
            throws SQLException {
        PhieuThu phieu = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.dongGop(quyNgheo, new BigDecimal("25000"))),
                HinhThucThanhToan.CHUYEN_KHOAN, null, null), thuNgan);

        assertEquals("CHUYEN_KHOAN", chu("SELECT hinh_thuc FROM phieu_thu "
                + "WHERE id = " + phieu.id()));
        assertEquals(thuNgan.id(), dem("SELECT nguoi_thu FROM phieu_thu "
                + "WHERE id = " + phieu.id()));
        assertEquals(phieu.thoiDiem(), thoiDiem("SELECT thoi_diem "
                + "FROM phieu_thu WHERE id = " + phieu.id()));
        assertEquals(dem("SELECT YEAR(NOW())"), phieu.nam());
    }

    @Test
    void taiKhoanBiKhoaKhongDuocInVaSoLanInGiuNguyen() throws SQLException {
        PhieuThu phieu = dao.lapPhieu(yc(quyNgheo, "25000"), thuNgan);
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE tai_khoan SET hoat_dong = FALSE "
                    + "WHERE id = " + thuNgan.id());
        }

        assertThrows(LoiTaiKhoanHetQuyen.class,
                () -> bienLaiDao.kiemTraNguoiIn(thuNgan));
        assertThrows(LoiTaiKhoanHetQuyen.class,
                () -> bienLaiDao.ghiNhanDaIn(phieu.id(), thuNgan));
        assertEquals(0, dem("SELECT so_lan_in FROM phieu_thu WHERE id = "
                + phieu.id()));
    }

    @Test
    void ac039_ac040_docDuLieuBienLaiVaDemSoLanIn() throws SQLException {
        PhieuThu phieu = dao.lapPhieu(yc(quyNgheo, "25000"), thuNgan);

        BienLai chuaIn = bienLaiDao.tim(phieu.id()).orElseThrow();
        assertEquals(phieu.soBienLai(), chuaIn.soBienLai());
        assertEquals("A-101", chuaIn.maCanHo());
        assertEquals("Nguyễn Văn A", chuaIn.tenChuHo());
        assertEquals("Test Admin", chuaIn.nguoiThu());
        assertEquals(phieu.thoiDiem(), chuaIn.thoiDiem());
        assertEquals("Quỹ vì người nghèo", chuaIn.cacKhoan().get(0)
                .tenKhoan());
        assertEquals(0, chuaIn.soLanIn());

        assertEquals(1, bienLaiDao.ghiNhanDaIn(phieu.id(), thuNgan));
        BienLai daIn = bienLaiDao.tim(phieu.id()).orElseThrow();
        assertEquals(1, daIn.soLanIn());
        assertEquals(2, bienLaiDao.ghiNhanDaIn(phieu.id(), thuNgan));
        assertEquals(2, bienLaiDao.tim(phieu.id()).orElseThrow().soLanIn());
    }

    @Test
    void ac108_bienLaiHienSoXeDaChot() {
        LocalDate thang = LocalDate.of(2026, 11, 1);
        int khoanXeId = new KhoanPhiDaoJdbc(nguon).them(new KhoanPhi(0,
                "Phí gửi xe máy", LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.THEO_XE_MAY, BigDecimal.valueOf(70000),
                thang, null, TrangThaiKhoanPhi.DANG_THU, null), thuNgan);
        PhaiNopDaoJdbc phaiNopDao = new PhaiNopDaoJdbc(nguon);
        phaiNopDao.ghiChot(thang, List.of(new PhaiNop(0, 0, hoId, "A-101",
                "Nguyễn Văn A", khoanXeId, "Phí gửi xe máy",
                CachTinhPhi.THEO_XE_MAY, new BigDecimal("70.00"),
                BigDecimal.valueOf(70000), 2, BigDecimal.valueOf(140000),
                BigDecimal.valueOf(140000), null, null, null, null)), thuNgan,
                "Công nợ tháng 11/2026", kq -> "Tạo phí gửi xe");
        PhaiNop phiXe = phaiNopDao.danhSachTheoThang(thang).get(0);
        PhieuThu phieu = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(khoanXeId, phiXe.id(),
                        phiXe.soTien())), HinhThucThanhToan.TIEN_MAT,
                "Nguyễn Văn A", null), thuNgan);

        assertEquals("Phí gửi xe máy – tháng 11/2026 (2 xe)",
                bienLaiDao.tim(phieu.id()).orElseThrow()
                        .cacKhoan().get(0).moTa());
    }

    @Test
    void phieuKhongThuTienKhongDuocGhiNhanIn() {
        PhieuThu phieu = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.dongGop(quyNgheo, BigDecimal.ZERO)), null,
                null, null), thuNgan);

        assertThrows(IllegalArgumentException.class,
                () -> bienLaiDao.ghiNhanDaIn(phieu.id(), thuNgan));
        assertEquals(0, bienLaiDao.tim(phieu.id()).orElseThrow().soLanIn());
    }

    @Test
    void ac023_phieuChi0dLaKhongDongVaKhongThuTien() throws SQLException {
        PhieuThu phieu = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.dongGop(quyNgheo, BigDecimal.ZERO)), null, null,
                null), thuNgan);

        assertNull(chu("SELECT hinh_thuc FROM phieu_thu WHERE id = "
                + phieu.id()));
        TrangThaiDongGop tt = dao.dongGopCuaHo(hoId).get(quyNgheo);
        assertTrue(tt.khongDong());
        assertTrue(!dao.dongGopCuaHo(hoId).containsKey(quyKhuyenHoc));
        assertTrue(new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0)
                .noiDung().startsWith("Quỹ vì người nghèo 0 đ "
                        + "(không đóng góp)"));
    }

    @Test
    void soBienLaiLienTucVaKhongTangKhiHoanTac() throws SQLException {
        PhieuThu p1 = dao.lapPhieu(yc(quyNgheo, "10000"), thuNgan);
        PhieuThuDaoJdbc daoLoi = new PhieuThuDaoJdbc(nguon, nhatKyLoi());

        assertThrows(LoiCsdl.class,
                () -> daoLoi.lapPhieu(yc(quyKhuyenHoc, "20000"), thuNgan));
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu"));
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet"));
        assertEquals(1, dem("SELECT so_cuoi FROM bo_dem_bien_lai WHERE nam = "
                + p1.nam()));

        PhieuThu p2 = dao.lapPhieu(yc(quyKhuyenHoc, "20000"), thuNgan);
        assertEquals(p1.so() + 1, p2.so());
    }

    @Test
    void giaDinh39_hoDaChuyenDiKhongGhiDongGop() throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE ho_gia_dinh SET trang_thai = "
                    + "'DA_CHUYEN_DI' WHERE id = " + hoId);
        }

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class,
                () -> dao.lapPhieu(yc(quyNgheo, "10000"), thuNgan));
        assertEquals(PhieuThuDaoJdbc.LOI_HO_DA_CHUYEN_DI, loi.getMessage());
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu"));
    }

    @Test
    void dongChungThuDuocKhoanPhaiNopVaCsdlChanThuTrung() throws SQLException {
        int khoanId = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "don_gia, tu_ngay) VALUES ('Phí dịch vụ', 'BAT_BUOC', "
                + "'THEO_DIEN_TICH', 5000, '" + HOM_NAY.withDayOfMonth(1)
                + "')");
        int dotId = chen("INSERT INTO dot_thu (thang, nguoi_chot) VALUES ('"
                + HOM_NAY.withDayOfMonth(1) + "', " + thuNgan.id() + ")");
        int pnId = chen("INSERT INTO phai_nop (dot_thu_id, ho_id, "
                + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, so_tien) "
                + "VALUES (" + dotId + ", " + hoId + ", " + khoanId
                + ", 70, 5000, 350000, 350000)");
        YeuCauLapPhieu thuPhi = new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(khoanId, pnId,
                        new BigDecimal("350000"))),
                HinhThucThanhToan.CHUYEN_KHOAN, null, null);

        PhieuThu phieu = dao.lapPhieu(thuPhi, thuNgan);
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet "
                + "WHERE phai_nop_id = " + pnId));
        // Giả định 34: thu lại khoản đã thu bị từ chối, báo số biên lai.
        IllegalStateException loi = assertThrows(IllegalStateException.class,
                () -> dao.lapPhieu(thuPhi, thuNgan));
        assertEquals("Khoản Phí dịch vụ tháng " + thang() + " đã được thu ở "
                + "phiếu " + phieu.soBienLai() + "."
                + PhieuThuDaoJdbc.TRA_CUU_LAI, loi.getMessage());
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu"));
    }

    @Test
    void giaDinh34_khoanPhaiNopHopLeThuDuocCungDongGop() throws SQLException {
        KhoanCuaHo k = taoKhoanPhaiNop(hoId, "350000");

        PhieuThu phieu = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(k.khoanId, k.pnId,
                        new BigDecimal("350000")),
                DongPhieuThu.dongGop(quyNgheo, new BigDecimal("20000"))),
                HinhThucThanhToan.TIEN_MAT, null, null), thuNgan);

        assertEquals(370000, dem("SELECT tong_tien FROM phieu_thu WHERE id = "
                + phieu.id()));
        assertEquals(phieu.id(), dem("SELECT phieu_thu_id FROM "
                + "phieu_thu_chi_tiet WHERE phai_nop_id = " + k.pnId));
    }

    @Test
    void giaDinh34_khoanCuaHoKhacBiTuChoiCaPhieu() throws SQLException {
        int hoKhac = new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(
                new YeuCauThemHo("B-202", LoaiCanHo.CAN_HO, 2,
                        new BigDecimal("50.00"), null, HOM_NAY.minusDays(30),
                        "Lê Văn C", HOM_NAY.minusYears(35), "NAM",
                        "001090000002"), thuNgan);
        KhoanCuaHo k = taoKhoanPhaiNop(hoKhac, "250000");

        IllegalStateException loi = assertThrows(IllegalStateException.class,
                () -> dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                        DongPhieuThu.dongGop(quyNgheo,
                                new BigDecimal("20000")),
                        DongPhieuThu.khoanPhaiNop(k.khoanId, k.pnId,
                                new BigDecimal("250000"))),
                        HinhThucThanhToan.TIEN_MAT, null, null), thuNgan));
        assertEquals("Khoản Phí dịch vụ tháng " + thang() + " không thuộc hộ "
                + "đang thu." + PhieuThuDaoJdbc.TRA_CUU_LAI, loi.getMessage());
        khongLuuGi();
    }

    @Test
    void giaDinh34_khacKhoanThuBiTuChoiCaPhieu() throws SQLException {
        KhoanCuaHo k = taoKhoanPhaiNop(hoId, "350000");
        int khoanKhac = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "don_gia, tu_ngay) VALUES ('Phí quản lý', 'BAT_BUOC', "
                + "'THEO_DIEN_TICH', 7000, '" + HOM_NAY.withDayOfMonth(1)
                + "')");

        IllegalStateException loi = assertThrows(IllegalStateException.class,
                () -> dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                        DongPhieuThu.khoanPhaiNop(khoanKhac, k.pnId,
                                new BigDecimal("350000"))),
                        HinhThucThanhToan.TIEN_MAT, null, null), thuNgan));
        assertEquals("Khoản Phí dịch vụ tháng " + thang() + " không khớp "
                + "khoản thu ghi trên phiếu." + PhieuThuDaoJdbc.TRA_CUU_LAI,
                loi.getMessage());
        khongLuuGi();
    }

    @Test
    void giaDinh34_soTienDaBiSuaBiTuChoiCaPhieu() throws SQLException {
        KhoanCuaHo k = taoKhoanPhaiNop(hoId, "350000");
        // Máy khác sửa số tiền (US-008) sau khi người thu đã tra cứu.
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE phai_nop SET so_tien = 300000 "
                    + "WHERE id = " + k.pnId);
        }

        IllegalStateException loi = assertThrows(IllegalStateException.class,
                () -> dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                        DongPhieuThu.khoanPhaiNop(k.khoanId, k.pnId,
                                new BigDecimal("350000"))),
                        HinhThucThanhToan.TIEN_MAT, null, null), thuNgan));
        assertEquals("Số tiền khoản Phí dịch vụ tháng " + thang()
                + " vừa đổi thành 300.000 đ." + PhieuThuDaoJdbc.TRA_CUU_LAI,
                loi.getMessage());
        khongLuuGi();
    }

    @Test
    void giaDinh29_haiMayCungGhi0dThiChiMotMayLuuDuoc() throws Exception {
        CountDownLatch xuatPhat = new CountDownLatch(1);
        ExecutorService haiMay = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> kq = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                kq.add(haiMay.submit(() -> {
                    xuatPhat.await();
                    try {
                        dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                                DongPhieuThu.dongGop(quyNgheo,
                                        BigDecimal.ZERO)),
                                null, null, null), thuNgan);
                        return true;
                    } catch (IllegalStateException daCo) {
                        assertEquals("Hộ đã có lần ghi cho Quỹ vì người nghèo "
                                + "nên không thể ghi 0 đ.",
                                daCo.getMessage());
                        return false;
                    }
                }));
            }
            xuatPhat.countDown();
            assertTrue(kq.get(0).get(30, TimeUnit.SECONDS)
                    ^ kq.get(1).get(30, TimeUnit.SECONDS));
        } finally {
            haiMay.shutdownNow();
        }
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu"));
    }

    @Test
    void tongTienVuotCotThiKhongLuuGi() throws SQLException {
        BigDecimal lon = new BigDecimal("999999999999");

        assertThrows(IllegalStateException.class, () -> dao.lapPhieu(
                new YeuCauLapPhieu(hoId, List.of(
                        DongPhieuThu.dongGop(quyNgheo, lon),
                        DongPhieuThu.dongGop(quyKhuyenHoc, lon)),
                        HinhThucThanhToan.TIEN_MAT, null, null), thuNgan));

        khongLuuGi();
    }

    /** Mã khoản thu và khoản phải nộp vừa tạo. */
    private record KhoanCuaHo(int khoanId, int pnId) {
    }

    /**
     * Tạo (hoặc dùng lại) khoản "Phí dịch vụ" và đợt thu tháng này, rồi
     * một khoản phải nộp của hộ với số tiền cho trước.
     */
    private KhoanCuaHo taoKhoanPhaiNop(int ho, String soTien)
            throws SQLException {
        int khoanId = dem("SELECT COALESCE(MAX(id), 0) FROM khoan_phi "
                + "WHERE ten = 'Phí dịch vụ'");
        if (khoanId == 0) {
            khoanId = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                    + "don_gia, tu_ngay) VALUES ('Phí dịch vụ', 'BAT_BUOC', "
                    + "'THEO_DIEN_TICH', 5000, '" + HOM_NAY.withDayOfMonth(1)
                    + "')");
        }
        int dotId = dem("SELECT COALESCE(MAX(id), 0) FROM dot_thu");
        if (dotId == 0) {
            dotId = chen("INSERT INTO dot_thu (thang, nguoi_chot) VALUES ('"
                    + HOM_NAY.withDayOfMonth(1) + "', " + thuNgan.id() + ")");
        }
        int pnId = chen("INSERT INTO phai_nop (dot_thu_id, ho_id, "
                + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, so_tien) "
                + "VALUES (" + dotId + ", " + ho + ", " + khoanId
                + ", 70, 5000, " + soTien + ", " + soTien + ")");
        return new KhoanCuaHo(khoanId, pnId);
    }

    private static String thang() {
        return String.format("%02d/%d", HOM_NAY.getMonthValue(),
                HOM_NAY.getYear());
    }

    /** Phiếu bị từ chối: không có phiếu, dòng nào, số biên lai không tăng. */
    private void khongLuuGi() throws SQLException {
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu"));
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet"));
        assertEquals(0, dem("SELECT COUNT(*) FROM bo_dem_bien_lai "
                + "WHERE so_cuoi > 0"));
    }

    @Test
    void ac033_thuTatCaMotPhieuVaCapNhatCongNo() throws SQLException {
        int dot = taoDot();
        int phiA = taoKhoanBatBuoc("Phí dịch vụ", 350000);
        int phiB = taoKhoanBatBuoc("Phí quản lý", 490000);
        int noA = taoPhaiNop(dot, phiA, 350000);
        int noB = taoPhaiNop(dot, phiB, 490000);

        PhieuThu p = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(phiA, noA,
                        new BigDecimal("350000")),
                DongPhieuThu.khoanPhaiNop(phiB, noB,
                        new BigDecimal("490000"))),
                HinhThucThanhToan.TIEN_MAT, null, null), thuNgan);

        assertEquals(0, new BigDecimal("840000").compareTo(p.tongTien()));
        assertEquals(HOM_NAY, p.thoiDiem().toLocalDate());
        assertEquals(2, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet "
                + "WHERE phieu_thu_id = " + p.id()));
        assertEquals(0, new TraCuuPhiDaoJdbc(nguon)
                .layKhoanNoTheoHo(hoId).size());
    }

    /** Khoản lưu "Thu hộ tiền điện" vào nhật ký bằng tên người dùng đọc. */
    @Test
    void nhatKyLapPhieuGhiTenKhoanNhuTrenManHinh() throws SQLException {
        int dien = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "tu_ngay) VALUES ('Thu hộ tiền điện', 'BAT_BUOC', "
                + "'THU_HO', '" + HOM_NAY.minusDays(40) + "')");
        int no = chen("INSERT INTO phai_nop (dot_thu_id, ho_id, "
                + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, so_tien) "
                + "VALUES (" + taoDot() + ", " + hoId + ", " + dien
                + ", 70, 0, 250000, 250000)");

        dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(dien, no,
                        new BigDecimal("250000"))),
                HinhThucThanhToan.TIEN_MAT, null, null), thuNgan);

        String noiDung = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0)
                .noiDung();
        assertTrue(noiDung.startsWith("Tiền điện 250.000 đ; "), noiDung);
        assertFalse(noiDung.contains("Thu hộ"), noiDung);
    }

    @Test
    void ac034_chiThuKhoanDuocChon() throws SQLException {
        int dot = taoDot();
        int phiA = taoKhoanBatBuoc("Phí dịch vụ", 350000);
        int phiB = taoKhoanBatBuoc("Phí quản lý", 490000);
        int noA = taoPhaiNop(dot, phiA, 350000);
        taoPhaiNop(dot, phiB, 490000);

        dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(phiA, noA,
                        new BigDecimal("350000"))),
                HinhThucThanhToan.TIEN_MAT, null, null), thuNgan);

        assertEquals(1, new TraCuuPhiDaoJdbc(nguon)
                .layKhoanNoTheoHo(hoId).size());
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet"));
    }

    @Test
    void khoanNoVuaSuaThiTuChoiVaKhongCapSoBienLai() throws SQLException {
        int dot = taoDot();
        int phi = taoKhoanBatBuoc("Phí dịch vụ", 350000);
        int no = taoPhaiNop(dot, phi, 350000);
        YeuCauLapPhieu yc = new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(phi, no,
                        new BigDecimal("350000"))),
                HinhThucThanhToan.TIEN_MAT, null, null);
        try (Connection kn = nguon.moKetNoi();
                Statement st = kn.createStatement()) {
            st.executeUpdate("UPDATE phai_nop SET so_tien = 360000 WHERE id = "
                    + no);
        }

        IllegalStateException loi = assertThrows(IllegalStateException.class,
                () -> dao.lapPhieu(yc, thuNgan));
        assertTrue(loi.getMessage().contains("vừa đổi thành"));
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu"));
        assertEquals(0, dem("SELECT COUNT(*) FROM bo_dem_bien_lai WHERE nam = "
                + LocalDate.now().getYear()));
    }

    @Test
    void ac033_gopKhoanBatBuocVaDongGopCungPhieu() throws SQLException {
        int dot = taoDot();
        int phi = taoKhoanBatBuoc("Phí dịch vụ", 350000);
        int no = taoPhaiNop(dot, phi, 350000);

        PhieuThu p = dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(phi, no,
                        new BigDecimal("350000")),
                DongPhieuThu.dongGop(quyNgheo, new BigDecimal("50000"))),
                HinhThucThanhToan.CHUYEN_KHOAN, null, null), thuNgan);

        assertEquals(0, new BigDecimal("400000").compareTo(p.tongTien()));
        assertEquals(2, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet "
                + "WHERE phieu_thu_id = " + p.id()));
    }

    @Test
    void haiMayThuCungKhoanChiMotPhieuDuocLap() throws Exception {
        int dot = taoDot();
        int phi = taoKhoanBatBuoc("Phí dịch vụ", 350000);
        int no = taoPhaiNop(dot, phi, 350000);
        YeuCauLapPhieu yc = new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(phi, no,
                        new BigDecimal("350000"))),
                HinhThucThanhToan.TIEN_MAT, null, null);
        CountDownLatch batDau = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> a = pool.submit(() -> thuSauKhiCho(batDau, yc));
            Future<Boolean> b = pool.submit(() -> thuSauKhiCho(batDau, yc));
            batDau.countDown();
            assertEquals(1, (a.get() ? 1 : 0) + (b.get() ? 1 : 0));
            assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu"));
        } finally {
            pool.shutdownNow();
        }
    }

    private boolean thuSauKhiCho(CountDownLatch batDau, YeuCauLapPhieu yc)
            throws InterruptedException {
        batDau.await();
        try {
            dao.lapPhieu(yc, thuNgan);
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    private int taoDot() throws SQLException {
        return chen("INSERT INTO dot_thu (thang, nguoi_chot) VALUES ('"
                + HOM_NAY.withDayOfMonth(1) + "', " + thuNgan.id() + ")");
    }

    private int taoKhoanBatBuoc(String ten, int soTien) throws SQLException {
        return chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, don_gia, "
                + "tu_ngay) VALUES ('" + ten + "', 'BAT_BUOC', "
                + "'THEO_DIEN_TICH', 5000, '" + HOM_NAY.withDayOfMonth(1)
                + "')");
    }

    private int taoPhaiNop(int dot, int phi, int soTien) throws SQLException {
        return chen("INSERT INTO phai_nop (dot_thu_id, ho_id, khoan_phi_id, "
                + "dien_tich, don_gia, so_tien_goc, so_tien) VALUES (" + dot
                + ", " + hoId + ", " + phi + ", 70, 5000, " + soTien + ", "
                + soTien + ")");
    }

    private YeuCauLapPhieu yc(int quy, String soTien) {
        return new YeuCauLapPhieu(hoId, List.of(DongPhieuThu.dongGop(quy,
                new BigDecimal(soTien))), HinhThucThanhToan.TIEN_MAT, null,
                null);
    }

    private int themQuy(String ten) throws SQLException {
        return chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, tu_ngay, "
                + "den_ngay) VALUES ('" + ten + "', 'TU_NGUYEN', "
                + "'KHONG_CO_DINH', '" + HOM_NAY.minusDays(5) + "', '"
                + HOM_NAY.plusDays(20) + "')");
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
                        Statement.RETURN_GENERATED_KEYS)) {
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

    private LocalDateTime thoiDiem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql);
                ResultSet kq = ps.executeQuery()) {
            kq.next();
            return kq.getTimestamp(1).toLocalDateTime();
        }
    }
}
