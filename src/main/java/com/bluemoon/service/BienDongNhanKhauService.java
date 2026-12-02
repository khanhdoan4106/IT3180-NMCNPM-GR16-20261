package com.bluemoon.service;

import com.bluemoon.dao.BienDongNhanKhauDao;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.util.ManHinh;
import java.util.List;

/** Nghiệp vụ tra cứu lịch sử biến động nhân khẩu (US-027). */
public class BienDongNhanKhauService {

    private final BienDongNhanKhauDao dao;

    /** Khởi tạo service với DAO tiêm vào. */
    public BienDongNhanKhauService(BienDongNhanKhauDao dao) {
        this.dao = dao;
    }

    /**
     * Lấy lịch sử biến động của một hộ, mới nhất trước (AC-079).
     *
     * @param hoId mã hộ gia đình
     * @return danh sách biến động chỉ đọc
     */
    public List<BienDongNhanKhau> layTheoHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        if (hoId <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn hộ gia đình.");
        }
        return dao.layTheoHo(hoId);
    }
}