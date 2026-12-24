package com.bluemoon.util;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Một điều cần lưu ý: nút (!) màu hổ phách và một câu ngắn nhìn thấy ngay;
 * bấm nút mới hiện phần giải thích thêm (ui.md). Câu trống thì cả dòng
 * không chiếm chỗ.
 */
public class DongLuuY extends HBox {

    private final NutGiaiThich nut = new NutGiaiThich();
    private final Label chu = new Label();

    /** Tạo dòng trống; FXML gán câu và phần giải thích sau. */
    public DongLuuY() {
        getStyleClass().add("dong-luu-y");
        nut.setLuuY(true);
        chu.setWrapText(true);
        chu.setMinHeight(Region.USE_PREF_SIZE);
        chu.getStyleClass().add("cau-luu-y");
        HBox.setHgrow(chu, Priority.ALWAYS);
        getChildren().setAll(nut, chu);
        visibleProperty().bind(chu.textProperty().isNotEmpty());
        managedProperty().bind(visibleProperty());
    }

    /** @return câu luôn nhìn thấy */
    public String getCau() {
        return chu.getText();
    }

    /** @param cau câu ngắn luôn nhìn thấy; trống thì ẩn cả dòng */
    public void setCau(String cau) {
        chu.setText(cau == null ? "" : cau);
    }

    /** @return tiêu đề hộp giải thích thêm */
    public String getTieuDe() {
        return nut.getTieuDe();
    }

    /** @param tieuDe tiêu đề hộp giải thích thêm */
    public void setTieuDe(String tieuDe) {
        nut.setTieuDe(tieuDe);
    }

    /** @return các ý giải thích thêm, mỗi ý một dòng */
    public String getNoiDung() {
        return nut.getNoiDung();
    }

    /** @param noiDung các ý giải thích thêm, mỗi ý một dòng */
    public void setNoiDung(String noiDung) {
        nut.setNoiDung(noiDung);
    }
}
