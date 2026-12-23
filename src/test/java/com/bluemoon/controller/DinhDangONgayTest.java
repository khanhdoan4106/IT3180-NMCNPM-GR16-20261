package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
 * Ô ngày nào trên màn hình cũng phải gắn dạng dd/MM/yyyy, không để JavaFX
 * hiện theo ngôn ngữ của máy. Đọc mã nguồn, không mở cửa sổ JavaFX.
 */
class DinhDangONgayTest {

    private static final Path THU_MUC =
            Path.of("src/main/java/com/bluemoon/controller");
    private static final Pattern KHAI_BAO =
            Pattern.compile("DatePicker\\s+(\\w+)\\s*;");

    @Test
    void moiONgayDeuGanDinhDangNgayThangNam() throws IOException {
        List<String> thieu = new ArrayList<>();
        try (Stream<Path> tep = Files.list(THU_MUC)) {
            for (Path p : tep.toList()) {
                String ma = Files.readString(p, StandardCharsets.UTF_8);
                Matcher m = KHAI_BAO.matcher(ma);
                while (m.find()) {
                    if (!ma.contains("ganDinhDang(" + m.group(1) + ")")) {
                        thieu.add(p.getFileName() + ": " + m.group(1));
                    }
                }
            }
        }
        assertEquals(List.of(), thieu);
    }

    /**
     * Đặt ngày bằng {@code setValue} khi màn chưa hiện thì ô chưa có chữ,
     * {@code Ngay.hopLe} coi là ô trống và xóa mất ngày.
     */
    @Test
    void datNgayTuMaBangNgayDat() throws IOException {
        List<String> sai = new ArrayList<>();
        try (Stream<Path> tep = Files.list(THU_MUC)) {
            for (Path p : tep.toList()) {
                String ma = Files.readString(p, StandardCharsets.UTF_8);
                Matcher m = KHAI_BAO.matcher(ma);
                while (m.find()) {
                    if (ma.contains(m.group(1) + ".setValue(")) {
                        sai.add(p.getFileName() + ": " + m.group(1));
                    }
                }
            }
        }
        assertEquals(List.of(), sai);
    }
}
