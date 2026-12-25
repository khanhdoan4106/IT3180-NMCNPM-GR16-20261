package com.bluemoon;

import java.util.Locale;
import java.util.TimeZone;
import javafx.application.Application;

/**
 * Điểm vào của ứng dụng. Lớp này không kế thừa {@link Application}, nên
 * chạy được bằng nút Run của IntelliJ trên classpath thường mà không gặp
 * lỗi "JavaFX runtime components are missing".
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * Khởi động giao diện JavaFX.
     *
     * @param args tham số dòng lệnh, chuyển nguyên cho JavaFX
     */
    public static void main(String[] args) {
        datMuiGio();
        datNgonNgu();
        Application.launch(App.class, args);
    }

    /**
     * Dùng giờ Việt Nam dù Windows để múi giờ khác, để ngày giờ đọc từ
     * CSDL, in trên biên lai và "hôm nay" khớp giờ máy chủ. Phải gọi trước
     * mọi thao tác ngày giờ và kết nối.
     */
    static void datMuiGio() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
    }

    /**
     * Dùng tiếng Việt cho cả phần do JavaFX tự vẽ (tên tháng, thứ trong
     * lịch, tuần bắt đầu từ Thứ Hai) dù Windows để tiếng Anh. Phải gọi
     * trước khi JavaFX khởi động.
     */
    static void datNgonNgu() {
        Locale.setDefault(Locale.forLanguageTag("vi-VN"));
    }
}
