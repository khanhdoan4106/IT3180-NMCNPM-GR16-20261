package com.bluemoon.util;

import java.util.function.ToIntFunction;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Thanh tiến độ mảnh, luôn đi kèm số phần trăm viết bằng chữ. Một
 * màu cho mọi tỷ lệ; lớp "con-thieu" dùng khi thanh vẽ phần còn thiếu.
 */
public class ThanhTyLe extends Region {

    private static final double CAO = 6;
    private static final int DU = 100;
    /** Đủ cho "100%", nên mọi thanh trong cột dài bằng nhau. */
    private static final double RONG_SO = 46;
    /** Đã thu chút ít thì vẫn phải nhìn thấy. */
    private static final double IT_NHAT = 3;

    private final Region phan = new Region();
    private int phanTram;

    /** Tạo thanh 0%. */
    public ThanhTyLe() {
        getStyleClass().add("thanh-ty-le");
        phan.getStyleClass().add("phan-da-dat");
        getChildren().add(phan);
        setMinHeight(CAO);
        setPrefHeight(CAO);
        setMaxHeight(CAO);
        dat(0);
    }

    /**
     * Đặt tỷ lệ.
     *
     * @param tyLe phần trăm, từ 0 đến 100
     */
    public final void dat(int tyLe) {
        phanTram = Math.max(0, Math.min(DU, tyLe));
        requestLayout();
    }

    /** @return phần trăm đang hiện */
    public int getPhanTram() {
        return phanTram;
    }

    @Override
    protected void layoutChildren() {
        double rong = phanTram == 0 ? 0
                : Math.max(IT_NHAT, getWidth() * phanTram / DU);
        phan.resizeRelocate(0, 0, rong, getHeight());
    }

    /**
     * Vẽ cột tỷ lệ: thanh tiến độ rồi số phần trăm trên cùng một hàng,
     * số nằm sát phải như các cột số khác.
     *
     * @param cot cột chữ "78%"
     * @param tyLe phần trăm của một dòng
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void gan(TableColumn<S, String> cot,
            ToIntFunction<S> tyLe) {
        cot.setCellFactory(c -> new TableCell<>() {
            private final ThanhTyLe thanh = new ThanhTyLe();
            private final Label so = new Label();
            private final HBox khoi = new HBox(thanh, so);

            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                HBox.setHgrow(thanh, Priority.ALWAYS);
                thanh.setMaxWidth(Double.MAX_VALUE);
                so.setMinWidth(RONG_SO);
                so.setAlignment(Pos.CENTER_RIGHT);
                khoi.getStyleClass().add("hang-ty-le");
                getStyleClass().add("o-ty-le");
            }

            @Override
            protected void layoutChildren() {
                khoi.setPrefWidth(getWidth() - snappedLeftInset()
                        - snappedRightInset());
                super.layoutChildren();
            }

            @Override
            protected void updateItem(String chu, boolean trong) {
                super.updateItem(chu, trong);
                S dong = trong ? null : getTableRow().getItem();
                setText(dong == null ? null : chu);
                setGraphic(dong == null ? null : khoi);
                if (dong != null) {
                    so.setText(chu);
                    thanh.dat(tyLe.applyAsInt(dong));
                }
            }
        });
    }
}
