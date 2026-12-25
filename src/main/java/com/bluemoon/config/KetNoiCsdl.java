package com.bluemoon.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Mở kết nối tới CSDL MySQL theo tệp {@code config/db.properties} (khóa
 * {@code url}, {@code user}, {@code password}). Tệp này nằm ngoài git;
 * mẫu ở {@code config/db.properties.example}. Mật khẩu không viết trong mã.
 */
public final class KetNoiCsdl {

    /** Đường dẫn tệp cấu hình, tính từ thư mục chạy ứng dụng. */
    public static final Path TEP_CAU_HINH = Path.of("config", "db.properties");

    /**
     * Thời gian chờ, tính bằng mili giây: không tới được máy chủ thì báo
     * sau 5 giây, máy chủ nhận lệnh mà không trả lời thì báo sau 30 giây,
     * không để cửa sổ đứng mãi. Url đã ghi giá trị riêng thì theo url.
     */
    private static final Map<String, String> THOI_GIAN_CHO = Map.of(
            "connectTimeout", "5000", "socketTimeout", "30000");

    /**
     * Chờ máy khác nhả khóa tối đa 10 giây, để hết giờ chờ khóa trước khi
     * hết giờ chờ trả lời và báo được đúng nguyên nhân.
     */
    private static final String SQL_DAT_PHIEN = "SET time_zone = '+07:00', "
            + "SESSION innodb_lock_wait_timeout = 10";

    private KetNoiCsdl() {
    }

    /**
     * Mở một kết nối mới theo tệp cấu hình mặc định.
     *
     * @return kết nối mới; người gọi tự đóng
     * @throws SQLException khi thiếu cấu hình hoặc không kết nối được
     */
    public static Connection moKetNoi() throws SQLException {
        return moKetNoi(docCauHinh(TEP_CAU_HINH));
    }

    /**
     * Mở kết nối theo cấu hình cho trước, đặt múi giờ phiên là giờ Việt Nam
     * để {@code NOW()} và {@code CURRENT_TIMESTAMP} (giờ lập phiếu, giờ nhật
     * ký) không phụ thuộc múi giờ của máy chủ MySQL, và đặt thời gian chờ.
     *
     * @param cauHinh có {@code url}, {@code user}, {@code password}
     * @return kết nối mới; người gọi tự đóng
     * @throws SQLException khi không kết nối được
     */
    public static Connection moKetNoi(Properties cauHinh)
            throws SQLException {
        Connection ketNoi = DriverManager.getConnection(
                cauHinh.getProperty("url"), thuocTinh(cauHinh));
        try (Statement lenh = ketNoi.createStatement()) {
            lenh.execute(SQL_DAT_PHIEN);
        } catch (SQLException e) {
            ketNoi.close();
            throw e;
        }
        return ketNoi;
    }

    /** Tên đăng nhập, mật khẩu và thời gian chờ mà url chưa ghi. */
    static Properties thuocTinh(Properties cauHinh) {
        Properties kq = new Properties();
        for (String khoa : new String[] {"user", "password"}) {
            if (cauHinh.getProperty(khoa) != null) {
                kq.setProperty(khoa, cauHinh.getProperty(khoa));
            }
        }
        String url = cauHinh.getProperty("url").toLowerCase(Locale.ROOT);
        THOI_GIAN_CHO.forEach((khoa, giaTri) -> {
            if (!url.contains(khoa.toLowerCase(Locale.ROOT) + "=")) {
                kq.setProperty(khoa, giaTri);
            }
        });
        return kq;
    }

    /**
     * Đọc tệp cấu hình kết nối.
     *
     * @param tep đường dẫn tệp {@code .properties}
     * @return cấu hình có đủ {@code url} và {@code user}
     * @throws LoiCauHinh khi thiếu tệp, không đọc được hoặc thiếu khóa
     */
    public static Properties docCauHinh(Path tep) throws LoiCauHinh {
        Properties cauHinh = new Properties();
        try (InputStream vao = Files.newInputStream(tep)) {
            cauHinh.load(vao);
        } catch (IOException e) {
            throw new LoiCauHinh("Thiếu hoặc không đọc được tệp cấu hình "
                    + tep + "; sao chép từ db.properties.example", e);
        }
        for (String khoa : new String[] {"url", "user"}) {
            String giaTri = cauHinh.getProperty(khoa);
            if (giaTri == null || giaTri.isBlank()) {
                throw new LoiCauHinh("Tệp " + tep + " thiếu khóa " + khoa,
                        null);
            }
        }
        return cauHinh;
    }
}
