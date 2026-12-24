package com.bluemoon.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

/**
 * Số liệu công nợ của một tháng đã chốt (US-016, giả định 46).
 *
 * @param thang tháng chốt công nợ
 * @param tongPhaiNop tổng các khoản bắt buộc phải nộp, không gồm khoản 0 đ
 * @param thuDungHan số tiền thu trước hạn cuối tháng
 * @param thuTreHan số tiền thu từ tháng sau
 * @param conNo số tiền còn nợ
 * @param daChot tháng đã có đợt chốt công nợ hay chưa
 */
public record ThongKeCongNoThang(
        YearMonth thang,
        BigDecimal tongPhaiNop,
        BigDecimal thuDungHan,
        BigDecimal thuTreHan,
        BigDecimal conNo,
        boolean daChot) {

    /** @return tiền đã thu, cả đúng hạn lẫn trễ hạn */
    public BigDecimal daThu() {
        return thuDungHan.add(thuTreHan);
    }

    /**
     * Tỷ lệ thu trên tổng công nợ, làm tròn xuống theo giả định 46.
     *
     * @return phần trăm từ 0 đến 100
     */
    public int tyLeThu() {
        if (!daChot || tongPhaiNop.signum() <= 0) {
            return 0;
        }
        return daThu().multiply(BigDecimal.valueOf(100))
                .divide(tongPhaiNop, 0, RoundingMode.DOWN)
                .intValue();
    }
}
