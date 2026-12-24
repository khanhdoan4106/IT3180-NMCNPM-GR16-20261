package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.LocNhatKy;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Câu báo khi Nhật ký thao tác không có dòng nào. */
class NhatKyControllerTest {

    private static final LocalDate NAY = LocalDate.of(2026, 12, 24);

    @Test
    void chuaLocThiNoiViSaoTrongDaLocThiNoiCachBo() {
        LocNhatKy macDinh = LocNhatKy.macDinh(NAY);
        assertTrue(NhatKyController.cauBangTrong(macDinh, NAY)
                .startsWith("30 ngày qua chưa có thao tác nào."));
        LocNhatKy coChu = new LocNhatKy(macDinh.tuNgay(), macDinh.denNgay(),
                null, null, "A0101");
        assertTrue(NhatKyController.cauBangTrong(coChu, NAY)
                .startsWith("Không có thao tác nào khớp bộ lọc."));
    }
}
