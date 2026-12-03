package com.bluemoon.model;

import java.time.LocalDate;

/** Một dòng trong báo cáo nhân khẩu tạm vắng tại ngày được chọn. */
public record DongBaoCaoNhanKhau(
        String hoTen,
        LocalDate ngaySinh,
        String soCccd,
        String maCanHo,
        LocalDate tuNgay,
        LocalDate denNgay,
        String lyDo,
        String noiDen) {
}
