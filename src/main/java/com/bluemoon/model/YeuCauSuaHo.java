package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Dữ liệu đầu vào khi sửa thông tin một hộ đang ở (US-028). Mã căn hộ
 * không sửa được (giả định 53); chủ hộ là một nhân khẩu nên không nằm ở
 * đây.
 *
 * @param hoId          mã hộ cần sửa
 * @param loaiCanHo     loại căn hộ (bắt buộc)
 * @param tang          tầng từ 1 đến 30 (bắt buộc)
 * @param dienTich      diện tích m² lớn hơn 0 (bắt buộc)
 * @param soDienThoai   số điện thoại hộ (tùy chọn)
 * @param ngayChuyenDen ngày chuyển đến (bắt buộc)
 */
public record YeuCauSuaHo(
        int hoId,
        LoaiCanHo loaiCanHo,
        Integer tang,
        BigDecimal dienTich,
        String soDienThoai,
        LocalDate ngayChuyenDen) {
}
