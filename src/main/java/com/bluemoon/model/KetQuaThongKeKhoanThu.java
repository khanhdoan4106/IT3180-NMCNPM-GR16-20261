package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Kết quả thống kê của một khoản thu trong đợt được chọn.
 *
 * @param khoanPhi khoản thu
 * @param moTaDot mô tả tháng hoặc khoảng thời gian
 * @param tongThu tổng tiền trên các phiếu chưa hủy
 */
public record KetQuaThongKeKhoanThu(
        KhoanPhi khoanPhi, String moTaDot, BigDecimal tongThu) {
}
