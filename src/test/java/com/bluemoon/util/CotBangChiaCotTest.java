package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

/** Cột nhận diện giữ bề rộng, cột chữ tự do co trước (ui.md, cột bảng). */
class CotBangChiaCotTest {

    private static final double SAI_SO = 1e-9;
    private static final double[] PREF = {210, 160};
    private static final double[] MIN = {130, 60};
    private static final boolean[] NHAN_DIEN = {true, false};

    @Test
    void duChoThiChiaTheoTyLe() {
        assertArrayEquals(new double[] {315, 240},
                CotBang.chiaCot(555, PREF, MIN, NHAN_DIEN), SAI_SO);
    }

    @Test
    void thieuChoThiCotChuTuDoCoTruoc() {
        // 300 px: tên khoản giữ 210, ghi chú còn 90.
        assertArrayEquals(new double[] {210, 90},
                CotBang.chiaCot(300, PREF, MIN, NHAN_DIEN), SAI_SO);
    }

    @Test
    void conThieuThiCotNhanDienMoiCo() {
        // 240 px: ghi chú ở mức tối thiểu 60, tên khoản 180.
        assertArrayEquals(new double[] {180, 60},
                CotBang.chiaCot(240, PREF, MIN, NHAN_DIEN), SAI_SO);
    }

    @Test
    void khongDuoiMucToiThieu() {
        assertArrayEquals(new double[] {130, 60},
                CotBang.chiaCot(100, PREF, MIN, NHAN_DIEN), SAI_SO);
    }
}
