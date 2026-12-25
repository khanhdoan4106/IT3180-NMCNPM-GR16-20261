package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;

/**
 * Biểu đồ cột cạnh nhau: mỗi mốc một nhóm, mỗi chuỗi một cột mảnh bo góc
 * trên, số ghi trên đầu cột. Không chồng, không viền.
 */
public class BieuDoCotNhom extends BieuDoTruc {

    /** Bề rộng một cột (ui.md, "Quy tắc biểu đồ"). */
    static final double RONG_COT = 20;
    /** Hai cột trong nhóm cách nhau ít nhất chừng này. */
    private static final double CACH_COT = 6;
    private static final double CACH_CHU = 3;
    /** Có tiền dù rất ít thì vẫn phải thấy cột. */
    private static final double IT_NHAT = 2;

    private record Cot(int moc, int chuoi, double so, Region hinh,
            Label chu) {
    }

    private final List<Cot> cacCot = new ArrayList<>();
    private List<String> cacLop = List.of();

    /** Tạo biểu đồ trống. */
    public BieuDoCotNhom() {
        getStyleClass().add("bieu-do-cot");
    }

    /** @return các lớp CSS tô màu, cách nhau dấu cách */
    public String getCacLop() {
        return String.join(" ", cacLop);
    }

    /** @param lop lớp CSS tô màu của từng chuỗi, cách nhau dấu cách */
    public void setCacLop(String lop) {
        cacLop = List.of(lop.split(" "));
    }

    /**
     * Chữ trên đầu các cột của một mốc.
     *
     * @param ten tên mốc
     * @return chữ theo thứ tự chuỗi, bỏ cột không vẽ
     */
    public List<String> chuDauCot(String ten) {
        return cacCot.stream()
                .filter(c -> getCacMoc().get(c.moc()).ten().equals(ten))
                .map(c -> c.chu().getText()).toList();
    }

    @Override
    void veLai() {
        for (Cot cot : cacCot) {
            boHinh(List.of(cot.hinh(), cot.chu()));
        }
        cacCot.clear();
        for (int i = 0; i < getCacMoc().size(); i++) {
            for (int k = 0; k < cacLop.size(); k++) {
                Double so = getCacMoc().get(i).so(k);
                if (so == null || so <= 0) {
                    continue;
                }
                Region hinh = new Region();
                hinh.setManaged(false);
                hinh.setMouseTransparent(true);
                hinh.getStyleClass().addAll("cot", cacLop.get(k));
                Label chu = nhan(chuTrenHinh(so));
                chu.getStyleClass().add("chu-dau-cot");
                cacCot.add(new Cot(i, k, so, hinh, chu));
                themHinh(List.of(hinh, chu));
            }
        }
    }

    @Override
    void xepHinh() {
        for (int i = 0; i < getCacMoc().size(); i++) {
            int moc = i;
            xepNhom(cacCot.stream().filter(c -> c.moc() == moc).toList(),
                    giua(i));
        }
    }

    private void xepNhom(List<Cot> nhom, double giua) {
        double rongChu = 0;
        for (Cot cot : nhom) {
            co(cot.chu());
            rongChu = Math.max(rongChu, cot.chu().getWidth());
        }
        // Tâm hai cột đủ xa để hai số không chạm nhau, nhưng cả nhóm vẫn
        // nằm gọn trong mốc của mình.
        double cach = Math.max(RONG_COT + CACH_COT, Math.min(rongChu + CACH_COT,
                rongMoc() - Math.max(RONG_COT, rongChu) - CACH_COT));
        double dau = giua - cach * (nhom.size() - 1) / 2;
        double[] dinh = new double[nhom.size()];
        for (int k = 0; k < nhom.size(); k++) {
            Cot cot = nhom.get(k);
            double cao = Math.max(IT_NHAT, cao(0) - cao(cot.so()));
            double x = Math.round(dau + cach * k - RONG_COT / 2);
            dinh[k] = cao(0) - cao;
            cot.hinh().resizeRelocate(x, dinh[k], RONG_COT, cao);
        }
        for (int k = 0; k < nhom.size(); k++) {
            Label chu = nhom.get(k).chu();
            double y = dinh[k] - chu.getHeight() - CACH_CHU;
            // Chỗ quá hẹp: số của cột cao hơn nhảy lên trên số bên cạnh.
            if (nhom.size() == 2 && cach < rongChu + 2) {
                double kia = dinh[1 - k] - chu.getHeight() - CACH_CHU;
                if (y < kia || y == kia && k == 0) {
                    y = Math.min(y, kia - chu.getHeight());
                }
            }
            chu.relocate(dau + cach * k - chu.getWidth() / 2,
                    Math.max(0, y));
        }
    }
}
