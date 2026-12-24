package com.bluemoon.controller;

import com.bluemoon.util.Ngay;
import java.time.LocalDate;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Bảng các khoản còn nợ của một hộ (Tra cứu phí, Hộ nợ đọng): phần chi tiết
 * hẹp thì bỏ cột Hạn nộp, ghi hạn dưới tên khoản thu để không phải cuộn
 * ngang.
 */
final class HanNopTheoBang {

    /** Bảng hẹp hơn mức này thì ghi hạn nộp dưới tên khoản. */
    private static final double BANG_HEP = 600;

    private HanNopTheoBang() {
    }

    /**
     * Gắn cách hiện hạn nộp theo bề rộng bảng.
     *
     * @param bang bảng các khoản còn nợ
     * @param cotKhoan cột tên khoản thu
     * @param cotHan cột hạn nộp
     * @param ten tên khoản thu của một dòng
     * @param han hạn nộp của một dòng
     * @param <S> kiểu dòng của bảng
     */
    static <S> void gan(TableView<S> bang, TableColumn<S, String> cotKhoan,
            TableColumn<S, String> cotHan, Function<S, String> ten,
            Function<S, LocalDate> han) {
        cotKhoan.setCellValueFactory(d -> {
            S dong = d.getValue();
            return new SimpleStringProperty(cotHan.isVisible()
                    ? ten.apply(dong) : ten.apply(dong) + "\n"
                            + hanDuoiTen(han.apply(dong), LocalDate.now()));
        });
        bang.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            if (rong != cotHan.isVisible()) {
                cotHan.setVisible(rong);
                bang.refresh();
            }
        });
    }

    /**
     * Hạn nộp ghi dưới tên khoản thu.
     *
     * @param han ngày cuối còn được nộp đúng hạn
     * @param tinhToi ngày xem
     * @return vd "Hạn 30/11/2026 – Quá hạn"
     */
    static String hanDuoiTen(LocalDate han, LocalDate tinhToi) {
        return "Hạn " + Ngay.hanNopMotDong(han, tinhToi);
    }
}
