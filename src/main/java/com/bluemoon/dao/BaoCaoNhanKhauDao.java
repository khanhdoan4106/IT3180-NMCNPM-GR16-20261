package com.bluemoon.dao;

import com.bluemoon.model.DongBaoCaoNhanKhau;
import java.time.LocalDate;
import java.util.List;

/** Truy vấn dữ liệu báo cáo nhân khẩu tạm vắng. */
public interface BaoCaoNhanKhauDao {

    /**
     * Lấy người có đợt tạm vắng bao gồm ngày được chọn.
     *
     * @param ngay ngày cần lập báo cáo
     * @return danh sách theo mã căn hộ và họ tên
     */
    List<DongBaoCaoNhanKhau> layDanhSachTamVang(LocalDate ngay);
}
