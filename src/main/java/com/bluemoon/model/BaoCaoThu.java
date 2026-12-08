package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * Báo cáo thu trong một tháng, gồm các phiếu và tổng theo từng khoản.
 *
 * @param thang tháng lập báo cáo
 * @param cacKhoan danh sách khoản thu tạo thành các cột
 * @param cacPhieu các phiếu thu chưa hủy
 * @param tongTheoKhoan tổng tiền cuối bảng theo từng khoản
 * @param tongTien tổng tiền tất cả phiếu
 */
public record BaoCaoThu(
        YearMonth thang,
        List<KhoanBaoCaoThu> cacKhoan,
        List<DongBaoCaoThu> cacPhieu,
        Map<Integer, BigDecimal> tongTheoKhoan,
        BigDecimal tongTien) {
}
