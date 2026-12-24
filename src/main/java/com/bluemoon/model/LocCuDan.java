package com.bluemoon.model;

/** Các mục của dải số trên màn Nhân khẩu; mục nào cũng là người đang ở. */
public enum LocCuDan {
    /** Mọi người đang ở. */
    DANG_O,
    /** Người đang ở, loại cư trú Thường trú. */
    THUONG_TRU,
    /** Người đang ở, loại cư trú Tạm trú. */
    TAM_TRU,
    /** Người đang trong một đợt tạm vắng. */
    DANG_TAM_VANG;

    /**
     * Người này có thuộc mục đó không.
     *
     * @param c một người
     * @return {@code true} khi thuộc mục
     */
    public boolean khop(CuDan c) {
        return c.dangO() && switch (this) {
            case DANG_O -> true;
            case THUONG_TRU -> c.nk().loaiCuTru() == LoaiCuTru.THUONG_TRU;
            case TAM_TRU -> c.nk().loaiCuTru() == LoaiCuTru.TAM_TRU;
            case DANG_TAM_VANG -> c.dangTamVang();
        };
    }
}
