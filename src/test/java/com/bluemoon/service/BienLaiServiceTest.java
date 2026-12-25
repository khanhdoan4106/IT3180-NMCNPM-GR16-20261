package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongBienLai;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BienLaiServiceTest {

    @BeforeEach
    void dangNhap() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void chuaDangNhapThiMoiHamDeuBiTuChoi() {
        PhienDangNhap.ketThuc();
        BienLaiDaoGia dao = new BienLaiDaoGia();
        BienLaiService service = new BienLaiService(dao);

        assertThrows(LoiKhongCoQuyen.class, () -> service.tim(
                new LocPhieuThu(null, null, null, null), null, 200));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.cacThangChonDuoc(YearMonth.of(2026, 12)));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.thangMoSan(YearMonth.of(2026, 12)));
        assertThrows(LoiKhongCoQuyen.class, () -> service.tim(1));
        assertThrows(LoiKhongCoQuyen.class, () -> service.ghiNhanDaIn(1));
        assertThrows(LoiKhongCoQuyen.class, service::kiemTraNguoiIn);
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.lyDoKhongHuy(phieuCua(2, true)));
        assertThrows(LoiKhongCoQuyen.class, () -> BienLaiService
                .kiemTraDuocIn(bienLai(BigDecimal.ONE, 0, false)));
        assertEquals(0, dao.soLanIn);
    }

    @Test
    void thangNayLuonChonDuocDuChuaCoPhieu() {
        assertEquals(List.of(YearMonth.of(2027, 1), YearMonth.of(2026, 11),
                YearMonth.of(2025, 12)), new BienLaiService(
                new BienLaiDaoGia()).cacThangChonDuoc(YearMonth.of(2027, 1)));
    }

    @Test
    void moSanThangGanNhatCoPhieu() {
        BienLaiService service = new BienLaiService(new BienLaiDaoGia());
        assertEquals(YearMonth.of(2026, 11),
                service.thangMoSan(YearMonth.of(2027, 1)));
        assertEquals(YearMonth.of(2025, 12),
                service.thangMoSan(YearMonth.of(2026, 10)));
        assertEquals(YearMonth.of(2025, 1),
                service.thangMoSan(YearMonth.of(2025, 1)));
    }

    /** Phiếu 0 đ không có biên lai nên không hiện nút "In biên lai". */
    @Test
    void chiPhieuCoThuTienMoiCoBienLai() {
        assertFalse(BienLaiService.coBienLai(new BigDecimal("0.00")));
        assertTrue(BienLaiService.coBienLai(BigDecimal.ONE));
    }

    private static final class BienLaiDaoGia implements BienLaiDao {
        private int soLanIn;
        private int nguoiVuaLap;

        @Override
        public List<BienLai> tim(LocPhieuThu loc, Integer sauId,
                int gioiHan) {
            return List.of();
        }

        @Override
        public List<BienLai> phieuVuaLap(int nguoiThuId, int gioiHan) {
            nguoiVuaLap = nguoiThuId;
            return List.of();
        }

        @Override
        public int dem(LocPhieuThu loc) {
            return 0;
        }

        @Override
        public List<YearMonth> cacThangCoPhieu() {
            return List.of(YearMonth.of(2026, 11), YearMonth.of(2025, 12));
        }

        @Override
        public Optional<BienLai> tim(int phieuId) {
            return Optional.empty();
        }

        @Override
        public void kiemTraNguoiIn(NguoiDung nguoi) {
        }

        @Override
        public int ghiNhanDaIn(int phieuId, NguoiDung nguoi) {
            return ++soLanIn;
        }
    }

    @Test
    void phieuToiVuaLapTheoNguoiDangNhap() {
        BienLaiDaoGia dao = new BienLaiDaoGia();
        BienLaiService service = new BienLaiService(dao);
        PhienDangNhap.batDau(new NguoiDung(7, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        service.phieuToiVuaLap(5);
        assertEquals(7, dao.nguoiVuaLap);
        PhienDangNhap.batDau(new NguoiDung(3, "khac", "Người dùng", null));
        assertThrows(LoiKhongCoQuyen.class, () -> service.phieuToiVuaLap(5));
    }

    private static BienLai bienLai(BigDecimal tong, int soLanIn,
            boolean daHuy) {
        return new BienLai(1, "PT-2026-00001", "A-101", "Lê Văn C",
                "TIEN_MAT",
                "Nguyễn Văn A", "Trần Thị B", 2, true,
                LocalDateTime.of(2026, 12, 14, 9, 0), tong, soLanIn, daHuy,
                null, null, null, List.of(), null);
    }

    @Test
    void lyDoKhongHuyTheoNgayVaNguoiLap() {
        BienLaiService service = new BienLaiService(new BienLaiDaoGia());

        assertEquals(Optional.empty(), service.lyDoKhongHuy(phieuCua(2,
                true)));
        assertEquals("Phiếu không lập trong hôm nay nên không thể hủy.", service
                .lyDoKhongHuy(phieuCua(2, false)).orElseThrow());
        assertEquals("Phiếu do người khác lập. Thủ quỹ chỉ có thể hủy phiếu do "
                + "mình lập.", service.lyDoKhongHuy(phieuCua(9, true))
                .orElseThrow());
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        assertEquals(Optional.empty(), service.lyDoKhongHuy(phieuCua(9,
                true)));
    }

    private static BienLai phieuCua(int nguoiThuId, boolean trongNgay) {
        return new BienLai(1, "PT-2026-00001", "A-101", "Lê Văn C",
                "TIEN_MAT", null, "Trần Thị B", nguoiThuId, trongNgay,
                LocalDateTime.of(2026, 12, 14, 9, 0), BigDecimal.ONE, 0,
                false, null, null, null, List.of(), null);
    }

    @Test
    void chiChoInPhieuCoTienKeCaDaHuy() {
        BienLaiService.kiemTraDuocIn(bienLai(new BigDecimal("1"), 0, false));
        assertThrows(IllegalArgumentException.class,
                () -> BienLaiService.kiemTraDuocIn(
                        bienLai(BigDecimal.ZERO, 0, false)));
        // US-014: phiếu đã hủy vẫn in được, biên lai ghi "ĐÃ HỦY".
        BienLaiService.kiemTraDuocIn(bienLai(new BigDecimal("1"), 0, true));
        assertEquals("Vui lòng chọn phiếu thu.", assertThrows(
                IllegalArgumentException.class,
                () -> BienLaiService.kiemTraDuocIn(null)).getMessage());
    }

    @Test
    void dongBatBuocGhiThangConDongGopThiKhong() {
        assertEquals("Phí dịch vụ – tháng 11/2026", new DongBienLai(
                "Phí dịch vụ", YearMonth.of(2026, 11), BigDecimal.ONE)
                .moTa());
        assertEquals("Quỹ khuyến học", new DongBienLai("Quỹ khuyến học",
                null, BigDecimal.ONE).moTa());
        assertEquals("Phí xe máy – tháng 11/2026 (2 xe)",
                new DongBienLai("Phí xe máy", YearMonth.of(2026, 11),
                        BigDecimal.valueOf(140000), 2,
                        CachTinhPhi.THEO_XE_MAY).moTa());
    }

    @Test
    void demMoiLanInSauKhiInThanhCong() {
        BienLaiDaoGia dao = new BienLaiDaoGia();
        BienLaiService service = new BienLaiService(dao);

        assertEquals(1, service.ghiNhanDaIn(1));
        assertEquals(2, service.ghiNhanDaIn(1));
    }
}
