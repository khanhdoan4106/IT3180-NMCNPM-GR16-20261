package com.bluemoon.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Một dòng lịch sử biến động nhân khẩu của hộ (US-027).
 *
 * @param id định danh dòng lịch sử
 * @param hoId định danh hộ gia đình
 * @param nhanKhauId định danh nhân khẩu
 * @param hoTen họ tên nhân khẩu
 * @param loai loại biến động
 * @param ngay ngày xảy ra biến động
 * @param ghiChu ghi chú chi tiết (vd khoảng ngày tạm trú/tạm vắng)
 * @param nguoiGhi tên đăng nhập người ghi
 * @param thoiDiem thời điểm hệ thống ghi nhận
 */
public record BienDongNhanKhau(
        int id,
        int hoId,
        int nhanKhauId,
        String hoTen,
        LoaiBienDong loai,
        LocalDate ngay,
        String ghiChu,
        String nguoiGhi,
        LocalDateTime thoiDiem) {
}