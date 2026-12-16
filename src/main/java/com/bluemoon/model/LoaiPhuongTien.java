package com.bluemoon.model;

/** Loại phương tiện theo cột {@code phuong_tien.loai} (US-024). */
public enum LoaiPhuongTien {

    /** Xe máy. */
    XE_MAY("Xe máy"),
    /** Ô tô. */
    O_TO("Ô tô");

    private final String ten;

    LoaiPhuongTien(String ten) {
        this.ten = ten;
    }

    /**
     * Tên hiển thị tiếng Việt có dấu.
     *
     * @return tên loại xe
     */
    public String getTen() {
        return ten;
    }

    @Override
    public String toString() {
        return ten;
    }
}
