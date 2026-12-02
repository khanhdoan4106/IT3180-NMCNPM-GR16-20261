package com.bluemoon.model;

/** Hình thức thanh toán của phiếu thu (US-012, cột phieu_thu.hinh_thuc). */
public enum HinhThucThanhToan {

    /** Nộp tiền mặt. */
    TIEN_MAT("Tiền mặt"),
    /** Chuyển khoản. */
    CHUYEN_KHOAN("Chuyển khoản");

    private final String nhan;

    HinhThucThanhToan(String nhan) {
        this.nhan = nhan;
    }

    /**
     * Nhãn tiếng Việt hiển thị.
     *
     * @return vd "Tiền mặt"
     */
    public String getNhan() {
        return nhan;
    }
}
