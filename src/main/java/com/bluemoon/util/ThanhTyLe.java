package com.bluemoon.util;

import com.bluemoon.util.NhanTrangThai.Kieu;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Thanh tiến độ mảnh, luôn đi kèm số phần trăm viết bằng chữ. Màu theo
 * {@link MucDo#tyLe}.
 */
public class ThanhTyLe extends Region {

    private static final double CAO = 6;
    private static final int DU = 100;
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
        dat(0, Kieu.THONG_TIN);
    }

    /**
     * Đặt tỷ lệ và màu.
     *
     * @param tyLe phần trăm, từ 0 đến 100
     * @param kieu ý nghĩa của tỷ lệ
     */
    public final void dat(int tyLe, Kieu kieu) {
        phanTram = Math.max(0, Math.min(DU, tyLe));
        MucDo.dat(this, kieu);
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
     * Vẽ cột tỷ lệ: số phần trăm, bên dưới là thanh tiến độ.
     *
     * @param cot cột chữ "78%"
     * @param tyLe phần trăm của một dòng
     * @param kieu ý nghĩa của một dòng
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void gan(TableColumn<S, String> cot,
            ToIntFunction<S> tyLe, Function<S, Kieu> kieu) {
        cot.setCellFactory(c -> new TableCell<>() {
            private final ThanhTyLe thanh = new ThanhTyLe();
            private final Label so = new Label();
            private final VBox khoi = new VBox(so, thanh);

            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                so.setMaxWidth(Double.MAX_VALUE);
                so.getStyleClass().add("so-ty-le");
                getStyleClass().add("o-ty-le");
            }

            @Override
            protected void updateItem(String chu, boolean trong) {
                super.updateItem(chu, trong);
                S dong = trong ? null : getTableRow().getItem();
                setText(dong == null ? null : chu);
                setGraphic(dong == null ? null : khoi);
                if (dong != null) {
                    so.setText(chu);
                    thanh.dat(tyLe.applyAsInt(dong), kieu.apply(dong));
                }
            }
        });
    }
}
