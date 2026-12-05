package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.bluemoon.util.SoTien;
import org.junit.jupiter.api.Test;

/**
 * Ô "Số tiền mới" của hộp thoại Sửa số tiền (US-008, AC-025), đọc như các
 * ô tiền khác ({@link SoTien}). Không mở cửa sổ JavaFX.
 */
class ChotCongNoControllerTest {

    @Test
    void soHopLeKhongBaoLoi() {
        assertNull(ChotCongNoController.loiSoTienMoi("300.000"));
        assertNull(ChotCongNoController.loiSoTienMoi("300000"));
        assertNull(ChotCongNoController.loiSoTienMoi(" 1.250.000 "));
        assertNull(ChotCongNoController.loiSoTienMoi("0"));
        assertNull(ChotCongNoController.loiSoTienMoi("999.999.999.999"));
    }

    @Test
    void phanLeSauDauChamBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("10.5"));
    }

    @Test
    void khoangTrangGiuaSoBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("300 000"));
    }

    @Test
    void quaMuoiHaiChuSoBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("1.000.000.000.000"));
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("1000000000000"));
    }

    @Test
    void dauPhayVaChuBaoSaiDinhDang() {
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("10,5"));
        assertEquals(SoTien.SAI_DINH_DANG,
                ChotCongNoController.loiSoTienMoi("abc"));
    }

    @Test
    void soAmBaoKhongDuocAm() {
        assertEquals("Số tiền phải nộp không được âm.",
                ChotCongNoController.loiSoTienMoi("-1"));
        assertEquals("Số tiền phải nộp không được âm.",
                ChotCongNoController.loiSoTienMoi(" -300.000"));
    }

    @Test
    void trongBaoNhapSoTien() {
        assertEquals("Vui lòng nhập số tiền mới.",
                ChotCongNoController.loiSoTienMoi(""));
        assertEquals("Vui lòng nhập số tiền mới.",
                ChotCongNoController.loiSoTienMoi("   "));
        assertEquals("Vui lòng nhập số tiền mới.",
                ChotCongNoController.loiSoTienMoi(null));
    }
}
