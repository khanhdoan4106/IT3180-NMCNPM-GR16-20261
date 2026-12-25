package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauTaoKhoanTuNguyen;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử nghiệp vụ quản lý khoản thu tự nguyện (US-006). Sử dụng DAO giả,
 * độc lập với MySQL.
 */
class KhoanPhiServiceTest {

    private KhoanPhiDaoGia daoGia;
    private KhoanPhiService service;

    @BeforeEach
    void setUp() {
        daoGia = new KhoanPhiDaoGia();
        service = new KhoanPhiService(daoGia);
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Ban Quản Trị",
                VaiTro.QUAN_TRI));
    }

    @AfterEach
    void tearDown() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void chuaDangNhapBiTuChoi() {
        PhienDangNhap.ketThuc();
        YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo", CachTinhPhi.KHONG_CO_DINH, null,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null);

        assertThrows(LoiKhongCoQuyen.class, () -> service.layDanhSach());
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.taoKhoanTuNguyen(yc));
    }

    @Test
    void thuQuyKhongCoQuyenTaoKhoanThu() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ Quỹ",
                VaiTro.THU_QUY));
        YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo", CachTinhPhi.KHONG_CO_DINH, null,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null);

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.taoKhoanTuNguyen(yc));
    }

    @Test
    void ac019_taoKhoanTuNguyenThanhCong() {
        YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo 2026",
                CachTinhPhi.KHONG_CO_DINH,
                null,
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 12, 31),
                "Ủng hộ bà con nghèo");

        int id = service.taoKhoanTuNguyen(yc);
        assertTrue(id > 0);

        List<KhoanPhi> danhSach = service.layDanhSach();
        assertEquals(1, danhSach.size());
        assertTrue(daoGia.layNhatKy().stream().anyMatch(
                dong -> dong.startsWith("TAO_KHOAN_TU_NGUYEN:")));
        KhoanPhi kp = danhSach.get(0);
        assertEquals("Quỹ vì người nghèo 2026", kp.ten());
        assertEquals(LoaiKhoanPhi.TU_NGUYEN, kp.loai());
        assertEquals(CachTinhPhi.KHONG_CO_DINH, kp.cachTinh());
        assertNull(kp.donGia());
        assertEquals(TrangThaiKhoanPhi.DANG_THU, kp.trangThai());
        assertEquals("Ủng hộ bà con nghèo", kp.ghiChu());
    }

    /** Dài quá cột CSDL thì nói đúng ô sai, không báo lỗi MySQL. */
    @Test
    void ghiChuDaiQua255KyTuBiChan() {
        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                        "Quỹ biển đảo", CachTinhPhi.KHONG_CO_DINH, null,
                        LocalDate.of(2026, 11, 1),
                        LocalDate.of(2026, 12, 31), "g".repeat(256))));
        assertEquals("Ghi chú tối đa 255 ký tự.", loi.getMessage());
        assertTrue(service.layDanhSach().isEmpty());
    }

    @Test
    void ac020_trungTenTrongCungDotBiChan() {
        YeuCauTaoKhoanTuNguyen yc1 = new YeuCauTaoKhoanTuNguyen(
                "Quỹ biển đảo",
                CachTinhPhi.CO_DINH_THEO_HO,
                BigDecimal.valueOf(50000),
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30),
                null);
        service.taoKhoanTuNguyen(yc1);

        YeuCauTaoKhoanTuNguyen yc2 = new YeuCauTaoKhoanTuNguyen(
                "Quỹ biển đảo",
                CachTinhPhi.KHONG_CO_DINH,
                null,
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 12, 31),
                null);

        LoiNhapLieu ex = assertThrows(LoiNhapLieu.class,
                () -> service.taoKhoanTuNguyen(yc2));
        assertNotNull(ex.loiCua(KhoanPhiService.O.TEN));
        assertTrue(ex.loiCua(KhoanPhiService.O.TEN).contains("đã tồn tại"));
    }

    @Test
    void trungTenKhacDotChoPhepLuu() {
        YeuCauTaoKhoanTuNguyen dot1 = new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo",
                CachTinhPhi.KHONG_CO_DINH,
                null,
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 31),
                null);
        service.taoKhoanTuNguyen(dot1);

        YeuCauTaoKhoanTuNguyen dot2 = new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo",
                CachTinhPhi.KHONG_CO_DINH,
                null,
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30),
                null);

        int id2 = service.taoKhoanTuNguyen(dot2);
        assertTrue(id2 > 0);
        assertEquals(2, service.layDanhSach().size());
    }

    @Test
    void ac021_khoanTuNguyenKhongNhapSoTienCoDinhVanLuuDuoc() {
        YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                "Quỹ khuyến học",
                CachTinhPhi.KHONG_CO_DINH,
                null,
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 30),
                null);

        int id = service.taoKhoanTuNguyen(yc);
        assertTrue(id > 0);

        KhoanPhi kp = service.layDanhSach().get(0);
        assertNull(kp.donGia());
        assertEquals(CachTinhPhi.KHONG_CO_DINH, kp.cachTinh());
    }

    @Test
    void coDinhTheoHoYeuCauDonGiaLonHonKhong() {
        YeuCauTaoKhoanTuNguyen ycThieuTien = new YeuCauTaoKhoanTuNguyen(
                "Quỹ ủng hộ bão lũ",
                CachTinhPhi.CO_DINH_THEO_HO,
                null,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 31),
                null);
        LoiNhapLieu ex1 = assertThrows(LoiNhapLieu.class,
                () -> service.taoKhoanTuNguyen(ycThieuTien));
        assertNotNull(ex1.loiCua(KhoanPhiService.O.DON_GIA));

        YeuCauTaoKhoanTuNguyen ycTienAm = new YeuCauTaoKhoanTuNguyen(
                "Quỹ ủng hộ bão lũ",
                CachTinhPhi.CO_DINH_THEO_HO,
                BigDecimal.valueOf(-1000),
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 31),
                null);
        LoiNhapLieu ex2 = assertThrows(LoiNhapLieu.class,
                () -> service.taoKhoanTuNguyen(ycTienAm));
        assertNotNull(ex2.loiCua(KhoanPhiService.O.DON_GIA));
    }

    @Test
    void kiemTraCacTruongBatBuoc() {
        YeuCauTaoKhoanTuNguyen ycTrong = new YeuCauTaoKhoanTuNguyen(
                "", null, null, null, null, null);
        LoiNhapLieu ex = assertThrows(LoiNhapLieu.class,
                () -> service.taoKhoanTuNguyen(ycTrong));
        assertNotNull(ex.loiCua(KhoanPhiService.O.TEN));
        assertNotNull(ex.loiCua(KhoanPhiService.O.CACH_TINH));
        assertNotNull(ex.loiCua(KhoanPhiService.O.TU_NGAY));
        assertNotNull(ex.loiCua(KhoanPhiService.O.DEN_NGAY));
    }

    @Test
    void ngayKetThucTruocNgayBatDauBiBaoLoi() {
        YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                "Quỹ trung thu",
                CachTinhPhi.KHONG_CO_DINH,
                null,
                LocalDate.of(2026, 8, 15),
                LocalDate.of(2026, 8, 10),
                null);
        LoiNhapLieu ex = assertThrows(LoiNhapLieu.class,
                () -> service.taoKhoanTuNguyen(yc));
        assertNotNull(ex.loiCua(KhoanPhiService.O.DEN_NGAY));
        assertTrue(ex.loiCua(KhoanPhiService.O.DEN_NGAY)
                .contains("không được trước"));
    }

    @Test
    void tenDaiQuaGioiHanBiBaoLoi() {
        String tenDai = "A".repeat(101);
        YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                tenDai,
                CachTinhPhi.KHONG_CO_DINH,
                null,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 8, 31),
                null);
        LoiNhapLieu ex = assertThrows(LoiNhapLieu.class,
                () -> service.taoKhoanTuNguyen(yc));
        assertNotNull(ex.loiCua(KhoanPhiService.O.TEN));
    }

    @Test
    void timKiemTheoTenKhongPhanBietDauVaHoaThuong() {
        service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo",
                CachTinhPhi.KHONG_CO_DINH, null,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31), null));
        service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                "Quỹ biển đảo Việt Nam",
                CachTinhPhi.CO_DINH_THEO_HO, BigDecimal.valueOf(50000),
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28), null));

        assertEquals(2, service.timKiem("").size());
        assertEquals(1, service.timKiem("ngheo").size());
        assertEquals(1, service.timKiem("NGHÈO").size());
        assertEquals(1, service.timKiem("bien dao").size());
        assertEquals(0, service.timKiem("khong ton tai").size());
    }

    @Test
    void ac015_tinhPhiDichVuTheoDienTichVaDonGia() {
        BigDecimal dienTich = new BigDecimal("72.5");
        BigDecimal donGia = BigDecimal.valueOf(5000);

        BigDecimal ketQua = service.tinhPhi(dienTich, donGia);

        assertEquals(0, new BigDecimal("362500").compareTo(ketQua));
    }

    @Test
    void ac016_quanTriVienCapNhatDonGiaPhiQuanLy() {
        int id = daoGia.them(new KhoanPhi(0, "Phí quản lý chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(7000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        service.capNhatDonGia(id, BigDecimal.valueOf(8000));

        KhoanPhi capNhat = service.timTheoId(id).orElseThrow();
        assertEquals(0, BigDecimal.valueOf(8000).compareTo(capNhat.donGia()));
        assertFalse(daoGia.layNhatKy().isEmpty());
        assertTrue(daoGia.layNhatKy().get(0).contains("8.000"));
    }

    @Test
    void ac107_quanTriVienCapNhatDonGiaPhiGuiXe() {
        int id = daoGia.them(new KhoanPhi(0, "Phí gửi ô tô",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_O_TO,
                BigDecimal.valueOf(1200000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        service.capNhatDonGia(id, BigDecimal.valueOf(1300000));

        assertEquals(0, BigDecimal.valueOf(1300000).compareTo(
                service.timTheoId(id).orElseThrow().donGia()));
        assertTrue(daoGia.layNhatKy().get(0).contains("đ/xe/tháng"));
    }

    @Test
    void quanTriVienCapNhatDonGiaPhiDichVu() {
        int id = daoGia.them(new KhoanPhi(0, "Phí dịch vụ chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(5000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        service.capNhatDonGia(id, BigDecimal.valueOf(10000));

        KhoanPhi capNhat = service.timTheoId(id).orElseThrow();
        assertEquals(0, BigDecimal.valueOf(10000).compareTo(capNhat.donGia()));
    }

    @Test
    void ac017_donGiaPhiDichVuDuoi2500BiChan() {
        int id = daoGia.them(new KhoanPhi(0, "Phí dịch vụ chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(5000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        LoiNhapLieu ex = assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(2000)));
        assertNotNull(ex.loiCua(KhoanPhiService.O.DON_GIA));
        assertTrue(ex.loiCua(KhoanPhiService.O.DON_GIA).contains("2.500"));
    }

    @Test
    void ac017_donGiaPhiDichVuTren16500BiChan() {
        int id = daoGia.them(new KhoanPhi(0, "Phí dịch vụ chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(5000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        LoiNhapLieu ex = assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(17000)));
        assertNotNull(ex.loiCua(KhoanPhiService.O.DON_GIA));
        assertTrue(ex.loiCua(KhoanPhiService.O.DON_GIA).contains("16.500"));
    }

    @Test
    void donGiaPhiQuanLyDuoi7000BiChan() {
        int id = daoGia.them(new KhoanPhi(0, "Phí quản lý chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(7000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        LoiNhapLieu ex = assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(6500)));
        assertNotNull(ex.loiCua(KhoanPhiService.O.DON_GIA));
        assertTrue(ex.loiCua(KhoanPhiService.O.DON_GIA).contains("7.000"));
    }

    @Test
    void ac017_bienDonGiaPhiDichVu() {
        int id = daoGia.them(new KhoanPhi(0, "Phí dịch vụ chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(5000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(2499)));
        service.capNhatDonGia(id, BigDecimal.valueOf(2500));
        assertEquals(0, BigDecimal.valueOf(2500).compareTo(
                service.timTheoId(id).orElseThrow().donGia()));
        service.capNhatDonGia(id, BigDecimal.valueOf(16500));
        assertEquals(0, BigDecimal.valueOf(16500).compareTo(
                service.timTheoId(id).orElseThrow().donGia()));
        assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(16501)));
    }

    @Test
    void bienDonGiaPhiQuanLy() {
        int id = daoGia.them(new KhoanPhi(0, "Phí quản lý chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(8000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(6999)));
        service.capNhatDonGia(id, BigDecimal.valueOf(7000));
        assertEquals(0, BigDecimal.valueOf(7000).compareTo(
                service.timTheoId(id).orElseThrow().donGia()));
    }

    @Test
    void ac018_lamTronNuaDongLen() {
        // 10,1 m² × 5.005 đ/m² = 50.550,5 đ, làm tròn lên 50.551 đ.
        assertEquals(0, new BigDecimal("50551").compareTo(service.tinhPhi(
                new BigDecimal("10.1"), BigDecimal.valueOf(5005))));
    }

    @Test
    void bienDoDaiTenKhoanThu() {
        int id = service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                "A".repeat(100), CachTinhPhi.KHONG_CO_DINH, null,
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 31), null));
        assertTrue(id > 0);
    }

    @Test
    void ngayKetThucBangNgayBatDauDuocLuu() {
        int id = service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                "Quỹ một ngày", CachTinhPhi.KHONG_CO_DINH, null,
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 1), null));
        assertTrue(id > 0);
    }

    @Test
    void coDinhTheoHo1dLaHopLe() {
        int id = service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                "Quỹ khuyến học", CachTinhPhi.CO_DINH_THEO_HO,
                BigDecimal.ONE, LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 30), null));
        assertTrue(id > 0);
    }

    @Test
    void ac018_tinhPhiQuanLyLamTronChinhXac() {
        BigDecimal dienTich = new BigDecimal("72.345");
        BigDecimal donGia = new BigDecimal("5555");

        // 72.345 * 5555 = 401876.475 -> làm tròn đến đơn vị: 401876
        BigDecimal ketQua = service.tinhPhi(dienTich, donGia);

        assertEquals(0, new BigDecimal("401876").compareTo(ketQua));
    }

    @Test
    void tinhPhiVoiDauVaoKhongHopLeTraVeKhong() {
        assertEquals(BigDecimal.ZERO,
                service.tinhPhi(null, BigDecimal.valueOf(5000)));
        assertEquals(BigDecimal.ZERO,
                service.tinhPhi(BigDecimal.valueOf(-10),
                        BigDecimal.valueOf(5000)));
        assertEquals(BigDecimal.ZERO,
                service.tinhPhi(new BigDecimal("70"), null));
        assertEquals(BigDecimal.ZERO,
                service.tinhPhi(new BigDecimal("70"),
                        BigDecimal.valueOf(-100)));
    }

    @Test
    void thuQuyKhongDuocDoiDonGia() {
        int id = daoGia.them(new KhoanPhi(0, "Phí quản lý chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(7000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ Quỹ",
                VaiTro.THU_QUY));

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(8000)));
    }

    @Test
    void thuQuyDoiDonGiaBiTuChoiTruocKhiGhi() {
        int id = themPhiQuanLy();
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ Quỹ",
                VaiTro.THU_QUY));

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(8000)));
        assertEquals(0, BigDecimal.valueOf(7000).compareTo(
                daoGia.timTheoId(id).orElseThrow().donGia()));
        assertTrue(daoGia.layNhatKy().isEmpty());
    }

    @Test
    void chuaDangNhapKhongDoiDuocDonGia() {
        int id = themPhiQuanLy();
        PhienDangNhap.ketThuc();

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(8000)));
        assertTrue(daoGia.layNhatKy().isEmpty());
    }

    @Test
    void thuQuyKhongDocDuocDanhMucKhoanThu() {
        int id = themPhiQuanLy();
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ Quỹ",
                VaiTro.THU_QUY));

        assertThrows(LoiKhongCoQuyen.class, () -> service.layDanhSach());
        assertThrows(LoiKhongCoQuyen.class, () -> service.timKiem("phí"));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layKhoanBatBuoc());
        assertThrows(LoiKhongCoQuyen.class, () -> service.timTheoId(id));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.timTheoTen("Phí quản lý chung cư"));
    }

    @Test
    void chuaDangNhapKhongDocDuocDanhMucKhoanThu() {
        int id = themPhiQuanLy();
        PhienDangNhap.ketThuc();

        assertThrows(LoiKhongCoQuyen.class, () -> service.timKiem(""));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layKhoanBatBuoc());
        assertThrows(LoiKhongCoQuyen.class, () -> service.timTheoId(id));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.timTheoTen("Phí quản lý chung cư"));
    }

    @Test
    void khoanBatBuocKhongPhuThuocTuKhoaTimKiem() {
        themPhiQuanLy();
        daoGia.them(new KhoanPhi(0, "Phí dịch vụ chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(5000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));
        service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo", CachTinhPhi.KHONG_CO_DINH, null,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), null));

        assertEquals(1, service.timKiem("quỹ").size());
        List<KhoanPhi> batBuoc = service.layKhoanBatBuoc();
        assertEquals(2, batBuoc.size());
        assertTrue(batBuoc.stream()
                .allMatch(k -> k.loai() == LoaiKhoanPhi.BAT_BUOC));
    }

    @Test
    void ac107_khoanThuHoKhongCoTrongDanhSachChinhDonGia() {
        daoGia.them(new KhoanPhi(0, "Phí gửi xe máy",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_XE_MAY,
                BigDecimal.valueOf(70000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));
        daoGia.them(new KhoanPhi(0, "Tiền điện thu hộ",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THU_HO, null,
                LocalDate.of(2026, 1, 1), null,
                TrangThaiKhoanPhi.DANG_THU, null));

        List<KhoanPhi> coDonGia = service.layKhoanBatBuoc();

        assertEquals(1, coDonGia.size());
        assertEquals(CachTinhPhi.THEO_XE_MAY,
                coDonGia.get(0).cachTinh());
    }

    @Test
    void donGiaTrongBaoPhaiNhap() {
        int id = themPhiQuanLy();

        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, null));
        assertEquals("Vui lòng nhập đơn giá mới.",
                loi.loiCua(KhoanPhiService.O.DON_GIA));
    }

    private int themPhiQuanLy() {
        return daoGia.them(new KhoanPhi(0, "Phí quản lý chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(7000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));
    }

    @Test
    void khongChoDoiDonGiaKhoanTuNguyen() {
        int id = service.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                "Quỹ vì người nghèo", CachTinhPhi.CO_DINH_THEO_HO,
                BigDecimal.valueOf(50000), LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30), null));

        assertThrows(LoiNghiepVu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(60000)));
    }

    @Test
    void capNhatDonGiaKhoanKhongTonTai() {
        assertThrows(LoiNghiepVu.class,
                () -> service.capNhatDonGia(999, BigDecimal.valueOf(8000)));
    }

    @Test
    void capNhatDonGiaAmHoacBangKhong() {
        int id = daoGia.them(new KhoanPhi(0, "Phí quản lý chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(7000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, null));
        assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.ZERO));
        assertThrows(LoiNhapLieu.class,
                () -> service.capNhatDonGia(id, BigDecimal.valueOf(-5000)));
    }

    @Test
    void timTheoTenVaTimTheoId() {
        int id = daoGia.them(new KhoanPhi(0, "Phí dịch vụ chung cư",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                BigDecimal.valueOf(5000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        Optional<KhoanPhi> theoId = service.timTheoId(id);
        assertTrue(theoId.isPresent());
        assertEquals("Phí dịch vụ chung cư", theoId.get().ten());

        Optional<KhoanPhi> theoTen = service.timTheoTen(
                "Phí dịch vụ chung cư");
        assertTrue(theoTen.isPresent());
        assertEquals(id, theoTen.get().id());

        assertFalse(service.timTheoId(999).isPresent());
        assertFalse(service.timTheoTen("Không có").isPresent());
    }

    // US-030: sửa, đóng, mở lại khoản tự nguyện

    private static YeuCauTaoKhoanTuNguyen quy(String ten, LocalDate tu,
            LocalDate den) {
        return new YeuCauTaoKhoanTuNguyen(ten, CachTinhPhi.CO_DINH_THEO_HO,
                BigDecimal.valueOf(50_000), tu, den, "  ");
    }

    @Test
    void ac089_suaKhoanChuanHoaRoiGoiDao() {
        service.suaKhoanTuNguyen(7, quy("  Quỹ A ",
                LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 31)));

        assertEquals(7, daoGia.daSua.id());
        assertEquals("Quỹ A", daoGia.daSua.ten());
        assertNull(daoGia.daSua.ghiChu());
    }

    @Test
    void ac090_trungTenHoacSaiNgayThiKhongLuu() {
        int id = service.taoKhoanTuNguyen(quy("Quỹ A",
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)));

        LoiNhapLieu trung = assertThrows(LoiNhapLieu.class,
                () -> service.suaKhoanTuNguyen(id + 1, quy("quỹ a",
                        LocalDate.of(2026, 11, 1),
                        LocalDate.of(2026, 11, 30))));
        assertEquals("Tên khoản thu “quỹ a” đã tồn tại trong đợt này.",
                trung.getMessage());
        LoiNhapLieu ngay = assertThrows(LoiNhapLieu.class,
                () -> service.suaKhoanTuNguyen(id, quy("Quỹ A",
                        LocalDate.of(2026, 11, 2),
                        LocalDate.of(2026, 11, 1))));
        assertEquals("Ngày kết thúc không được trước ngày bắt đầu.",
                ngay.getMessage());
        assertNull(daoGia.daSua);
    }

    @Test
    void ac092_dongVaMoLaiGoiDao() {
        service.dongKhoan(3);
        assertEquals("3:DA_DONG", daoGia.trangThaiMoi);
        service.moLaiKhoan(3);
        assertEquals("3:DANG_THU", daoGia.trangThaiMoi);
    }

    @Test
    void thuQuyKhongSuaKhongDongDuocKhoan() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ Quỹ",
                VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class, () -> service.suaKhoanTuNguyen(1,
                quy("Quỹ A", LocalDate.of(2026, 11, 1),
                        LocalDate.of(2026, 11, 30))));
        assertThrows(LoiKhongCoQuyen.class, () -> service.dongKhoan(1));
        assertThrows(LoiKhongCoQuyen.class, () -> service.moLaiKhoan(1));
        assertNull(daoGia.daSua);
        assertNull(daoGia.trangThaiMoi);
    }

    private static final class KhoanPhiDaoGia implements KhoanPhiDao {
        private final List<KhoanPhi> danhSach = new ArrayList<>();
        private final List<String> nhatKy = new ArrayList<>();
        private int demId = 1;
        private KhoanPhi daSua;
        private String trangThaiMoi;

        @Override
        public int them(KhoanPhi kp) {
            int id = demId++;
            KhoanPhi moi = new KhoanPhi(id, kp.ten(), kp.loai(), kp.cachTinh(),
                    kp.donGia(), kp.tuNgay(), kp.denNgay(), kp.trangThai(),
                    kp.ghiChu());
            danhSach.add(0, moi);
            return id;
        }

        @Override
        public int them(KhoanPhi kp, NguoiDung nguoiDung) {
            int id = them(kp);
            if (nguoiDung != null && kp.loai() == LoaiKhoanPhi.TU_NGUYEN) {
                nhatKy.add("TAO_KHOAN_TU_NGUYEN: " + kp.ten());
            }
            return id;
        }

        @Override
        public boolean tonTaiTenTrongDot(String ten, LocalDate tuNgay) {
            return danhSach.stream().anyMatch(k ->
                    k.ten().equalsIgnoreCase(ten.trim())
                    && k.tuNgay().equals(tuNgay));
        }

        @Override
        public List<KhoanPhi> layDanhSach() {
            return new ArrayList<>(danhSach);
        }

        @Override
        public Optional<KhoanPhi> timTheoId(int id) {
            return danhSach.stream().filter(k -> k.id() == id).findFirst();
        }

        @Override
        public Optional<KhoanPhi> timTheoTen(String ten) {
            return danhSach.stream().filter(k ->
                    k.ten().equalsIgnoreCase(ten.trim())).findFirst();
        }

        @Override
        public boolean tonTaiTenKhac(String ten, LocalDate tuNgay,
                int khoanId) {
            return danhSach.stream().anyMatch(k -> k.id() != khoanId
                    && k.ten().equalsIgnoreCase(ten)
                    && k.tuNgay().equals(tuNgay));
        }

        @Override
        public boolean suaTuNguyen(KhoanPhi khoan, NguoiDung nguoiDung) {
            daSua = khoan;
            return true;
        }

        @Override
        public void doiTrangThai(int id, TrangThaiKhoanPhi moi,
                NguoiDung nguoiDung) {
            trangThaiMoi = id + ":" + moi.name();
        }

        @Override
        public void capNhatDonGia(int id, BigDecimal donGiaMoi,
                NguoiDung nguoiDung, String noiDungNhatKy) {
            for (int i = 0; i < danhSach.size(); i++) {
                KhoanPhi kp = danhSach.get(i);
                if (kp.id() == id) {
                    danhSach.set(i, new KhoanPhi(
                            kp.id(), kp.ten(), kp.loai(), kp.cachTinh(),
                            donGiaMoi, kp.tuNgay(), kp.denNgay(),
                            kp.trangThai(), kp.ghiChu()));
                    nhatKy.add(noiDungNhatKy);
                    return;
                }
            }
        }

        List<String> layNhatKy() {
            return new ArrayList<>(nhatKy);
        }
    }

    @Test
    void donGiaVuotMucHoacLeQuaHaiChuSoBiTuChoi() {
        KhoanPhiService dichVu = service;
        int id = daoGia.them(new KhoanPhi(0, "Phí gửi ô tô",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_O_TO,
                BigDecimal.valueOf(1200000), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));
        BigDecimal qua = KhoanPhiService.DON_GIA_TOI_DA.add(BigDecimal.ONE);

        assertEquals("Số tiền tối đa là 100.000.000 đ.", assertThrows(
                LoiNhapLieu.class, () -> dichVu.capNhatDonGia(id, qua))
                .loiCua(KhoanPhiService.O.DON_GIA));
        assertEquals("Số tiền có tối đa 2 chữ số thập phân.", assertThrows(
                LoiNhapLieu.class,
                () -> dichVu.capNhatDonGia(id, new BigDecimal("7000.005")))
                .loiCua(KhoanPhiService.O.DON_GIA));
        assertEquals("Số tiền tối đa là 100.000.000 đ.", assertThrows(
                LoiNhapLieu.class,
                () -> dichVu.taoKhoanTuNguyen(new YeuCauTaoKhoanTuNguyen(
                        "Quỹ", CachTinhPhi.CO_DINH_THEO_HO, qua,
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31), null)))
                .loiCua(KhoanPhiService.O.DON_GIA));
    }

    @Test
    void donGiaBangGiaCuThiKhongGhiGi() {
        int id = daoGia.them(new KhoanPhi(0, "Phí gửi ô tô",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_O_TO,
                new BigDecimal("1200000.00"), LocalDate.of(2026, 1, 1),
                null, TrangThaiKhoanPhi.DANG_THU, null));

        service.capNhatDonGia(id, BigDecimal.valueOf(1200000));
        assertTrue(daoGia.layNhatKy().isEmpty());

        assertFalse(service.capNhatDonGia(id, BigDecimal.valueOf(1200000)));
        assertTrue(service.capNhatDonGia(id, BigDecimal.valueOf(1300000)));
    }
}
