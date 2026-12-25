package com.bluemoon.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleFunction;
import javafx.geometry.BoundingBox;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.shape.Line;
import javafx.scene.text.TextAlignment;

/**
 * Khung chung của biểu đồ (ui.md, "Quy tắc biểu đồ"): trục đứng có số,
 * trục ngang có tên mốc và tên trục, lưới ngang nét đứt nhạt, vùng rê
 * chuột của từng mốc. Lớp con chỉ vẽ cột hoặc đường.
 */
public abstract class BieuDoTruc extends Region {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");

    /** Chừa trên vùng vẽ cho chữ ghi trên đầu cột cao nhất. */
    private static final double CHUA_TREN = 24;
    /** Từ số trên trục đứng tới vùng vẽ. */
    private static final double CACH_SO = 8;
    /** Từ trục ngang tới tên mốc. */
    private static final double CACH_MOC = 5;
    /** Hai vạch lưới cách nhau ít nhất chừng này. */
    private static final double CACH_LUOI = 34;
    private static final int SO_KHOANG_TOI_DA = 5;
    private static final double RONG = 200;
    private static final double CAO = 190;

    private final Label tenTruc = nhan("");
    private final Line trucNgang = duong("truc-bieu-do");
    private final Line trucDung = duong("truc-bieu-do");
    private final List<Line> luoi = new ArrayList<>();
    private final List<Label> soTruc = new ArrayList<>();
    private final Map<String, Label> tenMoc = new LinkedHashMap<>();
    private final Map<String, Label> thayCot = new LinkedHashMap<>();
    private final CacVungMoc cacVung = new CacVungMoc();
    private List<MocBieuDo> cacMoc = List.of();
    private double tran;
    private DoubleFunction<String> dinhDang;

    private double trai;
    private double day;
    private double caoVe;
    private double rongMoc;
    private double dinhTruc = 1;

    /** Tạo khung trống. */
    protected BieuDoTruc() {
        getStyleClass().add("bieu-do");
        setMinWidth(0);
        getChildren().addAll(trucDung, trucNgang, tenTruc);
    }

    /** @return tên trục ngang */
    public String getTenTruc() {
        return tenTruc.getText();
    }

    /** @param ten tên trục ngang, vd "Ngày trong tháng 12/2026" */
    public void setTenTruc(String ten) {
        tenTruc.setText(ten);
    }

    /** @return đỉnh trục đứng cố định, 0 khi tính theo số liệu */
    public double getTran() {
        return tran;
    }

    /** @param tran đỉnh trục đứng cố định, vd 100 cho tỷ lệ phần trăm */
    public void setTran(double tran) {
        this.tran = tran;
        requestLayout();
    }

    /** @param cach cách ghi số trên trục đứng và trên hình */
    public void setDinhDang(DoubleFunction<String> cach) {
        dinhDang = cach;
        requestLayout();
    }

    /** @return các mốc đang vẽ */
    public List<MocBieuDo> getCacMoc() {
        return cacMoc;
    }

    /**
     * Thay toàn bộ số liệu.
     *
     * @param moi các mốc theo thứ tự trên trục ngang
     */
    public void datMoc(List<MocBieuDo> moi) {
        cacMoc = List.copyOf(moi);
        getChildren().removeAll(tenMoc.values());
        getChildren().removeAll(thayCot.values());
        tenMoc.clear();
        thayCot.clear();
        Map<String, VungMoc> vung = new LinkedHashMap<>();
        for (MocBieuDo moc : cacMoc) {
            if (moc.nhan() != null) {
                tenMoc.put(moc.ten(), nhan(moc.nhan()));
            }
            if (!moc.thayCot().isEmpty()) {
                Label chu = nhan(moc.thayCot());
                chu.setWrapText(true);
                chu.setMinHeight(USE_PREF_SIZE);
                chu.setAlignment(Pos.CENTER);
                chu.setTextAlignment(TextAlignment.CENTER);
                thayCot.put(moc.ten(), chu);
            }
            vung.put(moc.ten(), moc.vung());
        }
        getChildren().addAll(tenMoc.values());
        getChildren().addAll(thayCot.values());
        veLai();
        cacVung.dat(getChildren(), vung);
        requestLayout();
    }

    /** Dựng lại cột hoặc đường theo {@link #getCacMoc()}. */
    abstract void veLai();

    /** Đặt vị trí cột hoặc đường sau khi khung đã xong. */
    abstract void xepHinh();

    /**
     * Vùng rê chuột, bấm của một mốc.
     *
     * @param ten tên mốc
     * @return vùng, {@code null} khi không có
     */
    public Region vung(String ten) {
        return cacVung.vung(ten);
    }

    /** Hoành độ giữa mốc thứ {@code i}. */
    double giua(int i) {
        return trai + rongMoc * (i + 0.5);
    }

    /** Tung độ của một số. */
    double cao(double so) {
        return day - caoVe * so / dinhTruc;
    }

    double rongMoc() {
        return rongMoc;
    }

    /** Mép trái, mép phải của vùng vẽ: chữ không được tràn ra ngoài. */
    double mepPhai() {
        return getWidth();
    }

    /** Số ghi trên cột, trên điểm: luôn đủ một chữ số lẻ, vd "1,0". */
    String chuTrenHinh(double so) {
        return dinhDang == null ? soGon(so, 1) : dinhDang.apply(so);
    }

    private String chuTrenTruc(double so) {
        return dinhDang == null ? soGon(so, 0) : dinhDang.apply(so);
    }

    static Label nhan(String chu) {
        Label nhan = new Label(chu);
        nhan.getStyleClass().add("nhan-truc");
        nhan.setMouseTransparent(true);
        nhan.setMinWidth(USE_PREF_SIZE);
        return nhan;
    }

    static Line duong(String lop) {
        Line duong = new Line();
        duong.getStyleClass().add(lop);
        duong.setMouseTransparent(true);
        return duong;
    }

    /**
     * Số gọn trên biểu đồ: tối đa một chữ số lẻ, vd "12,4".
     *
     * @param so số cần ghi
     * @param soLe ít nhất chừng này chữ số lẻ
     * @return chữ kiểu Việt Nam
     */
    static String soGon(double so, int soLe) {
        NumberFormat f = NumberFormat.getInstance(VI);
        f.setRoundingMode(RoundingMode.HALF_UP);
        // Số nhỏ hơn 0,1 vẫn phải khác 0.
        f.setMaximumFractionDigits(so > 0 && so < 0.1 ? 2 : 1);
        f.setMinimumFractionDigits(soLe);
        return f.format(BigDecimal.valueOf(so));
    }

    /**
     * Bước chia trục đứng: 1, 2 hoặc 5 nhân lũy thừa của 10.
     *
     * @param caoNhat số lớn nhất
     * @param soKhoang số khoảng nhiều nhất
     * @return bước chia
     */
    static double buoc(double caoNhat, int soKhoang) {
        if (caoNhat <= 0) {
            return 1;
        }
        double tho = caoNhat / soKhoang;
        double bac = Math.pow(10, Math.floor(Math.log10(tho)));
        for (double he : new double[] {1, 2, 5}) {
            if (he * bac >= tho - bac * 1e-9) {
                return he * bac;
            }
        }
        return 10 * bac;
    }

    private double caoNhat() {
        return cacMoc.stream().flatMap(m -> m.cacSo().stream())
                .filter(so -> so != null).mapToDouble(so -> so).max()
                .orElse(0);
    }

    @Override
    protected double computePrefWidth(double cao) {
        return RONG;
    }

    @Override
    protected double computePrefHeight(double rong) {
        return CAO;
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        double caoTen = co(tenTruc);
        double caoMoc = 0;
        for (Label nhan : tenMoc.values()) {
            caoMoc = Math.max(caoMoc, co(nhan));
        }
        day = Math.floor(h - caoTen - caoMoc - CACH_MOC) + 0.5;
        caoVe = Math.max(1, day - CHUA_TREN);
        xepTrucDung();
        rongMoc = cacMoc.isEmpty() ? 0 : (w - trai) / cacMoc.size();
        trucNgang.setStartX(trai);
        trucNgang.setEndX(w);
        trucNgang.setStartY(day);
        trucNgang.setEndY(day);
        trucDung.setStartX(trai);
        trucDung.setEndX(trai);
        trucDung.setStartY(CHUA_TREN);
        trucDung.setEndY(day);
        tenTruc.relocate(trai + (w - trai - tenTruc.getWidth()) / 2,
                h - caoTen);
        for (int i = 0; i < cacMoc.size(); i++) {
            Label nhan = tenMoc.get(cacMoc.get(i).ten());
            if (nhan != null) {
                nhan.relocate(Math.min(w - nhan.getWidth(),
                        giua(i) - nhan.getWidth() / 2), day + CACH_MOC);
            }
            Label thay = thayCot.get(cacMoc.get(i).ten());
            if (thay != null) {
                xepThayCot(thay, i);
            }
        }
        cacVung.xep(ten -> new BoundingBox(giua(viTri(ten)) - rongMoc / 2,
                CHUA_TREN / 2, rongMoc, day - CHUA_TREN / 2));
        xepHinh();
    }

    private int viTri(String ten) {
        for (int i = 0; i < cacMoc.size(); i++) {
            if (cacMoc.get(i).ten().equals(ten)) {
                return i;
            }
        }
        return 0;
    }

    private void xepThayCot(Label thay, int i) {
        thay.setMinWidth(0);
        thay.applyCss();
        double rong = Math.min(Math.ceil(thay.prefWidth(-1)),
                Math.max(1, rongMoc - CACH_SO));
        double cao = thay.prefHeight(rong);
        thay.resizeRelocate(giua(i) - rong / 2, day - cao - CACH_MOC, rong,
                cao);
    }

    private void xepTrucDung() {
        double nhat = tran > 0 ? tran : caoNhat();
        int soKhoang = (int) Math.max(2, Math.min(SO_KHOANG_TOI_DA,
                Math.floor(caoVe / CACH_LUOI)));
        double buoc = buoc(nhat, soKhoang);
        int soVach = (int) Math.max(1, Math.ceil(nhat / buoc - 1e-9));
        dinhTruc = soVach * buoc;
        while (soTruc.size() <= soVach) {
            Label so = nhan("");
            soTruc.add(so);
            Line vach = duong("luoi-bieu-do");
            luoi.add(vach);
            // Lưới và số nằm dưới cột, đường.
            getChildren().add(0, vach);
            getChildren().add(0, so);
        }
        double rong = 0;
        for (int i = 0; i < soTruc.size(); i++) {
            Label so = soTruc.get(i);
            so.setVisible(i <= soVach);
            luoi.get(i).setVisible(i > 0 && i <= soVach);
            if (i <= soVach) {
                so.setText(chuTrenTruc(i * buoc));
                co(so);
                rong = Math.max(rong, so.getWidth());
            }
        }
        trai = Math.ceil(rong + CACH_SO) + 0.5;
        for (int i = 0; i <= soVach; i++) {
            double y = Math.floor(cao(i * buoc)) + 0.5;
            Label so = soTruc.get(i);
            so.relocate(trai - CACH_SO - so.getWidth(),
                    y - so.getHeight() / 2);
            Line vach = luoi.get(i);
            vach.setStartX(trai);
            vach.setEndX(getWidth());
            vach.setStartY(y);
            vach.setEndY(y);
        }
    }

    /** Cho nhãn đúng cỡ chữ của nó, trả về chiều cao. */
    static double co(Label nhan) {
        nhan.applyCss();
        nhan.autosize();
        return nhan.getHeight();
    }

    /** Thêm hình của lớp con, dưới các vùng rê chuột. */
    void themHinh(List<? extends Node> hinh) {
        getChildren().addAll(hinh);
    }

    void boHinh(List<? extends Node> hinh) {
        getChildren().removeAll(hinh);
    }
}
