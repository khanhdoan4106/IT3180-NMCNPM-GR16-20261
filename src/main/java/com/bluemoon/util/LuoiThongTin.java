package com.bluemoon.util;

import java.util.Map;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Lưới tên ô và giá trị ở phần chi tiết, mỗi hàng hai ô. Dữ liệu thật thì
 * ghi thành ô có nhãn, không viết thành câu (ui.md).
 */
public final class LuoiThongTin {

    /** Ô chiếm cả hàng vì chữ dài. */
    private static final String CA_HANG = "Ghi chú";

    /** Hai cột rộng bằng nhau, tính theo phần trăm. */
    private static final double NUA = 50;

    private LuoiThongTin() {
    }

    /**
     * Vẽ lại lưới; ô không có giá trị thì bỏ qua.
     *
     * @param luoi lưới kiểu {@code luoi-chi-tiet}
     * @param cacO tên ô và giá trị, theo thứ tự đọc
     */
    public static void hien(GridPane luoi, Map<String, String> cacO) {
        luoi.getChildren().clear();
        if (luoi.getColumnConstraints().isEmpty()) {
            for (int cot = 0; cot < 2; cot++) {
                ColumnConstraints nua = new ColumnConstraints();
                nua.setPercentWidth(NUA);
                luoi.getColumnConstraints().add(nua);
            }
        }
        int viTri = 0;
        for (Map.Entry<String, String> muc : cacO.entrySet()) {
            if (muc.getValue() == null || muc.getValue().isBlank()) {
                continue;
            }
            Label ten = new Label(muc.getKey());
            ten.getStyleClass().add("chu-phu");
            ten.setWrapText(true);
            ten.setMinHeight(Region.USE_PREF_SIZE);
            Label giaTri = "Hình thức".equals(muc.getKey())
                    ? NhanHinh.tao(muc.getValue())
                    : new Label(muc.getValue());
            giaTri.getStyleClass().add("gia-tri-chi-xem");
            giaTri.setWrapText(true);
            giaTri.setMinHeight(Region.USE_PREF_SIZE);
            boolean caHang = CA_HANG.equals(muc.getKey());
            if (caHang && viTri % 2 == 1) {
                viTri++;
            }
            luoi.add(new VBox(ten, giaTri), viTri % 2, viTri / 2,
                    caHang ? 2 : 1, 1);
            viTri++;
        }
    }
}
