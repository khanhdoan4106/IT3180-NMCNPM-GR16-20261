package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Lớp CSS của nhóm menu phải có trong giao-dien.css. */
class NhomMenuTest {

    @Test
    void moiNhomCoMauBieuTuongRieng() throws IOException {
        String css;
        try (InputStream tep = NhomMenu.class.getResourceAsStream(
                "/com/bluemoon/css/giao-dien.css")) {
            css = new String(tep.readAllBytes(), StandardCharsets.UTF_8);
        }
        assertEquals("nhom-thu-phi", NhomMenu.THU_PHI.getLopKieu());
        for (NhomMenu nhom : NhomMenu.values()) {
            // Hệ thống dùng màu mặc định của menu.
            assertTrue(nhom == NhomMenu.HE_THONG || css.contains(
                    ".nut-menu." + nhom.getLopKieu() + " {"),
                    nhom.getTen());
        }
    }
}
