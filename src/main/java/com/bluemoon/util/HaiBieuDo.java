package com.bluemoon.util;

import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Hai khung biểu đồ cạnh nhau, rộng bằng nhau, ẩn hiện cùng lúc bằng một
 * nút ở khung bên phải.
 */
public class HaiBieuDo extends HBox {

    /** Tạo hàng trống; FXML thêm hai {@link KhungBieuDo}. */
    public HaiBieuDo() {
        getStyleClass().add("hai-bieu-do");
        setMinHeight(USE_PREF_SIZE);
        managedProperty().bind(visibleProperty());
        getChildren().addListener((ListChangeListener<Node>) c -> {
            for (Node nut : getChildren()) {
                HBox.setHgrow(nut, Priority.ALWAYS);
                ((KhungBieuDo) nut).setPrefWidth(1);
                ((KhungBieuDo) nut).setMinWidth(0);
            }
            if (getChildren().size() == 2) {
                getChildren().get(1).getStyleClass().add("phai");
                ((KhungBieuDo) getChildren().get(0)).theo(
                        (KhungBieuDo) getChildren().get(1));
            }
        });
    }

    /**
     * Có hoặc không có số liệu cho cả hai biểu đồ.
     *
     * @param co {@code false} thì ẩn cả hai, bảng đã nói lý do
     */
    public void coSoLieu(boolean co) {
        for (Node nut : getChildren()) {
            if (co) {
                ((KhungBieuDo) nut).coSoLieu();
            } else {
                ((KhungBieuDo) nut).khongCoSoLieu("");
            }
        }
        setVisible(co);
    }
}
