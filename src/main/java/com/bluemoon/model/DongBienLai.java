package com.bluemoon.model;

import java.math.BigDecimal;

/** Một khoản tiền được liệt kê trên biên lai. */
public record DongBienLai(String tenKhoan, BigDecimal soTien) {
}
