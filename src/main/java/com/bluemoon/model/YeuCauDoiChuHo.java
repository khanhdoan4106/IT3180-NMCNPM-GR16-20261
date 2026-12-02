package com.bluemoon.model;

/**
 * Dữ liệu đầu vào cho thao tác đổi chủ hộ (US-026, UC009).
 *
 * @param hoId mã hộ gia đình
 * @param chuHoMoiId mã nhân khẩu sẽ thành chủ hộ mới
 * @param chuHoCuRoiHo {@code true} nếu chủ hộ cũ chuyển đi khỏi hộ
 * @param quanHeMoiChuHoCu quan hệ mới của chủ hộ cũ khi ở lại
 *        (khác {@code CHU_HO}; {@code null} nếu {@code chuHoCuRoiHo} là true)
 */
public record YeuCauDoiChuHo(
        int hoId,
        int chuHoMoiId,
        boolean chuHoCuRoiHo,
        QuanHe quanHeMoiChuHoCu) {
}