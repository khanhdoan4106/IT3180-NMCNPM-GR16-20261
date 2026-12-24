package com.bluemoon.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.application.Platform;
import javafx.beans.NamedArg;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.chart.Axis;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;

/**
 * Biểu đồ cột chồng có ghi chữ trên đầu cột (ui.md, "Quy tắc biểu đồ":
 * ghi số liệu trên đầu cột khi cần). Chữ đặt giữa cột, ngay trên phần cao
 * nhất của cột chồng, không đè lên cột. Khi có chữ, trục Y chừa thêm
 * đủ chỗ cho một dòng chữ trên cột cao nhất, tính theo điểm ảnh vì chữ
 * không co theo biểu đồ; thang vẫn bắt đầu từ 0.
 */
public class BieuDoCotCoNhan extends StackedBarChart<String, Number> {

    /** Khoảng cách giữa chữ và đầu cột, điểm ảnh. */
    private static final double CACH_DAU_COT = 4;

    /** Từ trục X xuống chữ ghi mốc, qua vạch chia. */
    private static final double CACH_TRUC = 8;

    /** Chỗ cho một dòng chữ 14 đậm và khoảng cách tới cột, điểm ảnh. */
    private static final double CHO_CHU = 26;

    /** Trục chưa có chiều cao hoặc quá thấp: chừa theo tỷ lệ này. */
    private static final double TY_LE_DU_PHONG = 0.25;

    private final Map<String, Label> cacNhan = new LinkedHashMap<>();
    private final CacVungMoc cacVung = new CacVungMoc();
    /** Các mốc chưa có số liệu, chữ nằm giữa chỗ của cột. */
    private final Set<String> chuaCo = new HashSet<>();
    private final Map<String, Label> nhanTruc = new LinkedHashMap<>();

    /**
     * Tạo biểu đồ, dùng được trong FXML như {@code StackedBarChart}.
     *
     * @param xAxis trục mốc
     * @param yAxis trục giá trị
     */
    public BieuDoCotCoNhan(@NamedArg("xAxis") Axis<String> xAxis,
            @NamedArg("yAxis") Axis<Number> yAxis) {
        super(xAxis, yAxis);
        // Biểu đồ cao, thấp đi thì phần chừa cho chữ cũng phải tính lại.
        yAxis.heightProperty().addListener(o -> Platform.runLater(() -> {
            updateAxisRange();
            requestChartLayout();
        }));
    }

    /**
     * Giá trị đỉnh trục Y để phía trên cột cao nhất còn đủ chỗ ghi chữ.
     *
     * @param caoNhat giá trị cột cao nhất
     * @param caoTruc chiều cao trục, điểm ảnh; 0 khi chưa dàn trang
     * @return giá trị nhỏ nhất mà đỉnh trục phải đạt
     */
    static double dinhTruc(double caoNhat, double caoTruc) {
        double phanChua = caoTruc > 0
                ? Math.min(CHO_CHU / caoTruc, TY_LE_DU_PHONG)
                : TY_LE_DU_PHONG;
        return caoNhat / (1 - phanChua);
    }

    /**
     * Đặt chữ trên đầu cột, thay toàn bộ chữ cũ. Mốc không có trong bảng
     * thì không ghi gì.
     *
     * @param chuTheoMoc chữ theo tên mốc trên trục X
     */
    public void datChuDauCot(Map<String, String> chuTheoMoc) {
        getPlotChildren().removeAll(cacNhan.values());
        cacNhan.clear();
        chuTheoMoc.forEach((moc, chu) -> {
            Label nhan = new Label(chu);
            nhan.getStyleClass().add("chu-dau-cot");
            nhan.setManaged(false);
            nhan.setMouseTransparent(true);
            cacNhan.put(moc, nhan);
        });
        getPlotChildren().addAll(cacNhan.values());
        updateAxisRange();
        requestChartLayout();
    }

    /**
     * Đặt vùng rê chuột, bấm của từng mốc, thay toàn bộ vùng cũ.
     *
     * @param theoMoc vùng theo tên mốc
     */
    public void datVung(Map<String, VungMoc> theoMoc) {
        cacVung.dat(getPlotChildren(), theoMoc);
        chuaCo.clear();
        theoMoc.forEach((moc, vung) -> {
            if (vung.lop().contains(VungMoc.CHUA_CO)) {
                chuaCo.add(moc);
            }
        });
        requestChartLayout();
    }

    /**
     * Chỉ ghi tên vài mốc dưới trục X. Trục của JavaFX xoay đứng mọi chữ
     * khi có nhiều mốc, nên chữ của trục được tắt và thay bằng nhãn.
     *
     * @param cacMoc các mốc cần ghi tên
     */
    public void chiGhiMoc(List<String> cacMoc) {
        getXAxis().setTickLabelsVisible(false);
        getChartChildren().removeAll(nhanTruc.values());
        nhanTruc.clear();
        for (String moc : cacMoc) {
            Label nhan = new Label(moc);
            nhan.getStyleClass().add("nhan-truc");
            nhan.setManaged(false);
            nhanTruc.put(moc, nhan);
        }
        getChartChildren().addAll(nhanTruc.values());
        requestChartLayout();
    }

    /**
     * Vùng của một mốc.
     *
     * @param moc tên mốc
     * @return vùng, {@code null} khi không có
     */
    public Region vung(String moc) {
        return cacVung.vung(moc);
    }

    /**
     * Cột rộng 45% khoảng mốc, tối đa 72 px, tính lại khi trục X đổi cỡ
     * ({@link BeRongCot}).
     */
    public void tuChinhBeRongCot() {
        Runnable chinh = () -> setCategoryGap(BeRongCot.khoangGiuaCot(
                getXAxis().getWidth(), getData().isEmpty() ? 0
                        : getData().get(0).getData().size()));
        getXAxis().widthProperty().addListener(o -> chinh.run());
        dataProperty().addListener(o -> chinh.run());
    }

    /**
     * Chữ đang đặt trên đầu cột.
     *
     * @return chữ theo tên mốc, theo thứ tự đã đặt
     */
    public Map<String, String> chuDauCot() {
        Map<String, String> ketQua = new LinkedHashMap<>();
        cacNhan.forEach((moc, nhan) -> ketQua.put(moc, nhan.getText()));
        return ketQua;
    }

    @Override
    protected void updateAxisRange() {
        super.updateAxisRange();
        Axis<Number> truc = getYAxis();
        if (cacNhan.isEmpty() || !truc.isAutoRanging()) {
            return;
        }
        double caoNhat = 0;
        for (double tong : tongTheoMoc().values()) {
            caoNhat = Math.max(caoNhat, tong);
        }
        if (caoNhat > 0) {
            truc.invalidateRange(List.of(0,
                    dinhTruc(caoNhat, truc.getHeight())));
        }
    }

    @Override
    protected void layoutPlotChildren() {
        super.layoutPlotChildren();
        int soMoc = getData().isEmpty() ? 0
                : getData().get(0).getData().size();
        double rongMoc = soMoc == 0 ? 0 : getXAxis().getWidth() / soMoc;
        cacVung.xep(moc -> new BoundingBox(
                getXAxis().getDisplayPosition(moc) - rongMoc / 2, 0,
                rongMoc, getYAxis().getHeight()));
        nhanTruc.forEach((moc, nhan) -> {
            nhan.applyCss();
            nhan.autosize();
            nhan.relocate(getXAxis().getLayoutX()
                    + getXAxis().getDisplayPosition(moc)
                    - nhan.getWidth() / 2,
                    getXAxis().getLayoutY() + CACH_TRUC);
        });
        cacNhan.forEach((moc, nhan) -> {
            List<Node> cacPhan = cacPhanCuaMoc(moc);
            nhan.setVisible(!cacPhan.isEmpty());
            if (cacPhan.isEmpty()) {
                return;
            }
            double tren = Double.MAX_VALUE;
            double giua = 0;
            for (Node phan : cacPhan) {
                Bounds khung = phan.getBoundsInParent();
                tren = Math.min(tren, khung.getMinY());
                giua = khung.getCenterX();
            }
            nhan.applyCss();
            nhan.autosize();
            double day = getYAxis().getHeight();
            nhan.relocate(giua - nhan.getWidth() / 2, chuaCo.contains(moc)
                    ? (day - nhan.getHeight()) / 2
                    : Math.max(0, tren - CACH_DAU_COT - nhan.getHeight()));
        });
    }

    private List<Node> cacPhanCuaMoc(String moc) {
        List<Node> ketQua = new ArrayList<>();
        for (Series<String, Number> chuoi : getData()) {
            for (Data<String, Number> diem : chuoi.getData()) {
                if (moc.equals(diem.getXValue()) && diem.getNode() != null) {
                    ketQua.add(diem.getNode());
                }
            }
        }
        return ketQua;
    }

    private Map<String, Double> tongTheoMoc() {
        Map<String, Double> tong = new LinkedHashMap<>();
        for (Series<String, Number> chuoi : getData()) {
            for (Data<String, Number> diem : chuoi.getData()) {
                double giaTri = diem.getYValue() == null ? 0
                        : Math.max(0, diem.getYValue().doubleValue());
                tong.merge(diem.getXValue(), giaTri, Double::sum);
            }
        }
        return tong;
    }
}
