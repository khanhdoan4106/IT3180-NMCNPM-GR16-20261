package com.bluemoon.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableColumnBase;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.TableColumnHeader;
import javafx.scene.control.skin.VirtualFlow;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Bề rộng cột bảng theo ui.md (quy tắc cột bảng): cột nội dung cố định
 * (mã, ngày, số tiền...) giữ độ rộng khai báo trong FXML; các cột chữ dài
 * chia nhau phần còn lại của bảng nên không phải cuộn ngang. Bảng hẹp hơn
 * tổng độ rộng tối thiểu thì vẫn có thanh cuộn ngang, không cột nào bị che.
 * Cột chữ tự do xuống dòng tối đa năm dòng, kèm chú thích đủ chữ. Mọi
 * bảng nạp qua {@link DieuHuong} còn được {@link #chuanHoa}: tiêu đề cột
 * không bị rút gọn "…" và bảng ít dòng không để lại khoảng trống lớn.
 */
public final class CotBang {

    /** Khoảng đệm hai bên chữ trong một ô, tính bằng điểm ảnh. */
    private static final double LE_NGANG_O = 24;

    /** Mã căn hộ, số biên lai, số CCCD: luôn hiện đủ, không cắt "…". */
    private static final Set<String> COT_DU_CHU =
            Set.of("cot-ma", "cot-du-chu");
    /** Cột mã căn hộ: mỗi mã là một thẻ nhỏ. */
    private static final String COT_CAN_HO = "cot-can-ho";
    /** Đệm hai bên chữ trong thẻ mã căn hộ. */
    private static final double LE_THE = 16;
    /** Phông, cỡ chữ của ô mã, như trong CSS. */
    private static final String PHONG_MA = "Be Vietnam Pro SemiBold";
    private static final double CO_CHU_O = 16;
    /** Đệm trái, phải của một ô. */
    private static final double LE_O_MA = 12;

    /** Chừa thêm để làm tròn điểm ảnh không đẩy ra thanh cuộn ngang. */
    private static final double CHUA_LE = 2;

    /** Bảng trống cao bằng chừng này dòng, đủ chỗ biểu tượng và câu báo. */
    private static final int SO_DONG_KHI_TRONG = 3;

    /** Cao một dòng bảng ({@code -fx-cell-size} trong giao-dien.css). */
    private static final double CAO_DONG = 40;

    /** Khoảng trên, dưới chữ trong ô xuống dòng. */
    private static final double LE_DOC_O = 6;

    /** Như trên, cho bảng dòng thấp (lớp {@link #DONG_THAP}). */
    private static final double LE_DOC_THAP = 1;

    /** Bảng dòng thấp ở Trang chính của Thủ quỹ. */
    private static final String DONG_THAP = "dong-thap";

    /** Số dòng nhiều nhất của một ô chữ tự do, để dòng không quá cao. */
    private static final int SO_DONG_CHU = 5;

    /**
     * Lớp CSS đặt trên {@code TableColumn} trong FXML: cột chữ tự do giãn
     * theo bề rộng bảng ({@link #gianTheoBang}); hẹp thì xuống dòng, quá
     * năm dòng mới rút gọn "…" và rê chuột vào ô để xem đủ
     * ({@link #rutGonCoChuThich}).
     */
    public static final String LOP_COT_GIAN = "cot-gian";

    /**
     * Lớp CSS cho cột nhận diện có chữ dài (họ tên, chủ hộ, tên khoản thu):
     * giãn theo bảng như {@link #LOP_COT_GIAN} nhưng không bao giờ rút gọn
     * "…"; hẹp thì xuống dòng trong ô ({@link #hienDuNoiDung}).
     */
    public static final String LOP_COT_NHAN_DIEN = "cot-nhan-dien";

    /** Cạnh biểu tượng của bảng trống. */
    private static final double CANH_HINH_TRONG = 36;

    /** Khóa giữ chiều cao tối thiểu khai báo trong FXML. */
    private static final String MIN_KHAI_BAO = "CotBang.minKhaiBao";

    /** Khóa giữ chiều cao khai báo ({@code prefHeight}) trong FXML. */
    private static final String PREF_KHAI_BAO = "CotBang.prefKhaiBao";

    /** Số lần đo lại chiều cao sau khi bảng vừa đổi cỡ. */
    private static final int SO_LAN_DO_LAI = 3;

    /** Khóa đánh dấu bảng đã được chia cột giãn. */
    /** Câu trong bảng khi không đọc được dữ liệu. */
    public static final String CHUA_TAI_DUOC =
            "Chưa tải được dữ liệu. Bấm “Tải lại” để thử lại.";

    /** Như trên, cho màn đọc lại dữ liệu mỗi lần mở. */
    public static final String CHUA_TAI_MO_LAI =
            "Chưa tải được dữ liệu. Mở lại màn này để thử lại.";

    private static final String CAU_TRONG_CU = "bluemoon.cauTrongCu";
    private static final String DA_GIAN = "CotBang.daGian";

    /** Chữ trong ô không có dữ liệu. */
    static final String O_TRONG = "–";

    /** Ô tiền bằng 0: chữ nhạt để mắt đi thẳng tới số còn nợ. */
    private static final PseudoClass KHONG_DONG =
            PseudoClass.getPseudoClass("khong-dong");

    /** Chỗ cho mũi tên xếp cạnh chữ tiêu đề, tính bằng điểm ảnh. */
    private static final double CHO_MUI_TEN = 22;

    /** Khóa giữ bề rộng cột trước khi chừa chỗ cho mũi tên xếp. */
    private static final String TRUOC_XEP = "CotBang.truocXep";

    /** Khung liền và các phần của nó: bảng nằm sát mép khung (ui.md). */
    private static final Set<String> TRONG_KHUNG_LIEN = Set.of(
            "khung-lien", "phan-danh-sach", "phan-chi-tiet",
            "than-cuon");

    /** Lớp của cột đầu, cột cuối khi bảng nằm sát mép khung. */
    private static final String LOP_COT_DAU = "cot-dau";
    private static final String LOP_COT_CUOI = "cot-cuoi";

    /** Đệm thêm ở mép khung để chữ trong bảng thẳng hàng với tiêu đề. */
    public static final double LE_MEP = 14;

    private CotBang() {
    }

    /**
     * Cho các cột chỉ định giãn theo bề rộng bảng. Phần còn lại sau các cột
     * khác được chia theo {@link #chiaCot}: cột nhận diện
     * ({@link #LOP_COT_NHAN_DIEN}) giữ {@code prefWidth} khai báo, cột chữ
     * tự do co trước; không cột nào nhỏ hơn {@code minWidth}.
     *
     * @param bang bảng
     * @param cotGian các cột giãn, thường là cột chữ dài
     */
    public static void gianTheoBang(TableView<?> bang,
            TableColumn<?, ?>... cotGian) {
        List<TableColumn<?, ?>> gian = List.of(cotGian);
        bang.getProperties().put(DA_GIAN, Boolean.TRUE);
        double[] pref = new double[gian.size()];
        boolean[] nhanDien = new boolean[gian.size()];
        for (int i = 0; i < gian.size(); i++) {
            pref[i] = gian.get(i).getPrefWidth();
            nhanDien[i] = gian.get(i).getStyleClass()
                    .contains(LOP_COT_NHAN_DIEN);
        }
        List<ScrollBar> daNghe = new ArrayList<>();
        InvalidationListener[] chia = new InvalidationListener[1];
        chia[0] = o -> {
            // Màn hình phóng 125%, 150%: mỗi ô được làm tròn lên tới gần
            // 1 px, phải tính theo số đã làm tròn mới không cuộn ngang.
            double codinh = 0;
            for (TableColumn<?, ?> cot : bang.getColumns()) {
                if (cot.isVisible() && !gian.contains(cot)) {
                    codinh += bang.snapSizeX(cot.getWidth());
                }
            }
            Insets vien = bang.getInsets();
            double conLai = bang.getWidth() - vien.getLeft()
                    - vien.getRight() - beRongCuonDoc(bang, daNghe, chia[0])
                    - codinh - gian.size() - CHUA_LE;
            double[] min = new double[gian.size()];
            for (int i = 0; i < gian.size(); i++) {
                min[i] = gian.get(i).getMinWidth();
            }
            // Cột đang ẩn không chiếm chỗ (vd Nơi thường trú khi báo cáo
            // tạm vắng).
            double[] prefHien = pref.clone();
            for (int i = 0; i < gian.size(); i++) {
                if (!gian.get(i).isVisible()) {
                    prefHien[i] = 0;
                    min[i] = 0;
                }
            }
            double[] rong = chiaCot(conLai, prefHien, min, nhanDien);
            for (int i = 0; i < gian.size(); i++) {
                if (gian.get(i).isVisible()) {
                    gian.get(i).setPrefWidth(rong[i]);
                }
            }
        };
        bang.widthProperty().addListener(chia[0]);
        for (TableColumn<?, ?> cot : bang.getColumns()) {
            // Cột giãn: giuDuTieuDe nâng minWidth sau khi đã chia, không
            // chia lại thì tổng rộng hơn bảng và hiện thanh cuộn ngang.
            (gian.contains(cot) ? cot.minWidthProperty()
                    : cot.widthProperty()).addListener(chia[0]);
            cot.visibleProperty().addListener(chia[0]);
        }
    }

    /**
     * Chia bề rộng còn lại cho các cột giãn. Đủ chỗ cho mọi cột theo
     * {@code pref} thì chia theo tỷ lệ {@code pref}. Thiếu chỗ thì cột chữ
     * tự do co trước (xuống tới {@code min}) để cột nhận diện giữ
     * {@code pref}, nên tên không phải xuống dòng; vẫn thiếu thì cột nhận
     * diện mới co. Không cột nào nhỏ hơn {@code min}.
     *
     * @param conLai bề rộng còn lại cho các cột giãn
     * @param pref bề rộng khai báo của từng cột
     * @param min bề rộng tối thiểu của từng cột
     * @param nhanDien cột nào là cột nhận diện
     * @return bề rộng từng cột
     */
    static double[] chiaCot(double conLai, double[] pref, double[] min,
            boolean[] nhanDien) {
        int n = pref.length;
        double tongPref = 0;
        double prefNhanDien = 0;
        double minTuDo = 0;
        boolean coNhanDien = false;
        boolean coTuDo = false;
        for (int i = 0; i < n; i++) {
            tongPref += pref[i];
            if (nhanDien[i]) {
                prefNhanDien += pref[i];
                coNhanDien = true;
            } else {
                minTuDo += min[i];
                coTuDo = true;
            }
        }
        if (conLai >= tongPref || !coNhanDien || !coTuDo) {
            return theoTyLe(conLai, pref, min, null, false);
        }
        double[] rong = new double[n];
        if (conLai - prefNhanDien >= minTuDo) {
            double[] tuDo = theoTyLe(conLai - prefNhanDien, pref, min,
                    nhanDien, false);
            for (int i = 0; i < n; i++) {
                rong[i] = nhanDien[i] ? Math.floor(pref[i]) : tuDo[i];
            }
            return rong;
        }
        double[] nd = theoTyLe(conLai - minTuDo, pref, min, nhanDien, true);
        for (int i = 0; i < n; i++) {
            rong[i] = nhanDien[i] ? nd[i] : min[i];
        }
        return rong;
    }

    /**
     * Chia {@code conLai} theo tỷ lệ {@code pref} cho các cột được chọn
     * ({@code loc == null}: mọi cột; không thì cột có {@code loc[i] == chon});
     * cột được chia ít hơn {@code min} thì giữ {@code min} và phần còn lại
     * chia lại cho các cột kia. Cột không được chọn trả về 0.
     */
    private static double[] theoTyLe(double conLai, double[] pref,
            double[] min, boolean[] loc, boolean chon) {
        int n = pref.length;
        double[] rong = new double[n];
        List<Integer> conChia = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (loc == null || loc[i] == chon) {
                conChia.add(i);
            }
        }
        double chiaDuoc = conLai;
        boolean coCotNangLen = true;
        while (coCotNangLen && !conChia.isEmpty()) {
            coCotNangLen = false;
            double tong = 0;
            for (int i : conChia) {
                tong += pref[i];
            }
            for (int k = 0; k < conChia.size(); k++) {
                int i = conChia.get(k);
                if (chiaDuoc * pref[i] / tong < min[i]) {
                    rong[i] = min[i];
                    chiaDuoc -= min[i];
                    conChia.remove(k);
                    coCotNangLen = true;
                    break;
                }
            }
        }
        double tong = 0;
        for (int i : conChia) {
            tong += pref[i];
        }
        for (int i : conChia) {
            rong[i] = Math.floor(chiaDuoc * pref[i] / tong);
        }
        return rong;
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
     * Cột chữ tự do: ô hẹp thì xuống dòng, tối đa {@link #SO_DONG_CHU}
     * dòng rồi mới rút gọn "…"; rê chuột vào ô hiện chú thích đủ chữ; ô
     * trống ghi "–", không có chú thích.
     *
     * @param cot cột chữ tự do
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void rutGonCoChuThich(TableColumn<S, String> cot) {
        cot.setCellFactory(c -> new TableCell<>() {
            {
                getStyleClass().add("o-xuong-dong");
                setWrapText(true);
            }

            @Override
            protected double computePrefHeight(double rong) {
                double motDong = super.computePrefHeight(Double.MAX_VALUE);
                double dong = motDong - snappedTopInset()
                        - snappedBottomInset();
                return Math.min(super.computePrefHeight(
                                rong > 0 ? rong : cot.getWidth()),
                        motDong + (SO_DONG_CHU - 1) * dong) + 2 * leDoc(cot);
            }

            @Override
            protected void updateItem(String chu, boolean rong) {
                super.updateItem(chu, rong);
                if (rong || chu == null || chu.isBlank()) {
                    setText(rong ? null : O_TRONG);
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
     * khi rê chuột; ô trống ghi "–", không có chú thích.
     *
     * @param cot cột chữ cần hiện đủ nội dung
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void hienDuNoiDung(TableColumn<S, String> cot) {
        hienDuNoiDung(cot, dong -> null);
    }

    /**
     * Như {@link #hienDuNoiDung(TableColumn)}, thêm một nhãn nhỏ dưới chữ
     * của ô cho dòng cần chú ý.
     *
     * @param cot cột chữ cần hiện đủ nội dung
     * @param nhanDuoi chữ của nhãn theo dòng, {@code null} khi không cần
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void hienDuNoiDung(TableColumn<S, String> cot,
            Function<S, String> nhanDuoi) {
        hienDuNoiDung(cot, nhanDuoi, dong -> "nhan-trang-thai canh-bao");
    }

    /**
     * Cột hai dòng: chữ chính và một dòng phụ màu nhạt, vd số biên lai và
     * giờ thu. Bấm tiêu đề vẫn xếp theo chữ chính.
     *
     * @param cot cột chữ chính
     * @param phu dòng phụ, {@code null} khi không có
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void haiDong(TableColumn<S, String> cot,
            Function<S, String> phu) {
        hienDuNoiDung(cot, phu, dong -> "dong-phu");
    }

    /** Lớp nhãn dưới chữ cho dòng đã đóng, đã hủy, đã khóa. */
    public static final String NHAN_XAM = "nhan-trang-thai trung-tinh";

    /**
     * Như {@link #hienDuNoiDung(TableColumn, Function)}, kiểu của nhãn đổi
     * theo dòng.
     *
     * @param cot cột chữ cần hiện đủ nội dung
     * @param nhanDuoi chữ của nhãn theo dòng, {@code null} khi không cần
     * @param lopNhan các lớp CSS của nhãn theo dòng, cách nhau dấu cách
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void hienDuNoiDung(TableColumn<S, String> cot,
            Function<S, String> nhanDuoi, Function<S, String> lopNhan) {
        cot.setCellFactory(c -> new TableCell<>() {
            private final Label nhan = new Label();
            private final HBox hangNhan = new HBox(nhan);

            {
                setContentDisplay(ContentDisplay.BOTTOM);
                // Rộng bằng ô để nhãn thẳng mép trái với chữ.
                hangNhan.prefWidthProperty().bind(
                        cot.widthProperty().subtract(LE_NGANG_O));
                nhan.setMinWidth(Region.USE_PREF_SIZE);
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
                        rong > 0 ? rong : cot.getWidth()) + 2 * leDoc(cot);
            }

            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                // JavaFX căn chữ vào giữa nhãn bên dưới; đưa về mép trái.
                if (getGraphic() == null) {
                    return;
                }
                for (Node n : getChildren()) {
                    if (n instanceof Text chu) {
                        hangNhan.setLayoutX(getLabelPadding().getLeft()
                                + snappedLeftInset());
                        chu.setLayoutX(hangNhan.getLayoutX()
                                - chu.getLayoutBounds().getMinX());
                    }
                }
            }

            @Override
            protected void updateItem(String chu, boolean rong) {
                super.updateItem(chu, rong);
                int dong = getIndex();
                S cua = rong || dong < 0
                        || dong >= getTableView().getItems().size() ? null
                        : getTableView().getItems().get(dong);
                nhan.setText(cua == null ? null : nhanDuoi.apply(cua));
                if (nhan.getText() != null) {
                    nhan.getStyleClass().setAll(
                            ("label " + lopNhan.apply(cua)).split(" "));
                }
                setGraphic(nhan.getText() == null ? null : hangNhan);
                if (rong || chu == null || chu.isBlank()) {
                    setText(rong ? null : O_TRONG);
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
        xepTheoGiaTri(bang);
        cauTrongXuongDong(bang);
        if (trongKhungLien(bang)) {
            datLeMep(bang);
        }
        cotGianTheoLop(bang);
        gachOTrong(bang);
        Runnable giuTieuDe = () -> {
            giuDuTieuDe(bang);
            giuDuMa(bang);
        };
        if (bang.getSkin() != null) {
            Platform.runLater(giuTieuDe);
        }
        bang.skinProperty().addListener((o, cu, moi) -> {
            if (moi != null) {
                Platform.runLater(giuTieuDe);
            }
        });
        bang.getSortOrder().addListener((ListChangeListener<Object>)
                c -> Platform.runLater(giuTieuDe));
        vuaSoDong(bang);
    }

    private static boolean trongKhungLien(Node nut) {
        Node cha = nut.getParent();
        // Nội dung khung cuộn chưa có nút cha khi màn chưa hiện, nên phần
        // nằm trong khung cuộn mang lớp riêng.
        while (cha != null && Collections.disjoint(cha.getStyleClass(),
                TRONG_KHUNG_LIEN)) {
            cha = cha.getParent();
        }
        return cha != null;
    }

    /** Cột đầu, cột cuối đang hiện rộng thêm phần đệm ở mép khung. */
    private static void datLeMep(TableView<?> bang) {
        TableColumnBase<?, ?>[] mep = new TableColumnBase<?, ?>[2];
        Runnable dat = () -> {
            List<? extends TableColumn<?, ?>> hien =
                    bang.getVisibleLeafColumns();
            if (hien.isEmpty()) {
                return;
            }
            mep[0] = doiMep(mep[0], hien.get(0), LOP_COT_DAU);
            mep[1] = doiMep(mep[1], hien.get(hien.size() - 1),
                    LOP_COT_CUOI);
        };
        dat.run();
        bang.getVisibleLeafColumns().addListener(
                (ListChangeListener<Object>) c -> dat.run());
    }

    private static TableColumnBase<?, ?> doiMep(TableColumnBase<?, ?> cu,
            TableColumnBase<?, ?> moi, String lop) {
        if (cu != moi) {
            if (cu != null) {
                cu.getStyleClass().remove(lop);
                noiRong(cu, -LE_MEP);
            }
            noiRong(moi, LE_MEP);
            moi.getStyleClass().add(lop);
        }
        return moi;
    }

    private static void noiRong(TableColumnBase<?, ?> cot, double them) {
        double min = cot.getMinWidth() + them;
        double pref = cot.getPrefWidth() + them;
        cot.setMaxWidth(cot.getMaxWidth() + them);
        cot.setMinWidth(min);
        cot.setPrefWidth(pref);
    }

    /**
     * Ô không có dữ liệu ghi "–", áp cho cột chưa có cách vẽ ô riêng. Bảng
     * dựng bằng mã trong hộp thoại phải tự gọi.
     *
     * @param bang bảng đã có đủ cột
     */
    public static void gachOTrong(TableView<?> bang) {
        bang.getColumns().forEach(CotBang::gachOTrong);
    }

    private static <S, T> void gachOTrong(TableColumn<S, T> cot) {
        if ((Object) cot.getCellFactory()
                != TableColumn.DEFAULT_CELL_FACTORY) {
            return;
        }
        boolean canHo = cot.getStyleClass().contains(COT_CAN_HO);
        cot.setCellFactory(c -> new TableCell<>() {
            private final Label the = new Label();

            @Override
            protected void updateItem(T giaTri, boolean rong) {
                super.updateItem(giaTri, rong);
                boolean coThe = canHo && !rong && giaTri != null
                        && !giaTri.toString().isBlank();
                the.getStyleClass().setAll("the-can-ho");
                the.setText(coThe ? giaTri.toString() : null);
                setGraphic(coThe ? the : null);
                setContentDisplay(coThe ? ContentDisplay.GRAPHIC_ONLY
                        : ContentDisplay.TEXT_ONLY);
                setText(rong ? null : chuTrongO(giaTri));
                pseudoClassStateChanged(KHONG_DONG,
                        !rong && "0 đ".equals(giaTri));
            }
        });
    }

    /**
     * Chữ hiện trong ô của bảng.
     *
     * @param giaTri giá trị của ô
     * @return chữ của giá trị, "–" khi không có dữ liệu
     */
    static String chuTrongO(Object giaTri) {
        String chu = giaTri == null ? "" : giaTri.toString();
        return chu.isBlank() ? O_TRONG : chu;
    }

    /**
     * Bấm tiêu đề cột thì xếp theo giá trị (tiền, đơn giá, diện tích, ngày),
     * không theo chữ; ô trống luôn ở cuối ({@link SoSanhO}). Bảng dựng bằng
     * mã trong hộp thoại phải tự gọi, bảng trong FXML đã có sẵn.
     *
     * @param bang bảng đã có đủ cột
     */
    public static void xepTheoGiaTri(TableView<?> bang) {
        bang.getColumns().forEach(CotBang::xepTheoGiaTri);
    }

    /**
     * Như {@link #xepTheoGiaTri(TableView)} cho một cột.
     *
     * @param cot cột cần đặt cách xếp
     * @param <T> kiểu giá trị của cột
     */
    static <T> void xepTheoGiaTri(TableColumn<?, T> cot) {
        SoSanhO soSanh = new SoSanhO(() -> cot.getSortType()
                == TableColumn.SortType.DESCENDING);
        cot.setComparator(soSanh::compare);
    }

    /** Câu báo khi bảng trống dài hơn bảng thì xuống dòng. */
    private static void cauTrongXuongDong(TableView<?> bang) {
        Runnable dat = () -> {
            if (bang.getPlaceholder() instanceof Label cau) {
                cau.setWrapText(true);
                cau.setMinHeight(Region.USE_PREF_SIZE);
                if (cau.getGraphic() == null) {
                    Node hinh = BieuTuong.tao(BieuTuong.TRONG,
                            CANH_HINH_TRONG);
                    hinh.getStyleClass().add("hinh-trong");
                    cau.setGraphic(hinh);
                    cau.setContentDisplay(ContentDisplay.TOP);
                }
            }
        };
        dat.run();
        bang.placeholderProperty().addListener(o -> dat.run());
    }

    /**
     * Chú thích khi rê chuột vào một dòng, cho phần không có cột ở cửa sổ
     * nhỏ.
     *
     * @param bang bảng chưa có cách tạo dòng riêng
     * @param chu chữ theo dòng, rỗng thì không có chú thích
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void chuThichDong(TableView<S> bang,
            Function<S, String> chu) {
        bang.setRowFactory(b -> new TableRow<>() {
            private final Tooltip nhan = new Tooltip();

            @Override
            protected void updateItem(S dong, boolean trong) {
                super.updateItem(dong, trong);
                String cau = trong || dong == null ? "" : chu.apply(dong);
                nhan.setText(cau);
                setTooltip(cau.isEmpty() ? null : nhan);
                setAccessibleHelp(cau);
            }
        });
    }

    private static double leDoc(TableColumn<?, ?> cot) {
        return cot.getTableView() != null && cot.getTableView()
                .getStyleClass().contains(DONG_THAP) ? LE_DOC_THAP
                : LE_DOC_O;
    }

    /**
     * Cột có lớp {@link #LOP_COT_GIAN} hoặc {@link #LOP_COT_NHAN_DIEN} giãn
     * theo bảng (nếu controller chưa tự chia). Nếu cột chưa có cách vẽ ô
     * riêng: cột nhận diện xuống dòng khi hẹp, cột chữ tự do xuống dòng
     * tối đa {@link #SO_DONG_CHU} dòng, kèm chú thích.
     */
    @SuppressWarnings("unchecked")
    private static void cotGianTheoLop(TableView<?> bang) {
        List<TableColumn<?, ?>> gian = new ArrayList<>();
        for (TableColumn<?, ?> cot : bang.getColumns()) {
            boolean nhanDien =
                    cot.getStyleClass().contains(LOP_COT_NHAN_DIEN);
            if (!nhanDien && !cot.getStyleClass().contains(LOP_COT_GIAN)) {
                continue;
            }
            gian.add(cot);
            if (cot.getCellFactory() != TableColumn.DEFAULT_CELL_FACTORY) {
                continue;
            }
            if (nhanDien) {
                hienDuNoiDung((TableColumn<Object, String>) cot);
            } else {
                rutGonCoChuThich((TableColumn<Object, String>) cot);
            }
        }
        if (!gian.isEmpty() && !bang.getProperties().containsKey(DA_GIAN)) {
            gianTheoBang(bang, gian.toArray(new TableColumn<?, ?>[0]));
        }
    }

    /**
     * Nâng {@code minWidth} của cột hẹp hơn chữ tiêu đề (đo trên nhãn tiêu
     * đề đã có CSS), để tiêu đề không bị rút gọn "…"; cột đang xếp chừa
     * thêm chỗ cho mũi tên.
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
            boolean dangXep = bang.getSortOrder().contains(cot);
            traLaiTruocXep(cot, dangXep);
            double can = Math.ceil(nhan.prefWidth(-1) + dau.snappedLeftInset()
                    + dau.snappedRightInset()) + CHUA_LE
                    + (dangXep ? CHO_MUI_TEN : 0);
            if (cot.getMinWidth() < can) {
                if (dangXep) {
                    cot.getProperties().put(TRUOC_XEP, new double[] {
                        cot.getPrefWidth(), cot.getMinWidth()});
                }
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
     * Cột thôi xếp thì trả lại bề rộng trước khi chừa chỗ cho mũi tên; nếu
     * không, xếp lần lượt nhiều cột làm bảng rộng dần và phải cuộn ngang.
     */
    private static void traLaiTruocXep(TableColumnBase<?, ?> cot,
            boolean dangXep) {
        if (!dangXep && cot.getProperties().remove(TRUOC_XEP)
                instanceof double[] truoc) {
            // minWidth trước: bề rộng không xuống dưới minWidth được.
            cot.setMinWidth(truoc[1]);
            cot.setPrefWidth(truoc[0]);
        }
    }

    /**
     * Bảng hiện hết các dòng mà còn thừa chỗ thì thấp lại vừa các dòng
     * (bảng trống: {@link #SO_DONG_KHI_TRONG} dòng) và khung chứa bảng cũng
     * không giãn thêm; bảng nhiều dòng thì giãn như cũ và cuộn dọc.
     */
    private static void vuaSoDong(TableView<?> bang) {
        bang.getProperties().put(MIN_KHAI_BAO, bang.getMinHeight());
        bang.getProperties().put(PREF_KHAI_BAO, bang.getPrefHeight());
        boolean[] dangCho = {false};
        int[] conLai = {0};
        Runnable[] do1 = new Runnable[1];
        do1[0] = () -> {
            dangCho[0] = false;
            double truoc = bang.getPrefHeight();
            datChieuCao(bang);
            // Bảng cao lên thì hiện thêm dòng: đo lại theo dòng thật.
            if (Math.abs(truoc - bang.getPrefHeight()) > 1
                    && conLai[0]-- > 0) {
                dangCho[0] = true;
                Platform.runLater(do1[0]);
            }
        };
        Runnable tinhLai = () -> {
            conLai[0] = SO_LAN_DO_LAI;
            if (!dangCho[0]) {
                dangCho[0] = true;
                Platform.runLater(do1[0]);
            }
        };
        bang.sceneProperty().addListener((o, cu, moi) -> {
            ScrollPane trang = moi == null ? null : trangChua(bang);
            if (trang != null && !trongKhungLien(bang)
                    && !trang.getProperties().containsKey(bang)) {
                trang.getProperties().put(bang, Boolean.TRUE);
                trang.viewportBoundsProperty().addListener((o2, c, m) -> {
                    if (Math.abs(c.getHeight() - m.getHeight()) > 1) {
                        tinhLai.run();
                    }
                });
                bang.addEventFilter(ScrollEvent.SCROLL,
                        suKien -> cuonTrangTruoc(trang, bang, suKien));
            }
        });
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
        // Ẩn hiện cột đổi chiều cao dòng: đo sau khi bảng đã xếp lại.
        bang.getVisibleLeafColumns().addListener(
                (Observable o) -> Platform.runLater(tinhLai));
        bang.skinProperty().addListener(o -> tinhLai.run());
    }

    @SuppressWarnings("unchecked")
    private static void dangNghe(ObservableList<?> dong,
            ListChangeListener<Object> nghe) {
        if (dong != null) {
            ((ObservableList<Object>) dong).addListener(nghe);
        }
    }

    /** Nâng bề rộng các cột {@link #COT_DU_CHU} theo dữ liệu đang có. */
    private static void giuDuMa(TableView<?> bang) {
        Text chu = new Text();
        chu.setFont(Font.font(PHONG_MA, CO_CHU_O));
        for (TableColumn<?, ?> cot : bang.getColumns()) {
            if (Collections.disjoint(cot.getStyleClass(), COT_DU_CHU)) {
                continue;
            }
            double rong = 0;
            for (int i = 0; i < bang.getItems().size(); i++) {
                chu.setText(String.valueOf(cot.getCellData(i)));
                rong = Math.max(rong, chu.getLayoutBounds().getWidth());
            }
            double can = Math.ceil(rong) + LE_O_MA + CHUA_LE
                    + (cot.getStyleClass().contains(COT_CAN_HO)
                            ? LE_THE : 0)
                    + (cot.getStyleClass().contains(LOP_COT_DAU)
                            ? LE_MEP : 0)
                    + (cot.getStyleClass().contains(LOP_COT_CUOI)
                            ? LE_MEP : 0);
            if (cot.getMinWidth() < can) {
                cot.setMaxWidth(Math.max(cot.getMaxWidth(), can));
                cot.setMinWidth(can);
            }
        }
    }

    private static void datChieuCao(TableView<?> bang) {
        if (bang.getSkin() == null || bang.getScene() == null) {
            return;
        }
        giuDuMa(bang);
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
        boolean lien = trongKhungLien(bang);
        ScrollPane trang = lien ? null : trangChua(bang);
        if (lien) {
            // Đủ chỗ thì cao vừa các dòng, thiếu chỗ thì khung ép lại và
            // cuộn trong bảng: khung chứa tự chia, không cần đo trang.
            hienHet = hienHet && soDong > 0;
        }
        if (!hienHet && trang == null && !lien) {
            bang.setPrefHeight(Region.USE_COMPUTED_SIZE);
            bang.setMaxHeight(Double.MAX_VALUE);
            if (nhanKhung instanceof VBox khung) {
                khung.setMaxHeight(Double.MAX_VALUE);
            }
            return;
        }
        if (!hienHet) {
            // Chưa thấy hết dòng: ước theo các dòng đang hiện.
            tongDong = dongDangHien == 0 ? soDong * CAO_DONG
                    : tongDong / dongDangHien * soDong;
        }
        if (soDong == 0) {
            tongDong = SO_DONG_KHI_TRONG * CAO_DONG;
        }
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
        double min = (double) bang.getProperties().get(MIN_KHAI_BAO);
        if (trang != null) {
            cao = Math.min(cao, Math.max(min, caoToiDa(bang, trang)));
        }
        cao = Math.max(cao, min);
        if (lien) {
            bang.setPrefHeight(cao);
            return;
        }
        if (trang != null) {
            bang.setMinHeight(cao);
        }
        bang.setPrefHeight(cao);
        bang.setMaxHeight(cao);
        if (nhanKhung instanceof VBox khung
                && khung.getStyleClass().contains("khung")) {
            khung.setMaxHeight(Region.USE_PREF_SIZE);
        }
    }

    /** Vùng cuộn của trang chứa bảng; {@code null} khi trang không cuộn. */
    private static ScrollPane trangChua(TableView<?> bang) {
        Node n = bang.getParent();
        while (n != null) {
            if (n instanceof ScrollPane trang) {
                return trang;
            }
            n = n.getParent();
        }
        return null;
    }

    /** Bảng ở khung cuối của trang, dưới nó không còn gì để xem. */
    private static boolean oCuoiTrang(TableView<?> bang, ScrollPane trang) {
        return trang.getContent() instanceof Pane noiDung
                && !noiDung.getChildren().isEmpty()
                && noiDung.getChildren().get(noiDung.getChildren().size() - 1)
                        == bang.getParent();
    }

    /**
     * Chiều cao lớn nhất của bảng nằm trong trang cuộn được. Bảng ở cuối
     * trang: cuộn trang tới cuối thì cả khung chứa bảng vừa vùng nhìn, nên
     * tiêu đề cột và các nút luôn nhìn thấy khi cuộn trong bảng. Bảng ở
     * giữa trang: giữ {@code prefHeight} trong FXML.
     */
    private static double caoToiDa(TableView<?> bang, ScrollPane trang) {
        if (!oCuoiTrang(bang, trang)) {
            double pref = (double) bang.getProperties().get(PREF_KHAI_BAO);
            return pref > 0 ? pref : Double.MAX_VALUE;
        }
        Region khung = (Region) bang.getParent();
        double phanKhac = khung.prefHeight(khung.getWidth())
                - Math.max(bang.getMinHeight(), bang.prefHeight(-1));
        Insets le = ((Region) trang.getContent()).getInsets();
        return Math.floor(trang.getViewportBounds().getHeight() - phanKhac
                - le.getTop() - le.getBottom());
    }

    /**
     * Lăn chuột xuống trên bảng ở cuối trang: cuộn trang cho hết trước rồi
     * mới cuộn trong bảng, để không kẹt giữa hai thanh cuộn. Lăn lên thì
     * JavaFX đã cuộn trong bảng trước rồi tới trang.
     */
    private static void cuonTrangTruoc(ScrollPane trang, TableView<?> bang,
            ScrollEvent suKien) {
        double an = trang.getContent().getLayoutBounds().getHeight()
                - trang.getViewportBounds().getHeight();
        if (suKien.getDeltaY() >= 0 || an <= 1
                || trang.getVvalue() >= trang.getVmax()
                || !oCuoiTrang(bang, trang)) {
            return;
        }
        trang.setVvalue(Math.min(trang.getVmax(),
                trang.getVvalue() - suKien.getDeltaY() / an));
        suKien.consume();
    }

    /**
     * Không đọc được dữ liệu: bảng ghi {@link #CHUA_TAI_DUOC} thay cho câu
     * "Chưa có…", tới khi gọi {@link #daTai}. Nơi gọi tự xóa các dòng cũ.
     *
     * @param bang bảng vừa đọc hỏng
     */
    public static void chuaTaiDuoc(TableView<?> bang) {
        chuaTaiDuoc(bang, CHUA_TAI_DUOC);
    }

    /**
     * Như {@link #chuaTaiDuoc(TableView)}, cho màn không có nút "Tải lại".
     *
     * @param bang bảng vừa đọc hỏng
     * @param cau câu ghi trong bảng, có nói cách thử lại
     */
    public static void chuaTaiDuoc(TableView<?> bang, String cau) {
        if (!chuaTai(bang)) {
            bang.getProperties().put(CAU_TRONG_CU,
                    Optional.ofNullable(bang.getPlaceholder()));
        }
        bang.setPlaceholder(new Label(cau));
    }

    /**
     * Đã đọc được dữ liệu: trả lại câu báo bảng trống của màn hình.
     *
     * @param bang bảng vừa đọc xong
     */
    public static void daTai(TableView<?> bang) {
        if (bang.getProperties().remove(CAU_TRONG_CU)
                instanceof Optional<?> cu) {
            bang.setPlaceholder((Node) cu.orElse(null));
        }
    }

    /**
     * Lần đọc gần nhất của bảng có hỏng không.
     *
     * @param bang bảng cần xem
     * @return {@code true} khi bảng đang ghi câu chưa tải được
     */
    public static boolean chuaTai(TableView<?> bang) {
        return bang.getProperties().containsKey(CAU_TRONG_CU);
    }

    /**
     * Thay các dòng của bảng mà giữ dòng đang chọn (so theo khóa) và chỗ
     * đang cuộn, dùng khi lưu hoặc tải lại. Dòng đang chọn không còn trong
     * danh sách mới thì bỏ chọn.
     *
     * @param bang bảng
     * @param danhSach các dòng mới
     * @param khoa khóa của một dòng, vd mã hộ
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void napGiuCho(TableView<S> bang,
            List<? extends S> danhSach, Function<S, ?> khoa) {
        S dangChon = bang.getSelectionModel().getSelectedItem();
        Object khoaCu = dangChon == null ? null : khoa.apply(dangChon);
        int soCu = bang.getItems().size();
        IndexedCell<?> dau = dongDau(bang);
        int dongDau = dau == null ? 0 : dau.getIndex();
        bang.getItems().setAll(danhSach);
        bang.getSelectionModel().clearSelection();
        bang.scrollTo(dongDauSauNap(soCu, danhSach.size(), dongDau));
        if (khoaCu != null) {
            chonDong(bang, s -> khoaCu.equals(khoa.apply(s)));
        }
    }

    /**
     * Màn danh sách và chi tiết: chưa chọn dòng nào thì chọn dòng đầu, để
     * phần chi tiết không để trống khi mở màn.
     *
     * @param bang bảng danh sách
     */
    public static void chonDongDau(TableView<?> bang) {
        if (!bang.getItems().isEmpty()
                && bang.getSelectionModel().getSelectedIndex() < 0) {
            bang.getSelectionModel().select(0);
        }
    }

    /**
     * Dòng ở trên cùng sau khi nạp lại: giữ chỗ đang cuộn khi danh sách
     * chỉ hơn kém một dòng (vừa lưu, vừa tải lại); danh sách khác hẳn (vừa
     * gõ chữ tìm kiếm) thì xem từ đầu.
     *
     * @param soCu số dòng trước khi nạp
     * @param soMoi số dòng sau khi nạp
     * @param dongDau dòng đang ở trên cùng
     * @return vị trí dòng cần đưa lên trên cùng
     */
    static int dongDauSauNap(int soCu, int soMoi, int dongDau) {
        return Math.abs(soCu - soMoi) <= 1
                ? Math.max(0, Math.min(dongDau, soMoi - 1)) : 0;
    }

    /**
     * Chọn dòng đầu tiên khớp điều kiện và cuộn tới nếu dòng đang khuất.
     *
     * @param bang bảng
     * @param dieuKien điều kiện của dòng cần chọn
     * @param <S> kiểu dòng của bảng
     * @return {@code false} khi không có dòng nào khớp
     */
    public static <S> boolean chonDong(TableView<S> bang,
            Predicate<S> dieuKien) {
        for (int i = 0; i < bang.getItems().size(); i++) {
            if (dieuKien.test(bang.getItems().get(i))) {
                bang.getSelectionModel().clearAndSelect(i);
                IndexedCell<?> dau = dongDau(bang);
                IndexedCell<?> cuoi = khungDong(bang) == null ? null
                        : khungDong(bang).getLastVisibleCell();
                if (dau == null || cuoi == null || i < dau.getIndex()
                        || i > cuoi.getIndex()) {
                    bang.scrollTo(i);
                }
                return true;
            }
        }
        return false;
    }

    private static IndexedCell<?> dongDau(TableView<?> bang) {
        VirtualFlow<?> khung = khungDong(bang);
        return khung == null ? null : khung.getFirstVisibleCell();
    }

    private static VirtualFlow<?> khungDong(TableView<?> bang) {
        return bang.lookup(".virtual-flow") instanceof VirtualFlow<?> khung
                ? khung : null;
    }
}
