package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.model.KhoanThuHo;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.ThuHoService;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử tích hợp MySQL cho nhập thu hộ CSV (US-025 phần 1: AC-110 –
 * AC-113, AC-115).
 */
class ThuHoDaoJdbcIT {

    private static final YearMonth KY_12 = YearMonth.of(2026, 12);
    private static final Path TEP_MAU =
            Path.of("src/test/resources/thu-ho/thu-ho-mau.csv");

    private NguonKetNoi nguon;
    private NguoiDung quanTri;
    private int hoK01;
    private int hoA0601;

    @BeforeEach
    void dungCsdl() throws Exception {
        CsdlKiemThu.dungLaiBang();
        nguon = CsdlKiemThu.nguonUngDung();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        hoK01 = chenHo("K01", "35.00");
        hoA0601 = chenHo("A0601", "75.50");
        chenHo("A1205", "92.00");
        chenHo("PH01", "250.00");
        chenKhoanThuHo();
        chenDotThu(LocalDate.of(2026, 12, 1));
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void ac110To113NhapTepMau_GhiPhaiNopVaNhatKyVaPhatHienTrung()
            throws SQLException {
        PhienKiemThu.batDau(quanTri);
        ThuHoDaoJdbc dao = new ThuHoDaoJdbc(nguon);
        ThuHoService service = new ThuHoService(
                new HoGiaDinhDaoJdbc(nguon), new DotThuDaoJdbc(nguon), dao);

        var xemTruoc = service.xemTruoc(TEP_MAU);
        assertTrue(xemTruoc.nhapDuoc());
        assertEquals(0, dem("SELECT COUNT(*) FROM phai_nop"));

        KetQuaNhapThuHo kq = service.nhap(xemTruoc);
        assertEquals(6, kq.soKhoan());
        assertEquals(0, new BigDecimal("3481000").compareTo(kq.tongTien()));
        assertEquals(6, dem("SELECT COUNT(*) FROM phai_nop "
                + "WHERE don_gia = so_tien AND so_tien = so_tien_goc "
                + "AND so_luong = 1"));

        Set<ThuHoDao.KhoaThuHo> daCo = dao.daNhap(KY_12);
        assertEquals(6, daCo.size());
        assertTrue(daCo.contains(
                new ThuHoDao.KhoaThuHo(hoK01, LoaiDichVuThuHo.DIEN)));
        assertTrue(daCo.contains(
                new ThuHoDao.KhoaThuHo(hoA0601, LoaiDichVuThuHo.INTERNET)));

        List<KyThuHo> cacKy = service.cacKyDaNhap();
        assertEquals("Thu hộ tiền điện", cacKy.get(0).tenKhoan());
        assertEquals(KY_12, cacKy.get(0).ky());
        assertEquals(6, cacKy.stream().mapToInt(KyThuHo::soHo).sum());
        assertEquals(0, kq.tongTien().compareTo(cacKy.stream()
                .map(KyThuHo::tongTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        assertEquals(0, cacKy.get(0).daThu().signum());

        List<NhatKy> nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(5);
        assertEquals(ThaoTac.NHAP_THU_HO, nk.get(0).thaoTac());
        assertTrue(nk.get(0).doiTuong().contains("thu-ho-mau.csv"));
        assertTrue(nk.get(0).noiDung().contains("6 khoản"));
        assertTrue(nk.get(0).noiDung().contains("3.481.000 đ"));

        // AC-112: nhập lại cùng tệp bị báo trùng ở cả 6 dòng, không ghi đè.
        var xemLai = service.xemTruoc(TEP_MAU);
        assertEquals(6, xemLai.soDongLoi());
        assertThrows(LoiNghiepVu.class, () -> service.nhap(xemLai));
        assertEquals(6, dem("SELECT COUNT(*) FROM phai_nop"));
    }

    @Test
    void ac113LoiGhiNhatKy_HoanTacToanBoPhaiNop() throws SQLException {
        NhatKyDao nhatKyLoi = new NhatKyDao() {
            @Override
            public void ghi(Connection kn, int taiKhoanId, ThaoTac thaoTac,
                    String doiTuong, String noiDung) throws SQLException {
                throw new SQLException("Lỗi nhật ký giả lập");
            }

            @Override
            public List<NhatKy> danhSachMoiNhat(int gioiHan) {
                return List.of();
            }
        };
        ThuHoDaoJdbc daoLoi = new ThuHoDaoJdbc(nguon, nhatKyLoi);
        List<KhoanThuHo> ds = List.of(
                new KhoanThuHo(hoK01, "K01", LoaiDichVuThuHo.DIEN,
                        KY_12, new BigDecimal("865000")),
                new KhoanThuHo(hoA0601, "A0601", LoaiDichVuThuHo.NUOC,
                        KY_12, new BigDecimal("118000")));

        assertThrows(LoiCsdl.class,
                () -> daoLoi.nhap(ds, "test-rollback.csv", quanTri));
        assertEquals(0, dem("SELECT COUNT(*) FROM phai_nop"));
    }

    @Test
    void ac115SuaSoTienKhoanThuHoChuaThuVaChanSauKhiThu() throws SQLException {
        PhienKiemThu.batDau(quanTri);
        ThuHoDaoJdbc thuHoDao = new ThuHoDaoJdbc(nguon);
        thuHoDao.nhap(List.of(new KhoanThuHo(
                hoA0601, "A0601", LoaiDichVuThuHo.DIEN,
                KY_12, new BigDecimal("452000"))), "dien.csv", quanTri);

        PhaiNopDaoJdbc phaiNopDao = new PhaiNopDaoJdbc(nguon);
        List<PhaiNop> ds = phaiNopDao.danhSachTheoThang(KY_12.atDay(1));
        assertEquals(1, ds.size());
        PhaiNop pn = ds.get(0);

        ChotCongNoService chotService = new ChotCongNoService(
                new HoGiaDinhDaoJdbc(nguon), new KhoanPhiDaoJdbc(nguon),
                new PhuongTienDaoJdbc(nguon), new DotThuDaoJdbc(nguon),
                phaiNopDao);
        PhaiNop sauSua = chotService.suaSoTien(
                pn.id(), new BigDecimal("420000"), "Sửa theo hóa đơn điện lực");
        assertEquals(0, new BigDecimal("420000").compareTo(sauSua.soTien()));
        assertEquals(0, new BigDecimal("452000").compareTo(sauSua.soTienGoc()));

        new PhieuThuDaoJdbc(nguon).lapPhieu(new YeuCauLapPhieu(
                hoA0601,
                List.of(DongPhieuThu.khoanPhaiNop(
                        pn.khoanPhiId(), pn.id(), new BigDecimal("420000"))),
                HinhThucThanhToan.TIEN_MAT, "Chủ hộ A0601", null), quanTri);

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> chotService.suaSoTien(
                        pn.id(), new BigDecimal("400000"), "Thử sửa lại"));
        assertTrue(loi.getMessage().contains("hủy phiếu thu"));
    }

    private int chenHo(String maCanHo, String dienTich) throws SQLException {
        String sql = "INSERT INTO ho_gia_dinh "
                + "(ma_can_ho, loai_can_ho, tang, dien_tich, ngay_chuyen_den) "
                + "VALUES (?, 'CAN_HO', 6, ?, '2026-01-01')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, maCanHo);
            ps.setBigDecimal(2, new BigDecimal(dienTich));
            ps.executeUpdate();
            try (ResultSet kq = ps.getGeneratedKeys()) {
                kq.next();
                return kq.getInt(1);
            }
        }
    }

    private void chenKhoanThuHo() throws SQLException {
        String sql = "INSERT INTO khoan_phi "
                + "(ten, loai, cach_tinh, don_gia, tu_ngay) "
                + "VALUES (?, 'BAT_BUOC', 'THU_HO', NULL, '2026-01-01')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            for (LoaiDichVuThuHo dv : LoaiDichVuThuHo.values()) {
                ps.setString(1, dv.getTenKhoanThu());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void chenDotThu(LocalDate thang) throws SQLException {
        String sql = "INSERT INTO dot_thu (thang, nguoi_chot) VALUES (?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(thang));
            ps.setInt(2, quanTri.id());
            ps.executeUpdate();
        }
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement st = kn.createStatement();
                ResultSet kq = st.executeQuery(sql)) {
            kq.next();
            return kq.getInt(1);
        }
    }
}
