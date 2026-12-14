package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.NoDongDao;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử nghiệp vụ lọc hộ nợ đọng (US-017). */
class NoDongServiceTest {

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void ac048_ac049_chiLayHoNoTuBaThangDaChot() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        HoNoDong ho = new HoNoDong(2, "A-101", "Nguyễn Văn A", 3,
                new BigDecimal("450000"), true);
        DaoGia dao = new DaoGia(List.of(ho));

        assertEquals(List.of(ho),
                new NoDongService(dao).danhSachNoDong());
        assertEquals(3, dao.soThangToiThieu);
    }

    @Test
    void thuQuyKhongDuocXemNoDong() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        DaoGia dao = new DaoGia(List.of());

        assertThrows(LoiKhongCoQuyen.class,
                () -> new NoDongService(dao).danhSachNoDong());
        assertEquals(0, dao.soLanGoi);
    }

    @Test
    void chuaDangNhapBiTuChoi() {
        DaoGia dao = new DaoGia(List.of());

        assertThrows(LoiKhongCoQuyen.class,
                () -> new NoDongService(dao).danhSachNoDong());
        assertEquals(0, dao.soLanGoi);
    }

    private static final class DaoGia implements NoDongDao {

        private final List<HoNoDong> ketQua;
        private int soThangToiThieu;
        private int soLanGoi;

        DaoGia(List<HoNoDong> ketQua) {
            this.ketQua = ketQua;
        }

        @Override
        public List<HoNoDong> danhSachNoTu(int soThangToiThieu) {
            this.soThangToiThieu = soThangToiThieu;
            soLanGoi++;
            return ketQua;
        }
    }
}
