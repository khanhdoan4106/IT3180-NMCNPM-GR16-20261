package com.bluemoon.util;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import javafx.collections.ObservableList;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/**
 * Các {@link VungMoc} của một biểu đồ: nền nằm dưới cột, vùng bấm nằm trên
 * và rộng hết khoảng của mốc nên dễ trúng hơn bấm đúng cột.
 */
final class CacVungMoc {

    /** Nền của nhóm đang rê chuột, nằm dưới cột nên không đổi màu cột. */
    private static final PseudoClass RE = PseudoClass.getPseudoClass("re");

    private static final Duration CHO_HIEN_SO = Duration.millis(200);

    private final Map<String, Region> cacNen = new LinkedHashMap<>();
    private final Map<String, Region> cacVung = new LinkedHashMap<>();

    /** Thay toàn bộ vùng cũ. Gọi sau khi biểu đồ đã có cột mới. */
    void dat(ObservableList<Node> phan, Map<String, VungMoc> theoMoc) {
        phan.removeAll(cacNen.values());
        phan.removeAll(cacVung.values());
        cacNen.clear();
        cacVung.clear();
        theoMoc.forEach((moc, vung) -> {
            Region nen = tao("nen-moc", vung);
            Region mien = taoVungBam(vung);
            mien.hoverProperty().addListener((o, cu, re) ->
                    nen.pseudoClassStateChanged(RE, re));
            cacNen.put(moc, nen);
            cacVung.put(moc, mien);
        });
        phan.addAll(0, cacNen.values());
        phan.addAll(cacVung.values());
    }

    private static Region tao(String lop, VungMoc vung) {
        Region mien = new Region();
        mien.setManaged(false);
        mien.setMouseTransparent(true);
        mien.getStyleClass().add(lop);
        if (!vung.lop().isBlank()) {
            mien.getStyleClass().addAll(vung.lop().split(" "));
        }
        return mien;
    }

    private static Region taoVungBam(VungMoc vung) {
        Region mien = tao("vung-moc", vung);
        mien.setMouseTransparent(false);
        mien.setPickOnBounds(true);
        mien.setAccessibleText(vung.chuThich().replace('\n', ','));
        Tooltip chu = new Tooltip(vung.chuThich());
        chu.setShowDelay(CHO_HIEN_SO);
        Tooltip.install(mien, chu);
        if (vung.khiBam() != null) {
            mien.getStyleClass().add("bam-duoc");
            mien.setFocusTraversable(true);
            mien.setAccessibleRole(AccessibleRole.BUTTON);
            mien.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY) {
                    vung.khiBam().run();
                }
            });
            mien.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER
                        || e.getCode() == KeyCode.SPACE) {
                    e.consume();
                    vung.khiBam().run();
                }
            });
        }
        return mien;
    }

    /** Vùng bấm của một mốc, {@code null} khi mốc không có vùng. */
    Region vung(String moc) {
        return cacVung.get(moc);
    }

    /** Đặt vị trí mọi vùng theo khung của từng mốc. */
    void xep(Function<String, Bounds> khung) {
        cacNen.forEach((moc, mien) -> dat(mien, khung.apply(moc)));
        cacVung.forEach((moc, mien) -> dat(mien, khung.apply(moc)));
    }

    private static void dat(Region mien, Bounds khung) {
        mien.resizeRelocate(khung.getMinX(), khung.getMinY(),
                khung.getWidth(), khung.getHeight());
    }
}
