package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.model.VaiTro;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử nghiệp vụ và phân quyền quản lý phương tiện (US-024). */
class PhuongTienServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);
    private static final NguoiDung THU_QUY = new NguoiDung(
            2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY);
    private static final LocalDate NGAY = LocalDate.of(2026, 12, 1);

    private DaoGia daoGia;
    private PhuongTienService service;

    @BeforeEach
    void khoiTao() {
        daoGia = new DaoGia();
        service = new PhuongTienService(daoGia);
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void chuaDangNhapHoacThuQuy_BiTuChoi() {
        assertThrows(LoiKhongCoQuyen.class, () -> service.timKiem(""));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.dangKy(1, LoaiPhuongTien.XE_MAY,
                        "29B1-123.45", NGAY));

        PhienDangNhap.batDau(THU_QUY);
        assertThrows(LoiKhongCoQuyen.class, () -> service.timKiem(""));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.capNhat(1, 1, LoaiPhuongTien.O_TO,
                        "30A-123.45", NGAY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.ngungGui(1, NGAY));
        assertThrows(LoiKhongCoQuyen.class, () -> service.soXeDangGui(1));
    }

    @Test
    void chuanHoaBienSo_BoKhoangTrangChamGachVaInHoa() {
        assertEquals("29B112345",
                PhuongTienService.chuanHoaBienSo(" 29b1 - 123.45 "));
        assertEquals("", PhuongTienService.chuanHoaBienSo(null));
    }

    @Test
    void dangKyHopLe_ChuanHoaVaLuuDao() {
        PhienDangNhap.batDau(QUAN_TRI);

        int id = service.dangKy(10, LoaiPhuongTien.XE_MAY,
                "29b1 - 123.45", NGAY);

        assertEquals(1, id);
        assertEquals("29B112345", daoGia.ds.get(0).bienSo());
    }

    @Test
    void dangKyThieuHoacSaiBienSo_BaoLoi() {
        PhienDangNhap.batDau(QUAN_TRI);

        assertThrows(IllegalArgumentException.class,
                () -> service.dangKy(0, LoaiPhuongTien.XE_MAY,
                        "29B112345", NGAY));
        assertThrows(IllegalArgumentException.class,
                () -> service.dangKy(1, null, "29B112345", NGAY));
        assertThrows(IllegalArgumentException.class,
                () -> service.dangKy(1, LoaiPhuongTien.XE_MAY,
                        "29B112345", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.dangKy(1, LoaiPhuongTien.XE_MAY, "   ", NGAY));
        assertThrows(IllegalArgumentException.class,
                () -> service.dangKy(1, LoaiPhuongTien.XE_MAY, "29A1", NGAY));
        assertThrows(IllegalArgumentException.class,
                () -> service.dangKy(1, LoaiPhuongTien.XE_MAY,
                        "29A1@123", NGAY));
    }

    @Test
    void dangKyTrungBienSoDangGui_BaoLoiKemCanHo() {
        PhienDangNhap.batDau(QUAN_TRI);
        daoGia.ds.add(new PhuongTien(5, 10, "A0601",
                LoaiPhuongTien.XE_MAY, "29B112345", NGAY, null));

        var loi = assertThrows(IllegalArgumentException.class,
                () -> service.dangKy(11, LoaiPhuongTien.XE_MAY,
                        "29b1.123-45", NGAY));

        assertTrue(loi.getMessage().contains("A0601"));
    }

    @Test
    void soXeDangGuiChiTinhXeCuaHoChuaNgung() {
        PhienDangNhap.batDau(QUAN_TRI);
        daoGia.ds.add(new PhuongTien(5, 10, "A0601",
                LoaiPhuongTien.XE_MAY, "29B112345", NGAY, null));
        daoGia.ds.add(new PhuongTien(6, 10, "A0601",
                LoaiPhuongTien.O_TO, "30A99999", NGAY, NGAY));
        daoGia.ds.add(new PhuongTien(7, 11, "A0602",
                LoaiPhuongTien.O_TO, "30A88888", NGAY, null));

        assertEquals(1, service.soXeDangGui(10));
        assertEquals(0, service.soXeDangGui(12));
    }

    @Test
    void capNhatGiuBienSoCuaMinhDuoc_TrungXeKhacBiChan() {
        PhienDangNhap.batDau(QUAN_TRI);
        daoGia.ds.add(new PhuongTien(5, 10, "A0601",
                LoaiPhuongTien.XE_MAY, "29B112345", NGAY, null));
        daoGia.ds.add(new PhuongTien(6, 11, "A0602",
                LoaiPhuongTien.O_TO, "30A99999", NGAY, null));

        service.capNhat(5, 10, LoaiPhuongTien.O_TO, "29b1-123.45", NGAY);
        assertEquals(LoaiPhuongTien.O_TO, daoGia.xeCapNhat.loai());

        var loi = assertThrows(IllegalArgumentException.class,
                () -> service.capNhat(5, 10, LoaiPhuongTien.O_TO,
                        "30a-999.99", NGAY));
        assertTrue(loi.getMessage().contains("A0602"));
    }

    @Test
    void kiemTraTruocKhiHoiBaoTrungBienSoVaKhongLuu() {
        PhienDangNhap.batDau(QUAN_TRI);
        daoGia.ds.add(new PhuongTien(6, 11, "A0602",
                LoaiPhuongTien.O_TO, "30A99999", NGAY, null));

        assertThrows(IllegalArgumentException.class, () -> service.kiemTra(
                0, 11, LoaiPhuongTien.O_TO, "30A-999.99", NGAY));
        service.kiemTra(6, 11, LoaiPhuongTien.O_TO, "30A-999.99",
                NGAY.plusYears(5));
        assertEquals(null, daoGia.xeCapNhat);
    }

    @Test
    void ngungGuiThieuNgayHoacId_BaoLoi() {
        PhienDangNhap.batDau(QUAN_TRI);

        assertThrows(IllegalArgumentException.class,
                () -> service.ngungGui(0, NGAY));
        assertThrows(IllegalArgumentException.class,
                () -> service.ngungGui(1, null));

        service.ngungGui(5, NGAY.plusDays(10));
        assertEquals(5, daoGia.idNgung);
    }

    private static class DaoGia implements PhuongTienDao {
        final List<PhuongTien> ds = new ArrayList<>();
        PhuongTien xeCapNhat;
        int idNgung;

        @Override
        public List<PhuongTien> timKiem(String tuKhoa) {
            return List.copyOf(ds);
        }

        @Override
        public Optional<PhuongTien> timDangGuiTheoBienSo(String bienSo) {
            return ds.stream()
                    .filter(x -> x.dangGui() && x.bienSo().equals(bienSo))
                    .findFirst();
        }

        @Override
        public Optional<PhuongTien> conGuiOHoKhac(String bienSo, int hoId,
                LocalDate tuNgay) {
            return ds.stream().filter(x -> x.bienSo().equals(bienSo)
                    && x.hoId() != hoId && x.ngayNgung() != null
                    && x.ngayNgung().isAfter(tuNgay)).findFirst();
        }

        @Override
        public int them(PhuongTien xe, NguoiDung nguoiDung) {
            int id = ds.size() + 1;
            ds.add(new PhuongTien(id, xe.hoId(), "A0601", xe.loai(),
                    xe.bienSo(), xe.ngayBatDau(), null));
            return id;
        }

        @Override
        public boolean capNhat(PhuongTien xe, NguoiDung nguoiDung) {
            this.xeCapNhat = xe;
            return true;
        }

        @Override
        public void ngungGui(int id, LocalDate ngayNgung,
                NguoiDung nguoiDung) {
            this.idNgung = id;
        }

        @Override
        public List<PhuongTien> danhSachTinhPhi(YearMonth thang) {
            return List.of();
        }
    }

    @Test
    void moiOConThieuCoCauBaoRieng() {
        PhienDangNhap.batDau(QUAN_TRI);
        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.kiemTra(0, 0, null, " ", null));
        assertEquals("Vui lòng chọn hộ gia đình.",
                loi.loiCua(PhuongTienService.O.HO));
        assertEquals("Vui lòng nhập biển số xe.",
                loi.loiCua(PhuongTienService.O.BIEN_SO));
        assertEquals("Vui lòng chọn ngày bắt đầu gửi.",
                loi.loiCua(PhuongTienService.O.NGAY_BAT_DAU));
    }

    private String loiBienSo(int hoId, String bienSo, LocalDate tu) {
        return assertThrows(LoiNhapLieu.class, () -> service.dangKy(hoId,
                LoaiPhuongTien.XE_MAY, bienSo, tu))
                .loiCua(PhuongTienService.O.BIEN_SO);
    }

    @Test
    void xeConGuiOHoKhacSauNgayBatDauMoiThiBiTuChoi() {
        PhienDangNhap.batDau(QUAN_TRI);
        LocalDate ngung = LocalDate.of(2026, 12, 20);
        daoGia.ds.add(new PhuongTien(5, 10, "A0601",
                LoaiPhuongTien.XE_MAY, "29B112345", NGAY, ngung));

        assertEquals("Biển số 29B112345 còn gửi ở căn hộ A0601 đến hết ngày "
                + "20/12/2026.",
                loiBienSo(11, "29B1-123.45", ngung.minusDays(1)));
        assertEquals("Biển số 29B112345 còn gửi ở căn hộ A0601 đến hết ngày "
                + "20/12/2026.", assertThrows(LoiNhapLieu.class,
                        () -> service.capNhat(9, 11, LoaiPhuongTien.O_TO,
                                "29B112345", ngung.minusDays(1)))
                        .loiCua(PhuongTienService.O.BIEN_SO));
        assertEquals(1, daoGia.ds.size());

        // Cùng hộ, hoặc bắt đầu đúng ngày ngừng, thì đăng ký được.
        service.dangKy(10, LoaiPhuongTien.XE_MAY, "29B112345",
                ngung.minusDays(1));
        daoGia.ds.remove(1);
        service.dangKy(11, LoaiPhuongTien.XE_MAY, "29B112345", ngung);
    }

    @Test
    void bienSoPhaiCoCaChuVaSo() {
        PhienDangNhap.batDau(QUAN_TRI);
        String cau = "Biển số phải có cả chữ và số, ví dụ 30A12345.";
        assertEquals(cau, loiBienSo(1, "AAAAA", NGAY));
        assertEquals(cau, loiBienSo(1, "12345", NGAY));
        // Xe cũ có biển lạ vẫn sửa được trường khác.
        daoGia.ds.add(new PhuongTien(5, 10, "A0601",
                LoaiPhuongTien.XE_MAY, "AAAAA", NGAY, null));
        assertTrue(service.capNhat(5, 10, LoaiPhuongTien.O_TO, "AAAAA",
                NGAY));
    }
}
