package com.bluemoon.dao;

import com.bluemoon.model.DotThu;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Truy cập bảng {@code dot_thu}: mỗi tháng đã chốt công nợ một đợt thu
 * (US-009).
 */
public interface DotThuDao {

    /**
     * Đợt thu của một tháng.
     *
     * @param thang ngày 1 của tháng
     * @return đợt thu nếu tháng đã chốt
     */
    Optional<DotThu> timTheoThang(LocalDate thang);

    /**
     * Mọi tháng đã chốt công nợ.
     *
     * @return các tháng, mới nhất trước
     */
    List<YearMonth> danhSachThangDaChot();
}
