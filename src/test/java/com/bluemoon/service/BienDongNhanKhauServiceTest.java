package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.BienDongNhanKhauDao;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử nghiệp vụ và phân quyền lịch sử biến động (US-027). */
class BienDongNhanKhauServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(1, "admin",
            "Quản trị viên", VaiTro.QUAN_TRI);
    private static final NguoiDung THU_QUY = new NguoiDung(2, "thuquy",
            "Thủ quỹ", VaiTro.THU_QUY);

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    private static final class DaoGia implements BienDongNhanKhauDao {
        private final List<BienDongNhanKhau> duLieu;
        private int hoIdDaGoi;

        DaoGia(List<BienDongNhanKhau> duLieu) {
            this.duLieu = duLieu;
        }

        @Override
        public void suaNgayChuyenDen(Connection ketNoi, int hoId,
                LocalDate ngayCu, LocalDate ngayMoi) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void ghi(Connection ketNoi, int hoId, int nhanKhauId,
                LoaiBienDong loai, LocalDate ngay, String ghiChu,
                int nguoiGhiId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void suaDotTamTru(Connection ketNoi, int nhanKhauId,
                LoaiBienDong loaiCu, LocalDate ngayCu, LoaiBienDong loaiMoi,
                LocalDate ngayMoi, String ghiChu) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<BienDongNhanKhau> layTheoHo(int hoId) {
            this.hoIdDaGoi = hoId;
            return duLieu;
        }
    }

    @Test
    void quanTriVienXemDuocLichSuTheoHo() {
        PhienDangNhap.batDau(QUAN_TRI);
        DaoGia dao = new DaoGia(List.of());
        BienDongNhanKhauService service = new BienDongNhanKhauService(dao);

        assertEquals(List.of(), service.layTheoHo(5));
        assertEquals(5, dao.hoIdDaGoi);
    }

    @Test
    void hoIdKhongHopLe_BaoLoi() {
        PhienDangNhap.batDau(QUAN_TRI);
        BienDongNhanKhauService service =
                new BienDongNhanKhauService(new DaoGia(List.of()));

        assertThrows(IllegalArgumentException.class,
                () -> service.layTheoHo(0));
    }

    @Test
    void thuQuyKhongDuocXemLichSu() {
        PhienDangNhap.batDau(THU_QUY);
        DaoGia dao = new DaoGia(List.of());
        BienDongNhanKhauService service = new BienDongNhanKhauService(dao);

        assertThrows(LoiKhongCoQuyen.class, () -> service.layTheoHo(1));
        assertEquals(0, dao.hoIdDaGoi);
    }
}