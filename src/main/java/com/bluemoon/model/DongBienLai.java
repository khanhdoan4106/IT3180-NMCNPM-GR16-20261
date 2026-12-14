package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Một khoản tiền được liệt kê trên biên lai.
 *
 * @param tenKhoan tên khoản thu
 * @param thang tháng công nợ của khoản bắt buộc; {@code null} với đóng góp
 * @param soTien số tiền đã thu
 */
public record DongBienLai(String tenKhoan, YearMonth thang,
        BigDecimal soTien) {

    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    /**
     * @return tên khoản kèm tháng, để hai tháng của cùng một khoản không
     *         in thành hai dòng giống nhau
     */
    public String moTa() {
        return thang == null ? tenKhoan
                : tenKhoan + " – tháng " + thang.format(THANG);
    }
}
