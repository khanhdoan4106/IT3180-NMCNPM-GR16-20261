package com.bluemoon.controller;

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
}
