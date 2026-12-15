package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Số trên trục biểu đồ viết theo vi-VN. */
class DinhDangSoTrucTest {

    private final DinhDangSoTruc dinhDang = new DinhDangSoTruc();

    @Test
    void phayThapPhanChamHangNghin() {
        assertEquals("2,5", dinhDang.toString(2.5));
        assertEquals("1.200", dinhDang.toString(1200.0));
        assertEquals("0", dinhDang.toString(0.0));
    }

    @Test
    void docLaiDungSo() {
        assertEquals(2.5, dinhDang.fromString("2,5").doubleValue());
    }
}
