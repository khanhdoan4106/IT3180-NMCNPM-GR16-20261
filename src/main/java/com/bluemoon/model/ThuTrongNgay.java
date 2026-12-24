package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Tiền một người thu trong một ngày, chỉ tính phiếu còn hiệu lực.
 *
 * @param soPhieu số phiếu
 * @param tienMat tiền mặt, cả khoản thu hộ
 * @param chuyenKhoan tiền chuyển khoản, cả khoản thu hộ
 */
public record ThuTrongNgay(int soPhieu, BigDecimal tienMat,
        BigDecimal chuyenKhoan) {

    /** @return tổng tiền đang phải đối chiếu */
    public BigDecimal tong() {
        return tienMat.add(chuyenKhoan);
    }
}
