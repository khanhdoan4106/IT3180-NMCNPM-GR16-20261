package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Dòng tóm tắt công nợ của một hộ trên màn Thông báo phí (US-015).
 *
 * @param hoId mã hộ gia đình
 * @param maCanHo mã căn hộ
 * @param tenChuHo họ tên chủ hộ
 * @param dangO {@code true} nếu hộ đang ở
 * @param soKhoanThangNay số khoản chưa đóng của tháng đang chọn
 * @param tienThangNay tổng tiền chưa đóng của tháng đang chọn
 * @param soKhoanNoTruoc số khoản tháng trước còn nợ
 * @param tienNoTruoc tổng tiền tháng trước còn nợ
 * @param tongCanDong tổng số tiền cần đóng
 */
public record HoThongBaoPhi(
        int hoId,
        String maCanHo,
        String tenChuHo,
        boolean dangO,
        int soKhoanThangNay,
        BigDecimal tienThangNay,
        int soKhoanNoTruoc,
        BigDecimal tienNoTruoc,
        BigDecimal tongCanDong) {
}
