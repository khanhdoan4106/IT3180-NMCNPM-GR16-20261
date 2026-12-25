package com.bluemoon.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Tên lưu và tên hiển thị của tiền điện, nước, internet. */
class LoaiDichVuThuHoTest {

    /** Đổi tên lưu là CSDL đang chạy không nhập tệp được nữa. */
    @Test
    void tenLuuGiuNguyenNhuTrongCsdl() {
        assertEquals("Thu hộ tiền điện",
                LoaiDichVuThuHo.DIEN.getTenKhoanThu());
        assertEquals("Thu hộ tiền nước",
                LoaiDichVuThuHo.NUOC.getTenKhoanThu());
        assertEquals("Thu hộ tiền internet",
                LoaiDichVuThuHo.INTERNET.getTenKhoanThu());
    }

    @Test
    void chiDoiTenBaKhoanCuaNhaCungCap() {
        assertEquals("Tiền điện",
                LoaiDichVuThuHo.tenHienThi("Thu hộ tiền điện"));
        assertEquals("Tiền internet",
                LoaiDichVuThuHo.tenHienThi("Thu hộ tiền internet"));
        assertEquals("Phí quản lý",
                LoaiDichVuThuHo.tenHienThi("Phí quản lý"));
    }
}
