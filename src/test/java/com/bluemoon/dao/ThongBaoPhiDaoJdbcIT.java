package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.model.ThongBaoPhiHo;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.DangNhapService;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.ThongBaoPhiService;
import com.bluemoon.util.MatKhau;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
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
 * Thông báo phí trên MySQL thật (US-015, AC-044, AC-045, giả định 33, 35).
 */
class ThongBaoPhiDaoJdbcIT {

    private static final YearMonth THANG_10 = YearMonth.of(2026, 10);
    private static final YearMonth THANG_11 = YearMonth.of(2026, 11);
    private static final Clock GIUA_THANG_11 = Clock.fixed(
            Instant.parse("2026-11-15T03:00:00Z"),
            ZoneId.of("Asia/Ho_Chi_Minh"));
    private static final String MAT_KHAU = "ThongBaoPhi@1";

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final HoGiaDinhDaoJdbc hoDao = new HoGiaDinhDaoJdbc(nguon);
    private final KhoanPhiDaoJdbc khoanDao = new KhoanPhiDaoJdbc(nguon);
    private final DangNhapService dangNhap =
            new DangNhapService(new TaiKhoanDaoJdbc(nguon));

    private NguoiDung quanTri;
    private int hoA;
    private int hoB;
    private int hoC;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        taoQuanTriDangNhapDuoc();
        // Thông báo phí chỉ Quản trị viên dùng (phan-quyen.md).
        quanTri = dangNhap.dangNhap("quantri-test", MAT_KHAU);
        hoA = themHo("A-101", "72.50", "001");
        hoB = themHo("A-102", "100.00", "002");
        hoC = themHo("B-201", "80.00", "003");
        themKhoan("Phí dịch vụ", 5000);
        themKhoan("Phí quản lý", 7000);
    }

    @AfterEach
    void dangXuat() {
        dangNhap.dangXuat();
    }

    private void taoQuanTriDangNhapDuoc() throws SQLException {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_bam, "
                        + "ho_ten, vai_tro) VALUES ('quantri-test', ?, "
                        + "'Quản trị test', 'QUAN_TRI')")) {
            lenh.setString(1, MatKhau.bam(MAT_KHAU));
            lenh.executeUpdate();
        }
    }

    @Test
    void thongBaoLoaiKhoanDaThuKhoan0dVaHoDaChuyenDiKhiInTatCa() {
        ChotCongNoService chotService = new ChotCongNoService(hoDao, khoanDao,
                new PhuongTienDaoJdbc(nguon), new DotThuDaoJdbc(nguon),
                new PhaiNopDaoJdbc(nguon),
                GIUA_THANG_11);
        chotService.chot(THANG_10);
        chotService.chot(THANG_11);

        // Hộ A-101: đóng hết tháng 10 và miễn hết tháng 11 -> không còn nợ.
        PhieuThuDaoJdbc phieuDao = new PhieuThuDaoJdbc(nguon);
        List<DongPhieuThu> dongA10 = chotService.danhSachPhaiNop(THANG_10)
                .stream().filter(p -> p.hoId() == hoA)
                .map(p -> DongPhieuThu.khoanPhaiNop(
                        p.khoanPhiId(), p.id(), p.soTien()))
                .toList();
        phieuDao.lapPhieu(new YeuCauLapPhieu(hoA, dongA10,
                HinhThucThanhToan.TIEN_MAT, "Chủ hộ A-101", null), quanTri);
        for (PhaiNop pn : chotService.danhSachPhaiNop(THANG_11)) {
            if (pn.hoId() == hoA) {
                chotService.suaSoTien(pn.id(), BigDecimal.ZERO, "Miễn phí");
            }
        }

        // Hộ A-102: đóng Phí dịch vụ tháng 10, còn Phí quản lý tháng 10 và cả
        // 2 khoản tháng 11.
        PhaiNop dvB10 = chotService.danhSachPhaiNop(THANG_10).stream()
                .filter(p -> p.hoId() == hoB
                        && p.tenKhoanPhi().equals("Phí dịch vụ"))
                .findFirst().orElseThrow();
        phieuDao.lapPhieu(new YeuCauLapPhieu(hoB, List.of(
                DongPhieuThu.khoanPhaiNop(
                        dvB10.khoanPhiId(), dvB10.id(), dvB10.soTien())),
                HinhThucThanhToan.CHUYEN_KHOAN, "Chủ hộ A-102", null),
                quanTri);

        // Hộ B-201: chuyển đi khi vẫn còn nợ (giả định 35).
        hoDao.chuyenDi(hoC, quanTri);

        ThongBaoPhiService tbService = new ThongBaoPhiService(hoDao,
                new DotThuDaoJdbc(nguon), new ThongBaoPhiDaoJdbc(nguon));

        assertEquals(List.of(THANG_11, THANG_10),
                tbService.danhSachThangDaChot());

        // AC-045: hộ A-101 không còn khoản cần đóng.
        assertThrows(LoiNghiepVu.class,
                () -> tbService.taoThongBaoChoHo(THANG_11, hoA));

        // AC-044: hộ A-102 có 2 khoản tháng 11 (1.200.000) + 1 khoản tháng 10
        // (700.000) = 1.900.000 đ.
        ThongBaoPhiHo tbB = tbService.taoThongBaoChoHo(THANG_11, hoB);
        assertEquals(2, tbB.cacKhoanThangNay().size());
        assertEquals(1, tbB.cacKhoanNoTruoc().size());
        assertEquals(0, new BigDecimal("1900000").compareTo(tbB.tongCanDong()));

        // Giả định 35: In cho tất cả chỉ gồm hộ đang ở còn nợ (A-102).
        List<ThongBaoPhiHo> tatCa = tbService.taoThongBaoTatCa(THANG_11);
        assertEquals(1, tatCa.size());
        assertEquals("A-102", tatCa.get(0).maCanHo());

        // Hộ đã chuyển đi vẫn in riêng được.
        ThongBaoPhiHo tbC = tbService.taoThongBaoChoHo(THANG_11, hoC);
        assertEquals(false, tbC.dangO());
        assertEquals(4, tbC.cacKhoanThangNay().size()
                + tbC.cacKhoanNoTruoc().size());
    }

    @Test
    void khoanDaSuaTienGiuSoGocDeInTrenThongBao() {
        ChotCongNoService chot = new ChotCongNoService(hoDao, khoanDao,
                new PhuongTienDaoJdbc(nguon), new DotThuDaoJdbc(nguon),
                new PhaiNopDaoJdbc(nguon), GIUA_THANG_11);
        chot.chot(THANG_10);
        PhaiNop khoan = chot.danhSachPhaiNop(THANG_10).stream()
                .filter(p -> p.hoId() == hoA).findFirst().orElseThrow();
        chot.suaSoTien(khoan.id(), new BigDecimal("100000"), "Miễn giảm");

        var cacDong = new ThongBaoPhiDaoJdbc(nguon)
                .layKhoanChuaDongCuaHoDenThang(hoA, THANG_11.atDay(1));

        assertEquals(1, cacDong.stream().filter(d -> d.daDieuChinh())
                .count());
        var daSua = cacDong.stream().filter(d -> d.daDieuChinh())
                .findFirst().orElseThrow();
        assertEquals(0, khoan.soTienGoc().compareTo(daSua.soTienGoc()));
        assertEquals(0, new BigDecimal("100000").compareTo(daSua.soTien()));
    }

    @Test
    void ac108_thongBaoHienSoXeDaLuuKhiChotCongNo() {
        khoanDao.them(new KhoanPhi(0, "Phí gửi xe máy",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_XE_MAY,
                BigDecimal.valueOf(70000), LocalDate.of(2026, 1, 1), null,
                TrangThaiKhoanPhi.DANG_THU, null), quanTri);
        PhuongTienDaoJdbc phuongTienDao = new PhuongTienDaoJdbc(nguon);
        phuongTienDao.them(new PhuongTien(0, hoA, null,
                LoaiPhuongTien.XE_MAY, "29B111111",
                LocalDate.of(2026, 10, 1), null), quanTri);
        phuongTienDao.them(new PhuongTien(0, hoA, null,
                LoaiPhuongTien.XE_MAY, "29B222222",
                LocalDate.of(2026, 11, 1), null), quanTri);
        ChotCongNoService chotService = new ChotCongNoService(hoDao, khoanDao,
                phuongTienDao, new DotThuDaoJdbc(nguon),
                new PhaiNopDaoJdbc(nguon), GIUA_THANG_11);

        chotService.chot(THANG_11);

        var mucPhiXe = new ThongBaoPhiDaoJdbc(nguon)
                .layKhoanChuaDongCuaHoDenThang(hoA, THANG_11.atDay(1))
                .stream()
                .filter(m -> m.cachTinh() == CachTinhPhi.THEO_XE_MAY)
                .findFirst().orElseThrow();
        assertEquals("Phí gửi xe máy", mucPhiXe.tenKhoanPhi());
        assertEquals(2, mucPhiXe.soLuong());
    }

    private int themHo(String ma, String dienTich, String cccd) {
        return hoDao.themHoGiaDinh(new YeuCauThemHo(ma, LoaiCanHo.CAN_HO, 1,
                new BigDecimal(dienTich), "0912345678",
                LocalDate.of(2026, 1, 1), "Chủ hộ " + ma,
                LocalDate.of(1980, 1, 1), "NAM", "001090000" + cccd), quanTri);
    }

    private void themKhoan(String ten, long donGia) {
        khoanDao.them(new KhoanPhi(0, ten, LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.THEO_DIEN_TICH, BigDecimal.valueOf(donGia),
                LocalDate.of(2026, 1, 1), null, TrangThaiKhoanPhi.DANG_THU,
                null));
    }
}
