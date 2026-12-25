package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.Test;

/** Thẻ nổi báo làm xong việc. */
class ThanhCongNoiTest {

    @Test
    void cauCoSoBienLaiThiKhongTuAn() {
        assertTrue(ThanhCongNoi.tuAn("Đã thêm hộ A0601."));
        assertFalse(ThanhCongNoi.tuAn("Đã lưu phiếu PT-2026-00012 cho hộ "
                + "A0601, tổng 500.000 đ."));
    }

    @Test
    void theNoiTrenVungNoiDungNenKhongDayBoCuc() throws Exception {
        GiaoDienThu.chay(() -> {
            Label cau = new Label();
            cau.getStyleClass().add("thong-bao-thanh-cong");
            cau.setVisible(false);
            cau.managedProperty().bind(cau.visibleProperty());
            Button nutIn = new Button("In biên lai");
            nutIn.setId("nutInBienLai");
            HBox hang = new HBox(new Label("lỗi"), cau, nutIn);
            StackPane vung = new StackPane(new VBox(hang));
            vung.getStyleClass().add("vung-than");
            new Scene(vung);

            ThanhCongNoi.gan(cau);
            assertEquals(1, hang.getChildren().size());
            assertEquals(1, vung.getChildren().size());

            cau.setText("Đã lưu phiếu PT-2026-00012.");
            cau.setVisible(true);
            assertEquals(2, vung.getChildren().size());
            assertSame(vung.getChildren().get(1), cau.getParent());
            assertSame(cau.getParent(), nutIn.getParent());

            cau.setVisible(false);
            assertEquals(1, vung.getChildren().size());

            // Màn dùng chung nhãn lỗi: thẻ mới thay thẻ đang hiện.
            ThanhCongNoi.bao(hang, "Đã đổi mật khẩu.");
            ThanhCongNoi.bao(hang, "Đã lưu thông tin cá nhân.");
            assertEquals(2, vung.getChildren().size());

            // Chuyển tab: câu có số biên lai của tab trước cũng cất đi.
            cau.setVisible(true);
            ThanhCongNoi.an(hang);
            assertEquals(1, vung.getChildren().size());
            assertFalse(cau.isVisible());
            return null;
        });
    }
}
