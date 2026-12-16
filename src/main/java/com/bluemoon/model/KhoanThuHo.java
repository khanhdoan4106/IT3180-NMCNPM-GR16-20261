package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Một khoản thu hộ đã qua kiểm tra, sẵn sàng ghi thành dòng
 * {@code phai_nop} (AC-113).
 *
 * @param hoId hộ đang ở của căn hộ
 * @param maCanHo mã căn hộ
 * @param dichVu dịch vụ
 * @param ky tháng phải nộp ở chung cư, đã chốt công nợ (giả định 68)
 * @param soTien số tiền, đồng
 */
public record KhoanThuHo(
        int hoId,
        String maCanHo,
        LoaiDichVuThuHo dichVu,
        YearMonth ky,
        BigDecimal soTien) {
}
