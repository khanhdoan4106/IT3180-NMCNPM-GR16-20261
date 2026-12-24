package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauThemHo;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử truy vấn danh sách nợ đọng trên MySQL thật (US-017). */
class NoDongDaoJdbcIT {

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final NoDongDaoJdbc dao = new NoDongDaoJdbc(nguon);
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
    void demThangNoKhongTinhKhoanDaThuVaKhoanDaSuaVeKhong()
            throws SQLException {
        YearMonth thang = YearMonth.now().minusMonths(5);
        int khoanDaThu = themKhoan(thang, "Phí đã thu", "100000");
        int khoanConNo1 = themKhoan(thang.plusMonths(1),
                "Phí còn nợ 1", "100000");
        int khoanConNo2 = themKhoan(thang.plusMonths(2),
                "Phí còn nợ 2", "100000");
        int khoanConNo3 = themKhoan(thang.plusMonths(3),
                "Phí còn nợ 3", "100000");
        themKhoan(thang.plusMonths(4), "Phí miễn", "0");

        themPhieuThu(thang, khoanDaThu, false);

        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "UPDATE ho_gia_dinh SET trang_thai = "
                        + "'DA_CHUYEN_DI' WHERE id = ?")) {
            ps.setInt(1, hoId);
            ps.executeUpdate();
        }

        List<com.bluemoon.model.HoNoDong> ketQua = dao.danhSachNoTu(3);

        assertEquals(1, ketQua.size());
        assertEquals(3, ketQua.get(0).soThangNo());
        assertEquals("A-101", ketQua.get(0).maCanHo());
        assertEquals("Nguyễn Văn A", ketQua.get(0).tenChuHo());
        assertEquals(0, new BigDecimal("300000").compareTo(
                ketQua.get(0).tongTienNo()));
    }

    @Test
    void mucNoSoDienThoaiVaTungKhoanKhopTraCuuPhi() throws SQLException {
        // Qua năm: tháng cũ nhất ở năm trước.
        YearMonth cu = YearMonth.now().withMonth(1).minusMonths(1);
        int khoanCu = themKhoan(cu, "Phí cũ", "100000");
        themKhoan(cu.plusMonths(1), "Phí mới", "250000");
        themPhieuThu(cu, khoanCu, true);

        assertEquals(List.of(), dao.danhSachNoTu(3));
        var ho = dao.danhSachNoTu(1).get(0);
        assertEquals(ho, dao.danhSachNoTu(2).get(0));
        assertEquals("0912345678", ho.soDienThoai());
        assertEquals(cu, ho.noTuThang());
        assertEquals(2, ho.soThangNo());

        var cacKhoan = dao.cacKhoanNo(hoId);
        assertEquals(List.of("Phí cũ", "Phí mới"), cacKhoan.stream()
                .map(com.bluemoon.model.KhoanNo::tenKhoanPhi).toList());
        assertEquals(cu.atEndOfMonth(), cacKhoan.get(0).hanNop());
        assertEquals(0, ho.tongTienNo().compareTo(cacKhoan.stream()
                .map(com.bluemoon.model.KhoanNo::soTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        assertEquals(0, ho.tongTienNo().compareTo(new TraCuuPhiDaoJdbc(nguon)
                .layDanhSachHoTraCuu().get(0).tongNo()));

        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "UPDATE ho_gia_dinh SET so_dien_thoai = NULL")) {
            ps.executeUpdate();
        }
        assertEquals(null, dao.danhSachNoTu(1).get(0).soDienThoai());
    }

    private int themKhoan(YearMonth thang, String ten, String soTien)
            throws SQLException {
        int khoanPhiId;
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                        + "don_gia, tu_ngay, trang_thai) VALUES (?, "
                        + "'BAT_BUOC', 'THEO_DIEN_TICH', 1, ?, 'DANG_THU')",
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ten);
            ps.setDate(2, java.sql.Date.valueOf(thang.atDay(1)));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                khoanPhiId = rs.getInt(1);
            }
        }

        int dotThuId;
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "INSERT INTO dot_thu (thang, nguoi_chot) "
                        + "VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, java.sql.Date.valueOf(thang.atDay(1)));
            ps.setInt(2, quanTri.id());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                dotThuId = rs.getInt(1);
            }
        }

        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "INSERT INTO phai_nop (dot_thu_id, ho_id, "
                        + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, "
                        + "so_tien) VALUES (?, ?, ?, 70, 1, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal tien = new BigDecimal(soTien);
            ps.setInt(1, dotThuId);
            ps.setInt(2, hoId);
            ps.setInt(3, khoanPhiId);
            ps.setBigDecimal(4, tien);
            ps.setBigDecimal(5, tien);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void themPhieuThu(YearMonth thang, int phaiNopId,
            boolean daHuy) throws SQLException {
        int phieuThuId;
        String sql = "INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, "
                + "hinh_thuc, nguoi_thu, thoi_diem, da_huy, nguoi_huy, "
                + "thoi_diem_huy, ly_do_huy) VALUES (?, 1, ?, 100000, "
                + "'TIEN_MAT', ?, ?, ?, ?, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql,
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, thang.getYear());
            ps.setInt(2, hoId);
            ps.setInt(3, quanTri.id());
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(
                    thang.atEndOfMonth().atTime(12, 0)));
            ps.setBoolean(5, daHuy);
            if (daHuy) {
                ps.setInt(6, quanTri.id());
                ps.setTimestamp(7, java.sql.Timestamp.valueOf(
                        thang.atEndOfMonth().atTime(13, 0)));
                ps.setString(8, "Phiếu thử");
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
                ps.setNull(7, java.sql.Types.TIMESTAMP);
                ps.setNull(8, java.sql.Types.VARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                phieuThuId = rs.getInt(1);
            }
        }
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "INSERT INTO phieu_thu_chi_tiet "
                        + "(phieu_thu_id, khoan_phi_id, phai_nop_id, "
                        + "so_tien, con_hieu_luc) "
                        + "SELECT ?, khoan_phi_id, id, 100000, ? "
                        + "FROM phai_nop WHERE id = ?")) {
            ps.setInt(1, phieuThuId);
            ps.setBoolean(2, !daHuy);
            ps.setInt(3, phaiNopId);
            ps.executeUpdate();
        }
    }
}
