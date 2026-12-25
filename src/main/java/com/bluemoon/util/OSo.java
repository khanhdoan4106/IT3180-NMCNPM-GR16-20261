package com.bluemoon.util;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Một ô số tổng: biểu tượng, tên, số, dòng phụ và thanh tỷ trọng mảnh khi
 * cần. Dòng phụ, thanh để trống thì không chiếm chỗ.
 */
public class OSo extends HBox {

    /** Ô quan trọng nhất của màn, mỗi màn chỉ một ô. */
    public static final String CHINH = "chinh";
    /** Ô chuyển khoản. */
    public static final String NGOC = "ngoc";

    private static final double CANH_HINH = 20;

    private final StackPane oHinh = new StackPane();
    private final Label ten = new Label();
    private final Label so = new Label("–");
    private final Label phu = new Label();
    private final ThanhTyLe thanh = new ThanhTyLe();
    private String hinh = "";
    private final NutGiaiThich giaiThich = new NutGiaiThich();
    private String kieu = "";

    /** Tạo ô trống; FXML gán tên, biểu tượng, kiểu sau. */
    public OSo() {
        getStyleClass().addAll("muc-so", "o-so");
        setAlignment(Pos.CENTER_LEFT);
        oHinh.getStyleClass().add("o-hinh");
        ten.getStyleClass().add("nhan-truong");
        so.getStyleClass().add("so-quan-trong");
        phu.getStyleClass().add("dong-phu");
        phu.managedProperty().bind(phu.visibleProperty());
        thanh.managedProperty().bind(thanh.visibleProperty());
        giaiThich.managedProperty().bind(giaiThich.visibleProperty());
        giaiThich.setVisible(false);
        HBox dau = new HBox(ten, giaiThich);
        dau.getStyleClass().add("hang-nhan");
        phu.setVisible(false);
        thanh.setVisible(false);
        ten.setMinWidth(Region.USE_PREF_SIZE);
        so.setMinWidth(Region.USE_PREF_SIZE);
        VBox chu = new VBox(dau, so, phu, thanh);
        chu.getStyleClass().add("chu-o-so");
        chu.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(chu, Priority.ALWAYS);
        getChildren().addAll(oHinh, chu);
    }

    /** @return tên ô */
    public String getTen() {
        return ten.getText();
    }

    /** @param chu tên ô, vd "Tiền mặt" */
    public void setTen(String chu) {
        ten.setText(chu);
    }

    /** @return tên hằng biểu tượng trong {@link BieuTuong} */
    public String getHinh() {
        return hinh;
    }

    /** @param tenHinh tên hằng biểu tượng trong {@link BieuTuong} */
    public void setHinh(String tenHinh) {
        hinh = tenHinh;
        HinhBieuTuong moi = new HinhBieuTuong();
        moi.setCanh(CANH_HINH);
        moi.setTen(tenHinh);
        oHinh.getChildren().setAll(moi);
    }

    /** @return kiểu màu của ô */
    public String getKieu() {
        return kieu;
    }

    /** @param moi {@link #CHINH}, {@link #NGOC} hoặc rỗng */
    public void setKieu(String moi) {
        getStyleClass().remove(kieu);
        kieu = moi;
        if (!moi.isEmpty()) {
            getStyleClass().add(moi);
        }
    }

    /** @return số đang hiện */
    public String getSo() {
        return so.getText();
    }

    /** @param chu số cần hiện, đã định dạng */
    public void setSo(String chu) {
        so.setText(chu);
    }

    /** @return dòng phụ, rỗng khi không có */
    public String getPhu() {
        return phu.getText();
    }

    /** @param chu dòng phụ, rỗng thì ẩn */
    public void setPhu(String chu) {
        phu.setText(chu);
        phu.setVisible(!chu.isEmpty());
    }

    /**
     * Nút (?) cạnh tên ô.
     *
     * @param noiDung các ý, mỗi ý một dòng; rỗng thì không có nút
     */
    public void setGiaiThich(String noiDung) {
        giaiThich.setTieuDe(ten.getText());
        giaiThich.setNoiDung(noiDung);
        giaiThich.setVisible(!noiDung.isEmpty());
    }

    /**
     * Vẽ thanh tỷ trọng.
     *
     * @param phanTram từ 0 đến 100; số âm thì không vẽ thanh
     */
    public void datTyTrong(int phanTram) {
        thanh.setVisible(phanTram >= 0);
        thanh.dat(phanTram);
    }

    /** @return ô chứa biểu tượng 36×36 dùng ở dải số khác */
    static StackPane oHinh(String tenHinh) {
        StackPane o = new StackPane();
        o.getStyleClass().add("o-hinh");
        HinhBieuTuong moi = new HinhBieuTuong();
        moi.setCanh(CANH_HINH);
        moi.setTen(tenHinh);
        o.getChildren().add(moi);
        return o;
    }
}
