package com.bluemoon.model;

import java.util.List;

/**
 * Dữ liệu để lập một phiếu thu (UC017, UC018).
 *
 * @param hoId hộ nộp tiền
 * @param cacDong các dòng của phiếu, ít nhất một dòng
 * @param hinhThuc hình thức thanh toán; bắt buộc khi tổng tiền lớn hơn 0,
 *        để {@code null} khi phiếu chỉ gồm dòng 0 đ (giả định 30)
 * @param nguoiNop họ tên người đến nộp; để trống thì lưu tên chủ hộ lúc
 *        thu (giả định 49)
 * @param ghiChu ghi chú, tùy chọn
 */
public record YeuCauLapPhieu(int hoId, List<DongPhieuThu> cacDong,
        HinhThucThanhToan hinhThuc, String nguoiNop, String ghiChu) {
}
