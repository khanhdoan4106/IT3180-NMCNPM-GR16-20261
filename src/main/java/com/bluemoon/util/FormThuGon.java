package com.bluemoon.util;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;

/**
 * Form thêm, sửa nằm trên danh sách và thu gọn sẵn, để mở màn là thấy danh
 * sách (ui.md, mục Bố cục). Lúc thu gọn, hàng tiêu đề có nút mở form; lúc
 * mở, nút đó nhường chỗ cho nút lưu, nên màn luôn có một nút chính.
 */
public final class FormThuGon {

    private static final String NUT_CHINH = "nut-chinh";

    private final Node khung;
    private final Button nutMo;
    private final Button nutLuu;
    private final ScrollPane cuon;

    /**
     * Gắn quy tắc thu gọn cho form, form đang thu gọn.
     *
     * @param khung khung chứa form
     * @param nutMo nút mở form ở hàng tiêu đề
     * @param nutLuu nút lưu ở hàng tiêu đề
     * @param cuon vùng cuộn của màn, form nằm ở đầu
     */
    public FormThuGon(Node khung, Button nutMo, Button nutLuu,
            ScrollPane cuon) {
        this.khung = khung;
        this.nutMo = nutMo;
        this.nutLuu = nutLuu;
        this.cuon = cuon;
        for (Node n : new Node[] {khung, nutMo, nutLuu}) {
            n.managedProperty().bind(n.visibleProperty());
        }
        nutMo.getStyleClass().add(NUT_CHINH);
        dat(false);
    }

    /**
     * Mở form, cuộn tới form và đặt con trỏ.
     *
     * @param oDau ô nhận con trỏ
     */
    public void mo(Node oDau) {
        dat(true);
        cuon.setVvalue(cuon.getVmin());
        oDau.requestFocus();
    }

    /** Thu form lại sau khi lưu xong hoặc hủy. */
    public void thu() {
        dat(false);
    }

    private void dat(boolean mo) {
        khung.setVisible(mo);
        nutLuu.setVisible(mo);
        nutMo.setVisible(!mo);
    }
}
