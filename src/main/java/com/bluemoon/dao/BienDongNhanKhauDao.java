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
     * Đính chính ngày của các dòng chuyển đến cùng hộ khi sửa ngày chuyển
     * đến của hộ (giả định 60), bằng chính kết nối của giao dịch đó. Chỉ
     * đổi dòng có ngày trùng ngày cũ của hộ; người vào hộ ngày khác giữ
     * ngày của họ. Người ghi và thời điểm ghi giữ nguyên.
     *
     * @param ketNoi kết nối đang ở trong transaction
     * @param hoId mã hộ gia đình
     * @param ngayCu ngày chuyển đến cũ của hộ
     * @param ngayMoi ngày chuyển đến mới của hộ
     * @throws SQLException khi không ghi được; bên gọi phải rollback
     */
    void suaNgayChuyenDen(Connection ketNoi, int hoId, LocalDate ngayCu,
            LocalDate ngayMoi) throws SQLException;

    /**
     * Đính chính dòng biến động của một đợt tạm trú, tạm vắng khi sửa đợt
     * (giả định 60), bằng chính kết nối của giao dịch đó. Dòng cần sửa là
     * dòng của người đó có loại và ngày trùng đợt cũ; các đợt của một người
     * không chồng ngày nên chỉ có một. Người ghi và thời điểm ghi giữ
     * nguyên.
     *
     * @param ketNoi kết nối đang ở trong transaction
     * @param nhanKhauId người của đợt
     * @param loaiCu loại cũ của đợt
     * @param ngayCu ngày bắt đầu cũ
     * @param loaiMoi loại mới
     * @param ngayMoi ngày bắt đầu mới
     * @param ghiChu ghi chú mới
     * @throws SQLException khi không ghi được; bên gọi phải rollback
     */
    void suaDotTamTru(Connection ketNoi, int nhanKhauId, LoaiBienDong loaiCu,
            LocalDate ngayCu, LoaiBienDong loaiMoi, LocalDate ngayMoi,
            String ghiChu) throws SQLException;

    /**
     * Lấy lịch sử biến động của một hộ, mới nhất trước (AC-079).
     *
     * @param hoId mã hộ gia đình
     * @return danh sách biến động
     */
    List<BienDongNhanKhau> layTheoHo(int hoId);
}