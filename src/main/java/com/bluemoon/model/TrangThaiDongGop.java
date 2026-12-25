package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Tình trạng đóng góp của một hộ cho một quỹ (giả định 29): chưa thu
 * (chưa có lần nào), không đóng (chỉ có lần 0 đ), đã đóng (tổng lớn hơn
 * 0). Chỉ tính phiếu chưa hủy.
 *
 * @param soLan số lần đã ghi cho quỹ
 * @param tong tổng tiền đã đóng
 */
public record TrangThaiDongGop(int soLan, BigDecimal tong) {

    /** Hộ chưa có lần nào cho quỹ. */
    public static final TrangThaiDongGop CHUA_THU =
            new TrangThaiDongGop(0, BigDecimal.ZERO);

    /**
     * Chưa có lần nào.
     *
     * @return {@code true} khi chưa thu
     */
    public boolean chuaThu() {
        return soLan == 0;
    }

    /**
     * Đã hỏi, hộ không đóng: chỉ có lần 0 đ (AC-023).
     *
     * @return {@code true} khi không đóng
     */
    public boolean khongDong() {
        return soLan > 0 && tong.signum() == 0;
    }

    /**
     * Nhãn hiển thị: "Chưa đóng góp", "Không đóng góp" hoặc "Đã đóng
     * góp".
     *
     * @return nhãn tiếng Việt
     */
    public String getNhan() {
        if (chuaThu()) {
            return "Chưa đóng góp";
        }
        return khongDong() ? "Không đóng góp" : "Đã đóng góp";
    }
}
