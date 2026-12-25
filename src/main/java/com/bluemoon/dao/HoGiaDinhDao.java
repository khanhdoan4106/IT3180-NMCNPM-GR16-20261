package com.bluemoon.dao;

import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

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
     * Sửa thông tin hộ đang ở (US-028) và ghi nhật ký {@code SUA_HO} với
     * giá trị cũ, mới của từng trường đã đổi, trong cùng giao dịch. Khoản
     * phải nộp của các tháng đã chốt không đổi (giả định 54). Đổi ngày
     * chuyển đến thì ngày của các dòng chuyển đến cùng hộ trong lịch sử
     * biến động đổi theo (giả định 60).
     *
     * @param yeuCau thông tin mới của hộ
     * @param nguoiDung người thực hiện
     * @return {@code false} khi không có trường nào đổi; không ghi gì
     * @throws IllegalArgumentException khi không có hộ hoặc hộ đã chuyển đi
     */
    boolean suaHo(YeuCauSuaHo yeuCau, NguoiDung nguoiDung);

    /**
     * Ngày chuyển đến sắp lưu có trước ngày sinh của chủ hộ hiện tại
     * không. Ngày không đổi so với đang lưu thì luôn {@code false}, để hộ
     * cũ có ngày sai sẵn vẫn sửa được trường khác (giả định 94).
     *
     * @param hoId mã hộ
     * @param ngayMoi ngày chuyển đến sắp lưu
     * @return {@code true} khi phải chặn
     */
    boolean doiNgayDenTruocNgaySinhChuHo(int hoId, LocalDate ngayMoi);

    /**
     * Tháng chốt công nợ gần nhất có khoản phải nộp của hộ (AC-082).
     *
     * @param hoId mã hộ
     * @return tháng, rỗng khi hộ chưa có tháng nào được chốt
     */
    Optional<YearMonth> thangChotGanNhat(int hoId);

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
