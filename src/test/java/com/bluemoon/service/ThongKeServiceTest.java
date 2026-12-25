package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.ThongKeDao;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoChuaDongDu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử số liệu tổng thu và biểu đồ công nợ (US-016). */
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
    void bieuDoTraVeSauThangVaGhiNhanThangChuaChot() {
        PhienDangNhap.batDau(new NguoiDung(4, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        YearMonth thangChot = YearMonth.of(2026, 10);
        ThongKeCongNoThang duLieu = new ThongKeCongNoThang(thangChot,
                new BigDecimal("1000000"), new BigDecimal("300000"),
                new BigDecimal("100000"), new BigDecimal("600000"), true);
        DaoGiaLap dao = new DaoGiaLap(BigDecimal.ZERO);
        dao.cacThang = List.of(duLieu);

        List<ThongKeCongNoThang> ketQua =
                new ThongKeService(dao, DONG_HO).congNoSauThangGanNhat();

        assertEquals(6, ketQua.size());
        assertEquals(YearMonth.of(2026, 7), ketQua.get(0).thang());
        assertEquals(YearMonth.of(2026, 12), ketQua.get(5).thang());
        assertEquals(40, ketQua.get(3).tyLeThu());
        assertEquals(false, ketQua.get(0).daChot());
        assertEquals(true, ketQua.get(3).daChot());
        assertEquals(YearMonth.of(2026, 7), dao.thangTu);
        assertEquals(YearMonth.of(2027, 1), dao.thangDen);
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

    @Test
    void thuHoVaConNoChoCaHaiVaiTroChanNguoiKhac() {
        DaoGiaLap dao = new DaoGiaLap(new BigDecimal("5000"));
        ThongKeService service = new ThongKeService(dao, DONG_HO);
        for (VaiTro vaiTro : VaiTro.values()) {
            PhienDangNhap.batDau(new NguoiDung(1, "a", "A", vaiTro));
            assertEquals(new BigDecimal("7000"),
                    service.thuHoThangHienTai());
            // Số hộ đếm từ 3 tháng, như màn Hộ nợ đọng.
            assertEquals(new CongNoConLai(new BigDecimal("5000"),
                    BigDecimal.ONE, 3),
                    service.congNoConLai());
        }
        PhienDangNhap.ketThuc();
        assertThrows(LoiKhongCoQuyen.class, service::thuHoThangHienTai);
        assertThrows(LoiKhongCoQuyen.class, service::congNoConLai);
    }

    /** Giả định 92: đúng người đang đăng nhập, trọn ngày hôm nay. */
    @Test
    void toiThuHomNayTheoNguoiDangNhapTrongNgay() {
        DaoGiaLap dao = new DaoGiaLap(BigDecimal.ZERO);
        ThongKeService service = new ThongKeService(dao, DONG_HO);
        PhienDangNhap.batDau(new NguoiDung(7, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));

        assertEquals(new BigDecimal("30"), service.toiThuHomNay().tong());
        assertEquals(7, dao.nguoiThuId);
        LocalDate homNay = LocalDate.now(DONG_HO);
        assertEquals(homNay.atStartOfDay(), dao.tu);
        assertEquals(homNay.plusDays(1).atStartOfDay(), dao.den);
        assertEquals(6, service.hoChuaDongDu().orElseThrow().chuaDu());

        PhienDangNhap.batDau(new NguoiDung(3, "khac", "Người dùng", null));
        assertThrows(LoiKhongCoQuyen.class, service::toiThuHomNay);
        assertThrows(LoiKhongCoQuyen.class, service::hoChuaDongDu);
    }

    private static final class DaoGiaLap implements ThongKeDao {

        private final BigDecimal tong;
        private LocalDateTime tu;
        private LocalDateTime den;
        private int nguoiThuId;
        private YearMonth thangTu;
        private YearMonth thangDen;
        private List<ThongKeCongNoThang> cacThang = List.of();

        DaoGiaLap(BigDecimal tong) {
            this.tong = tong;
        }

        @Override
        public BigDecimal tongThu(LocalDateTime tu, LocalDateTime den) {
            this.tu = tu;
            this.den = den;
            return tong;
        }

        @Override
        public BigDecimal tongThuHo(LocalDateTime tu, LocalDateTime den) {
            this.tu = tu;
            this.den = den;
            return new BigDecimal("7000");
        }

        @Override
        public ThuTrongNgay thuCuaNguoi(int nguoiThuId, LocalDateTime tu,
                LocalDateTime den) {
            this.nguoiThuId = nguoiThuId;
            this.tu = tu;
            this.den = den;
            return new ThuTrongNgay(2, BigDecimal.TEN,
                    new BigDecimal("20"));
        }

        @Override
        public Optional<HoChuaDongDu> hoChuaDongDu() {
            return Optional.of(new HoChuaDongDu(
                    YearMonth.of(2026, 11), 6, 14));
        }

        @Override
        public CongNoConLai congNoConLai(int soThang) {
            return new CongNoConLai(tong, BigDecimal.ONE, soThang);
        }

        @Override
        public List<ThongKeCongNoThang> congNoTheoThang(
                YearMonth tu, YearMonth den) {
            thangTu = tu;
            thangDen = den;
            return cacThang;
        }
    }
}
