package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.util.NhanTrangThai.Kieu;
import org.junit.jupiter.api.Test;

/** Kiểu nhãn bo tròn theo chữ trạng thái. */
class NhanTrangThaiTest {

    @Test
    void trangThaiTaiKhoan() {
        assertEquals(Kieu.TOT, NhanTrangThai.kieuCua("Đang hoạt động"));
        assertEquals(Kieu.TRUNG_TINH, NhanTrangThai.kieuCua("Đã khóa"));
    }

    @Test
    void trangThaiKhoanPhi() {
        assertEquals(Kieu.TOT, NhanTrangThai.kieuCua(
                TrangThaiKhoanPhi.DANG_THU.getTen()));
        assertEquals(Kieu.TRUNG_TINH, NhanTrangThai.kieuCua(
                TrangThaiKhoanPhi.DA_DONG.getTen()));
    }

    @Test
    void trangThaiPhuongTien() {
        assertEquals(Kieu.TOT, NhanTrangThai.kieuCua("Đang gửi"));
        assertEquals(Kieu.TRUNG_TINH, NhanTrangThai.kieuCua("Đã ngừng"));
    }

    @Test
    void ketQuaKiemTraTepThuHo() {
        assertEquals(Kieu.TOT, NhanTrangThai.kieuCua("Hợp lệ"));
        assertEquals(Kieu.XAU, NhanTrangThai.kieuCua("Lỗi"));
    }

    @Test
    void trangThaiHoVaChuChuaBiet() {
        assertEquals(Kieu.TOT, NhanTrangThai.kieuCua("Đang ở"));
        assertEquals(Kieu.TRUNG_TINH, NhanTrangThai.kieuCua("Đã chuyển đi"));
        assertEquals(Kieu.TRUNG_TINH, NhanTrangThai.kieuCua(null));
    }
}
