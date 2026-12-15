package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Kết quả một lần nhập tệp thu hộ (AC-113).
 *
 * @param soKhoan số khoản phải nộp đã tạo
 * @param tongTien tổng số tiền, đồng
 */
public record KetQuaNhapThuHo(int soKhoan, BigDecimal tongTien) {
}
