package com.bluemoon.dao;

import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.model.YeuCauDoiChuHo;
import java.util.List;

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
    /** Câu báo khi hộ không còn thành viên nào khác đang ở (AC-074). */
    String LOI_KHONG_CON_THANH_VIEN =
            "Hộ không còn thành viên khác đang ở. Nếu cả hộ rời đi, hãy "
            + "đánh dấu hộ chuyển đi ở màn Hộ gia đình.";

    /** Chủ hộ còn người ở cùng thì phải đổi chủ hộ trước (UC009). */
    String LOI_CHU_HO_CON_THANH_VIEN =
            "Chủ hộ không chuyển đi một mình khi hộ còn thành viên khác "
            + "đang ở. Hãy đổi chủ hộ trước và chọn chủ hộ cũ rời hộ.";

    /** Chủ hộ là người cuối cùng: chuyển đi cả hộ (AC-074). */
    String LOI_CHU_HO_MOT_MINH =
            "Chủ hộ là người cuối cùng đang ở. Nếu cả hộ rời đi, hãy đánh "
            + "dấu hộ chuyển đi ở màn Hộ gia đình.";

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
