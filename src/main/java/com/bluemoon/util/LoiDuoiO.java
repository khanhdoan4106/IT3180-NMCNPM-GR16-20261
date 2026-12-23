package com.bluemoon.util;

import java.util.Objects;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;

/**
 * Câu báo lỗi ngay dưới một ô nhập (ui.md): viền đỏ quanh ô, câu báo ở
 * dưới, tự mất khi người dùng sửa ô. Nhãn báo lỗi được thêm vào khối chứa ô
 * lúc cần nên FXML không phải khai báo sẵn.
 */
public final class LoiDuoiO {

    /** Lớp CSS của ô đang có lỗi. */
    public static final String KIEU_O_SAI = "o-sai";

    private static final String KHOA_NHAN = "bluemoon.loiDuoiO";
    private static final String KHOA_GIA_TRI = "bluemoon.giaTriSai";

    private LoiDuoiO() {
    }

    /**
     * Hiện câu báo lỗi dưới ô; gọi lại thì thay câu cũ.
     *
     * @param o ô nhập, đã nằm trong khối dọc của form
     * @param cau câu báo
     */
    public static void hien(Control o, String cau) {
        Label nhan = nhanCua(o);
        if (nhan == null) {
            nhan = taoNhan();
            o.getProperties().put(KHOA_NHAN, nhan);
            ObservableValue<?> giaTri = giaTri(o);
            // Chỉ bỏ lỗi khi giá trị khác lúc báo: ô ngày bị xóa trắng rồi
            // trả lại đúng chữ đã gõ thì vẫn còn sai.
            giaTri.addListener((ob, cu, moi) -> {
                if (!Objects.equals(giaTri.getValue(),
                        o.getProperties().get(KHOA_GIA_TRI))) {
                    an(o);
                }
            });
        }
        if (nhan.getParent() == null && o.getParent() instanceof Pane khoi) {
            khoi.getChildren().add(
                    khoi.getChildren().indexOf(o) + 1, nhan);
        }
        o.getProperties().put(KHOA_GIA_TRI, giaTri(o).getValue());
        nhan.setText(cau);
        nhan.setVisible(true);
        if (!o.getStyleClass().contains(KIEU_O_SAI)) {
            o.getStyleClass().add(KIEU_O_SAI);
        }
    }

    /**
     * Bỏ câu báo lỗi và viền đỏ của ô.
     *
     * @param o ô nhập
     */
    public static void an(Control o) {
        Label nhan = nhanCua(o);
        if (nhan != null) {
            nhan.setVisible(false);
        }
        o.getStyleClass().remove(KIEU_O_SAI);
    }

    /**
     * Câu báo đang hiện dưới ô.
     *
     * @param o ô nhập
     * @return câu báo, {@code null} khi ô không có lỗi
     */
    public static String cauDangHien(Control o) {
        Label nhan = nhanCua(o);
        return nhan != null && nhan.isVisible() ? nhan.getText() : null;
    }

    private static Label nhanCua(Control o) {
        return (Label) o.getProperties().get(KHOA_NHAN);
    }

    private static ObservableValue<?> giaTri(Control o) {
        if (o instanceof DatePicker ngay) {
            return ngay.getEditor().textProperty();
        }
        if (o instanceof ComboBox<?> chon) {
            return chon.valueProperty();
        }
        return ((TextInputControl) o).textProperty();
    }

    private static Label taoNhan() {
        Label nhan = new Label();
        nhan.getStyleClass().add("thong-bao-loi");
        nhan.setWrapText(true);
        nhan.setMinHeight(Region.USE_PREF_SIZE);
        nhan.managedProperty().bind(nhan.visibleProperty());
        return nhan;
    }
}
