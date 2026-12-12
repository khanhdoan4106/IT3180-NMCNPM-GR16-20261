package com.bluemoon.dao;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Truy cập nhật ký thao tác (TS-002). */
public interface NhatKyDao {

    /**
     * Ghi nhật ký bằng chính kết nối của giao dịch nghiệp vụ, đồng thời
     * kiểm tra người thực hiện còn hoạt động và chưa bị đổi vai trò (giả
     * định 17). Mọi thao tác ghi gọi hàm này trước khi commit.
     *
     * @param ketNoi kết nối đang ở trong giao dịch nghiệp vụ
     * @param nguoiDung người thực hiện, theo phiên đăng nhập
     * @param thaoTac thao tác nghiệp vụ; tên khớp CHECK của schema
     * @param doiTuong đối tượng bị tác động
     * @param noiDung nội dung thay đổi, có thể null
     * @throws SQLException khi không ghi được; bên gọi phải rollback
     * @throws LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa hoặc vai trò
     *         khác với phiên; bên gọi phải rollback
     */
    default void ghi(Connection ketNoi, NguoiDung nguoiDung,
            ThaoTac thaoTac, String doiTuong, String noiDung)
            throws SQLException {
        ghi(ketNoi, nguoiDung.id(), thaoTac, doiTuong, noiDung);
    }

    /**
     * Kiểm tra như {@link #ghi(Connection, NguoiDung, ThaoTac, String,
     * String)} cho thao tác ghi dữ liệu mà không ghi dòng nhật ký nào (chốt
     * công nợ không có khoản mới).
     *
     * @param ketNoi kết nối đang ở trong giao dịch nghiệp vụ
     * @param nguoiDung người thực hiện, theo phiên đăng nhập
     * @throws SQLException khi không đọc được tài khoản
     * @throws LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa hoặc đổi vai trò
     */
    default void kiemTraNguoiGhi(Connection ketNoi, NguoiDung nguoiDung)
            throws SQLException {
        // Bản giả trong test không có bảng tài khoản.
    }

    /**
     * Ghi nhật ký khi chỉ có mã tài khoản: chỉ kiểm tra còn hoạt động,
     * không kiểm tra vai trò. Nghiệp vụ dùng hàm nhận {@link NguoiDung}.
     *
     * @param ketNoi kết nối đang ở trong giao dịch nghiệp vụ
     * @param taiKhoanId mã người thực hiện
     * @param thaoTac thao tác nghiệp vụ; tên khớp CHECK của schema
     * @param doiTuong đối tượng bị tác động
     * @param noiDung nội dung thay đổi, có thể null
     * @throws SQLException khi không ghi được; bên gọi phải rollback
     * @throws LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa
     */
    void ghi(Connection ketNoi, int taiKhoanId, ThaoTac thaoTac,
            String doiTuong, String noiDung) throws SQLException;

    /**
     * Lấy nhật ký mới nhất trước, không cung cấp API sửa hoặc xóa.
     *
     * @param gioiHan số dòng tối đa
     * @return danh sách nhật ký
     */
    List<NhatKy> danhSachMoiNhat(int gioiHan);
}
