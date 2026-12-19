package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Một dòng chi tiết dùng để tổng hợp báo cáo thu theo tháng (US-018, AC-118).
 *
 * @param phieuThuId mã phiếu thu
 * @param soBienLai số biên lai
 * @param maCanHo mã căn hộ
 * @param tenChuHo tên chủ hộ tại thời điểm lập báo cáo
 * @param thoiDiem thời điểm thu
 * @param tongPhieu tổng tiền phiếu
 * @param khoanPhiId mã khoản thu
 * @param tenKhoan tên khoản thu
 * @param soTien số tiền của khoản trên phiếu
 * @param laThuHo {@code true} nếu dòng thuộc khoản thu hộ điện, nước, internet
 */
public record ChiTietBaoCaoThu(
        int phieuThuId,
        String soBienLai,
        String maCanHo,
        String tenChuHo,
        LocalDateTime thoiDiem,
        BigDecimal tongPhieu,
        int khoanPhiId,
        String tenKhoan,
        BigDecimal soTien,
        boolean laThuHo) {

    /** Khởi tạo dòng chi tiết khoản thu chung cư (tương thích v1.0). */
    public ChiTietBaoCaoThu(int phieuThuId, String soBienLai, String maCanHo,
            String tenChuHo, LocalDateTime thoiDiem, BigDecimal tongPhieu,
            int khoanPhiId, String tenKhoan, BigDecimal soTien) {
        this(phieuThuId, soBienLai, maCanHo, tenChuHo, thoiDiem, tongPhieu,
                khoanPhiId, tenKhoan, soTien, false);
    }
}