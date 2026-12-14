package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class SoTienBangChuTest {

    @Test
    void docSoTienThuongGap() {
        assertEquals("Không đồng", SoTienBangChu.doc(BigDecimal.ZERO));
        assertEquals("Một đồng", SoTienBangChu.doc(new BigDecimal("1")));
        assertEquals("Mười lăm nghìn đồng",
                SoTienBangChu.doc(new BigDecimal("15000")));
        assertEquals("Một triệu không trăm lẻ một đồng",
                SoTienBangChu.doc(new BigDecimal("1000001")));
    }

    @Test
    void docDuocDenMucToiDa() {
        assertEquals("Chín trăm chín mươi chín tỷ chín trăm chín mươi chín "
                        + "triệu chín trăm chín mươi chín nghìn chín trăm "
                        + "chín mươi chín đồng",
                SoTienBangChu.doc(new BigDecimal("999999999999")));
    }

    @Test
    void tuChoiSoAmPhanLeVaVuotMuc() {
        assertThrows(IllegalArgumentException.class,
                () -> SoTienBangChu.doc(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class,
                () -> SoTienBangChu.doc(new BigDecimal("1.5")));
        assertThrows(IllegalArgumentException.class,
                () -> SoTienBangChu.doc(new BigDecimal("1000000000000")));
    }
}
