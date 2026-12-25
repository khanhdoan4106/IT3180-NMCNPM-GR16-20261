package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.BienLai;
import com.bluemoon.model.LocPhieuThu;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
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
    void chiTietGhiNguoiNopVaHinhThuc() {
        Map<String, String> muc = BienLaiController.chiTiet(
                phieu("TIEN_MAT", null, BigDecimal.ONE));
        assertEquals(List.of("Căn hộ", "Chủ hộ", "Người nộp", "Người thu",
                "Thu lúc", "Hình thức", "Số lần in"),
                List.copyOf(muc.keySet()));
        assertEquals("Không ghi", muc.get("Người nộp"));
        assertEquals("Tiền mặt", muc.get("Hình thức"));
        assertEquals("15/12/2026 09:00", muc.get("Thu lúc"));
        muc = BienLaiController.chiTiet(phieu(null, "Lê Văn D",
                BigDecimal.ZERO));
        assertEquals("Lê Văn D", muc.get("Người nộp"));
        assertEquals("Không thu tiền", muc.get("Hình thức"));
    }

    /** Ghi chú nhập lúc thu phải đọc lại được ở chi tiết phiếu. */
    @Test
    void chiTietCoCaGhiChu() {
        BienLai phieu = new BienLai(1, "PT-2026-00012", "A0601", null,
                "TIEN_MAT", null, "Trần Thị B", 2, true,
                LocalDateTime.of(2026, 12, 15, 9, 0), BigDecimal.ONE, 0,
                false, null, null, null, List.of(), "Hẹn nộp nốt 20/12");
        assertEquals("Hẹn nộp nốt 20/12",
                BienLaiController.chiTiet(phieu).get("Ghi chú"));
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
