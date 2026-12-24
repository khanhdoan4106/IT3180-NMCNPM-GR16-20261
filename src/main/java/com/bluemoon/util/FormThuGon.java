package com.bluemoon.util;

import javafx.scene.Node;
import javafx.scene.control.ScrollPane;

/**
 * Form thêm, sửa nằm trên danh sách và thu gọn sẵn, để mở màn là thấy danh
 * sách (ui.md, mục Bố cục). Lúc thu gọn, hàng tiêu đề có nút mở form; lúc
 * mở, nút đó nhường chỗ cho nút lưu, nên màn luôn có một nút chính.
 */
public final class FormThuGon {

    private final Node khung;
    private final Node ketForm;
    private final Node ketDanhSach;
    private final ScrollPane cuon;

    /**
     * Gắn quy tắc thu gọn cho form, form đang thu gọn.
     *
     * @param khung khung chứa form
     * @param ketForm thanh kết khi form mở: nút hủy, nút lưu
     * @param ketDanhSach thanh kết khi form thu: nút của dòng đang chọn,
     *                    nút mở form
     * @param cuon vùng cuộn của màn, form nằm ở đầu
     */
    public FormThuGon(Node khung, Node ketForm, Node ketDanhSach,
            ScrollPane cuon) {
        this.khung = khung;
        this.ketForm = ketForm;
        this.ketDanhSach = ketDanhSach;
        this.cuon = cuon;
        for (Node n : new Node[] {khung, ketForm, ketDanhSach}) {
            n.managedProperty().bind(n.visibleProperty());
        }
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
        ketForm.setVisible(mo);
        ketDanhSach.setVisible(!mo);
    }
}
