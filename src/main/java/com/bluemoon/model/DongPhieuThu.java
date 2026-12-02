package com.bluemoon.model;

import java.math.BigDecimal;

/**
 * Một dòng của phiếu thu (bảng {@code phieu_thu_chi_tiet}), dùng chung cho
 * thu khoản bắt buộc (US-011) và đóng góp tự nguyện (US-007).
 *
 * @param khoanPhiId khoản thu
 * @param phaiNopId khoản phải nộp được thu (khoản bắt buộc);
 *        {@code null} với đóng góp tự nguyện
 * @param soTien số tiền của dòng, lớn hơn hoặc bằng 0; 0 đ với khoản tự
 *        nguyện nghĩa là "không đóng" (AC-023)
 */
public record DongPhieuThu(int khoanPhiId, Integer phaiNopId,
        BigDecimal soTien) {

    /**
     * Dòng đóng góp tự nguyện cho một quỹ.
     *
     * @param khoanPhiId quỹ
     * @param soTien số tiền, 0 đ là không đóng
     * @return dòng không gắn khoản phải nộp
     */
    public static DongPhieuThu dongGop(int khoanPhiId, BigDecimal soTien) {
        return new DongPhieuThu(khoanPhiId, null, soTien);
    }

    /**
     * Dòng thu một khoản phải nộp (khoản bắt buộc đã chốt).
     *
     * @param khoanPhiId khoản thu của khoản phải nộp
     * @param phaiNopId khoản phải nộp
     * @param soTien số tiền phải nộp hiện tại
     * @return dòng gắn khoản phải nộp
     */
    public static DongPhieuThu khoanPhaiNop(int khoanPhiId, int phaiNopId,
            BigDecimal soTien) {
        return new DongPhieuThu(khoanPhiId, phaiNopId, soTien);
    }

    /**
     * Dòng có phải đóng góp tự nguyện không.
     *
     * @return {@code true} khi không gắn khoản phải nộp
     */
    public boolean laDongGop() {
        return phaiNopId == null;
    }
}
