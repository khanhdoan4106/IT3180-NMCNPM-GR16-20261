package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KetQuaChotCongNo;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.util.GiaoDienThu;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.Test;

/**
 * Ô "Số tiền mới" của hộp thoại Sửa số tiền (US-008, AC-025), đọc như các
 * ô tiền khác ({@link SoTien}). Không mở cửa sổ JavaFX.
 */
class ChotCongNoControllerTest {

    @Test
    void cauChotLaiGhiSoHoCoKhoanMoi() {
        assertEquals("Đã chốt công nợ tháng 12/2026: tạo 3 khoản phải nộp cho "
                + "1 hộ, giữ nguyên 150 khoản đã có. Tổng phải nộp của tháng "
                + "là 50.000.000 đ.", ChotCongNoController.cauDaChot(
                        new KetQuaChotCongNo(7, LocalDate.of(2026, 12, 1), 1,
                                3, 150, new BigDecimal("50000000"),
                                List.of())));
    }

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
        assertEquals("Số tiền tối đa là 999.999.999.999 đ.",
                ChotCongNoController.loiSoTienMoi("1.000.000.000.000"));
        assertEquals("Số tiền tối đa là 999.999.999.999 đ.",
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
                null, null, null, null);
    }

    /** Hộp hỏi phải nêu tháng và việc không bỏ chốt được. */
    @Test
    void hoiTruocKhiChotNeuThangVaKhongBoChotDuoc() {
        String cau = ChotCongNoController.noiDungHoiChot(
                YearMonth.of(2026, 9), false, false);

        assertTrue(cau.contains("tháng 09/2026"), cau);
        assertTrue(cau.contains("không thể xóa khoản đã tạo"), cau);
        assertTrue(cau.contains("theo đơn giá đang áp dụng"), cau);
        assertTrue(cau.contains("Hộ chuyển đến sau tháng đó và hộ chưa có "
                + "diện tích không được tạo khoản."), cau);
    }

    /** Tháng đã chốt chỉ thêm khoản thiếu; tháng cũ dùng đơn giá hiện nay. */
    @Test
    void hoiChotBuNoiRoChiThemKhoanThieuVaDonGia() {
        String bu = ChotCongNoController.noiDungHoiChot(
                YearMonth.of(2026, 9), true, true);
        assertTrue(bu.startsWith("Công nợ tháng 09/2026 đã được chốt. Hệ thống "
                + "chỉ bổ sung khoản còn thiếu"), bu);
        assertTrue(bu.contains("giữ nguyên các khoản đã có"), bu);
        assertTrue(bu.contains("đơn giá hiện nay ở màn “Danh mục khoản thu”, "
                + "không phải đơn giá của tháng 09/2026"), bu);

        assertTrue(ChotCongNoController.noiDungHoiChot(
                YearMonth.of(2026, 9), false, true).contains(
                        "đơn giá hiện nay ở màn “Danh mục khoản thu”"));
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
                null, ghiChu, null);
    }

    /** Khoản đã sửa nhận ra được trong bảng và nói rõ ai sửa, bao nhiêu. */
    @Test
    void khoanDaSuaGhiAiSuaTuBaoNhieuThanhBaoNhieu() {
        PhaiNop chuaSua = khoan("479500", null);
        assertNull(ChotCongNoController.nhanDaSua(chuaSua));
        assertEquals("", ChotCongNoController.cauDaSua(chuaSua));

        PhaiNop daSua = daSua("411000", "Hộ mới về ở");
        assertEquals("Đã sửa", ChotCongNoController.nhanDaSua(daSua));
        assertEquals("Lê Văn Bình sửa lúc 24/12/2026 09:05, từ 479.500 đ "
                + "thành 411.000 đ, ghi chú: Hộ mới về ở",
                ChotCongNoController.cauDaSua(daSua));

        PhaiNop veGoc = daSua("479500", null);
        assertEquals("Đã sửa", ChotCongNoController.nhanDaSua(veGoc));
        assertEquals("Lê Văn Bình sửa lúc 24/12/2026 09:05, số tiền bằng "
                + "số tiền ban đầu 479.500 đ",
                ChotCongNoController.cauDaSua(veGoc));
    }

    private static PhaiNop daSua(String soTien, String ghiChu) {
        return new PhaiNop(1, 1, 1, "A0601", "Nguyễn Thị Lan", 1,
                "Phí dịch vụ", CachTinhPhi.THEO_DIEN_TICH,
                new BigDecimal("68.50"), new BigDecimal("7000"), 1,
                new BigDecimal("479500"), new BigDecimal(soTien), 2,
                LocalDateTime.of(2026, 12, 24, 9, 5), ghiChu,
                "Lê Văn Bình");
    }

    /** Nút (?) đứng cạnh tên ô, không chiếm chỗ của ô nhập. */
    @Test
    void hopSuaSoTienConDuOChuVaCauLoi() throws Exception {
        GiaoDienThu.chay(() -> {
            TextField oSoTien = new TextField("342500");
            Label loi = new Label();
            VBox khoi = ChotCongNoController.khoiSoTienMoi(oSoTien, loi);
            assertEquals(3, khoi.getChildren().size());
            assertSame(oSoTien, khoi.getChildren().get(1));
            assertSame(loi, khoi.getChildren().get(2));
            return null;
        });
    }
}
