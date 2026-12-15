package com.bluemoon.util;

import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Locale;
import javafx.util.StringConverter;

/**
 * Số trên trục biểu đồ viết theo kiểu vi-VN: chấm phân cách hàng nghìn,
 * phẩy cho phần thập phân (ui.md "Quy tắc biểu đồ"). Gắn vào trục trong FXML
 * qua thẻ {@code tickLabelFormatter}.
 */
public class DinhDangSoTruc extends StringConverter<Number> {

    private static final Locale VIET_NAM = Locale.forLanguageTag("vi-VN");

    @Override
    public String toString(Number so) {
        return so == null ? "" : NumberFormat.getInstance(VIET_NAM).format(so);
    }

    @Override
    public Number fromString(String chu) {
        return chu == null || chu.isBlank() ? null
                : NumberFormat.getInstance(VIET_NAM)
                        .parse(chu, new ParsePosition(0));
    }
}
