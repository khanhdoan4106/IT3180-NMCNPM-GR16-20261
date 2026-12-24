package com.bluemoon.model;

import java.time.LocalDate;

/** Các mục của dải số ở màn Tạm trú, tạm vắng, theo thứ tự hiện. */
public enum LocDotCuTru {
    /** Đang tạm vắng, bằng số ở Báo cáo nhân khẩu cùng ngày. */
    DANG_TAM_VANG,
    /** Đang tạm trú, bằng số ở Báo cáo nhân khẩu cùng ngày. */
    DANG_TAM_TRU,
    /** Đang hiệu lực, còn từ 0 đến 7 ngày. */
    SAP_HET_HAN,
    /** Đã qua ngày kết thúc mà người còn ở. */
    DA_HET_HAN,
    /** Mọi đợt, kể cả của người đã chuyển đi. */
    TAT_CA;

    /**
     * Đợt có thuộc mục này không.
     *
     * @param d đợt
     * @param ngay ngày đang xét
     */
    public boolean khop(DotCuTru d, LocalDate ngay) {
        TinhTrangDot tinhTrang = d.tinhTrang(ngay);
        return switch (this) {
            case DANG_TAM_VANG -> tinhTrang.dangHieuLuc() && d.tamVang();
            case DANG_TAM_TRU -> tinhTrang.dangHieuLuc() && !d.tamVang();
            case SAP_HET_HAN -> tinhTrang == TinhTrangDot.SAP_HET_HAN;
            case DA_HET_HAN -> tinhTrang == TinhTrangDot.HET_HAN;
            case TAT_CA -> true;
        };
    }
}
