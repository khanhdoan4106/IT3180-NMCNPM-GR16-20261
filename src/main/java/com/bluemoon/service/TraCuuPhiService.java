package com.bluemoon.service;

import com.bluemoon.dao.TraCuuPhiDao;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.TimKiem;
import java.math.BigDecimal;
import java.util.List;

/**
 * Nghiệp vụ tra cứu công nợ phí theo mã căn hộ hoặc tên chủ hộ (US-010).
 */
public class TraCuuPhiService {

    private final TraCuuPhiDao dao;

    /**
     * Khởi tạo dịch vụ tra cứu phí.
     *
     * @param dao lớp truy cập dữ liệu công nợ
     */
    public TraCuuPhiService(TraCuuPhiDao dao) {
        this.dao = dao;
    }

    /**
     * Kết quả chi tiết công nợ của một hộ gia đình.
     *
     * @param cacKhoanNo danh sách khoản bắt buộc chưa đóng lớn hơn 0
     * @param tongNo tổng số tiền còn phải nộp (đồng)
     */
    public record KetQuaCongNo(List<KhoanNo> cacKhoanNo, BigDecimal tongNo) {
    }

    /**
     * Tìm các hộ phục vụ tra cứu phí theo mã căn hộ hoặc tên chủ hộ,
     * không phân biệt hoa thường và dấu tiếng Việt (giả định 40).
     *
     * @param tuKhoa mã căn hộ hoặc tên chủ hộ; để trống để lấy tất cả
     * @return danh sách hộ khớp điều kiện
     */
    public List<HoTraCuuPhi> timHo(String tuKhoa) {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        List<HoTraCuuPhi> tatCa = dao.layDanhSachHoTraCuu();
        String chuan = TimKiem.boDau(tuKhoa).strip();
        if (chuan.isEmpty()) {
            return tatCa;
        }
        return tatCa.stream()
                .filter(ho -> khop(ho.maCanHo(), chuan)
                        || khop(ho.tenChuHo(), chuan))
                .toList();
    }

    /**
     * Lấy danh sách khoản phí bắt buộc chưa đóng và tổng nợ của một hộ.
     * Khoản đã sửa về 0 đ không được hiển thị hay cộng vào tổng nợ
     * (giả định 33).
     *
     * @param hoId định danh hộ gia đình
     * @return danh sách khoản nợ và tổng công nợ
     */
    public KetQuaCongNo layCongNoCuaHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        if (hoId <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn hộ gia đình hợp lệ.");
        }
        List<KhoanNo> hopLe = dao.layKhoanNoTheoHo(hoId).stream()
                .filter(k -> k.soTien().signum() > 0)
                .toList();
        BigDecimal tong = hopLe.stream().map(KhoanNo::soTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new KetQuaCongNo(hopLe, tong);
    }

    private static boolean khop(String giaTri, String tuKhoaChuan) {
        return TimKiem.boDau(giaTri).strip().contains(tuKhoaChuan);
    }
}