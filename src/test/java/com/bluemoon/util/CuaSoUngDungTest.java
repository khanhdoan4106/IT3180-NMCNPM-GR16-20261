package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import javafx.geometry.Rectangle2D;
import org.junit.jupiter.api.Test;

/** Cửa sổ luôn nằm trọn trong vùng dùng được của màn hình. */
class CuaSoUngDungTest {

    @Test
    void manHinhNhoThiCuaSoNhoLaiChoVua() {
        // 1366×768 phóng 125%, thanh tác vụ ở dưới.
        Rectangle2D may = new Rectangle2D(0, 0, 1093, 574);
        assertEquals(may, CuaSoUngDung.khungGiua(may, 1120, 645));
        assertEquals(may, CuaSoUngDung.khungGiua(may, 1440, 1024));
    }

    @Test
    void manHinhRongThiGiuKichThuocVaDungGiua() {
        // Thanh tác vụ ở bên trái nên vùng dùng được không bắt đầu từ 0.
        assertEquals(new Rectangle2D(320, 0, 1440, 1024),
                CuaSoUngDung.khungGiua(
                        new Rectangle2D(80, 0, 1920, 1024), 1440, 1024));
    }
}
