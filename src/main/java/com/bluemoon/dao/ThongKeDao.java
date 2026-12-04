package com.bluemoon.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Truy vấn số liệu tổng hợp cho nhóm Thống kê (EPIC-04). */
public interface ThongKeDao {

    /**
     * Tổng tiền trên các phiếu thu chưa hủy trong khoảng thời gian.
     *
     * @param tu thời điểm bắt đầu, tính cả thời điểm này
     * @param den thời điểm kết thúc, không tính thời điểm này
     * @return tổng tiền; bằng 0 khi không có phiếu
     */
    BigDecimal tongThu(LocalDateTime tu, LocalDateTime den);
}
