package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.BaoCaoThuDao;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử tổng hợp báo cáo thu theo tháng (US-018). */
class BaoCaoThuServiceTest {

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void tongHopMoiPhieuMotDongVaCongTongTheoKhoan() {
        PhienDangNhap.batDau(new NguoiDung(1, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        YearMonth thang = YearMonth.of(2026, 12);
        LocalDateTime ngay = thang.atDay(5).atTime(10, 0);
        DaoGia dao = new DaoGia(List.of(
                new ChiTietBaoCaoThu(10, "PT-2026-00001", "A-101",
                        "Nguyễn Văn A", ngay, new BigDecimal("150000"),
                        1, "Phí quản lý", new BigDecimal("100000")),
                new ChiTietBaoCaoThu(10, "PT-2026-00001", "A-101",
                        "Nguyễn Văn A", ngay, new BigDecimal("150000"),
                        2, "Quỹ khuyến học", new BigDecimal("50000")),
                new ChiTietBaoCaoThu(11, "PT-2026-00002", "A-102",
                        "Trần Văn B", ngay.plusDays(1),
                        new BigDecimal("100000"), 1, "Phí quản lý",
                        new BigDecimal("100000"))));

        BaoCaoThu baoCao = new BaoCaoThuService(dao).taoBaoCao(thang);

        assertEquals(2, baoCao.cacPhieu().size());
        assertEquals(2, baoCao.cacKhoan().size());
        assertEquals(new BigDecimal("150000"),
                baoCao.cacPhieu().get(0).tongTien());
        assertEquals(0, new BigDecimal("200000").compareTo(
                baoCao.tongTheoKhoan().get(1)));
        assertEquals(0, new BigDecimal("250000").compareTo(
                baoCao.tongTien()));
        assertEquals(thang, dao.thang);
    }

    @Test
    void thangKhongCoPhieuTraBaoCaoRong() {
        PhienDangNhap.batDau(new NguoiDung(1, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        BaoCaoThu baoCao = new BaoCaoThuService(new DaoGia(List.of()))
                .taoBaoCao(YearMonth.of(2026, 12));

        assertEquals(0, baoCao.cacPhieu().size());
    }

    @Test
    void quanTriVienDuocXemBaoCao() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        BaoCaoThuService service = new BaoCaoThuService(new DaoGia(List.of()));

        assertEquals(0, service.taoBaoCao(YearMonth.of(2026, 12))
                .cacPhieu().size());
    }

    // Cả hai vai trò đều được xem (giả định 51), nên người bị chặn là
    // người chưa đăng nhập.
    @Test
    void chuaDangNhapBiChanVaKhongDocDuLieu() {
        DaoGia dao = new DaoGia(List.of());

        assertThrows(LoiKhongCoQuyen.class, () -> new BaoCaoThuService(dao)
                .taoBaoCao(YearMonth.of(2026, 12)));
        assertNull(dao.thang);
    }

    @Test
    void chonDuocMoiThangCoPhieuVaLuonCoThangHienTai() {
        PhienDangNhap.batDau(new NguoiDung(1, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        YearMonth thang12 = YearMonth.of(2026, 12);
        DaoGia dao = new DaoGia(List.of());
        BaoCaoThuService service = new BaoCaoThuService(dao);

        assertEquals(List.of(thang12), service.cacThangChonDuoc(thang12));

        dao.cacThang = List.of(YearMonth.of(2026, 10),
                YearMonth.of(2025, 1));
        assertEquals(List.of(thang12, YearMonth.of(2026, 10),
                YearMonth.of(2025, 1)), service.cacThangChonDuoc(thang12));

        dao.cacThang = List.of(thang12, YearMonth.of(2026, 11));
        assertEquals(List.of(thang12, YearMonth.of(2026, 11)),
                service.cacThangChonDuoc(thang12));
    }

    @Test
    void chuaDangNhapKhongXemDuocCacThang() {
        assertThrows(LoiKhongCoQuyen.class,
                () -> new BaoCaoThuService(new DaoGia(List.of()))
                        .cacThangChonDuoc(YearMonth.of(2026, 12)));
    }

    private static final class DaoGia implements BaoCaoThuDao {

        private final List<ChiTietBaoCaoThu> ketQua;
        private YearMonth thang;
        private List<YearMonth> cacThang = List.of();

        DaoGia(List<ChiTietBaoCaoThu> ketQua) {
            this.ketQua = ketQua;
        }

        @Override
        public List<ChiTietBaoCaoThu> layDuLieuTheoThang(YearMonth thang) {
            this.thang = thang;
            return ketQua;
        }

        @Override
        public List<YearMonth> cacThangCoPhieuThu() {
            return cacThang;
        }
    }
}
