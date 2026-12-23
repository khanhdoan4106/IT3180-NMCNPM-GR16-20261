package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.BienLai;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class BienLaiControllerTest {

    @Test
    void locTheoSoBienLaiHoacCanHo() {
        BienLai phieu = new BienLai(1, "PT-2026-00012", "A0601", "Lê Văn C",
                "TIEN_MAT", null, "Trần Thị B", 2, true,
                LocalDateTime.of(2026, 12, 15, 9, 0), BigDecimal.ONE, 0,
                false, null, null, null, List.of());

        assertTrue(BienLaiController.khop(phieu, ""));
        assertTrue(BienLaiController.khop(phieu, "00012"));
        assertTrue(BienLaiController.khop(phieu, " a0601 "));
        assertFalse(BienLaiController.khop(phieu, "A0602"));
        assertFalse(BienLaiController.khop(phieu, "Trần"));
    }

    @Test
    void hopNhapLyDoGhiRoPhieuCanHoSoTien() {
        BienLai phieu = new BienLai(1, "PT-2026-00012", "A0601", "Lê Văn C",
                "TIEN_MAT", null, "Trần Thị B", 2, true,
                LocalDateTime.of(2026, 12, 15, 9, 0),
                new BigDecimal("864000"), 0, false, null, null, null,
                List.of());

        assertEquals("Phiếu PT-2026-00012 của căn hộ A0601\nSố tiền: 864.000 đ",
                BienLaiController.moTaPhieuHuy(phieu));
    }
}
