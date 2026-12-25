package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.LoaiLoiCsdl;
import com.bluemoon.dao.PhaiNopDao;
import com.bluemoon.dao.ThuHoDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongTepThuHo;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.model.KhoanThuHo;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.ThuHoService.KetQuaXemTruoc;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Kiểm thử nghiệp vụ và phân quyền nhập thu hộ CSV (US-025 phần 1:
 * AC-110 – AC-113, AC-115, AC-116).
 */
class ThuHoServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);
    private static final NguoiDung THU_QUY = new NguoiDung(
            2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY);
    private static final Path TEP_MAU =
            Path.of("src/test/resources/thu-ho/thu-ho-mau.csv");
    private static final Path TEP_DONG_SAI =
            Path.of("src/test/resources/thu-ho/thu-ho-dong-sai.csv");

    private HoDaoGia hoDao;
    private DotThuDaoGia dotThuDao;
    private ThuHoDaoGia thuHoDao;
    private ThuHoService service;

    @BeforeEach
    void khoiTao() {
        hoDao = new HoDaoGia();
        hoDao.ds.add(ho(1, "K01", "35.00"));
        hoDao.ds.add(ho(2, "A0601", "75.50"));
        hoDao.ds.add(ho(3, "A1205", "92.00"));
        hoDao.ds.add(ho(4, "PH01", "250.00"));

        dotThuDao = new DotThuDaoGia();
        dotThuDao.cacThang.add(LocalDate.of(2026, 12, 1));

        thuHoDao = new ThuHoDaoGia();
        service = new ThuHoService(hoDao, dotThuDao, thuHoDao);
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void ac116ChuaDangNhapHoacThuQuy_BiTuChoiKhongGoiDao() {
        assertThrows(LoiKhongCoQuyen.class, () -> service.xemTruoc(TEP_MAU));
        assertThrows(LoiKhongCoQuyen.class, () -> service.nhap(null));
        assertThrows(LoiKhongCoQuyen.class, service::cacKyDaNhap);

        PhienDangNhap.batDau(THU_QUY);
        assertThrows(LoiKhongCoQuyen.class, service::cacKyDaNhap);
        assertThrows(LoiKhongCoQuyen.class, () -> service.xemTruoc(TEP_MAU));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.xemTruoc("a.csv", new StringReader(
                        "ma_can_ho,loai_dich_vu,ky,so_tien\n"
                        + "K01,DIEN,12/2026,100000\n")));
        assertThrows(LoiKhongCoQuyen.class, () -> service.nhap(null));
        assertEquals(0, thuHoDao.soLanNhap);
    }

    @Test
    void ac110XemTruocTepMau_HopLeChuaGhiCsdl() {
        PhienDangNhap.batDau(QUAN_TRI);

        KetQuaXemTruoc kq = service.xemTruoc(TEP_MAU);

        assertEquals("thu-ho-mau.csv", kq.tenTep());
        assertEquals(6, kq.cacDong().size());
        assertEquals(6, kq.soDongHopLe());
        assertEquals(0, kq.soDongLoi());
        assertTrue(kq.nhapDuoc());
        assertEquals(0, new BigDecimal("3481000")
                .compareTo(kq.tongTienHopLe()));
        assertEquals(0, thuHoDao.soLanNhap);
    }

    @Test
    void ac111XemTruocTepDongSai_BaoHetTatCaDongSaiVaChanNhap() {
        PhienDangNhap.batDau(QUAN_TRI);

        KetQuaXemTruoc kq = service.xemTruoc(TEP_DONG_SAI);

        assertEquals(8, kq.cacDong().size());
        assertEquals(1, kq.soDongHopLe());
        assertEquals(7, kq.soDongLoi());
        assertFalse(kq.nhapDuoc());
        assertTrue(kq.khoanHopLe().isEmpty());

        assertTrue(dongTheoSo(kq, 2).hopLe());
        assertLoiChua(kq, 3, "A9999");
        assertLoiChua(kq, 4, "GAS");
        assertLoiChua(kq, 5, "sai dạng");
        assertLoiChua(kq, 6, "chưa chốt");
        assertLoiChua(kq, 7, "không dấu chấm");
        assertLoiChua(kq, 8, "lớn hơn 0");
        assertLoiChua(kq, 9, "dòng 2");

        assertThrows(LoiNghiepVu.class, () -> service.nhap(kq));
        assertEquals(0, thuHoDao.soLanNhap);
    }

    @Test
    void ac111SoTienVuotToiDaHoacAm_BaoLoi() {
        PhienDangNhap.batDau(QUAN_TRI);
        String csv = "ma_can_ho,loai_dich_vu,ky,so_tien\n"
                + "K01,DIEN,12/2026,100000001\n"
                + "K01,NUOC,12/2026,-5000\n";

        KetQuaXemTruoc kq = service.xemTruoc("qua-han.csv",
                new StringReader(csv));

        assertFalse(kq.nhapDuoc());
        assertLoiChua(kq, 2, "100.000.000");
        assertLoiChua(kq, 3, "nguyên dương");
    }

    @Test
    void ac112KhoanDaNhapTrongCsdl_BaoTrungVaKhongGhiDe() {
        PhienDangNhap.batDau(QUAN_TRI);
        thuHoDao.daCo.computeIfAbsent(YearMonth.of(2026, 12),
                k -> new HashSet<>()).add(
                        new ThuHoDao.KhoaThuHo(2, LoaiDichVuThuHo.DIEN));

        KetQuaXemTruoc kq = service.xemTruoc(TEP_MAU);

        assertFalse(kq.nhapDuoc());
        assertEquals(1, kq.soDongLoi());
        assertLoiChua(kq, 3, "đã được nhập");
        assertThrows(LoiNghiepVu.class, () -> service.nhap(kq));
        assertEquals(0, thuHoDao.soLanNhap);
    }

    @Test
    void ac112TrungKhoaKhiHaiMayNhapCungLuc_ChuyenThanhLoiNghiepVu() {
        PhienDangNhap.batDau(QUAN_TRI);
        KetQuaXemTruoc kq = service.xemTruoc(TEP_MAU);
        thuHoDao.loiKhiNhap = new LoiCsdl(LoaiLoiCsdl.KHAC,
                new SQLException("Duplicate entry", "23000", 1062));

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.nhap(kq));
        assertTrue(loi.getMessage().contains("đã được nhập"));
    }

    @Test
    void ac113NhapHopLe_GoiDaoVaTraSoKhoanTongTien() {
        PhienDangNhap.batDau(QUAN_TRI);
        KetQuaXemTruoc xemTruoc = service.xemTruoc(TEP_MAU);

        KetQuaNhapThuHo kq = service.nhap(xemTruoc);

        assertEquals(1, thuHoDao.soLanNhap);
        assertEquals(6, kq.soKhoan());
        assertEquals(0, new BigDecimal("3481000").compareTo(kq.tongTien()));
        assertEquals("thu-ho-mau.csv", thuHoDao.tenTepCuoi);
        assertEquals(QUAN_TRI, thuHoDao.nguoiDungCuoi);
    }

    @Test
    void ac115SuaSoTienKhoanThuHo_ChuaThuSuaDuocDaThuBiChan() {
        PhienDangNhap.batDau(QUAN_TRI);
        PhaiNop khoanThuHo = new PhaiNop(
                99, 10, 2, "A0601", "Nguyễn Thị Lan", 5,
                "Thu hộ tiền điện", CachTinhPhi.THU_HO,
                new BigDecimal("75.50"), new BigDecimal("452000"), 1,
                new BigDecimal("452000"), new BigDecimal("452000"),
                null, null, null, null);
        PhaiNopDaoGia phaiNopDao = new PhaiNopDaoGia(khoanThuHo);
        ChotCongNoService chotService = new ChotCongNoService(
                hoDao, null, null, dotThuDao, phaiNopDao);

        PhaiNop sauSua = chotService.suaSoTien(
                99, new BigDecimal("400000"), "Điều chỉnh chỉ số công tơ");
        assertEquals(0, new BigDecimal("400000").compareTo(sauSua.soTien()));
        assertEquals(0, new BigDecimal("452000").compareTo(sauSua.soTienGoc()));

        phaiNopDao.bienLaiDaThu = "PT-2026-00015";
        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> chotService.suaSoTien(
                        99, new BigDecimal("350000"), "Thử sửa sau khi thu"));
        assertTrue(loi.getMessage().contains("PT-2026-00015"));
    }

    private static HoGiaDinh ho(int id, String ma, String dienTich) {
        return new HoGiaDinh(id, ma, LoaiCanHo.CAN_HO, 6,
                new BigDecimal(dienTich), "Chủ hộ " + ma, null, 2,
                LocalDate.of(2024, 1, 1));
    }

    private static DongTepThuHo dongTheoSo(KetQuaXemTruoc kq, int soDong) {
        return kq.cacDong().stream()
                .filter(d -> d.soDong() == soDong)
                .findFirst()
                .orElseThrow();
    }

    private static void assertLoiChua(KetQuaXemTruoc kq, int soDong,
            String tuKhoa) {
        DongTepThuHo d = dongTheoSo(kq, soDong);
        assertFalse(d.hopLe(), "Dòng " + soDong + " phải báo lỗi");
        String gop = String.join("; ", d.loi());
        assertTrue(gop.contains(tuKhoa),
                "Dòng " + soDong + " thiếu \"" + tuKhoa + "\": " + gop);
    }

    private static class HoDaoGia implements HoGiaDinhDao {
        final List<HoGiaDinh> ds = new ArrayList<>();

        @Override
        public List<HoGiaDinh> layDanhSachDangO() {
            return List.copyOf(ds);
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
            return 0;
        }

        @Override
        public boolean suaHo(YeuCauSuaHo yeuCau, NguoiDung nguoiDung) {
            return false;
        }

        @Override
        public boolean doiNgayDenTruocNgaySinhChuHo(int hoId,
                LocalDate ngayMoi) {
            return false;
        }

        @Override
        public Optional<YearMonth> thangChotGanNhat(int hoId) {
            return Optional.empty();
        }

        @Override
        public List<HoGiaDinh> layDanhSachDaChuyenDi() {
            return List.of();
        }

        @Override
        public BigDecimal tongNoCuaHo(int hoId) {
            return BigDecimal.ZERO;
        }

        @Override
        public int chuyenDi(int hoId, NguoiDung nguoiDung) {
            return 0;
        }
    }

    private static class DotThuDaoGia implements DotThuDao {
        final Set<LocalDate> cacThang = new HashSet<>();

        @Override
        public Optional<DotThu> timTheoThang(LocalDate thang) {
            if (!cacThang.contains(thang)) {
                return Optional.empty();
            }
            return Optional.of(new DotThu(1, thang, 1, "Quản trị",
                    LocalDateTime.now()));
        }

        @Override
        public List<YearMonth> danhSachThangDaChot() {
            return cacThang.stream().map(YearMonth::from).toList();
        }
    }

    private static class ThuHoDaoGia implements ThuHoDao {
        final Map<YearMonth, Set<KhoaThuHo>> daCo = new HashMap<>();
        int soLanNhap;
        String tenTepCuoi;
        NguoiDung nguoiDungCuoi;
        RuntimeException loiKhiNhap;

        @Override
        public Set<KhoaThuHo> daNhap(YearMonth ky) {
            return daCo.getOrDefault(ky, Set.of());
        }

        @Override
        public List<KyThuHo> cacKyDaNhap() {
            return List.of();
        }

        @Override
        public KetQuaNhapThuHo nhap(List<KhoanThuHo> khoan, String tenTep,
                NguoiDung nguoiDung) {
            soLanNhap++;
            tenTepCuoi = tenTep;
            nguoiDungCuoi = nguoiDung;
            if (loiKhiNhap != null) {
                throw loiKhiNhap;
            }
            BigDecimal tong = khoan.stream()
                    .map(KhoanThuHo::soTien)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new KetQuaNhapThuHo(khoan.size(), tong);
        }
    }

    private static class PhaiNopDaoGia implements PhaiNopDao {
        PhaiNop banGhi;
        String bienLaiDaThu;

        PhaiNopDaoGia(PhaiNop banGhi) {
            this.banGhi = banGhi;
        }

        @Override
        public KetQuaGhi ghiChot(LocalDate thang, List<PhaiNop> canTao,
                NguoiDung nguoiChot, String doiTuongNhatKy,
                Function<KetQuaGhi, String> noiDungNhatKy) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<PhaiNop> danhSachTheoThang(LocalDate thang) {
            return List.of(banGhi);
        }

        @Override
        public Optional<PhaiNop> timTheoId(int id) {
            return banGhi.id() == id ? Optional.of(banGhi) : Optional.empty();
        }

        @Override
        public Optional<String> soBienLaiDaThu(int phaiNopId) {
            return Optional.ofNullable(bienLaiDaThu);
        }

        @Override
        public PhaiNop capNhatSoTien(int phaiNopId, BigDecimal soTienMoi,
                String ghiChu, NguoiDung nguoiSua, TaoNhatKySua taoNhatKy) {
            if (bienLaiDaThu != null) {
                throw new IllegalStateException(
                        "Khoản này đã thu ở phiếu " + bienLaiDaThu + " nên "
                        + "không thể sửa. Vui lòng hủy phiếu thu trước.");
            }
            banGhi = new PhaiNop(banGhi.id(), banGhi.dotThuId(), banGhi.hoId(),
                    banGhi.maCanHo(), banGhi.tenChuHo(), banGhi.khoanPhiId(),
                    banGhi.tenKhoanPhi(), banGhi.cachTinh(),
                    banGhi.dienTich(), banGhi.donGia(), banGhi.soLuong(),
                    banGhi.soTienGoc(), soTienMoi, nguoiSua.id(),
                    LocalDateTime.now(), ghiChu, null);
            return banGhi;
        }
    }

    @Test
    void tepSaiMaHoaBaoCachLuuLai(@TempDir Path thuMuc) throws Exception {
        PhienDangNhap.batDau(QUAN_TRI);
        Path tep = thuMuc.resolve("ansi.csv");
        Files.write(tep, ("ma_can_ho,loai_dich_vu,ky,so_tien\n"
                + "A0601,ĐIỆN,08/2026,5000\n").getBytes("windows-1258"));

        String cau = assertThrows(LoiNghiepVu.class,
                () -> service.xemTruoc(tep)).getMessage();

        assertTrue(cau.contains("“CSV UTF-8”"), cau);
    }
}
