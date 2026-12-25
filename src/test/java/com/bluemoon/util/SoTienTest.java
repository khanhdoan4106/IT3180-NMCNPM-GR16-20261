package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Đọc số tiền gõ vào ô nhập (US-007 và các ô đơn giá, số tiền cố định):
 * số nguyên đồng, dấu chấm ngăn cách phải đúng nhóm 3 chữ số.
 */
class SoTienTest {

    @Test
    void dauChamDungNhomBaChuSo() {
        assertEquals(new BigDecimal("10500"), SoTien.doc("10.500"));
        assertEquals(new BigDecimal("1250000"), SoTien.doc("1.250.000"));
        assertEquals(new BigDecimal("999"), SoTien.doc("999"));
    }

    @Test
    void vietLienKhongDauCham() {
        assertEquals(new BigDecimal("10500"), SoTien.doc("10500"));
        assertEquals(new BigDecimal("1250000"), SoTien.doc("1250000"));
    }

    @Test
    void soKhongDuocChapNhan() {
        assertEquals(BigDecimal.ZERO, SoTien.doc("0"));
    }

    @Test
    void boKhoangTrangHaiDau() {
        assertEquals(new BigDecimal("10500"), SoTien.doc("  10.500 "));
    }

    @Test
    void phanLeSauDauChamBiTuChoi() {
        assertNull(SoTien.doc("10.5"));
        assertNull(SoTien.doc("10.50"));
        assertNull(SoTien.doc("10.5000"));
    }

    @Test
    void nhomSaiSoChuSoBiTuChoi() {
        assertNull(SoTien.doc("1.25.000"));
        assertNull(SoTien.doc("1250.000"));
        assertNull(SoTien.doc(".500"));
        assertNull(SoTien.doc("10."));
        assertNull(SoTien.doc("10..500"));
    }

    @Test
    void dauPhayBiTuChoi() {
        assertNull(SoTien.doc("10,5"));
        assertNull(SoTien.doc("10,500"));
    }

    @Test
    void soKhongODauBiTuChoi() {
        assertNull(SoTien.doc("0500"));
        assertNull(SoTien.doc("0.500"));
        assertNull(SoTien.doc("00"));
    }

    @Test
    void khoangTrangGiuaSoBiTuChoi() {
        assertNull(SoTien.doc("10 500"));
    }

    @Test
    void soAmVaChuBiTuChoi() {
        assertNull(SoTien.doc("-1"));
        assertNull(SoTien.doc("+1"));
        assertNull(SoTien.doc("abc"));
        assertNull(SoTien.doc("10k"));
    }

    @Test
    void trongVaNullTraVeNull() {
        assertNull(SoTien.doc(""));
        assertNull(SoTien.doc("   "));
        assertNull(SoTien.doc(null));
    }

    @Test
    void toiDaMuoiHaiChuSo() {
        assertEquals(new BigDecimal("999999999999"),
                SoTien.doc("999.999.999.999"));
        assertEquals(new BigDecimal("999999999999"),
                SoTien.doc("999999999999"));
        assertNull(SoTien.doc("1.000.000.000.000"));
        assertNull(SoTien.doc("1000000000000"));
    }

    @Test
    void vuotMucThiNeuDungMucCuaO() {
        BigDecimal muc = new BigDecimal("100000000");
        assertNull(SoTien.loi("100.000.000", muc));
        assertEquals("Số tiền tối đa là 100.000.000 đ.",
                SoTien.loi("100.000.001", muc));
        assertEquals("Số tiền tối đa là 100.000.000 đ.",
                SoTien.loi("99999999999999999999", muc));
        assertEquals(SoTien.SAI_DINH_DANG, SoTien.loi("1.00.000", muc));
        assertEquals(new BigDecimal("1000000000000"),
                SoTien.docMoiMuc(" 1.000.000.000.000 "));
        assertNull(SoTien.docMoiMuc(null));
    }
}
