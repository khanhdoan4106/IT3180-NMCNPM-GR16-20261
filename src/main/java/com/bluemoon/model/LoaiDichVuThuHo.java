package com.bluemoon.model;

/**
 * Dịch vụ thu hộ (US-025). Tên hằng là giá trị cột {@code loai_dich_vu}
 * trong tệp CSV (giả định 69); mỗi dịch vụ ứng với một khoản thu
 * {@code THU_HO} trong bảng {@code khoan_phi}.
 */
public enum LoaiDichVuThuHo {

    /** Tiền điện. */
    DIEN("Thu hộ tiền điện"),
    /** Tiền nước. */
    NUOC("Thu hộ tiền nước"),
    /** Tiền internet. */
    INTERNET("Thu hộ tiền internet");

    private final String tenKhoanThu;

    LoaiDichVuThuHo(String tenKhoanThu) {
        this.tenKhoanThu = tenKhoanThu;
    }

    /**
     * Tên khoản thu tương ứng trong danh mục ({@code khoan_phi.ten}).
     *
     * @return tên khoản thu
     */
    public String getTenKhoanThu() {
        return tenKhoanThu;
    }
}
