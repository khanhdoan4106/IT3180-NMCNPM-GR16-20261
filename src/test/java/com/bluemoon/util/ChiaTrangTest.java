package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ChiaTrangTest {

    @Test
    void chiaDuTrangVaTrangCuoiConLai() {
        List<List<Integer>> trang = ChiaTrang.chia(
                List.of(1, 2, 3, 4, 5, 6, 7), 3);

        assertEquals(3, trang.size());
        assertEquals(List.of(1, 2, 3), trang.get(0));
        assertEquals(List.of(4, 5, 6), trang.get(1));
        assertEquals(List.of(7), trang.get(2));
    }

    @Test
    void vuaDuMotTrang() {
        assertEquals(1, ChiaTrang.chia(List.of(1, 2, 3), 3).size());
    }

    @Test
    void danhSachRongKhongCoTrang() {
        assertTrue(ChiaTrang.chia(List.of(), 3).isEmpty());
    }

    @Test
    void soDongMoiTrangKhongHopLe() {
        assertThrows(IllegalArgumentException.class,
                () -> ChiaTrang.chia(List.of(1), 0));
    }
}
