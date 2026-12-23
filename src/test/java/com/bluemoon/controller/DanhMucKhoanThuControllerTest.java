package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.CachTinhPhi;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Đơn giá kèm đơn vị ở Danh mục khoản thu (AC-016, AC-107). */
class DanhMucKhoanThuControllerTest {

    @Test
    void donGiaChiCoMotChuDong() {
        assertEquals("7.000 đ/m²", DanhMucKhoanThuController.chuDonGia(
                new BigDecimal("7000"), CachTinhPhi.THEO_DIEN_TICH));
        assertEquals("80.000 đ/xe", DanhMucKhoanThuController.chuDonGia(
                new BigDecimal("80000"), CachTinhPhi.THEO_XE_MAY));
        assertEquals("50.000 đ/hộ", DanhMucKhoanThuController.chuDonGia(
                new BigDecimal("50000"), CachTinhPhi.CO_DINH_THEO_HO));
    }

    @Test
    void goiYDonGiaTheoKhoanDangChon() {
        assertEquals("VD: 8.000", DanhMucKhoanThuController.goiYDonGia(
                CachTinhPhi.THEO_DIEN_TICH));
        assertEquals("VD: 80.000", DanhMucKhoanThuController.goiYDonGia(
                CachTinhPhi.THEO_XE_MAY));
        assertEquals("VD: 1.300.000", DanhMucKhoanThuController.goiYDonGia(
                CachTinhPhi.THEO_O_TO));
    }
}
