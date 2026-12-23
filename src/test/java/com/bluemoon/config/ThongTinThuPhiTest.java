package com.bluemoon.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Phần nơi nộp trên thông báo phí, đọc từ tệp không bắt buộc. */
class ThongTinThuPhiTest {

    @TempDir
    Path thuMuc;

    @Test
    void docDuBaDongTheoUtf8KeCaTepCoBom() throws IOException {
        assertEquals(List.of("Nơi nộp: Phòng quản lý, tầng 1",
                "Số tài khoản: STK thử", "Điện thoại liên hệ: ĐT thử"),
                doc("\uFEFFnoi_nop=Phòng quản lý, tầng 1\r\n"
                        + "so_tai_khoan = STK thử\ndien_thoai=ĐT thử\n"));
    }

    @Test
    void thieuTepHoacDongTrongThiKhongIn() throws IOException {
        assertEquals(List.of(), ThongTinThuPhi.cacDong(
                thuMuc.resolve("khong-co.properties")));
        assertEquals(List.of("Nơi nộp: Tầng 1"),
                doc("noi_nop=Tầng 1\nso_tai_khoan=  \n"));
        assertEquals(List.of(), doc(""));
    }

    @Test
    void tepSaiDangKhongBaoLoi() throws IOException {
        assertEquals(List.of(), doc("noi_nop=\\u12"));
        Path sai = thuMuc.resolve("sai.properties");
        Files.write(sai, new byte[] {(byte) 0xC3, (byte) 0x28});
        assertEquals(List.of(), ThongTinThuPhi.cacDong(sai));
    }

    @Test
    void tepMauChepNguyenKhongInChuGiuCho() {
        assertEquals(List.of(), ThongTinThuPhi.cacDong(Path.of("config",
                "thong-tin-thu-phi.properties.example")));
    }

    private List<String> doc(String noiDung) throws IOException {
        Path tep = thuMuc.resolve("thu.properties");
        Files.writeString(tep, noiDung);
        return ThongTinThuPhi.cacDong(tep);
    }
}
