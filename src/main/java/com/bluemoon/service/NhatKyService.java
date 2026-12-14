package com.bluemoon.service;

import com.bluemoon.dao.NhatKyDao;
import com.bluemoon.model.NhatKy;
import com.bluemoon.util.ManHinh;
import java.util.List;

/** Nghiệp vụ xem nhật ký thao tác (TS-002). */
public class NhatKyService {

    /** Số dòng tối đa hiển thị trên màn hình. */
    public static final int GIOI_HAN_MAC_DINH = 200;

    private final NhatKyDao nhatKyDao;

    /**
     * Tạo Service.
     *
     * @param nhatKyDao DAO nhật ký
     */
    public NhatKyService(NhatKyDao nhatKyDao) {
        this.nhatKyDao = nhatKyDao;
    }

    /**
     * Quản trị viên xem nhật ký mới nhất trước.
     *
     * @return tối đa 200 dòng nhật ký
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị
     *         viên
     * @throws com.bluemoon.dao.LoiCsdl khi không đọc được CSDL
     */
    public List<NhatKy> xemMoiNhat() {
        PhanQuyen.yeuCau(ManHinh.NHAT_KY);
        return nhatKyDao.danhSachMoiNhat(GIOI_HAN_MAC_DINH);
    }
}
