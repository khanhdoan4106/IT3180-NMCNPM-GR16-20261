package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.bluemoon.model.HoThuKhoan;
import com.bluemoon.model.TongQuanKhoanThu;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Màn Thống kê theo khoản thu: lọc, dòng tổng, tháng mặc định, Excel. */
class ThongKeKhoanThuControllerTest {

    private static final List<HoThuKhoan> CAC_HO = List.of(
            new HoThuKhoan("A0101", "Nguyễn Đức An", tien("300"),
                    tien("300"), LocalDateTime.of(2026, 12, 31, 23, 59)),
            new HoThuKhoan("A0102", "Trần Bình", tien("200"),
                    BigDecimal.ZERO, null));

    @Test
    void doiKhoanGiuThangDangXemNeuKhoanCo() {
        YearMonth t12 = YearMonth.of(2026, 12);
        YearMonth t11 = YearMonth.of(2026, 11);
        assertEquals(t11, ThongKeKhoanThuController.thangMacDinh(
                List.of(t12, t11), t11));
        assertEquals(t12, ThongKeKhoanThuController.thangMacDinh(
                List.of(t12), t11));
        assertEquals(t12, ThongKeKhoanThuController.thangMacDinh(
                List.of(t12), null));
        assertNull(ThongKeKhoanThuController.thangMacDinh(
                List.of(), null));
    }

    @Test
    void locTheoTrangThaiVaTuKhoaKhongDau() {
        assertEquals(2, loc("Tất cả", "").size());
        assertEquals("A0102", loc("Chưa đóng", "").get(0).maCanHo());
        assertEquals("A0101", loc("Đã đóng", "").get(0).maCanHo());
        assertEquals("A0101", loc("Tất cả", "duc an").get(0).maCanHo());
        assertEquals(0, loc("Chưa đóng", "a0101").size());
        // % và _ là chữ thường, không phải ký tự đại diện.
        assertEquals(0, loc("Tất cả", "%").size());
        assertEquals(0, loc("Tất cả", "_").size());
    }

    @Test
    void xepCotNaoDongTongCungOCuoi() {
        TongQuanKhoanThu nho = new TongQuanKhoanThu(1, "A", tien("10"),
                tien("5"));
        TongQuanKhoanThu lon = new TongQuanKhoanThu(2, "B", tien("90"),
                tien("85"));
        List<TongQuanKhoanThu> dong = new ArrayList<>(List.of(nho, lon));
        dong.add(0, TongQuanKhoanThu.tong(dong));
        Comparator<TongQuanKhoanThu> theoTien =
                Comparator.comparing(TongQuanKhoanThu::phaiThu);

        dong.sort(ThongKeKhoanThuController.tongOCuoi(theoTien));
        assertEquals(List.of(1, 2, 0), ma(dong));
        dong.sort(ThongKeKhoanThuController.tongOCuoi(theoTien.reversed()));
        assertEquals(List.of(2, 1, 0), ma(dong));
        assertEquals(90, dong.get(2).tyLe());
        assertEquals(tien("10"), dong.get(2).conThieu());
    }

    @Test
    void excelCoDongCongKhopTungHo() {
        List<List<Object>> batBuoc =
                ThongKeKhoanThuController.dongCacHo(CAC_HO, true);
        assertEquals(3, batBuoc.size());
        assertEquals(List.of(1, "A0101", "Nguyễn Đức An", tien("300"),
                tien("300"), "31/12/2026", "Đã đóng"), batBuoc.get(0));
        assertEquals(List.of("", "", "Tổng cộng", tien("500"), tien("300"),
                "", ""), batBuoc.get(2));

        List<List<Object>> tuNguyen =
                ThongKeKhoanThuController.dongCacHo(CAC_HO, false);
        assertEquals(List.of("", "", "Tổng cộng", tien("300"), ""),
                tuNguyen.get(2));
    }

    @Test
    void tenTepKhongDau() {
        assertEquals("quy-vi-bien-dao-2026",
                LuuExcel.tenTep("Quỹ “Vì biển đảo” 2026 "));
    }

    private static List<HoThuKhoan> loc(String trangThai, String tuKhoa) {
        return ThongKeKhoanThuController.loc(CAC_HO, trangThai, tuKhoa);
    }

    private static List<Integer> ma(List<TongQuanKhoanThu> dong) {
        return dong.stream().map(TongQuanKhoanThu::khoanPhiId).toList();
    }

    private static BigDecimal tien(String so) {
        return new BigDecimal(so);
    }
}
