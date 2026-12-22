package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** Biểu tượng của các mục menu (ui.md). */
class BieuTuongTest {

    @Test
    void moiManHinhDeuCoBieuTuongRieng() {
        for (ManHinh manHinh : ManHinh.values()) {
            assertNotNull(BieuTuong.cua(manHinh),
                    manHinh + " còn hiện ô viết tắt trên menu");
        }
        assertEquals(ManHinh.values().length, Arrays.stream(ManHinh.values())
                .map(BieuTuong::cua).distinct().count());
    }
}
