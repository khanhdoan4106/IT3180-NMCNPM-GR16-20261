package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Tổng hợp nợ phí bắt buộc theo hộ (US-017).
 *
 * @param hoId mã hộ gia đình
 * @param maCanHo mã căn hộ
 * @param tenChuHo họ tên chủ hộ
 * @param soThangNo số tháng đã chốt còn ít nhất một khoản chưa thu
 * @param tongTienNo tổng số tiền còn nợ
 * @param dangO {@code false} khi hộ đã chuyển đi
 */
public record HoNoDong(
        int hoId,
        String maCanHo,
        String tenChuHo,
        int soThangNo,
        BigDecimal tongTienNo,
        boolean dangO) {
}
