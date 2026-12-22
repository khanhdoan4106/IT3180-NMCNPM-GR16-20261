package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Kiểm thử câu báo của {@link BaoCaoThuController} (US-018). */
class BaoCaoThuControllerTest {

    @Test
    void ac051_thangKhongCoPhieuThuBaoKhongCoDuLieu() {
        assertEquals("Tháng 12/2026 không có dữ liệu thu.",
                BaoCaoThuController.cauKhongCoDuLieu(
                        YearMonth.of(2026, 12)));
        // Tháng một chữ số vẫn ghi đủ hai chữ số.
        assertEquals("Tháng 01/2027 không có dữ liệu thu.",
                BaoCaoThuController.cauKhongCoDuLieu(
                        YearMonth.of(2027, 1)));
    }
}
