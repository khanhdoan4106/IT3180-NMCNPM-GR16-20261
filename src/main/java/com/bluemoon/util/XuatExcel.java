package com.bluemoon.util;

import com.bluemoon.model.DongBaoCaoNhanKhau;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Tiện ích xuất bảng dữ liệu dùng chung ra tệp Excel XLSX. */
public final class XuatExcel {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private XuatExcel() {
    }

    /**
     * Xuất báo cáo tạm vắng theo cấu trúc dữ liệu chuẩn.
     *
     * @param duongDan vị trí tệp đích
     * @param ngay ngày lập báo cáo
     * @param duLieu dữ liệu báo cáo
     * @throws IOException khi không ghi được tệp
     */
    public static void xuatTamVang(Path duongDan, LocalDate ngay,
            List<DongBaoCaoNhanKhau> duLieu) throws IOException {
        List<List<String>> cacDong = new ArrayList<>();
        for (int i = 0; i < duLieu.size(); i++) {
            DongBaoCaoNhanKhau item = duLieu.get(i);
            cacDong.add(List.of(
                    String.valueOf(i + 1),
                    item.hoTen(),
                    NGAY.format(item.ngaySinh()),
                    giaTri(item.soCccd()),
                    item.maCanHo(),
                    NGAY.format(item.tuNgay()),
                    NGAY.format(item.denNgay()),
                    giaTri(item.lyDo()),
                    giaTri(item.noiDen())));
        }
        xuatBang(duongDan, "Danh sach tam vang",
                List.of("STT", "Họ và tên", "Ngày sinh", "Số CCCD",
                        "Căn hộ", "Từ ngày", "Đến ngày", "Lý do", "Nơi đến"),
                List.of("Ngày báo cáo: " + NGAY.format(ngay)), cacDong);
    }

    /**
     * Xuất danh sách tạm trú (US-032).
     *
     * @param duongDan vị trí tệp đích
     * @param ngay ngày lập báo cáo
     * @param duLieu dữ liệu báo cáo
     * @throws IOException khi không ghi được tệp
     */
    public static void xuatTamTru(Path duongDan, LocalDate ngay,
            List<DongBaoCaoNhanKhau> duLieu) throws IOException {
        List<List<String>> cacDong = new ArrayList<>();
        for (int i = 0; i < duLieu.size(); i++) {
            DongBaoCaoNhanKhau item = duLieu.get(i);
            cacDong.add(List.of(
                    String.valueOf(i + 1),
                    item.hoTen(),
                    NGAY.format(item.ngaySinh()),
                    giaTri(item.soCccd()),
                    item.maCanHo(),
                    giaTri(item.noiThuongTru()),
                    NGAY.format(item.tuNgay()),
                    NGAY.format(item.denNgay()),
                    giaTri(item.lyDo()),
                    giaTri(item.soGiay())));
        }
        xuatBang(duongDan, "Danh sach tam tru",
                List.of("STT", "Họ và tên", "Ngày sinh", "Số CCCD",
                        "Căn hộ", "Nơi thường trú", "Từ ngày", "Đến ngày",
                        "Lý do", "Số giấy"),
                List.of("Ngày báo cáo: " + NGAY.format(ngay)), cacDong);
    }

    /**
     * Xuất bảng Excel dùng chung cho các báo cáo khác trong ứng dụng.
     *
     * @param duongDan vị trí tệp đích
     * @param tenTrang tên trang tính
     * @param tieuDe danh sách tiêu đề cột
     * @param thongTin các dòng thông tin đặt trước bảng
     * @param duLieu dữ liệu; mỗi dòng phải có số ô bằng số tiêu đề
     * @throws IOException khi không ghi được tệp
     */
    public static void xuatBang(Path duongDan, String tenTrang,
            List<String> tieuDe, List<String> thongTin,
            List<List<String>> duLieu) throws IOException {
        if (duongDan == null || tenTrang == null || tenTrang.isBlank()
                || tieuDe == null || tieuDe.isEmpty()
                || thongTin == null || duLieu == null) {
            throw new IllegalArgumentException(
                    "Dữ liệu xuất Excel không hợp lệ.");
        }
        for (List<String> dong : duLieu) {
            if (dong == null || dong.size() != tieuDe.size()) {
                throw new IllegalArgumentException(
                        "Số cột dữ liệu không khớp tiêu đề.");
            }
        }
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(tenTrang);
            int chiSoDong = 0;
            for (String thongTinDong : thongTin) {
                sheet.createRow(chiSoDong++).createCell(0)
                        .setCellValue(giaTri(thongTinDong));
            }
            Row hangTieuDe = sheet.createRow(chiSoDong++);
            for (int i = 0; i < tieuDe.size(); i++) {
                hangTieuDe.createCell(i).setCellValue(tieuDe.get(i));
            }
            for (List<String> dong : duLieu) {
                Row hang = sheet.createRow(chiSoDong++);
                for (int i = 0; i < dong.size(); i++) {
                    hang.createCell(i).setCellValue(giaTri(dong.get(i)));
                }
            }
            for (int i = 0; i < tieuDe.size(); i++) {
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

    private static String giaTri(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }
}
