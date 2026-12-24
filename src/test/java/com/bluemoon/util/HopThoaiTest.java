package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

/**
 * Hộp thoại dùng cùng CSS với cửa sổ chính. Không mở hộp thoại thật vì
 * test chạy không có màn hình (CI).
 */
class HopThoaiTest {

    @Test
    void tepCssCoTrongResources() {
        assertNotNull(HopThoai.class.getResource(HopThoai.TEP_CSS));
        assertTrue(HopThoai.duongDanCss().endsWith("css/giao-dien.css"),
                HopThoai.duongDanCss());
    }

    @Test
    void cungTepCssVoiCuaSoChinh() {
        // App lấy CSS bằng App.class.getResource("css/giao-dien.css").
        String cuaSoChinh = com.bluemoon.App.class
                .getResource("css/giao-dien.css").toExternalForm();
        assertEquals(cuaSoChinh, HopThoai.duongDanCss());
    }

    @Test
    void hopCuoiCungDongThiNenHetToi() {
        Pane nen = new Pane();
        SimpleBooleanProperty hopDuoi = new SimpleBooleanProperty(true);
        SimpleBooleanProperty hopTren = new SimpleBooleanProperty(true);
        HopThoai.lamToiNen(nen, hopDuoi);
        assertNotNull(nen.getEffect());
        HopThoai.lamToiNen(nen, hopTren);
        // Đóng không theo thứ tự mở (vd bị đóng hết khi mất quyền).
        hopDuoi.set(false);
        assertNotNull(nen.getEffect());
        hopTren.set(false);
        assertNull(nen.getEffect());

        SimpleBooleanProperty moLai = new SimpleBooleanProperty(true);
        HopThoai.lamToiNen(nen, moLai);
        assertNotNull(nen.getEffect());
        moLai.set(false);
        assertNull(nen.getEffect());
    }
}
