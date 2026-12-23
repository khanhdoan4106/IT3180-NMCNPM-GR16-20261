package com.bluemoon.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.beans.Observable;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

/**
 * Dấu * của ô bắt buộc màu đỏ, phần chữ còn lại giữ màu cũ (ui.md). Chữ
 * của nhãn không đổi: chỉ tô riêng một ký tự khi vẽ, nên nhãn đổi chữ khi
 * đang chạy, nhãn xuống dòng vẫn đúng.
 */
public final class DauBatBuoc {

    /** Trùng {@code -mau-loi} trong giao-dien.css (có test đối chiếu). */
    static final Color MAU = Color.web("#B91C1C");

    /** Cuối nhãn, trước dấu đóng ngoặc, hoặc trong câu "ô có dấu *". */
    private static final Pattern DAU =
            Pattern.compile("(?:\\s|dấu\\s)(\\*)(?=$|\\)|\\slà bắt buộc)");

    private static final String KHOA = "bluemoon.dauBatBuoc";

    private DauBatBuoc() {
    }

    /**
     * Tô đỏ dấu * của nhãn, kể cả khi nhãn đổi chữ sau này; nhãn không có
     * dấu * của ô bắt buộc thì không đổi gì. Gọi nhiều lần cũng được.
     *
     * @param nhan nhãn của ô nhập hoặc câu giải thích
     */
    public static void gan(Label nhan) {
        if (nhan.getProperties().putIfAbsent(KHOA, true) != null) {
            return;
        }
        // Chữ của nhãn là một nút Text chỉ có sau khi nhãn được vẽ.
        nhan.getChildrenUnmodifiable().addListener(
                (ListChangeListener<Node>) doi -> toChuCon(nhan));
        toChuCon(nhan);
    }

    private static void toChuCon(Label nhan) {
        for (Node con : nhan.getChildrenUnmodifiable()) {
            if (con instanceof Text chu
                    && chu.getProperties().putIfAbsent(KHOA, true) == null) {
                chu.setSelectionFill(MAU);
                chu.textProperty().addListener((Observable o) -> to(chu));
                to(chu);
            }
        }
    }

    private static void to(Text chu) {
        int viTri = viTri(chu.getText());
        chu.setSelectionStart(viTri);
        chu.setSelectionEnd(viTri < 0 ? -1 : viTri + 1);
    }

    /**
     * Vị trí dấu * của ô bắt buộc trong chữ của nhãn.
     *
     * @param chu chữ của nhãn
     * @return vị trí tính từ 0, -1 khi không có
     */
    static int viTri(String chu) {
        Matcher m = DAU.matcher(chu == null ? "" : chu);
        return m.find() ? m.start(1) : -1;
    }
}
