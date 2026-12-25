package com.bluemoon;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Giao diện tiếng Việt kể cả khi Windows để tiếng Anh. */
class LauncherTest {

    private final Locale banDau = Locale.getDefault();

    @Test
    void windowsTiengAnhVanDungLichTiengViet() {
        Locale.setDefault(Locale.US);
        Launcher.datNgonNgu();
        // DatePicker lấy tên thứ và ngày đầu tuần từ ngôn ngữ này.
        Locale dung = Locale.getDefault(Locale.Category.FORMAT);
        assertEquals("vi-VN", dung.toLanguageTag());
        assertEquals("vi-VN", Locale.getDefault(Locale.Category.DISPLAY)
                .toLanguageTag());
        assertEquals(DayOfWeek.MONDAY,
                WeekFields.of(dung).getFirstDayOfWeek());
        assertEquals("Thứ Hai", DayOfWeek.MONDAY.getDisplayName(
                TextStyle.FULL, dung));
    }

    @Test
    void doiNgonNguKhongDoiSoTienDienTichNgaySoBienLai() {
        Locale.setDefault(Locale.US);
        List<Object> truoc = cacGiaTri();
        Launcher.datNgonNgu();
        assertEquals(truoc, cacGiaTri());
    }

    private static List<Object> cacGiaTri() {
        return List.of(
                SoTien.dinhDangDong(new BigDecimal("1250000")),
                SoTien.doc("1.250.000"),
                DienTich.dinhDang(new BigDecimal("1072.5")),
                DienTich.doc("72,50"),
                Ngay.dinhDang(LocalDate.of(2026, 9, 5)),
                new PhieuThu(1, 2026, 51, 1, BigDecimal.ONE,
                        HinhThucThanhToan.TIEN_MAT,
                        LocalDateTime.of(2026, 9, 5, 8, 0)).soBienLai());
    }

    @AfterEach
    void traLaiNgonNgu() {
        Locale.setDefault(banDau);
    }

    @Test
    void dungGioVietNamDuMayDatMuiGioKhac() {
        TimeZone truoc = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
            Launcher.datMuiGio();
            assertEquals("Asia/Ho_Chi_Minh", ZoneId.systemDefault().getId());
        } finally {
            TimeZone.setDefault(truoc);
        }
    }
}
