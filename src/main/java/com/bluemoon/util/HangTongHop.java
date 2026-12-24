package com.bluemoon.util;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

/**
 * Phần tổng hợp trên đầu một màn: biểu đồ bên trái, dải số gập lại bên
 * phải, nên bảng bên dưới vẫn còn chỗ. Biểu đồ đang ẩn hoặc cửa sổ hẹp thì
 * dải số trải một hàng, biểu đồ nằm dưới.
 */
public class HangTongHop extends Pane {

    /** Hẹp hơn mức này thì xếp dọc. */
    private static final double NGUONG = 860;

    private KhungBieuDo khung;
    private DaiSo dai;
    private boolean canhNhau;

    /** Tạo phần tổng hợp trống; FXML thêm dải số và khung biểu đồ. */
    public HangTongHop() {
        getStyleClass().add("hang-tong-hop");
        setMinHeight(USE_PREF_SIZE);
        getChildren().addListener(
                (javafx.collections.ListChangeListener<Node>) c -> {
                    for (Node nut : getChildren()) {
                        if (nut instanceof KhungBieuDo moi && khung == null) {
                            khung = moi;
                            moi.dangVeProperty().addListener(o -> xepLai());
                        } else if (nut instanceof DaiSo moi && dai == null) {
                            dai = moi;
                            moi.visibleProperty().addListener(
                                    o -> xepLai());
                        }
                    }
                });
        widthProperty().addListener(o -> xepLai());
    }

    private void xepLai() {
        if (khung == null || dai == null) {
            return;
        }
        canhNhau = getWidth() >= NGUONG && khung.isDangVe()
                && dai.isVisible();
        dai.setGap(canhNhau);
        requestLayout();
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;
    }

    private double rongDai() {
        return Math.min(dai.rongKhiGap(), getWidth() / 2);
    }

    @Override
    protected double computePrefHeight(double rong) {
        double r = rong > 0 ? rong : getWidth();
        if (canhNhau) {
            return Math.ceil(Math.max(khung.prefHeight(r - rongDai()),
                    dai.prefHeight(rongDai())));
        }
        double cao = 0;
        for (Node nut : getManagedChildren()) {
            cao += Math.ceil(nut.prefHeight(r));
        }
        return cao;
    }

    @Override
    protected void layoutChildren() {
        double r = getWidth();
        if (canhNhau) {
            khung.resizeRelocate(0, 0, r - rongDai(), getHeight());
            dai.resizeRelocate(r - rongDai(), 0, rongDai(), getHeight());
            return;
        }
        double y = 0;
        for (Node nut : getManagedChildren()) {
            double cao = Math.ceil(nut.prefHeight(r));
            nut.resizeRelocate(0, y, r, cao);
            y += cao;
        }
    }
}
