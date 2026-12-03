package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.DongBaoCaoNhanKhau;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class XuatExcelTest {

    @TempDir
    Path thuMucTam;

    @Test
    void xuatTamVang_TaoTepDuCotVaDuLieu() throws Exception {
        Path tep = thuMucTam.resolve("bao-cao.xlsx");
        DongBaoCaoNhanKhau dong = new DongBaoCaoNhanKhau(
                "Nguyễn Văn A", LocalDate.of(1990, 1, 2), "012345678901",
                "A-101", LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10), "Công tác", "Hải Phòng");

        XuatExcel.xuatTamVang(tep, LocalDate.of(2026, 12, 3),
                List.of(dong));

        assertTrue(java.nio.file.Files.exists(tep));
        try (var workbook = WorkbookFactory.create(tep.toFile())) {
            var sheet = workbook.getSheet("Danh sach tam vang");
            assertEquals("Ngày báo cáo: 03/12/2026",
                    sheet.getRow(0).getCell(0).getStringCellValue());
            assertEquals("Họ và tên",
                    sheet.getRow(1).getCell(1).getStringCellValue());
            assertEquals("Nguyễn Văn A",
                    sheet.getRow(2).getCell(1).getStringCellValue());
            assertEquals("A-101",
                    sheet.getRow(2).getCell(4).getStringCellValue());
        }
    }

    @Test
    void xuatBang_SaiSoCot_BaoLoi() {
        assertThrows(IllegalArgumentException.class,
                () -> XuatExcel.xuatBang(
                        thuMucTam.resolve("sai.xlsx"), "Bao cao",
                        List.of("A", "B"), List.of(),
                        List.of(List.of("chi mot cot"))));
    }
}
