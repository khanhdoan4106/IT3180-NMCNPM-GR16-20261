package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/**
 * Ô "Số tiền mới" của hộp thoại Sửa số tiền (US-008, AC-025), đọc như các
 * ô tiền khác ({@link SoTien}). Không mở cửa sổ JavaFX.
 */
class ChotCongNoControllerTest {

    @Test
    void soHopLeKhongBaoLoi() {
        assertNull(ChotCongNoController.loiSoTienMoi("300.000"));
        assertNull(ChotCongNoController.loiSoTienMoi("300000"));
        assertNull(ChotCongNoController.loiSoTienMoi(" 1.250.000 "));
        assertNull(ChotCongNoController.loiSoTienMoi("0"));
        assertNull(ChotCongNoController.loiSoTienMoi("999.999.999.999"));
    }

    @Test
    void phanLeSauDauChamBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("10.5"));
    }

    @Test
    void khoangTrangGiuaSoBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("300 000"));
    }

    @Test
    void quaMuoiHaiChuSoBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("1.000.000.000.000"));
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("1000000000000"));
    }

    @Test
    void dauPhayVaChuBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("10,5"));
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("abc"));
    }

    @Test
    void soAmBaoKhongDuocAm() {
        assertEquals("Số tiền phải nộp không được âm.",
                ChotCongNoController.loiSoTienMoi("-1"));
        assertEquals("Số tiền phải nộp không được âm.",
                ChotCongNoController.loiSoTienMoi(" -300.000"));
    }

    @Test
    void trongBaoNhapSoTien() {
        assertEquals("Vui lòng nhập số tiền mới.",
                ChotCongNoController.loiSoTienMoi(""));
        assertEquals("Vui lòng nhập số tiền mới.",
                ChotCongNoController.loiSoTienMoi("   "));
        assertEquals("Vui lòng nhập số tiền mới.",
                ChotCongNoController.loiSoTienMoi(null));
    }

    @Test
    void phiTheoDienTichHienMetVuong() {
        PhaiNop pn = khoan(CachTinhPhi.THEO_DIEN_TICH, "5000", 1);
        assertEquals("75,50 m²", ChotCongNoController.chuDienTich(pn));
        assertEquals("5.000 đ/m²", ChotCongNoController.chuDonGia(pn));
    }

    @Test
    void phiGuiXeHienSoXeVaDonGiaMoiXe() {
        PhaiNop pn = khoan(CachTinhPhi.THEO_O_TO, "1200000", 2);
        assertEquals("2 xe", ChotCongNoController.chuDienTich(pn));
        assertEquals("1.200.000 đ/xe", ChotCongNoController.chuDonGia(pn));
    }

    @Test
    void khoanThuHoKhongHienDonGiaTheoMetVuong() {
        PhaiNop pn = khoan(CachTinhPhi.THU_HO, "512000", 1);
        assertEquals("–", ChotCongNoController.chuDienTich(pn));
        assertEquals("–", ChotCongNoController.chuDonGia(pn));
    }

    private static PhaiNop khoan(CachTinhPhi cachTinh, String donGia,
            int soLuong) {
        BigDecimal so = new BigDecimal(donGia);
        return new PhaiNop(1, 1, 1, "A0601", "Nguyễn Thị Lan", 1, "Khoản",
                cachTinh, new BigDecimal("75.50"), so, soLuong, so, so,
                null, null, null);
    }

    /** Hộp hỏi phải nêu tháng và việc không bỏ chốt được. */
    @Test
    void hoiTruocKhiChotNeuThangVaKhongBoChotDuoc() {
        String cau = ChotCongNoController.noiDungHoiChot(
                YearMonth.of(2026, 9), false, false);

        assertTrue(cau.contains("tháng 09/2026"), cau);
        assertTrue(cau.contains("không bỏ chốt được"), cau);
        assertTrue(cau.contains("theo đơn giá đang áp dụng"), cau);
    }

    /** Tháng đã chốt chỉ thêm khoản thiếu; tháng cũ dùng đơn giá hiện nay. */
    @Test
    void hoiChotBuNoiRoChiThemKhoanThieuVaDonGia() {
        String bu = ChotCongNoController.noiDungHoiChot(
                YearMonth.of(2026, 9), true, true);
        assertTrue(bu.startsWith("Tháng 09/2026 đã chốt rồi. Phần mềm chỉ "
                + "thêm khoản còn thiếu"), bu);
        assertTrue(bu.contains("giữ nguyên mọi khoản đã có"), bu);
        assertTrue(bu.contains("đơn giá hiện nay ở Danh mục khoản thu, "
                + "không phải đơn giá của tháng 09/2026"), bu);

        assertTrue(ChotCongNoController.noiDungHoiChot(
                YearMonth.of(2026, 9), false, true).contains(
                        "đơn giá hiện nay ở Danh mục khoản thu"));
        assertTrue(ChotCongNoController.noiDungHoiChot(
                YearMonth.of(2026, 12), true, false).contains(
                        "tính theo đơn giá đang áp dụng"));
    }

    @Test
    void khongDoiKhiSoTienVaGhiChuNhuCu() {
        PhaiNop truoc = khoan("479500", null);
        assertTrue(ChotCongNoController.khongDoi(truoc,
                khoan("479500.00", null)));
        assertFalse(ChotCongNoController.khongDoi(truoc,
                khoan("479500", "Hẹn")));
        assertFalse(ChotCongNoController.khongDoi(truoc,
                khoan("411000", null)));
    }

    private static PhaiNop khoan(String soTien, String ghiChu) {
        return new PhaiNop(1, 1, 1, "A0601", "Nguyễn Thị Lan", 1,
                "Phí dịch vụ", CachTinhPhi.THEO_DIEN_TICH,
                new BigDecimal("68.50"), new BigDecimal("7000"), 1,
                new BigDecimal("479500"), new BigDecimal(soTien), null,
                null, ghiChu);
    }
}
