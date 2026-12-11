package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.InvalidationListener;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;

/**
 * Bề rộng cột bảng theo ui.md (quy tắc cột bảng): cột nội dung cố định
 * (mã, ngày, số tiền...) giữ độ rộng khai báo trong FXML; các cột chữ dài
 * chia nhau phần còn lại của bảng nên không phải cuộn ngang. Bảng hẹp hơn
 * tổng độ rộng tối thiểu thì vẫn có thanh cuộn ngang, không cột nào bị che.
 * Chữ bị rút gọn "…" thì rê chuột vào ô để xem đủ.
 */
public final class CotBang {

    /** Chừa thêm để làm tròn điểm ảnh không đẩy ra thanh cuộn ngang. */
    private static final double CHUA_LE = 2;

    private CotBang() {
    }

    /**
     * Cho các cột chỉ định giãn theo bề rộng bảng. Phần còn lại sau các cột
     * khác được chia theo tỷ lệ {@code prefWidth} khai báo của từng cột
     * giãn, không nhỏ hơn {@code minWidth} của cột đó.
     *
     * @param bang bảng
     * @param cotGian các cột giãn, thường là cột chữ dài ở cuối
     */
    public static void gianTheoBang(TableView<?> bang,
            TableColumn<?, ?>... cotGian) {
        List<TableColumn<?, ?>> gian = List.of(cotGian);
        List<Double> tyLe = new ArrayList<>();
        for (TableColumn<?, ?> cot : gian) {
            tyLe.add(cot.getPrefWidth());
        }
        List<ScrollBar> daNghe = new ArrayList<>();
        InvalidationListener[] chia = new InvalidationListener[1];
        chia[0] = o -> {
            double codinh = 0;
            for (TableColumn<?, ?> cot : bang.getColumns()) {
                if (!gian.contains(cot)) {
                    codinh += cot.getWidth();
                }
            }
            Insets vien = bang.getInsets();
            double conLai = bang.getWidth() - vien.getLeft()
                    - vien.getRight() - beRongCuonDoc(bang, daNghe, chia[0])
                    - codinh - CHUA_LE;
            chiaTheoTyLe(gian, tyLe, conLai);
        };
        bang.widthProperty().addListener(chia[0]);
        for (TableColumn<?, ?> cot : bang.getColumns()) {
            if (!gian.contains(cot)) {
                cot.widthProperty().addListener(chia[0]);
            }
        }
    }

    /**
     * Chia {@code conLai} cho các cột giãn theo tỷ lệ; cột nào được chia ít
     * hơn {@code minWidth} thì giữ {@code minWidth} và phần còn lại chia lại
     * cho các cột kia, để tổng không vượt bề rộng bảng khi còn đủ chỗ.
     */
    private static void chiaTheoTyLe(List<TableColumn<?, ?>> gian,
            List<Double> tyLe, double conLai) {
        List<Integer> conChia = new ArrayList<>();
        for (int i = 0; i < gian.size(); i++) {
            conChia.add(i);
        }
        double chiaDuoc = conLai;
        boolean coCotNangLen = true;
        while (coCotNangLen && !conChia.isEmpty()) {
            coCotNangLen = false;
            double tong = 0;
            for (int i : conChia) {
                tong += tyLe.get(i);
            }
            for (int k = 0; k < conChia.size(); k++) {
                int i = conChia.get(k);
                double min = gian.get(i).getMinWidth();
                if (chiaDuoc * tyLe.get(i) / tong < min) {
                    gian.get(i).setPrefWidth(min);
                    chiaDuoc -= min;
                    conChia.remove(k);
                    coCotNangLen = true;
                    break;
                }
            }
        }
        double tong = 0;
        for (int i : conChia) {
            tong += tyLe.get(i);
        }
        for (int i : conChia) {
            gian.get(i).setPrefWidth(Math.floor(chiaDuoc * tyLe.get(i) / tong));
        }
    }

    /**
     * Bề rộng thanh cuộn dọc đang hiện của bảng (0 khi ẩn); lần đầu thấy
     * thanh cuộn thì nghe thêm lúc nó hiện, ẩn để chia lại cột.
     */
    private static double beRongCuonDoc(TableView<?> bang,
            List<ScrollBar> daNghe, InvalidationListener chia) {
        for (Node n : bang.lookupAll(".scroll-bar")) {
            if (n instanceof ScrollBar thanh
                    && thanh.getOrientation() == Orientation.VERTICAL) {
                if (!daNghe.contains(thanh)) {
                    daNghe.add(thanh);
                    thanh.visibleProperty().addListener(chia);
                    thanh.widthProperty().addListener(chia);
                }
                return thanh.isVisible() ? thanh.getWidth() : 0;
            }
        }
        return 0;
    }

    /**
     * Gắn chú thích hiện đủ chữ của ô cho cột; ô trống thì không có chú
     * thích.
     *
     * @param cot cột chữ cần hiện đủ nội dung
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void hienDuNoiDung(TableColumn<S, String> cot) {
        cot.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String chu, boolean rong) {
                super.updateItem(chu, rong);
                if (rong || chu == null || chu.isBlank()) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(chu);
                    setTooltip(new Tooltip(chu));
                }
            }
        });
    }
}
