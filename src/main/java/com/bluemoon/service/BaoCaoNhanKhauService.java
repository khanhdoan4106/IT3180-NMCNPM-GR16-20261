package com.bluemoon.service;

import com.bluemoon.dao.BaoCaoNhanKhauDao;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.util.ManHinh;
import java.time.LocalDate;
import java.util.List;

/** Nghiệp vụ lập báo cáo nhân khẩu tạm vắng. */
public class BaoCaoNhanKhauService {

    private final BaoCaoNhanKhauDao dao;

    /** Khởi tạo dịch vụ báo cáo. */
    public BaoCaoNhanKhauService(BaoCaoNhanKhauDao dao) {
        this.dao = dao;
    }

    /**
     * Lập danh sách nhân khẩu đang trong thời gian tạm vắng tại ngày chọn.
     *
     * @param ngay ngày lập báo cáo
     * @return danh sách tạm vắng
     */
    public List<DongBaoCaoNhanKhau> lapBaoCao(LocalDate ngay) {
        PhanQuyen.yeuCau(ManHinh.BAO_CAO_NHAN_KHAU);
        if (ngay == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày báo cáo.");
        }
        return dao.layDanhSachTamVang(ngay);
    }
}
