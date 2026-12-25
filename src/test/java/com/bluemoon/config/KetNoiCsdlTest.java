package com.bluemoon.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KetNoiCsdlTest {

    @TempDir
    Path thuMuc;

    @Test
    void docDuCauHinh() throws IOException, SQLException {
        Path tep = thuMuc.resolve("db.properties");
        Files.writeString(tep, "url=jdbc:mysql://localhost:3306/bluemoon\n"
                + "user=bluemoon\npassword=mk\n");
        Properties cauHinh = KetNoiCsdl.docCauHinh(tep);
        assertEquals("bluemoon", cauHinh.getProperty("user"));
    }

    @Test
    void thieuTepThiBaoLoi() {
        assertThrows(SQLException.class,
                () -> KetNoiCsdl.docCauHinh(thuMuc.resolve("khong-co")));
    }

    @Test
    void thieuUrlThiBaoLoi() throws IOException {
        Path tep = thuMuc.resolve("db.properties");
        Files.writeString(tep, "user=bluemoon\n");
        assertThrows(SQLException.class, () -> KetNoiCsdl.docCauHinh(tep));
    }

    private static Properties cauHinh(String url) {
        Properties kq = new Properties();
        kq.setProperty("url", url);
        kq.setProperty("user", "u");
        kq.setProperty("password", "p");
        return kq;
    }

    @Test
    void datThoiGianChoKhiUrlChuaGhi() {
        Properties mac = KetNoiCsdl.thuocTinh(cauHinh(
                "jdbc:mysql://localhost:3306/bluemoon"));
        assertEquals("5000", mac.getProperty("connectTimeout"));
        assertEquals("30000", mac.getProperty("socketTimeout"));
        assertEquals("u", mac.getProperty("user"));

        Properties rieng = KetNoiCsdl.thuocTinh(cauHinh(
                "jdbc:mysql://localhost/x?connecttimeout=1&socketTimeout=2"));
        assertNull(rieng.getProperty("connectTimeout"));
        assertNull(rieng.getProperty("socketTimeout"));
    }

    /** Máy chủ nhận kết nối mà không trả lời: báo lỗi, không đứng mãi. */
    @Test
    void mayChuNhanKetNoiMaKhongTraLoiThiBaoLoi() throws IOException {
        try (ServerSocket cam = new ServerSocket(0, 5,
                InetAddress.getLoopbackAddress())) {
            Properties p = cauHinh("jdbc:mysql://127.0.0.1:"
                    + cam.getLocalPort() + "/x?socketTimeout=700");
            assertTimeoutPreemptively(Duration.ofSeconds(10),
                    () -> assertThrows(SQLException.class,
                            () -> KetNoiCsdl.moKetNoi(p)));
        }
    }
}
