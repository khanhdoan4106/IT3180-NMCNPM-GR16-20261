package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Số dòng của bảng đứng cạnh ô tìm. */
class SoDongTest {

    @Test
    void khongLocThiChiGhiTong() {
        assertEquals("14 hộ", GiaoDienChung.soDong(14, 14, "hộ"));
        assertEquals("0 hộ", GiaoDienChung.soDong(0, 0, "hộ"));
    }

    @Test
    void dangLocThiGhiSoKhopTrongTong() {
        assertEquals("3 trong 14 hộ", GiaoDienChung.soDong(3, 14, "hộ"));
        assertEquals("0 trong 60 khoản",
                GiaoDienChung.soDong(0, 60, "khoản"));
    }

    @Test
    void manCoOTimDeuCoSoDongNgaySauOTim() throws IOException {
        for (String man : List.of("ho-gia-dinh", "phuong-tien",
                "danh-muc-khoan-thu", "thong-bao-phi", "tra-cuu-phi",
                "chot-cong-no", "no-dong", "phieu-thu")) {
            String fxml = Files.readString(Path.of("src/main/resources/com/"
                    + "bluemoon/view/" + man + ".fxml"));
            int tim = fxml.indexOf("fx:id=\"oTim");
            int so = fxml.indexOf("fx:id=\"nhanSoDong\"");
            assertTrue(tim > 0 && so > tim, man);
            assertTrue(!fxml.substring(tim, so).contains("<Button"), man);
        }
    }
}
