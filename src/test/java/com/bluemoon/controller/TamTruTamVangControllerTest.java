package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
 * Cách form tạm trú, tạm vắng đọc ô chữ tùy chọn khi lưu (US-031). Không mở
 * cửa sổ JavaFX.
 */
class TamTruTamVangControllerTest {

    @Test
    void ac094_oKhongCoGiaTriDocThanhNullChuKhongLoi() {
        // Sửa đợt không có số giấy: setText(null) rồi getText() trả null.
        assertNull(TamTruTamVangController.gonHoacNull(null));
        assertNull(TamTruTamVangController.gonHoacNull(""));
        assertNull(TamTruTamVangController.gonHoacNull("   "));
    }

    @Test
    void chuCoNoiDungDuocCatKhoangTrang() {
        assertEquals("TV-01",
                TamTruTamVangController.gonHoacNull(" TV-01 "));
    }
}
