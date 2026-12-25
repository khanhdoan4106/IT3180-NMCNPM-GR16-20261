package com.bluemoon.model;

/**
 * Dịch vụ thu hộ (US-025). Tên hằng là giá trị cột {@code loai_dich_vu}
 * trong tệp CSV (giả định 69); mỗi dịch vụ ứng với một khoản thu
 * {@code THU_HO} trong bảng {@code khoan_phi}.
 */
public enum LoaiDichVuThuHo {

    /** Tiền điện. */
    DIEN("Thu hộ tiền điện", "Tiền điện"),
    /** Tiền nước. */
    NUOC("Thu hộ tiền nước", "Tiền nước"),
    /** Tiền internet. */
    INTERNET("Thu hộ tiền internet", "Tiền internet");

    /** Tên gọi chung ba khoản, dùng cho mọi chữ người dùng đọc. */
    public static final String TEN_CHUNG = "Tiền điện, nước, internet";

    private final String tenKhoanThu;
    private final String tenHienThi;

    LoaiDichVuThuHo(String tenKhoanThu, String tenHienThi) {
        this.tenKhoanThu = tenKhoanThu;
        this.tenHienThi = tenHienThi;
    }

    /**
     * Tên khoản thu lưu trong CSDL ({@code khoan_phi.ten}), chỉ dùng để
     * đối chiếu, không hiện cho người dùng.
     *
     * @return tên khoản thu
     */
    public String getTenKhoanThu() {
        return tenKhoanThu;
    }

    /** @return tên người dùng đọc, vd "Tiền điện" */
    public String getTenHienThi() {
        return tenHienThi;
    }

    /**
     * Tên khoản thu để hiện trên màn, tệp Excel và bản in.
     *
     * @param tenLuu tên trong {@code khoan_phi}
     * @return tên hiển thị; khoản khác giữ nguyên tên
     */
    public static String tenHienThi(String tenLuu) {
        for (LoaiDichVuThuHo dichVu : values()) {
            if (dichVu.tenKhoanThu.equals(tenLuu)) {
                return dichVu.tenHienThi;
            }
        }
        return tenLuu;
    }
}
