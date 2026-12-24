package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Mọi nút khai báo trong FXML đều có việc để làm, và mọi việc khai báo đều
 * có hàm trong controller.
 */
class NutCoXuLyTest {

    private static final Path VIEW =
            Path.of("src/main/resources/com/bluemoon/view");
    private static final Path MA = Path.of("src/main/java");
    private static final Pattern NUT =
            Pattern.compile("<(?:Button|Hyperlink|MenuItem)\\b[^>]*>");
    private static final Pattern VIEC =
            Pattern.compile("\\bon[A-Z]\\w*=\"#(\\w+)\"");
    private static final Pattern MA_O =
            Pattern.compile("fx:id=\"(\\w+)\"");
    private static final Pattern LOP =
            Pattern.compile("fx:controller=\"([\\w.]+)\"");

    @Test
    void moiNutDeuCoXuLy() throws IOException {
        int soNut = 0;
        for (Path tep : cacTep()) {
            String fxml = Files.readString(tep);
            String ma = maController(fxml);
            Matcher nut = NUT.matcher(fxml);
            while (nut.find()) {
                soNut++;
                if (nut.group().contains("onAction=")) {
                    continue;
                }
                Matcher id = MA_O.matcher(nut.group());
                assertTrue(id.find(), tep + ": nút không có xử lý "
                        + nut.group());
                // Nút in biên lai được gắn việc qua InBienLai.
                assertTrue(ma.contains(id.group(1) + ".setOnAction(")
                        || ma.contains(".hienNut(" + id.group(1)),
                        tep + ": nút " + id.group(1) + " không có xử lý");
            }
        }
        assertTrue(soNut > 50, "Đọc được " + soNut + " nút");
    }

    @Test
    void moiViecKhaiBaoDeuCoHam() throws IOException {
        for (Path tep : cacTep()) {
            String fxml = Files.readString(tep);
            String ma = maController(fxml);
            Matcher viec = VIEC.matcher(fxml);
            while (viec.find()) {
                assertTrue(ma.contains("void " + viec.group(1) + "("),
                        tep + ": không có hàm " + viec.group(1));
            }
        }
    }

    @Test
    void gioCapNhatGhiDuGiay() {
        assertEquals("Cập nhật lúc 11:05:32",
                CapNhatLuc.cau(LocalTime.of(11, 5, 32, 999)));
    }

    private static List<Path> cacTep() throws IOException {
        try (Stream<Path> tep = Files.list(VIEW)) {
            return tep.filter(p -> p.toString().endsWith(".fxml")).toList();
        }
    }

    private static String maController(String fxml)
            throws IOException {
        Matcher lop = LOP.matcher(fxml);
        if (!lop.find()) {
            return "";
        }
        return Files.readString(MA.resolve(
                lop.group(1).replace('.', '/') + ".java"));
    }
}
