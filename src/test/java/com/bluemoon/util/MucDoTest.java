package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.util.NhanTrangThai.Kieu;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Ngưỡng đổi màu của cả ứng dụng (ui.md, "Ý nghĩa của màu"). */
class MucDoTest {

    @Test
    void soThangNo_1Va2Cam_Tu3Do() {
        assertEquals(Kieu.TOT, MucDo.noThang(0));
        assertEquals(Kieu.CANH_BAO, MucDo.noThang(1));
        assertEquals(Kieu.CANH_BAO, MucDo.noThang(2));
        assertEquals(Kieu.XAU, MucDo.noThang(3));
        assertEquals(Kieu.XAU, MucDo.noThang(4));
    }

    @Test
    void hanNopLaCuoiThang() {
        assertFalse(MucDo.quaHan(YearMonth.of(2026, 12),
                LocalDate.of(2026, 12, 31)));
        assertTrue(MucDo.quaHan(YearMonth.of(2026, 12),
                LocalDate.of(2027, 1, 1)));
    }
}
