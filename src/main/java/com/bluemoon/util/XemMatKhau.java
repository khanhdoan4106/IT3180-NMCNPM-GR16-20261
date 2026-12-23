package com.bluemoon.util;

import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.skin.TextFieldSkin;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

/**
 * Nút con mắt ở cuối ô mật khẩu (ui.md): bấm để xem chữ đang gõ, bấm lần
 * nữa để ẩn. Mặc định ẩn; đổi tab hoặc ô bị xóa trống thì ẩn lại, mở màn
 * khác thì ô mới luôn ẩn. Nút không nhận tiêu điểm nên Tab đi thẳng từ ô
 * này sang ô kế tiếp.
 */
final class XemMatKhau {

    /** Bề rộng chỗ của nút, bằng lề phải của ô trong CSS. */
    private static final double RONG_NUT = 40;
    private static final double CANH_BIEU_TUONG = 20;
    private static final String DANG_HIEN = "bluemoon.hien-mat-khau";

    private XemMatKhau() {
    }

    /**
     * Gắn nút con mắt cho một ô mật khẩu.
     *
     * @param o ô mật khẩu
     */
    static void gan(PasswordField o) {
        dat(o, false);
        o.textProperty().addListener((ob, cu, moi) -> {
            if (moi == null || moi.isEmpty()) {
                an(o);
            }
        });
    }

    /** Ẩn lại chữ của ô nếu đang hiện. */
    static void an(PasswordField o) {
        if (dangHien(o)) {
            dat(o, false);
        }
    }

    private static boolean dangHien(PasswordField o) {
        return Boolean.TRUE.equals(o.getProperties().get(DANG_HIEN));
    }

    /** Cách vẽ chữ chỉ đọc một lần lúc tạo skin nên đổi là thay skin. */
    private static void dat(PasswordField o, boolean hien) {
        o.getProperties().put(DANG_HIEN, hien);
        o.setSkin(new KieuVe(o));
    }

    /** Skin của ô chữ, thêm nút con mắt ở lề phải. */
    private static final class KieuVe extends TextFieldSkin {

        private final StackPane nut;

        KieuVe(PasswordField o) {
            super(o);
            boolean hien = dangHien(o);
            Node hinh = BieuTuong.tao(hien ? BieuTuong.MAT_GACH
                    : BieuTuong.MAT, CANH_BIEU_TUONG);
            nut = new StackPane(hinh);
            nut.getStyleClass().add("nut-xem-mat-khau");
            nut.setManaged(false);
            String moTa = hien ? "Ẩn mật khẩu" : "Hiện mật khẩu";
            nut.setAccessibleRole(AccessibleRole.BUTTON);
            nut.setAccessibleText(moTa);
            Tooltip.install(nut, new Tooltip(moTa));
            // Bấm nút không làm con trỏ trong ô nhảy chỗ.
            nut.addEventHandler(MouseEvent.ANY, e -> {
                if (e.getEventType() == MouseEvent.MOUSE_CLICKED
                        && e.getButton() == MouseButton.PRIMARY) {
                    int neo = o.getAnchor();
                    int conTro = o.getCaretPosition();
                    dat(o, !hien);
                    if (!o.isFocused()) {
                        o.requestFocus();
                    }
                    o.selectRange(neo, conTro);
                }
                if (e.getEventType() != MouseEvent.MOUSE_MOVED) {
                    e.consume();
                }
            });
            getChildren().add(nut);
        }

        @Override
        protected String maskText(String chu) {
            return dangHien((PasswordField) getSkinnable()) ? chu
                    : super.maskText(chu);
        }

        @Override
        protected void layoutChildren(double x, double y, double rong,
                double cao) {
            super.layoutChildren(x, y, rong, cao);
            nut.resizeRelocate(getSkinnable().getWidth() - RONG_NUT, 0,
                    RONG_NUT, getSkinnable().getHeight());
        }
    }
}
