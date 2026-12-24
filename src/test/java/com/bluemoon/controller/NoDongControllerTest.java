package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.bluemoon.model.HoNoDong;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tệp Excel của màn Hộ nợ đọng (US-017). */
class NoDongControllerTest {

    @Test
    void excelGiuSoDienThoaiVaCongDung() {
        HoNoDong coSo = new HoNoDong(1, "A0101", "Nguyễn An", "0912345678",
                YearMonth.of(2025, 12), 3, new BigDecimal("300"),
                new BigDecimal("50"), true);
        HoNoDong khongSo = new HoNoDong(2, "A0102", "Trần Bình", null,
                YearMonth.of(2026, 1), 4, new BigDecimal("700"),
                BigDecimal.ZERO, false);

        List<List<Object>> dong =
                NoDongController.dongExcel(
                        List.of(coSo, khongSo), true);

        assertEquals(List.of(1, "A0101", "Nguyễn An", "0912345678",
                "12/2025", 3, new BigDecimal("300"), new BigDecimal("50"),
                "Đang ở"), dong.get(0));
        assertEquals("", dong.get(1).get(3));
        assertEquals("Đã chuyển đi", dong.get(1).get(8));
        assertEquals(List.of("", "", "Tổng cộng", "", "", "",
                new BigDecimal("1000"), new BigDecimal("50"), ""),
                dong.get(2));
    }

    @Test
    void tepCuaThuQuyKhongCoCotSoDienThoai() {
        HoNoDong ho = new HoNoDong(1, "A0101", "Nguyễn An", null,
                YearMonth.of(2025, 12), 3, new BigDecimal("300"),
                new BigDecimal("50"), true);

        List<List<Object>> dong =
                NoDongController.dongExcel(List.of(ho), false);

        List<String> cot = NoDongController.tenCotExcel(false);
        assertFalse(cot.contains("Số điện thoại"));
        assertEquals(cot.size(), dong.get(0).size());
        assertEquals("12/2025", dong.get(0).get(cot.indexOf("Nợ từ tháng")));
        assertEquals(new BigDecimal("300"),
                dong.get(1).get(cot.indexOf("Tổng tiền nợ")));
        assertEquals("Số điện thoại",
                NoDongController.tenCotExcel(true).get(3));
    }
}
