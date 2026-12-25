package com.bluemoon.util;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;

/**
 * Dải số tổng của màn: các ô nằm một hàng, hoặc gập lại thành khối khi đứng
 * cạnh biểu đồ ({@link HangTongHop}).
 */
public class DaiSo extends GridPane {

    private static final PseudoClass GAP = PseudoClass.getPseudoClass("gap");
    /** Đủ cho "999.999.999 đ" cỡ số quan trọng và lề hai bên. */
    private static final double RONG_O = 196;

    private boolean gap;
    private int soCotGap = 2;
    private double phanTramDau;

    /** Tạo dải trống; FXML thêm các ô sau. */
    public DaiSo() {
        getStyleClass().add("dai-so");
        getChildren().addListener(
                (javafx.collections.ListChangeListener<Node>) c -> {
                    while (c.next()) {
                        c.getAddedSubList().forEach(o -> o.visibleProperty()
                                .addListener((ob, cu, moi) -> xep()));
                    }
                    xep();
                });
    }

    /** @return số cột khi gập */
    public int getSoCotGap() {
        return soCotGap;
    }

    /** @param soCotGap số cột khi gập */
    public void setSoCotGap(int soCotGap) {
        this.soCotGap = soCotGap;
        xep();
    }

    /** @return phần trăm bề rộng của ô đầu, 0 khi chia đều */
    public double getPhanTramDau() {
        return phanTramDau;
    }

    /** @param phanTram phần trăm bề rộng của ô đầu khi trải một hàng */
    public void setPhanTramDau(double phanTram) {
        phanTramDau = phanTram;
        xep();
    }

    /** @return bề rộng khi gập */
    double rongKhiGap() {
        return soCotGap * RONG_O;
    }

    /**
     * Gập thành khối hoặc trải một hàng.
     *
     * @param moi {@code true} để gập
     */
    void setGap(boolean moi) {
        if (gap != moi) {
            gap = moi;
            pseudoClassStateChanged(GAP, moi);
            xep();
        }
    }

    private void xep() {
        var cacO = getChildren().stream().filter(Node::isVisible).toList();
        int soCot = gap ? soCotGap : Math.max(1, cacO.size());
        getColumnConstraints().clear();
        getRowConstraints().clear();
        for (int i = 0; i < soCot; i++) {
            ColumnConstraints cot = new ColumnConstraints();
            cot.setPercentWidth(gap || phanTramDau == 0 || soCot == 1
                    ? 100.0 / soCot : i == 0 ? phanTramDau
                    : (100 - phanTramDau) / (soCot - 1));
            getColumnConstraints().add(cot);
        }
        for (int i = 0; i < cacO.size(); i++) {
            setConstraints(cacO.get(i), i % soCot, i / soCot);
            if (cacO.get(i) instanceof Region o) {
                o.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            }
            if (i % soCot == 0) {
                RowConstraints hang = new RowConstraints();
                hang.setVgrow(Priority.ALWAYS);
                getRowConstraints().add(hang);
            }
        }
    }
}
