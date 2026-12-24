package com.bluemoon.controller;

import com.bluemoon.util.CotBang;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.MucDo;
import com.bluemoon.util.Ngay;
import java.time.LocalDate;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableCell;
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

    /** Hẹp hơn mức này thì ghi cả tháng sau tên khoản. */
    private static final double BANG_NHO = 450;

    private HanNopTheoBang() {
    }

    /**
     * Gắn cách hiện hạn nộp theo bề rộng bảng.
     *
     * @param bang bảng các khoản còn nợ
     * @param cotThang cột tháng của khoản
     * @param cotKhoan cột tên khoản thu
     * @param cotHan cột hạn nộp
     * @param ten tên khoản thu của một dòng
     * @param han hạn nộp của một dòng
     * @param <S> kiểu dòng của bảng
     */
    static <S> void gan(TableView<S> bang, TableColumn<S, String> cotThang,
            TableColumn<S, String> cotKhoan, TableColumn<S, String> cotHan,
            Function<S, String> ten,
            Function<S, LocalDate> han) {
        cotKhoan.setCellValueFactory(d -> {
            S dong = d.getValue();
            String nhan = ten.apply(dong) + (cotThang.isVisible() ? ""
                    : " " + cotThang.getCellObservableValue(dong)
                            .getValue());
            return new SimpleStringProperty(nhan);
        });
        CotBang.hienDuNoiDung(cotKhoan, dong -> cotHan.isVisible() ? null
                : hanDuoiTen(han.apply(dong), HomNay.ngay().get()),
                dong -> "han-nop " + MucDo.lop(MucDo.hanNop(
                        han.apply(dong), HomNay.ngay().get())));
        cotHan.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String chu, boolean trong) {
                super.updateItem(chu, trong);
                S dong = trong ? null : getTableRow().getItem();
                setText(dong == null ? null : chu);
                getStyleClass().remove("han-nop");
                if (dong != null) {
                    getStyleClass().add("han-nop");
                    MucDo.dat(this, MucDo.hanNop(han.apply(dong),
                            HomNay.ngay().get()));
                }
            }
        });
        bang.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            boolean nho = moi.doubleValue() < BANG_NHO;
            if (rong != cotHan.isVisible() || nho == cotThang.isVisible()) {
                cotHan.setVisible(rong);
                cotThang.setVisible(!nho);
                bang.refresh();
            }
        });
    }

    /**
     * Hạn nộp ghi dưới tên khoản thu.
     *
     * @param han ngày cuối còn được nộp đúng hạn
     * @param tinhToi ngày xem
     * @return vd "Quá hạn 30/11/2026", "Hạn 31/12/2026"
     */
    static String hanDuoiTen(LocalDate han, LocalDate tinhToi) {
        return (han.isBefore(tinhToi) ? "Quá hạn " : "Hạn ")
                + Ngay.dinhDang(han);
    }
}
