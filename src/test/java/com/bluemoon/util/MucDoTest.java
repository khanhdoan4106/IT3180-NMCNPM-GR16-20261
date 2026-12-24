package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.util.NhanTrangThai.Kieu;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Ngưỡng đổi màu của cả ứng dụng (ui.md, "Ý nghĩa của màu"). */
class MucDoTest {

    private static final LocalDate NGAY = LocalDate.of(2026, 12, 24);

    @Test
    void soThangNo_1Va2Cam_Tu3Do() {
        assertEquals(Kieu.TOT, MucDo.noThang(0));
        assertEquals(Kieu.CANH_BAO, MucDo.noThang(1));
        assertEquals(Kieu.CANH_BAO, MucDo.noThang(2));
        assertEquals(Kieu.XAU, MucDo.noThang(3));
        assertEquals(Kieu.XAU, MucDo.noThang(4));
    }

    @Test
    void soNgayConLai_0Den7Cam() {
        assertEquals(Kieu.TRUNG_TINH, MucDo.conNgay(-1));
        assertEquals(Kieu.CANH_BAO, MucDo.conNgay(0));
        assertEquals(Kieu.CANH_BAO, MucDo.conNgay(7));
        assertEquals(Kieu.TOT, MucDo.conNgay(8));
    }

    @Test
    void tyLe_ChuaToiHanThiChuaPhaiLaXau() {
        assertEquals(Kieu.CANH_BAO, MucDo.tyLe(0, true));
        assertEquals(Kieu.CANH_BAO, MucDo.tyLe(99, true));
        assertEquals(Kieu.TOT, MucDo.tyLe(100, true));
        assertEquals(Kieu.THONG_TIN, MucDo.tyLe(0, false));
        assertEquals(Kieu.THONG_TIN, MucDo.tyLe(99, false));
        assertEquals(Kieu.TOT, MucDo.tyLe(100, false));
    }

    @Test
    void conNo_HetNoXanh_CoHoNoLauDo() {
        BigDecimal no = new BigDecimal("1000");
        assertEquals(Kieu.TOT, MucDo.conNo(BigDecimal.ZERO, 0));
        assertEquals(Kieu.CANH_BAO, MucDo.conNo(no, 0));
        assertEquals(Kieu.XAU, MucDo.conNo(no, 1));
    }

    @Test
    void hanNop_NgayHanVanConHan() {
        assertEquals(Kieu.XAU, MucDo.hanNop(NGAY.minusDays(1), NGAY));
        assertEquals(Kieu.CANH_BAO, MucDo.hanNop(NGAY, NGAY));
        assertEquals(Kieu.CANH_BAO, MucDo.hanNop(NGAY.plusDays(7), NGAY));
        assertEquals(Kieu.THONG_TIN, MucDo.hanNop(NGAY.plusDays(8), NGAY));
        assertFalse(MucDo.quaHan(YearMonth.of(2026, 12),
                LocalDate.of(2026, 12, 31)));
        assertTrue(MucDo.quaHan(YearMonth.of(2026, 12),
                LocalDate.of(2027, 1, 1)));
    }
}
