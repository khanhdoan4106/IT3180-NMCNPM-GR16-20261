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
 * @param soLuong số lượng phương tiện tại thời điểm chốt
 * @param cachTinh cách tính của khoản phí
 */
public record DongBienLai(String tenKhoan, YearMonth thang,
        BigDecimal soTien, int soLuong, CachTinhPhi cachTinh) {

    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    /** Tương thích với các dòng không lưu thông tin tính theo xe. */
    public DongBienLai(String tenKhoan, YearMonth thang, BigDecimal soTien) {
        this(tenKhoan, thang, soTien, 1, null);
    }

    /**
     * @return tên khoản kèm tháng, để hai tháng của cùng một khoản không
     *         in thành hai dòng giống nhau
     */
    public String moTa() {
        String moTa = thang == null ? tenKhoan
                : tenKhoan + " – tháng " + thang.format(THANG);
        if (laPhiXe()) {
            moTa += " (" + soLuong + " xe)";
        }
        return moTa;
    }

    private boolean laPhiXe() {
        return cachTinh == CachTinhPhi.THEO_XE_MAY
                || cachTinh == CachTinhPhi.THEO_O_TO;
    }
}
