package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.TraCuuPhiDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử nghiệp vụ và phân quyền tra cứu phí (US-010). */
class TraCuuPhiServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);
    private static final NguoiDung THU_QUY = new NguoiDung(
            2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY);

    private static final List<HoTraCuuPhi> DS_HO_MAU = List.of(
            new HoTraCuuPhi(1, "A101", "Nguyễn Văn An", true, 2, 2,
                    BigDecimal.valueOf(1050000)),
            new HoTraCuuPhi(2, "B205", "Đoàn Thị Bình", false, 1, 1,
                    BigDecimal.valueOf(500000)));

    private static final TraCuuPhiDao DAO_GIA = new TraCuuPhiDao() {
        @Override
        public List<HoTraCuuPhi> layDanhSachHoTraCuu() {
            return DS_HO_MAU;
        }

        @Override
        public List<KhoanNo> layKhoanNoTheoHo(int hoId) {
            if (hoId == 1) {
                return List.of(
                        new KhoanNo(10, 1, 2026, 11, "Phí dịch vụ",
                                BigDecimal.valueOf(560000)),
                        new KhoanNo(11, 1, 2026, 11, "Phí quản lý",
                                BigDecimal.valueOf(490000)),
                        new KhoanNo(12, 1, 2026, 11, "Miễn giảm",
                                BigDecimal.valueOf(0)));
            }
            return List.of();
        }
    };

    private final TraCuuPhiService service = new TraCuuPhiService(DAO_GIA);

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void chuaDangNhap_BiTuChoi() {
        assertThrows(LoiKhongCoQuyen.class, () -> service.timHo("A101"));
        assertThrows(LoiKhongCoQuyen.class, () -> service.layCongNoCuaHo(1));
    }

    @Test
    void thuQuyTimTheoMaCanHoVaTenKhongDau() {
        PhienDangNhap.batDau(THU_QUY);

        assertEquals(1, service.timHo("a101").size());
        assertEquals("A101", service.timHo("nguyen van").get(0).maCanHo());
        assertEquals("B205", service.timHo("doan thi").get(0).maCanHo());
        assertEquals(2, service.timHo("   ").size());
    }

    @Test
    void layCongNoBoQuaKhoanKhongDongVaTinhDungTong() {
        PhienDangNhap.batDau(QUAN_TRI);

        var kq = service.layCongNoCuaHo(1);
        assertEquals(2, kq.cacKhoanNo().size());
        assertEquals(0, new java.math.BigDecimal("1050000").compareTo(
                kq.tongNo()));
    }

    @Test
    void hoIdKhongHopLe_BaoLoi() {
        PhienDangNhap.batDau(THU_QUY);
        assertThrows(IllegalArgumentException.class,
                () -> service.layCongNoCuaHo(0));
    }

    @Test
    void ac108_hienSoXeTrenKhoanThuCanDong() {
        KhoanNo khoan = new KhoanNo(10, 1, 2026, 11, 24,
                "Phí gửi xe máy", 2, CachTinhPhi.THEO_XE_MAY,
                BigDecimal.valueOf(140000));

        assertEquals("Phí gửi xe máy (2 xe)", khoan.nhanKhoanPhi());
    }
}