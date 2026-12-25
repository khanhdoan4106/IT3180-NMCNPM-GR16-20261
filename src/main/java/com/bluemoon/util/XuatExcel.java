package com.bluemoon.util;

import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DoiChieuQuy;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.KhoanBaoCaoThu;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.MucThuHoBaoCao;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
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
    /**
     * Dạng hiển thị ô tiền: phân nhóm nghìn, kèm " đ". Ô vẫn là số nên cộng,
     * lọc được trong Excel; dấu phân nhóm theo vùng của máy mở tệp.
     */
    static final String DANG_TIEN = "#,##0\" đ\"";

    private static final String DANG_NGAY = "dd/MM/yyyy";
    private static final String DANG_NGAY_GIO = "dd/MM/yyyy HH:mm";

    /** Bề rộng thêm cho mỗi cột (1/256 chữ), để không hiện "####". */
    private static final int RONG_THEM = 2 * 256;

    /** Bề rộng cột lớn nhất Excel nhận. */
    private static final int RONG_TOI_DA = 255 * 256;

    /** Cột "Chủ hộ", nơi đặt chữ "Tổng cộng" của báo cáo thu. */
    private static final int COT_NHAN_TONG = 2;

    /**
     * Tỷ lệ phần trăm, ghi ô kiểu số để Excel tính, xếp được.
     *
     * @param phanTram vd 66 cho 66%
     */
    public record TyLe(int phanTram) {
    }

    /** Dạng hiển thị của các ô số trong một tệp. */
    private record Kieu(CellStyle tien, CellStyle ngay, CellStyle ngayGio,
            CellStyle tyLe) {

        static Kieu cua(Workbook wb) {
            return new Kieu(tao(wb, DANG_TIEN), tao(wb, DANG_NGAY),
                    tao(wb, DANG_NGAY_GIO), tao(wb, "0%"));
        }

        private static CellStyle tao(Workbook wb, String dang) {
            CellStyle kieu = wb.createCellStyle();
            kieu.setDataFormat(wb.createDataFormat().getFormat(dang));
            return kieu;
        }
    }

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
        List<List<Object>> cacDong = new ArrayList<>();
        for (int i = 0; i < duLieu.size(); i++) {
            DongBaoCaoNhanKhau item = duLieu.get(i);
            cacDong.add(List.of(
                    i + 1,
                    item.hoTen(),
                    item.ngaySinh(),
                    giaTri(item.soCccd()),
                    item.maCanHo(),
                    item.tuNgay(),
                    item.denNgay(),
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
        List<List<Object>> cacDong = new ArrayList<>();
        for (int i = 0; i < duLieu.size(); i++) {
            DongBaoCaoNhanKhau item = duLieu.get(i);
            cacDong.add(List.of(
                    i + 1,
                    item.hoTen(),
                    item.ngaySinh(),
                    giaTri(item.soCccd()),
                    item.maCanHo(),
                    giaTri(item.noiThuongTru()),
                    item.tuNgay(),
                    item.denNgay(),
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
     * tách riêng (US-018, AC-118), cuối tệp có mục "Đối chiếu quỹ". STT và
     * các cột tiền (kể cả dòng tổng) ghi ô kiểu số, tiền hiển thị theo
     * {@link #DANG_TIEN}, ngày thu là ngày giờ; mã căn hộ, số biên lai vẫn
     * là chữ.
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
            Kieu kieu = Kieu.cua(wb);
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
                chiSoDong = ghiBang(sheet, chiSoDong, tieuDeCc,
                        duLieuBaoCaoThu(baoCao.cacKhoan(), baoCao.cacPhieu(),
                                baoCao.tongTheoKhoan(), baoCao.tongTien()),
                        kieu);
            }

            MucThuHoBaoCao thuHo = baoCao.thuHo();
            if (!thuHo.laRong()) {
                chiSoDong++;
                sheet.createRow(chiSoDong++).createCell(0)
                        .setCellValue(LoaiDichVuThuHo.TEN_CHUNG);
                List<String> tieuDeTh = tieuDeBaoCaoThu(thuHo.cacDichVu());
                soCotToiDa = Math.max(soCotToiDa, tieuDeTh.size());
                chiSoDong = ghiBang(sheet, chiSoDong, tieuDeTh,
                        duLieuBaoCaoThu(thuHo.cacDichVu(), thuHo.cacPhieu(),
                                thuHo.tongTheoDichVu(), thuHo.tongTien()),
                        kieu);
            }

            ghiDoiChieuQuy(sheet, chiSoDong + 1, baoCao.doiChieuQuy(),
                    kieu);
            soCotToiDa = Math.max(soCotToiDa, COT_NHAN_TONG + 2);

            chinhBeRong(sheet, soCotToiDa);
            luuWorkbook(wb, duongDan);
        }
    }

    /** Mục "Đối chiếu quỹ" cuối tệp: nhãn và số thẳng cột dòng tổng. */
    private static void ghiDoiChieuQuy(Sheet sheet, int chiSoBatDau,
            DoiChieuQuy quy, Kieu kieu) {
        int chiSoDong = chiSoBatDau;
        sheet.createRow(chiSoDong++).createCell(0)
                .setCellValue("Đối chiếu quỹ");
        Object[][] cacDong = {
                {"Tiền mặt", quy.tienMat()},
                {"Chuyển khoản", quy.chuyenKhoan()},
                {"Tổng đã nhận", quy.tongDaNhan()},
                {"Trong đó tiền điện, nước, internet", quy.thuHo()}};
        for (Object[] dong : cacDong) {
            Row hang = sheet.createRow(chiSoDong++);
            ghiO(hang.createCell(COT_NHAN_TONG), dong[0], kieu);
            ghiO(hang.createCell(COT_NHAN_TONG + 1), dong[1], kieu);
        }
    }

    /**
     * Xuất bảng Excel dùng chung cho các báo cáo khác trong ứng dụng. Ô
     * {@link BigDecimal} là tiền, ô {@link Integer} là số, ngày và
     * {@link TyLe} cũng là số: Excel cộng, xếp, lọc được.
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
            List<? extends List<?>> duLieu) throws IOException {
        if (duongDan == null || tenTrang == null || tenTrang.isBlank()
                || tieuDe == null || tieuDe.isEmpty()
                || thongTin == null || duLieu == null) {
            throw new IllegalArgumentException(
                    "Dữ liệu xuất Excel không hợp lệ.");
        }
        for (List<?> dong : duLieu) {
            if (dong == null || dong.size() != tieuDe.size()) {
                throw new IllegalArgumentException(
                        "Số cột dữ liệu không khớp tiêu đề.");
            }
        }
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(tenTrang);
            Kieu kieu = Kieu.cua(wb);
            ghiBang(sheet, thongTin.size(), tieuDe, duLieu, kieu);
            // Chỉnh cột trước khi ghi các dòng thông tin, để câu dài không
            // làm cột đầu rộng theo.
            chinhBeRong(sheet, tieuDe.size());
            for (int i = 0; i < thongTin.size(); i++) {
                sheet.createRow(i).createCell(0)
                        .setCellValue(giaTri(thongTin.get(i)));
            }
            luuWorkbook(wb, duongDan);
        }
    }

    /**
     * Ghi hàng tiêu đề và các dòng dữ liệu. Ô {@link BigDecimal} là tiền:
     * ghi số, gắn dạng tiền; số nguyên, ngày, tỷ lệ cũng ghi số; chuỗi
     * rỗng hoặc {@code null} để ô trống; còn lại ghi chữ.
     */
    private static int ghiBang(Sheet sheet, int chiSoBatDau,
            List<String> tieuDe, List<? extends List<?>> duLieu,
            Kieu kieu) {
        int chiSoDong = chiSoBatDau;
        Row hangTieuDe = sheet.createRow(chiSoDong++);
        for (int i = 0; i < tieuDe.size(); i++) {
            hangTieuDe.createCell(i).setCellValue(tieuDe.get(i));
        }
        for (List<?> dong : duLieu) {
            Row hang = sheet.createRow(chiSoDong++);
            for (int i = 0; i < dong.size(); i++) {
                ghiO(hang.createCell(i), dong.get(i), kieu);
            }
        }
        return chiSoDong;
    }

    private static void ghiO(Cell o, Object giaTri, Kieu kieu) {
        if (giaTri instanceof BigDecimal tien) {
            o.setCellValue(tien.doubleValue());
            o.setCellStyle(kieu.tien());
        } else if (giaTri instanceof Integer so) {
            o.setCellValue(so);
        } else if (giaTri instanceof TyLe tyLe) {
            o.setCellValue(tyLe.phanTram() / 100.0);
            o.setCellStyle(kieu.tyLe());
        } else if (giaTri instanceof LocalDate ngay) {
            o.setCellValue(ngay);
            o.setCellStyle(kieu.ngay());
        } else if (giaTri instanceof LocalDateTime luc) {
            o.setCellValue(luc);
            o.setCellStyle(kieu.ngayGio());
        } else if (giaTri != null && !giaTri.toString().isEmpty()) {
            o.setCellValue(giaTri.toString());
        }
    }

    private static void chinhBeRong(Sheet sheet, int soCot) {
        for (int i = 0; i < soCot; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, Math.min(RONG_TOI_DA,
                    sheet.getColumnWidth(i) + RONG_THEM));
        }
    }

    private static List<String> tieuDeBaoCaoThu(
            List<KhoanBaoCaoThu> cacKhoan) {
        List<String> ketQua = new ArrayList<>(List.of(
                "STT", "Căn hộ", "Chủ hộ"));
        for (KhoanBaoCaoThu khoan : cacKhoan) {
            ketQua.add(khoan.ten());
        }
        ketQua.addAll(List.of("Tổng", "Ngày thu", "Số biên lai",
                "Hình thức", "Ghi chú"));
        return ketQua;
    }

    private static List<List<Object>> duLieuBaoCaoThu(
            List<KhoanBaoCaoThu> cacKhoan, List<DongBaoCaoThu> cacPhieu,
            Map<Integer, BigDecimal> tongTheoKhoan, BigDecimal tongTatCa) {
        List<List<Object>> ketQua = new ArrayList<>();
        for (DongBaoCaoThu phieu : cacPhieu) {
            List<Object> dong = new ArrayList<>(List.of(
                    phieu.stt(), giaTri(phieu.maCanHo()),
                    giaTri(phieu.tenChuHo())));
            for (KhoanBaoCaoThu khoan : cacKhoan) {
                dong.add(phieu.tienTheoKhoan().getOrDefault(
                        khoan.id(), BigDecimal.ZERO));
            }
            dong.add(phieu.tongTien());
            dong.add(phieu.thoiDiem());
            dong.add(giaTri(phieu.soBienLai()));
            // Hai cột thêm sau mẫu sổ cũ (AC-050) nên đứng cuối.
            dong.add(phieu.hinhThuc() == null ? ""
                    : phieu.hinhThuc().getNhan());
            dong.add(giaTri(phieu.ghiChu()));
            ketQua.add(dong);
        }
        List<Object> tong = new ArrayList<>(List.of("", "", "Tổng cộng"));
        for (KhoanBaoCaoThu khoan : cacKhoan) {
            tong.add(tongTheoKhoan.getOrDefault(
                    khoan.id(), BigDecimal.ZERO));
        }
        tong.add(tongTatCa);
        tong.addAll(List.of("", "", "", ""));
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

    private static String giaTri(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }
}