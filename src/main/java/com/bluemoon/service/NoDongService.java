package com.bluemoon.service;

import com.bluemoon.dao.NoDongDao;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.util.ManHinh;
import java.util.List;

/** Nghiệp vụ lọc các hộ còn nợ phí quá ba tháng (US-017). */
public class NoDongService {

    /** Số tháng nợ tối thiểu mặc định (AC-048). */
    public static final int SO_THANG_NO_TOI_THIEU = 3;

    private final NoDongDao noDongDao;

    /**
     * Dùng DAO chỉ định.
     *
     * @param noDongDao DAO truy vấn hộ nợ đọng
     */
    public NoDongService(NoDongDao noDongDao) {
        this.noDongDao = noDongDao;
    }

    /**
     * Lấy các hộ còn khoản bắt buộc chưa thu trong ít nhất ba tháng đã chốt.
     *
     * @return danh sách hộ nợ, gồm cả hộ đã chuyển đi
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không được mở màn này
     */
    public List<HoNoDong> danhSachNoDong() {
        return danhSachNoDong(SO_THANG_NO_TOI_THIEU);
    }

    /**
     * Như {@link #danhSachNoDong()} với mức nợ khác.
     *
     * @param tuSoThang số tháng nợ tối thiểu, từ 1
     * @return danh sách hộ nợ, gồm cả hộ đã chuyển đi
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không được mở màn này
     */
    public List<HoNoDong> danhSachNoDong(int tuSoThang) {
        PhanQuyen.yeuCau(ManHinh.NO_DONG);
        List<HoNoDong> cacHo = noDongDao.danhSachNoTu(tuSoThang);
        return xemDuocSoDienThoai() ? cacHo
                : cacHo.stream().map(HoNoDong::boSoDienThoai).toList();
    }

    /**
     * Số điện thoại là thông tin của hộ (AC-062): ai mở được màn Hộ gia
     * đình thì mới xem được (giả định 83).
     *
     * @return người đang đăng nhập có xem được số điện thoại không
     * @throws LoiKhongCoQuyen khi chưa đăng nhập
     */
    public boolean xemDuocSoDienThoai() {
        return ManHinh.HO_GIA_DINH.duocMo(
                PhanQuyen.daDangNhap().vaiTro());
    }

    /**
     * Từng khoản hộ còn nợ, cũ nhất trước.
     *
     * @param hoId mã hộ
     * @return các khoản bắt buộc chưa thu, gồm cả thu hộ
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không được mở màn này
     */
    public List<KhoanNo> cacKhoanNo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.NO_DONG);
        return noDongDao.cacKhoanNo(hoId);
    }
}
