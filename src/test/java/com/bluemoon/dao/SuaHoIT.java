package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.PhienKiemThu;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Sửa thông tin hộ trên MySQL thật (US-028, AC-080..AC-083). */
class SuaHoIT {

    private static final LocalDate NGAY_DEN = LocalDate.of(2026, 11, 1);

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final HoGiaDinhDaoJdbc dao = new HoGiaDinhDaoJdbc(nguon);
    private NguoiDung quanTri;
    private int hoId;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        hoId = dao.themHoGiaDinh(new YeuCauThemHo("A-101",
                LoaiCanHo.CAN_HO, 1, new BigDecimal("75.50"), null,
                NGAY_DEN, "Nguyễn Văn A", LocalDate.of(1990, 1, 1), "NAM",
                "001090000001"), quanTri);
    }

    private YeuCauSuaHo sua(LoaiCanHo loai, int tang, String dienTich,
            String dienThoai, LocalDate ngay) {
        return new YeuCauSuaHo(hoId, loai, tang, new BigDecimal(dienTich),
                dienThoai, ngay);
    }

    @Test
    void ac080_ac083_capNhatVaGhiMotDongNhatKy() throws SQLException {
        assertTrue(dao.suaHo(sua(LoaiCanHo.PENTHOUSE, 13, "80.5",
                "0912345678", NGAY_DEN.minusDays(1)), quanTri));

        HoGiaDinh ho = dao.layDanhSachDangO().get(0);
        assertEquals("A-101", ho.maCanHo());
        assertEquals(LoaiCanHo.PENTHOUSE, ho.loaiCanHo());
        assertEquals(13, ho.tang());
        assertEquals(new BigDecimal("80.50"), ho.dienTich());
        assertEquals("0912345678", ho.soDienThoai());
        assertEquals(NGAY_DEN.minusDays(1), ho.ngayChuyenDen());

        List<NhatKy> nhatKy = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(5);
        assertEquals(2, nhatKy.size()); // thêm hộ + sửa hộ
        assertEquals(ThaoTac.SUA_HO, nhatKy.get(0).thaoTac());
        assertEquals("Hộ A-101", nhatKy.get(0).doiTuong());
        assertEquals("Loại căn hộ: " + LoaiCanHo.CAN_HO.getNhan() + " → "
                + LoaiCanHo.PENTHOUSE.getNhan() + "; Tầng: 1 → 13; "
                + "Diện tích: 75,50 m² → 80,50 m²; "
                + "Số điện thoại: (trống) → 0912345678; "
                + "Ngày chuyển đến: 01/11/2026 → 31/10/2026",
                nhatKy.get(0).noiDung());
    }

    /**
     * Giả định 60: dòng chuyển đến cùng hộ đổi ngày theo hộ; người vào hộ
     * ngày khác và hộ khác giữ nguyên.
     */
    @Test
    void doiNgayChuyenDenThiLichSuDoiTheo() throws SQLException {
        int hoKhac = dao.themHoGiaDinh(new YeuCauThemHo("A-102",
                LoaiCanHo.CAN_HO, 1, new BigDecimal("60"), null,
                NGAY_DEN, "Trần Thị B", LocalDate.of(1990, 1, 1), "NU",
                "001190000002"), quanTri);
        themNguoi("Đi cùng hộ", NGAY_DEN);
        themNguoi("Vào sau", NGAY_DEN.plusDays(9));
        BienDongNhanKhauDaoJdbc lichSu = new BienDongNhanKhauDaoJdbc(nguon);
        List<BienDongNhanKhau> truoc = lichSu.layTheoHo(hoId);
        LocalDate ngayMoi = NGAY_DEN.minusDays(20);

        assertTrue(dao.suaHo(sua(LoaiCanHo.CAN_HO, 1, "75.5", null,
                ngayMoi), quanTri));

        List<BienDongNhanKhau> sau = lichSu.layTheoHo(hoId);
        assertEquals(3, sau.size()); // không thêm dòng mới
        assertEquals(Map.of("Nguyễn Văn A", ngayMoi, "Đi cùng hộ", ngayMoi,
                "Vào sau", NGAY_DEN.plusDays(9)), ngayTheoTen(sau));
        assertEquals(truoc.stream().map(BienDongNhanKhau::thoiDiem).sorted()
                .toList(), sau.stream().map(BienDongNhanKhau::thoiDiem)
                .sorted().toList());
        assertEquals(Map.of("Trần Thị B", NGAY_DEN),
                ngayTheoTen(lichSu.layTheoHo(hoKhac)));
        assertEquals("Ngày chuyển đến: 01/11/2026 → 12/10/2026",
                new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0)
                        .noiDung());
    }

    /** Hộ cũ có ngày sai sẵn vẫn sửa được trường khác (giả định 94). */
    @Test
    void chiChanNgayTruocNgaySinhKhiDoiNgay() throws SQLException {
        LocalDate sinh = LocalDate.of(1990, 1, 1);
        assertTrue(dao.doiNgayDenTruocNgaySinhChuHo(hoId,
                sinh.minusDays(1)));
        assertFalse(dao.doiNgayDenTruocNgaySinhChuHo(hoId, sinh));

        LocalDate saiSan = LocalDate.of(1985, 5, 5);
        chay("UPDATE ho_gia_dinh SET ngay_chuyen_den = '" + saiSan
                + "' WHERE id = " + hoId);
        PhienKiemThu.batDau(quanTri);
        try {
            HoGiaDinhService service = new HoGiaDinhService(dao);
            assertTrue(service.suaHoGiaDinh(sua(LoaiCanHo.CAN_HO, 2,
                    "75.5", null, saiSan)));
            assertThrows(LoiNhapLieu.class, () -> service.suaHoGiaDinh(
                    sua(LoaiCanHo.CAN_HO, 3, "75.5", null,
                            saiSan.plusDays(1))));
            assertEquals(2, dao.layDanhSachDangO().get(0).tang());
            assertTrue(service.suaHoGiaDinh(sua(LoaiCanHo.CAN_HO, 2,
                    "75.5", null, NGAY_DEN)));
        } finally {
            PhienDangNhap.ketThuc();
        }
    }

    private void themNguoi(String ten, LocalDate ngay) throws SQLException {
        chay("INSERT INTO nhan_khau (ho_id, ho_ten, ngay_sinh, gioi_tinh, "
                + "quan_he, loai_cu_tru) VALUES (" + hoId + ", '" + ten
                + "', '2020-01-01', 'NAM', 'CON', 'THUONG_TRU')");
        chay("INSERT INTO bien_dong_nhan_khau (ho_id, nhan_khau_id, loai, "
                + "ngay, nguoi_ghi) SELECT ho_id, id, 'CHUYEN_DEN', '" + ngay
                + "', " + quanTri.id() + " FROM nhan_khau WHERE ho_ten = '"
                + ten + "'");
    }

    private static Map<String, LocalDate> ngayTheoTen(
            List<BienDongNhanKhau> ds) {
        return ds.stream().collect(Collectors.toMap(
                BienDongNhanKhau::hoTen, BienDongNhanKhau::ngay));
    }

    @Test
    void khongThayDoiThiKhongGhiNhatKy() throws SQLException {
        assertFalse(dao.suaHo(sua(LoaiCanHo.CAN_HO, 1, "75.5", null,
                NGAY_DEN), quanTri));
        assertEquals(1, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void ac082_thangDaChotGiuNguyenSoTien() throws SQLException {
        assertEquals(Optional.empty(), dao.thangChotGanNhat(hoId));
        for (String thang : List.of("2026-10-01", "2026-11-01")) {
            chay("INSERT INTO dot_thu (thang, nguoi_chot) VALUES ('" + thang
                    + "', " + quanTri.id() + ")");
        }
        chay("INSERT INTO khoan_phi (ten, loai, cach_tinh, don_gia, tu_ngay)"
                + " VALUES ('Phí dịch vụ', 'BAT_BUOC', 'THEO_DIEN_TICH', "
                + "5000, '2026-01-01')");
        chay("INSERT INTO phai_nop (dot_thu_id, ho_id, khoan_phi_id, "
                + "dien_tich, don_gia, so_tien_goc, so_tien) SELECT d.id, "
                + hoId + ", k.id, 75.50, 5000, 377500, 377500 "
                + "FROM dot_thu d, khoan_phi k");
        assertEquals(Optional.of(YearMonth.of(2026, 11)),
                dao.thangChotGanNhat(hoId));

        assertTrue(dao.suaHo(sua(LoaiCanHo.CAN_HO, 1, "100", null,
                NGAY_DEN), quanTri));

        assertEquals(2, dem("SELECT COUNT(*) FROM phai_nop WHERE "
                + "so_tien = 377500 AND so_tien_goc = 377500 "
                + "AND dien_tich = 75.50"));
    }

    @Test
    void ghiNhatKyLoiThiRollback() throws SQLException {
        NhatKyDao nhatKyLoi = new NhatKyDao() {
            @Override
            public void ghi(Connection ketNoi, int taiKhoanId,
                    ThaoTac thaoTac, String doiTuong, String noiDung)
                    throws SQLException {
                throw new SQLException("Lỗi giả lập khi ghi nhật ký.");
            }

            @Override
            public List<NhatKy> danhSachMoiNhat(int gioiHan) {
                return List.of();
            }
        };

        assertThrows(LoiCsdl.class, () -> new HoGiaDinhDaoJdbc(nguon,
                nhatKyLoi).suaHo(sua(LoaiCanHo.CAN_HO, 9, "80", null,
                        NGAY_DEN.minusDays(1)), quanTri));

        assertEquals(1, dao.layDanhSachDangO().get(0).tang());
        assertEquals(NGAY_DEN,
                dao.layDanhSachDangO().get(0).ngayChuyenDen());
        assertEquals(Map.of("Nguyễn Văn A", NGAY_DEN), ngayTheoTen(
                new BienDongNhanKhauDaoJdbc(nguon).layTheoHo(hoId)));
        assertEquals(1, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void hoDaChuyenDiHoacKhongCoThiTuChoi() throws SQLException {
        dao.chuyenDi(hoId, quanTri);
        int nhatKyTruoc = dem("SELECT COUNT(*) FROM nhat_ky");

        IllegalArgumentException loi = assertThrows(
                IllegalArgumentException.class, () -> dao.suaHo(
                        sua(LoaiCanHo.CAN_HO, 9, "80", null, NGAY_DEN),
                        quanTri));
        assertEquals("Hộ A-101 đã chuyển đi trước đó.", loi.getMessage());
        assertThrows(IllegalArgumentException.class, () -> dao.suaHo(
                new YeuCauSuaHo(hoId + 1000, LoaiCanHo.CAN_HO, 9,
                        BigDecimal.TEN, null, NGAY_DEN), quanTri));

        assertEquals(1, dao.layDanhSachDaChuyenDi().get(0).tang());
        assertEquals(nhatKyTruoc, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    private void chay(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate(sql);
        }
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement();
                ResultSet kq = lenh.executeQuery(sql)) {
            kq.next();
            return kq.getInt(1);
        }
    }
}
