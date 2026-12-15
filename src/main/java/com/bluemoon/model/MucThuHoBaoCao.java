package com.bluemoon.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Mục thu hộ tách riêng trong báo cáo thu theo tháng (US-025, AC-118).
 *
 * @param cacDichVu danh sách dịch vụ thu hộ tạo thành các cột
 * @param cacPhieu các phiếu có khoản thu hộ, mỗi phiếu một dòng
 * @param tongTheoDichVu tổng tiền cuối bảng theo từng dịch vụ
 * @param tongTien tổng tiền thu hộ trong tháng
 */
public record MucThuHoBaoCao(
        List<KhoanBaoCaoThu> cacDichVu,
        List<DongBaoCaoThu> cacPhieu,
        Map<Integer, BigDecimal> tongTheoDichVu,
        BigDecimal tongTien) {

    /** Mục thu hộ rỗng khi tháng không có khoản thu hộ nào. */
    public static final MucThuHoBaoCao RONG = new MucThuHoBaoCao(
            List.of(), List.of(), Map.of(), BigDecimal.ZERO);

    /**
     * Kiểm tra tháng có phát sinh phiếu thu hộ hay không.
     *
     * @return {@code true} khi không có phiếu thu hộ nào
     */
    public boolean laRong() {
        return cacPhieu.isEmpty();
    }
}