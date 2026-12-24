package com.bluemoon.dao;

import com.bluemoon.model.BienLai;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.NguoiDung;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/** Đọc thông tin phiếu thu và ghi nhận số lần in biên lai. */
public interface BienLaiDao {

    /**
     * Các phiếu khớp bộ lọc, mới nhất trước, chưa kèm các khoản.
     *
     * @param loc bộ lọc
     * @param sauId lấy tiếp các phiếu cũ hơn phiếu này, {@code null} thì
     *        lấy từ phiếu mới nhất
     * @param gioiHan số phiếu tối đa
     * @return danh sách phiếu thu
     */
    List<BienLai> tim(LocPhieuThu loc, Integer sauId, int gioiHan);

    /**
     * Các phiếu một người vừa lập, kể cả phiếu đã hủy, chưa kèm các khoản.
     *
     * @param nguoiThuId tài khoản lập phiếu
     * @param gioiHan số phiếu nhiều nhất
     * @return phiếu mới nhất trước
     */
    List<BienLai> phieuVuaLap(int nguoiThuId, int gioiHan);

    /**
     * Đếm số phiếu khớp bộ lọc.
     *
     * @param loc bộ lọc
     * @return số phiếu
     */
    int dem(LocPhieuThu loc);

    /**
     * Các tháng đã lập phiếu, kể cả tháng chỉ có phiếu đã hủy.
     *
     * @return danh sách tháng, mới nhất trước
     */
    List<YearMonth> cacThangCoPhieu();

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
