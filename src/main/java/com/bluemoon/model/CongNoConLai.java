package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Công nợ chưa đóng của mọi tháng đã chốt, cho thẻ "Còn nợ" ở Trang chính.
 *
 * @param tongNo tổng tiền, gồm thu hộ và hộ đã chuyển đi
 * @param thuHo phần thu hộ nằm trong {@code tongNo}
 * @param soHoNoLau số hộ nợ đủ số tháng đang xét
 */
public record CongNoConLai(BigDecimal tongNo, BigDecimal thuHo,
        int soHoNoLau) {
}
