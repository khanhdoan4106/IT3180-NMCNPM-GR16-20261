package com.bluemoon.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.NamedArg;
import javafx.collections.FXCollections;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;

/**
 * Biểu đồ thanh ngang chồng (ui.md, "Quy tắc biểu đồ"): mỗi mục một thanh,
 * mục đầu nằm trên cùng, cuối thanh ghi chữ, vd tỷ lệ đã thu.
 */
public class BieuDoThanhNgang extends StackedBarChart<Number, String> {

    /** Khoảng dành cho mỗi thanh, điểm ảnh. */
    private static final double CAO_MOC = 23;
    private static final double RONG_THANH = 13;
    /** Trục X, tên trục và lề của biểu đồ. */
    private static final double CAO_TRUC = 64;
    private static final double CACH_CUOI = 6;
    /** Chỗ cho "100%" ở cuối thanh dài nhất. */
    private static final double CHUA_CHU = 1.12;

    private final CacVungMoc cacVung = new CacVungMoc();
    private final Map<String, Label> cacNhan = new LinkedHashMap<>();

    /**
     * Tạo biểu đồ, dùng được trong FXML như {@code StackedBarChart}.
     *
     * @param xAxis trục giá trị
     * @param yAxis trục mục
     */
    public BieuDoThanhNgang(@NamedArg("xAxis") NumberAxis xAxis,
            @NamedArg("yAxis") CategoryAxis yAxis) {
        super(xAxis, yAxis);
        setAnimated(false);
        setLegendVisible(false);
    }

    /**
     * Thay toàn bộ số liệu.
     *
     * @param cacMuc tên các mục, mục đầu ở trên cùng
     * @param cacChuoi các chuỗi, chồng theo thứ tự
     * @param chuCuoi chữ cuối thanh theo tên mục
     */
    public void hien(List<String> cacMuc,
            List<Series<Number, String>> cacChuoi,
            Map<String, String> chuCuoi) {
        getPlotChildren().removeAll(cacNhan.values());
        cacNhan.clear();
        // Trục mục của JavaFX đếm từ dưới lên.
        ((CategoryAxis) getYAxis()).setCategories(
                FXCollections.observableArrayList(cacMuc.reversed()));
        setData(FXCollections.observableArrayList(cacChuoi));
        chuCuoi.forEach((muc, chu) -> {
            Label nhan = new Label(chu);
            nhan.getStyleClass().add("chu-dau-cot");
            nhan.setManaged(false);
            nhan.setMouseTransparent(true);
            cacNhan.put(muc, nhan);
        });
        getPlotChildren().addAll(cacNhan.values());
        double cao = CAO_TRUC + CAO_MOC * cacMuc.size();
        setMinHeight(cao);
        setPrefHeight(cao);
        setMaxHeight(cao);
        setCategoryGap(CAO_MOC - RONG_THANH);
        requestChartLayout();
    }

    /**
     * Đặt vùng rê chuột, bấm của từng mục.
     *
     * @param theoMuc vùng theo tên mục
     */
    public void datVung(Map<String, VungMoc> theoMuc) {
        cacVung.dat(getPlotChildren(), theoMuc);
        requestChartLayout();
    }

    /**
     * Vùng bấm của một mục.
     *
     * @param muc tên mục
     * @return vùng, {@code null} khi không có
     */
    public Region vung(String muc) {
        return cacVung.vung(muc);
    }

    @Override
    protected void updateAxisRange() {
        super.updateAxisRange();
        Map<String, Double> tong = new LinkedHashMap<>();
        for (Series<Number, String> chuoi : getData()) {
            chuoi.getData().forEach(d -> tong.merge(d.getYValue(),
                    d.getXValue().doubleValue(), Double::sum));
        }
        double daiNhat = tong.values().stream().mapToDouble(d -> d).max()
                .orElse(0);
        if (daiNhat > 0 && getXAxis().isAutoRanging()) {
            getXAxis().invalidateRange(List.of(0, daiNhat * CHUA_CHU));
        }
    }

    @Override
    protected void layoutPlotChildren() {
        super.layoutPlotChildren();
        cacVung.xep(this::khung);
        cacNhan.forEach((muc, nhan) -> {
            double phai = 0;
            for (Series<Number, String> chuoi : getData()) {
                for (Data<Number, String> d : chuoi.getData()) {
                    if (muc.equals(d.getYValue()) && d.getNode() != null) {
                        phai = Math.max(phai, d.getNode()
                                .getBoundsInParent().getMaxX());
                    }
                }
            }
            nhan.applyCss();
            nhan.autosize();
            nhan.relocate(phai + CACH_CUOI, getYAxis().getDisplayPosition(muc)
                    - nhan.getHeight() / 2);
        });
    }

    private Bounds khung(String muc) {
        return new BoundingBox(0, getYAxis().getDisplayPosition(muc)
                - CAO_MOC / 2, getXAxis().getWidth(), CAO_MOC);
    }
}
