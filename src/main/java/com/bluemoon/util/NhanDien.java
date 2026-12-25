package com.bluemoon.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;
import javafx.scene.image.Image;

/** Biểu tượng cửa sổ và số phiên bản của bản đang chạy. */
public final class NhanDien {

    private static final String THU_MUC = "/com/bluemoon/";

    private NhanDien() {
    }

    /**
     * Biểu tượng BlueMoon các cỡ, cho cửa sổ và thanh tác vụ; Windows tự
     * chọn cỡ hợp với màn hình.
     *
     * @return các ảnh từ nhỏ đến lớn
     */
    public static List<Image> bieuTuong() {
        return Stream.of(16, 32, 48, 64, 128, 256)
                .map(co -> new Image(NhanDien.class.getResource(THU_MUC
                        + "icon/bluemoon-" + co + ".png").toExternalForm()))
                .toList();
    }

    /**
     * Số phiên bản Maven ghi vào bản đóng gói từ {@code pom.xml}.
     *
     * @return vd "Phiên bản 2.1.0"; rỗng khi chạy từ mã chưa qua Maven
     */
    public static String phienBan() {
        Properties p = new Properties();
        try (InputStream tep = NhanDien.class.getResourceAsStream(
                THU_MUC + "phien-ban.properties")) {
            if (tep != null) {
                p.load(tep);
            }
        } catch (IOException e) {
            return "";
        }
        return cauPhienBan(p.getProperty("phien-ban"));
    }

    static String cauPhienBan(String so) {
        return so == null || so.isBlank() || so.contains("$") ? ""
                : "Phiên bản " + so.strip();
    }
}
