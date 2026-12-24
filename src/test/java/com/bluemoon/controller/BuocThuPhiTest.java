package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.util.DocCsvThuHo;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Bước đang làm ở màn thu phí và tệp ở màn nhập thu hộ. */
class BuocThuPhiTest {

    @Test
    void buocTheoDungViecConThieu() {
        assertEquals(1, CauBaoThuPhi.buocDangLam(false, false, false));
        assertEquals(1, CauBaoThuPhi.buocDangLam(false, true, true));
        assertEquals(2, CauBaoThuPhi.buocDangLam(true, false, false));
        assertEquals(3, CauBaoThuPhi.buocDangLam(true, true, false));
        assertEquals(4, CauBaoThuPhi.buocDangLam(true, true, true));
    }

    @Test
    void chiNhanMotTepCsv() {
        File csv = new File("dien.CSV");
        assertEquals(csv.toPath(),
                NhapThuHoController.tepCsv(List.of(csv)));
        assertNull(NhapThuHoController.tepCsv(
                List.of(new File("dien.xlsx"))));
        assertNull(NhapThuHoController.tepCsv(List.of(csv, csv)));
    }

    /** Tệp mẫu đọc lại được bằng chính phần đọc tệp của màn. */
    @Test
    void tepMauDocLaiDuoc() throws IOException {
        String mau = DocCsvThuHo.tepMau(YearMonth.of(2026, 12));
        assertTrue(mau.contains("12/2026"));
        assertTrue(DocCsvThuHo.doc(new StringReader(mau)).size() >= 2);
    }
}
