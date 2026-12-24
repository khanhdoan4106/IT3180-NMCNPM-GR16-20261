package com.bluemoon.model;

import java.time.YearMonth;

/**
 * Số hộ chưa đóng đủ khoản bắt buộc của một tháng đã chốt.
 *
 * @param thang tháng đã chốt
 * @param chuaDu số hộ còn khoản chưa đóng, gồm cả thu hộ
 * @param tongHo số hộ có khoản phải nộp
 */
public record HoChuaDongDu(YearMonth thang, int chuaDu, int tongHo) {
}
