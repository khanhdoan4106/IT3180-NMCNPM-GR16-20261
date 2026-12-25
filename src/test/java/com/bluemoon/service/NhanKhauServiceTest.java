package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.NhanKhauDao;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.LyLichBoSung;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.CuDan;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NhanKhauServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);
    private static final LocalDate TU = LocalDate.of(2026, 11, 1);
    private static final LocalDate DEN = LocalDate.of(2027, 4, 30);

    private YeuCauThemNhanKhau daLuu;
    private YeuCauDoiChuHo daDoiChuHo;
    private YeuCauThemNhanKhau daSua;
    // Tạo DAO giả để test logic của Service

    private final NhanKhauDao daoGia = new NhanKhauDao() {
        @Override
        public List<NhanKhau> layDanhSachTheoHo(int hoId) {
            return List.of();
        }

        @Override
        public List<CuDan> layTatCa(LocalDate homNay) {
            return List.of();
        }

        @Override
        public boolean tonTaiCccdDangO(String soCccd) {
            return "012345678901".equals(soCccd);
        }

        @Override
        public int themNhanKhau(YeuCauThemNhanKhau yc, NguoiDung nguoiDung) {
            daLuu = yc;
            return 1;
        }
        @Override
        public Optional<YeuCauThemNhanKhau> layThongTin(int nhanKhauId) {
            return Optional.empty();
        }

        @Override
        public boolean cccdCuaNguoiKhac(String soCccd, int nhanKhauId) {
            return "012345678901".equals(soCccd);
        }

        @Override
        public boolean suaNhanKhau(int nhanKhauId, YeuCauThemNhanKhau yc,
                NguoiDung nguoiDung) {
            daSua = yc;
            return true;
        }

        @Override
        public void doiChuHo(YeuCauDoiChuHo yc, NguoiDung nguoiDung) {
            daDoiChuHo = yc;
        }

        @Override
        public List<NhanKhau> layDanhSachDaChuyenDiTheoHo(int hoId) {
            return List.of();
        }

        @Override
        public void chuyenDi(int nhanKhauId, NguoiDung nguoiDung) {
            nkChuyenDi = nhanKhauId;
        }
    };
    private int nkChuyenDi;

    @Test
    void chuyenDiNhanKhauGoiDao() {
        service.chuyenDi(5);
        assertEquals(5, nkChuyenDi);
    }

    @Test
    void chuyenDiNhanKhauChuaChonBiTuChoi() {
        assertThrows(IllegalArgumentException.class,
                () -> service.chuyenDi(0));
        assertEquals(0, nkChuyenDi);
    }

    @Test
    void thuQuyKhongDuocChuyenDiNhanKhau() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class, () -> service.chuyenDi(5));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layDanhSachDaChuyenDiTheoHo(1));
        assertEquals(0, nkChuyenDi);
    }

    private final NhanKhauService service = new NhanKhauService(daoGia);

    @BeforeEach
    void dangNhapQuanTriVien() {
        PhienDangNhap.batDau(QUAN_TRI);
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    private static YeuCauThemNhanKhau tamTru(String noiThuongTru,
            LocalDate tu, LocalDate den) {
        return new YeuCauThemNhanKhau(1, "Nguyễn D",
                LocalDate.now().minusYears(5), "NAM", "KHAC", "", null, null,
                null, LoaiCuTru.TAM_TRU, noiThuongTru, tu, den);
    }

    private void baoLoi(YeuCauThemNhanKhau yc, String cauBao) {
        Exception loi = assertThrows(IllegalArgumentException.class,
                () -> service.themNhanKhau(yc));
        assertEquals(cauBao, loi.getMessage());
        assertNull(daLuu);
    }

    @Test
    void themNhanKhau_Du14TuoiKhongCoCccd_BaoLoi() {
        YeuCauThemNhanKhau yc = new YeuCauThemNhanKhau(1, "Nguyễn B",
                LocalDate.now().minusYears(15), "NAM", "CON",
                "", null, null, null);

        Exception loi = assertThrows(IllegalArgumentException.class,
                () -> service.themNhanKhau(yc));
        assertEquals("Vui lòng nhập số CCCD: người này đã đủ 14 tuổi.",
                loi.getMessage());
    }

    @Test
    void themNhanKhau_TrungCccd_BaoLoi() {
        YeuCauThemNhanKhau yc = new YeuCauThemNhanKhau(1, "Nguyễn C",
                LocalDate.now().minusYears(20), "NAM", "CON",
                "012345678901", null, null, null);

        Exception loi = assertThrows(IllegalArgumentException.class,
                () -> service.themNhanKhau(yc));
        assertEquals("Số CCCD 012345678901 đã thuộc về một người đang ở.",
                loi.getMessage());
    }

    @Test
    void thuQuyKhongDuocThemNhanKhau() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        YeuCauThemNhanKhau yc = taoYeuCauHopLe();

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.themNhanKhau(yc));
    }

    @Test
    void chuaDangNhapKhongDuocThemNhanKhau() {
        PhienDangNhap.ketThuc();

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.themNhanKhau(taoYeuCauHopLe()));
    }

    @Test
    void quanHeBoMe_LuuDungMa() {
        service.themNhanKhau(new YeuCauThemNhanKhau(1, "Nguyễn E",
                LocalDate.now().minusYears(5), "NU", "BO_ME", "", null, null,
                null));
        assertEquals("BO_ME", daLuu.quanHe());
    }

    // US-029: sửa thông tin nhân khẩu

    private static YeuCauThemNhanKhau sua(String hoTen, String cccd,
            LyLichBoSung lyLich) {
        return new YeuCauThemNhanKhau(1, hoTen,
                LocalDate.now().minusYears(20), "NAM", "CON", cccd, null,
                null, null, LoaiCuTru.THUONG_TRU, null, null, null, lyLich);
    }

    private static LyLichBoSung capCccd(LocalDate ngayCap, String noiCap) {
        return new LyLichBoSung(null, null, null, null, ngayCap, noiCap,
                null);
    }

    private String loiKhiSua(YeuCauThemNhanKhau yc) {
        String loi = assertThrows(IllegalArgumentException.class,
                () -> service.suaNhanKhau(5, yc)).getMessage();
        assertNull(daSua);
        return loi;
    }

    @Test
    void ac084_suaChuanHoaLyLichRoiGoiDao() {
        service.suaNhanKhau(5, sua("  Nguyễn Văn A ", "012345678902",
                new LyLichBoSung("  Tí ", "", null, "Nhà máy",
                        LocalDate.now().minusYears(1), "Cục CS", "  ")));

        assertEquals("Nguyễn Văn A", daSua.hoTen());
        assertEquals("Tí", daSua.lyLich().biDanh());
        assertNull(daSua.lyLich().noiSinh());
        assertNull(daSua.lyLich().ghiChu());
    }

    @Test
    void ac085_thieuSaiHoacTrungThiBaoVaKhongLuu() {
        assertEquals("Vui lòng nhập đầy đủ: họ và tên.",
                loiKhiSua(sua(" ", "012345678902", LyLichBoSung.TRONG)));
        assertEquals("Số CCCD phải gồm đúng 12 chữ số.",
                loiKhiSua(sua("A", "123", LyLichBoSung.TRONG)));
        assertEquals("Số CCCD 012345678901 đã thuộc về một người đang ở.",
                loiKhiSua(sua("A", "012345678901", LyLichBoSung.TRONG)));
        assertEquals("Họ và tên tối đa 100 ký tự.", loiKhiSua(sua(
                "a".repeat(101), "012345678902", LyLichBoSung.TRONG)));
        assertEquals("Ngày cấp CCCD phải từ ngày sinh đến ngày hôm nay.",
                loiKhiSua(sua("A", "012345678902",
                        capCccd(LocalDate.now().plusDays(1), null))));
    }

    @Test
    void chuaCoCccdThiKhongNhanNgayCapNoiCap() {
        YeuCauThemNhanKhau yc = new YeuCauThemNhanKhau(1, "Bé",
                LocalDate.now().minusYears(5), "NU", "CON", "", null, null,
                null, LoaiCuTru.THUONG_TRU, null, null, null,
                capCccd(null, "Cục CS"));

        assertEquals("Chưa có số CCCD thì để trống ngày cấp và nơi cấp "
                + "CCCD.", loiKhiSua(yc));
    }

    @Test
    void khongDuQuyenThiKhongXemKhongSuaDuoc() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class, () -> service.layThongTin(5));
        assertThrows(LoiKhongCoQuyen.class, () -> service.suaNhanKhau(
                5, sua("A", "012345678902", LyLichBoSung.TRONG)));
        PhienDangNhap.ketThuc();
        assertThrows(LoiKhongCoQuyen.class, () -> service.layThongTin(5));
        assertNull(daSua);
    }

    @Test
    void themChuHoThuHai_BaoLoi() {
        baoLoi(new YeuCauThemNhanKhau(1, "Nguyễn K",
                LocalDate.now().minusYears(5), "NAM", "CHU_HO", "", null,
                null, null), "Mỗi hộ chỉ có một chủ hộ.");
    }

    @Test
    void quanHeKhongHopLe_BaoLoi() {
        baoLoi(new YeuCauThemNhanKhau(1, "Nguyễn E",
                LocalDate.now().minusYears(5), "NU", "ONG_BA", "", null,
                null, null), "Quan hệ không hợp lệ.");
    }

    @Test
    void nhanQuanHe_HienChu() {
        assertEquals("Chủ hộ", QuanHe.tuMa("CHU_HO").getNhan());
        assertEquals("Vợ/Chồng", QuanHe.tuMa("VO_CHONG").getNhan());
        assertEquals("Con", QuanHe.tuMa("CON").getNhan());
        assertEquals("Bố/Mẹ", QuanHe.tuMa("BO_ME").getNhan());
        assertEquals("Khác", QuanHe.tuMa("KHAC").getNhan());
    }

    @Test
    void ngaySinhTuongLai_BaoLoi() {
        baoLoi(new YeuCauThemNhanKhau(1, "Nguyễn F",
                LocalDate.now().plusDays(1), "NAM", "CON", "", null, null,
                null), "Ngày sinh không được sau ngày hôm nay.");
    }

    @Test
    void ngaySinhHomNay_DuocLuu() {
        LocalDate homNay = LocalDate.now();
        service.themNhanKhau(new YeuCauThemNhanKhau(1, "Nguyễn F", homNay,
                "NAM", "CON", "", null, null, null));
        assertEquals(homNay, daLuu.ngaySinh());
    }

    @Test
    void thieuLoaiCuTru_BaoLoi() {
        baoLoi(new YeuCauThemNhanKhau(1, "Nguyễn G",
                LocalDate.now().minusYears(5), "NAM", "CON", "", null, null,
                null, null, null, null, null),
                "Vui lòng nhập đầy đủ: loại cư trú.");
    }

    @Test
    void tamTruThieuNoiThuongTru_BaoLoi() {
        baoLoi(tamTru("   ", TU, DEN),
                "Vui lòng nhập nơi thường trú của người tạm trú.");
    }

    @Test
    void tamTruThieuThoiHan_BaoLoi() {
        baoLoi(tamTru("Nam Định", TU, null),
                "Vui lòng nhập thời hạn tạm trú của người tạm trú.");
    }

    @Test
    void tamTruDenTruocTu_BaoLoi() {
        baoLoi(tamTru("Nam Định", DEN, TU),
                "Ngày kết thúc tạm trú không được trước ngày bắt đầu.");
    }

    @Test
    void tamTruHopLe_LuuNoiThuongTruVaThoiHan() {
        service.themNhanKhau(tamTru("  Nam Định ", TU, DEN));
        assertEquals(LoaiCuTru.TAM_TRU, daLuu.loaiCuTru());
        assertEquals("Nam Định", daLuu.noiThuongTru());
        assertEquals(TU, daLuu.tamTruTu());
        assertEquals(DEN, daLuu.tamTruDen());
    }

    @Test
    void thuongTru_BoNoiThuongTruVaThoiHan() {
        service.themNhanKhau(new YeuCauThemNhanKhau(1, "Nguyễn H",
                LocalDate.now().minusYears(5), "NAM", "CON", "", null, null,
                null, LoaiCuTru.THUONG_TRU, "Nam Định", TU, DEN));
        assertNull(daLuu.noiThuongTru());
        assertNull(daLuu.tamTruTu());
        assertNull(daLuu.tamTruDen());
    }

    private YeuCauThemNhanKhau taoYeuCauHopLe() {
        return new YeuCauThemNhanKhau(1, "Nguyễn D",
                LocalDate.now().minusYears(20), "NAM", "CON",
                "123456789012", null, null, null);
    }

    @Test
    void thuQuyKhongDuocXemThanhVienHo() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layDanhSachTheoHo(1));
    }

    @Test
    void chiQuanTriVienXemMoiNguoiCuaToaNha() {
        assertEquals(List.of(), service.layTatCa(LocalDate.now()));
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layTatCa(LocalDate.now()));
    }

    @Test
 void doiChuHo_ChonQuanHeChuHoChoChuHoCu_BaoLoi() {
     YeuCauDoiChuHo yc = new YeuCauDoiChuHo(1, 2, false, QuanHe.CHU_HO);
     assertThrows(IllegalArgumentException.class,
             () -> service.doiChuHo(yc));
     assertNull(daDoiChuHo);
 }

 @Test
 void doiChuHo_ThuQuyKhongCoQuyen_BaoLoi() {
     PhienDangNhap.batDau(new NguoiDung(
             2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
     YeuCauDoiChuHo yc = new YeuCauDoiChuHo(1, 2, false, QuanHe.VO_CHONG);
     assertThrows(LoiKhongCoQuyen.class, () -> service.doiChuHo(yc));
     assertNull(daDoiChuHo);
 }

 @Test
 void doiChuHo_HopLe_GoiDao() {
     YeuCauDoiChuHo yc = new YeuCauDoiChuHo(1, 2, true, null);
     service.doiChuHo(yc);
     assertEquals(yc, daDoiChuHo);
 }

    @Test
    void moiOSaiCoCauBaoRieng() {
        YeuCauThemNhanKhau yc = new YeuCauThemNhanKhau(1,
                "a".repeat(101), LocalDate.now().minusYears(15), "NAM",
                "KHAC", "", null, null, null, LoaiCuTru.TAM_TRU, " ", null,
                null);
        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.themNhanKhau(yc));
        assertEquals("Họ và tên tối đa 100 ký tự.",
                loi.loiCua(NhanKhauService.O.HO_TEN));
        assertEquals("Vui lòng nhập số CCCD: người này đã đủ 14 tuổi.",
                loi.loiCua(NhanKhauService.O.CCCD));
        assertEquals("Vui lòng nhập nơi thường trú của người tạm trú.",
                loi.loiCua(NhanKhauService.O.NOI_THUONG_TRU));
        assertEquals("Vui lòng nhập thời hạn tạm trú của người tạm trú.",
                loi.loiCua(NhanKhauService.O.TAM_TRU_TU));
        assertNull(daLuu);
    }

    @Test
    void tamTruTruocNgaySinhBiTuChoi() {
        LocalDate sinh = LocalDate.now().minusYears(5);
        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.themNhanKhau(tamTru("Nam Định",
                        sinh.minusDays(1), DEN)));
        assertEquals("Ngày bắt đầu không được trước ngày sinh của người "
                + "này.", loi.loiCua(NhanKhauService.O.TAM_TRU_TU));
        assertNull(daLuu);
    }

    @Test
    void trenMotTramHaiMuoiTuoiThiHoiLai() {
        LocalDate sinh = LocalDate.now().minusYears(121);
        YeuCauThemNhanKhau gia = new YeuCauThemNhanKhau(1, "Nguyễn D", sinh,
                "NAM", "KHAC", "001090000001", null, null, null);
        assertEquals(1, service.kiemTra(0, gia, null).size());
        // Đang sửa mà giữ nguyên ngày sinh thì không hỏi lại.
        assertEquals(0, service.kiemTra(5, gia, sinh).size());
        YeuCauThemNhanKhau vuaDu = new YeuCauThemNhanKhau(1, "Nguyễn D",
                sinh.plusDays(1), "NAM", "KHAC", "001090000001", null, null,
                null);
        assertEquals(0, service.kiemTra(0, vuaDu, null).size());
        assertNull(daLuu);
    }

    @Test
    void hoTenLuuDangUnicodeDungSan() {
        service.themNhanKhau(new YeuCauThemNhanKhau(1,
                " Nguye\u0302\u0303n D ", LocalDate.now().minusYears(5),
                "NAM", "KHAC", "", null, null, "Ho\u0323c sinh"));
        assertEquals("Nguyễn D", daLuu.hoTen());
        assertEquals("Học sinh", daLuu.ngheNghiep());
    }
}
