package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Gửi lệnh in: hủy ở hộp lưu PDF không được tính là đã in. */
class InAnTest {

    private final List<String> viec = new ArrayList<>();

    @Test
    void inDuMoiTrangRoiKetThucThiThanhCong() {
        assertTrue(gui(true, true));
        assertEquals(List.of("a", "b", "ket thuc"), viec);
    }

    @Test
    void trangDauKhongInDuocThiBoLenhIn() {
        assertFalse(gui(false, true));
        assertEquals(List.of("a", "bo"), viec);
    }

    @Test
    void huyLuuPdfKhiKetThucThiKhongTinhLaDaIn() {
        assertFalse(gui(true, false));
        assertEquals(List.of("a", "b", "ket thuc", "bo"), viec);
    }

    @Test
    void huyLuuTepThiKhongBaoLoiMayInGiayThiCoBao() {
        assertTrue(InAn.inRaTep("Microsoft Print to PDF"));
        assertTrue(InAn.inRaTep("Microsoft XPS Document Writer"));
        assertFalse(InAn.inRaTep("Canon LBP2900"));
    }

    @Test
    void cauBaoNeuCaHaiKhaNang() {
        assertEquals("Chưa in được. Vui lòng kiểm tra máy in rồi thử lại, hoặc "
                + "bỏ qua thông báo này nếu bạn đã hủy lệnh "
                + "in.", InAn.CHUA_IN_DUOC);
    }

    private boolean gui(boolean inDuoc, boolean ketThucDuoc) {
        return InAn.gui(List.of("a", "b"), t -> {
            viec.add(t);
            return inDuoc;
        }, () -> {
            viec.add("ket thuc");
            return ketThucDuoc;
        }, () -> viec.add("bo"));
    }
}
