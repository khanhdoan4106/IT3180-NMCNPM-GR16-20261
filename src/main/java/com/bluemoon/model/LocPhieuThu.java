package com.bluemoon.model;

import java.time.YearMonth;

/**
 * Bộ lọc của màn Phiếu thu; phần nào {@code null} thì không lọc theo phần
 * đó.
 *
 * @param thang tháng lập phiếu; tìm theo số biên lai thì bỏ qua tháng
 * @param daHuy {@code true} chỉ phiếu đã hủy, {@code false} chỉ phiếu còn
 *        hiệu lực
 * @param hinhThuc hình thức thanh toán
 * @param tuKhoa mã căn hộ hoặc số biên lai
 */
public record LocPhieuThu(YearMonth thang, Boolean daHuy,
        HinhThucThanhToan hinhThuc, String tuKhoa) {
}
