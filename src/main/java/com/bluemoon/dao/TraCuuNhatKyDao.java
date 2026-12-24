package com.bluemoon.dao;

import com.bluemoon.model.LocNhatKy;
import com.bluemoon.model.NhatKy;
import java.util.List;

/** Đọc nhật ký theo bộ lọc; không có hàm sửa hoặc xóa (AC-069). */
public interface TraCuuNhatKyDao {

    /**
     * Các dòng khớp bộ lọc, mới nhất trước.
     *
     * @param loc bộ lọc
     * @param sauId lấy tiếp các dòng cũ hơn dòng này, {@code null} thì lấy
     *        từ dòng mới nhất
     * @param gioiHan số dòng tối đa
     * @return danh sách nhật ký
     */
    List<NhatKy> tim(LocNhatKy loc, Integer sauId, int gioiHan);

    /**
     * Đếm số dòng khớp bộ lọc.
     *
     * @param loc bộ lọc
     * @return số dòng
     */
    int dem(LocNhatKy loc);

    /**
     * Tên đăng nhập của mọi tài khoản đã có dòng nhật ký.
     *
     * @return danh sách xếp theo tên
     */
    List<String> cacNguoiThucHien();
}
