package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThongKeCongNoThang;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử tích hợp MySQL tách tiền thu hộ khỏi số thu (US-025 phần 2). */
class ThuHoTachSoThuIT {

    private NguonKetNoi nguon;
    private NguoiDung quanTri;
    private int hoAId;
    private int hoBId;
    private int phiQlId;
    private int tienDienId;
    private int tienNuocId;

    @BeforeEach
    void dungCsdl() throws Exception {
        CsdlKiemThu.dungLaiBang();
        nguon = CsdlKiemThu.nguonUngDung();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        hoAId = chenHo("A0601");
        hoBId = chenHo("A0602");
        chenChuHo(hoAId, "Nguyễn Văn An");
        chenChuHo(hoBId, "Trần Thị Bình");
        phiQlId = chenKhoanPhi("Phí quản lý", "THEO_DIEN_TICH",
                new BigDecimal("7000.00"));
        tienDienId = chenKhoanPhi("Tiền điện", "THU_HO", null);
        tienNuocId = chenKhoanPhi("Tiền nước", "THU_HO", null);
    }

    @Test
    void thongKeVaBaoCaoThu_LoaiTienThuHoKeCaPhieuGop() throws SQLException {
        int dot12 = chenDotThu(LocalDate.of(2026, 12, 1));
        int pnQlA = chenPhaiNop(dot12, hoAId, phiQlId,
                new BigDecimal("500000"));
        int pnDienA = chenPhaiNop(dot12, hoAId, tienDienId,
                new BigDecimal("400000"));
        int pnNuocA = chenPhaiNop(dot12, hoAId, tienNuocId,
                new BigDecimal("100000"));
        int pnDienB = chenPhaiNop(dot12, hoBId, tienDienId,
                new BigDecimal("200000"));

        LocalDateTime t1 = LocalDateTime.of(2026, 12, 10, 9, 0);
        int phieuGop = chenPhieuThu(2026, 1, hoAId,
                new BigDecimal("1000000"), t1, false);
        chenChiTietPhieu(phieuGop, phiQlId, pnQlA,
                new BigDecimal("500000"), true);
        chenChiTietPhieu(phieuGop, tienDienId, pnDienA,
                new BigDecimal("400000"), true);
        chenChiTietPhieu(phieuGop, tienNuocId, pnNuocA,
                new BigDecimal("100000"), true);

        int phieuChiThuHo = chenPhieuThu(2026, 2, hoBId,
                new BigDecimal("200000"), t1.plusHours(1), false);
        chenChiTietPhieu(phieuChiThuHo, tienDienId, pnDienB,
                new BigDecimal("200000"), true);

        ThongKeDaoJdbc tkDao = new ThongKeDaoJdbc(nguon);
        BigDecimal tongThang = tkDao.tongThu(
                LocalDateTime.of(2026, 12, 1, 0, 0),
                LocalDateTime.of(2027, 1, 1, 0, 0));
        assertEquals(0, new BigDecimal("500000").compareTo(tongThang));

        List<ThongKeCongNoThang> congNo = tkDao.congNoTheoThang(
                YearMonth.of(2026, 12), YearMonth.of(2027, 1));
        assertEquals(1, congNo.size());
        assertEquals(0, new BigDecimal("500000")
                .compareTo(congNo.get(0).tongPhaiNop()));
        assertEquals(0, new BigDecimal("500000")
                .compareTo(congNo.get(0).thuDungHan()));
        assertEquals(0, BigDecimal.ZERO.compareTo(congNo.get(0).conNo()));

        ThongKeKhoanThuDaoJdbc tkKhoanDao = new ThongKeKhoanThuDaoJdbc(nguon);
        assertTrue(tkKhoanDao.cacThangDaChot(tienDienId).isEmpty());
        assertEquals(0, BigDecimal.ZERO.compareTo(
                tkKhoanDao.tongThu(tienDienId, YearMonth.of(2026, 12))));
        assertEquals(0, new BigDecimal("500000").compareTo(
                tkKhoanDao.tongThu(phiQlId, YearMonth.of(2026, 12))));

        List<ChiTietBaoCaoThu> chiTiet = new BaoCaoThuDaoJdbc(nguon)
                .layDuLieuTheoThang(YearMonth.of(2026, 12));
        assertEquals(4, chiTiet.size());
        BigDecimal tongChungCu = chiTiet.stream()
                .filter(d -> !d.laThuHo())
                .map(ChiTietBaoCaoThu::soTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tongThuHo = chiTiet.stream()
                .filter(ChiTietBaoCaoThu::laThuHo)
                .map(ChiTietBaoCaoThu::soTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("500000").compareTo(tongChungCu));
        assertEquals(0, new BigDecimal("700000").compareTo(tongThuHo));
    }

    @Test
    void noDong_TinhCaThuHoKhoiPhucKhiHuyPhieuVaTachRoCotThuHo()
            throws SQLException {
        int dot10 = chenDotThu(LocalDate.of(2026, 10, 1));
        int dot11 = chenDotThu(LocalDate.of(2026, 11, 1));
        int dot12 = chenDotThu(LocalDate.of(2026, 12, 1));

        chenPhaiNop(dot10, hoAId, phiQlId, new BigDecimal("500000"));
        chenPhaiNop(dot11, hoAId, phiQlId, new BigDecimal("500000"));
        chenPhaiNop(dot11, hoAId, tienDienId, new BigDecimal("300000"));
        int pnQl12 = chenPhaiNop(dot12, hoAId, phiQlId,
                new BigDecimal("500000"));
        int pnNuoc12 = chenPhaiNop(dot12, hoAId, tienNuocId,
                new BigDecimal("150000"));

        LocalDateTime tThu = LocalDateTime.of(2026, 12, 5, 10, 0);
        int phieuQl12 = chenPhieuThu(2026, 1, hoAId,
                new BigDecimal("500000"), tThu, false);
        chenChiTietPhieu(phieuQl12, phiQlId, pnQl12,
                new BigDecimal("500000"), true);

        int phieuHuy = chenPhieuThu(2026, 2, hoAId,
                new BigDecimal("150000"), tThu.plusHours(1), true);
        chenChiTietPhieu(phieuHuy, tienNuocId, pnNuoc12,
                new BigDecimal("150000"), false);

        List<HoNoDong> ds = new NoDongDaoJdbc(nguon).danhSachNoTu(3);
        assertEquals(1, ds.size());
        assertEquals("A0601", ds.get(0).maCanHo());
        assertEquals(3, ds.get(0).soThangNo());
        assertEquals(0, new BigDecimal("1450000")
                .compareTo(ds.get(0).tongTienNo()));
        assertEquals(0, new BigDecimal("450000")
                .compareTo(ds.get(0).tienThuHo()));
    }

    private int chenHo(String maCanHo) throws SQLException {
        String sql = "INSERT INTO ho_gia_dinh "
                + "(ma_can_ho, loai_can_ho, tang, dien_tich, ngay_chuyen_den) "
                + "VALUES (?, 'CAN_HO', 6, 75.00, '2026-01-01')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, maCanHo);
            ps.executeUpdate();
            return layId(ps);
        }
    }

    private void chenChuHo(int hoId, String hoTen) throws SQLException {
        String sql = "INSERT INTO nhan_khau "
                + "(ho_id, ho_ten, ngay_sinh, gioi_tinh, quan_he) "
                + "VALUES (?, ?, '1990-01-01', 'NAM', 'CHU_HO')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setInt(1, hoId);
            ps.setString(2, hoTen);
            ps.executeUpdate();
        }
    }

    private int chenKhoanPhi(String ten, String cachTinh, BigDecimal donGia)
            throws SQLException {
        String sql = "INSERT INTO khoan_phi "
                + "(ten, loai, cach_tinh, don_gia, tu_ngay) "
                + "VALUES (?, 'BAT_BUOC', ?, ?, '2026-01-01')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ten);
            ps.setString(2, cachTinh);
            ps.setBigDecimal(3, donGia);
            ps.executeUpdate();
            return layId(ps);
        }
    }

    private int chenDotThu(LocalDate thang) throws SQLException {
        String sql = "INSERT INTO dot_thu (thang, nguoi_chot) VALUES (?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(thang));
            ps.setInt(2, quanTri.id());
            ps.executeUpdate();
            return layId(ps);
        }
    }

    private int chenPhaiNop(int dotId, int hoId, int khoanId,
            BigDecimal soTien) throws SQLException {
        String sql = "INSERT INTO phai_nop "
                + "(dot_thu_id, ho_id, khoan_phi_id, dien_tich, don_gia, "
                + "so_tien_goc, so_tien) "
                + "VALUES (?, ?, ?, 75.00, ?, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, dotId);
            ps.setInt(2, hoId);
            ps.setInt(3, khoanId);
            ps.setBigDecimal(4, soTien);
            ps.setBigDecimal(5, soTien);
            ps.setBigDecimal(6, soTien);
            ps.executeUpdate();
            return layId(ps);
        }
    }

    private int chenPhieuThu(int nam, int so, int hoId, BigDecimal tong,
            LocalDateTime thoiDiem, boolean daHuy) throws SQLException {
        String sql = "INSERT INTO phieu_thu "
                + "(nam, so, ho_id, tong_tien, hinh_thuc, nguoi_thu, "
                + "thoi_diem, da_huy, nguoi_huy, thoi_diem_huy, ly_do_huy) "
                + "VALUES (?, ?, ?, ?, 'TIEN_MAT', ?, ?, ?, ?, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, nam);
            ps.setInt(2, so);
            ps.setInt(3, hoId);
            ps.setBigDecimal(4, tong);
            ps.setInt(5, quanTri.id());
            ps.setTimestamp(6, Timestamp.valueOf(thoiDiem));
            ps.setBoolean(7, daHuy);
            if (daHuy) {
                ps.setInt(8, quanTri.id());
                ps.setTimestamp(9, Timestamp.valueOf(thoiDiem.plusMinutes(5)));
                ps.setString(10, "Thu nhầm");
            } else {
                ps.setNull(8, java.sql.Types.INTEGER);
                ps.setNull(9, java.sql.Types.TIMESTAMP);
                ps.setNull(10, java.sql.Types.VARCHAR);
            }
            ps.executeUpdate();
            return layId(ps);
        }
    }

    private void chenChiTietPhieu(int phieuId, int khoanId, int phaiNopId,
            BigDecimal soTien, boolean conHieuLuc) throws SQLException {
        String sql = "INSERT INTO phieu_thu_chi_tiet "
                + "(phieu_thu_id, khoan_phi_id, phai_nop_id, so_tien, "
                + "con_hieu_luc) VALUES (?, ?, ?, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setInt(1, phieuId);
            ps.setInt(2, khoanId);
            ps.setInt(3, phaiNopId);
            ps.setBigDecimal(4, soTien);
            ps.setBoolean(5, conHieuLuc);
            ps.executeUpdate();
        }
    }

    private static int layId(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}