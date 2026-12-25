package com.bluemoon.service;

import com.bluemoon.dao.TraCuuNhatKyDao;
import com.bluemoon.model.LocNhatKy;
import com.bluemoon.util.ManHinh;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.TrangDuLieu;
import java.util.List;

/** Nghiệp vụ xem nhật ký thao tác (TS-002), chỉ đọc. */
public class NhatKyService {

    /** Câu báo khi khoảng ngày bị ngược. */
    public static final String LOI_KHOANG_NGAY =
            "“Đến ngày” không được trước “Từ ngày”.";

    private final TraCuuNhatKyDao nhatKyDao;

    /**
     * Tạo Service.
     *
     * @param nhatKyDao DAO nhật ký
     */
    public NhatKyService(TraCuuNhatKyDao nhatKyDao) {
        this.nhatKyDao = nhatKyDao;
    }

    /**
     * Quản trị viên xem nhật ký theo bộ lọc, mới nhất trước.
     *
     * @param loc bộ lọc
     * @param sauId lấy tiếp sau dòng này, {@code null} thì lấy từ đầu
     * @param soDong số dòng cần lấy
     * @return các dòng kèm tổng số dòng khớp
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị
     *         viên
     * @throws IllegalArgumentException khi khoảng ngày bị ngược
     * @throws com.bluemoon.dao.LoiCsdl khi không đọc được CSDL
     */
    public TrangDuLieu<NhatKy> tim(LocNhatKy loc, Integer sauId,
            int soDong) {
        PhanQuyen.yeuCau(ManHinh.NHAT_KY);
        if (loc.tuNgay() != null && loc.denNgay() != null
                && loc.denNgay().isBefore(loc.tuNgay())) {
            throw new IllegalArgumentException(LOI_KHOANG_NGAY);
        }
        return new TrangDuLieu<>(nhatKyDao.tim(loc, sauId, soDong),
                nhatKyDao.dem(loc));
    }

    /**
     * Những người đã từng thay đổi dữ liệu, để chọn khi lọc.
     *
     * @return tên đăng nhập, xếp theo tên
     */
    public List<String> cacNguoiThucHien() {
        PhanQuyen.yeuCau(ManHinh.NHAT_KY);
        return nhatKyDao.cacNguoiThucHien();
    }
}
