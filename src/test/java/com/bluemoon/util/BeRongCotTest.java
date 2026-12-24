package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Bề rộng cột biểu đồ theo ui.md: 45% khoảng mốc, tối đa 72 px. */
class BeRongCotTest {

    private static final double SAI_SO = 1e-9;

    @Test
    void vungVeHepThiCotBang45PhanTramKhoangMoc() {
        // 6 mốc trên 600 px: khoảng mốc 100, cột 45, khoảng trống 55.
        assertEquals(45, BeRongCot.cot(600, 6), SAI_SO);
        assertEquals(55, BeRongCot.khoangGiuaCot(600, 6), SAI_SO);
    }

    @Test
    void vungVeRongThiCotChan72() {
        // 6 mốc trên 960 px: khoảng mốc 160, 45% là 72 đúng mức chặn.
        assertEquals(72, BeRongCot.cot(960, 6), SAI_SO);
        // 6 mốc trên 1200 px: khoảng mốc 200, cột vẫn 72.
        assertEquals(72, BeRongCot.cot(1200, 6), SAI_SO);
        assertEquals(128, BeRongCot.khoangGiuaCot(1200, 6), SAI_SO);
    }

    @Test
    void khongCoMocThiKhongChiaChoKhong() {
        assertEquals(0, BeRongCot.cot(800, 0), SAI_SO);
        assertEquals(0, BeRongCot.khoangGiuaCot(800, 0), SAI_SO);
        assertEquals(0, BeRongCot.khoangGiuaCot(0, 6), SAI_SO);
    }

    @Test
    void trucChuaDuChoChuTrenCotCaoNhat() {
        for (double caoTruc : new double[] {130, 150, 240, 600}) {
            double dinh = BieuDoCotCoNhan.dinhTruc(17, caoTruc);
            double phiaTren = (dinh - 17) / dinh * caoTruc;
            assertTrue(phiaTren >= 25.9, caoTruc + ": " + phiaTren);
        }
        // Chưa dàn trang hoặc trục quá thấp: chừa một phần tư.
        assertEquals(20, BieuDoCotCoNhan.dinhTruc(15, 0), 1e-9);
        assertEquals(20, BieuDoCotCoNhan.dinhTruc(15, 40), 1e-9);
    }
}
