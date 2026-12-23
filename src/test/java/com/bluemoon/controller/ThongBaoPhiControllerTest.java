package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.time.LocalDate;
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
        assertEquals("Theo hóa đơn của nhà cung cấp", chiTiet(
                CachTinhPhi.THU_HO, "512000", 1));
    }

    private static String chiTiet(CachTinhPhi cachTinh, String donGia,
            int soLuong) {
        BigDecimal so = new BigDecimal(donGia);
        return ThongBaoPhiController.chiTietTinh(new DongThongBaoPhi(1,
                YearMonth.of(2026, 12), "Khoản", new BigDecimal("75.50"),
                so, so, so, soLuong, cachTinh));
    }

    @Test
    void khoanDaSuaTienGhiSoGoc() {
        assertEquals("68,50 m² × 7.000 đ\nĐã điều chỉnh, số gốc 479.500 đ",
                ThongBaoPhiController.chiTietTinh(khoan(12, "100000",
                        CachTinhPhi.THEO_DIEN_TICH)));
        assertEquals("Theo hóa đơn của nhà cung cấp\n"
                + "Đã điều chỉnh, số gốc 479.500 đ",
                ThongBaoPhiController.chiTietTinh(khoan(11, "0",
                        CachTinhPhi.THU_HO)));
        assertEquals("68,50 m² × 7.000 đ", ThongBaoPhiController.chiTietTinh(
                khoan(12, "479500.00", CachTinhPhi.THEO_DIEN_TICH)));
    }

    @Test
    void cauNhacHanNopTheoNgayIn() {
        DongThongBaoPhi thang11 = khoan(11, "1", CachTinhPhi.THU_HO);
        DongThongBaoPhi thang12 = khoan(12, "1", CachTinhPhi.THU_HO);
        LocalDate cuoiThang = LocalDate.of(2026, 12, 31);

        assertEquals("Quý cư dân vui lòng nộp đủ chậm nhất ngày "
                + "31/12/2026. Xin cảm ơn!", ThongBaoPhiController.cauHanNop(
                        List.of(thang12), cuoiThang));
        assertEquals("Quý cư dân vui lòng nộp đủ chậm nhất ngày 31/12/2026; "
                + "khoản ghi “Quá hạn” vui lòng nộp ngay. Xin cảm ơn!",
                ThongBaoPhiController.cauHanNop(List.of(thang11, thang12),
                        cuoiThang));
        assertEquals("Các khoản trên đã quá hạn, quý cư dân vui lòng nộp "
                + "ngay. Xin cảm ơn!", ThongBaoPhiController.cauHanNop(
                        List.of(thang11, thang12), cuoiThang.plusDays(1)));
    }

    private static DongThongBaoPhi khoan(int thang, String soTien,
            CachTinhPhi cachTinh) {
        return new DongThongBaoPhi(1, YearMonth.of(2026, thang), "Khoản",
                new BigDecimal("68.50"), new BigDecimal("7000"),
                new BigDecimal(soTien), new BigDecimal("479500"), 1,
                cachTinh);
    }
}
