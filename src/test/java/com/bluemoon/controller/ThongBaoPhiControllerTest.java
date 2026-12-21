package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongThongBaoPhi;
import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Cột "Chi tiết tính" của thông báo phí in cho cư dân (AC-108, AC-114). */
class ThongBaoPhiControllerTest {

    @Test
    void phiTheoDienTichGhiDienTichNhanDonGia() {
        assertEquals("75,50 m² × 5.000 đ", chiTiet(
                CachTinhPhi.THEO_DIEN_TICH, "5000", 1));
    }

    @Test
    void phiGuiXeGhiSoXeNhanDonGia() {
        assertEquals("2 xe × 70.000 đ", chiTiet(
                CachTinhPhi.THEO_XE_MAY, "70000", 2));
        assertEquals("1 xe × 1.200.000 đ", chiTiet(
                CachTinhPhi.THEO_O_TO, "1200000", 1));
    }

    @Test
    void tienThuHoKhongGhiTheoDienTich() {
        assertEquals("Theo thông báo", chiTiet(
                CachTinhPhi.THU_HO, "512000", 1));
    }

    private static String chiTiet(CachTinhPhi cachTinh, String donGia,
            int soLuong) {
        BigDecimal so = new BigDecimal(donGia);
        return ThongBaoPhiController.chiTietTinh(new DongThongBaoPhi(1,
                YearMonth.of(2026, 12), "Khoản", new BigDecimal("75.50"),
                so, so, soLuong, cachTinh));
    }
}
