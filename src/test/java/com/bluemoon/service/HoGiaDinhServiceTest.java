package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử đơn vị cho {@link HoGiaDinhService} (AC-001..AC-004).
 */
class HoGiaDinhServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);

    @BeforeEach
    void dangNhapQuanTriVien() {
        PhienDangNhap.batDau(QUAN_TRI);
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void themHoHopLeLuuDungDienTichVaHienTrongDanhSach() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        YeuCauThemHo yc = new YeuCauThemHo(
                "A-101",
                LoaiCanHo.CAN_HO,
                1,
                new BigDecimal("75.50"),
                "0912345678",
                LocalDate.of(2026, 11, 1),
                "Nguyễn Văn An",
                LocalDate.of(1990, 5, 10),
                "NAM",
                "001090012345");

        int id = service.themHoGiaDinh(yc);
        assertEquals(1, id);
        assertEquals(1, service.layDanhSachDangO().size());
        assertEquals(
                new BigDecimal("75.50"),
                service.layDanhSachDangO().get(0).dienTich());
    }

    @Test
    void thieuThongTinBatBuocBaoTruongConThieuVaKhongLuu() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        YeuCauThemHo yc = new YeuCauThemHo(
                " ",
                LoaiCanHo.CAN_HO,
                1,
                null,
                null,
                LocalDate.of(2026, 11, 1),
                "",
                LocalDate.of(1990, 5, 10),
                "NAM",
                "001090012345");

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class,
                () -> service.themHoGiaDinh(yc));
        assertTrue(loi.getMessage().contains("mã căn hộ"));
        assertTrue(loi.getMessage().contains("diện tích"));
        assertTrue(loi.getMessage().contains("tên chủ hộ"));
        assertTrue(dao.danhSach.isEmpty());
    }

    @Test
    void trungMaCanHoDangOBaoTrungVaKhongLuu() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        YeuCauThemHo yc = new YeuCauThemHo(
                "B-202",
                LoaiCanHo.CAN_HO,
                2,
                new BigDecimal("68.00"),
                null,
                LocalDate.of(2026, 11, 1),
                "Trần Thị Bình",
                LocalDate.of(1985, 8, 20),
                "NU",
                "001185000111");

        service.themHoGiaDinh(yc);

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class,
                () -> service.themHoGiaDinh(yc));
        assertTrue(loi.getMessage().contains("đã tồn tại"));
        assertEquals(1, dao.danhSach.size());
    }

    /** Mã căn hộ lưu chữ hoa nên "b-202" và "B-202" là một căn. */
    @Test
    void maCanHoChuThuongLuuChuHoaVaVanBaoTrung() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        service.themHoGiaDinh(yeuCauCanHo(" b-202a ", "001185000111"));
        assertEquals("B-202A", dao.danhSach.get(0).maCanHo());

        for (String ma : List.of("b-202a", "B-202a", "B-202A")) {
            IllegalArgumentException loi = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.themHoGiaDinh(
                            yeuCauCanHo(ma, "001185000222")));
            assertTrue(loi.getMessage().contains("đã tồn tại"), ma);
        }
        assertEquals(1, dao.danhSach.size());
    }

    private static YeuCauThemHo yeuCauCanHo(String ma, String cccd) {
        return new YeuCauThemHo(ma, LoaiCanHo.CAN_HO, 2,
                new BigDecimal("68.00"), null, LocalDate.of(2026, 11, 1),
                "Trần Thị Bình", LocalDate.of(1985, 8, 20), "NU", cccd);
    }

    @Test
    void thuQuyKhongDuocThemHo() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.themHoGiaDinh(taoYeuCauHopLe()));
        assertTrue(dao.danhSach.isEmpty());
    }

    @Test
    void chuaDangNhapKhongDuocThemHo() {
        PhienDangNhap.ketThuc();
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.themHoGiaDinh(taoYeuCauHopLe()));
        assertTrue(dao.danhSach.isEmpty());
    }

    private static YeuCauThemHo chuHoTamTru(String noiThuongTru,
            LocalDate tu, LocalDate den) {
        return new YeuCauThemHo(
                "T-501", LoaiCanHo.CAN_HO, 5,
                new BigDecimal("60.00"), null,
                LocalDate.of(2026, 11, 1), "Trần Thị Thuê",
                LocalDate.of(1995, 3, 3), "NU", "001195012345",
                LoaiCuTru.TAM_TRU, noiThuongTru, tu, den);
    }

    private static void baoLoi(YeuCauThemHo yc, String cauBao) {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        Exception loi = assertThrows(IllegalArgumentException.class,
                () -> new HoGiaDinhService(dao).themHoGiaDinh(yc));
        assertEquals(cauBao, loi.getMessage());
        assertTrue(dao.danhSach.isEmpty());
    }

    private static YeuCauThemHo hoCoChuHo(String maCanHo, String ten,
            LocalDate ngaySinh) {
        return new YeuCauThemHo(maCanHo, LoaiCanHo.CAN_HO, 5,
                new BigDecimal("60.00"), null, LocalDate.of(2026, 11, 1),
                ten, ngaySinh, "NU", "001195012345");
    }

    /** Màn Nhân khẩu đã chặn, form thêm hộ phải chặn như vậy. */
    @Test
    void chuHoSinhSauHomNay_BaoLoi() {
        baoLoi(hoCoChuHo("T-501", "Trần Thị Thuê",
                LocalDate.now().plusDays(1)),
                "Ngày sinh chủ hộ không được sau ngày hôm nay.");
    }

    /** Dài quá cột CSDL thì nói đúng ô sai, không báo lỗi MySQL. */
    @Test
    void chuDaiQuaCotCsdl_BaoDungOSai() {
        LocalDate sinh = LocalDate.of(1995, 3, 3);
        baoLoi(hoCoChuHo("T".repeat(21), "Trần Thị Thuê", sinh),
                "Mã căn hộ tối đa 20 ký tự.");
        baoLoi(hoCoChuHo("T-501", "T".repeat(101), sinh),
                "Tên chủ hộ tối đa 100 ký tự.");
        baoLoi(chuHoTamTru("N".repeat(201), LocalDate.of(2026, 11, 1),
                LocalDate.of(2027, 4, 30)),
                "Nơi thường trú tối đa 200 ký tự.");
    }

    @Test
    void chuHoTamTruThieuNoiThuongTru_BaoLoi() {
        baoLoi(chuHoTamTru(" ", LocalDate.of(2026, 11, 1),
                LocalDate.of(2027, 4, 30)),
                "Vui lòng nhập nơi thường trú của chủ hộ tạm trú.");
    }

    @Test
    void chuHoTamTruThieuThoiHan_BaoLoi() {
        baoLoi(chuHoTamTru("Nam Định", LocalDate.of(2026, 11, 1), null),
                "Vui lòng nhập thời hạn tạm trú của chủ hộ tạm trú.");
    }

    @Test
    void chuHoTamTruDenTruocTu_BaoLoi() {
        baoLoi(chuHoTamTru("Nam Định", LocalDate.of(2027, 4, 30),
                LocalDate.of(2026, 11, 1)),
                "Ngày kết thúc tạm trú không được trước ngày bắt đầu.");
    }

    @Test
    void chuHoTamTruHopLe_LuuNoiThuongTruVaDotDau() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        new HoGiaDinhService(dao).themHoGiaDinh(chuHoTamTru(
                "  Nam Định ", LocalDate.of(2026, 11, 1),
                LocalDate.of(2027, 4, 30)));
        assertEquals(LoaiCuTru.TAM_TRU, dao.daLuu.loaiCuTruChuHo());
        assertEquals("Nam Định", dao.daLuu.noiThuongTruChuHo());
        assertEquals(LocalDate.of(2026, 11, 1), dao.daLuu.tamTruTu());
        assertEquals(LocalDate.of(2027, 4, 30), dao.daLuu.tamTruDen());
    }

    @Test
    void chuHoThuongTru_BoThongTinTamTru() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        YeuCauThemHo mau = chuHoTamTru("Nam Định",
                LocalDate.of(2026, 11, 1), LocalDate.of(2027, 4, 30));
        new HoGiaDinhService(dao).themHoGiaDinh(new YeuCauThemHo(
                mau.maCanHo(), mau.loaiCanHo(), mau.tang(), mau.dienTich(),
                null, mau.ngayChuyenDen(), mau.tenChuHo(),
                mau.ngaySinhChuHo(), mau.gioiTinhChuHo(), mau.cccdChuHo(),
                LoaiCuTru.THUONG_TRU, "Nam Định", mau.tamTruTu(),
                mau.tamTruDen()));
        assertEquals(LoaiCuTru.THUONG_TRU, dao.daLuu.loaiCuTruChuHo());
        assertNull(dao.daLuu.noiThuongTruChuHo());
        assertNull(dao.daLuu.tamTruTu());
        assertNull(dao.daLuu.tamTruDen());
    }

    private YeuCauThemHo taoYeuCauHopLe() {
        return new YeuCauThemHo(
                "Z-999", LoaiCanHo.CAN_HO, 9,
                new BigDecimal("80.00"), null,
                LocalDate.of(2026, 11, 1), "Nguyễn Văn Test",
                LocalDate.of(1990, 5, 10), "NAM", "001090012346");
    }

    private static final class HoGiaDinhDaoGia implements HoGiaDinhDao {

        private final List<HoGiaDinh> danhSach = new ArrayList<>();
        private final List<String> dsCccd = new ArrayList<>();
        private YeuCauThemHo daLuu;
        private final List<HoGiaDinh> daChuyenDi = new ArrayList<>();
        private int hoChuyenDi;
        private YeuCauSuaHo daSua;
        private YearMonth thangChot;
        private boolean coThayDoi = true;
        private LocalDate ngayBiChan;
        private NguoiDung nguoiChuyenDi;

        @Override
        public List<HoGiaDinh> layDanhSachDangO() {
            return List.copyOf(danhSach);
        }

        @Override
        public boolean tonTaiMaCanHoDangO(String maCanHo) {
            return danhSach.stream()
                    .anyMatch(h -> h.maCanHo().equals(maCanHo));
        }

        @Override
        public boolean tonTaiCccdDangO(String soCccd) {
            return dsCccd.contains(soCccd);
        }

        @Override
        public int themHoGiaDinh(YeuCauThemHo yc, NguoiDung nguoiDung) {
            daLuu = yc;
            int id = danhSach.size() + 1;
            danhSach.add(new HoGiaDinh(
                    id,
                    yc.maCanHo(),
                    yc.loaiCanHo(),
                    yc.tang(),
                    yc.dienTich(),
                    yc.tenChuHo(),
                    yc.soDienThoai(),
                    1,
                    yc.ngayChuyenDen()));
            if (yc.cccdChuHo() != null) {
                dsCccd.add(yc.cccdChuHo());
            }
            return id;
        }

        @Override
        public List<HoGiaDinh> layDanhSachDaChuyenDi() {
            return List.copyOf(daChuyenDi);
        }

        @Override
        public boolean suaHo(YeuCauSuaHo yc, NguoiDung nguoiDung) {
            daSua = yc;
            return coThayDoi;
        }

        @Override
        public boolean doiNgayDenTruocNgaySinhChuHo(int hoId,
                LocalDate ngayMoi) {
            return ngayBiChan != null && ngayBiChan.equals(ngayMoi);
        }

        @Override
        public Optional<YearMonth> thangChotGanNhat(int hoId) {
            return Optional.ofNullable(thangChot);
        }

        @Override
        public BigDecimal tongNoCuaHo(int hoId) {
            return new BigDecimal("150000");
        }

        @Override
        public int chuyenDi(int hoId, NguoiDung nguoiDung) {
            hoChuyenDi = hoId;
            nguoiChuyenDi = nguoiDung;
            return 3;
        }
    }

    private static HoGiaDinh ho(int id, String ma, String chuHo) {
        return new HoGiaDinh(id, ma, LoaiCanHo.CAN_HO, 1,
                new BigDecimal("50.00"), chuHo, null, 1, LocalDate.now());
    }

    // US-028: sửa thông tin hộ

    private static YeuCauSuaHo sua(Integer tang, String dienTich,
            String dienThoai) {
        return new YeuCauSuaHo(7, LoaiCanHo.CAN_HO, tang,
                dienTich == null ? null : new BigDecimal(dienTich),
                dienThoai, LocalDate.of(2026, 11, 1));
    }

    private static String loiKhiSua(YeuCauSuaHo yc) {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        String loi = assertThrows(IllegalArgumentException.class,
                () -> new HoGiaDinhService(dao).suaHoGiaDinh(yc))
                .getMessage();
        assertNull(dao.daSua);
        return loi;
    }

    @Test
    void ac080_suaHoChuanHoaRoiGoiDao() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        assertTrue(service.suaHoGiaDinh(sua(1, "80.5", " 0912345678 ")));
        assertEquals("0912345678", dao.daSua.soDienThoai());
        assertTrue(service.suaHoGiaDinh(sua(30, "9999.99", "  ")));
        assertNull(dao.daSua.soDienThoai());

        dao.coThayDoi = false;
        assertFalse(service.suaHoGiaDinh(sua(30, "80.5", null)));
    }

    @Test
    void ac081_suaHoSaiDuLieuThiBaoDungTruongVaKhongLuu() {
        assertEquals("Vui lòng nhập đầy đủ: loại căn hộ, tầng, diện tích, "
                + "ngày chuyển đến.", loiKhiSua(new YeuCauSuaHo(
                        7, null, null, null, null, null)));
        assertTrue(loiKhiSua(sua(0, "80", null)).startsWith("Tầng"));
        assertTrue(loiKhiSua(sua(31, "80", null)).startsWith("Tầng"));
        assertTrue(loiKhiSua(sua(5, "0", null)).startsWith("Diện tích"));
        assertTrue(loiKhiSua(sua(5, "-5", null)).startsWith("Diện tích"));
        assertTrue(loiKhiSua(sua(5, "10000", null)).contains("9.999,99"));
        assertTrue(loiKhiSua(sua(5, "80.555", null)).contains("hai chữ số"));
        assertTrue(loiKhiSua(sua(5, "80", "0912345678901234"))
                .startsWith("Số điện thoại"));
    }

    /** DAO chỉ báo chặn khi ngày đổi; câu báo gắn đúng ô như lúc thêm. */
    @Test
    void suaNgayDenTruocNgaySinhChuHoBaoDungO() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);
        dao.ngayBiChan = LocalDate.of(1980, 1, 1);
        YeuCauSuaHo sai = new YeuCauSuaHo(7, LoaiCanHo.CAN_HO, 5,
                new BigDecimal("80"), null, dao.ngayBiChan);

        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.suaHoGiaDinh(sai));
        assertEquals("Ngày chuyển đến không được trước ngày sinh của "
                + "chủ hộ.", loi.loiCua(HoGiaDinhService.O.NGAY_CHUYEN_DEN));
        assertThrows(LoiNhapLieu.class, () -> service.thangChotCanNhac(
                ho(7, "A0101", "A"), sai, java.util.Map.of()));
        assertNull(dao.daSua);
        assertTrue(service.suaHoGiaDinh(sua(5, "80", null)));
    }

    /** Cùng quy tắc số điện thoại với màn Tài khoản, khi thêm và khi sửa. */
    @Test
    void soDienThoaiCuaHoKiemNhuTaiKhoan() {
        String cau = "Số điện thoại gồm 10 chữ số, bắt đầu bằng số 0, "
                + "ví dụ 0912345678. Không có thì để trống.";
        for (String sai : new String[] {"abc", "091234567", "1912345678",
            "09123456789"}) {
            assertEquals(cau, loiKhiSua(sua(5, "80", sai)), sai);
            baoLoi(hoCoDienThoai(sai), cau);
        }

        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);
        assertTrue(service.suaHoGiaDinh(sua(5, "80", "0912.345 678")));
        assertEquals("0912345678", dao.daSua.soDienThoai());
        service.themHoGiaDinh(hoCoDienThoai("0912-345-678"));
        assertEquals("0912345678", dao.danhSach.get(0).soDienThoai());
    }

    private static YeuCauThemHo hoCoDienThoai(String dienThoai) {
        return new YeuCauThemHo("T-501", LoaiCanHo.CAN_HO, 5,
                new BigDecimal("60.00"), dienThoai,
                LocalDate.of(2026, 11, 1), "Trần Thị Thuê",
                LocalDate.of(1995, 3, 3), "NU", "001195012345");
    }

    @Test
    void ac082_chiNhacKhiDoiDienTichCuaHoDaChot() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);
        HoGiaDinh cu = ho(7, "A-101", "Nguyễn Văn A"); // 50,00 m²

        assertTrue(service.thangChotCanNhac(cu, sua(1, "60", null), Map.of())
                .isEmpty());
        dao.thangChot = YearMonth.of(2026, 11);
        assertEquals(Optional.of(YearMonth.of(2026, 11)),
                service.thangChotCanNhac(cu, sua(1, "60", null), Map.of()));
        assertTrue(service.thangChotCanNhac(cu, sua(9, "50.0", null),
                Map.of()).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> service.thangChotCanNhac(cu, sua(1, "0", null),
                        Map.of()));
    }

    @Test
    void khongDuQuyenThiKhongSuaDuocHo() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.suaHoGiaDinh(sua(1, "80", null)));
        PhienDangNhap.ketThuc();
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.suaHoGiaDinh(sua(1, "80", null)));
        assertNull(dao.daSua);
    }

    @Test
    void chuyenDiHoGoiDaoVoiNguoiDangNhap() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        assertEquals(3, service.chuyenDi(7));
        assertEquals(7, dao.hoChuyenDi);
        assertEquals(QUAN_TRI, dao.nguoiChuyenDi);
        assertEquals(0, new BigDecimal("150000")
                .compareTo(service.tongNoCuaHo(7)));
    }

    @Test
    void chuyenDiHoChuaChonHoBiTuChoi() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        assertThrows(IllegalArgumentException.class,
                () -> service.chuyenDi(0));
        assertEquals(0, dao.hoChuyenDi);
    }

    @Test
    void thuQuyKhongDuocChuyenDiHoHayXemNo() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);

        assertThrows(LoiKhongCoQuyen.class, () -> service.chuyenDi(7));
        assertThrows(LoiKhongCoQuyen.class, () -> service.tongNoCuaHo(7));
        assertThrows(LoiKhongCoQuyen.class, service::maHoDaChuyenDi);
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.timKiem("", true));
        assertEquals(0, dao.hoChuyenDi);
    }

    @Test
    void chuaDangNhapKhongDuocChuyenDiHo() {
        PhienDangNhap.ketThuc();
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();

        assertThrows(LoiKhongCoQuyen.class,
                () -> new HoGiaDinhService(dao).chuyenDi(7));
        assertEquals(0, dao.hoChuyenDi);
    }

    @Test
    void timKiemCoTheGomHoDaChuyenDi() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        dao.danhSach.add(ho(1, "A-101", "Nguyễn Văn A"));
        dao.daChuyenDi.add(ho(2, "A-102", "Trần Thị B"));
        dao.daChuyenDi.add(ho(3, "B-201", "Lê Văn C"));
        HoGiaDinhService service = new HoGiaDinhService(dao);

        assertEquals(1, service.timKiem("", false).size());
        assertEquals(List.of(1, 2, 3), service.timKiem("", true).stream()
                .map(HoGiaDinh::id).toList());
        assertEquals(List.of(1, 2), service.timKiem("a-10", true).stream()
                .map(HoGiaDinh::id).toList());
        assertEquals(java.util.Set.of(2, 3), service.maHoDaChuyenDi());
    }

    @Test
    void thuQuyKhongDuocXemDanhSachHo() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        HoGiaDinhService service =
                new HoGiaDinhService(new HoGiaDinhDaoGia());

        assertThrows(LoiKhongCoQuyen.class, service::layDanhSachDangO);
        assertThrows(LoiKhongCoQuyen.class, () -> service.timKiem("A"));
    }

    @Test
    void chuaDangNhapKhongDuocXemDanhSachHo() {
        PhienDangNhap.ketThuc();
        HoGiaDinhService service =
                new HoGiaDinhService(new HoGiaDinhDaoGia());

        assertThrows(LoiKhongCoQuyen.class, () -> service.timKiem(""));
    }

    @Test
    void ngayChuyenDenSauHomNayBiTuChoiCaKhiThemVaSua() {
        LocalDate mai = LocalDate.now().plusDays(1);
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        HoGiaDinhService service = new HoGiaDinhService(dao);
        YeuCauThemHo them = new YeuCauThemHo("A0901", LoaiCanHo.CAN_HO, 9,
                new BigDecimal("60.00"), null, mai, "Trần Thị Bình",
                LocalDate.of(1985, 8, 20), "NU", "001195012345");
        YeuCauSuaHo sua = new YeuCauSuaHo(7, LoaiCanHo.CAN_HO, 9,
                new BigDecimal("60.00"), null, mai);

        for (org.junit.jupiter.api.function.Executable viec
                : new org.junit.jupiter.api.function.Executable[] {
                    () -> service.themHoGiaDinh(them),
                    () -> service.suaHoGiaDinh(sua)}) {
            LoiNhapLieu loi = assertThrows(LoiNhapLieu.class, viec);
            assertEquals("Ngày chuyển đến không được sau ngày hôm nay.",
                    loi.loiCua(HoGiaDinhService.O.NGAY_CHUYEN_DEN));
        }
        assertTrue(dao.danhSach.isEmpty());
        assertNull(dao.daSua);

        assertTrue(service.suaHoGiaDinh(new YeuCauSuaHo(7,
                LoaiCanHo.CAN_HO, 9, new BigDecimal("60.00"), null,
                LocalDate.now())));
    }

    @Test
    void moiOSaiCoCauBaoRieng() {
        HoGiaDinhService service =
                new HoGiaDinhService(new HoGiaDinhDaoGia());
        LoiNhapLieu thieu = assertThrows(LoiNhapLieu.class,
                () -> service.suaHoGiaDinh(new YeuCauSuaHo(
                        7, LoaiCanHo.CAN_HO, null, null, null,
                        LocalDate.of(2026, 1, 1))));
        assertEquals("Vui lòng nhập tầng.",
                thieu.loiCua(HoGiaDinhService.O.TANG));
        assertEquals("Vui lòng nhập diện tích.",
                thieu.loiCua(HoGiaDinhService.O.DIEN_TICH));
        assertNull(thieu.loiCua(HoGiaDinhService.O.LOAI_CAN_HO));

        LoiNhapLieu sai = assertThrows(LoiNhapLieu.class,
                () -> service.suaHoGiaDinh(sua(31, "0", "12")));
        assertEquals("Tầng phải nằm trong khoảng từ 1 đến 30.",
                sai.loiCua(HoGiaDinhService.O.TANG));
        assertEquals("Diện tích căn hộ phải lớn hơn 0.",
                sai.loiCua(HoGiaDinhService.O.DIEN_TICH));
        assertEquals(TaiKhoanService.LOI_SO_DIEN_THOAI,
                sai.loiCua(HoGiaDinhService.O.SO_DIEN_THOAI));
    }

    private static String loiThem(YeuCauThemHo yc, HoGiaDinhService.O o) {
        return assertThrows(LoiNhapLieu.class, () -> new HoGiaDinhService(
                new HoGiaDinhDaoGia()).themHoGiaDinh(yc)).loiCua(o);
    }

    @Test
    void maCanHoPhaiCoChuVaSoVaChiCoDauChamGachNgang() {
        LocalDate sinh = LocalDate.of(1995, 3, 3);
        for (String ma : List.of("ABC", "101", "Z 01", "A01/2", "=A1")) {
            assertEquals("Mã căn hộ phải có cả chữ và số, ngoài ra chỉ được "
                    + "có dấu chấm, gạch ngang, ví dụ A0601.",
                    loiThem(hoCoChuHo(ma, "Trần Thị Thuê", sinh),
                            HoGiaDinhService.O.MA_CAN_HO), ma);
        }
        HoGiaDinhService service =
                new HoGiaDinhService(new HoGiaDinhDaoGia());
        int cccd = 100;
        for (String ma : List.of("A0601", "K01", "PH01", "A-101", "B-202a",
                "P1001", "A.12-03", "Đ101")) {
            service.themHoGiaDinh(yeuCauCanHo(ma, "001185000" + cccd++));
        }
    }

    @Test
    void chuyenDenHoacTamTruTruocNgaySinhChuHoBiTuChoi() {
        assertEquals("Ngày chuyển đến không được trước ngày sinh của chủ "
                + "hộ.", loiThem(hoCoChuHo("T-501", "Trần Thị Thuê",
                        LocalDate.of(2026, 11, 2)),
                        HoGiaDinhService.O.NGAY_CHUYEN_DEN));
        assertEquals("Ngày bắt đầu không được trước ngày sinh của người "
                + "này.", loiThem(chuHoTamTru("Nam Định",
                        LocalDate.of(1995, 3, 2), LocalDate.of(2027, 1, 1)),
                        HoGiaDinhService.O.TAM_TRU_TU));
    }

    @Test
    void oThieuOSaiVaOKhongDocDuocBaoTrongMotLan() {
        HoGiaDinhService service =
                new HoGiaDinhService(new HoGiaDinhDaoGia());
        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.kiemTraThem(new YeuCauThemHo("ABC", null,
                        null, null, "12", LocalDate.of(2026, 11, 1), " ",
                        LocalDate.now().plusDays(1), "NU", "1"),
                        Map.of(HoGiaDinhService.O.TANG, "Tầng sai.")));
        assertEquals("Tầng sai.", loi.loiCua(HoGiaDinhService.O.TANG));
        assertEquals("Vui lòng nhập diện tích.",
                loi.loiCua(HoGiaDinhService.O.DIEN_TICH));
        for (HoGiaDinhService.O o : List.of(HoGiaDinhService.O.MA_CAN_HO,
                HoGiaDinhService.O.LOAI_CAN_HO,
                HoGiaDinhService.O.SO_DIEN_THOAI,
                HoGiaDinhService.O.TEN_CHU_HO, HoGiaDinhService.O.NGAY_SINH,
                HoGiaDinhService.O.CCCD)) {
            assertTrue(loi.loiCua(o) != null, o.name());
        }

        LoiNhapLieu sua = assertThrows(LoiNhapLieu.class,
                () -> service.suaHoGiaDinh(new YeuCauSuaHo(7, null, 31,
                        null, "12", LocalDate.of(2026, 1, 1))));
        assertTrue(sua.loiCua(HoGiaDinhService.O.LOAI_CAN_HO) != null);
        assertTrue(sua.loiCua(HoGiaDinhService.O.TANG) != null);
        assertTrue(sua.loiCua(HoGiaDinhService.O.DIEN_TICH) != null);
        assertTrue(sua.loiCua(HoGiaDinhService.O.SO_DIEN_THOAI) != null);
    }

    @Test
    void dieuLaThiHoiLaiChuKhongChan() {
        HoGiaDinhService service =
                new HoGiaDinhService(new HoGiaDinhDaoGia());
        assertEquals(List.of(), service.kiemTraThem(taoYeuCauHopLe(),
                Map.of()));
        LocalDate sinh = LocalDate.now().minusYears(10);
        YeuCauThemHo tre = new YeuCauThemHo("T-501", LoaiCanHo.CAN_HO, 5,
                new BigDecimal("60.00"), null, LocalDate.now(), "Bé An",
                sinh, "NU", null, LoaiCuTru.TAM_TRU, "Nam Định",
                LocalDate.now(), LocalDate.now().plusYears(6));
        assertEquals(2, service.kiemTraThem(tre, Map.of()).size());
        assertEquals(1, service.themHoGiaDinh(tre));
    }

    @Test
    void tenChuHoLuuDangUnicodeDungSan() {
        HoGiaDinhDaoGia dao = new HoGiaDinhDaoGia();
        new HoGiaDinhService(dao).themHoGiaDinh(hoCoChuHo("T-501",
                "Tra\u0302\u0300n Thi\u0323 Thue\u0302",
                LocalDate.of(1995, 3, 3)));
        assertEquals("Trần Thị Thuê", dao.daLuu.tenChuHo());
    }
}
