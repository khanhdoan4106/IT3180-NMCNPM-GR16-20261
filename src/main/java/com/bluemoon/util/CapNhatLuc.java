package com.bluemoon.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;

/**
 * Ghi "Cập nhật lúc 11:05:32" cạnh mọi nút "Tải lại", để bấm vào là thấy
 * số liệu vừa được đọc lại. Đang có câu lỗi trên màn thì giữ giờ cũ.
 */
final class CapNhatLuc {

    /** Chữ trên nút đọc lại dữ liệu, giống nhau ở mọi màn hình. */
    static final String TAI_LAI = "Tải lại";

    /** Mã nhãn báo lỗi chung ở đầu màn hoặc đầu tab. */
    private static final Set<String> LOI_CHUNG =
            Set.of("thongBaoLoi", "loi");

    private static final DateTimeFormatter GIO =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private CapNhatLuc() {
    }

    /**
     * Ghi giờ đọc số liệu vào gợi ý của nút "Tải lại"; nút khác thì bỏ qua.
     * Giờ đầu tiên là lúc mở màn hình.
     *
     * @param nut nút trong màn hình vừa nạp
     */
    static void gan(Button nut) {
        if (!TAI_LAI.equals(nut.getText()) || nut.getOnAction() == null) {
            return;
        }
        Tooltip goiY = new Tooltip();
        EventHandler<ActionEvent> taiLai = nut.getOnAction();
        nut.setOnAction(e -> {
            taiLai.handle(e);
            ghi(nut, goiY);
        });
        Platform.runLater(() -> ghi(nut, goiY));
    }

    private static void ghi(Button nut, Tooltip goiY) {
        if (!coLoi(phamVi(nut))) {
            goiY.setText(cau(LocalTime.now()));
            nut.setTooltip(goiY);
        }
    }

    /**
     * Câu trong gợi ý của nút.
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
        // Lỗi dưới ô nhập là lỗi của form, không phải lỗi tải.
        if (goc instanceof Label nhan && nhan.getId() != null
                && LOI_CHUNG.contains(nhan.getId())) {
            return !nhan.getText().isBlank();
        }
        return goc instanceof Parent cha && cha.getChildrenUnmodifiable()
                .stream().anyMatch(CapNhatLuc::coLoi);
    }
}
