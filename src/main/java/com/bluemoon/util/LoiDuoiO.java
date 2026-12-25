package com.bluemoon.util;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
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
     * Hiện câu báo dưới mọi ô sai, đặt con trỏ và cuộn tới ô sai đầu tiên.
     *
     * @param cacO ô nhập theo tên ô, đúng thứ tự trên form
     * @param cauCua câu báo của một tên ô, {@code null} khi ô đó đúng
     * @param cuon vùng cuộn chứa form, {@code null} khi màn không cuộn
     * @return {@code false} khi không ô nào có câu báo
     */
    public static boolean hienCacO(Map<?, ? extends Control> cacO,
            Function<Object, String> cauCua, ScrollPane cuon) {
        Control dauTien = null;
        for (Map.Entry<?, ? extends Control> muc : cacO.entrySet()) {
            String cau = cauCua.apply(muc.getKey());
            if (cau != null) {
                hien(muc.getValue(), cau);
                dauTien = dauTien == null ? muc.getValue() : dauTien;
            }
        }
        if (dauTien == null) {
            return false;
        }
        dauTien.requestFocus();
        if (cuon != null) {
            Node o = dauTien.getParent();
            GiaoDienChung.cuonToi(cuon, o);
            // Phần khác của màn còn đổi chiều cao sau câu báo, vd chân màn
            // khi "Thu tất cả" vừa chọn các khoản: cuộn lại khi đã yên.
            Platform.runLater(() -> {
                if (cuon.getScene() != null) {
                    cuon.getScene().getRoot().layout();
                    GiaoDienChung.cuonToi(cuon, o);
                }
            });
        }
        return true;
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
