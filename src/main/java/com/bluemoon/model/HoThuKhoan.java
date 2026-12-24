package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tình hình nộp một khoản thu của một hộ (US-019).
 *
 * @param maCanHo mã căn hộ
 * @param tenChuHo họ tên chủ hộ
 * @param phaiNop số tiền phải nộp; {@code null} với khoản tự nguyện
 * @param daNop số tiền trên các phiếu chưa hủy
 * @param ngayNop lần nộp gần nhất; {@code null} khi chưa nộp
 */
public record HoThuKhoan(
        String maCanHo,
        String tenChuHo,
        BigDecimal phaiNop,
        BigDecimal daNop,
        LocalDateTime ngayNop) {

    /**
     * Hộ đã có phiếu thu chưa hủy cho khoản này chưa.
     *
     * @return {@code true} khi đã đóng
     */
    public boolean daDong() {
        return ngayNop != null;
    }
}
