package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.util.ThuTheoThang.Khoang;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Chia tuần, cộng dồn và tỷ lệ của màn Báo cáo thu. */
class ThuTheoThangTest {

    private static final YearMonth THANG_12 = YearMonth.of(2026, 12);

    @Test
    void chiaTuanTheoDoDaiThang() {
        List<String> bon = List.of("1–7", "8–14", "15–21", "22–28");
        assertEquals(bon, ten(YearMonth.of(2027, 2)));
        assertEquals(them(bon, "29"), ten(YearMonth.of(2028, 2)));
        assertEquals(them(bon, "29–30"), ten(YearMonth.of(2026, 11)));
        assertEquals(them(bon, "29–31"), ten(THANG_12));
    }

    @Test
    void tongCotBangDiemCuoiDuongVaTongPhieu() {
        List<DongBaoCaoThu> cac = List.of(
                phieu("PT-1", 1, 300, HinhThucThanhToan.TIEN_MAT),
                phieu("PT-2", 7, 200, HinhThucThanhToan.CHUYEN_KHOAN),
                phieu("PT-3", 8, 50, HinhThucThanhToan.TIEN_MAT),
                phieu("PT-4", 31, 70, HinhThucThanhToan.CHUYEN_KHOAN),
                phieu("PT-5", 31, 0, null));
        BigDecimal tong = ThuTheoThang.cong(cac).tong();
        BigDecimal cot = ThuTheoThang.cacKhoang(THANG_12).stream()
                .map(k -> ThuTheoThang.cong(cac.stream().filter(k::chua)
                        .toList()).tong())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<BigDecimal> duong = ThuTheoThang.congDon(THANG_12,
                LocalDate.of(2027, 1, 5), cac);
        assertEquals(new BigDecimal("620"), tong);
        assertEquals(tong, cot);
        assertEquals(31, duong.size());
        assertEquals(tong, duong.get(30));
    }

    @Test
    void duongDungOHomNay() {
        assertEquals(15, ThuTheoThang.congDon(THANG_12,
                LocalDate.of(2026, 12, 15), List.of()).size());
        assertEquals(0, ThuTheoThang.congDon(THANG_12,
                LocalDate.of(2026, 11, 30), List.of()).size());
    }

    @Test
    void haiTyLeLuonDuMotTram() {
        assertEquals(-1, phanTram(0, 0));
        assertEquals(100, phanTram(5, 0));
        assertEquals(0, phanTram(0, 5));
        assertEquals(33, phanTram(1, 2));
        assertEquals(1, phanTram(1, 100_000));
        assertEquals(99, phanTram(100_000, 1));
    }

    private static int phanTram(long tienMat, long chuyenKhoan) {
        return ThuTheoThang.phanTramTienMat(new ThuTrongNgay(1,
                BigDecimal.valueOf(tienMat),
                BigDecimal.valueOf(chuyenKhoan)));
    }

    private static List<String> ten(YearMonth thang) {
        return ThuTheoThang.cacKhoang(thang).stream().map(Khoang::ten)
                .toList();
    }

    private static List<String> them(List<String> dau, String cuoi) {
        return Stream.concat(dau.stream(), Stream.of(cuoi)).toList();
    }

    private static DongBaoCaoThu phieu(String so, int ngay, long tien,
            HinhThucThanhToan hinhThuc) {
        return new DongBaoCaoThu(1, so, "A0101", "Chủ hộ", Map.of(),
                BigDecimal.valueOf(tien),
                THANG_12.atDay(ngay).atTime(9, 0), hinhThuc, null);
    }
}
