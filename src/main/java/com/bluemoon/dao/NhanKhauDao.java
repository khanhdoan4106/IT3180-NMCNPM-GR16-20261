package com.bluemoon.dao;

import com.bluemoon.model.CuDan;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Giao diện truy cập dữ liệu bảng nhan_khau (US-002).
 */
public interface NhanKhauDao {

    /**
     * Lấy danh sách nhân khẩu đang ở thuộc về một hộ gia đình.
     *
     * @param hoId định danh của hộ gia đình
     * @return danh sách thành viên trong hộ
     */
    List<NhanKhau> layDanhSachTheoHo(int hoId);

    /**
     * Mọi người của cả tòa nhà, kể cả người đã chuyển đi, bằng một câu truy
     * vấn. Xếp theo mã căn hộ, trong hộ thì chủ hộ đứng trước.
     *
     * @param homNay ngày để biết ai đang tạm vắng
     * @return danh sách nhân khẩu kèm mã căn hộ
     */
    List<CuDan> layTatCa(LocalDate homNay);

    /**
     * Kiểm tra số CCCD đã được người đang ở nào dùng chưa.
     *
     * @param soCccd số CCCD cần kiểm tra
     * @return {@code true} nếu CCCD bị trùng
     */
    boolean tonTaiCccdDangO(String soCccd);

    /**
     * Lưu nhân khẩu mới và nhật ký trong cùng một giao dịch.
     *
     * @param yeuCau thông tin nhân khẩu cần thêm
     * @param nguoiDung người thực hiện
     * @return định danh (id) của dòng dữ liệu mới
     */
    int themNhanKhau(YeuCauThemNhanKhau yeuCau, NguoiDung nguoiDung);

    /** Câu báo khi số CCCD đã thuộc về một người đang ở (AC-008, AC-085). */
    String LOI_TRUNG_CCCD = "Số CCCD %s đã thuộc về một người đang ở.";

    /** Câu báo khi đổi quan hệ chủ hộ bằng chức năng sửa (AC-086). */
    String LOI_SUA_CHU_HO = "Không thể đổi chủ hộ ở đây. Vui lòng dùng nút "
            + "“Đổi chủ hộ”.";

    /**
     * Đọc đủ thông tin khai báo của một nhân khẩu để đưa lên form sửa, gồm
     * cả dân tộc, tôn giáo (giả định 48). Ngày của đợt tạm trú để trống.
     *
     * @param nhanKhauId mã nhân khẩu
     * @return thông tin, rỗng khi không có
     */
    Optional<YeuCauThemNhanKhau> layThongTin(int nhanKhauId);

    /**
     * Số CCCD có đang thuộc về người đang ở khác không.
     *
     * @param soCccd số CCCD cần kiểm tra
     * @param nhanKhauId người đang sửa, không tính người này
     * @return {@code true} nếu trùng với người khác
     */
    boolean cccdCuaNguoiKhac(String soCccd, int nhanKhauId);

    /**
     * Sửa thông tin nhân khẩu đang ở và ghi nhật ký {@code SUA_NHAN_KHAU}
     * trong cùng giao dịch (US-029). Không đổi hộ, không ghi lịch sử biến
     * động. Chủ hộ giữ quan hệ "Chủ hộ"; người khác không thành chủ hộ.
     *
     * @param nhanKhauId mã nhân khẩu
     * @param yeuCau thông tin mới
     * @param nguoiDung người thực hiện
     * @return {@code false} khi không có trường nào đổi; không ghi gì
     * @throws IllegalArgumentException khi không sửa được: người hoặc hộ đã
     *         chuyển đi, đổi chủ hộ, trùng số CCCD
     */
    boolean suaNhanKhau(int nhanKhauId, YeuCauThemNhanKhau yeuCau,
            NguoiDung nguoiDung);

    /** Câu báo khi hộ không còn thành viên nào khác đang ở (AC-074). */
    String LOI_KHONG_CON_THANH_VIEN =
            "Hộ không còn thành viên khác đang ở. Nếu cả hộ rời đi, vui lòng "
            + "đánh dấu hộ chuyển đi ở màn “Hộ gia đình”.";

    /** Chủ hộ còn người ở cùng thì phải đổi chủ hộ trước (UC009). */
    String LOI_CHU_HO_CON_THANH_VIEN =
            "Chủ hộ không thể chuyển đi một mình khi hộ còn thành viên khác "
            + "đang ở. Vui lòng đổi chủ hộ và chọn “Chủ hộ cũ rời hộ (chuyển "
            + "đi)”.";

    /** Chủ hộ là người cuối cùng: chuyển đi cả hộ (AC-074). */
    String LOI_CHU_HO_MOT_MINH =
            "Chủ hộ là người cuối cùng đang ở. Nếu cả hộ rời đi, vui lòng đánh "
            + "dấu hộ chuyển đi ở màn “Hộ gia đình”.";

    /**
     * Đổi chủ hộ, ghi lịch sử biến động và nhật ký trong cùng một giao dịch
     * (US-026, UC009).
     *
     * @param yc thông tin đổi chủ hộ
     * @param nguoiDung người đang thực hiện
     */
    void doiChuHo(YeuCauDoiChuHo yc, NguoiDung nguoiDung);

    /**
     * Nhân khẩu đã chuyển đi của một hộ.
     *
     * @param hoId mã hộ
     * @return danh sách, xếp theo ngày sinh
     */
    List<NhanKhau> layDanhSachDaChuyenDiTheoHo(int hoId);

    /**
     * Đánh dấu một nhân khẩu đang ở chuyển đi: đổi trạng thái, ghi biến
     * động {@code CHUYEN_DI} (AC-076) và nhật ký
     * {@code NHAN_KHAU_CHUYEN_DI} trong một giao dịch. Chủ hộ không chuyển
     * đi riêng được: còn thành viên khác thì phải đổi chủ hộ trước, là
     * người cuối cùng thì chuyển đi cả hộ.
     *
     * @param nhanKhauId mã nhân khẩu
     * @param nguoiDung người thực hiện
     * @throws IllegalArgumentException khi không chuyển đi được
     */
    void chuyenDi(int nhanKhauId, NguoiDung nguoiDung);
}
