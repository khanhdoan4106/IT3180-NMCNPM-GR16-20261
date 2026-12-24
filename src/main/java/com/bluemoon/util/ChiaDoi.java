package com.bluemoon.util;

import java.util.List;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.css.PseudoClass;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;

/**
 * Danh sách và chi tiết trong cùng một khung (ui.md): đủ rộng thì chi tiết
 * đứng bên phải danh sách, cửa sổ hẹp thì xuống dưới. Phần thứ nhất là
 * danh sách, phần thứ hai là chi tiết; ẩn phần thứ hai thì danh sách chiếm
 * hết chỗ.
 */
public class ChiaDoi extends Pane {

    /** Rộng từ mức này thì chia hai cột, tính bằng điểm ảnh. */
    public static final double NGUONG = 960;

    private static final PseudoClass HAI_COT =
            PseudoClass.getPseudoClass("hai-cot");
    private static final double TY_LE_MAC_DINH = 0.55;
    private static final double CAO_TREN_MAC_DINH = 214;

    /** Danh sách không thấp hơn mức này: tiêu đề cột và hai dòng. */
    private static final double CAO_TREN_IT_NHAT = 132;

    private final ReadOnlyBooleanWrapper haiCot =
            new ReadOnlyBooleanWrapper(false);
    private double nguong = NGUONG;
    private double tyLe = TY_LE_MAC_DINH;
    private double tyLeHep;
    private double caoTren = CAO_TREN_MAC_DINH;
    private ScrollPane cuon;

    /** Tạo khung chia đôi trống. */
    public ChiaDoi() {
        getStyleClass().add("chia-doi");
        haiCot.addListener((o, cu, moi) ->
                pseudoClassStateChanged(HAI_COT, moi));
        widthProperty().addListener((o, cu, moi) ->
                haiCot.set(moi.doubleValue() >= nguong));
        parentProperty().addListener((o, cu, moi) -> timVungCuon());
    }

    private void timVungCuon() {
        Parent cha = getParent();
        while (cha != null && !(cha instanceof ScrollPane)) {
            cha = cha.getParent();
        }
        if (cha instanceof ScrollPane moi && moi != cuon) {
            cuon = moi;
            cuon.viewportBoundsProperty().addListener(
                    (o, cu, vung) -> requestLayout());
        }
    }

    /** @return danh sách và chi tiết có đang đứng cạnh nhau không */
    public ReadOnlyBooleanProperty haiCotProperty() {
        return haiCot.getReadOnlyProperty();
    }

    /** @return danh sách và chi tiết có đang đứng cạnh nhau không */
    public boolean isHaiCot() {
        return haiCot.get();
    }

    /** @return bề rộng bắt đầu chia hai cột */
    public double getNguong() {
        return nguong;
    }

    /** @param nguong bề rộng bắt đầu chia hai cột */
    public void setNguong(double nguong) {
        this.nguong = nguong;
        requestLayout();
    }

    /** @return phần bề rộng dành cho danh sách khi chia hai cột */
    public double getTyLe() {
        return tyLe;
    }

    /** @param tyLe phần bề rộng dành cho danh sách, từ 0 đến 1 */
    public void setTyLe(double tyLe) {
        this.tyLe = tyLe;
        requestLayout();
    }

    /** @return như {@link #getTyLe}, khi khung hẹp hơn {@link #NGUONG} */
    public double getTyLeHep() {
        return tyLeHep;
    }

    /**
     * Đặt tỷ lệ riêng cho cửa sổ nhỏ, khi danh sách chỉ còn cột chính.
     *
     * @param tyLeHep từ 0 đến 1; 0 thì dùng chung {@link #getTyLe}
     */
    public void setTyLeHep(double tyLeHep) {
        this.tyLeHep = tyLeHep;
        requestLayout();
    }

    /** @return chiều cao tối đa của danh sách khi chi tiết ở dưới */
    public double getCaoTren() {
        return caoTren;
    }

    /** @param caoTren chiều cao tối đa của danh sách khi xếp dọc */
    public void setCaoTren(double caoTren) {
        this.caoTren = caoTren;
        requestLayout();
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;
    }

    private List<Node> phan() {
        return getManagedChildren();
    }

    private double rongTrai(double rong) {
        return snapSizeX(rong
                * (tyLeHep > 0 && rong < NGUONG ? tyLeHep : tyLe));
    }

    @Override
    protected double computePrefWidth(double cao) {
        return nguong;
    }

    @Override
    protected double computeMinWidth(double cao) {
        return 0;
    }

    @Override
    protected double computePrefHeight(double rong) {
        double w = rong < 0 ? getWidth() : rong;
        List<Node> p = phan();
        if (p.isEmpty()) {
            return 0;
        }
        if (p.size() == 1) {
            return p.get(0).prefHeight(w);
        }
        return w >= nguong
                ? Math.max(p.get(0).prefHeight(rongTrai(w)),
                        p.get(1).prefHeight(w - rongTrai(w)))
                : caoXepDoc(p, w, 0) + p.get(1).prefHeight(w);
    }

    @Override
    protected double computeMinHeight(double rong) {
        double w = rong < 0 ? getWidth() : rong;
        List<Node> p = phan();
        if (p.isEmpty()) {
            return 0;
        }
        if (p.size() == 1) {
            return p.get(0).minHeight(w);
        }
        return w >= nguong
                ? Math.max(p.get(0).minHeight(rongTrai(w)),
                        p.get(1).minHeight(w - rongTrai(w)))
                : computePrefHeight(w);
    }

    /** Chiều cao danh sách khi xếp dọc: thừa chỗ thì cao thêm. */
    private double caoXepDoc(List<Node> p, double rong, double cao) {
        double can = p.get(0).prefHeight(rong);
        // Chừa chỗ cho phần đầu chi tiết, để biết bên dưới còn chi tiết.
        double khung = cuon == null || !(p.get(1) instanceof Pane chiTiet)
                || chiTiet.getChildren().isEmpty() ? caoTren
                : cuon.getViewportBounds().getHeight()
                        - chiTiet.getChildren().get(0).prefHeight(rong);
        double tren = caoTren > CAO_TREN_MAC_DINH ? caoTren
                : Math.max(CAO_TREN_IT_NHAT, Math.min(caoTren, khung));
        return Math.min(can, Math.max(tren,
                cao - p.get(1).prefHeight(rong)));
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        List<Node> p = phan();
        if (p.isEmpty()) {
            return;
        }
        if (p.size() == 1) {
            p.get(0).resizeRelocate(0, 0, w, h);
        } else if (w >= nguong) {
            double trai = rongTrai(w);
            p.get(0).resizeRelocate(0, 0, trai, h);
            p.get(1).resizeRelocate(trai, 0, w - trai, h);
        } else {
            double tren = snapSizeY(caoXepDoc(p, w, h));
            p.get(0).resizeRelocate(0, 0, w, tren);
            p.get(1).resizeRelocate(0, tren, w, h - tren);
        }
    }
}
