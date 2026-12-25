package com.bluemoon.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/** Kết nối của ứng dụng dùng giờ Việt Nam trên MySQL thật. */
class KetNoiCsdlIT {

    @Test
    void phienKetNoiDungGioVietNam() throws SQLException {
        Properties cauHinh = new Properties();
        cauHinh.setProperty("url", System.getenv("BLUEMOON_DB_URL"));
        cauHinh.setProperty("user", System.getenv("BLUEMOON_DB_USER"));
        String matKhau = System.getenv("BLUEMOON_DB_PASSWORD");
        cauHinh.setProperty("password", matKhau == null ? "" : matKhau);

        try (Connection kn = KetNoiCsdl.moKetNoi(cauHinh);
                Statement lenh = kn.createStatement();
                ResultSet kq = lenh.executeQuery(
                        "SELECT @@session.time_zone, "
                        + "@@session.innodb_lock_wait_timeout")) {
            kq.next();
            assertEquals("+07:00", kq.getString(1));
            assertEquals(10, kq.getInt(2));
        }
    }
}
