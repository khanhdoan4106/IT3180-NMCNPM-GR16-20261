package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.DongBienLai;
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

        assertThrows(LoiKhongCoQuyen.class, service::danhSachMoiNhat);
        assertThrows(LoiKhongCoQuyen.class, () -> service.tim(1));
        assertThrows(LoiKhongCoQuyen.class, () -> service.ghiNhanDaIn(1));
        assertThrows(LoiKhongCoQuyen.class, service::kiemTraNguoiIn);
        assertThrows(LoiKhongCoQuyen.class, () -> BienLaiService
                .kiemTraDuocIn(bienLai(BigDecimal.ONE, 0, false)));
        assertEquals(0, dao.soLanIn);
    }

    private static final class BienLaiDaoGia implements BienLaiDao {
        private int soLanIn;

        @Override
        public List<BienLai> danhSachMoiNhat() {
            return List.of();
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

    private static BienLai bienLai(BigDecimal tong, int soLanIn,
            boolean daHuy) {
        return new BienLai(1, "PT-2026-00001", "A-101", "Lê Văn C",
                "TIEN_MAT",
                "Nguyễn Văn A", "Trần Thị B",
                LocalDateTime.of(2026, 12, 14, 9, 0), tong, soLanIn, daHuy,
                List.of());
    }

    @Test
    void chiChoInPhieuConHieuLucCoTien() {
        BienLaiService.kiemTraDuocIn(bienLai(new BigDecimal("1"), 0, false));
        assertThrows(IllegalArgumentException.class,
                () -> BienLaiService.kiemTraDuocIn(
                        bienLai(BigDecimal.ZERO, 0, false)));
        assertThrows(IllegalArgumentException.class,
                () -> BienLaiService.kiemTraDuocIn(
                        bienLai(new BigDecimal("1"), 0, true)));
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
    }

    @Test
    void demMoiLanInSauKhiInThanhCong() {
        BienLaiDaoGia dao = new BienLaiDaoGia();
        BienLaiService service = new BienLaiService(dao);

        assertEquals(1, service.ghiNhanDaIn(1));
        assertEquals(2, service.ghiNhanDaIn(1));
    }
}
