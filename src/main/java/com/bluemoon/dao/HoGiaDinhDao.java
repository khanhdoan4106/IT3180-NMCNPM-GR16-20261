package com.bluemoon.dao;

import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauThemHo;
import java.util.List;

/**
 * Truy cập dữ liệu hộ gia đình trong CSDL
 */
public interface HoGiaDinhDao {

    /**
     * Lấy danh sách các hộ gia đình đang ở kèm tên chủ hộ và số thành viên.
     *
     * @return danh sách hộ đang ở, sắp xếp theo mã căn hộ
     */
    List<HoGiaDinh> layDanhSachDangO();

    /**
     * Kiểm tra mã căn hộ đã có hộ đang ở hay chưa (AC-004).
     *
     * @param maCanHo mã căn hộ cần kiểm tra
     * @return {@code true} nếu đã tồn tại hộ đang ở mang mã này
     */
    boolean tonTaiMaCanHoDangO(String maCanHo);

    /**
     * Kiểm tra số CCCD đã thuộc về nhân khẩu đang ở nào chưa (AC-008).
     *
     * @param soCccd số CCCD cần kiểm tra
     * @return {@code true} nếu số CCCD đang được sử dụng
     */
    boolean tonTaiCccdDangO(String soCccd);

    /**
     * Thêm hộ và chủ hộ, đồng thời ghi nhật ký trong cùng transaction.
     *
     * @param yeuCau thông tin hộ và chủ hộ
     * @param nguoiDung người đang thực hiện thao tác
     * @return định danh ({@code id}) của hộ vừa tạo
     */
    int themHoGiaDinh(YeuCauThemHo yeuCau, NguoiDung nguoiDung);

    /**
     * Các hộ đã chuyển đi, xếp theo mã căn hộ. Số thành viên là số nhân
     * khẩu chuyển đi cùng hộ.
     *
     * @return danh sách hộ đã chuyển đi
     */
    List<HoGiaDinh> layDanhSachDaChuyenDi();

    /**
     * Tổng tiền các khoản phải nộp của hộ chưa được thu (không tính khoản
     * 0 đ, giả định 33), để báo trước khi đánh dấu hộ chuyển đi (giả định
     * 21).
     *
     * @param hoId mã hộ
     * @return tổng nợ, 0 khi không nợ
     */
    java.math.BigDecimal tongNoCuaHo(int hoId);

    /**
     * Đánh dấu hộ và mọi nhân khẩu đang ở của hộ chuyển đi trong một giao
     * dịch: mỗi nhân khẩu một dòng biến động {@code CHUYEN_DI} (AC-076),
     * một dòng nhật ký {@code HO_CHUYEN_DI}. Không xóa dữ liệu; khoản phải
     * nộp của hộ giữ nguyên (giả định 21). Lỗi bất kỳ thì không lưu gì.
     *
     * @param hoId mã hộ đang ở
     * @param nguoiDung người thực hiện
     * @return số nhân khẩu chuyển đi cùng hộ
     * @throws IllegalArgumentException khi không có hộ hoặc hộ đã chuyển đi
     */
    int chuyenDi(int hoId, NguoiDung nguoiDung);
}
