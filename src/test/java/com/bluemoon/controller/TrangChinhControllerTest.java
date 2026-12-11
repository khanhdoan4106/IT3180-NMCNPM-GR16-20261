package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.VaiTro;
import com.bluemoon.util.ManHinh;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Khung Tác vụ nhanh ở Trang chính lọc theo vai trò như menu (US-022). */
class TrangChinhControllerTest {

    @Test
    void tacVuNhanhChiGomManVaiTroDuocMo() {
        for (VaiTro vaiTro : VaiTro.values()) {
            List<ManHinh> cacMan = TrangChinhController.tacVuNhanh(vaiTro);
            assertFalse(cacMan.isEmpty(), vaiTro.name());
            for (ManHinh manHinh : cacMan) {
                assertTrue(manHinh.duocMo(vaiTro),
                        vaiTro + " không được mở " + manHinh);
                assertTrue(manHinh.getTepFxml() != null, manHinh.name());
            }
        }
    }

    @Test
    void thuQuyKhongThayManHoGiaDinh() {
        List<ManHinh> cacMan = TrangChinhController.tacVuNhanh(VaiTro.THU_QUY);
        assertTrue(cacMan.contains(ManHinh.THU_PHI));
        assertFalse(cacMan.contains(ManHinh.HO_GIA_DINH));
    }
}
