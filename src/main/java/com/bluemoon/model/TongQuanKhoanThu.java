package com.bluemoon.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Tình hình thu của một khoản bắt buộc trong một tháng đã chốt (US-019).
 *
 * @param khoanPhiId mã khoản thu
 * @param tenKhoan tên khoản thu
 * @param phaiThu tổng số tiền phải nộp của các hộ
 * @param daThu tổng tiền trên các phiếu chưa hủy
 */
public record TongQuanKhoanThu(
        int khoanPhiId, String tenKhoan,
        BigDecimal phaiThu, BigDecimal daThu) {

    /** Mã của dòng tổng, không trùng mã khoản nào. */
    public static final int DONG_TONG = 0;

    /**
     * Phần chưa thu.
     *
     * @return phải thu trừ đã thu
     */
    public BigDecimal conThieu() {
        return phaiThu.subtract(daThu);
    }

    /**
     * Tỷ lệ đã thu, làm tròn xuống như giả định 46.
     *
     * @return phần trăm; 0 khi không có tiền phải thu
     */
    public int tyLe() {
        return phanTram(daThu, phaiThu);
    }

    /**
     * Đây có phải dòng tổng không.
     *
     * @return {@code true} với dòng do {@link #tong} tạo ra
     */
    public boolean laTong() {
        return khoanPhiId == DONG_TONG;
    }

    /**
     * Dòng cộng của cả tháng.
     *
     * @param cacKhoan các khoản của tháng
     * @return dòng "Tổng cộng"
     */
    public static TongQuanKhoanThu tong(List<TongQuanKhoanThu> cacKhoan) {
        return new TongQuanKhoanThu(DONG_TONG, "Tổng cộng",
                cacKhoan.stream().map(TongQuanKhoanThu::phaiThu)
                        .reduce(BigDecimal.ZERO, BigDecimal::add),
                cacKhoan.stream().map(TongQuanKhoanThu::daThu)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    /**
     * Tỷ lệ phần trăm làm tròn xuống, để 99,9% không hiện thành 100%.
     *
     * @param phan phần đã có
     * @param tong tổng
     * @return phần trăm; 0 khi tổng bằng 0
     */
    static int phanTram(BigDecimal phan, BigDecimal tong) {
        return tong.signum() <= 0 ? 0
                : phan.multiply(BigDecimal.valueOf(100))
                        .divide(tong, 0, RoundingMode.DOWN).intValue();
    }
}
