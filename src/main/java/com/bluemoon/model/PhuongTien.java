package com.bluemoon.model;

import java.time.LocalDate;

/**
 * Một dòng trong bảng {@code phuong_tien} (US-024).
 *
 * @param id định danh, 0 khi chưa lưu
 * @param hoId hộ gửi xe
 * @param maCanHo mã căn hộ để hiển thị, lấy từ bảng {@code ho_gia_dinh}
 * @param loai xe máy hoặc ô tô
 * @param bienSo biển số dạng chữ hoa, không dấu cách, chấm, gạch (giả định
 *        66)
 * @param ngayBatDau ngày bắt đầu gửi
 * @param ngayNgung ngày ngừng gửi, {@code null} khi đang gửi
 */
public record PhuongTien(
        int id,
        int hoId,
        String maCanHo,
        LoaiPhuongTien loai,
        String bienSo,
        LocalDate ngayBatDau,
        LocalDate ngayNgung) {

    /**
     * Xe còn đang gửi hay đã ngừng (AC-101, AC-105).
     *
     * @return {@code true} khi chưa có ngày ngừng
     */
    public boolean dangGui() {
        return ngayNgung == null;
    }
}
