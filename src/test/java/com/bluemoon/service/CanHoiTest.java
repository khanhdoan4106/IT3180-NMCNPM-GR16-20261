package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Điều lạ cần hỏi lại trước khi lưu. */
class CanHoiTest {

    @Test
    void chuaDu18TinhTheoNgaySinhNhat() {
        LocalDate homNay = LocalDate.of(2026, 12, 23);
        assertTrue(CanHoi.chuaDu18(LocalDate.of(2008, 12, 24), homNay));
        assertFalse(CanHoi.chuaDu18(LocalDate.of(2008, 12, 23), homNay));
        assertFalse(CanHoi.chuaDu18(null, homNay));
    }

    @Test
    void guiXeTruocNgayHoChuyenDenThiHoi() {
        LocalDate den = LocalDate.of(2026, 11, 1);
        assertEquals(List.of(), CanHoi.guiTruocKhiDen(den, den));
        assertEquals(List.of(), CanHoi.guiTruocKhiDen(den, null));
        assertEquals("Ngày bắt đầu gửi 31/10/2026 trước ngày hộ chuyển đến "
                + "01/11/2026.",
                CanHoi.guiTruocKhiDen(den.minusDays(1), den).get(0).lyDo());
    }
}
