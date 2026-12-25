package com.bluemoon.dao;

import com.bluemoon.model.PhieuChuaRo;

/**
 * Mất kết nối đúng lúc lưu phiếu và cũng chưa kiểm lại được, nên chưa rõ
 * phiếu đã lưu hay chưa. Khác {@link LoiCsdl} thường của lập phiếu, vốn có
 * nghĩa chắc chắn chưa lưu.
 */
public class LoiPhieuChuaRo extends LoiCsdl {

    /** Nguyên nhân ghi trong câu báo phiếu chưa rõ. */
    public static final String NGUYEN_NHAN = "mất kết nối đúng lúc lưu";

    private static final long serialVersionUID = 1L;

    private final transient PhieuChuaRo phieu;

    /**
     * Tạo lỗi cho một phiếu.
     *
     * @param phieu phiếu cần kiểm lại
     * @param nguyenNhan lỗi gốc
     */
    public LoiPhieuChuaRo(PhieuChuaRo phieu, Throwable nguyenNhan) {
        super(LoaiLoiCsdl.KHONG_TOI_MAY_CHU, nguyenNhan);
        this.phieu = phieu;
    }

    /**
     * Phiếu cần kiểm lại.
     *
     * @return phiếu kèm số biên lai
     */
    public PhieuChuaRo phieu() {
        return phieu;
    }
}
