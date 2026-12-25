package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DoiChieuQuy;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.KhoanBaoCaoThu;
import com.bluemoon.model.MucThuHoBaoCao;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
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
            assertEquals(1, so(sheet, 2, 0));
            assertEquals("02/01/1990", ngay(sheet, 2, 2, "dd/MM/yyyy"));
            // Số CCCD là chữ để không mất số 0 ở đầu.
            assertEquals("012345678901", chu(sheet, 2, 3));
            assertEquals("01/12/2026", ngay(sheet, 2, 5, "dd/MM/yyyy"));
            assertEquals("10/12/2026", ngay(sheet, 2, 6, "dd/MM/yyyy"));
        }
    }

    @Test
    void ac100_xuatTamTruDuCot() throws Exception {
        Path tep = thuMucTam.resolve("tam-tru.xlsx");
        DongBaoCaoNhanKhau dong = new DongBaoCaoNhanKhau(
                "Nguyễn Văn B", LocalDate.of(1990, 1, 2), "012345678902",
                "A-102", LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10), "Đi học", null, "Nam Định",
                "TT-1");

        XuatExcel.xuatTamTru(tep, LocalDate.of(2026, 12, 3), List.of(dong));

        try (var workbook = WorkbookFactory.create(tep.toFile())) {
            var sheet = workbook.getSheet("Danh sach tam tru");
            assertEquals("Nơi thường trú",
                    sheet.getRow(1).getCell(5).getStringCellValue());
            assertEquals("Nam Định",
                    sheet.getRow(2).getCell(5).getStringCellValue());
            assertEquals("TT-1",
                    sheet.getRow(2).getCell(9).getStringCellValue());
            assertEquals("10/12/2026", ngay(sheet, 2, 7, "dd/MM/yyyy"));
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

    @Test
    void ac051_baoCaoThuRongBiTuChoiVaKhongTaoTep() {
        Path tep = thuMucTam.resolve("rong.xlsx");
        BaoCaoThu rong = new BaoCaoThu(YearMonth.of(2026, 12), List.of(),
                List.of(), Map.of(), BigDecimal.ZERO,
                new MucThuHoBaoCao(List.of(), List.of(), Map.of(),
                        BigDecimal.ZERO), null);

        assertThrows(IllegalArgumentException.class,
                () -> XuatExcel.xuatBaoCaoThu(tep, rong));
        assertFalse(java.nio.file.Files.exists(tep));
    }

    @Test
    void baoCaoThu_CotTienVaDongTongLaSo_CongDuocTrongExcel()
            throws Exception {
        Path tep = thuMucTam.resolve("bao-cao-thu.xlsx");
        LocalDateTime ngay = LocalDateTime.of(2026, 12, 10, 9, 30);
        // PT-2026-00001 gồm cả phí chung cư lẫn thu hộ (tách hai mục).
        BaoCaoThu baoCao = new BaoCaoThu(YearMonth.of(2026, 12),
                List.of(new KhoanBaoCaoThu(1, "Phí quản lý"),
                        new KhoanBaoCaoThu(2, "Quỹ khuyến học")),
                List.of(new DongBaoCaoThu(1, "PT-2026-00001", "A0601",
                                "Nguyễn Văn An",
                                Map.of(1, tien("100000"), 2, tien("50000")),
                                tien("150000"), ngay,
                                HinhThucThanhToan.TIEN_MAT, "Hẹn nộp nốt"),
                        new DongBaoCaoThu(2, "PT-2026-00002", "A0602",
                                "Trần Thị Bình", Map.of(1, tien("1234567")),
                                tien("1234567"), ngay.plusDays(1),
                                HinhThucThanhToan.CHUYEN_KHOAN, null)),
                Map.of(1, tien("1334567"), 2, tien("50000")),
                tien("1384567"),
                new MucThuHoBaoCao(
                        List.of(new KhoanBaoCaoThu(10, "Tiền điện"),
                                new KhoanBaoCaoThu(11, "Tiền nước")),
                        List.of(new DongBaoCaoThu(1, "PT-2026-00001",
                                "A0601", "Nguyễn Văn An",
                                Map.of(10, tien("400000"),
                                        11, tien("120000")),
                                tien("520000"), ngay,
                                HinhThucThanhToan.TIEN_MAT, null)),
                        Map.of(10, tien("400000"), 11, tien("120000")),
                        tien("520000")),
                new DoiChieuQuy(tien("670000"), tien("1234567"),
                        tien("520000")));

        XuatExcel.xuatBaoCaoThu(tep, baoCao);

        try (var workbook = WorkbookFactory.create(tep.toFile())) {
            Sheet sheet = workbook.getSheet("Bao cao thu");
            assertEquals("Báo cáo thu tháng 12/2026", chu(sheet, 0, 0));
            assertEquals(List.of("STT", "Căn hộ", "Chủ hộ",
                    "Phí quản lý", "Quỹ khuyến học", "Tổng", "Ngày thu",
                    "Số biên lai", "Hình thức", "Ghi chú"), hang(sheet, 1));

            // Dòng phiếu: STT và tiền là số, mã căn hộ và biên lai là chữ.
            assertEquals(1, so(sheet, 2, 0));
            assertEquals("A0601", chu(sheet, 2, 1));
            assertEquals(100000, tienO(sheet, 2, 3));
            assertEquals(50000, tienO(sheet, 2, 4));
            assertEquals(150000, tienO(sheet, 2, 5));
            assertEquals("10/12/2026 09:30",
                    ngay(sheet, 2, 6, "dd/MM/yyyy HH:mm"));
            assertEquals("PT-2026-00001", chu(sheet, 2, 7));
            // Hình thức, ghi chú ở cuối, các cột theo mẫu sổ cũ không đổi chỗ.
            assertEquals("Tiền mặt", chu(sheet, 2, 8));
            assertEquals("Chuyển khoản", chu(sheet, 3, 8));
            assertEquals("Hẹn nộp nốt", chu(sheet, 2, 9));
            assertEquals("Tiền mặt", chu(sheet, 8, 8));
            assertEquals(2, so(sheet, 3, 0));
            assertEquals(1234567, tienO(sheet, 3, 3));
            assertEquals(0, tienO(sheet, 3, 4));

            // Dòng tổng là số và bằng tổng các dòng phiếu.
            assertEquals("Tổng cộng", chu(sheet, 4, 2));
            for (int cot = 3; cot <= 5; cot++) {
                assertEquals(tienO(sheet, 2, cot) + tienO(sheet, 3, cot),
                        tienO(sheet, 4, cot));
            }
            assertEquals(1384567, tienO(sheet, 4, 5));

            // Mục tiền điện, nước, internet cũng ghi số.
            assertEquals("Tiền điện, nước, internet",
                    chu(sheet, 6, 0));
            assertEquals("Tiền điện", chu(sheet, 7, 3));
            assertEquals(1, so(sheet, 8, 0));
            assertEquals("A0601", chu(sheet, 8, 1));
            assertEquals(400000, tienO(sheet, 8, 3));
            assertEquals(120000, tienO(sheet, 8, 4));
            assertEquals(520000, tienO(sheet, 8, 5));
            assertEquals("PT-2026-00001", chu(sheet, 8, 7));
            assertEquals("Tổng cộng", chu(sheet, 9, 2));
            assertEquals(400000, tienO(sheet, 9, 3));
            assertEquals(120000, tienO(sheet, 9, 4));
            assertEquals(520000, tienO(sheet, 9, 5));

            // Mục "Đối chiếu quỹ" cuối tệp, tổng bằng hai mục trên cộng lại.
            assertEquals("Đối chiếu quỹ", chu(sheet, 11, 0));
            assertEquals(670000, tienO(sheet, 12, 3));
            assertEquals(1234567, tienO(sheet, 13, 3));
            assertEquals("Tổng đã nhận", chu(sheet, 14, 2));
            assertEquals(1384567 + 520000, tienO(sheet, 14, 3));
            assertEquals(520000, tienO(sheet, 15, 3));
        }
    }

    @Test
    void tyLeLaSoVaCotDuRongDeKhongHienDauThang() throws Exception {
        Path tep = thuMucTam.resolve("ty-le.xlsx");
        XuatExcel.xuatBang(tep, "Ty le",
                List.of("K", "Tỷ lệ", "T", "N"), List.of(),
                List.of(List.of("Phí", new XuatExcel.TyLe(66),
                        tien("999999999999"),
                        LocalDateTime.of(2026, 12, 31, 23, 59))));

        try (var workbook = WorkbookFactory.create(tep.toFile())) {
            Sheet sheet = workbook.getSheet("Ty le");
            Cell tyLe = sheet.getRow(1).getCell(1);
            assertEquals(0.66, tyLe.getNumericCellValue(), 0.0001);
            assertEquals("0%", tyLe.getCellStyle().getDataFormatString());
            // Tính theo bề rộng chữ số 0; dấu chấm, gạch chéo hẹp hơn.
            assertTrue(sheet.getColumnWidth(2) >= 16 * 256);
            assertTrue(sheet.getColumnWidth(3) >= 15 * 256);
        }
    }

    private static BigDecimal tien(String giaTri) {
        return new BigDecimal(giaTri);
    }

    private static String chu(Sheet sheet, int dong, int cot) {
        Cell o = sheet.getRow(dong).getCell(cot);
        assertEquals(CellType.STRING, o.getCellType());
        return o.getStringCellValue();
    }

    private static long so(Sheet sheet, int dong, int cot) {
        Cell o = sheet.getRow(dong).getCell(cot);
        assertEquals(CellType.NUMERIC, o.getCellType());
        return (long) o.getNumericCellValue();
    }

    /** Ô ngày: kiểu số của Excel, đúng dạng hiển thị. */
    private static String ngay(Sheet sheet, int dong, int cot, String dang) {
        Cell o = sheet.getRow(dong).getCell(cot);
        assertEquals(CellType.NUMERIC, o.getCellType());
        assertEquals(dang, o.getCellStyle().getDataFormatString());
        return DateTimeFormatter.ofPattern(dang)
                .format(o.getLocalDateTimeCellValue());
    }

    /** Ô tiền: kiểu số, dạng hiển thị kèm " đ". */
    private static long tienO(Sheet sheet, int dong, int cot) {
        long giaTri = so(sheet, dong, cot);
        assertEquals(XuatExcel.DANG_TIEN, sheet.getRow(dong).getCell(cot)
                .getCellStyle().getDataFormatString());
        return giaTri;
    }

    private static List<String> hang(Sheet sheet, int dong) {
        Row row = sheet.getRow(dong);
        return java.util.stream.IntStream.range(0, row.getLastCellNum())
                .mapToObj(i -> row.getCell(i).getStringCellValue())
                .toList();
    }
}
