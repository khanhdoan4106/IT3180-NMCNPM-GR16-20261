package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.IntStream;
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
    void itDongMotTrangCoTong() {
        List<ChiaTrang.Trang<Integer>> trang =
                ChiaTrang.chiaCoTong(List.of(1, 2, 3), 10, 2);

        assertEquals(1, trang.size());
        assertEquals(List.of(1, 2, 3), trang.get(0).dong());
        assertTrue(trang.get(0).coTong());
    }

    @Test
    void nhieuDongNhieuTrangTongOTrangCuoi() {
        List<Integer> ds = IntStream.rangeClosed(1, 25).boxed().toList();

        List<ChiaTrang.Trang<Integer>> trang = ChiaTrang.chiaCoTong(ds, 10, 2);

        assertEquals(3, trang.size());
        assertEquals(ds.subList(0, 10), trang.get(0).dong());
        assertEquals(ds.subList(10, 20), trang.get(1).dong());
        assertEquals(ds.subList(20, 25), trang.get(2).dong());
        assertFalse(trang.get(0).coTong());
        assertFalse(trang.get(1).coTong());
        assertTrue(trang.get(2).coTong());
        assertEquals(ds, trang.stream()
                .flatMap(t -> t.dong().stream()).toList());
    }

    @Test
    void trangCuoiVuaDayThiDongCuoiDiCungTong() {
        List<Integer> ds = IntStream.rangeClosed(1, 9).boxed().toList();

        List<ChiaTrang.Trang<Integer>> trang = ChiaTrang.chiaCoTong(ds, 10, 2);

        assertEquals(2, trang.size());
        assertEquals(ds.subList(0, 8), trang.get(0).dong());
        assertFalse(trang.get(0).coTong());
        assertEquals(List.of(9), trang.get(1).dong());
        assertTrue(trang.get(1).coTong());
    }

    @Test
    void moiSoDongTrangCuoiDeuCoDongDiCungTong() {
        for (int n = 1; n <= 60; n++) {
            List<Integer> ds = IntStream.rangeClosed(1, n).boxed().toList();
            List<ChiaTrang.Trang<Integer>> trang =
                    ChiaTrang.chiaCoTong(ds, 10, 4);
            assertFalse(trang.getLast().dong().isEmpty(), n + " dòng");
            assertTrue(trang.getLast().coTong());
            assertEquals(ds, trang.stream()
                    .flatMap(t -> t.dong().stream()).toList());
        }
    }

    @Test
    void dongKhongDuChoDiCungTongThiOLaiTrangTruoc() {
        List<ChiaTrang.Trang<Double>> trang = ChiaTrang.chiaCoTong(
                List.of(10.0, 85.0), d -> d, 100, 20);

        assertEquals(List.of(10.0, 85.0), trang.get(0).dong());
        assertTrue(trang.get(1).dong().isEmpty());
        assertTrue(trang.get(1).coTong());
    }

    @Test
    void conVuaDuChoTongThiTongCungTrang() {
        List<Integer> ds = IntStream.rangeClosed(1, 8).boxed().toList();

        List<ChiaTrang.Trang<Integer>> trang = ChiaTrang.chiaCoTong(ds, 10, 2);

        assertEquals(1, trang.size());
        assertTrue(trang.get(0).coTong());
    }

    @Test
    void danhSachRongMotTrangChiCoTong() {
        List<ChiaTrang.Trang<Integer>> trang =
                ChiaTrang.chiaCoTong(List.<Integer>of(), 10, 2);

        assertEquals(1, trang.size());
        assertTrue(trang.get(0).dong().isEmpty());
        assertTrue(trang.get(0).coTong());
    }

    @Test
    void chiaTheoChieuCaoKhacNhau() {
        List<Double> cao = List.of(30.0, 30.0, 50.0, 30.0);

        List<ChiaTrang.Trang<Double>> trang =
                ChiaTrang.chiaCoTong(cao, d -> d, 100, 20);

        assertEquals(2, trang.size());
        assertEquals(List.of(30.0, 30.0), trang.get(0).dong());
        assertEquals(List.of(50.0, 30.0), trang.get(1).dong());
        assertFalse(trang.get(0).coTong());
        assertTrue(trang.get(1).coTong());
    }

    @Test
    void dongCaoHonTrangVanDatRieng() {
        List<ChiaTrang.Trang<Double>> trang =
                ChiaTrang.chiaCoTong(List.of(150.0), d -> d, 100, 20);

        assertEquals(2, trang.size());
        assertEquals(List.of(150.0), trang.get(0).dong());
        assertTrue(trang.get(1).coTong());
    }

    @Test
    void chieuCaoTongKhongHopLe() {
        assertThrows(IllegalArgumentException.class,
                () -> ChiaTrang.chiaCoTong(List.of(1), 5, 6));
        assertThrows(IllegalArgumentException.class,
                () -> ChiaTrang.chiaCoTong(List.of(1), 0, 0));
    }

    @Test
    void soDongMoiTrangKhongHopLe() {
        assertThrows(IllegalArgumentException.class,
                () -> ChiaTrang.chia(List.of(1), 0));
    }
}
