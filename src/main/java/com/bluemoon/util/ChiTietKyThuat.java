package com.bluemoon.util;

import com.bluemoon.dao.LoiCsdl;
import javafx.beans.binding.Bindings;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

/**
 * Mục "Chi tiết kỹ thuật" thu gọn dưới câu báo lỗi CSDL. Người dùng thấy câu
 * dễ hiểu; người cài đặt bấm mở để xem tên tệp, lệnh cần chạy, mã lỗi.
 * {@link GiaoDienChung} gắn cho mọi nhãn nên nơi báo lỗi không phải làm gì.
 */
final class ChiTietKyThuat {

    static final String MO = "Chi tiết kỹ thuật";
    static final String THU = "Ẩn chi tiết";

    /** Bề rộng khi nhãn chưa dàn xong, tính bằng điểm ảnh. */
    private static final double RONG_TAM = 320;

    private ChiTietKyThuat() {
    }

    /**
     * Theo dõi chữ của nhãn: là lỗi CSDL thì thêm mục chi tiết, đang thu
     * gọn; đổi sang câu khác thì bỏ đi.
     *
     * @param nhan nhãn có thể hiện câu báo lỗi
     */
    static void gan(Label nhan) {
        nhan.textProperty().addListener((o, cu, moi) -> capNhat(nhan));
        capNhat(nhan);
    }

    private static void capNhat(Label nhan) {
        if (LoiNgoaiDuKien.chiTietCua(nhan.getText()).isPresent()) {
            nhan.setGraphic(tao(nhan));
            nhan.setContentDisplay(ContentDisplay.BOTTOM);
        } else if (nhan.getGraphic() instanceof VBox khoi
                && khoi.getStyleClass().contains("chi-tiet-ky-thuat")) {
            nhan.setGraphic(null);
        }
    }

    private static VBox tao(Label nhan) {
        Text chu = new Text();
        chu.getStyleClass().add("chu-chi-tiet");
        Hyperlink nut = new Hyperlink(MO);
        VBox khoi = new VBox(nut);
        khoi.getStyleClass().add("chi-tiet-ky-thuat");
        // Nhãn đặt phần dưới chữ vào giữa; kéo về mép trái cho thẳng câu
        khoi.translateXProperty().bind(Bindings.createDoubleBinding(
                () -> nhan.getPadding().getLeft() - khoi.getLayoutX(),
                khoi.layoutXProperty(), nhan.paddingProperty()));
        nut.setOnAction(e -> {
            boolean mo = khoi.getChildren().size() == 1;
            if (mo) {
                chu.setText(LoiNgoaiDuKien.chiTietCua(nhan.getText())
                        .orElse(""));
                chu.setWrappingWidth(Math.max(RONG_TAM, nhan.getWidth()));
                khoi.getChildren().add(chu);
            } else {
                khoi.getChildren().remove(chu);
            }
            nut.setText(mo ? THU : MO);
            if (nhan.getScene() != null
                    && nhan.getScene().getRoot() instanceof DialogPane) {
                nhan.getScene().getWindow().sizeToScene();
            }
        });
        return khoi;
    }
}
