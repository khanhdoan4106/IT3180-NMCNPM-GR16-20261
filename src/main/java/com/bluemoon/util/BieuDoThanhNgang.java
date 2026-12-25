package com.bluemoon.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.BoundingBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.shape.Line;

/**
 * Biểu đồ thanh ngang (ui.md, "Quy tắc biểu đồ"): mỗi mục một thanh bo
 * tròn, nền nhạt là cả phần phải đạt, phần đậm là phần đã đạt, số còn thiếu
 * ghi ở cuối thanh. Trục đứng là tên mục, trục ngang là số.
 */
public class BieuDoThanhNgang extends Region {

    /** Bề dày một thanh. */
    private static final double DAY = 14;
    /** Chiều cao dành cho một mục: thấp nhất, vừa, cao nhất. */
    private static final double MUC_THAP = 28;
    private static final double MUC_VUA = 38;
    private static final double MUC_CAO = 90;
    private static final double CACH = 8;
    /** Số trên trục và tên trục ngang. */
    private static final double CAO_TRUC = 58;
    /** Chừa trên cho tên trục đứng của {@link KhungBieuDo}. */
    private static final double CHUA_TREN = 12;
    /** Hai số trên trục ngang cách nhau ít nhất chừng này. */
    private static final double CACH_VACH = 70;
    private static final double RONG = 200;

    /**
     * Một thanh.
     *
     * @param ten tên mục, không trùng nhau
     * @param ca độ dài nền, vd số phải thu
     * @param da phần đã đạt, vd số đã thu
     * @param cuoi chữ ở cuối thanh, vd "Thiếu 1,9"
     * @param vung vùng rê chuột, bấm
     */
    public record Thanh(String ten, double ca, double da, String cuoi,
            VungMoc vung) {
    }

    private record Hinh(Label ten, Region nen, Region da, Label cuoi) {
    }

    private final Label tenTruc = BieuDoTruc.nhan("");
    private final Line trucNgang = BieuDoTruc.duong("truc-bieu-do");
    private final Line trucDung = BieuDoTruc.duong("truc-bieu-do");
    private final List<Line> luoi = new ArrayList<>();
    private final List<Label> soTruc = new ArrayList<>();
    private final List<Hinh> cacHinh = new ArrayList<>();
    private final CacVungMoc cacVung = new CacVungMoc();
    private List<Thanh> cacThanh = List.of();

    /** Tạo biểu đồ trống. */
    public BieuDoThanhNgang() {
        getStyleClass().addAll("bieu-do", "bieu-do-thanh");
        setMinWidth(0);
        getChildren().addAll(trucDung, trucNgang, tenTruc);
    }

    /** @return tên trục ngang */
    public String getTenTruc() {
        return tenTruc.getText();
    }

    /** @param ten tên trục ngang, vd "Triệu đồng" */
    public void setTenTruc(String ten) {
        tenTruc.setText(ten);
    }

    /** @return các thanh đang vẽ, thanh đầu ở trên cùng */
    public List<Thanh> getCacThanh() {
        return cacThanh;
    }

    /**
     * Thay toàn bộ số liệu.
     *
     * @param moi các thanh, thanh đầu ở trên cùng
     */
    public void hien(List<Thanh> moi) {
        cacThanh = List.copyOf(moi);
        for (Hinh h : cacHinh) {
            getChildren().removeAll(h.ten(), h.nen(), h.da(), h.cuoi());
        }
        cacHinh.clear();
        Map<String, VungMoc> vung = new LinkedHashMap<>();
        for (Thanh t : cacThanh) {
            Hinh h = new Hinh(BieuDoTruc.nhan(t.ten()), phan("nen-thanh"),
                    phan("da-thanh"), BieuDoTruc.nhan(t.cuoi()));
            cacHinh.add(h);
            getChildren().addAll(h.ten(), h.nen(), h.da(), h.cuoi());
            vung.put(t.ten(), t.vung());
        }
        cacVung.dat(getChildren(), vung);
        int so = cacThanh.size();
        setMinHeight(CAO_TRUC + MUC_THAP * so);
        setPrefHeight(CAO_TRUC + MUC_VUA * so);
        setMaxHeight(CAO_TRUC + MUC_CAO * so);
        requestLayout();
    }

    /**
     * Số ghi trên biểu đồ, một chữ số lẻ.
     *
     * @param so số cần ghi
     * @return vd "1,0"
     */
    public static String so(double so) {
        return BieuDoTruc.soGon(so, 1);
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

    private static Region phan(String lop) {
        Region mien = new Region();
        mien.setManaged(false);
        mien.setMouseTransparent(true);
        mien.getStyleClass().add(lop);
        return mien;
    }

    @Override
    protected double computePrefWidth(double cao) {
        return RONG;
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0 || cacThanh.isEmpty()) {
            return;
        }
        double rongTen = 0;
        double rongCuoi = 0;
        for (Hinh hinh : cacHinh) {
            BieuDoTruc.co(hinh.ten());
            BieuDoTruc.co(hinh.cuoi());
            rongTen = Math.max(rongTen, hinh.ten().getWidth());
            rongCuoi = Math.max(rongCuoi, hinh.cuoi().getWidth());
        }
        double caoTen = BieuDoTruc.co(tenTruc);
        double trai = Math.ceil(rongTen + CACH) + 0.5;
        double rong = Math.max(1, w - trai - rongCuoi - 2 * CACH);
        double day = Math.floor(h - 2 * caoTen - CACH) + 0.5;
        double dinh = xepTrucNgang(trai, rong, day);
        tenTruc.relocate(trai + (rong - tenTruc.getWidth()) / 2, h - caoTen);
        dat(trucNgang, trai, day, trai + rong, day);
        dat(trucDung, trai, CHUA_TREN, trai, day);
        double cao = (day - CHUA_TREN) / cacThanh.size();
        for (int i = 0; i < cacThanh.size(); i++) {
            Thanh t = cacThanh.get(i);
            Hinh hinh = cacHinh.get(i);
            double giua = CHUA_TREN + cao * (i + 0.5);
            double y = Math.round(giua - DAY / 2);
            double dai = rong * t.ca() / dinh;
            hinh.ten().relocate(trai - CACH - hinh.ten().getWidth(),
                    giua - hinh.ten().getHeight() / 2);
            hinh.nen().resizeRelocate(trai, y, dai, DAY);
            // Có tiền dù rất ít thì vẫn phải thấy phần đã thu.
            double daiDa = t.da() <= 0 ? 0
                    : Math.max(4, rong * t.da() / dinh);
            hinh.da().setVisible(daiDa > 0);
            hinh.da().resizeRelocate(trai, y, daiDa, DAY);
            hinh.cuoi().relocate(trai + dai + CACH,
                    giua - hinh.cuoi().getHeight() / 2);
        }
        cacVung.xep(ten -> new BoundingBox(0,
                CHUA_TREN + cao * viTri(ten), w, cao));
    }

    private int viTri(String ten) {
        for (int i = 0; i < cacThanh.size(); i++) {
            if (cacThanh.get(i).ten().equals(ten)) {
                return i;
            }
        }
        return 0;
    }

    /** Vạch lưới dọc và số trên trục; trả về số ở mép phải của trục. */
    private double xepTrucNgang(double trai, double rong, double day) {
        double nhat = cacThanh.stream().mapToDouble(Thanh::ca).max()
                .orElse(0);
        double buoc = BieuDoTruc.buoc(nhat,
                (int) Math.max(2, Math.min(6, rong / CACH_VACH)));
        int soVach = (int) Math.max(1, Math.ceil(nhat / buoc - 1e-9));
        while (soTruc.size() <= soVach) {
            soTruc.add(BieuDoTruc.nhan(""));
            luoi.add(BieuDoTruc.duong("luoi-bieu-do"));
            getChildren().add(0, luoi.get(luoi.size() - 1));
            getChildren().add(0, soTruc.get(soTruc.size() - 1));
        }
        for (int i = 0; i < soTruc.size(); i++) {
            Label so = soTruc.get(i);
            so.setVisible(i <= soVach);
            luoi.get(i).setVisible(i > 0 && i <= soVach);
            if (i <= soVach) {
                double x = Math.floor(trai + rong * i / soVach) + 0.5;
                so.setText(BieuDoTruc.soGon(i * buoc, 0));
                BieuDoTruc.co(so);
                so.relocate(x - so.getWidth() / 2, day + CACH / 2);
                dat(luoi.get(i), x, CHUA_TREN, x, day);
            }
        }
        return soVach * buoc;
    }

    private static void dat(Line duong, double x1, double y1, double x2,
            double y2) {
        duong.setStartX(x1);
        duong.setStartY(y1);
        duong.setEndX(x2);
        duong.setEndY(y2);
    }
}
