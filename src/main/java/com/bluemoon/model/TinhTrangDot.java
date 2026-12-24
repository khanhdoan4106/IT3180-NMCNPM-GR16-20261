package com.bluemoon.model;

/**
 * Tình trạng của một đợt tạm trú, tạm vắng tại một ngày. Khai báo theo đúng
 * thứ tự xếp trong danh sách: việc cần để ý đứng trước.
 */
public enum TinhTrangDot {
    /** Đang hiệu lực, còn từ 0 đến 7 ngày. */
    SAP_HET_HAN,
    /** Đang hiệu lực, còn hơn 7 ngày. */
    DANG_HIEU_LUC,
    /** Chưa tới ngày bắt đầu. */
    SAP_TOI,
    /** Đã qua ngày kết thúc. */
    HET_HAN,
    /** Người hoặc hộ của đợt đã chuyển đi. */
    DA_CHUYEN_DI;

    /** Đợt đang hiệu lực: ngày đang xét nằm trong đợt, người còn ở. */
    public boolean dangHieuLuc() {
        return this == SAP_HET_HAN || this == DANG_HIEU_LUC;
    }
}
