package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.beans.property.SimpleStringProperty;
import org.junit.jupiter.api.Test;

/**
 * Cách tab "Đóng góp tự nguyện" đọc ô số tiền (US-007): phân hoạch tương
 * đương và giá trị biên, xem {@code docs/testing/test-case.md}, mục 3.3.
 * Không mở cửa sổ JavaFX.
 */
class DongGopControllerTest {

    @Test
    void soNguyenCoDauChamNganCachHangNghin() {
        assertEquals(new BigDecimal("50000"),
                DongGopController.docSoTien("50.000"));
        assertEquals(new BigDecimal("50000"),
                DongGopController.docSoTien(" 50.000 "));
    }

    @Test
    void ac024_tongTinhLaiKhiChuDoiKeCaKhongGoPhim() {
        // Dán bằng chuột chỉ đổi chữ, không phát sự kiện phím.
        SimpleStringProperty chu = new SimpleStringProperty("");
        AtomicInteger soLan = new AtomicInteger();
        DongGopController.theoDoi(chu, soLan::incrementAndGet);
        chu.set("80000");
        assertEquals(1, soLan.get());
    }

    @Test
    void ac023_nhap0DocDuocLa0d() {
        assertEquals(BigDecimal.ZERO, DongGopController.docSoTien("0"));
    }

    @Test
    void bienMuoiHaiChuSo() {
        assertEquals(new BigDecimal("999999999999"),
                DongGopController.docSoTien("999.999.999.999"));
        assertNull(DongGopController.docSoTien("1.000.000.000.000"));
    }

    @Test
    void phanLeSauDauChamBiTuChoi() {
        // Ô số tiền không có phần lẻ; nhóm sau dấu chấm phải đủ 3 chữ số.
        assertNull(DongGopController.docSoTien("10.5"));
        assertNull(DongGopController.docSoTien("1.25.000"));
    }

    @Test
    void soAmChuVaDauPhayBiTuChoi() {
        assertNull(DongGopController.docSoTien("-1"));
        assertNull(DongGopController.docSoTien("50,5"));
        assertNull(DongGopController.docSoTien("50 000"));
        assertNull(DongGopController.docSoTien("năm mươi nghìn"));
        assertNull(DongGopController.docSoTien(""));
        assertNull(DongGopController.docSoTien(null));
    }

    @Test
    void quyCoDinhNhapKhacMucThiNhacMucDeNghi() {
        KhoanPhi coDinh = quy(CachTinhPhi.CO_DINH_THEO_HO, "50000");
        assertEquals("Mức đề nghị 50.000 đ/hộ",
                DongGopController.mucDeNghi(coDinh, "30.000"));
        assertEquals("Mức đề nghị 50.000 đ/hộ",
                DongGopController.mucDeNghi(coDinh, "70000"));
        for (String chu : new String[] {"50.000", "50000", "", null, "-1"}) {
            assertEquals("", DongGopController.mucDeNghi(coDinh, chu));
        }
        assertEquals("", DongGopController.mucDeNghi(
                quy(CachTinhPhi.KHONG_CO_DINH, null), "30.000"));
    }

    private static KhoanPhi quy(CachTinhPhi cachTinh, String mucDong) {
        return new KhoanPhi(1, "Quỹ", LoaiKhoanPhi.TU_NGUYEN, cachTinh,
                mucDong == null ? null : new BigDecimal(mucDong),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                TrangThaiKhoanPhi.DANG_THU, null);
    }
}
