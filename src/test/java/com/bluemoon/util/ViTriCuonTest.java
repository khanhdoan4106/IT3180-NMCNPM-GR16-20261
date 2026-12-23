package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Cuộn tới ô sai và câu báo của nó: nội dung cao 1000, khung nhìn 200. */
class ViTriCuonTest {

    @Test
    void khoiDangThayThiGiuNguyen() {
        assertEquals(0.5, GiaoDienChung.viTriCuon(0.5, 1000, 200, 450, 550));
    }

    @Test
    void khoiNamDuoiThiCuonVuaDuThayMepDuoi() {
        assertEquals(500.0 / 800,
                GiaoDienChung.viTriCuon(0, 1000, 200, 620, 700));
    }

    @Test
    void khoiNamTrenThiCuonLenMepTren() {
        assertEquals(100.0 / 800,
                GiaoDienChung.viTriCuon(1, 1000, 200, 100, 180));
    }

    @Test
    void khoiCaoHonKhungNhinThiUuTienMepTren() {
        assertEquals(300.0 / 800,
                GiaoDienChung.viTriCuon(0, 1000, 200, 300, 700));
    }

    @Test
    void noiDungVuaKhungThiKhongCuon() {
        assertEquals(0, GiaoDienChung.viTriCuon(0, 180, 200, 100, 150));
    }
}
