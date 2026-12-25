package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/** Chữ nhập đưa về Unicode dựng sẵn trước khi lưu. */
class ChuNhapTest {

    @Test
    void doiToHopThanhDungSanVaBoKhoangTrangHaiDau() {
        assertEquals("Nguyễn", ChuNhap.gon(" Nguye\u0302\u0303n "));
        assertEquals("Nguyễn", ChuNhap.gon("Nguyễn"));
        assertNull(ChuNhap.gon("  "));
        assertNull(ChuNhap.gon(null));
    }
}
