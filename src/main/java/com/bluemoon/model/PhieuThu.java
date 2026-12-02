package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Phiếu thu vừa lập.
 *
 * @param id mã phiếu
 * @param nam năm lập phiếu (giờ máy chủ dữ liệu)
 * @param so số thứ tự trong năm
 * @param hoId hộ nộp tiền
 * @param tongTien tổng tiền các dòng
 * @param hinhThuc hình thức thanh toán, {@code null} khi không thu tiền
 * @param thoiDiem thời điểm lập, giờ máy chủ dữ liệu (giả định 38)
 */
public record PhieuThu(int id, int nam, int so, int hoId,
        BigDecimal tongTien, HinhThucThanhToan hinhThuc,
        LocalDateTime thoiDiem) {

    /**
     * Số biên lai dạng {@code PT-<năm>-<5 chữ số>} (giả định 31).
     *
     * @return vd "PT-2026-00001"
     */
    public String soBienLai() {
        return soBienLai(nam, so);
    }

    /**
     * Số biên lai từ năm và số thứ tự.
     *
     * @param nam năm lập phiếu
     * @param so số thứ tự trong năm
     * @return vd "PT-2026-00001"
     */
    public static String soBienLai(int nam, int so) {
        return String.format("PT-%d-%05d", nam, so);
    }
}
