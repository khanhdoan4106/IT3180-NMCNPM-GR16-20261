package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.ThongBaoPhiDao;
import com.bluemoon.model.DongThongBaoPhi;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.HoThongBaoPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThongBaoPhiHo;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauThemHo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Nghiệp vụ thông báo phí (US-015, UC015) với DAO giả. */
class ThongBaoPhiServiceTest {

    private static final YearMonth THANG_10 = YearMonth.of(2026, 10);
    private static final YearMonth THANG_11 = YearMonth.of(2026, 11);

    private HoGia hoDao;
    private ThongBaoGia tbDao;
    private ThongBaoPhiService service;

    @BeforeEach
    void datLai() {
        hoDao = new HoGia();
        tbDao = new ThongBaoGia();
        service = new ThongBaoPhiService(hoDao, tbDao, tbDao);
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        tbDao.daChot.add(THANG_10);
        tbDao.daChot.add(THANG_11);
    }

    @AfterEach
    void ketThuc() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void ac044_taoThongBaoChoHoGomKhoanThangVaNoThangTruoc() {
        hoDao.themDangO(1, "A-101", "Nguyễn Văn An");
        tbDao.themKhoan(1, 101, THANG_10, "Phí dịch vụ", "362500");
        tbDao.themKhoan(1, 102, THANG_11, "Phí dịch vụ", "362500");
        tbDao.themKhoan(1, 103, THANG_11, "Phí quản lý", "507500");
        // Khoản 0 đ phải được bỏ qua (giả định 33).
        tbDao.themKhoan(1, 104, THANG_11, "Phí miễn", "0");

        ThongBaoPhiHo tb = service.taoThongBaoChoHo(THANG_11, 1);

        assertEquals(THANG_11, tb.thang());
        assertEquals("A-101", tb.maCanHo());
        assertEquals(2, tb.cacKhoanThangNay().size());
        assertEquals(1, tb.cacKhoanNoTruoc().size());
        assertEquals(0, new BigDecimal("870000").compareTo(tb.tongThangNay()));
        assertEquals(0, new BigDecimal("362500").compareTo(tb.tongNoTruoc()));
        assertEquals(0, new BigDecimal("1232500").compareTo(tb.tongCanDong()));
    }

    @Test
    void ac045_hoKhongCoKhoanCanDongBiBaoLoi() {
        hoDao.themDangO(1, "A-101", "Nguyễn Văn An");
        tbDao.themKhoan(1, 101, THANG_11, "Phí miễn", "0");

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.taoThongBaoChoHo(THANG_11, 1));
        assertEquals("Hộ A-101 không có khoản phải nộp.", loi.getMessage());
    }

    @Test
    void giaDinh35_chuaChotThangBiTuChoi() {
        hoDao.themDangO(1, "A-101", "Nguyễn Văn An");
        YearMonth thang12 = YearMonth.of(2026, 12);

        assertThrows(LoiNghiepVu.class,
                () -> service.danhSachHo(thang12, "", false));
        assertThrows(LoiNghiepVu.class,
                () -> service.taoThongBaoChoHo(thang12, 1));
        assertThrows(LoiNghiepVu.class,
                () -> service.taoThongBaoTatCa(thang12));
    }

    @Test
    void giaDinh35_inTatCaChiGomHoDangOConKhoanCanDong() {
        hoDao.themDangO(1, "A-101", "Nguyễn Văn An");
        hoDao.themDangO(2, "A-102", "Trần Thị Bình");
        hoDao.themDaChuyenDi(3, "B-201", "Lê Văn Cường");

        tbDao.themKhoan(1, 101, THANG_11, "Phí dịch vụ", "300000");
        // Hộ 2 không nợ -> bỏ qua khi in tất cả.
        // Hộ 3 đã chuyển đi nhưng còn nợ -> bỏ qua khi in tất cả.
        tbDao.themKhoan(3, 102, THANG_10, "Phí quản lý", "400000");

        List<ThongBaoPhiHo> ds = service.taoThongBaoTatCa(THANG_11);

        assertEquals(1, ds.size());
        assertEquals("A-101", ds.get(0).maCanHo());
    }

    @Test
    void giaDinh35_hoDaChuyenDiVanInRiengDuocVaLocKhongDau() {
        hoDao.themDangO(1, "A-101", "Nguyễn Văn An");
        hoDao.themDaChuyenDi(2, "B-201", "Trần Thị Cúc");
        tbDao.themKhoan(2, 101, THANG_10, "Phí dịch vụ", "350000");

        List<HoThongBaoPhi> chiDangO = service.danhSachHo(THANG_11, "", false);
        assertEquals(1, chiDangO.size());

        List<HoThongBaoPhi> timCu = service.danhSachHo(THANG_11, "cuc", true);
        assertEquals(1, timCu.size());
        assertFalse(timCu.get(0).dangO());
        assertEquals(0, new BigDecimal("350000").compareTo(
                timCu.get(0).tongCanDong()));

        ThongBaoPhiHo tbRieng = service.taoThongBaoChoHo(THANG_11, 2);
        assertFalse(tbRieng.dangO());
        assertEquals(0, new BigDecimal("350000").compareTo(
                tbRieng.tongCanDong()));
    }

    @Test
    void giaDinh35_khongCoHoConNoKhiInTatCaBaoLoi() {
        hoDao.themDangO(1, "A-101", "Nguyễn Văn An");

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.taoThongBaoTatCa(THANG_11));
        assertTrue(loi.getMessage().contains("không có hộ đang ở nào"));
    }

    @Test
    void phanQuyen_thuQuyVaChuaDangNhapBiTuChoi() {
        hoDao.themDangO(1, "A-101", "Nguyễn Văn An");
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.danhSachThangDaChot());
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.danhSachHo(THANG_11, "", false));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.taoThongBaoChoHo(THANG_11, 1));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.taoThongBaoTatCa(THANG_11));

        PhienDangNhap.ketThuc();
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.taoThongBaoTatCa(THANG_11));
        assertEquals(0, hoDao.soLanDoc);
    }

    private static final class HoGia implements HoGiaDinhDao {
        private final List<HoGiaDinh> dangO = new ArrayList<>();
        private final List<HoGiaDinh> daChuyenDi = new ArrayList<>();
        private int soLanDoc;

        void themDangO(int id, String ma, String chuHo) {
            dangO.add(new HoGiaDinh(id, ma, LoaiCanHo.CAN_HO, 1,
                    new BigDecimal("72.50"), chuHo, null, 1,
                    LocalDate.of(2026, 1, 1)));
        }

        void themDaChuyenDi(int id, String ma, String chuHo) {
            daChuyenDi.add(new HoGiaDinh(id, ma, LoaiCanHo.CAN_HO, 1,
                    new BigDecimal("72.50"), chuHo, null, 1,
                    LocalDate.of(2026, 1, 1)));
        }

        @Override
        public boolean suaHo(com.bluemoon.model.YeuCauSuaHo yeuCau,
                NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean doiNgayDenTruocNgaySinhChuHo(int hoId,
                LocalDate ngayMoi) {
            return false;
        }

        @Override
        public java.util.Optional<YearMonth> thangChotGanNhat(int hoId) {
            return java.util.Optional.empty();
        }

        @Override
        public List<HoGiaDinh> layDanhSachDangO() {
            soLanDoc++;
            return new ArrayList<>(dangO);
        }

        @Override
        public List<HoGiaDinh> layDanhSachDaChuyenDi() {
            soLanDoc++;
            return new ArrayList<>(daChuyenDi);
        }

        @Override
        public boolean tonTaiMaCanHoDangO(String maCanHo) {
            return false;
        }

        @Override
        public boolean tonTaiCccdDangO(String soCccd) {
            return false;
        }

        @Override
        public int themHoGiaDinh(YeuCauThemHo yeuCau, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }

        @Override
        public BigDecimal tongNoCuaHo(int hoId) {
            return BigDecimal.ZERO;
        }

        @Override
        public int chuyenDi(int hoId, NguoiDung nguoiDung) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class ThongBaoGia
            implements ThongBaoPhiDao, DotThuDao {
        private final Set<YearMonth> daChot = new HashSet<>();
        private final List<KhoanChuaDongHo> ds = new ArrayList<>();

        void themKhoan(int hoId, int id, YearMonth thang, String ten,
                String tien) {
            ds.add(new KhoanChuaDongHo(hoId, new DongThongBaoPhi(
                    id, thang, ten, new BigDecimal("72.50"),
                    new BigDecimal("5000"), new BigDecimal(tien))));
        }

        @Override
        public Optional<DotThu> timTheoThang(LocalDate thang) {
            YearMonth ym = YearMonth.from(thang);
            return daChot.contains(ym)
                    ? Optional.of(new DotThu(1, thang, 1, "Quản trị",
                            LocalDateTime.now()))
                    : Optional.empty();
        }

        @Override
        public List<YearMonth> danhSachThangDaChot() {
            return daChot.stream().sorted((a, b) -> b.compareTo(a)).toList();
        }

        @Override
        public List<KhoanChuaDongHo> layKhoanChuaDongDenThang(
                LocalDate thangChot) {
            YearMonth ym = YearMonth.from(thangChot);
            return ds.stream()
                    .filter(k -> !k.dong().thangDot().isAfter(ym)
                            && k.dong().soTien().signum() > 0)
                    .toList();
        }

        @Override
        public List<DongThongBaoPhi> layKhoanChuaDongCuaHoDenThang(
                int hoId, LocalDate thangChot) {
            YearMonth ym = YearMonth.from(thangChot);
            return ds.stream()
                    .filter(k -> k.hoId() == hoId
                            && !k.dong().thangDot().isAfter(ym)
                            && k.dong().soTien().signum() > 0)
                    .map(KhoanChuaDongHo::dong)
                    .toList();
        }
    }
}
