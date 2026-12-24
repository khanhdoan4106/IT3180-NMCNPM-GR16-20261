package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.util.GiaoDienThu;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Mọi màn mở được với Controller thật, kể cả khi mất kết nối CSDL. */
class MoMoiManTest {

    private static final Path VIEW =
            Path.of("src/main/resources/com/bluemoon/view");

    @AfterEach
    void dongCuaSo() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    /** Trừ khung cửa sổ chính: phải đăng nhập mới dựng được. */
    private static List<Path> cacMan() throws IOException {
        try (Stream<Path> cacTep = Files.list(VIEW)) {
            return cacTep.filter(t -> t.toString().endsWith(".fxml")
                    && !t.endsWith("cua-so-chinh.fxml")).sorted().toList();
        }
    }

    /**
     * Không có CSDL thì màn vẫn hiện và không rộng quá cửa sổ nhỏ nhất.
     * Máy có tệp cấu hình thì bỏ qua để test đơn vị không đọc CSDL thật.
     */
    @Test
    void matKetNoiVanMoDuocMoiMan() throws Exception {
        assumeFalse(Files.exists(KetNoiCsdl.TEP_CAU_HINH));
        for (Path tep : cacMan()) {
            String ten = tep.getFileName().toString();
            double rong = GiaoDienThu.chay(() -> {
                Parent goc = new FXMLLoader(tep.toUri().toURL()).load();
                new Scene(goc, 1120, 645);
                goc.applyCss();
                goc.layout();
                return ((Region) goc).minWidth(-1);
            });
            assertTrue(rong <= 1120, ten + ": " + rong);
        }
    }

    /** Dấu * đỏ và câu lỗi dưới ô là đủ, không nhắc lại quy ước. */
    @Test
    void khongManNaoNhacLaiQuyUocDauSao() throws Exception {
        for (Path tep : cacMan()) {
            assertFalse(Files.readString(tep).contains("có dấu *"),
                    tep.getFileName().toString());
        }
        Path ma = Path.of("src/main/java/com/bluemoon/controller");
        try (Stream<Path> cacTep = Files.list(ma)) {
            for (Path tep : cacTep.toList()) {
                assertFalse(Files.readString(tep).contains("có dấu *"),
                        tep.getFileName().toString());
            }
        }
    }
}
