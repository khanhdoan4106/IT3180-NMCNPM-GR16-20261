package com.bluemoon.util;

import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Một bước có số thứ tự: đứng trong {@link ThanhBuoc}, hoặc làm tiêu đề cho
 * phần của bước đó trong khung (Thu phí). Bước xong thì số đổi thành dấu
 * tích.
 */
public class MotBuoc extends HBox {

    /** Cạnh dấu tích, tính bằng điểm ảnh. */
    private static final double CANH_TICH = 18;

    private int so = 1;
    private String ten = "";
    private int dangLam = 1;

    /** Tạo bước trống; FXML gán số và tên sau. */
    public MotBuoc() {
        getStyleClass().add("buoc");
    }

    /**
     * Tạo bước đủ thông tin.
     *
     * @param so số thứ tự, từ 1
     * @param ten tên bước
     * @param dangLam bước đang làm của cả việc
     */
    MotBuoc(int so, String ten, int dangLam) {
        this();
        this.so = so;
        this.ten = ten;
        this.dangLam = dangLam;
        veLai();
    }

    /** @return số thứ tự của bước, từ 1 */
    public int getSo() {
        return so;
    }

    /** @param so số thứ tự của bước, từ 1 */
    public void setSo(int so) {
        this.so = so;
        veLai();
    }

    /** @return tên bước */
    public String getTen() {
        return ten;
    }

    /** @param ten tên bước */
    public void setTen(String ten) {
        this.ten = ten;
        veLai();
    }

    /** @param buoc bước đang làm của cả việc, để biết bước này tới đâu */
    public void setDangLam(int buoc) {
        dangLam = buoc;
        veLai();
    }

    /** @return bước này xong, đang làm hay chưa tới */
    ThanhBuoc.TrangThai trangThai() {
        return ThanhBuoc.trangThai(so, dangLam);
    }

    private void veLai() {
        ThanhBuoc.TrangThai tt = trangThai();
        StackPane o = new StackPane(tt == ThanhBuoc.TrangThai.XONG
                ? BieuTuong.tao(BieuTuong.TICH, CANH_TICH)
                : new Label(String.valueOf(so)));
        o.getStyleClass().add("so-buoc");
        Label chu = new Label(ten);
        chu.getStyleClass().add("ten-buoc");
        chu.setMinWidth(Region.USE_PREF_SIZE);
        DauBatBuoc.gan(chu);
        getChildren().setAll(o, chu);
        for (ThanhBuoc.TrangThai t : ThanhBuoc.TrangThai.values()) {
            pseudoClassStateChanged(t.lop, t == tt);
        }
        setAccessibleText("Bước " + so + ": " + ten + ", " + tt.ten);
    }
}
