package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Menu trái cuộn tới mục đang mở (ui.md). */
class CuonMenuTest {

    private static final double SAI_SO = 1e-9;

    /** Nội dung cao 700, khung thấy được 400: cuộn được 300. */
    private static double cuon(double hienTai, double dinh, double day) {
        return CuaSoChinhController.viTriCuon(hienTai, 700, 400, dinh, day);
    }

    @Test
    void mucDangThayThiGiuNguyen() {
        assertEquals(0.5, cuon(0.5, 200, 250), SAI_SO);
    }

    @Test
    void mucOPhiaDuoiThiCuonXuongVuaDuThay() {
        assertEquals(150.0 / 300, cuon(0, 500, 550), SAI_SO);
        assertEquals(1, cuon(0, 660, 708), SAI_SO);
    }

    @Test
    void mucOPhiaTrenThiCuonLen() {
        assertEquals(100.0 / 300, cuon(1, 100, 150), SAI_SO);
        assertEquals(0, cuon(1, -8, 44), SAI_SO);
    }

    @Test
    void menuNganHonKhungThiKhongCuon() {
        assertEquals(0, CuaSoChinhController.viTriCuon(0, 300, 400, 250,
                290), SAI_SO);
    }
}
