package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.ThongKeKhoanThuDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HoThuKhoan;
import com.bluemoon.model.KetQuaThongKeKhoanThu;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TongQuanKhoanThu;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử nghiệp vụ thống kê theo khoản thu (US-019). */
class ThongKeKhoanThuServiceTest {

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void ac052_thongKeKhoanBatBuocTheoThangDaChot() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        KhoanPhi khoan = new KhoanPhi(2, "Phí quản lý",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                new BigDecimal("7000"), LocalDate.of(2026, 1, 1), null,
                TrangThaiKhoanPhi.DANG_THU, null);
        DaoKhoan ds = new DaoKhoan(khoan);
        DaoThongKe thongKe = new DaoThongKe();
        YearMonth thang = YearMonth.of(2026, 11);
        thongKe.thangDaChot = List.of(thang);
        thongKe.tong = new BigDecimal("350000");

        KetQuaThongKeKhoanThu ketQua = new ThongKeKhoanThuService(
                ds, thongKe).thongKe(2, thang);

        assertEquals("11/2026", ketQua.moTaDot());
        assertEquals(new BigDecimal("350000"), ketQua.tongThu());
    }

    @Test
    void ac053_khongCoGiaoDichTongBangKhong() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        KhoanPhi khoan = new KhoanPhi(3, "Quỹ khuyến học",
                LoaiKhoanPhi.TU_NGUYEN, CachTinhPhi.KHONG_CO_DINH,
                null, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                TrangThaiKhoanPhi.DANG_THU, null);
        DaoThongKe thongKe = new DaoThongKe();
        thongKe.tong = BigDecimal.ZERO;

        KetQuaThongKeKhoanThu ketQua = new ThongKeKhoanThuService(
                new DaoKhoan(khoan), thongKe).thongKe(3, null);

        assertEquals("01/01/2026 – 31/12/2026", ketQua.moTaDot());
        assertEquals(BigDecimal.ZERO, ketQua.tongThu());
        assertEquals(null, thongKe.thangDuocChon);
    }

    @Test
    void thangBatBuocChuaChotBiTuChoi() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        KhoanPhi khoan = new KhoanPhi(4, "Phí gửi xe",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.CO_DINH_THEO_HO,
                new BigDecimal("100000"), LocalDate.of(2026, 1, 1), null,
                TrangThaiKhoanPhi.DANG_THU, null);
        assertThrows(IllegalArgumentException.class,
                () -> new ThongKeKhoanThuService(new DaoKhoan(khoan),
                        new DaoThongKe()).thongKe(4, YearMonth.of(2026, 11)));
    }

    @Test
    void thuQuyKhongDuocXemThongKeTheoKhoan() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> new ThongKeKhoanThuService(
                        new DaoKhoan(null), new DaoThongKe())
                        .danhSachKhoan());
    }

    @Test
    void chuaDangNhapBiTuChoi() {
        assertThrows(LoiKhongCoQuyen.class,
                () -> new ThongKeKhoanThuService(
                        new DaoKhoan(null), new DaoThongKe())
                        .danhSachKhoan());
    }

    @Test
    void thuQuyKhongDuocXemTongQuan() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        ThongKeKhoanThuService service = new ThongKeKhoanThuService(
                new DaoKhoan(null), new DaoThongKe());
        assertThrows(LoiKhongCoQuyen.class, service::cacThangDaChot);
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.tongQuan(YearMonth.of(2026, 11)));
    }

    @Test
    void theSoLieuKhopTungHo() {
        LocalDateTime luc = LocalDateTime.of(2026, 12, 1, 9, 0);
        KetQuaThongKeKhoanThu kq = new KetQuaThongKeKhoanThu(null, "",
                new BigDecimal("300"), List.of(
                        ho("A0101", "100", "100", luc),
                        ho("A0102", "200", "200", luc),
                        ho("A0103", "400", "0", null)));

        assertEquals(new BigDecimal("700"), kq.phaiThu());
        assertEquals(new BigDecimal("400"), kq.conThieu());
        assertEquals(kq.phaiThu(), kq.tongThu().add(kq.conThieu()));
        assertEquals(2, kq.soHoDaDong());
        assertEquals(66, kq.tyLeHo());
        assertEquals(new BigDecimal("150"), kq.trungBinhMoiHo());
    }

    @Test
    void trungBinhTronDenDongVaKhongChiaChoKhong() {
        LocalDateTime luc = LocalDateTime.of(2026, 12, 1, 9, 0);
        KetQuaThongKeKhoanThu kq = new KetQuaThongKeKhoanThu(null, "",
                new BigDecimal("50000"), List.of(ho("A0101", null, "1", luc),
                        ho("A0102", null, "1", luc),
                        ho("A0103", null, "1", luc)));
        assertEquals(new BigDecimal("16667"), kq.trungBinhMoiHo());

        KetQuaThongKeKhoanThu rong = new KetQuaThongKeKhoanThu(null, "",
                BigDecimal.ZERO, List.of());
        assertEquals(BigDecimal.ZERO, rong.trungBinhMoiHo());
        assertEquals(0, rong.tyLeHo());
    }

    private static HoThuKhoan ho(String ma, String phaiNop, String daNop,
            LocalDateTime ngay) {
        return new HoThuKhoan(ma, "Chủ hộ " + ma,
                phaiNop == null ? null : new BigDecimal(phaiNop),
                new BigDecimal(daNop), ngay);
    }

    private static final class DaoKhoan implements KhoanPhiDao {
        private final KhoanPhi khoan;

        DaoKhoan(KhoanPhi khoan) {
            this.khoan = khoan;
        }

        @Override
        public Optional<KhoanPhi> timTheoId(int id) {
            return Optional.ofNullable(khoan);
        }

        @Override
        public List<KhoanPhi> layDanhSach() {
            return khoan == null ? List.of() : List.of(khoan);
        }

        @Override
        public int them(KhoanPhi k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int them(KhoanPhi k, NguoiDung n) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean tonTaiTenTrongDot(String t, LocalDate n) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<KhoanPhi> timTheoTen(String t) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean tonTaiTenKhac(String ten, LocalDate tuNgay,
                int khoanId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean suaTuNguyen(KhoanPhi khoan, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void doiTrangThai(int id, TrangThaiKhoanPhi moi,
                NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void capNhatDonGia(int id, BigDecimal d, NguoiDung n,
                String nd) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class DaoThongKe implements ThongKeKhoanThuDao {
        private List<YearMonth> thangDaChot = List.of();
        private BigDecimal tong = BigDecimal.ZERO;
        private List<HoThuKhoan> cacHo = List.of();
        private YearMonth thangDuocChon;

        @Override
        public List<YearMonth> cacThangDaChot(int id) {
            return thangDaChot;
        }

        @Override
        public BigDecimal tongThu(int id, YearMonth thang) {
            thangDuocChon = thang;
            return tong;
        }

        @Override
        public List<YearMonth> cacThangDaChot() {
            return thangDaChot;
        }

        @Override
        public List<TongQuanKhoanThu> tongQuan(YearMonth thang) {
            return List.of();
        }

        @Override
        public List<HoThuKhoan> cacHoPhaiNop(int id, YearMonth thang) {
            return cacHo;
        }

        @Override
        public List<HoThuKhoan> cacHoDongGop(int id) {
            return cacHo;
        }
    }
}
