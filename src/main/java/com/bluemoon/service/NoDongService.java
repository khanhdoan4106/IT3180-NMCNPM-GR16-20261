package com.bluemoon.service;

import com.bluemoon.dao.NoDongDao;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.util.ManHinh;
import java.util.List;

/** Nghiệp vụ lọc các hộ còn nợ phí quá ba tháng (US-017). */
public class NoDongService {

    /** Số tháng nợ tối thiểu để đưa hộ vào danh sách. */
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
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     */
    public List<HoNoDong> danhSachNoDong() {
        PhanQuyen.yeuCau(ManHinh.NO_DONG);
        return noDongDao.danhSachNoTu(SO_THANG_NO_TOI_THIEU);
    }
}
