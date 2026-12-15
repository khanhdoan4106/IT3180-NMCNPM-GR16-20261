package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.beans.property.SimpleStringProperty;
import org.junit.jupiter.api.Test;

/**
 * Cách tab "Đóng góp tự nguyện" đọc ô số tiền (US-007): phân hoạch tương
 * đương và giá trị biên, xem {@code docs/testing/test-case.md}, mục 3.3.
 * Không mở cửa sổ JavaFX.
 */
class DongGopControllerTest {

    @Test
    void soNguyenCoDauChamNganCachHangNghin() {
        assertEquals(new BigDecimal("50000"),
                DongGopController.docSoTien("50.000"));
        assertEquals(new BigDecimal("50000"),
                DongGopController.docSoTien(" 50.000 "));
    }

    @Test
    void ac024_tongTinhLaiKhiChuDoiKeCaKhongGoPhim() {
        // Dán bằng chuột chỉ đổi chữ, không phát sự kiện phím.
        SimpleStringProperty chu = new SimpleStringProperty("");
        AtomicInteger soLan = new AtomicInteger();
        DongGopController.theoDoi(chu, soLan::incrementAndGet);
        chu.set("80000");
        assertEquals(1, soLan.get());
    }

    @Test
    void ac023_nhap0DocDuocLa0d() {
        assertEquals(BigDecimal.ZERO, DongGopController.docSoTien("0"));
    }

    @Test
    void bienMuoiHaiChuSo() {
        assertEquals(new BigDecimal("999999999999"),
                DongGopController.docSoTien("999.999.999.999"));
        assertNull(DongGopController.docSoTien("1.000.000.000.000"));
    }

    @Test
    void phanLeSauDauChamBiTuChoi() {
        // Ô số tiền không có phần lẻ; nhóm sau dấu chấm phải đủ 3 chữ số.
        assertNull(DongGopController.docSoTien("10.5"));
        assertNull(DongGopController.docSoTien("1.25.000"));
    }

    @Test
    void soAmChuVaDauPhayBiTuChoi() {
        assertNull(DongGopController.docSoTien("-1"));
        assertNull(DongGopController.docSoTien("50,5"));
        assertNull(DongGopController.docSoTien("50 000"));
        assertNull(DongGopController.docSoTien("năm mươi nghìn"));
        assertNull(DongGopController.docSoTien(""));
        assertNull(DongGopController.docSoTien(null));
    }
}
