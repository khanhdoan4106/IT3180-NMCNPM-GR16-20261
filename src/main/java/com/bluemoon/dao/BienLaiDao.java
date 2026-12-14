package com.bluemoon.dao;

import com.bluemoon.model.BienLai;
import com.bluemoon.model.NguoiDung;
import java.util.List;
import java.util.Optional;

/** Đọc thông tin phiếu thu và ghi nhận số lần in biên lai. */
public interface BienLaiDao {

    /**
     * Danh sách phiếu thu mới nhất.
     *
     * @return tối đa 500 phiếu thu
     */
    List<BienLai> danhSachMoiNhat();

    /**
     * Đọc một phiếu thu kèm các khoản.
     *
     * @param phieuId mã phiếu thu
     * @return phiếu nếu tồn tại
     */
    Optional<BienLai> tim(int phieuId);

    /**
     * Kiểm tra người in còn được ghi, gọi trước khi gửi tới máy in.
     *
     * @param nguoi người đang đăng nhập
     * @throws LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa hoặc đổi vai trò
     */
    void kiemTraNguoiIn(NguoiDung nguoi);

    /**
     * Tăng số lần in sau khi máy in đã nhận biên lai; kiểm tài khoản trong
     * cùng giao dịch (giả định 17).
     *
     * @param phieuId mã phiếu thu
     * @param nguoi người đang đăng nhập
     * @return số lần in mới
     * @throws LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa hoặc đổi vai trò
     */
    int ghiNhanDaIn(int phieuId, NguoiDung nguoi);
}
