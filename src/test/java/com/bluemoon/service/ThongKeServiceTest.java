package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử tổng thu tháng (US-016, AC-046, AC-047). */
class ThongKeServiceTest {

    private static final Clock DONG_HO = Clock.fixed(
            Instant.parse("2026-12-04T03:00:00Z"),
            ZoneId.of("Asia/Ho_Chi_Minh"));

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void ac046_tongThuChiTinhPhieuChuaHuyTrongThangHienTai() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        DaoGiaLap dao = new DaoGiaLap(new BigDecimal("1250000"));
        ThongKeService service = new ThongKeService(dao, DONG_HO);

        assertEquals(0, new BigDecimal("1250000").compareTo(
                service.tongThuThangHienTai()));
        assertEquals(LocalDateTime.of(2026, 12, 1, 0, 0), dao.tu);
        assertEquals(LocalDateTime.of(2027, 1, 1, 0, 0), dao.den);
    }

    @Test
    void ac047_thangChuaCoGiaoDichTraVeKhong() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        ThongKeService service = new ThongKeService(
                new DaoGiaLap(BigDecimal.ZERO), DONG_HO);

        assertEquals(BigDecimal.ZERO, service.tongThuThangHienTai());
    }

    @Test
    void chuaDangNhapBiTuChoi() {
        ThongKeService service = new ThongKeService(
                new DaoGiaLap(BigDecimal.ZERO), DONG_HO);

        assertThrows(LoiKhongCoQuyen.class,
                service::tongThuThangHienTai);
    }

    @Test
    void vaiTroKhongDuocPhepBiTuChoi() {
        PhienDangNhap.batDau(new NguoiDung(3, "khac", "Người dùng",
                null));
        ThongKeService service = new ThongKeService(
                new DaoGiaLap(BigDecimal.ZERO), DONG_HO);

        assertThrows(LoiKhongCoQuyen.class,
                service::tongThuThangHienTai);
    }

    private static final class DaoGiaLap
            implements com.bluemoon.dao.ThongKeDao {

        private final BigDecimal tong;
        private LocalDateTime tu;
        private LocalDateTime den;

        DaoGiaLap(BigDecimal tong) {
            this.tong = tong;
        }

        @Override
        public BigDecimal tongThu(LocalDateTime tu, LocalDateTime den) {
            this.tu = tu;
            this.den = den;
            return tong;
        }
    }
}
