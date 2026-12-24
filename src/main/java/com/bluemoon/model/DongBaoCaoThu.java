package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Một phiếu thu trong báo cáo thu theo tháng (US-018).
 *
 * @param stt số thứ tự
 * @param soBienLai số biên lai
 * @param maCanHo mã căn hộ
 * @param tenChuHo tên chủ hộ
 * @param tienTheoKhoan số tiền theo mã khoản thu
 * @param tongTien tổng tiền phiếu
 * @param thoiDiem ngày giờ thu
 * @param ghiChu ghi chú của phiếu, {@code null} khi để trống
 */
public record DongBaoCaoThu(
        int stt,
        String soBienLai,
        String maCanHo,
        String tenChuHo,
        Map<Integer, BigDecimal> tienTheoKhoan,
        BigDecimal tongTien,
        LocalDateTime thoiDiem,
        HinhThucThanhToan hinhThuc,
        String ghiChu) {
}
