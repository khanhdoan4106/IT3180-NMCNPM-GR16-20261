package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Nhãn xuống dòng phải giữ đủ chiều cao: thiếu {@code minHeight} thì khung
 * chật ép nhãn còn một dòng và cắt chữ thành "…" (ui.md). Đọc thẳng tệp vì
 * CI chạy không có màn hình.
 */
class ThongBaoDuChuTest {

    private static final Path VIEW = Path.of(
            "src/main/resources/com/bluemoon/view");
    private static final Path MA = Path.of("src/main/java/com/bluemoon");
    private static final Pattern NHAN = Pattern.compile("<Label\\b[^>]*>");
    private static final Pattern XUONG_DONG = Pattern.compile(
            "(\\w+)\\.setWrapText\\(true\\)");

    @Test
    void nhanXuongDongTrongFxmlGiuDuChieuCao() throws IOException {
        List<String> thieu = new ArrayList<>();
        int soNhan = 0;
        for (Path tep : cacTep(VIEW, ".fxml")) {
            Matcher m = NHAN.matcher(doc(tep));
            while (m.find()) {
                if (m.group().contains("wrapText=\"true\"")) {
                    soNhan++;
                    if (!m.group().contains("minHeight=\"-Infinity\"")) {
                        thieu.add(tep.getFileName() + ": " + m.group());
                    }
                }
            }
        }
        assertTrue(soNhan > 50, "Chỉ đọc được " + soNhan + " nhãn");
        assertEquals(List.of(), thieu);
    }

    /** Nhãn thông báo trong FXML đều phải được xuống dòng. */
    @Test
    void nhanThongBaoTrongFxmlDuocXuongDong() throws IOException {
        List<String> thieu = new ArrayList<>();
        for (Path tep : cacTep(VIEW, ".fxml")) {
            Matcher m = NHAN.matcher(doc(tep));
            while (m.find()) {
                String nhan = m.group();
                if ((nhan.contains("thong-bao")
                        || nhan.contains("fx:id=\"thongBao"))
                        && !nhan.contains("wrapText=\"true\"")) {
                    thieu.add(tep.getFileName() + ": " + nhan);
                }
            }
        }
        assertEquals(List.of(), thieu);
    }

    /** Trang in tự tính chiều cao từng khối nên không thuộc quy tắc này. */
    @Test
    void nhanXuongDongDungBangMaGiuDuChieuCao() throws IOException {
        List<String> thieu = new ArrayList<>();
        for (Path tep : cacTep(MA, ".java")) {
            String ma = doc(tep);
            Matcher m = XUONG_DONG.matcher(ma);
            while (m.find()) {
                String bien = m.group(1);
                boolean laNhan = ma.contains("Label " + bien + " =")
                        || ma.contains("Label " + bien + ")");
                String sau = ma.substring(m.end(),
                        Math.min(ma.length(), m.end() + 200));
                if (laNhan && !sau.contains(bien + ".setMinHeight(")
                        && !sau.contains(bien + ".setStyle(")) {
                    thieu.add(tep.getFileName() + ": " + bien);
                }
            }
        }
        assertEquals(List.of(), thieu);
    }

    private static List<Path> cacTep(Path goc, String duoi)
            throws IOException {
        try (Stream<Path> tep = Files.walk(goc)) {
            return tep.filter(t -> t.toString().endsWith(duoi)).sorted()
                    .toList();
        }
    }

    private static String doc(Path tep) throws IOException {
        return Files.readString(tep, StandardCharsets.UTF_8);
    }
}
