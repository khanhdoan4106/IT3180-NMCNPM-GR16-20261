package com.bluemoon.model;

/**
 * Loại biến động nhân khẩu, khớp cột {@code bien_dong_nhan_khau.loai}.
 */
public enum LoaiBienDong {
    CHUYEN_DEN("Chuyển đến"),
    CHUYEN_DI("Chuyển đi"),
    TAM_TRU("Tạm trú"),
    TAM_VANG("Tạm vắng"),
    DOI_CHU_HO("Đổi chủ hộ");

    private final String nhan;

    LoaiBienDong(String nhan) {
        this.nhan = nhan;
    }

    /** Nhãn tiếng Việt hiển thị trên giao diện. */
    public String getNhan() {
        return nhan;
    }

    /** Tìm loại biến động theo mã lưu trong CSDL. */
    public static LoaiBienDong tuMa(String ma) {
        for (LoaiBienDong loai : values()) {
            if (loai.name().equals(ma)) {
                return loai;
            }
        }
        throw new IllegalArgumentException(
                "Loại biến động không hợp lệ: " + ma);
    }

    @Override
    public String toString() {
        return nhan;
    }
}