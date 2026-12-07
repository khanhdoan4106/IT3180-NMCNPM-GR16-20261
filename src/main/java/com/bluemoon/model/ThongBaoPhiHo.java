package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * Thông báo các khoản phí cần đóng của một hộ trong tháng đã chốt (US-015,
 * giả định 35).
 *
 * @param thang tháng lập thông báo
 * @param hoId mã hộ gia đình
 * @param maCanHo mã căn hộ
 * @param tenChuHo họ tên chủ hộ
 * @param dangO {@code true} nếu hộ đang ở, {@code false} nếu đã chuyển đi
 * @param cacKhoanThangNay các khoản chưa đóng của tháng lập thông báo
 * @param cacKhoanNoTruoc các khoản các tháng trước còn chưa đóng
 * @param tongThangNay tổng tiền các khoản tháng lập thông báo
 * @param tongNoTruoc tổng tiền nợ các tháng trước
 * @param tongCanDong tổng cộng số tiền hộ cần đóng
 */
public record ThongBaoPhiHo(
        YearMonth thang,
        int hoId,
        String maCanHo,
        String tenChuHo,
        boolean dangO,
        List<DongThongBaoPhi> cacKhoanThangNay,
        List<DongThongBaoPhi> cacKhoanNoTruoc,
        BigDecimal tongThangNay,
        BigDecimal tongNoTruoc,
        BigDecimal tongCanDong) {

    /**
     * Hộ có ít nhất một khoản cần đóng hay không (AC-045).
     *
     * @return {@code true} nếu còn khoản cần đóng
     */
    public boolean coKhoanCanDong() {
        return !cacKhoanThangNay.isEmpty() || !cacKhoanNoTruoc.isEmpty();
    }
}
