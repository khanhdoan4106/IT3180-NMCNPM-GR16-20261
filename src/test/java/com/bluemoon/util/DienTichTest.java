package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Hiện diện tích "75,50 m²" (ui.md). */
class DienTichTest {

    @Test
    void haiChuSoLeDauPhayThapPhan() {
        assertEquals("75,50 m²", DienTich.dinhDang(new BigDecimal("75.5")));
        assertEquals("80,00 m²", DienTich.dinhDang(new BigDecimal("80")));
        assertEquals("0,00 m²", DienTich.dinhDang(BigDecimal.ZERO));
    }

    @Test
    void dauChamNganCachHangNghin() {
        assertEquals("1.234,50 m²",
                DienTich.dinhDang(new BigDecimal("1234.5")));
        assertEquals("1.234.567,00 m²",
                DienTich.dinhDang(new BigDecimal("1234567")));
    }

    @Test
    void lamTronNuaLen() {
        assertEquals("75,56 m²", DienTich.dinhDang(new BigDecimal("75.555")));
        assertEquals("75,55 m²", DienTich.dinhDang(new BigDecimal("75.554")));
    }

    @Test
    void docSoGoTay() {
        assertEquals(new BigDecimal("72.50"), DienTich.doc(" 72,50 "));
        assertEquals(new BigDecimal("80"), DienTich.doc("80"));
        assertEquals(new BigDecimal("-3"), DienTich.doc("-3"));
    }

    /** "1e2" từng được lưu thành 100 m². */
    @Test
    void khongDocKieuSoMu() {
        for (String sai : new String[] {"1e2", "1E99999999", "1.234,5",
            "abc", ""}) {
            assertThrows(NumberFormatException.class,
                    () -> DienTich.doc(sai), sai);
        }
    }

    @Test
    void nullLaChuoiRong() {
        assertEquals("", DienTich.dinhDang(null));
    }
}
