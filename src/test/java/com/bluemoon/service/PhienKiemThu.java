package com.bluemoon.service;

import com.bluemoon.model.NguoiDung;

/** Cho kiểm thử ngoài gói đặt người dùng đang đăng nhập. */
public final class PhienKiemThu {

    private PhienKiemThu() {
    }

    /**
     * Đăng nhập thẳng, không kiểm mật khẩu.
     *
     * @param nguoiDung người dùng của phiên
     */
    public static void batDau(NguoiDung nguoiDung) {
        PhienDangNhap.batDau(nguoiDung);
    }

    /** Bỏ phiếu chưa rõ còn giữ từ kiểm thử trước. */
    public static void quenPhieuChuaRo() {
        PhieuThuService.quenPhieuChuaRo();
    }
}
