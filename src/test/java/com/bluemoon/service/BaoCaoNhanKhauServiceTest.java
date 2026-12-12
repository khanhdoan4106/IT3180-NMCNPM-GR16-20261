package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.BaoCaoNhanKhauDao;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BaoCaoNhanKhauServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);

    private static final LocalDate NGAY = LocalDate.of(2026, 12, 3);

    @BeforeEach
    void dangNhapQuanTriVien() {
        PhienDangNhap.batDau(QUAN_TRI);
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void lapBaoCao_TraVeDanhSachTheoNgayDuocChon() {
        DongBaoCaoNhanKhau dong = new DongBaoCaoNhanKhau(
                "Nguyễn Văn A", LocalDate.of(1990, 1, 2), "012345678901",
                "A-101", NGAY.minusDays(1), NGAY.plusDays(2),
                "Công tác", "Hải Phòng");
        BaoCaoNhanKhauService service =
                new BaoCaoNhanKhauService(dao(List.of(dong), List.of()));

        assertEquals(List.of(dong), service.lapBaoCao(NGAY));
    }

    @Test
    void ac098_lapDanhSachTamTruTheoNgayDuocChon() {
        DongBaoCaoNhanKhau dong = new DongBaoCaoNhanKhau(
                "Nguyễn Văn B", LocalDate.of(1990, 1, 2), "012345678902",
                "A-102", NGAY, NGAY, null, null, "Nam Định", "TT-1");
        BaoCaoNhanKhauService service =
                new BaoCaoNhanKhauService(dao(List.of(), List.of(dong)));

        assertEquals(List.of(dong), service.lapDanhSachTamTru(NGAY));
    }

    /** DAO giả: trả về đúng danh sách, kiểm ngày được chuyển xuống. */
    private static BaoCaoNhanKhauDao dao(List<DongBaoCaoNhanKhau> vang,
            List<DongBaoCaoNhanKhau> tru) {
        return new BaoCaoNhanKhauDao() {
            @Override
            public List<DongBaoCaoNhanKhau> layDanhSachTamVang(
                    LocalDate ngay) {
                assertEquals(NGAY, ngay);
                return vang;
            }

            @Override
            public List<DongBaoCaoNhanKhau> layDanhSachTamTru(
                    LocalDate ngay) {
                assertEquals(NGAY, ngay);
                return tru;
            }
        };
    }

    @Test
    void lapBaoCao_KhongCoDuLieu_TraVeDanhSachRong() {
        BaoCaoNhanKhauService service =
                new BaoCaoNhanKhauService(dao(List.of(), List.of()));

        assertEquals(List.of(), service.lapBaoCao(NGAY));
    }

    @Test
    void lapBaoCao_ThieuNgay_BaoLoi() {
        BaoCaoNhanKhauService service =
                new BaoCaoNhanKhauService(dao(List.of(), List.of()));

        assertEquals("Vui lòng chọn ngày báo cáo.",
                assertThrows(IllegalArgumentException.class,
                        () -> service.lapBaoCao(null)).getMessage());
    }

    @Test
    void thuQuyKhongDuocLapBaoCao() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        BaoCaoNhanKhauService service =
                new BaoCaoNhanKhauService(dao(List.of(), List.of()));

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.lapBaoCao(NGAY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.lapDanhSachTamTru(NGAY));
    }

    @Test
    void chuaDangNhapKhongDuocLapBaoCao() {
        PhienDangNhap.ketThuc();
        BaoCaoNhanKhauService service =
                new BaoCaoNhanKhauService(dao(List.of(), List.of()));

        assertThrows(LoiKhongCoQuyen.class,
                () -> service.lapBaoCao(NGAY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.lapDanhSachTamTru(NGAY));
    }
}
