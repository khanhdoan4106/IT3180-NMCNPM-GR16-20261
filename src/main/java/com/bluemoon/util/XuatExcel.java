package com.bluemoon.util;

import com.bluemoon.model.DongBaoCaoNhanKhau;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Tiện ích xuất báo cáo nhân khẩu ra tệp Excel. */
public final class XuatExcel {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private XuatExcel() {
    }

    /**
     * Ghi danh sách tạm vắng thành tệp XLSX.
     *
     * @param duongDan vị trí tệp đích
     * @param ngay ngày lập báo cáo
     * @param duLieu dữ liệu báo cáo
     * @throws IOException khi không ghi được tệp
     */
    public static void xuatTamVang(Path duongDan,
            java.time.LocalDate ngay, List<DongBaoCaoNhanKhau> duLieu)
            throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Danh sach tam vang");
            Row tieuDe = sheet.createRow(0);
            String[] cot = {"STT", "Họ và tên", "Ngày sinh", "Số CCCD",
                    "Căn hộ", "Từ ngày", "Đến ngày", "Lý do", "Nơi đến"};
            for (int i = 0; i < cot.length; i++) {
                tieuDe.createCell(i).setCellValue(cot[i]);
            }
            Row dongNgay = sheet.createRow(1);
            dongNgay.createCell(0).setCellValue("Ngày báo cáo");
            dongNgay.createCell(1).setCellValue(NGAY.format(ngay));
            for (int i = 0; i < duLieu.size(); i++) {
                DongBaoCaoNhanKhau item = duLieu.get(i);
                Row row = sheet.createRow(i + 3);
                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(item.hoTen());
                row.createCell(2).setCellValue(NGAY.format(item.ngaySinh()));
                row.createCell(3).setCellValue(
                        item.soCccd() == null ? "" : item.soCccd());
                row.createCell(4).setCellValue(item.maCanHo());
                row.createCell(5).setCellValue(NGAY.format(item.tuNgay()));
                row.createCell(6).setCellValue(NGAY.format(item.denNgay()));
                row.createCell(7).setCellValue(
                        item.lyDo() == null ? "" : item.lyDo());
                row.createCell(8).setCellValue(
                        item.noiDen() == null ? "" : item.noiDen());
            }
            for (int i = 0; i < cot.length; i++) {
                sheet.autoSizeColumn(i);
            }
            Path thuMuc = duongDan.toAbsolutePath().getParent();
            if (thuMuc != null) {
                Files.createDirectories(thuMuc);
            }
            try (var out = Files.newOutputStream(duongDan)) {
                wb.write(out);
            }
        }
    }
}
