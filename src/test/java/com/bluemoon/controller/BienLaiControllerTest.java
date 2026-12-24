package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.BienLai;
import com.bluemoon.model.LocPhieuThu;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class BienLaiControllerTest {

    private static final YearMonth THANG_12 = YearMonth.of(2026, 12);

    @Test
    void cauBangTrongNoiViSaoKhongCoPhieu() {
        assertEquals("Chưa có phiếu thu nào. Phiếu lập ở màn Thu phí sẽ "
                + "hiện ở đây.", BienLaiController.cauBangTrong(
                new LocPhieuThu(null, null, null, " ")));
        assertEquals("Tháng 12/2026 chưa có phiếu thu nào. Phiếu lập ở màn "
                + "Thu phí sẽ hiện ở đây.", BienLaiController.cauBangTrong(
                new LocPhieuThu(THANG_12, null, null, "")));
        String locKhongRa = "Không có phiếu nào khớp bộ lọc. Chọn “Tất cả "
                + "các tháng” hoặc bỏ bớt điều kiện.";
        assertEquals(locKhongRa, BienLaiController.cauBangTrong(
                new LocPhieuThu(THANG_12, true, null, "")));
        assertEquals(locKhongRa, BienLaiController.cauBangTrong(
                new LocPhieuThu(null, null, null, "A0601")));
    }

    @Test
    void chiTietGhiNguoiNopHinhThucVaTong() {
        assertEquals("Căn hộ A0601, chủ hộ Lê Văn C. Người nộp: không ghi. "
                + "Người thu: Trần Thị B. Tiền mặt, tổng 1 đ. Đã in 0 lần.",
                BienLaiController.moTaChiTiet(phieu("TIEN_MAT", null,
                        BigDecimal.ONE)));
        assertEquals("Căn hộ A0601, chủ hộ Lê Văn C. Người nộp: Lê Văn D. "
                + "Người thu: Trần Thị B. Phiếu không thu tiền.",
                BienLaiController.moTaChiTiet(phieu(null, "Lê Văn D",
                        BigDecimal.ZERO)));
    }

    /** Ghi chú nhập lúc thu phải đọc lại được ở chi tiết phiếu. */
    @Test
    void moTaChiTietGhiCaGhiChu() {
        BienLai phieu = new BienLai(1, "PT-2026-00012", "A0601", null,
                "TIEN_MAT", null, "Trần Thị B", 2, true,
                LocalDateTime.of(2026, 12, 15, 9, 0), BigDecimal.ONE, 0,
                false, null, null, null, List.of(), "Hẹn nộp nốt 20/12");
        assertTrue(BienLaiController.moTaChiTiet(phieu)
                .endsWith("Đã in 0 lần. Ghi chú: Hẹn nộp nốt 20/12"));
    }

    private static BienLai phieu(String hinhThuc, String nguoiNop,
            BigDecimal tong) {
        return new BienLai(1, "PT-2026-00012", "A0601", "Lê Văn C",
                hinhThuc, nguoiNop, "Trần Thị B", 2, true,
                LocalDateTime.of(2026, 12, 15, 9, 0), tong, 0,
                false, null, null, null, List.of(), null);
    }

    @Test
    void hopNhapLyDoGhiRoPhieuCanHoSoTien() {
        BienLai phieu = new BienLai(1, "PT-2026-00012", "A0601", "Lê Văn C",
                "TIEN_MAT", null, "Trần Thị B", 2, true,
                LocalDateTime.of(2026, 12, 15, 9, 0),
                new BigDecimal("864000"), 0, false, null, null, null,
                List.of(), null);

        assertEquals("Phiếu PT-2026-00012 của căn hộ A0601\nSố tiền: 864.000 đ",
                BienLaiController.moTaPhieuHuy(phieu));
    }
}
