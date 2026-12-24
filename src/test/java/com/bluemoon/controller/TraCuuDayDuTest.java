package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Câu chữ và bộ lọc của các màn Nhật ký, Nhân khẩu, Báo cáo thu. */
class TraCuuDayDuTest {

    private static final LocalDateTime LUC =
            LocalDateTime.of(2026, 12, 24, 9, 5, 7);

    @Test
    void nhatKyDaiCatBotTrongBangNhungDocDuODuoi() {
        String dai = "Diện tích: 70 -> 75 m²; ".repeat(20).strip();
        String gon = NhatKyController.rutGon(dai);

        assertTrue(gon.length() <= 81 && gon.endsWith("…"));
        assertEquals("Ngắn", NhatKyController.rutGon("Ngắn"));
        assertEquals("24/12/2026 09:05:07, admin, Sửa hộ\n"
                + "Đối tượng: Hộ A0601\n" + dai, NhatKyController.moTaDayDu(
                new NhatKy(1, LUC, "admin", ThaoTac.SUA_HO, "Hộ A0601",
                        dai)));
        assertTrue(NhatKyController.moTaDayDu(new NhatKy(1, LUC, "admin",
                ThaoTac.SUA_HO, "Hộ A0601", null))
                .endsWith("Không ghi thêm nội dung."));
        assertEquals("", NhatKyController.moTaDayDu(null));
    }

    @Test
    void cauTimNguoiNoiRoKhiConNhieuKetQua() {
        assertEquals("Không tìm thấy ai có họ tên hoặc số CCCD như vậy.",
                NhanKhauController.cauTimNguoi(0));
        assertEquals("Tìm thấy 3 người. Bấm một người để mở hộ của người "
                + "đó.", NhanKhauController.cauTimNguoi(3));
        assertTrue(NhanKhauController.cauTimNguoi(50)
                .startsWith("Hiện 50 người đầu tiên, gõ thêm"));
    }

    @Test
    void baoCaoThuLocTheoHinhThucGiuSoThuTu() {
        List<DongBaoCaoThu> cacPhieu = List.of(
                phieu(1, HinhThucThanhToan.TIEN_MAT), phieu(2, null),
                phieu(3, HinhThucThanhToan.CHUYEN_KHOAN));

        assertEquals(cacPhieu, BaoCaoThuController.loc(cacPhieu, null));
        assertEquals(List.of(3), BaoCaoThuController.loc(cacPhieu,
                HinhThucThanhToan.CHUYEN_KHOAN).stream()
                .map(DongBaoCaoThu::stt).toList());
    }

    private static DongBaoCaoThu phieu(int stt, HinhThucThanhToan cach) {
        return new DongBaoCaoThu(stt, "PT-2026-0000" + stt, "A0601",
                "Lê Văn C", Map.of(), BigDecimal.ONE, LUC, cach, null);
    }
}
