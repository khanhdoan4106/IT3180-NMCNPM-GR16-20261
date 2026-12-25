package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Câu hỏi và câu nhắc khi đổi chủ hộ. */
class DoiChuHoTest {

    @Test
    void chuaDu18TinhTheoNgaySinhNhat() {
        LocalDate homNay = LocalDate.of(2026, 12, 23);
        assertTrue(NhanKhauController.chuaDu18(
                LocalDate.of(2008, 12, 24), homNay));
        assertFalse(NhanKhauController.chuaDu18(
                LocalDate.of(2008, 12, 23), homNay));
        assertFalse(NhanKhauController.chuaDu18(null, homNay));
    }

    @Test
    void conThanhVienKhacThiNhacXemLaiQuanHe() {
        assertEquals("Đã đổi chủ hộ A0601 thành Lê An. Quan hệ của 2 thành "
                + "viên khác vẫn ghi theo chủ hộ cũ (Lê Bình). Vui lòng kiểm "
                + "tra và sửa lại.", NhanKhauController.cauDaDoiChuHo(
                        "A0601", "Lê An", "Lê Bình", 2));
        assertEquals("Đã đổi chủ hộ A0601 thành Lê An.",
                NhanKhauController.cauDaDoiChuHo("A0601", "Lê An",
                        "Lê Bình", 0));
    }
}
