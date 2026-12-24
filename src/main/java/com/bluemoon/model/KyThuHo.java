package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Một kỳ thu hộ đã nhập của một dịch vụ (US-025).
 *
 * @param tenKhoan tên khoản thu, vd "Thu hộ tiền điện"
 * @param ky tháng phải nộp
 * @param soHo số hộ có khoản
 * @param tongTien tổng tiền phải nộp
 * @param daThu tiền đã thu bằng phiếu còn hiệu lực
 */
public record KyThuHo(String tenKhoan, YearMonth ky, int soHo,
        BigDecimal tongTien, BigDecimal daThu) {
}
