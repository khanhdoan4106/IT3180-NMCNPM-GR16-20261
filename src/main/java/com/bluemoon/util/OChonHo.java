package com.bluemoon.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Popup;
import javafx.stage.Screen;
import javafx.util.StringConverter;

/**
 * Ô chọn hộ gõ tìm được (ui.md): gõ mã căn hộ hoặc tên chủ hộ thì danh
 * sách lọc ngay, không phân biệt hoa thường và dấu (giả định 40).
 *
 * <p>Quy tắc chống nhầm hộ: ô chỉ có giá trị khi chữ đang hiện đúng là hộ
 * đó. Sửa một chữ là coi như chưa chọn hộ, không giữ ngầm hộ cũ.
 *
 * @param <T> kiểu của hộ trong ô chọn
 */
public final class OChonHo<T> {

    private static final double CAO_DONG = 38;
    private static final int SO_DONG_HIEN = 7;
    /** Bấm mũi tên khi danh sách đang mở thì đóng, không mở lại ngay. */
    private static final long VUA_DONG = 250;

    private final ComboBox<T> o;
    private final TextField oGo;
    private final Function<T, String> ma;
    private final Function<T, String> ten;
    private final Popup cua = new Popup();
    private final ListView<T> danhSach = new ListView<>();
    /** Mục đầu danh sách để thôi lọc theo hộ; null khi phải chọn hộ. */
    private final String mucTatCa;
    private boolean dangDat;
    private long dongLuc;

    private OChonHo(ComboBox<T> o, Function<T, String> ma,
            Function<T, String> ten, String mucTatCa) {
        this.mucTatCa = mucTatCa;
        this.o = o;
        this.oGo = o.getEditor();
        this.ma = ma;
        this.ten = ten;
    }

    /**
     * Biến ô chọn hộ thành ô gõ tìm được, chữ hiện dạng "A0601 – Nguyễn
     * Thị Lan".
     *
     * @param o ô chọn hộ
     * @param ma cách lấy mã căn hộ
     * @param ten cách lấy tên chủ hộ
     * @param <T> kiểu của hộ
     */
    public static <T> void gan(ComboBox<T> o, Function<T, String> ma,
            Function<T, String> ten) {
        new OChonHo<>(o, ma, ten, null).batDau();
    }

    /**
     * Như {@link #gan}, dùng làm bộ lọc không bắt buộc: danh sách có thêm
     * mục đầu để thôi lọc, ô trống nghĩa là mọi hộ.
     *
     * @param o ô chọn hộ
     * @param ma cách lấy mã căn hộ
     * @param ten cách lấy tên chủ hộ
     * @param mucTatCa tên mục đầu, vd "Mọi hộ"
     * @param <T> kiểu của hộ
     */
    public static <T> void ganBoLoc(ComboBox<T> o, Function<T, String> ma,
            Function<T, String> ten, String mucTatCa) {
        o.setPromptText(mucTatCa);
        new OChonHo<>(o, ma, ten, mucTatCa).batDau();
    }

    private void batDau() {
        o.setConverter(new StringConverter<>() {
            @Override
            public String toString(T ho) {
                return hien(ho, ma, ten);
            }

            @Override
            public T fromString(String chu) {
                return hoDungChu(chu, o.getValue(), o.getItems(), ma, ten);
            }
        });
        o.setEditable(true);
        danhSach.getStyleClass().add("danh-sach-ho");
        danhSach.setFocusTraversable(false);
        danhSach.setFixedCellSize(CAO_DONG);
        danhSach.setPlaceholder(new Label("Không tìm thấy hộ phù hợp."));
        danhSach.setCellFactory(ds -> new ListCell<>() {
            @Override
            protected void updateItem(T ho, boolean trong) {
                super.updateItem(ho, trong);
                setText(trong ? null
                        : ho == null ? mucTatCa : hien(ho, ma, ten));
            }
        });
        // Bấm chuột chọn hộ mà ô gõ vẫn giữ con trỏ.
        danhSach.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (dongTai(e) != null) {
                e.consume();
            }
        });
        danhSach.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            ListCell<?> dong = dongTai(e);
            if (dong != null && !dong.isEmpty()) {
                e.consume();
                chon(danhSach.getItems().get(dong.getIndex()));
            }
        });
        cua.getContent().add(danhSach);
        cua.setAutoHide(true);
        cua.setConsumeAutoHidingEvents(false);
        cua.setOnHidden(e -> dongLuc = System.currentTimeMillis());
        oGo.textProperty().addListener((ob, cu, moi) -> khiDoiChu(moi));
        o.focusedProperty().addListener((ob, cu, moi) -> khiDoiTieuDiem(moi));
        o.addEventFilter(KeyEvent.KEY_PRESSED, this::khiNhanPhim);
        o.addEventFilter(MouseEvent.MOUSE_PRESSED, this::khiBamChuot);
    }

    /** Chữ đổi: hộ đang chọn chỉ còn giữ khi chữ vẫn đúng là hộ đó. */
    private void khiDoiChu(String chu) {
        if (dangDat) {
            return;
        }
        T dung = hoDungChu(chu, o.getValue(), o.getItems(), ma, ten);
        if (dung != o.getValue()) {
            dangDat = true;
            try {
                // Đặt giá trị trống thì JavaFX xóa luôn chữ đang gõ.
                int conTro = oGo.getCaretPosition();
                o.setValue(dung);
                if (!chu.equals(oGo.getText())) {
                    oGo.setText(chu);
                    oGo.positionCaret(conTro);
                }
            } finally {
                dangDat = false;
            }
        }
        if (o.isFocused() && dung == null) {
            moDanhSach(chu);
        }
    }

    private void khiDoiTieuDiem(boolean dangCo) {
        if (dangCo) {
            return;
        }
        cua.hide();
        // Chuyển sang cửa sổ khác thì giữ nguyên chữ đang gõ dở.
        if (o.getScene() == null || !o.getScene().getWindow().isFocused()
                || o.getValue() != null || oGo.getText().isEmpty()) {
            return;
        }
        T dungMa = hoDungMa(oGo.getText(), o.getItems(), ma);
        if (dungMa != null) {
            chon(dungMa);
        } else {
            // Rời ô mà chưa chọn hộ nào: trả ô về trống cho khỏi nhầm.
            oGo.setText("");
        }
    }

    /** Chuột bấm trong danh sách đang mở cũng chuyển tới ô này. */
    private boolean tuDanhSach(Event e) {
        return !(e.getTarget() instanceof Node nut)
                || nut.getScene() != o.getScene();
    }

    private void khiBamChuot(MouseEvent e) {
        if (tuDanhSach(e)) {
            return;
        }
        boolean muiTen = trongMuiTen(e);
        if (muiTen) {
            // Dùng danh sách riêng thay danh sách sẵn có của JavaFX.
            e.consume();
        }
        // Mở danh sách trước khi ô có tiêu điểm thì gõ chữ không vào ô.
        o.requestFocus();
        if (o.isDisabled() || cua.isShowing() || muiTen
                && System.currentTimeMillis() - dongLuc < VUA_DONG) {
            return;
        }
        if (o.getValue() != null || oGo.getText().isEmpty()) {
            // Gõ là thay hẳn hộ đang chọn.
            Platform.runLater(oGo::selectAll);
        }
        moDanhSach(o.getValue() == null ? oGo.getText() : "");
    }

    private void khiNhanPhim(KeyEvent e) {
        KeyCode phim = e.getCode();
        if (phim == KeyCode.DOWN || phim == KeyCode.UP
                || phim == KeyCode.F4) {
            e.consume();
            if (e.getTarget() != o) {
                // JavaFX gửi lại phím cho phần gõ chữ của ô: đã xử lý rồi.
                return;
            }
            if (!cua.isShowing()) {
                moDanhSach(o.getValue() == null ? oGo.getText() : "");
            } else if (phim == KeyCode.F4) {
                cua.hide();
            } else {
                int so = danhSach.getItems().size();
                int toi = danhSach.getSelectionModel().getSelectedIndex()
                        + (phim == KeyCode.DOWN ? 1 : -1);
                toSang(Math.max(0, Math.min(so - 1, toi)));
            }
        } else if (phim == KeyCode.ENTER && cua.isShowing()) {
            e.consume();
            T ho = danhSach.getSelectionModel().getSelectedItem();
            if (ho != null || danhSach.getSelectionModel()
                    .getSelectedIndex() >= 0) {
                chon(ho);
            }
        } else if (phim == KeyCode.ESCAPE && cua.isShowing()) {
            e.consume();
            cua.hide();
        }
    }

    private void chon(T ho) {
        dangDat = true;
        try {
            o.setValue(ho);
            String chu = hien(ho, ma, ten);
            if (!chu.equals(oGo.getText())) {
                oGo.setText(chu);
            }
            oGo.positionCaret(chu.length());
        } finally {
            dangDat = false;
        }
        cua.hide();
    }

    private void moDanhSach(String chu) {
        if (o.getScene() == null) {
            return;
        }
        List<T> khop = new ArrayList<>(loc(o.getItems(), chu, ma, ten));
        if (mucTatCa != null && chu.isBlank()) {
            khop.add(0, null);
        }
        danhSach.getItems().setAll(khop);
        double rong = o.getWidth();
        double cao = Math.max(1, Math.min(SO_DONG_HIEN, khop.size()))
                * CAO_DONG + 4;
        danhSach.setPrefSize(rong, cao);
        danhSach.setMinWidth(rong);
        toSang(khop.isEmpty() ? -1
                : Math.max(0, khop.indexOf(o.getValue())));
        if (!cua.isShowing()) {
            cua.getScene().getStylesheets().setAll(
                    o.getScene().getStylesheets());
        }
        Bounds b = o.localToScreen(o.getBoundsInLocal());
        Rectangle2D may = Screen.getScreensForRectangle(b.getMinX(),
                b.getMinY(), 1, 1).stream().findFirst()
                .orElse(Screen.getPrimary()).getVisualBounds();
        // Hết chỗ ở dưới thì mở lên trên, không đè lên ô đang gõ.
        double y = b.getMaxY() + 2 + cao > may.getMaxY()
                ? b.getMinY() - 2 - cao : b.getMaxY() + 2;
        if (cua.isShowing()) {
            cua.sizeToScene();
            cua.setY(y);
        } else {
            cua.show(o, b.getMinX(), y);
        }
    }

    private void toSang(int viTri) {
        if (viTri < 0) {
            danhSach.getSelectionModel().clearSelection();
            return;
        }
        danhSach.getSelectionModel().clearAndSelect(viTri);
        danhSach.scrollTo(Math.max(0, viTri - SO_DONG_HIEN + 1));
    }

    private static ListCell<?> dongTai(MouseEvent e) {
        Node nut = e.getPickResult().getIntersectedNode();
        while (nut != null && !(nut instanceof ListCell<?>)) {
            nut = nut.getParent();
        }
        return (ListCell<?>) nut;
    }

    private static boolean trongMuiTen(MouseEvent e) {
        Node nut = e.getPickResult().getIntersectedNode();
        while (nut != null && !(nut instanceof ComboBox<?>)) {
            if (nut.getStyleClass().contains("arrow-button")) {
                return true;
            }
            nut = nut.getParent();
        }
        return false;
    }

    /** Chữ hiện của một hộ, rỗng khi {@code null}. */
    static <T> String hien(T ho, Function<T, String> ma,
            Function<T, String> ten) {
        return ho == null ? "" : ma.apply(ho) + " – " + ten.apply(ho);
    }

    /**
     * Các hộ có mã căn hộ hoặc tên chủ hộ chứa chữ đang gõ.
     *
     * @param cacHo mọi hộ của ô chọn
     * @param chu chữ đang gõ, trống thì lấy tất cả
     */
    static <T> List<T> loc(Collection<T> cacHo, String chu,
            Function<T, String> ma, Function<T, String> ten) {
        return cacHo.stream().filter(ho -> TimKiem.khop(
                hien(ho, ma, ten), chu)).toList();
    }

    /**
     * Hộ mà chữ trong ô đang chỉ đúng tới; không đúng hẳn hộ nào, hoặc
     * hai hộ cùng chữ hiện mà chưa chọn hộ nào trong đó, thì {@code null}.
     *
     * @param chu chữ trong ô
     * @param dangChon hộ đang chọn, có thể {@code null}
     */
    static <T> T hoDungChu(String chu, T dangChon, Collection<T> cacHo,
            Function<T, String> ma, Function<T, String> ten) {
        if (chu == null || chu.isBlank()) {
            return null;
        }
        if (dangChon != null && hien(dangChon, ma, ten).equals(chu)) {
            return dangChon;
        }
        return duyNhat(cacHo.stream()
                .filter(ho -> hien(ho, ma, ten).equals(chu)).toList());
    }

    /** Hộ duy nhất có đúng mã căn hộ vừa gõ, vd "a0601". */
    static <T> T hoDungMa(String chu, Collection<T> cacHo,
            Function<T, String> ma) {
        String gon = chu.strip();
        return duyNhat(cacHo.stream()
                .filter(ho -> ma.apply(ho).equalsIgnoreCase(gon)).toList());
    }

    private static <T> T duyNhat(List<T> cacHo) {
        return cacHo.size() == 1 ? cacHo.get(0) : null;
    }
}
