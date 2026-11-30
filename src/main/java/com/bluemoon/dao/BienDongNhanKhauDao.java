package com.bluemoon.dao;

import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.LoaiBienDong;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Truy cập lịch sử biến động nhân khẩu (US-027). */
public interface BienDongNhanKhauDao {

    /**
     * Ghi một dòng biến động bằng chính kết nối của giao dịch nghiệp vụ.
     *
     * @param ketNoi kết nối đang ở trong transaction
     * @param hoId mã hộ gia đình
     * @param nhanKhauId mã nhân khẩu
     * @param loai loại biến động
     * @param ngay ngày xảy ra biến động
     * @param ghiChu ghi chú bổ sung, có thể null
     * @param nguoiGhiId mã tài khoản người thực hiện
     * @throws SQLException khi không ghi được; bên gọi phải rollback
     */
    void ghi(Connection ketNoi, int hoId, int nhanKhauId,
            LoaiBienDong loai, LocalDate ngay, String ghiChu,
            int nguoiGhiId) throws SQLException;

    /**
     * Lấy lịch sử biến động của một hộ, mới nhất trước (AC-079).
     *
     * @param hoId mã hộ gia đình
     * @return danh sách biến động
     */
    List<BienDongNhanKhau> layTheoHo(int hoId);
}