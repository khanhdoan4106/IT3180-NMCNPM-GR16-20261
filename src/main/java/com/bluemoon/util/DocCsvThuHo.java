package com.bluemoon.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Đọc tệp CSV thông báo thu hộ điện, nước, internet (US-025, giả định 69):
 * UTF-8 (có hoặc không BOM), dòng đầu
 * {@code ma_can_ho,loai_dich_vu,ky,so_tien}, phân cách bằng dấu phẩy hoặc
 * dấu chấm phẩy (Excel tiếng Việt).
 */
public final class DocCsvThuHo {

    private static final List<String> COT_CHUAN = List.of(
            "ma_can_ho", "loai_dich_vu", "ky", "so_tien");
    private static final String LOI_TIEU_DE =
            "Dòng tiêu đề tệp CSV phải là: ma_can_ho,loai_dich_vu,ky,so_tien.";
    private static final String LOI_SO_COT =
            "Dòng phải có đủ bốn cột (ma_can_ho, loai_dich_vu, ky, so_tien).";

    /**
     * Một dòng dữ liệu đọc từ tệp CSV trước khi kiểm tra nghiệp vụ.
     *
     * @param soDong số dòng vật lý trong tệp (dòng tiêu đề là 1)
     * @param maCanHo cột 1
     * @param loaiDichVu cột 2
     * @param ky cột 3
     * @param soTien cột 4
     * @param loiCauTruc lỗi cấu trúc cột nếu khác 4 cột; {@code null} nếu đủ
     */
    public record DongTho(
            int soDong,
            String maCanHo,
            String loaiDichVu,
            String ky,
            String soTien,
            String loiCauTruc) {
    }

    private DocCsvThuHo() {
    }

    /**
     * Nội dung tệp mẫu: dòng tiêu đề và mỗi dịch vụ một dòng ví dụ.
     *
     * @param ky tháng ghi trong các dòng ví dụ
     * @return chữ của tệp CSV
     */
    public static String tepMau(YearMonth ky) {
        String thang = DateTimeFormatter.ofPattern("MM/yyyy").format(ky);
        return String.join("\r\n", String.join(",", COT_CHUAN),
                "A0601,DIEN," + thang + ",452000",
                "A0601,NUOC," + thang + ",120000",
                "A0601,INTERNET," + thang + ",220000", "");
    }

    /**
     * Đọc toàn bộ các dòng dữ liệu từ tệp CSV UTF-8.
     *
     * @param tep đường dẫn tệp CSV
     * @return danh sách dòng dữ liệu (bỏ qua dòng trống)
     * @throws IOException khi không mở hoặc không đọc được tệp
     * @throws IllegalArgumentException khi tệp rỗng hoặc sai dòng tiêu đề
     */
    public static List<DongTho> doc(Path tep) throws IOException {
        if (tep == null) {
            throw new IllegalArgumentException("Vui lòng chọn tệp CSV.");
        }
        try (BufferedReader boDoc = Files.newBufferedReader(
                tep, StandardCharsets.UTF_8)) {
            return doc(boDoc);
        }
    }

    /**
     * Đọc toàn bộ các dòng dữ liệu từ nguồn ký tự (tiện cho kiểm thử).
     *
     * @param nguon nguồn đọc CSV
     * @return danh sách dòng dữ liệu (bỏ qua dòng trống)
     * @throws IOException khi lỗi đọc
     * @throws IllegalArgumentException khi nguồn rỗng hoặc sai dòng tiêu đề
     */
    public static List<DongTho> doc(Reader nguon) throws IOException {
        if (nguon == null) {
            throw new IllegalArgumentException("Nguồn đọc CSV không hợp lệ.");
        }
        BufferedReader boDoc = nguon instanceof BufferedReader br
                ? br : new BufferedReader(nguon);
        String dongDau = boDoc.readLine();
        if (dongDau == null) {
            throw new IllegalArgumentException("Tệp CSV trống.");
        }
        dongDau = boBom(dongDau);
        char dauPhanCach = timDauPhanCach(dongDau);

        List<DongTho> ketQua = new ArrayList<>();
        String dong;
        int soDong = 1;
        while ((dong = boDoc.readLine()) != null) {
            soDong++;
            if (dong.isBlank()) {
                continue;
            }
            List<String> cot = tachDong(dong, dauPhanCach);
            if (cot.size() != COT_CHUAN.size()) {
                ketQua.add(new DongTho(soDong, layCot(cot, 0), layCot(cot, 1),
                        layCot(cot, 2), layCot(cot, 3), LOI_SO_COT));
            } else {
                ketQua.add(new DongTho(soDong, layCot(cot, 0), layCot(cot, 1),
                        layCot(cot, 2), layCot(cot, 3), null));
            }
        }
        return ketQua;
    }

    private static String boBom(String chuoi) {
        if (!chuoi.isEmpty() && chuoi.charAt(0) == '\uFEFF') {
            return chuoi.substring(1);
        }
        return chuoi;
    }

    private static char timDauPhanCach(String dongTieuDe) {
        if (khopTieuDe(tachDong(dongTieuDe, ','))) {
            return ',';
        }
        if (khopTieuDe(tachDong(dongTieuDe, ';'))) {
            return ';';
        }
        throw new IllegalArgumentException(LOI_TIEU_DE);
    }

    private static boolean khopTieuDe(List<String> cot) {
        if (cot.size() != COT_CHUAN.size()) {
            return false;
        }
        for (int i = 0; i < COT_CHUAN.size(); i++) {
            String ten = cot.get(i).strip().toLowerCase(Locale.ROOT);
            if (!COT_CHUAN.get(i).equals(ten)) {
                return false;
            }
        }
        return true;
    }

    private static String layCot(List<String> cot, int viTri) {
        return viTri < cot.size() ? cot.get(viTri).strip() : "";
    }

    /** Tách một dòng CSV theo dấu phân cách, hỗ trợ chuỗi bọc ngoặc kép. */
    static List<String> tachDong(String dong, char dauPhanCach) {
        List<String> cacCot = new ArrayList<>();
        StringBuilder o = new StringBuilder();
        boolean trongNgoac = false;
        int n = dong.length();
        for (int i = 0; i < n; i++) {
            char c = dong.charAt(i);
            if (trongNgoac) {
                if (c == '"') {
                    if (i + 1 < n && dong.charAt(i + 1) == '"') {
                        o.append('"');
                        i++;
                    } else {
                        trongNgoac = false;
                    }
                } else {
                    o.append(c);
                }
            } else if (c == '"' && o.isEmpty()) {
                trongNgoac = true;
            } else if (c == dauPhanCach) {
                cacCot.add(o.toString());
                o.setLength(0);
            } else {
                o.append(c);
            }
        }
        cacCot.add(o.toString());
        return cacCot;
    }
}
