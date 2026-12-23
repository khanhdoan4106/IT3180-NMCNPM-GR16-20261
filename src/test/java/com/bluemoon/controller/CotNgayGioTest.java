package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * Cột có cả ngày lẫn giờ phải đủ rộng cho chuỗi dài nhất ở cả hai cỡ cửa
 * sổ. Đo bằng đúng tệp phông của ứng dụng, cỡ 16 px, vì chữ số của Be
 * Vietnam Pro không rộng bằng nhau; không mở cửa sổ JavaFX.
 */
class CotNgayGioTest {

    private static final String GOC = "src/main/resources/com/bluemoon/";
    /** Lề trái, phải của ô bảng: 6 px đệm và 1 px viền mỗi bên. */
    private static final double LE_O = 14;
    private static final Font PHONG = docPhong();

    @Test
    void cotNgayThuDuChoChuoiNgayGioDaiNhat() throws Exception {
        double can = daiNhat("dd/MM/yyyy") + gioDaiNhat() + LE_O;

        duRong("phieu-thu.fxml", "cotNgay", "prefWidth", can);
        duRong("bao-cao-thu.fxml", "cotNgayThu", "prefWidth", can);
    }

    /** Nhật ký hẹp thì xuống dòng giữa ngày và giờ, nên đo từng nửa. */
    @Test
    void cotThoiDiemCuaNhatKyKhongCatNgay() throws Exception {
        duRong("nhat-ky.fxml", "cotThoiDiem", "minWidth",
                daiNhat("dd/MM/yyyy") + LE_O);
    }

    private static void duRong(String tep, String cot, String thuocTinh,
            double can) throws Exception {
        String fxml = Files.readString(Path.of(GOC + "view/" + tep),
                StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("<TableColumn fx:id=\"" + cot
                + "\"[^>]*" + thuocTinh + "=\"([0-9.]+)\"").matcher(fxml);
        assertTrue(m.find(), "Không thấy " + cot + " trong " + tep);
        assertTrue(Double.parseDouble(m.group(1)) >= can,
                tep + ": cột " + cot + " cần " + can + " px");
    }

    private static double daiNhat(String mau) throws Exception {
        DateTimeFormatter dinhDang = DateTimeFormatter.ofPattern(mau);
        double max = 0;
        for (LocalDate d = LocalDate.of(2020, 1, 1); d.getYear() < 2100;
                d = d.plusDays(1)) {
            max = Math.max(max, rong(d.format(dinhDang)));
        }
        return max;
    }

    private static double gioDaiNhat() throws Exception {
        double max = 0;
        for (int phut = 0; phut < 24 * 60; phut++) {
            max = Math.max(max, rong(String.format(" %02d:%02d", phut / 60,
                    phut % 60)));
        }
        return max;
    }

    private static Font docPhong() {
        try {
            return Font.createFont(Font.TRUETYPE_FONT, new File(GOC
                    + "fonts/BeVietnamPro-Regular.ttf")).deriveFont(16f);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static double rong(String chu) {
        return PHONG.getStringBounds(chu,
                new FontRenderContext(null, true, true)).getWidth();
    }
}
