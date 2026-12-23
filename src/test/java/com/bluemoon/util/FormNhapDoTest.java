package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Chỉ hỏi khi dữ liệu thật sự khác lúc mở form. */
class FormNhapDoTest {

    private final List<String> cacO =
            new ArrayList<>(Arrays.asList("", null, "23/12/2026"));
    private FormNhapDo form;

    @BeforeEach
    void moForm() {
        FormNhapDo.boTatCa();
        form = FormNhapDo.theoDoi(
                () -> cacO.stream().map(FormNhapDo::gon).toList());
    }

    @AfterEach
    void dongForm() {
        FormNhapDo.boTatCa();
    }

    @Test
    void vuaMoFormThiKhongHoi() {
        assertFalse(FormNhapDo.dangDo());
        assertTrue(FormNhapDo.dongYBo());
    }

    @Test
    void goMotOThiPhaiHoiTraLaiNhuCuThiThoi() {
        cacO.set(0, "A0601");
        assertTrue(FormNhapDo.dangDo());
        cacO.set(0, "");
        assertFalse(FormNhapDo.dangDo());
    }

    @Test
    void khoangTrangVaOTrongKhongTinhLaThayDoi() {
        cacO.set(0, "  ");
        cacO.set(1, "");
        cacO.set(2, " 23/12/2026 ");
        assertFalse(FormNhapDo.dangDo());
    }

    @Test
    void vuaLuuXongHoacVuaDienSanDeSuaThiKhongHoi() {
        cacO.set(0, "A0601");
        form.datMoc();
        assertFalse(FormNhapDo.dangDo());
        cacO.set(0, "");
        assertTrue(FormNhapDo.dangDo());
    }

    @Test
    void haiFormMotManMotFormDoLaHoi() {
        List<String> khac = new ArrayList<>(List.of(""));
        FormNhapDo.theoDoi(() -> List.copyOf(khac));
        assertFalse(FormNhapDo.dangDo());
        khac.set(0, "8.000");
        assertTrue(FormNhapDo.dangDo());
        form.datMoc();
        assertTrue(FormNhapDo.dangDo());
    }

    @Test
    void sangManKhacThiQuenFormCu() {
        cacO.set(0, "A0601");
        FormNhapDo.boTatCa();
        assertFalse(FormNhapDo.dangDo());
    }

    /** Ô tìm kiếm không được đăng ký; màn có form thì phải đăng ký. */
    @Test
    void manCoFormDeuDangKy() throws IOException {
        assertEquals("", FormNhapDo.gon(null));
        for (String man : List.of("HoGiaDinh", "NhanKhau", "TamTruTamVang",
                "PhuongTien", "DanhMucKhoanThu", "ThuTien", "DongGop",
                "TaiKhoan", "TaiKhoanCuaToi")) {
            String ma = Files.readString(Path.of("src/main/java/com/bluemoon"
                    + "/controller/" + man + "Controller.java"));
            assertTrue(ma.contains("FormNhapDo.theoDoi("), man);
            assertFalse(ma.contains("cacO.put(O.TIM"), man);
        }
    }
}
