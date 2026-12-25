package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertEquals(Set.of(), viPham("(?i)vui lòng.*vui lòng"),
                "“Vui lòng” lặp trong một thông báo");
        assertEquals(Set.of(), viPham("(?i)phần mềm"), "dùng “Hệ thống”");
        assertEquals(Set.of(), viPham("(?i)chưa đóng|cần đóng"),
                "tiền thì “nộp”, “đóng” chỉ dùng cho khoản và hộp thoại");
        assertEquals(Set.of(), viPham("\\\\\"\\p{L}"), "dùng “ ”");
        assertEquals(Set.of(), viPham("(?<![\\w-\\[])\\d+-\\d+(?![\\w-])"),
                "khoảng số dùng –");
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
