package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauThemHo;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử thống kê theo khoản thu trên MySQL thật (US-019). */
class ThongKeKhoanThuDaoJdbcIT {

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final ThongKeKhoanThuDaoJdbc dao =
            new ThongKeKhoanThuDaoJdbc(nguon);
    private NguoiDung quanTri;
    private int hoId;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        hoId = new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(
                new YeuCauThemHo("A-101", LoaiCanHo.CAN_HO, 1,
                        new BigDecimal("70.00"), "0912345678",
                        LocalDate.now().minusDays(30), "Nguyễn Văn A",
                        LocalDate.now().minusYears(40), "NAM",
                        "001090000001"), quanTri);
    }

    @Test
    void ac052_khoanBatBuocChiTinhPhieuChuaHuyTheoThang() 
            throws SQLException {
        YearMonth thang = YearMonth.now().minusMonths(1);
        int dotId = themDotThu(thang);
        int khoanId = themKhoanBatBuoc(thang);
        int phaiNopId = themPhaiNop(dotId, khoanId, "300000");
        int hoKhacId = themHoKhac();
        int phaiNopHuyId = themPhaiNop(dotId, khoanId, "100000",
                hoKhacId);
        themPhieu(thang.atDay(10).atTime(9, 0), khoanId, phaiNopId,
                "200000", false);
        themPhieu(thang.atDay(11).atTime(9, 0), khoanId, phaiNopHuyId,
                "100000", true);

        assertEquals(List.of(thang), dao.cacThangDaChot(khoanId));
        assertEquals(0, new BigDecimal("200000").compareTo(
                dao.tongThu(khoanId, thang)));
    }

    @Test
    void ac052_quyTuNguyenChiTinhGiaoDichTrongKhoangVaChuaHuy()
            throws SQLException {
        LocalDate tu = LocalDate.now().withDayOfMonth(1).minusMonths(1);
        LocalDate den = tu.plusMonths(2).minusDays(1);
        int khoanId = new KhoanPhiDaoJdbc(nguon).them(new KhoanPhi(
                0, "Quỹ vì biển đảo", LoaiKhoanPhi.TU_NGUYEN,
                CachTinhPhi.KHONG_CO_DINH, null, tu, den,
                TrangThaiKhoanPhi.DANG_THU, null));
        YearMonth trongKhoang = YearMonth.from(tu).plusMonths(1);
        themPhieu(trongKhoang.atDay(5).atTime(9, 0), khoanId, null,
                "80000", false);
        themPhieu(trongKhoang.atDay(6).atTime(9, 0), khoanId, null,
                "70000", true);
        themPhieu(tu.minusDays(1).atTime(9, 0), khoanId, null,
                "50000", false);

        assertEquals(0, new BigDecimal("80000").compareTo(
                dao.tongThu(khoanId, null)));
    }

    @Test
    void ac053_khoanKhongCoGiaoDichTraVeKhong() {
        LocalDate tu = LocalDate.now().withDayOfMonth(1);
        int khoanId = new KhoanPhiDaoJdbc(nguon).them(new KhoanPhi(
                0, "Quỹ chưa có ai đóng", LoaiKhoanPhi.TU_NGUYEN,
                CachTinhPhi.KHONG_CO_DINH, null, tu, tu.plusMonths(1),
                TrangThaiKhoanPhi.DANG_THU, null));

        assertEquals(0, BigDecimal.ZERO.compareTo(
                dao.tongThu(khoanId, null)));
    }

    private int themDotThu(YearMonth thang) throws SQLException {
        String sql = "INSERT INTO dot_thu (thang, nguoi_chot) VALUES (?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, java.sql.Date.valueOf(thang.atDay(1)));
            ps.setInt(2, quanTri.id());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int themKhoanBatBuoc(YearMonth thang) throws SQLException {
        String sql = "INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "don_gia, tu_ngay, trang_thai) VALUES "
                + "('Phí quản lý thử', 'BAT_BUOC', 'THEO_DIEN_TICH', "
                + "1, ?, 'DANG_THU')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, java.sql.Date.valueOf(thang.atDay(1)));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int themPhaiNop(int dotId, int khoanId, String soTien)
            throws SQLException {
        return themPhaiNop(dotId, khoanId, soTien, hoId);
    }

    private int themPhaiNop(int dotId, int khoanId, String soTien,
            int idHo) throws SQLException {
        String sql = "INSERT INTO phai_nop (dot_thu_id, ho_id, khoan_phi_id, "
                + "dien_tich, don_gia, so_tien_goc, so_tien) "
                + "VALUES (?, ?, ?, 70, 1, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal tien = new BigDecimal(soTien);
            ps.setInt(1, dotId);
            ps.setInt(2, idHo);
            ps.setInt(3, khoanId);
            ps.setBigDecimal(4, tien);
            ps.setBigDecimal(5, tien);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int themHoKhac() throws SQLException {
        return new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(
                new YeuCauThemHo("A-102", LoaiCanHo.CAN_HO, 1,
                        new BigDecimal("65.00"), "0912345679",
                        LocalDate.now().minusDays(20), "Trần Văn B",
                        LocalDate.now().minusYears(35), "NAM",
                        "001090000002"), quanTri);
    }

    private void themPhieu(LocalDateTime luc, int khoanId, Integer phaiNopId,
            String soTien, boolean daHuy) throws SQLException {
        int nam = luc.getYear();
        int so = demSo(nam) + 1;
        BigDecimal tien = new BigDecimal(soTien);
        int phieuId;
        String sql = "INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, "
                + "hinh_thuc, nguoi_thu, thoi_diem) "
                + "VALUES (?, ?, ?, ?, 'TIEN_MAT', ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, nam);
            ps.setInt(2, so);
            ps.setInt(3, hoId);
            ps.setBigDecimal(4, tien);
            ps.setInt(5, quanTri.id());
            ps.setObject(6, luc);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                phieuId = rs.getInt(1);
            }
        }
        String detail = "INSERT INTO phieu_thu_chi_tiet "
                + "(phieu_thu_id, khoan_phi_id, phai_nop_id, so_tien) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(detail)) {
            ps.setInt(1, phieuId);
            ps.setInt(2, khoanId);
            if (phaiNopId == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, phaiNopId);
            }
            ps.setBigDecimal(4, tien);
            ps.executeUpdate();
        }
        if (daHuy) {
            try (Connection kn = nguon.moKetNoi();
                    PreparedStatement ps = kn.prepareStatement(
                            "UPDATE phieu_thu SET da_huy = TRUE, "
                            + "nguoi_huy = ?, thoi_diem_huy = ?, "
                            + "ly_do_huy = 'Kiểm thử' WHERE id = ?")) {
                ps.setInt(1, quanTri.id());
                ps.setObject(2, luc.plusHours(1));
                ps.setInt(3, phieuId);
                ps.executeUpdate();
            }
            try (Connection kn = nguon.moKetNoi();
                    PreparedStatement ps = kn.prepareStatement(
                            "UPDATE phieu_thu_chi_tiet SET con_hieu_luc = "
                            + "FALSE WHERE phieu_thu_id = ?")) {
                ps.setInt(1, phieuId);
                ps.executeUpdate();
            }
        }
    }

    private int demSo(int nam) throws SQLException {
        String sql = "SELECT COUNT(*) FROM phieu_thu WHERE nam = ?";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setInt(1, nam);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
