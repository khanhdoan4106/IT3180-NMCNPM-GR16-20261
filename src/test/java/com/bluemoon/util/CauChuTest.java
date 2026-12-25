package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.LoaiLoiCsdl;
import com.bluemoon.model.LoaiDichVuThuHo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Quy ước câu chữ của giao diện (ui.md), đọc thẳng từ mã nguồn. */
class CauChuTest {

    private static final Pattern CHUOI =
            Pattern.compile("\"((?:\\\\.|[^\"\\\\\n])*)\"");
    private static final Pattern GHI_CHU =
            Pattern.compile("/\\*.*?\\*/|(?m)^\\s*//[^\n]*", Pattern.DOTALL);
    private static final Pattern THUOC_TINH =
            Pattern.compile("=\"([^\"]*)\"");
    private static final Pattern TEN_NHAC = Pattern.compile("“([^”]+)”");
    private static final Pattern TIENG_VIET =
            Pattern.compile("[À-ỹđĐ]");

    /** Kiểu tệp trong hộp lưu của Excel, và chỗ điền tên lúc chạy. */
    private static final Set<String> TEN_NGOAI = Set.of("CSV UTF-8", "%s");

    /** Gợi ý trong ô nhập giữ ngắn cho vừa ô. */
    private static final Set<String> GOI_Y_NGAN = Set.of(
            "Họ tên, nếu khác chủ hộ", "Họ tên, CCCD, mã căn hộ...");

    private static List<String> cacChuoi() throws IOException {
        List<String> ds = new ArrayList<>();
        for (Path tep : cacTep("src/main/java", ".java")) {
            String ma = GHI_CHU.matcher(Files.readString(tep))
                    .replaceAll("");
            Matcher m = CHUOI.matcher(ma);
            int cuoi = 0;
            boolean dau = true;
            while (m.find()) {
                // Hai đoạn chỉ cách nhau dấu + là một câu viết hai dòng.
                boolean noi = !dau && "+".equals(
                        ma.substring(cuoi, m.start()).strip());
                ds.add(noi ? ds.removeLast() + m.group(1) : m.group(1));
                cuoi = m.end();
                dau = false;
            }
        }
        for (Path tep : cacTep("src/main/resources", ".fxml")) {
            Matcher m = THUOC_TINH.matcher(Files.readString(tep));
            while (m.find()) {
                ds.add(m.group(1).replace("&#10;", "\n"));
            }
        }
        return ds;
    }

    private static List<Path> cacTep(String goc, String duoi)
            throws IOException {
        try (Stream<Path> cay = Files.walk(Path.of(goc))) {
            return cay.filter(p -> p.toString().endsWith(duoi)).toList();
        }
    }

    /** Tên nút, màn, tab, ô được nhắc phải khớp từng chữ với tên thật. */
    @Test
    void tenTrongNgoacKepKhopTenThat() throws IOException {
        List<String> cacChuoi = cacChuoi();
        Set<String> tenThat = new HashSet<>(TEN_NGOAI);
        for (String chuoi : cacChuoi) {
            for (String ten : chuoi.split("\\|")) {
                tenThat.add(ten.replaceFirst("^\\\\n| \\*$", ""));
            }
        }
        Set<String> sai = new TreeSet<>();
        int soTen = 0;
        for (String chuoi : cacChuoi) {
            Matcher m = TEN_NHAC.matcher(chuoi);
            while (m.find()) {
                soTen++;
                if (!tenThat.contains(m.group(1))) {
                    sai.add(m.group(1) + " trong: " + chuoi);
                }
            }
        }
        assertTrue(soTen > 50, "chỉ đọc được " + soTen + " tên");
        assertEquals(Set.of(), sai);
    }

    /** Nhắc một màn hình thì tên màn đặt trong “ ”. */
    @Test
    void tenManDuocNhacNamTrongNgoacKep() throws IOException {
        StringBuilder ten = new StringBuilder();
        for (ManHinh man : ManHinh.values()) {
            ten.append(ten.isEmpty() ? "" : "|").append(man.getTen());
        }
        assertEquals(Set.of(), viPham("(?<!\\p{L})(?:màn|tab|nút|ở) (?:" + ten
                + "|Tài khoản của tôi|Quản lý tài khoản|Tạo tài khoản"
                + "|Tra cứu phí|Thu khoản bắt buộc|Đóng góp)"));
    }

    @Test
    void dungMotCachGhi() throws IOException {
        assertEquals(Set.of(), viPham("\\b[Hh]ãy\\b|\\b[Đđ]ừng\\b"),
                "dùng “Vui lòng”");
        Set<String> lap = viPham("(?i)vui lòng.*vui lòng");
        // Câu báo lỗi có hai bước: thử lại, rồi mới liên hệ.
        lap.remove(LoaiLoiCsdl.KHONG_TOI_MAY_CHU.thongDiep());
        lap.remove(LoaiLoiCsdl.KHAC.thongDiep());
        lap.remove(LoiNgoaiDuKien.CAU);
        assertEquals(Set.of(), lap,
                "“Vui lòng” lặp trong một thông báo");
        assertEquals(Set.of(), viPham("(?i)phần mềm"), "dùng “Hệ thống”");
        assertEquals(Set.of(), viPham("(?i)chưa đóng(?! góp)|cần đóng"),
                "tiền thì “nộp”, “đóng” chỉ dùng cho khoản và hộp thoại");
        assertEquals(Set.of(), viPham("\\\\\"\\p{L}"), "dùng “ ”");
        assertEquals(Set.of(), viPham("(?<![\\w-\\[])\\d+-\\d+(?![\\w-])"),
                "khoảng số dùng –");
    }

    /** Các tên, câu đã đổi thì không quay lại. */
    @Test
    void tuCuKhongQuayLai() throws IOException {
        // “Đóng”, “mở lại” vẫn dùng cho hộp thoại, ứng dụng, tệp.
        assertEquals(Set.of(), viPham("(?i)đóng khoản|mở lại khoản"
                + "|khoản đã đóng|sửa và đóng|^Đã đóng$|\\(không đóng\\)"),
                "khoản thì “ngừng thu”, “thu trở lại”");
        Set<String> hoTen = viPham("(?i)họ tên");
        hoTen.removeAll(GOI_Y_NGAN);
        assertEquals(Set.of(), hoTen, "dùng “Họ và tên”");
        // “Nhập lại mật khẩu” là nhãn ô nên không tính.
        assertEquals(Set.of(), viPham("^(?:Hủy thêm|Hủy sửa|Không hủy"
                + "|Nhập lại|Đọc lại tệp|Về tất cả khoản|Khoản tháng"
                + "|Biên lai|Tôi thu hôm nay|Phiếu tôi vừa lập"
                + "|Ai có trong báo cáo|Hộ nào có trong danh sách)$"));
        assertEquals(Set.of(), viPham("(?i)nợ tháng trước|\\(kỳ "
                + "|người phụ trách máy"));
    }

    /** Từ khó hiểu hoặc hai nghĩa đã thay thì không quay lại. */
    @Test
    void khongDungTuNoiBo() throws IOException {
        Set<String> thuHo = viPham("(?i)thu hộ");
        // Tên lưu trong khoan_phi, chỉ để đối chiếu với CSDL đang chạy.
        for (LoaiDichVuThuHo dichVu : LoaiDichVuThuHo.values()) {
            assertTrue(thuHo.remove(dichVu.getTenKhoanThu()));
        }
        assertEquals(Set.of(), thuHo, "dùng “tiền điện, nước, internet”");
        assertEquals(Set.of(), viPham("(?i)tiền gốc|số gốc"),
                "dùng “số tiền ban đầu”");
        assertEquals(Set.of(), viPham("(?i)đánh dấu"),
                "dùng “ghi nhận chuyển đi”");
        assertEquals(Set.of(), viPham("(?i)tùy tâm"),
                "dùng “hộ tự chọn mức đóng góp”");
        assertEquals(Set.of(), viPham("(?i)thành viên"),
                "dùng “nhân khẩu”");
    }

    /**
     * Tên tệp, tên lệnh, mã dòng chỉ ở mục "Chi tiết kỹ thuật" (LoaiLoiCsdl)
     * và ở lỗi ném cho người lập trình, không màn nào hiện.
     */
    @Test
    void chuKyThuatKhongLenManHinh() throws IOException {
        Set<String> sai = viPham("MySQL|CSDL|\\.properties|\\.sql|GRANT"
                + "|\\bID\\b|#$|view/");
        for (LoaiLoiCsdl loai : LoaiLoiCsdl.values()) {
            sai.remove(loai.chiTiet());
        }
        sai.removeIf(cau -> cau.startsWith("Không nạp được view/")
                || cau.startsWith("Không có tệp view/")
                || cau.equals("; sao chép từ db.properties.example"));
        assertEquals(Set.of(), sai);
    }

    private static Set<String> viPham(String mau) throws IOException {
        Pattern p = Pattern.compile(mau, Pattern.UNICODE_CHARACTER_CLASS);
        Set<String> sai = new TreeSet<>();
        for (String chuoi : cacChuoi()) {
            if (TIENG_VIET.matcher(chuoi).find()
                    && p.matcher(chuoi).find()) {
                sai.add(chuoi);
            }
        }
        return sai;
    }
}
