package com.bluemoon.dao;

/**
 * Các loại lỗi CSDL người dùng cần phân biệt. Mỗi loại có một câu báo dễ
 * hiểu hiện ngay trên màn hình và phần chi tiết cho người cài đặt, chỉ mở
 * khi bấm "Chi tiết kỹ thuật". Lỗi cấu hình thì thử lại cũng không hết nên
 * câu báo không bảo thử lại.
 */
public enum LoaiLoiCsdl {

    /** Thiếu hoặc sai tệp config/db.properties. */
    THIEU_CAU_HINH("Ứng dụng trên máy này chưa được cài đặt kết nối tới máy "
            + "chủ dữ liệu. Vui lòng liên hệ Quản trị viên.",
            "Chưa có tệp config/db.properties, hoặc tệp thiếu url, user. Sao "
            + "chép config/db.properties.example thành config/db.properties, "
            + "điền tên đăng nhập và mật khẩu MySQL, rồi mở lại ứng dụng."),

    /** Không tới được máy chủ MySQL (chưa chạy, sai địa chỉ, mất mạng). */
    KHONG_TOI_MAY_CHU("Không thể kết nối tới máy chủ dữ liệu. Vui lòng kiểm "
            + "tra kết nối mạng rồi thử lại. Nếu vẫn lỗi, vui lòng liên hệ "
            + "Quản trị viên.",
            "Kiểm tra MySQL đã chạy và địa chỉ máy chủ trong "
            + "config/db.properties. Vừa sửa tệp này thì mở lại ứng dụng."),

    /** MySQL từ chối tên đăng nhập hoặc mật khẩu. */
    SAI_DANG_NHAP("Máy chủ dữ liệu từ chối kết nối của ứng dụng. Vui lòng "
            + "liên hệ Quản trị viên.",
            "MySQL từ chối tên đăng nhập hoặc mật khẩu. Kiểm tra user và "
            + "password trong config/db.properties, rồi mở lại ứng dụng."),

    /** Tài khoản MySQL chưa được cấp quyền trên CSDL. */
    KHONG_CO_QUYEN("Ứng dụng chưa được cấp quyền dùng dữ liệu trên máy chủ. "
            + "Vui lòng liên hệ Quản trị viên.",
            "Tài khoản MySQL chưa có quyền trên CSDL. Chạy lệnh GRANT trong "
            + "docs/setup.md, mục 3."),

    /** Chưa tạo CSDL hoặc thiếu bảng. */
    CHUA_DUNG_CSDL("Dữ liệu trên máy chủ chưa được cài đặt đầy đủ. Vui lòng "
            + "liên hệ Quản trị viên.",
            "Chưa có CSDL hoặc thiếu bảng. Chạy database/schema.sql rồi "
            + "database/seed.sql bằng tài khoản root (docs/setup.md, mục "
            + "3)."),

    /** Đang lưu thì hỏng và giao dịch chắc chắn đã được hoàn tác. */
    CHUA_LUU("Không lưu được dữ liệu. Vui lòng thử lại.",
            "MySQL không trả lại dòng vừa ghi. Giao dịch đã được hoàn tác."),

    /** Máy khác giữ khóa quá lâu, hoặc MySQL hủy một bên để gỡ khóa chéo. */
    DANG_BAN("Dữ liệu đang được xử lý ở máy khác. Vui lòng thử lại sau ít "
            + "giây.",
            "Hết thời gian chờ khóa. Giao dịch đã được hoàn tác."),

    /** Mất kết nối đúng lúc lưu nhân khẩu, máy chủ có thể đã lưu. */
    CHUA_RO_NHAN_KHAU("Chưa rõ nhân khẩu đã được lưu hay chưa. Vui lòng bấm "
            + "“Tải lại” và kiểm tra danh sách trước khi lưu lại.",
            "Mất kết nối đúng lúc lưu. Kiểm tra kết nối mạng và MySQL."),

    /** Lỗi khác khi đọc hoặc ghi dữ liệu. */
    KHAC("Không đọc hoặc lưu được dữ liệu. Vui lòng thử lại. Nếu vẫn lỗi, vui "
            + "lòng liên hệ Quản trị viên.",
            "Kiểm tra MySQL và config/db.properties.");

    private final String thongDiep;
    private final String chiTiet;

    LoaiLoiCsdl(String thongDiep, String chiTiet) {
        this.thongDiep = thongDiep;
        this.chiTiet = chiTiet;
    }

    /**
     * Câu báo cho người dùng.
     *
     * @return câu báo tiếng Việt, nói rõ cần làm gì
     */
    public String thongDiep() {
        return thongDiep;
    }

    /**
     * Phần chi tiết cho người cài đặt.
     *
     * @return nguyên nhân và cách sửa, có tên tệp, tên lệnh
     */
    public String chiTiet() {
        return chiTiet;
    }
}
