package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.Test;

/** Đọc dữ liệu hỏng thì bảng không được nói "Chưa có…". */
class BangChuaTaiDuocTest {

    private static final Path CONTROLLER =
            Path.of("src/main/java/com/bluemoon/controller");

    @Test
    void cauNoiCachThuLai() {
        assertEquals("Chưa tải được dữ liệu. Bấm “Tải lại” để thử lại.",
                CotBang.CHUA_TAI_DUOC);
        assertFalse(CotBang.CHUA_TAI_MO_LAI.contains("Chưa có"));
    }

    @Test
    void moiManCoBangDeuBaoChuaTaiVaTraLai() throws IOException {
        try (Stream<Path> tep = Files.list(CONTROLLER)) {
            List<String> thieu = tep.filter(BangChuaTaiDuocTest::coBangTuCsdl)
                    .filter(p -> !doc(p).contains("CotBang.chuaTaiDuoc(")
                            || !doc(p).contains("CotBang.daTai("))
                    .map(p -> p.getFileName().toString()).toList();
            assertEquals(List.of(), thieu);
        }
    }

    /** Màn có bảng đọc từ CSDL; Nhập thu hộ đọc bảng từ tệp CSV. */
    private static boolean coBangTuCsdl(Path tep) {
        String ma = doc(tep);
        return !tep.endsWith("NhapThuHoController.java")
                && ma.replaceAll("\\s+", " ")
                        .matches("(?s).*@FXML private TableView<.*");
    }

    private static String doc(Path tep) {
        try {
            return Files.readString(tep);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
