package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Thông tin tóm tắt của một hộ gia đình trên màn tra cứu phí (US-010).
 *
 * @param hoId định danh hộ gia đình
 * @param maCanHo mã căn hộ
 * @param tenChuHo họ tên chủ hộ
 * @param dangO {@code true} nếu hộ đang ở, {@code false} nếu đã chuyển đi
 * @param soKhoanNo số khoản bắt buộc chưa đóng có số tiền lớn hơn 0
 * @param tongNo tổng công nợ bắt buộc chưa đóng (đơn vị: đồng)
 */
public record HoTraCuuPhi(
        int hoId,
        String maCanHo,
        String tenChuHo,
        boolean dangO,
        int soKhoanNo,
        BigDecimal tongNo) {
}