package com.bluemoon.dao;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/** Truy vấn tổng thu theo khoản và đợt (US-019). */
public interface ThongKeKhoanThuDao {

    /**
     * Các tháng đã chốt có phát sinh khoản phải nộp của khoản bắt buộc.
     *
     * @param khoanPhiId mã khoản thu
     * @return các tháng đã chốt, tăng dần
     */
    List<YearMonth> cacThangDaChot(int khoanPhiId);

    /**
     * Tổng tiền trên phiếu chưa hủy trong đợt tương ứng.
     *
     * @param khoanPhiId mã khoản thu
     * @param thang tháng chốt; null với khoản tự nguyện
     * @return tổng tiền, bằng 0 nếu chưa có giao dịch
     */
    BigDecimal tongThu(int khoanPhiId, YearMonth thang);
}
