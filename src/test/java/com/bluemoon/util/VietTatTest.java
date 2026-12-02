package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Chữ ngắn trên khung cửa sổ chính. */
class VietTatTest {

    @Test
    void moiManHinhCoHaiChuKhongTrungNhau() {
        Set<String> daCo = new HashSet<>();
        for (ManHinh manHinh : ManHinh.values()) {
            String tat = VietTat.cua(manHinh);
            assertEquals(2, tat.length(), manHinh.name());
            assertTrue(daCo.add(tat), "Trùng " + tat + ": " + manHinh);
        }
    }

    @Test
    void tenNguoiLayChuDauCuaHoVaTen() {
        assertEquals("NH", VietTat.tenNguoi("Nguyễn Thị Thu Hương"));
        assertEquals("ĐÁ", VietTat.tenNguoi("  đỗ  ánh "));
        assertEquals("AD", VietTat.tenNguoi("admin"));
        assertEquals("A", VietTat.tenNguoi("a"));
        assertEquals("", VietTat.tenNguoi(" "));
        assertEquals("", VietTat.tenNguoi(null));
    }

    @Test
    void duongDanGomNhomVaManHinh() {
        assertEquals("BlueMoon / Trang chính",
                VietTat.duongDan(ManHinh.TRANG_CHINH));
        assertEquals("BlueMoon / Hộ gia đình / Nhân khẩu",
                VietTat.duongDan(ManHinh.NHAN_KHAU));
    }

    @Test
    void duongDanBoNhomTrungTenManHinh() {
        assertEquals("BlueMoon / Hộ gia đình",
                VietTat.duongDan(ManHinh.HO_GIA_DINH));
        assertEquals("BlueMoon / Thu phí",
                VietTat.duongDan(ManHinh.THU_PHI));
    }
}
