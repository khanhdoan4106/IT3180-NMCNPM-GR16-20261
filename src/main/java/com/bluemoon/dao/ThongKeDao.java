package com.bluemoon.dao;

import com.bluemoon.model.ThongKeCongNoThang;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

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

    /**
     * Công nợ của các tháng đã chốt trong khoảng [tu, den).
     *
     * @param tu tháng đầu, tính cả tháng này
     * @param den tháng kết thúc, không tính tháng này
     * @return số liệu các tháng đã chốt, tăng dần theo tháng
     */
    List<ThongKeCongNoThang> congNoTheoThang(YearMonth tu, YearMonth den);
}
