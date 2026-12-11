package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableColumnBase;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.TableColumnHeader;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Bề rộng cột bảng theo ui.md (quy tắc cột bảng): cột nội dung cố định
 * (mã, ngày, số tiền...) giữ độ rộng khai báo trong FXML; các cột chữ dài
 * chia nhau phần còn lại của bảng nên không phải cuộn ngang. Bảng hẹp hơn
 * tổng độ rộng tối thiểu thì vẫn có thanh cuộn ngang, không cột nào bị che.
 * Cột chữ tự do rút gọn kèm chú thích; Nhật ký cho chữ xuống dòng. Mọi
 * bảng nạp qua {@link DieuHuong} còn được {@link #chuanHoa}: tiêu đề cột
 * không bị rút gọn "…" và bảng ít dòng không để lại khoảng trống lớn.
 */
public final class CotBang {

    /** Chừa thêm để làm tròn điểm ảnh không đẩy ra thanh cuộn ngang. */
    private static final double CHUA_LE = 2;

    /** Bảng trống, ít dòng vẫn cao bằng chừng này dòng (đủ chỗ câu báo). */
    private static final int SO_DONG_TOI_THIEU = 3;

    /** Cao một dòng bảng ({@code -fx-cell-size} trong giao-dien.css). */
    private static final double CAO_DONG = 40;

    /** Khoảng trên, dưới chữ trong ô xuống dòng. */
    private static final double LE_DOC_O = 6;

    /**
     * Lớp CSS đặt trên {@code TableColumn} trong FXML: cột chữ tự do giãn
     * theo bề rộng bảng ({@link #gianTheoBang}); hẹp thì rút gọn "…" và
     * rê chuột vào ô để xem đủ ({@link #rutGonCoChuThich}).
     */
    public static final String LOP_COT_GIAN = "cot-gian";

    /** Khóa đánh dấu bảng đã được chia cột giãn. */
    private static final String DA_GIAN = "CotBang.daGian";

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
        bang.getProperties().put(DA_GIAN, Boolean.TRUE);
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
     * Cột chữ tự do: ô hẹp thì rút gọn "…", rê chuột vào ô hiện chú thích
     * đủ chữ; ô trống thì không có chú thích.
     *
     * @param cot cột chữ tự do
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void rutGonCoChuThich(TableColumn<S, String> cot) {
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

    /**
     * Cho cột chữ dài xuống dòng trong ô để luôn đọc đủ chữ, kèm chú thích
     * khi rê chuột; ô trống thì không có chú thích.
     *
     * @param cot cột chữ cần hiện đủ nội dung
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void hienDuNoiDung(TableColumn<S, String> cot) {
        cot.setCellFactory(c -> new TableCell<>() {
            {
                getStyleClass().add("o-xuong-dong");
                // Chữ nằm trong nhãn của chính ô, như ô một dòng bên cạnh,
                // nên được căn giữa dọc giống nhau.
                setWrapText(true);
            }

            @Override
            protected double computePrefHeight(double rong) {
                // TableRow hỏi chiều cao với bề rộng -1, khi đó nhãn coi
                // chữ là một dòng: hỏi lại theo bề rộng cột.
                return super.computePrefHeight(
                        rong > 0 ? rong : cot.getWidth()) + 2 * LE_DOC_O;
            }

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

    /**
     * Chuẩn hóa một bảng: cột không hẹp hơn chữ tiêu đề, bảng ít dòng thì
     * thấp lại vừa số dòng.
     *
     * @param bang bảng
     */
    public static void chuanHoa(TableView<?> bang) {
        cotGianTheoLop(bang);
        Runnable giuTieuDe = () -> giuDuTieuDe(bang);
        if (bang.getSkin() != null) {
            Platform.runLater(giuTieuDe);
        }
        bang.skinProperty().addListener((o, cu, moi) -> {
            if (moi != null) {
                Platform.runLater(giuTieuDe);
            }
        });
        vuaSoDong(bang);
    }

    /**
     * Cột có lớp {@link #LOP_COT_GIAN}: xuống dòng khi hẹp (nếu cột chưa có
     * cách vẽ ô riêng) và giãn theo bảng (nếu controller chưa tự chia).
     */
    @SuppressWarnings("unchecked")
    private static void cotGianTheoLop(TableView<?> bang) {
        List<TableColumn<?, ?>> gian = new ArrayList<>();
        for (TableColumn<?, ?> cot : bang.getColumns()) {
            if (!cot.getStyleClass().contains(LOP_COT_GIAN)) {
                continue;
            }
            gian.add(cot);
            if (cot.getCellFactory() == TableColumn.DEFAULT_CELL_FACTORY) {
                rutGonCoChuThich((TableColumn<Object, String>) cot);
            }
        }
        if (!gian.isEmpty() && !bang.getProperties().containsKey(DA_GIAN)) {
            gianTheoBang(bang, gian.toArray(new TableColumn<?, ?>[0]));
        }
    }

    /**
     * Nâng {@code minWidth} của cột hẹp hơn chữ tiêu đề (đo trên nhãn tiêu
     * đề đã có CSS), để tiêu đề không bị rút gọn "…".
     */
    private static void giuDuTieuDe(TableView<?> bang) {
        bang.applyCss();
        for (Node n : bang.lookupAll(".column-header")) {
            if (!(n instanceof TableColumnHeader dau)
                    || dau.getTableColumn() == null
                    || !(dau.lookup(".label") instanceof Label nhan)) {
                continue;
            }
            TableColumnBase<?, ?> cot = dau.getTableColumn();
            double can = Math.ceil(nhan.prefWidth(-1) + dau.snappedLeftInset()
                    + dau.snappedRightInset()) + CHUA_LE;
            if (cot.getMinWidth() < can) {
                if (cot.getMaxWidth() < can) {
                    cot.setMaxWidth(can);
                }
                cot.setMinWidth(can);
                if (cot.getPrefWidth() < can) {
                    cot.setPrefWidth(can);
                }
            }
        }
    }

    /**
     * Bảng hiện hết các dòng mà còn thừa chỗ thì thấp lại vừa các dòng
     * (ít nhất {@link #SO_DONG_TOI_THIEU} dòng) và khung chứa bảng cũng
     * không giãn thêm; bảng nhiều dòng thì giãn như cũ và cuộn dọc.
     */
    private static void vuaSoDong(TableView<?> bang) {
        boolean[] dangCho = {false};
        Runnable tinhLai = () -> {
            if (dangCho[0]) {
                return;
            }
            dangCho[0] = true;
            Platform.runLater(() -> {
                dangCho[0] = false;
                datChieuCao(bang);
            });
        };
        ListChangeListener<Object> khiDoiDong = c -> tinhLai.run();
        dangNghe(bang.getItems(), khiDoiDong);
        bang.itemsProperty().addListener((o, cu, moi) -> {
            if (cu != null) {
                cu.removeListener(khiDoiDong);
            }
            dangNghe(moi, khiDoiDong);
            tinhLai.run();
        });
        bang.widthProperty().addListener(o -> tinhLai.run());
        bang.skinProperty().addListener(o -> tinhLai.run());
    }

    @SuppressWarnings("unchecked")
    private static void dangNghe(ObservableList<?> dong,
            ListChangeListener<Object> nghe) {
        if (dong != null) {
            ((ObservableList<Object>) dong).addListener(nghe);
        }
    }

    private static void datChieuCao(TableView<?> bang) {
        if (bang.getSkin() == null || bang.getScene() == null) {
            return;
        }
        int soDong = bang.getItems() == null ? 0 : bang.getItems().size();
        double tongDong = 0;
        int dongDangHien = 0;
        for (Node n : bang.lookupAll(".table-row-cell")) {
            if (n instanceof TableRow<?> dong && dong.isVisible()
                    && !dong.isEmpty() && dong.getIndex() >= 0
                    && dong.getIndex() < soDong) {
                tongDong += dong.getHeight();
                dongDangHien++;
            }
        }
        Node nhanKhung = bang.getParent();
        boolean hienHet = dongDangHien == soDong;
        if (!hienHet) {
            bang.setPrefHeight(Region.USE_COMPUTED_SIZE);
            bang.setMaxHeight(Double.MAX_VALUE);
            if (nhanKhung instanceof VBox khung) {
                khung.setMaxHeight(Double.MAX_VALUE);
            }
            return;
        }
        tongDong += Math.max(0, SO_DONG_TOI_THIEU - soDong) * CAO_DONG;
        Node dauBang = bang.lookup(".column-header-background");
        double caoDau = dauBang == null ? 0
                : dauBang.getLayoutBounds().getHeight();
        double caoCuonNgang = 0;
        for (Node n : bang.lookupAll(".scroll-bar")) {
            if (n instanceof ScrollBar thanh && thanh.isVisible()
                    && thanh.getOrientation() == Orientation.HORIZONTAL) {
                caoCuonNgang = thanh.getHeight();
            }
        }
        Insets vien = bang.getInsets();
        double cao = Math.ceil(caoDau + tongDong + caoCuonNgang
                + vien.getTop() + vien.getBottom()) + CHUA_LE;
        cao = Math.max(cao, bang.getMinHeight() > 0 ? bang.getMinHeight() : 0);
        bang.setPrefHeight(cao);
        bang.setMaxHeight(cao);
        if (nhanKhung instanceof VBox khung
                && khung.getStyleClass().contains("khung")) {
            khung.setMaxHeight(Region.USE_PREF_SIZE);
        }
    }
}
