package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Cột "Tổng tiền" của màn Phiếu thu phải đủ rộng cho số tiền hàng chục
 * triệu kèm " đ" (ui.md: cột số luôn đủ chữ, không rút gọn "…"). Với chữ
 * 16 px, "99.999.999 đ" cần khoảng 140 px kể cả lề ô. Đọc tệp FXML, không mở
 * cửa sổ JavaFX (UAT lần 2, bước K1: "1.200.000 đ" hiện "1.200.00…").
 */
class PhieuThuCotTongTienTest {

    private static final Path TEP = Path.of(
            "src/main/resources/com/bluemoon/view/phieu-thu.fxml");
    private static final Pattern COT = Pattern.compile(
            "<TableColumn fx:id=\"cotTong\"[^>]*prefWidth=\"([0-9.]+)\"");

    @Test
    void cotTongTienDuRongChoSoTienLon() throws IOException {
        String fxml = Files.readString(TEP, StandardCharsets.UTF_8);
        Matcher m = COT.matcher(fxml);
        assertTrue(m.find(), "Không thấy cột cotTong trong phieu-thu.fxml");
        assertTrue(Double.parseDouble(m.group(1)) >= 140,
                "Cột Tổng tiền hẹp hơn 140 px, số tiền bị rút gọn \"…\"");
    }
}
