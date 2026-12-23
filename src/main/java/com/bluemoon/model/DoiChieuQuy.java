package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Tiền thực nhận trong tháng theo hình thức thanh toán, để Thủ quỹ so với
 * tiền mặt trong két và sao kê ngân hàng. Tính trên mọi phiếu chưa hủy, gồm
 * cả tiền thu hộ, nên bằng tiền chung cư trong báo cáo thu cộng tiền thu hộ.
 *
 * @param tienMat tổng các phiếu trả tiền mặt
 * @param chuyenKhoan tổng các phiếu chuyển khoản
 * @param thuHo phần thu hộ điện, nước, internet nằm trong hai số trên
 */
public record DoiChieuQuy(BigDecimal tienMat, BigDecimal chuyenKhoan,
        BigDecimal thuHo) {

    /** Tháng chưa nhận tiền. */
    public static final DoiChieuQuy RONG = new DoiChieuQuy(BigDecimal.ZERO,
            BigDecimal.ZERO, BigDecimal.ZERO);

    /**
     * Tổng tiền đã nhận trong tháng.
     *
     * @return tiền mặt cộng chuyển khoản
     */
    public BigDecimal tongDaNhan() {
        return tienMat.add(chuyenKhoan);
    }
}
