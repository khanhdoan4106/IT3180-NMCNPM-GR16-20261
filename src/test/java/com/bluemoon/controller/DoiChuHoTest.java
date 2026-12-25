package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Câu hỏi và câu nhắc khi đổi chủ hộ. */
class DoiChuHoTest {

    @Test
    void conThanhVienKhacThiNhacXemLaiQuanHe() {
        assertEquals("Đã đổi chủ hộ A0601 thành Lê An. Quan hệ của 2 người "
                + "khác trong hộ vẫn ghi theo chủ hộ cũ (Lê Bình). Vui lòng "
                + "kiểm tra và sửa lại.", NhanKhauController.cauDaDoiChuHo(
                        "A0601", "Lê An", "Lê Bình", 2));
        assertEquals("Đã đổi chủ hộ A0601 thành Lê An.",
                NhanKhauController.cauDaDoiChuHo("A0601", "Lê An",
                        "Lê Bình", 0));
    }
}
