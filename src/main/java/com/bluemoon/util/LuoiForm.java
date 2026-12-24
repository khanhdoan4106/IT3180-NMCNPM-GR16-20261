package com.bluemoon.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;

/**
 * Lưới form ba cột (ui.md, mục Bố cục): lưới hẹp hơn
 * {@link #NGUONG_HAI_COT} điểm ảnh thì xếp lại thành hai cột để nhãn và ô
 * nhập không bị chật. Các ô giữ thứ tự đọc từ trái sang phải, trên xuống
 * dưới như khai báo trong FXML; ô bị ẩn thì các ô sau dồn lên.
 */
public final class LuoiForm {

    /** Lưới hẹp hơn mức này (điểm ảnh) thì chỉ còn hai cột. */
    public static final double NGUONG_HAI_COT = 900;

    /** Số cột khi lưới đủ rộng. */
    static final int SO_COT_RONG = 3;

    /** Số cột khi lưới hẹp. */
    static final int SO_COT_HEP = 2;

    private LuoiForm() {
    }

    /**
     * Số cột cho lưới rộng {@code beRong}; chưa biết bề rộng (0) thì coi
     * là rộng.
     *
     * @param beRong bề rộng lưới (điểm ảnh)
     * @return 3 hoặc 2
     */
    static int soCot(double beRong) {
        return beRong > 0 && beRong < NGUONG_HAI_COT ? SO_COT_HEP
                : SO_COT_RONG;
    }

    /**
     * Cho lưới form tự đổi giữa ba và hai cột theo bề rộng.
     *
     * @param luoi lưới form (lớp {@code luoi-form}) có ba cột
     */
    public static void gan(GridPane luoi) {
        List<Node> cacO = theoThuTuDoc(luoi);
        xep(luoi, cacO, soCot(luoi.getWidth()));
        for (Node o : cacO) {
            o.managedProperty().addListener((ob, cu, moi) -> xep(luoi, cacO,
                    luoi.getColumnConstraints().size()));
        }
        luoi.widthProperty().addListener((o, cu, moi) -> {
            int soCot = soCot(moi.doubleValue());
            if (soCot != luoi.getColumnConstraints().size()) {
                xep(luoi, cacO, soCot);
                // Đổi cột ngay giữa lượt xếp chỗ thì khung chứa vẫn giữ
                // chiều cao cũ, thừa một khoảng trống dưới lưới.
                Platform.runLater(luoi::requestLayout);
            }
        });
    }

    /**
     * Các ô của lưới theo thứ tự đọc: theo hàng rồi theo cột.
     *
     * @param luoi lưới form
     * @return danh sách ô
     */
    static List<Node> theoThuTuDoc(GridPane luoi) {
        List<Node> cacO = new ArrayList<>(luoi.getChildren());
        cacO.sort(Comparator.comparingInt((Node o) -> chiSo(
                GridPane.getRowIndex(o))).thenComparingInt(
                        o -> chiSo(GridPane.getColumnIndex(o))));
        return cacO;
    }

    /**
     * Đặt lại cột đều nhau và vị trí từng ô cho {@code soCot} cột. Ô đang
     * ẩn ({@code managed = false}) không chiếm chỗ.
     *
     * @param luoi lưới form
     * @param cacO các ô theo thứ tự đọc
     * @param soCot số cột mới
     */
    static void xep(GridPane luoi, List<Node> cacO, int soCot) {
        List<ColumnConstraints> cot = new ArrayList<>();
        for (int i = 0; i < soCot; i++) {
            ColumnConstraints rang = new ColumnConstraints();
            rang.setPercentWidth(100.0 / soCot);
            cot.add(rang);
        }
        luoi.getColumnConstraints().setAll(cot);
        int i = 0;
        for (Node o : cacO) {
            if (o.isManaged()) {
                GridPane.setRowIndex(o, i / soCot);
                GridPane.setColumnIndex(o, i % soCot);
                i++;
            }
        }
    }

    private static int chiSo(Integer giaTri) {
        return giaTri == null ? 0 : giaTri;
    }
}
