package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Kích thước giấy in của biên lai; không mở cửa sổ JavaFX. */
class InBienLaiTest {

    @Test
    void choKyCaoItNhatHaiXentimet() {
        // Trang in tính bằng điểm, 72 điểm là 2,54 cm.
        assertTrue(InBienLai.CHO_KY >= 2 / 2.54 * 72);
    }
}
