package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Câu báo của nút "Thu tất cả" ở tab Thu khoản bắt buộc. */
class ThuTienControllerTest {

    @Test
    void thuTatCaXongNhacBamXacNhan() {
        assertEquals("Đã chọn 3 khoản, tổng 1.250.000 đ. Bấm Xác nhận thu "
                + "để lập phiếu.", ThuTienController.cauDaChon(3,
                        new BigDecimal("1250000")));
    }

    @Test
    void loiTienQuyNeuTenQuy() {
        assertTrue(ThuTienController.cauSaiTienQuy("Quỹ vì người nghèo")
                .startsWith("Quỹ vì người nghèo: Số tiền ghi theo đồng"));
    }
}
