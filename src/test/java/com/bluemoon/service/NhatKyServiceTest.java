package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.TraCuuNhatKyDao;
import com.bluemoon.model.LocNhatKy;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.VaiTro;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử quyền và bộ lọc nhật ký, không cần MySQL. */
class NhatKyServiceTest {

    private static final LocNhatKy LOC =
            LocNhatKy.macDinh(LocalDate.of(2027, 1, 5));

    private final NhatKyDaoGia dao = new NhatKyDaoGia();
    private final NhatKyService service = new NhatKyService(dao);

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    /** DAO giả nhớ bộ lọc được yêu cầu. */
    private static final class NhatKyDaoGia implements TraCuuNhatKyDao {
        private LocNhatKy loc;

        @Override
        public List<NhatKy> tim(LocNhatKy loc, Integer sauId, int gioiHan) {
            this.loc = loc;
            return List.of();
        }

        @Override
        public int dem(LocNhatKy loc) {
            return 1350;
        }

        @Override
        public List<String> cacNguoiThucHien() {
            return List.of("admin");
        }
    }

    @Test
    void macDinhLaBaMuoiNgayGanNhatQuaCaNamMoi() {
        assertEquals(LocalDate.of(2026, 12, 7), LOC.tuNgay());
        assertEquals(LocalDate.of(2027, 1, 5), LOC.denNgay());
    }

    @Test
    void quanTriVienXemDuocKemTongSoDong() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));

        assertEquals(1350, service.tim(LOC, null, 200).tong());
        assertEquals(LOC, dao.loc);
        assertEquals(List.of("admin"), service.cacNguoiThucHien());
    }

    @Test
    void khoangNgayNguocBiTuChoi() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
        LocalDate ngay = LocalDate.of(2026, 12, 24);

        assertEquals(NhatKyService.LOI_KHOANG_NGAY, assertThrows(
                IllegalArgumentException.class, () -> service.tim(
                        new LocNhatKy(ngay, ngay.minusDays(1), null, null,
                                null), null, 200)).getMessage());
        assertNull(dao.loc);
    }

    @Test
    void thuQuyKhongDuocXemNhatKy() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.tim(LOC, null, 200));
        assertThrows(LoiKhongCoQuyen.class, service::cacNguoiThucHien);
        assertNull(dao.loc);
    }

    @Test
    void chuaDangNhapKhongDuocXemNhatKy() {
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.tim(LOC, null, 200));
        assertNull(dao.loc);
    }
}
