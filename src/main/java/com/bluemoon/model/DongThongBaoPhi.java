package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Một khoản phải nộp chưa thanh toán trong thông báo thu phí của hộ
 * (US-015).
 *
 * @param phaiNopId mã khoản phải nộp
 * @param thangDot tháng chốt công nợ của khoản
 * @param tenKhoanPhi tên khoản phí
 * @param dienTich diện tích căn hộ lúc chốt (m²)
 * @param donGia đơn giá lúc chốt
 * @param soTien số tiền cần đóng (đã trừ/điều chỉnh theo US-008, &gt; 0)
 * @param soTienGoc số tiền lúc chốt, trước khi sửa theo US-008
 * @param soLuong số lượng phương tiện lúc chốt
 * @param cachTinh cách tính của khoản phí
 */
public record DongThongBaoPhi(
        int phaiNopId,
        YearMonth thangDot,
        String tenKhoanPhi,
        BigDecimal dienTich,
        BigDecimal donGia,
        BigDecimal soTien,
        BigDecimal soTienGoc,
        int soLuong,
        CachTinhPhi cachTinh) {

    /** Tương thích với các khoản phí không tính theo số xe. */
    public DongThongBaoPhi(int phaiNopId, YearMonth thangDot,
            String tenKhoanPhi, BigDecimal dienTich, BigDecimal donGia,
            BigDecimal soTien) {
        this(phaiNopId, thangDot, tenKhoanPhi, dienTich, donGia, soTien, soTien,
                1,
                CachTinhPhi.THEO_DIEN_TICH);
    }

    /**
     * Khoản đã được sửa số tiền sau khi chốt (US-008).
     *
     * @return {@code true} khi số tiền khác số tiền gốc
     */
    public boolean daDieuChinh() {
        return soTien.compareTo(soTienGoc) != 0;
    }

    /**
     * Hạn nộp của khoản bắt buộc là ngày cuối tháng chốt công nợ (giả định
     * 46).
     *
     * @return ngày cuối tháng
     */
    public LocalDate hanNop() {
        return thangDot.atEndOfMonth();
    }
}
