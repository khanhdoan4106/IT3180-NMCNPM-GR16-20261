package com.bluemoon.util;

import java.util.List;
import java.util.Map;
import javafx.beans.NamedArg;
import javafx.collections.FXCollections;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.layout.Region;

/**
 * Biểu đồ thanh ngang chồng (ui.md, "Quy tắc biểu đồ"): mỗi mục một thanh,
 * mục đầu nằm trên cùng.
 */
public class BieuDoThanhNgang extends StackedBarChart<Number, String> {

    /** Khoảng dành cho mỗi thanh, điểm ảnh. */
    private static final double CAO_MOC = 23;
    private static final double RONG_THANH = 13;
    /** Trục X, tên trục và lề của biểu đồ. */
    private static final double CAO_TRUC = 64;

    private final CacVungMoc cacVung = new CacVungMoc();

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
     */
    public void hien(List<String> cacMuc,
            List<Series<Number, String>> cacChuoi) {
        // Trục mục của JavaFX đếm từ dưới lên.
        ((CategoryAxis) getYAxis()).setCategories(
                FXCollections.observableArrayList(cacMuc.reversed()));
        setData(FXCollections.observableArrayList(cacChuoi));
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
    protected void layoutPlotChildren() {
        super.layoutPlotChildren();
        cacVung.xep(this::khung);
    }

    private Bounds khung(String muc) {
        return new BoundingBox(0, getYAxis().getDisplayPosition(muc)
                - CAO_MOC / 2, getXAxis().getWidth(), CAO_MOC);
    }
}
