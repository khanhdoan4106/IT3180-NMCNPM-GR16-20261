package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Số phiên bản đọc từ bản đóng gói, biểu tượng đủ cỡ. */
class NhanDienTest {

    @Test
    void soPhienBanTrungPom() throws IOException {
        Matcher m = Pattern.compile("<version>(.+?)</version>").matcher(
                Files.readString(Path.of("pom.xml")));
        assertTrue(m.find());
        assertEquals("Phiên bản " + m.group(1), NhanDien.phienBan());
    }

    @Test
    void chuaThayBienThiKhongHien() {
        assertEquals("", NhanDien.cauPhienBan("${project.version}"));
        assertEquals("", NhanDien.cauPhienBan(null));
        assertEquals("", NhanDien.cauPhienBan(" "));
    }

    @Test
    void bieuTuongDuCo() throws IOException {
        for (int co : new int[] {16, 32, 48, 64, 128, 256}) {
            var tep = NhanDien.class.getResource("/com/bluemoon/icon/"
                    + "bluemoon-" + co + ".png");
            assertNotNull(tep);
            assertEquals(co, ImageIO.read(tep).getWidth());
        }
        assertTrue(Files.size(Path.of("scripts/bluemoon.ico")) > 0);
    }
}
