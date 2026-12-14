package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.api.Test;

/** Nhận ra lỗi hết quyền khi JavaFX đã bọc lỗi (giả định 17). */
class LoiTaiKhoanHetQuyenTest {

    @Test
    void nhanRaKhiBiBocNhieuLop() {
        LoiTaiKhoanHetQuyen goc = new LoiTaiKhoanHetQuyen();

        assertTrue(LoiTaiKhoanHetQuyen.coTrong(goc));
        assertTrue(LoiTaiKhoanHetQuyen.coTrong(new RuntimeException(
                new InvocationTargetException(goc))));
        assertEquals("Tài khoản đã bị khóa hoặc đổi quyền, vui lòng đăng "
                + "nhập lại.", goc.getMessage());
    }

    @Test
    void loiKhacThiKhong() {
        assertFalse(LoiTaiKhoanHetQuyen.coTrong(null));
        assertFalse(LoiTaiKhoanHetQuyen.coTrong(
                new RuntimeException(new IllegalStateException("khác"))));
    }
}
