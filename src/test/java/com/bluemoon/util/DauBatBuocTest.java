package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

/** Dấu * của ô bắt buộc: chỗ tô đỏ, câu giải thích, nhãn còn thiếu. */
class DauBatBuocTest {

    private static final Path VIEW =
            Path.of("src/main/resources/com/bluemoon/view");

    @Test
    void timDungDauSaoOMoiKieuNhan() {
        assertEquals(10, DauBatBuoc.viTri("Mã căn hộ *"));
        assertEquals(24, DauBatBuoc.viTri("Nơi thường trú (tạm trú *)"));
        assertEquals(13, DauBatBuoc.viTri("Các ô có dấu * là bắt buộc."));
        assertEquals(13, DauBatBuoc.viTri("Các ô có dấu *\nlà bắt buộc."));
        assertEquals(20, DauBatBuoc.viTri("Đơn giá mới (đ/m²)  *"));
    }

    @Test
    void khongToDauSaoTrongDuLieuHayNhanKhongBatBuoc() {
        assertEquals(-1, DauBatBuoc.viTri("Ghi chú"));
        assertEquals(-1, DauBatBuoc.viTri("Quỹ 5*sao"));
        assertEquals(-1, DauBatBuoc.viTri("Quỹ * vì trẻ em"));
        assertEquals(-1, DauBatBuoc.viTri(""));
        assertEquals(-1, DauBatBuoc.viTri(null));
    }

    @Test
    void mauTrungMauLoiCuaCss() throws IOException {
        Matcher m = Pattern.compile("-mau-loi: (#\\w+);").matcher(
                Files.readString(Path.of("src/main/resources/com/bluemoon"
                        + "/css/giao-dien.css")));
        assertTrue(m.find());
        assertEquals(Color.web(m.group(1)), DauBatBuoc.MAU);
    }

    /** Hai tab của Thu phí dùng chung câu giải thích ở thu-phi.fxml. */
    @Test
    void manNaoCoDauSaoCungCoCauGiaiThich() throws IOException {
        try (Stream<Path> cacTep = Files.list(VIEW)) {
            for (Path tep : cacTep.toList()) {
                String ten = tep.getFileName().toString();
                String noiDung = Files.readString(
                        List.of("thu-khoan.fxml", "dong-gop.fxml")
                                .contains(ten) ? VIEW.resolve("thu-phi.fxml")
                                : tep);
                if (Files.readString(tep).contains(" *\"")) {
                    assertTrue(noiDung.contains("dấu * là bắt buộc"), ten);
                }
            }
        }
    }

    /** Ô mà Service từ chối khi trống thì nhãn phải có dấu *. */
    @Test
    void oServiceBatBuocDeuCoDauSao() throws IOException {
        Map<String, List<String>> batBuoc = Map.of(
                "dang-nhap", List.of("Tên đăng nhập", "Mật khẩu"),
                "ho-gia-dinh", List.of("Mã căn hộ", "Loại căn hộ",
                        "Tầng (1–30)", "Diện tích (m²)", "Tên chủ hộ",
                        "Ngày sinh chủ hộ", "Giới tính", "Ngày chuyển đến",
                        "Loại cư trú chủ hộ"),
                "nhan-khau", List.of("Hộ gia đình", "Họ và tên", "Ngày sinh",
                        "Giới tính", "Quan hệ với chủ hộ", "Loại cư trú"),
                "tam-tru-tam-vang", List.of("Nhân khẩu", "Loại", "Từ ngày",
                        "Đến ngày"),
                "phuong-tien", List.of("Hộ gia đình", "Loại xe", "Biển số",
                        "Ngày bắt đầu gửi"),
                "bao-cao-nhan-khau", List.of("Loại", "Ngày báo cáo"),
                "danh-muc-khoan-thu", List.of("Tên khoản thu",
                        "Hình thức đóng góp", "Ngày bắt đầu", "Ngày kết thúc",
                        "Khoản phí", "Đơn giá mới"),
                "tao-tai-khoan", List.of("Tên đăng nhập", "Họ tên",
                        "Vai trò", "Mật khẩu", "Nhập lại mật khẩu"),
                "tai-khoan-cua-toi", List.of("Họ tên", "Mật khẩu hiện tại",
                        "Mật khẩu mới", "Nhập lại mật khẩu mới"));
        for (Map.Entry<String, List<String>> man : batBuoc.entrySet()) {
            String fxml = Files.readString(
                    VIEW.resolve(man.getKey() + ".fxml"));
            for (String nhan : man.getValue()) {
                assertTrue(fxml.contains("text=\"" + nhan + " *\""),
                        man.getKey() + ": " + nhan);
            }
        }
    }
}
