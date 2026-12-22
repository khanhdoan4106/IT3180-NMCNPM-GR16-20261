package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Câu báo của nút "Thu tất cả" ở tab Thu khoản bắt buộc. */
class ThuTienControllerTest {

    @Test
    void thuTatCaChuaChonHoThiBaoChonHo() {
        assertEquals("Vui lòng chọn hộ gia đình trước.",
                ThuTienController.loiThuTatCa(false, false));
        assertEquals("Hộ không còn khoản phí bắt buộc nào chưa đóng.",
                ThuTienController.loiThuTatCa(true, false));
        assertEquals("", ThuTienController.loiThuTatCa(true, true));
    }
}
