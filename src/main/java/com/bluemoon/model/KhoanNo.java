package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Một khoản phí bắt buộc chưa đóng của hộ gia đình (US-010).
 *
 * @param phaiNopId định danh dòng trong bảng {@code phai_nop}
 * @param hoId định danh hộ gia đình
 * @param nam năm của đợt chốt công nợ
 * @param thang tháng của đợt chốt công nợ (1–12)
 * @param khoanPhiId định danh khoản thu
 * @param tenKhoanPhi tên khoản phí (vd: Phí dịch vụ, Phí quản lý)
 * @param soTien số tiền phải nộp lớn hơn 0 (đơn vị: đồng)
 */
public record KhoanNo(
        int phaiNopId,
        int hoId,
        int nam,
        int thang,
        int khoanPhiId,
        String tenKhoanPhi,
        BigDecimal soTien) {

    /** Tương thích với các chỗ gọi cũ chưa cần mã khoản thu. */
    public KhoanNo(int phaiNopId, int hoId, int nam, int thang,
            String tenKhoanPhi, BigDecimal soTien) {
        this(phaiNopId, hoId, nam, thang, 0, tenKhoanPhi, soTien);
    }

    /**
     * Hạn nộp của khoản bắt buộc là ngày cuối tháng chốt công nợ (giả định 46).
     *
     * @return ngày hạn nộp
     */
    public LocalDate hanNop() {
        return YearMonth.of(nam, thang).atEndOfMonth();
    }

    /**
     * Nhãn đợt thu dạng {@code MM/yyyy}.
     *
     * @return chuỗi tháng/năm
     */
    public String nhanDotThu() {
        return String.format("%02d/%04d", thang, nam);
    }
}
