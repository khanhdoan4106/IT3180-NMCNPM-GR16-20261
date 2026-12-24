package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Trang in của Báo cáo nhân khẩu phải có kích thước trước khi dàn trang:
 * gốc của một {@code Scene} chưa hiện rộng 0, nên nếu chỉ gọi
 * {@code layout()} thì tiêu đề, ngày báo cáo và "Trang i/n" rộng 0 và in ra
 * thành "..." (UAT lần 2, bước K4). Đọc mã nguồn, không mở cửa sổ JavaFX.
 */
class InBaoCaoNhanKhauTest {

    private static final Path TEP = Path.of(
            "src/main/java/com/bluemoon/controller/"
                    + "BaoCaoNhanKhauController.java");

    @Test
    void datKichThuocTrangInTruocKhiDanTrang() throws IOException {
        String ma = Files.readString(TEP, StandardCharsets.UTF_8);
        int taoScene = ma.indexOf("new Scene(trang)");
        int danTrang = ma.indexOf("trang.layout()", taoScene);
        assertTrue(taoScene >= 0 && danTrang > taoScene,
                "Không thấy đoạn dựng Scene rồi dàn trang khi in");
        String giua = ma.substring(taoScene, danTrang);
        assertTrue(giua.contains("trang.resize("),
                "Phải trang.resize(rộng trang in, ...) trước trang.layout()");
    }

    @Test
    void cotChuDaiChiaDeuPhanGiayConLai() {
        // Hai cột ngắn 80 và 60, hai cột chữ dài, ba khoảng cách 6.
        assertArrayEquals(new double[] {276, 80, 60, 276},
                BaoCaoNhanKhauController.chiaRong(710,
                        new double[] {-900, 80, 60, -500}));
        // Cột dài chỉ cần 40 thì nhường chỗ cho cột kia.
        assertArrayEquals(new double[] {512, 80, 60, 40},
                BaoCaoNhanKhauController.chiaRong(710,
                        new double[] {-900, 80, 60, -40}));
    }
}
