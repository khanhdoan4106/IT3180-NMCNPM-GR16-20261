package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.shape.Circle;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;

/**
 * Biểu đồ đường mượt một chuỗi: nền nhạt dưới đường, điểm cuối tô đậm và
 * ghi số. Đường uốn theo kiểu đơn điệu nên không vượt quá hai điểm thật ở
 * hai đầu mỗi đoạn. Mốc không có số thì đường ngắt, không nối qua. Mốc có
 * số nhưng không đặt điểm (vd ngày không có phiếu) thì đường đi thẳng qua,
 * rê chuột vẫn đọc được số.
 */
public class BieuDoDuong extends BieuDoTruc {

    private static final double DIEM_CUOI = 5;
    private static final double DIEM_THUONG = 3;
    private static final double CACH_CHU = 6;
    private static final String CO_NEN = "co-nen";
    /** Khoảng trống giữa nhãn và đường; số điểm dò trên mỗi đoạn. */
    private static final double HO_CHU = 2;
    private static final int DIEM_DO = 24;

    private final List<Node> hinh = new ArrayList<>();
    private final List<Circle> cacCham = new ArrayList<>();
    private final List<Label> cacChu = new ArrayList<>();
    private final List<Point2D> tren = new ArrayList<>();
    private final Circle diemRe = new Circle(DIEM_THUONG + 1);
    private boolean ghiMoiSo;
    private Set<String> khongDiem = Set.of();
    private int dangRe = -1;

    /** Tạo biểu đồ trống. */
    public BieuDoDuong() {
        getStyleClass().add("bieu-do-duong");
        diemRe.getStyleClass().add("diem");
        diemRe.setMouseTransparent(true);
        diemRe.setVisible(false);
    }

    /** @return có ghi số ở mọi điểm không */
    public boolean isGhiMoiSo() {
        return ghiMoiSo;
    }

    /** @param ghi ghi số ở mọi điểm, dùng khi ít điểm */
    public void setGhiMoiSo(boolean ghi) {
        ghiMoiSo = ghi;
    }

    /** @return số ghi ở điểm cuối, rỗng khi chưa có số */
    public String chuCuoi() {
        return cacChu.isEmpty() ? ""
                : cacChu.get(cacChu.size() - 1).getText();
    }

    /** @return các số đang ghi, theo thứ tự điểm */
    public List<String> cacChu() {
        return cacChu.stream().map(Label::getText).toList();
    }

    /** @return tên các mốc có chấm, theo thứ tự */
    public List<String> cacDiem() {
        return getCacMoc().stream().filter(this::coDiem)
                .map(MocBieuDo::ten).toList();
    }

    /**
     * Thay số liệu, có mốc không đặt điểm.
     *
     * @param moi các mốc theo thứ tự trên trục ngang
     * @param boDiem tên các mốc có số nhưng không đặt điểm
     */
    public void datMoc(List<MocBieuDo> moi, Set<String> boDiem) {
        khongDiem = Set.copyOf(boDiem);
        datMoc(moi);
    }

    private boolean coDiem(MocBieuDo moc) {
        return moc.so(0) != null && !khongDiem.contains(moc.ten());
    }

    /** @return số đoạn đường rời nhau */
    public int soDoan() {
        return cacDoan().size();
    }

    /**
     * Độ dốc tại từng điểm theo Fritsch–Carlson: đường đi qua mọi điểm và
     * không vượt ra ngoài hai giá trị ở hai đầu mỗi đoạn.
     *
     * @param x hoành độ tăng dần
     * @param y tung độ
     * @return độ dốc tại từng điểm
     */
    static double[] doDoc(double[] x, double[] y) {
        int n = x.length;
        double[] m = new double[n];
        if (n < 2) {
            return m;
        }
        double[] d = new double[n - 1];
        for (int i = 0; i < n - 1; i++) {
            d[i] = (y[i + 1] - y[i]) / (x[i + 1] - x[i]);
        }
        m[0] = d[0];
        m[n - 1] = d[n - 2];
        for (int i = 1; i < n - 1; i++) {
            m[i] = d[i - 1] * d[i] <= 0 ? 0 : (d[i - 1] + d[i]) / 2;
        }
        for (int i = 0; i < n - 1; i++) {
            if (d[i] == 0) {
                m[i] = 0;
                m[i + 1] = 0;
                continue;
            }
            double a = m[i] / d[i];
            double b = m[i + 1] / d[i];
            double s = a * a + b * b;
            if (s > 9) {
                double t = 3 / Math.sqrt(s);
                m[i] = t * a * d[i];
                m[i + 1] = t * b * d[i];
            }
        }
        return m;
    }

    /**
     * Vị trí các mốc đường đi qua: mốc có điểm và mốc cuối có số, để đường
     * kéo ngang tới đó khi mấy ngày cuối không có phiếu.
     */
    private List<List<Integer>> cacDoan() {
        List<List<Integer>> doan = new ArrayList<>();
        List<Integer> dang = null;
        for (int i = 0; i < getCacMoc().size(); i++) {
            if (getCacMoc().get(i).so(0) == null) {
                dang = null;
                continue;
            }
            if (dang == null) {
                dang = new ArrayList<>();
                doan.add(dang);
            }
            boolean hetSo = i + 1 == getCacMoc().size()
                    || getCacMoc().get(i + 1).so(0) == null;
            if (coDiem(getCacMoc().get(i)) || hetSo && !dang.isEmpty()) {
                dang.add(i);
            }
        }
        doan.removeIf(List::isEmpty);
        return doan;
    }

    @Override
    void veLai() {
        dangRe = -1;
        boHinh(hinh);
        boHinh(cacCham);
        boHinh(cacChu);
        boHinh(List.of(diemRe));
        hinh.clear();
        cacCham.clear();
        cacChu.clear();
        for (int i = 0; i < cacDoan().size(); i++) {
            hinh.add(duongVe("nen-duong"));
            hinh.add(duongVe("duong"));
        }
        List<MocBieuDo> diem =
                getCacMoc().stream().filter(this::coDiem).toList();
        for (int i = 0; i < diem.size(); i++) {
            boolean cuoi = i == diem.size() - 1;
            Circle cham = new Circle(cuoi ? DIEM_CUOI : DIEM_THUONG);
            cham.getStyleClass().add("diem");
            cham.setMouseTransparent(true);
            cacCham.add(cham);
            if (cuoi || ghiMoiSo) {
                Label chu = nhan(chuTrenHinh(diem.get(i).so(0)));
                chu.getStyleClass().add(cuoi ? "chu-dau-cot" : "chu-diem");
                cacChu.add(chu);
            }
        }
        themHinh(hinh);
        themHinh(cacCham);
        themHinh(List.of(diemRe));
        themHinh(cacChu);
    }

    private static Path duongVe(String lop) {
        Path duong = new Path();
        duong.getStyleClass().add(lop);
        duong.setMouseTransparent(true);
        return duong;
    }

    @Override
    public void datMoc(List<MocBieuDo> moi) {
        super.datMoc(moi);
        for (int i = 0; i < moi.size(); i++) {
            int moc = i;
            vung(moi.get(i).ten()).hoverProperty().addListener((o, cu, re) -> {
                dangRe = re ? moc : -1;
                xepDiemRe();
            });
        }
    }

    private void xepDiemRe() {
        Double so = dangRe < 0 || !coDiem(getCacMoc().get(dangRe)) ? null
                : getCacMoc().get(dangRe).so(0);
        diemRe.setVisible(so != null);
        if (so != null) {
            diemRe.setCenterX(giua(dangRe));
            diemRe.setCenterY(cao(so));
        }
    }

    @Override
    void xepHinh() {
        List<List<Integer>> cacDoan = cacDoan();
        int k = 0;
        tren.clear();
        for (List<Integer> doan : cacDoan) {
            double[] x = doan.stream().mapToDouble(this::giua).toArray();
            double[] y = doan.stream().mapToDouble(
                    i -> cao(getCacMoc().get(i).so(0))).toArray();
            Path nen = (Path) hinh.get(k++);
            Path duong = (Path) hinh.get(k++);
            ve(duong, x, y);
            nen.getElements().clear();
            if (x.length > 1) {
                nen.getElements().addAll(duong.getElements());
                nen.getElements().addAll(
                        new LineTo(x[x.length - 1], cao(0)),
                        new LineTo(x[0], cao(0)), new ClosePath());
            }
        }
        xepCham();
        xepDiemRe();
    }

    /**
     * Chỗ đặt nhãn mà đường không chạy qua: trên điểm, dưới điểm, rồi lệch
     * sang bên. Không chỗ nào trống thì đặt trên điểm, nhãn có nền.
     */
    private Bounds choDatChu(double x, double y, double rong, double cao,
            List<Bounds> daDat) {
        double cach = DIEM_CUOI + CACH_CHU;
        List<Bounds> cho = new ArrayList<>();
        for (double lech : new double[] {rong / 2, 0, rong,
            -DIEM_CUOI, rong + DIEM_CUOI}) {
            double trai = Math.max(0, Math.min(mepPhai() - rong, x - lech));
            cho.add(new BoundingBox(trai, Math.max(0, y - cach - cao),
                    rong, cao));
            cho.add(new BoundingBox(trai, y + cach, rong, cao));
        }
        return cho.stream().filter(b -> b.getMaxY() <= cao(0)
                && !biDuongQua(b)
                && daDat.stream().noneMatch(b::intersects))
                .findFirst().orElse(cho.get(0));
    }

    private boolean biDuongQua(Bounds b) {
        Bounds rong = new BoundingBox(b.getMinX() - HO_CHU,
                b.getMinY() - HO_CHU, b.getWidth() + 2 * HO_CHU,
                b.getHeight() + 2 * HO_CHU);
        return tren.stream().anyMatch(rong::contains);
    }

    /** @return số nhãn bị đường chạy qua mà không có nền, để kiểm thử */
    long soChuBiCat() {
        return cacChu.stream()
                .filter(chu -> !chu.getStyleClass().contains(CO_NEN))
                .filter(chu -> biDuongQua(new BoundingBox(chu.getLayoutX(),
                        chu.getLayoutY(), chu.getWidth(), chu.getHeight())))
                .count();
    }

    private void xepCham() {
        int k = 0;
        List<Bounds> daDat = new ArrayList<>();
        for (int i = 0; i < getCacMoc().size(); i++) {
            MocBieuDo moc = getCacMoc().get(i);
            if (!coDiem(moc)) {
                continue;
            }
            Circle cham = cacCham.get(k);
            cham.setCenterX(giua(i));
            cham.setCenterY(cao(moc.so(0)));
            int viTriChu = k - (cacCham.size() - cacChu.size());
            if (viTriChu >= 0) {
                Label chu = cacChu.get(viTriChu);
                co(chu);
                Bounds cho = choDatChu(giua(i), cham.getCenterY(),
                        chu.getWidth(), chu.getHeight(), daDat);
                daDat.add(cho);
                chu.getStyleClass().remove(CO_NEN);
                if (biDuongQua(cho)) {
                    chu.getStyleClass().add(CO_NEN);
                }
                chu.relocate(cho.getMinX(), cho.getMinY());
            }
            k++;
        }
    }

    private void ve(Path duong, double[] x, double[] y) {
        duong.getElements().setAll(new MoveTo(x[0], y[0]));
        double[] m = doDoc(x, y);
        for (int i = 0; i < x.length - 1; i++) {
            double h = (x[i + 1] - x[i]) / 3;
            duong.getElements().add(new CubicCurveTo(x[i] + h,
                    y[i] + m[i] * h, x[i + 1] - h, y[i + 1] - m[i + 1] * h,
                    x[i + 1], y[i + 1]));
            for (int d = 0; d <= DIEM_DO; d++) {
                double t = (double) d / DIEM_DO;
                double u = 1 - t;
                tren.add(new Point2D(x[i] + t * 3 * h,
                        u * u * u * y[i] + 3 * u * u * t * (y[i] + m[i] * h)
                        + 3 * u * t * t * (y[i + 1] - m[i + 1] * h)
                        + t * t * t * y[i + 1]));
            }
        }
    }
}
