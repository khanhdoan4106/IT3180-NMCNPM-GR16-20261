package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.LoaiLoiCsdl;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDao;
import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KetQuaChotCongNo;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauThemHo;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Nghiệp vụ chốt công nợ (US-009, UC014) với DAO giả. */
class ChotCongNoServiceTest {

    private static final YearMonth THANG_11 = YearMonth.of(2026, 11);
    private static final Clock GIUA_THANG_11 = Clock.fixed(
            Instant.parse("2026-11-15T03:00:00Z"),
            ZoneId.of("Asia/Ho_Chi_Minh"));

    private HoGia hoDao;
    private KhoanGia khoanDao;
    private PhuongTienGia phuongTienDao;
    private PhaiNopGia phaiNopDao;
    private ChotCongNoService service;

    @BeforeEach
    void datLai() {
        hoDao = new HoGia();
        khoanDao = new KhoanGia();
        phuongTienDao = new PhuongTienGia();
        phaiNopDao = new PhaiNopGia();
        service = new ChotCongNoService(hoDao, khoanDao, phuongTienDao,
                phaiNopDao, phaiNopDao, GIUA_THANG_11);
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        khoanDao.batBuoc(10, "Phí dịch vụ", 5000);
        khoanDao.batBuoc(11, "Phí quản lý", 7000);
        khoanDao.ds.add(new KhoanPhi(12, "Quỹ vì người nghèo",
                LoaiKhoanPhi.TU_NGUYEN, CachTinhPhi.CO_DINH_THEO_HO,
                BigDecimal.valueOf(50000), LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30), TrangThaiKhoanPhi.DANG_THU,
                null));
    }

    @AfterEach
    void ketThuc() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void ac027_taoKhoanChoMoiHoDangOVaMoiKhoanBatBuoc() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        hoDao.them(2, "A-102", "100.00", LocalDate.of(2026, 11, 20));

        KetQuaChotCongNo kq = service.chot(THANG_11);

        assertEquals(2, kq.soHoCoKhoanMoi());
        assertEquals(4, kq.soKhoanTaoMoi());
        assertEquals(0, kq.soKhoanBoQua());
        assertEquals(LocalDate.of(2026, 11, 1), kq.thang());
        // 72,5 × 5.000 + 72,5 × 7.000 + 100 × 5.000 + 100 × 7.000
        assertEquals(0, new BigDecimal("2070000").compareTo(kq.tongTien()));
        assertTrue(kq.danhSachCanhBao().isEmpty());
        assertEquals(0, new BigDecimal("362500")
                .compareTo(phaiNopDao.tien(1, 10)));
        assertEquals(0, new BigDecimal("507500")
                .compareTo(phaiNopDao.tien(1, 11)));
        // Khoản tự nguyện không tạo công nợ (giả định 16).
        assertTrue(phaiNopDao.luu.stream()
                .noneMatch(p -> p.khoanPhiId() == 12));
        assertEquals(List.of("Công nợ tháng 11/2026 | Tạo 4 khoản phải nộp "
                + "cho 2 hộ, 2.070.000 đ"), phaiNopDao.nhatKy);
    }

    @Test
    void ac028_chotLaiCungThangKhongTaoTrung() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);

        KetQuaChotCongNo lan2 = service.chot(THANG_11);

        assertEquals(0, lan2.soKhoanTaoMoi());
        assertEquals(2, lan2.soKhoanBoQua());
        assertEquals(2, phaiNopDao.luu.size());
        assertEquals(1, phaiNopDao.nhatKy.size());
    }

    @Test
    void chotLaiChiBoSungHoMoiChuyenDen() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        hoDao.them(2, "A-102", "60.00", LocalDate.of(2026, 11, 25));

        KetQuaChotCongNo lan2 = service.chot(THANG_11);

        assertEquals(2, lan2.soKhoanTaoMoi());
        assertEquals(2, lan2.soKhoanBoQua());
        assertEquals(4, phaiNopDao.luu.size());
        assertTrue(phaiNopDao.nhatKy.get(1).endsWith(
                "chốt bổ sung, giữ nguyên 2 khoản đã có"));
    }

    @Test
    void ac106_tinhTheoSoXeVaLuuSoLuongDaChot() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        hoDao.them(2, "A-102", "80.00", LocalDate.of(2025, 1, 1));
        khoanDao.theoXe(20, "Phí xe máy", CachTinhPhi.THEO_XE_MAY, 70000);
        khoanDao.theoXe(21, "Phí ô tô", CachTinhPhi.THEO_O_TO, 1200000);
        phuongTienDao.ds.add(new PhuongTien(1, 1, "A-101",
                LoaiPhuongTien.XE_MAY, "29A11111",
                LocalDate.of(2026, 11, 1), null));
        phuongTienDao.ds.add(new PhuongTien(2, 1, "A-101",
                LoaiPhuongTien.XE_MAY, "29A22222",
                LocalDate.of(2026, 11, 30), null));
        phuongTienDao.ds.add(new PhuongTien(3, 1, "A-101",
                LoaiPhuongTien.O_TO, "30A33333",
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 11, 1)));

        service.chot(THANG_11);

        PhaiNop xeMay = phaiNopDao.luu.stream()
                .filter(p -> p.khoanPhiId() == 20).findFirst().orElseThrow();
        PhaiNop oTo = phaiNopDao.luu.stream()
                .filter(p -> p.khoanPhiId() == 21).findFirst().orElseThrow();
        assertEquals(2, xeMay.soLuong());
        assertEquals(0, new BigDecimal("140000")
                .compareTo(xeMay.soTienGoc()));
        assertEquals(1, oTo.soLuong());
        assertEquals(0, new BigDecimal("1200000")
                .compareTo(oTo.soTienGoc()));
        assertTrue(phaiNopDao.luu.stream()
                .noneMatch(p -> p.hoId() == 2 && p.khoanPhiId() >= 20));
    }

    private void xe(int id, int hoId, LoaiPhuongTien loai, String bienSo) {
        phuongTienDao.ds.add(new PhuongTien(id, hoId, "A-10" + hoId, loai,
                bienSo, LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 20)));
    }

    private long soTienKhoan(int khoanId) {
        return phaiNopDao.luu.stream().filter(p -> p.khoanPhiId() == khoanId)
                .mapToLong(p -> p.soTien().longValueExact()).sum();
    }

    private void haiHoVaPhiGuiXe() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        hoDao.them(2, "A-102", "80.00", LocalDate.of(2025, 1, 1));
        khoanDao.theoXe(20, "Phí xe máy", CachTinhPhi.THEO_XE_MAY, 70000);
        khoanDao.theoXe(21, "Phí ô tô", CachTinhPhi.THEO_O_TO, 1200000);
    }

    @Test
    void ngungRoiDangKyLaiCungXeTrongThangChiTinhMotLan() {
        haiHoVaPhiGuiXe();
        xe(1, 1, LoaiPhuongTien.XE_MAY, "29A11111");
        xe(2, 1, LoaiPhuongTien.XE_MAY, "29A11111");

        service.chot(THANG_11);

        assertEquals(70000, soTienKhoan(20));
        assertEquals(0, soTienKhoan(21));
    }

    @Test
    void dangKyNhamLoaiXeThiTinhTheoLanDangKyMoiNhat() {
        haiHoVaPhiGuiXe();
        xe(2, 1, LoaiPhuongTien.O_TO, "30A11111");
        xe(1, 1, LoaiPhuongTien.XE_MAY, "30A11111");

        service.chot(THANG_11);

        assertEquals(0, soTienKhoan(20));
        assertEquals(1200000, soTienKhoan(21));
    }

    @Test
    void haiBienSoKhacNhauTinhHaiXe() {
        haiHoVaPhiGuiXe();
        xe(1, 1, LoaiPhuongTien.XE_MAY, "29A11111");
        xe(2, 1, LoaiPhuongTien.XE_MAY, "29A22222");

        service.chot(THANG_11);

        assertEquals(140000, soTienKhoan(20));
    }

    /** Giả định 62: xe chuyển hộ giữa tháng tính ở cả hai hộ. */
    @Test
    void xeChuyenHoGiuaThangTinhOCaHaiHo() {
        haiHoVaPhiGuiXe();
        xe(1, 1, LoaiPhuongTien.XE_MAY, "29A11111");
        xe(2, 2, LoaiPhuongTien.XE_MAY, "29A11111");

        service.chot(THANG_11);

        assertEquals(0, new BigDecimal("70000")
                .compareTo(phaiNopDao.tien(1, 20)));
        assertEquals(0, new BigDecimal("70000")
                .compareTo(phaiNopDao.tien(2, 20)));
    }

    @Test
    void ac106_chotLaiGiuNguyenSoLuongDaLuu() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        khoanDao.theoXe(20, "Phí xe máy", CachTinhPhi.THEO_XE_MAY, 70000);
        phuongTienDao.ds.add(new PhuongTien(1, 1, "A-101",
                LoaiPhuongTien.XE_MAY, "29A11111",
                LocalDate.of(2026, 11, 1), null));
        service.chot(THANG_11);
        phuongTienDao.ds.clear();

        KetQuaChotCongNo lan2 = service.chot(THANG_11);

        assertEquals(2, lan2.soKhoanBoQua());
        PhaiNop phiXe = phaiNopDao.luu.stream()
                .filter(p -> p.khoanPhiId() == 20).findFirst().orElseThrow();
        assertEquals(3, phaiNopDao.luu.size());
        assertEquals(1, phiXe.soLuong());
    }

    @Test
    void chotLaiChiDemHoCoKhoanMoi() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        hoDao.them(2, "A-102", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        hoDao.them(3, "A-103", "72.50", LocalDate.of(2025, 1, 1));

        KetQuaChotCongNo kq = service.chot(THANG_11);

        assertEquals(2, kq.soKhoanTaoMoi());
        assertEquals(1, kq.soHoCoKhoanMoi());
        assertEquals(4, kq.soKhoanBoQua());

        KetQuaChotCongNo lan3 = service.chot(THANG_11);
        assertEquals(0, lan3.soHoCoKhoanMoi());
    }

    @Test
    void ac029_hoChuaCoDienTichBiBoQuaVaCanhBao() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        hoDao.ds.add(new HoGiaDinh(2, "A-102", LoaiCanHo.CAN_HO, 1, null,
                "Chủ hộ", null, 1, LocalDate.of(2025, 1, 1)));

        KetQuaChotCongNo kq = service.chot(THANG_11);

        assertEquals(1, kq.soHoCoKhoanMoi());
        assertEquals(2, kq.soKhoanTaoMoi());
        assertEquals(List.of("Hộ A-102 chưa có diện tích, đã bỏ qua."),
                kq.danhSachCanhBao());
        assertTrue(phaiNopDao.luu.stream().noneMatch(p -> p.hoId() == 2));
    }

    @Test
    void giaDinh32_chotBuThangCuChiTinhHoVaKhoanCoTrongThang() {
        hoDao.them(1, "A-101", "50.00", LocalDate.of(2026, 8, 31));
        hoDao.them(2, "A-102", "50.00", LocalDate.of(2026, 9, 1));
        khoanDao.ds.add(new KhoanPhi(13, "Phí gửi xe", LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.THEO_DIEN_TICH, BigDecimal.valueOf(3000),
                LocalDate.of(2026, 10, 1), null, TrangThaiKhoanPhi.DANG_THU,
                null));
        khoanDao.ds.add(new KhoanPhi(14, "Phí cũ", LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.THEO_DIEN_TICH, BigDecimal.valueOf(3000),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 7, 31),
                TrangThaiKhoanPhi.DA_DONG, null));

        KetQuaChotCongNo kq = service.chot(YearMonth.of(2026, 8));

        assertEquals(1, kq.soHoCoKhoanMoi());
        assertEquals(2, kq.soKhoanTaoMoi());
        assertTrue(phaiNopDao.luu.stream().allMatch(p -> p.hoId() == 1
                && (p.khoanPhiId() == 10 || p.khoanPhiId() == 11)));
    }

    @Test
    void khoanGuiXeVaThuHoKhongTinhTheoDienTich() {
        khoanDao.ds.add(new KhoanPhi(20, "Phí gửi xe máy",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_XE_MAY,
                BigDecimal.valueOf(70000), LocalDate.of(2026, 1, 1), null,
                TrangThaiKhoanPhi.DANG_THU, null));
        khoanDao.ds.add(new KhoanPhi(21, "Thu hộ tiền điện",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THU_HO, null,
                LocalDate.of(2026, 1, 1), null, TrangThaiKhoanPhi.DANG_THU,
                null));
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));

        service.chot(THANG_11);

        assertTrue(phaiNopDao.luu.stream()
                .noneMatch(p -> p.khoanPhiId() >= 20));
    }

    @Test
    void khongCoKhoanBatBuocThiBaoLoiVaKhongGhi() {
        khoanDao.ds.removeIf(k -> k.loai() == LoaiKhoanPhi.BAT_BUOC);
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.chot(THANG_11));
        assertEquals("Chưa có khoản thu bắt buộc cho tháng 11/2026.",
                loi.getMessage());
        assertEquals(0, phaiNopDao.soLanGhi);
    }

    @Test
    void khongCoHoDangOThiKhongTaoDotThu() {
        KetQuaChotCongNo kq = service.chot(THANG_11);

        assertEquals(0, kq.soKhoanTaoMoi());
        assertEquals(0, phaiNopDao.soLanGhi);
        assertEquals(List.of("Không có hộ nào được tạo khoản phải nộp "
                + "tháng 11/2026."), kq.danhSachCanhBao());
    }

    @Test
    void thangChuaToiHoacChuaChonBiChan() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));

        assertThrows(LoiNghiepVu.class,
                () -> service.chot(YearMonth.of(2026, 12)));
        assertThrows(LoiNghiepVu.class, () -> service.chot(null));
        assertEquals(0, phaiNopDao.soLanGhi);
    }

    @Test
    void giaDinh51_thuQuyDuocChot() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));

        assertEquals(2, service.chot(THANG_11).soKhoanTaoMoi());
        assertEquals(2, phaiNopDao.nguoiChot);
    }

    @Test
    void chuaDangNhapBiTuChoiTruocKhiDocGhi() {
        PhienDangNhap.ketThuc();
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));

        assertThrows(LoiKhongCoQuyen.class, () -> service.chot(THANG_11));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.xemDotThu(THANG_11));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.danhSachPhaiNop(THANG_11));
        assertEquals(0, hoDao.soLanDoc);
        assertEquals(0, phaiNopDao.soLanGhi);
    }

    @Test
    void xemDotThuVaDanhSachSauKhiChot() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        assertTrue(service.xemDotThu(THANG_11).isEmpty());

        service.chot(THANG_11);

        assertTrue(service.xemDotThu(THANG_11).isPresent());
        assertEquals(2, service.danhSachPhaiNop(THANG_11).size());
        assertTrue(service.danhSachPhaiNop(YearMonth.of(2026, 10)).isEmpty());
    }

    @Test
    void giaDinh15_nhacChotKhiThangHienTaiChuaChot() {
        assertEquals(List.of(THANG_11), service.cacThangChuaChot());

        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        assertEquals(List.of(THANG_11), service.cacThangChuaChot());
        assertEquals("Công nợ tháng 11/2026 chưa được chốt.",
                ChotCongNoService.cauNhacChot(service.cacThangChuaChot()));
    }

    @Test
    void giaDinh15_daChotThangHienTaiThiKhongNhac() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);

        assertTrue(service.cacThangChuaChot().isEmpty());
    }

    @Test
    void giaDinh84_nhacCaThangBiBoQuenSauLanChotDauTien() {
        phaiNopDao.daChot = List.of(YearMonth.of(2026, 10),
                YearMonth.of(2026, 8));

        assertEquals(List.of(YearMonth.of(2026, 9), THANG_11),
                service.cacThangChuaChot());
        assertEquals("Công nợ tháng 09/2026, 11/2026 chưa được chốt.",
                ChotCongNoService.cauNhacChot(service.cacThangChuaChot()));
    }

    @Test
    void giaDinh84_chiNhacSauThangGanNhat() {
        phaiNopDao.daChot = List.of(THANG_11, YearMonth.of(2025, 1));

        assertEquals(List.of(YearMonth.of(2026, 6), YearMonth.of(2026, 7),
                YearMonth.of(2026, 8), YearMonth.of(2026, 9),
                YearMonth.of(2026, 10)), service.cacThangChuaChot());
    }

    @Test
    void giaDinh15_khongCoQuyenThiKhongNhacVaKhongDoc() {
        PhienDangNhap.ketThuc();

        assertTrue(service.cacThangChuaChot().isEmpty());
        assertEquals(0, phaiNopDao.soLanDocDot);
    }

    @Test
    void giaDinh15_loiCsdlThiAnNhacKhongNemLoi() {
        phaiNopDao.loiDoc = true;

        assertTrue(service.cacThangChuaChot().isEmpty());
        assertEquals(1, phaiNopDao.soLanDocDot);
    }

    @Test
    void soTienLamTronDenDong() {
        assertEquals(new BigDecimal("362823"), ChotCongNoService.tinhTien(
                new BigDecimal("72.55"), new BigDecimal("5001")));
    }

    @Test
    void ac025_suaSoTienLuuGiaTriMoiVaGiuSoTienGoc() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        PhaiNop truoc = phaiNopDao.luu.get(0);

        PhaiNop sau = service.suaSoTien(truoc.id(), new BigDecimal("300000"),
                "  Giảm phí  ");

        assertEquals(0, new BigDecimal("300000").compareTo(sau.soTien()));
        assertEquals(0, new BigDecimal("362500").compareTo(sau.soTienGoc()));
        assertEquals(1, sau.nguoiSua());
        assertEquals("Giảm phí", sau.ghiChu());
        assertEquals("Hộ A-101 – Phí dịch vụ (11/2026) | "
                + "Sửa số tiền từ 362.500 đ thành 300.000 đ (số tiền "
                + "ban đầu 362.500 đ); "
                + "ghi chú: Giảm phí", phaiNopDao.nhatKy.get(1));
    }

    @Test
    void giaDinh33_suaVe0dVaSuaLaiLonHon0d() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();

        PhaiNop mien = service.suaSoTien(id, BigDecimal.ZERO,
                "Hộ khó khăn");
        assertEquals(0, BigDecimal.ZERO.compareTo(mien.soTien()));
        assertEquals(0, new BigDecimal("362500").compareTo(mien.soTienGoc()));

        PhaiNop thuLai = service.suaSoTien(id, new BigDecimal("250000"), "   ");
        assertEquals(0, new BigDecimal("250000").compareTo(thuLai.soTien()));
        assertEquals(0, new BigDecimal("362500").compareTo(
                thuLai.soTienGoc()));
        assertEquals(null, thuLai.ghiChu());
    }

    @Test
    void giaDinh74_giamTienPhaiGhiLyDo() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();
        int nhatKyTruoc = phaiNopDao.nhatKy.size();

        for (String lyDo : new String[] {null, "", "   "}) {
            LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                    () -> service.suaSoTien(id, new BigDecimal("362499"),
                            lyDo));
            assertEquals("Vui lòng ghi lý do khi giảm số tiền phải nộp.",
                    loi.loiCua(ChotCongNoService.O.GHI_CHU));
        }
        assertEquals(nhatKyTruoc, phaiNopDao.nhatKy.size());
        assertEquals(0, new BigDecimal("362500").compareTo(
                phaiNopDao.luu.get(0).soTien()));

        // Tăng tiền thì không bắt buộc; mốc so là số đang lưu.
        service.suaSoTien(id, new BigDecimal("400000"), null);
        assertThrows(LoiNhapLieu.class, () -> service.suaSoTien(
                id, new BigDecimal("380000"), null));
    }

    @Test
    void chiDoiGhiChuThiNhatKyKhongGhiSuaSoTien() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();

        service.suaSoTien(id, new BigDecimal("362500"), "Hẹn tuần sau");
        String nhatKy = phaiNopDao.nhatKy.get(phaiNopDao.nhatKy.size() - 1);
        assertTrue(nhatKy.endsWith("Sửa ghi chú, giữ số tiền 362.500 đ; "
                + "ghi chú: Hẹn tuần sau"), nhatKy);

        int soDong = phaiNopDao.nhatKy.size();
        service.suaSoTien(id, new BigDecimal("362500"), " Hẹn tuần sau ");
        assertEquals(soDong, phaiNopDao.nhatKy.size());
    }

    @Test
    void hoChuyenDenSauThangChotDuocNeuTrongKetQua() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        hoDao.them(2, "A-102", "72.50", LocalDate.of(2026, 12, 1));
        hoDao.them(3, "A-103", "72.50", LocalDate.of(2030, 1, 1));

        KetQuaChotCongNo kq = service.chot(THANG_11);

        assertEquals(1, kq.soHoCoKhoanMoi());
        assertEquals(List.of("Bỏ qua 2 hộ có ngày chuyển đến sau tháng "
                + "11/2026: A-102, A-103."), kq.danhSachCanhBao());
        assertTrue(phaiNopDao.nhatKy.get(0).endsWith(
                "; bỏ qua 2 hộ chuyển đến sau tháng này"),
                phaiNopDao.nhatKy.get(0));
    }

    @Test
    void giaDinh51_thuQuyDuocSuaSoTien() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));

        PhaiNop sau = service.suaSoTien(id, new BigDecimal("200000"),
                "Giảm phí");

        assertEquals(2, sau.nguoiSua());
        assertEquals(0, new BigDecimal("200000").compareTo(sau.soTien()));
    }

    @Test
    void chuaDangNhapBiTuChoiKhiSuaSoTien() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();
        PhienDangNhap.ketThuc();

        assertThrows(LoiKhongCoQuyen.class, () -> service.suaSoTien(
                id, BigDecimal.ZERO, null));
        assertEquals(0, phaiNopDao.soLanSua);
    }

    @Test
    void suaSoTienKhongHopLeBiTuChoi() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();

        assertThrows(LoiNghiepVu.class, () -> service.suaSoTien(
                0, BigDecimal.ZERO, null));
        assertThrows(LoiNghiepVu.class, () -> service.suaSoTien(
                999, BigDecimal.ZERO, null));

        LoiNhapLieu loiRong = assertThrows(LoiNhapLieu.class,
                () -> service.suaSoTien(id, null, null));
        assertTrue(loiRong.loiCua(ChotCongNoService.O.SO_TIEN) != null);

        LoiNhapLieu loiAm = assertThrows(LoiNhapLieu.class,
                () -> service.suaSoTien(id, new BigDecimal("-1"), null));
        assertTrue(loiAm.loiCua(ChotCongNoService.O.SO_TIEN) != null);

        LoiNhapLieu loiLe = assertThrows(LoiNhapLieu.class,
                () -> service.suaSoTien(id, new BigDecimal("100.5"), null));
        assertTrue(loiLe.loiCua(ChotCongNoService.O.SO_TIEN) != null);

        LoiNhapLieu loiGhiChu = assertThrows(LoiNhapLieu.class,
                () -> service.suaSoTien(id, BigDecimal.ZERO,
                        "a".repeat(201)));
        assertTrue(loiGhiChu.loiCua(ChotCongNoService.O.GHI_CHU) != null);
        assertEquals(0, phaiNopDao.soLanSua);
    }

    @Test
    void ac026_khoanDaCoThanhToanBiTuChoiVaYeuCauHuyPhieuTruoc() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();
        phaiNopDao.daThu.put(id, "PT-2026-00001");

        LoiNghiepVu loiKiemTra = assertThrows(LoiNghiepVu.class,
                () -> service.kiemTraDuocSuaSoTien(id));
        assertTrue(loiKiemTra.getMessage().contains("PT-2026-00001"));
        assertTrue(loiKiemTra.getMessage().contains("hủy phiếu thu trước"));

        LoiNghiepVu loiSua = assertThrows(LoiNghiepVu.class,
                () -> service.suaSoTien(id, BigDecimal.ZERO, "Thử sửa"));
        assertTrue(loiSua.getMessage().contains("PT-2026-00001"));
        assertEquals(0, new BigDecimal("362500").compareTo(
                phaiNopDao.luu.get(0).soTien()));
        assertEquals(1, phaiNopDao.nhatKy.size());
    }

    @Test
    void ac026_sauKhiHuyPhieuThuDuocSuaLai() {
        hoDao.them(1, "A-101", "72.50", LocalDate.of(2025, 1, 1));
        service.chot(THANG_11);
        int id = phaiNopDao.luu.get(0).id();
        phaiNopDao.daThu.put(id, "PT-2026-00001");
        phaiNopDao.daThu.remove(id);

        service.kiemTraDuocSuaSoTien(id);
        PhaiNop sau = service.suaSoTien(id, new BigDecimal("100000"),
                "Sau hủy phiếu");
        assertEquals(0, new BigDecimal("100000").compareTo(sau.soTien()));
    }

    /** Hộ giả: chỉ đọc danh sách hộ đang ở. */
    private static final class HoGia implements HoGiaDinhDao {
        private final List<HoGiaDinh> ds = new ArrayList<>();
        private int soLanDoc;

        void them(int id, String ma, String dienTich, LocalDate den) {
            ds.add(new HoGiaDinh(id, ma, LoaiCanHo.CAN_HO, 1,
                    new BigDecimal(dienTich), "Chủ hộ " + ma, null, 1, den));
        }

        @Override
        public boolean suaHo(com.bluemoon.model.YeuCauSuaHo yeuCau,
                NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean doiNgayDenTruocNgaySinhChuHo(int hoId,
                LocalDate ngayMoi) {
            return false;
        }

        @Override
        public java.util.Optional<YearMonth> thangChotGanNhat(int hoId) {
            return java.util.Optional.empty();
        }

        @Override
        public List<HoGiaDinh> layDanhSachDangO() {
            soLanDoc++;
            return new ArrayList<>(ds);
        }

        @Override
        public boolean tonTaiMaCanHoDangO(String maCanHo) {
            return false;
        }

        @Override
        public boolean tonTaiCccdDangO(String soCccd) {
            return false;
        }

        @Override
        public int themHoGiaDinh(YeuCauThemHo yeuCau, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<HoGiaDinh> layDanhSachDaChuyenDi() {
            return List.of();
        }

        @Override
        public BigDecimal tongNoCuaHo(int hoId) {
            return BigDecimal.ZERO;
        }

        @Override
        public int chuyenDi(int hoId, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }
    }

    /** Khoản phí giả: chỉ đọc danh sách. */
    private static final class KhoanGia implements KhoanPhiDao {
        private final List<KhoanPhi> ds = new ArrayList<>();

        void batBuoc(int id, String ten, long donGia) {
            ds.add(new KhoanPhi(id, ten, LoaiKhoanPhi.BAT_BUOC,
                    CachTinhPhi.THEO_DIEN_TICH, BigDecimal.valueOf(donGia),
                    LocalDate.of(2026, 1, 1), null,
                    TrangThaiKhoanPhi.DANG_THU, null));
        }

        void theoXe(int id, String ten, CachTinhPhi cachTinh, long donGia) {
            ds.add(new KhoanPhi(id, ten, LoaiKhoanPhi.BAT_BUOC, cachTinh,
                    BigDecimal.valueOf(donGia), LocalDate.of(2026, 1, 1),
                    null, TrangThaiKhoanPhi.DANG_THU, null));
        }

        @Override
        public int them(KhoanPhi khoanPhi) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int them(KhoanPhi khoanPhi, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean tonTaiTenTrongDot(String ten, LocalDate tuNgay) {
            return false;
        }

        @Override
        public List<KhoanPhi> layDanhSach() {
            return new ArrayList<>(ds);
        }

        @Override
        public Optional<KhoanPhi> timTheoId(int id) {
            return Optional.empty();
        }

        @Override
        public Optional<KhoanPhi> timTheoTen(String ten) {
            return Optional.empty();
        }

        @Override
        public boolean tonTaiTenKhac(String ten, LocalDate tuNgay,
                int khoanId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean suaTuNguyen(KhoanPhi khoan, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void doiTrangThai(int id, TrangThaiKhoanPhi moi,
                NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void capNhatDonGia(int id, BigDecimal donGiaMoi,
                NguoiDung nguoiDung, String noiDungNhatKy) {
            throw new UnsupportedOperationException();
        }
    }

    /** Danh sách xe được tính phí giả theo tháng. */
    private static final class PhuongTienGia implements PhuongTienDao {
        private final List<PhuongTien> ds = new ArrayList<>();

        @Override
        public List<PhuongTien> danhSachTinhPhi(YearMonth thang) {
            return new ArrayList<>(ds);
        }

        @Override
        public List<PhuongTien> timKiem(String tuKhoa) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<PhuongTien> timDangGuiTheoBienSo(String bienSo) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<PhuongTien> conGuiOHoKhac(String bienSo, int hoId,
                LocalDate tuNgay) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int them(PhuongTien xe, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean capNhat(PhuongTien xe, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void ngungGui(int id, LocalDate ngayNgung,
                NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }
    }

    /** Đợt thu và khoản phải nộp giả, bỏ qua cặp hộ – khoản đã có. */
    private static final class PhaiNopGia implements PhaiNopDao, DotThuDao {
        private final List<PhaiNop> luu = new ArrayList<>();
        private final List<String> nhatKy = new ArrayList<>();
        private final Map<Integer, String> daThu = new HashMap<>();
        private DotThu dot;
        private int maTiepTheo = 1;
        private int soLanGhi;
        private int soLanSua;
        private int nguoiChot;
        private int soLanDocDot;
        private boolean loiDoc;
        private List<YearMonth> daChot;

        BigDecimal tien(int hoId, int khoanId) {
            return luu.stream().filter(p -> p.hoId() == hoId
                    && p.khoanPhiId() == khoanId).findFirst().orElseThrow()
                    .soTien();
        }

        @Override
        public Optional<DotThu> timTheoThang(LocalDate thang) {
            soLanDocDot++;
            if (loiDoc) {
                throw new LoiCsdl(LoaiLoiCsdl.KHONG_TOI_MAY_CHU, null);
            }
            return dot != null && dot.thang().equals(thang)
                    ? Optional.of(dot) : Optional.empty();
        }

        @Override
        public List<YearMonth> danhSachThangDaChot() {
            soLanDocDot++;
            if (loiDoc) {
                throw new LoiCsdl(LoaiLoiCsdl.KHONG_TOI_MAY_CHU, null);
            }
            return daChot != null ? daChot : dot == null ? List.of()
                    : List.of(YearMonth.from(dot.thang()));
        }

        @Override
        public KetQuaGhi ghiChot(LocalDate thang, List<PhaiNop> canTao,
                NguoiDung nguoi, String doiTuong,
                Function<KetQuaGhi, String> noiDung) {
            soLanGhi++;
            nguoiChot = nguoi.id();
            if (dot == null) {
                dot = new DotThu(1, thang, nguoi.id(), nguoi.hoTen(),
                        LocalDateTime.now());
            }
            Set<String> daCo = new HashSet<>();
            luu.forEach(p -> daCo.add(p.hoId() + ":" + p.khoanPhiId()));
            int moi = 0;
            int cu = 0;
            Set<Integer> ho = new HashSet<>();
            BigDecimal tienMoi = BigDecimal.ZERO;
            for (PhaiNop p : canTao) {
                if (!daCo.add(p.hoId() + ":" + p.khoanPhiId())) {
                    cu++;
                    continue;
                }
                luu.add(new PhaiNop(maTiepTheo++, dot.id(), p.hoId(),
                        p.maCanHo(), p.tenChuHo(), p.khoanPhiId(),
                        p.tenKhoanPhi(), p.cachTinh(), p.dienTich(), p.donGia(),
                        p.soLuong(), p.soTienGoc(), p.soTien(), null, null,
                        null, null));
                moi++;
                ho.add(p.hoId());
                tienMoi = tienMoi.add(p.soTien());
            }
            BigDecimal tong = luu.stream().map(PhaiNop::soTien)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            KetQuaGhi kq = new KetQuaGhi(dot.id(), moi, cu, ho.size(),
                    tienMoi, tong);
            if (moi > 0) {
                nhatKy.add(doiTuong + " | " + noiDung.apply(kq));
            }
            return kq;
        }

        @Override
        public List<PhaiNop> danhSachTheoThang(LocalDate thang) {
            return dot != null && dot.thang().equals(thang)
                    ? new ArrayList<>(luu) : List.of();
        }

        @Override
        public Optional<PhaiNop> timTheoId(int id) {
            return luu.stream().filter(p -> p.id() == id).findFirst();
        }

        @Override
        public Optional<String> soBienLaiDaThu(int phaiNopId) {
            return Optional.ofNullable(daThu.get(phaiNopId));
        }

        @Override
        public PhaiNop capNhatSoTien(int phaiNopId, BigDecimal soTienMoi,
                String ghiChu, NguoiDung nguoiSua, TaoNhatKySua taoNhatKy) {
            String bienLai = daThu.get(phaiNopId);
            if (bienLai != null) {
                throw new IllegalStateException(
                        "Khoản này đã thu ở phiếu " + bienLai + " nên không "
                        + "thể sửa. Vui lòng hủy phiếu thu trước.");
            }
            for (int i = 0; i < luu.size(); i++) {
                PhaiNop truoc = luu.get(i);
                if (truoc.id() == phaiNopId) {
                    soLanSua++;
                    if (truoc.soTien().compareTo(soTienMoi) == 0
                            && Objects.equals(truoc.ghiChu(), ghiChu)) {
                        return truoc;
                    }
                    PhaiNop sau = new PhaiNop(truoc.id(), truoc.dotThuId(),
                            truoc.hoId(), truoc.maCanHo(), truoc.tenChuHo(),
                            truoc.khoanPhiId(), truoc.tenKhoanPhi(),
                            truoc.cachTinh(), truoc.dienTich(), truoc.donGia(),
                            truoc.soLuong(), truoc.soTienGoc(), soTienMoi,
                            nguoiSua.id(), LocalDateTime.now(), ghiChu, null);
                    NhatKySua nk = taoNhatKy.lap(truoc,
                            dot != null ? dot.thang() : null);
                    luu.set(i, sau);
                    nhatKy.add(nk.doiTuong() + " | " + nk.noiDung());
                    return sau;
                }
            }
            throw new IllegalArgumentException(
                    "Không tìm thấy khoản phải nộp cần sửa.");
        }
    }
}
