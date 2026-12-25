package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.HoTraCuuPhi;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Câu báo của nút "Thu tất cả" ở tab Thu khoản bắt buộc. */
class ThuTienControllerTest {

    @Test
    void thuTatCaThieuHinhThucThiNhacDienNot() {
        assertEquals("Đã chọn 3 khoản, tổng 1.250.000 đ. Điền ô còn thiếu rồi "
                + "bấm “Xác nhận thu”.", ThuTienController.cauDaChon(3,
                        new BigDecimal("1250000")));
    }

    @Test
    void hopThuTatCaGhiHoSoKhoanTongVaHinhThuc() {
        HoTraCuuPhi ho = new HoTraCuuPhi(1, "A0203", "Vương Đức Long", true,
                3, 3, new BigDecimal("1078000"));

        assertEquals("Hộ A0203 – Vương Đức Long\n"
                + "3 khoản bắt buộc: 1.078.000 đ\n"
                + "Tổng phiếu: 1.078.000 đ\nHình thức: Tiền mặt",
                ThuTienController.noiDungThuTatCa(ho, 3,
                        new BigDecimal("1078000"), Map.of(), "Tiền mặt"));
    }

    @Test
    void hopThuTatCaGhiRoTienQuyTinhCung() {
        HoTraCuuPhi ho = new HoTraCuuPhi(1, "A0203", null, true, 3, 3,
                new BigDecimal("1078000"));

        assertEquals("Hộ A0203\n3 khoản bắt buộc: 1.078.000 đ\n"
                + "Đóng góp Quỹ biển đảo: 50.000 đ\n"
                + "Tổng phiếu: 1.128.000 đ\nHình thức: Chuyển khoản",
                ThuTienController.noiDungThuTatCa(ho, 3,
                        new BigDecimal("1078000"), Map.of("Quỹ biển đảo",
                                new BigDecimal("50000")), "Chuyển khoản"));
    }

    @Test
    void loiTienQuyNeuTenQuy() {
        assertTrue(ThuTienController.cauSaiTienQuy("Quỹ vì người nghèo",
                "10.5").startsWith("Quỹ vì người nghèo: Số tiền ghi theo "
                        + "đồng"));
        assertEquals("Quỹ A: Số tiền tối đa là 999.999.999.999 đ.",
                ThuTienController.cauSaiTienQuy("Quỹ A",
                        "1.000.000.000.000"));
    }
}
