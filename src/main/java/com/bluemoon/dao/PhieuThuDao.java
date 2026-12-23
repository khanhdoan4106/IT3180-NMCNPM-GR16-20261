package com.bluemoon.dao;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.YeuCauLapPhieu;
import java.util.Map;
import java.util.Optional;

/**
 * Lập và đọc phiếu thu (bảng {@code phieu_thu}, {@code phieu_thu_chi_tiet},
 * {@code bo_dem_bien_lai}). Phần lập phiếu dùng chung cho đóng góp tự
 * nguyện (US-007) và thu khoản bắt buộc (US-011).
 */
public interface PhieuThuDao {

    /**
     * Lập một phiếu thu trong một giao dịch: khóa hộ; lấy thời điểm từ máy
     * chủ dữ liệu (giả định 38); cấp số biên lai tiếp theo của năm từ
     * {@code bo_dem_bien_lai} (khóa dòng của năm, số liên tục, giả định
     * 31); lưu phiếu và từng dòng; ghi nhật ký {@code LAP_PHIEU_THU}; rồi
     * mới commit. Lỗi bất kỳ thì không lưu gì và số biên lai không tăng.
     *
     * <p>Mỗi dòng khoản phải nộp được khóa và đối chiếu trong cùng giao
     * dịch (giả định 23, 34): phải thuộc đúng hộ, đúng khoản thu, số tiền
     * bằng số tiền hiện tại và chưa nằm trong phiếu còn hiệu lực; sai một
     * dòng thì không lưu gì. CSDL vẫn chặn thu một khoản phải nộp hai lần
     * bằng {@code uq_ptct_phai_nop_da_thu}.
     *
     * @param yc dữ liệu phiếu, đã kiểm tra ở Service
     * @param nguoiThu tài khoản đang đăng nhập (AC-037)
     * @return phiếu vừa lập kèm số biên lai
     * @throws IllegalArgumentException khi không có hộ, hoặc hộ đã chuyển
     *         đi mà phiếu có dòng đóng góp (giả định 39)
     * @throws IllegalStateException khi một khoản phải nộp không thuộc hộ,
     *         không khớp khoản thu, đã đổi số tiền hoặc đã được thu (giả
     *         định 34), hoặc hết số biên lai của năm
     * @throws LoiPhieuChuaRo khi mất kết nối đúng lúc commit và chưa kiểm
     *         lại được phiếu đã lưu hay chưa
     * @throws LoiCsdl khi lỗi CSDL khác; chắc chắn chưa lưu gì
     */
    PhieuThu lapPhieu(YeuCauLapPhieu yc, NguoiDung nguoiThu);

    /**
     * Tìm phiếu chưa rõ đã lưu hay chưa, trên kết nối mới. Khóa dòng hộ
     * trước để chờ giao dịch cũ kết thúc, rồi khớp số biên lai, hộ, người
     * thu, thời điểm và tổng tiền.
     *
     * @param chuaRo phiếu cần kiểm
     * @return phiếu đã lưu; rỗng khi chắc chắn chưa lưu
     * @throws LoiPhieuChuaRo khi vẫn chưa kiểm được
     */
    Optional<PhieuThu> timPhieu(PhieuChuaRo chuaRo);

    /**
     * Tình trạng đóng góp của hộ cho từng quỹ, chỉ tính phiếu chưa hủy.
     *
     * @param hoId mã hộ
     * @return theo mã khoản thu; quỹ chưa có lần nào thì không có mặt
     */
    Map<Integer, TrangThaiDongGop> dongGopCuaHo(int hoId);

    /**
     * Hủy một phiếu thu trong một giao dịch (US-014): khóa hộ rồi khóa
     * phiếu; đánh dấu {@code da_huy} kèm người hủy, thời điểm máy chủ và
     * lý do; bỏ hiệu lực các dòng để khoản phải nộp trở lại chưa đóng; ghi
     * nhật ký {@code HUY_PHIEU_THU}; rồi mới commit. Phiếu không bị xóa.
     *
     * @param phieuId mã phiếu thu
     * @param lyDo lý do hủy, đã kiểm tra ở Service
     * @param nguoiHuy tài khoản đang đăng nhập
     * @param chiPhieuCuaMinh {@code true} thì chỉ hủy được phiếu do chính
     *        người hủy lập (giả định 28)
     * @return số biên lai của phiếu vừa hủy
     * @throws IllegalArgumentException khi không có phiếu
     * @throws IllegalStateException khi phiếu đã hủy, không lập trong ngày
     *         (AC-042) hoặc do người khác lập
     * @throws LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa hoặc đổi vai trò
     * @throws LoiCsdl khi lỗi CSDL
     */
    String huyPhieu(int phieuId, String lyDo, NguoiDung nguoiHuy,
            boolean chiPhieuCuaMinh);

    /** Câu báo khi ghi 0 đ cho quỹ đã có lần ghi (giả định 29). */
    String LOI_DA_CO_LAN_GHI =
            "Hộ đã có lần ghi cho %s, không ghi 0 đ được nữa.";
}
