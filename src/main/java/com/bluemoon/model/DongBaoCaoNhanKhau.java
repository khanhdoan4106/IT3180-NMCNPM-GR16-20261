package com.bluemoon.model;

import java.time.LocalDate;

/**
 * Một dòng trong báo cáo nhân khẩu tạm vắng hoặc tạm trú tại ngày được
 * chọn. Tạm vắng có nơi đến; tạm trú có nơi thường trú và số giấy.
 */
public record DongBaoCaoNhanKhau(
        String hoTen,
        LocalDate ngaySinh,
        String soCccd,
        String maCanHo,
        LocalDate tuNgay,
        LocalDate denNgay,
        String lyDo,
        String noiDen,
        String noiThuongTru,
        String soGiay) {

    /** Dòng tạm vắng, không có nơi thường trú và số giấy. */
    public DongBaoCaoNhanKhau(String hoTen, LocalDate ngaySinh,
            String soCccd, String maCanHo, LocalDate tuNgay,
            LocalDate denNgay, String lyDo, String noiDen) {
        this(hoTen, ngaySinh, soCccd, maCanHo, tuNgay, denNgay, lyDo,
                noiDen, null, null);
    }
}
