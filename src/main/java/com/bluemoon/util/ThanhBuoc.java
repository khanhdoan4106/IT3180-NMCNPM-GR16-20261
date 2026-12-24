package com.bluemoon.util;

import java.util.List;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.css.PseudoClass;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Thanh bước của việc làm theo thứ tự (ui.md): bước đã xong có dấu tích,
 * bước đang làm nổi màu chính, bước chưa tới màu nhạt. Controller đặt
 * {@link #setDangLam(int)} theo trạng thái thật của màn.
 */
public class ThanhBuoc extends HBox {

    /** Trạng thái của một bước. */
    enum TrangThai {
        /** Đã làm xong. */
        XONG("xong", "đã xong"),
        /** Đang chờ người dùng làm. */
        DANG_LAM("dang-lam", "đang làm"),
        /** Phải xong bước trước mới tới. */
        CHUA_TOI("chua-toi", "chưa tới");

        final PseudoClass lop;
        final String ten;

        TrangThai(String lop, String ten) {
            this.lop = PseudoClass.getPseudoClass(lop);
            this.ten = ten;
        }
    }

    private final IntegerProperty dangLam = new SimpleIntegerProperty(1);
    private List<String> ten = List.of();

    /** Tạo thanh trống; FXML gán tên các bước sau. */
    public ThanhBuoc() {
        getStyleClass().add("thanh-buoc");
        dangLam.addListener((o, cu, moi) -> veLai());
    }

    /** @return tên các bước, cách nhau bằng dấu gạch đứng */
    public String getCacBuoc() {
        return String.join("|", ten);
    }

    /** @param cacBuoc tên các bước, vd {@code "Chọn tệp|Kiểm tra"} */
    public void setCacBuoc(String cacBuoc) {
        ten = List.of(cacBuoc.split("\\|"));
        veLai();
    }

    /** @return số thứ tự bước đang làm, từ 1 */
    public int getDangLam() {
        return dangLam.get();
    }

    /** @param buoc bước đang làm; lớn hơn số bước nghĩa là xong hết */
    public void setDangLam(int buoc) {
        dangLam.set(buoc);
    }

    /** @return bước đang làm, để gắn với trạng thái của màn */
    public IntegerProperty dangLamProperty() {
        return dangLam;
    }

    /**
     * Trạng thái của một bước.
     *
     * @param buoc số thứ tự bước, từ 1
     * @param dangLam bước đang làm
     * @return trạng thái
     */
    static TrangThai trangThai(int buoc, int dangLam) {
        if (buoc < dangLam) {
            return TrangThai.XONG;
        }
        return buoc == dangLam ? TrangThai.DANG_LAM : TrangThai.CHUA_TOI;
    }

    private void veLai() {
        getChildren().clear();
        for (int i = 1; i <= ten.size(); i++) {
            TrangThai tt = trangThai(i, dangLam.get());
            if (i > 1) {
                Region noi = new Region();
                noi.getStyleClass().add("noi-buoc");
                noi.pseudoClassStateChanged(TrangThai.CHUA_TOI.lop,
                        tt == TrangThai.CHUA_TOI);
                HBox.setHgrow(noi, Priority.ALWAYS);
                getChildren().add(noi);
            }
            getChildren().add(new MotBuoc(i, ten.get(i - 1),
                    dangLam.get()));
        }
    }
}
