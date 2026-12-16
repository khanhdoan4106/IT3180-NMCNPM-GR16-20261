package com.bluemoon.util;

import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.KhoanBaoCaoThu;
import com.bluemoon.model.MucThuHoBaoCao;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Tiện ích xuất bảng dữ liệu dùng chung ra tệp Excel XLSX. */
public final class XuatExcel {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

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
     * Xuất báo cáo thu theo tháng gồm phần thu của chung cư và mục "Thu hộ"
     * tách riêng (US-018, AC-118).
     *
     * @param duongDan vị trí tệp đích
     * @param baoCao dữ liệu báo cáo thu đã tổng hợp
     * @throws IOException khi không ghi được tệp
     */
    public static void xuatBaoCaoThu(Path duongDan, BaoCaoThu baoCao)
            throws IOException {
        if (duongDan == null || baoCao == null || !baoCao.coDuLieu()) {
            throw new IllegalArgumentException(
                    "Dữ liệu báo cáo thu không hợp lệ.");
        }
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Bao cao thu");
            int chiSoDong = 0;
            sheet.createRow(chiSoDong++).createCell(0).setCellValue(
                    "Báo cáo thu tháng "
                            + THANG.format(baoCao.thang().atDay(1)));

            int soCotToiDa = 1;
            if (baoCao.cacPhieu().isEmpty()) {
                sheet.createRow(chiSoDong++).createCell(0).setCellValue(
                        "Không có khoản thu của chung cư trong tháng.");
            } else {
                List<String> tieuDeCc = tieuDeBaoCaoThu(baoCao.cacKhoan());
                soCotToiDa = Math.max(soCotToiDa, tieuDeCc.size());
                chiSoDong = ghiBangBaoCaoThu(sheet, chiSoDong, tieuDeCc,
                        duLieuBaoCaoThu(baoCao.cacKhoan(), baoCao.cacPhieu(),
                                baoCao.tongTheoKhoan(), baoCao.tongTien()));
            }

            MucThuHoBaoCao thuHo = baoCao.thuHo();
            if (!thuHo.laRong()) {
                chiSoDong++;
                sheet.createRow(chiSoDong++).createCell(0)
                        .setCellValue("Thu hộ");
                List<String> tieuDeTh = tieuDeBaoCaoThu(thuHo.cacDichVu());
                soCotToiDa = Math.max(soCotToiDa, tieuDeTh.size());
                ghiBangBaoCaoThu(sheet, chiSoDong, tieuDeTh,
                        duLieuBaoCaoThu(thuHo.cacDichVu(), thuHo.cacPhieu(),
                                thuHo.tongTheoDichVu(), thuHo.tongTien()));
            }

            for (int i = 0; i < soCotToiDa; i++) {
                sheet.autoSizeColumn(i);
            }
            luuWorkbook(wb, duongDan);
        }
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
            ghiBangBaoCaoThu(sheet, chiSoDong, tieuDe, duLieu);
            for (int i = 0; i < tieuDe.size(); i++) {
                sheet.autoSizeColumn(i);
            }
            luuWorkbook(wb, duongDan);
        }
    }

    private static int ghiBangBaoCaoThu(Sheet sheet, int chiSoBatDau,
            List<String> tieuDe, List<List<String>> duLieu) {
        int chiSoDong = chiSoBatDau;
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
        return chiSoDong;
    }

    private static List<String> tieuDeBaoCaoThu(
            List<KhoanBaoCaoThu> cacKhoan) {
        List<String> ketQua = new ArrayList<>(List.of(
                "STT", "Mã căn hộ", "Chủ hộ"));
        for (KhoanBaoCaoThu khoan : cacKhoan) {
            ketQua.add(khoan.ten());
        }
        ketQua.addAll(List.of("Tổng", "Ngày thu", "Số biên lai"));
        return ketQua;
    }

    private static List<List<String>> duLieuBaoCaoThu(
            List<KhoanBaoCaoThu> cacKhoan, List<DongBaoCaoThu> cacPhieu,
            Map<Integer, BigDecimal> tongTheoKhoan, BigDecimal tongTatCa) {
        List<List<String>> ketQua = new ArrayList<>();
        for (DongBaoCaoThu phieu : cacPhieu) {
            List<String> dong = new ArrayList<>(List.of(
                    String.valueOf(phieu.stt()), phieu.maCanHo(),
                    phieu.tenChuHo()));
            for (KhoanBaoCaoThu khoan : cacKhoan) {
                dong.add(soTien(phieu.tienTheoKhoan().getOrDefault(
                        khoan.id(), BigDecimal.ZERO)));
            }
            dong.add(soTien(phieu.tongTien()));
            dong.add(NGAY_GIO.format(phieu.thoiDiem()));
            dong.add(phieu.soBienLai());
            ketQua.add(dong);
        }
        List<String> tong = new ArrayList<>(List.of("", "", "Tổng cộng"));
        for (KhoanBaoCaoThu khoan : cacKhoan) {
            tong.add(soTien(tongTheoKhoan.getOrDefault(
                    khoan.id(), BigDecimal.ZERO)));
        }
        tong.add(soTien(tongTatCa));
        tong.add("");
        tong.add("");
        ketQua.add(tong);
        return ketQua;
    }

    private static void luuWorkbook(Workbook wb, Path duongDan)
            throws IOException {
        Path thuMuc = duongDan.toAbsolutePath().getParent();
        if (thuMuc != null) {
            Files.createDirectories(thuMuc);
        }
        try (var out = Files.newOutputStream(duongDan)) {
            wb.write(out);
        }
    }

    private static String soTien(BigDecimal tien) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", tien);
    }

    private static String giaTri(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }
}