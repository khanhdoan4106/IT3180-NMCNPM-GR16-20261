package com.bluemoon.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;

/**
 * Ghi "Cập nhật lúc 11:05:32" cạnh mọi nút "Tải lại", để bấm vào là thấy
 * số liệu vừa được đọc lại. Đang có câu lỗi trên màn thì giữ giờ cũ.
 */
final class CapNhatLuc {

    /** Chữ trên nút đọc lại dữ liệu, giống nhau ở mọi màn hình. */
    static final String TAI_LAI = "Tải lại";

    private static final DateTimeFormatter GIO =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private CapNhatLuc() {
    }

    /**
     * Đặt nhãn giờ ngay trước nút "Tải lại"; nút khác thì bỏ qua. Giờ đầu
     * tiên là lúc mở màn hình.
     *
     * @param nut nút trong màn hình vừa nạp
     */
    static void gan(Button nut) {
        if (!TAI_LAI.equals(nut.getText()) || nut.getOnAction() == null
                || !(nut.getParent() instanceof Pane hang)) {
            return;
        }
        Label nhan = new Label();
        nhan.getStyleClass().add("so-dong");
        nhan.setMinWidth(Region.USE_PREF_SIZE);
        nhan.managedProperty().bind(nhan.textProperty().isNotEmpty());
        hang.getChildren().add(hang.getChildren().indexOf(nut), nhan);
        EventHandler<ActionEvent> taiLai = nut.getOnAction();
        nut.setOnAction(e -> {
            taiLai.handle(e);
            ghi(nhan);
        });
        Platform.runLater(() -> ghi(nhan));
    }

    private static void ghi(Label nhan) {
        if (!coLoi(phamVi(nhan))) {
            nhan.setText(cau(LocalTime.now()));
        }
    }

    /**
     * Câu ghi cạnh nút.
     *
     * @param luc lúc tải xong
     * @return vd "Cập nhật lúc 11:05:32"
     */
    static String cau(LocalTime luc) {
        return "Cập nhật lúc " + GIO.format(luc);
    }

    /** Màn hình chứa nút; với màn có nhiều tab thì chỉ lấy tab của nút. */
    private static Node phamVi(Node nut) {
        Node goc = nut;
        while (goc.getParent() != null && !goc.getParent().getStyleClass()
                .contains("tab-content-area")) {
            goc = goc.getParent();
        }
        return goc;
    }

    /** Có câu lỗi nào đang hiện trong khối này không. */
    static boolean coLoi(Node goc) {
        if (!goc.isVisible()) {
            return false;
        }
        if (goc instanceof Label nhan
                && nhan.getStyleClass().contains("thong-bao-loi")) {
            return !nhan.getText().isBlank();
        }
        return goc instanceof Parent cha && cha.getChildrenUnmodifiable()
                .stream().anyMatch(CapNhatLuc::coLoi);
    }
}
