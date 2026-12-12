package com.bluemoon.dao;

import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiKhoanPhi;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Truy cập và thao tác dữ liệu bảng {@code khoan_phi} (US-005, US-006).
 */
public interface KhoanPhiDao {

    /**
     * Thêm một khoản thu mới vào CSDL (AC-019).
     *
     * @param khoanPhi thông tin khoản thu cần thêm
     * @return mã định danh vừa sinh của khoản thu
     * @throws LoiCsdl khi không ghi được dữ liệu vào CSDL
     */
    int them(KhoanPhi khoanPhi);

    /**
     * Thêm khoản thu và ghi nhật ký trong cùng transaction.
     *
     * @param khoanPhi khoản thu cần thêm
     * @param nguoiDung người thực hiện thao tác
     * @return mã định danh vừa sinh
     */
    int them(KhoanPhi khoanPhi, NguoiDung nguoiDung);

    /**
     * Kiểm tra xem tên khoản thu đã tồn tại trong cùng đợt thu (cùng ngày bắt
     * đầu) hay chưa (AC-020, ràng buộc {@code uq_kp_ten_dot}).
     *
     * @param ten tên khoản thu cần kiểm tra
     * @param tuNgay ngày bắt đầu đợt thu
     * @return {@code true} nếu đã có khoản thu cùng tên trong cùng đợt
     * @throws LoiCsdl khi không đọc được CSDL
     */
    boolean tonTaiTenTrongDot(String ten, LocalDate tuNgay);

    /** Câu báo khi tên đã dùng cho khoản khác cùng ngày bắt đầu. */
    String LOI_TRUNG_TEN = "Tên khoản thu “%s” đã tồn tại trong đợt này.";

    /**
     * Như {@link #tonTaiTenTrongDot} nhưng không tính khoản đang sửa
     * (AC-090).
     *
     * @param ten tên khoản thu cần kiểm tra
     * @param tuNgay ngày bắt đầu đợt thu
     * @param khoanId khoản đang sửa
     * @return {@code true} nếu khoản khác cùng đợt đã dùng tên này
     */
    boolean tonTaiTenKhac(String ten, LocalDate tuNgay, int khoanId);

    /**
     * Sửa khoản tự nguyện đang thu và ghi nhật ký
     * {@code SUA_KHOAN_TU_NGUYEN} trong cùng giao dịch (US-030). Phiếu đã
     * lập không đổi; thời gian thu phải gồm ngày của mọi phiếu chưa hủy.
     *
     * @param khoan thông tin mới, {@code id} là khoản cần sửa
     * @param nguoiDung người thực hiện
     * @return {@code false} khi không có gì đổi; không ghi gì
     * @throws IllegalArgumentException khi không sửa được: khoản bắt buộc,
     *         đã đóng, trùng tên, hoặc thời gian bỏ sót phiếu đã lập
     */
    boolean suaTuNguyen(KhoanPhi khoan, NguoiDung nguoiDung);

    /**
     * Đóng hoặc mở lại khoản tự nguyện và ghi nhật ký trong cùng giao dịch
     * (AC-092).
     *
     * @param id mã khoản thu
     * @param moi trạng thái mới
     * @param nguoiDung người thực hiện
     * @throws IllegalArgumentException khi là khoản bắt buộc hoặc khoản đã ở
     *         trạng thái đó
     */
    void doiTrangThai(int id, TrangThaiKhoanPhi moi, NguoiDung nguoiDung);

    /**
     * Lấy danh sách tất cả các khoản thu trong hệ thống, sắp xếp giảm dần
     * theo mã định danh (mới nhất lên trên).
     *
     * @return danh sách các khoản thu
     * @throws LoiCsdl khi không đọc được CSDL
     */
    List<KhoanPhi> layDanhSach();

    /**
     * Tìm kiếm khoản thu theo mã định danh.
     *
     * @param id mã khoản thu
     * @return thông tin khoản thu, rỗng nếu không tìm thấy
     * @throws LoiCsdl khi không đọc được CSDL
     */
    Optional<KhoanPhi> timTheoId(int id);

    /**
     * Tìm kiếm khoản thu theo tên chính xác.
     *
     * @param ten tên khoản thu
     * @return thông tin khoản thu, rỗng nếu không tìm thấy
     * @throws LoiCsdl khi không đọc được CSDL
     */
    Optional<KhoanPhi> timTheoTen(String ten);

    /**
     * Cập nhật đơn giá cho khoản thu và ghi nhật ký thao tác trong cùng giao
     * dịch (US-005, TS-002).
     *
     * @param id mã khoản thu
     * @param donGiaMoi đơn giá mới
     * @param nguoiDung người thực hiện thao tác
     * @param noiDungNhatKy nội dung chi tiết thay đổi để ghi nhật ký
     * @throws LoiCsdl khi không cập nhật được CSDL
     */
    void capNhatDonGia(int id, java.math.BigDecimal donGiaMoi,
            com.bluemoon.model.NguoiDung nguoiDung, String noiDungNhatKy);
}
