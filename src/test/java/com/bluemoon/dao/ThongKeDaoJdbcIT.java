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
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử truy vấn tổng thu tháng trên MySQL thật (US-016). */
class ThongKeDaoJdbcIT {

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final ThongKeDaoJdbc dao = new ThongKeDaoJdbc(nguon);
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
    void ac046_chiCongPhieuChuaHuyTrongThangDuocChon()
            throws SQLException {
        YearMonth thang = YearMonth.now();
        LocalDateTime tu = thang.atDay(1).atStartOfDay();
        LocalDateTime den = thang.plusMonths(1).atDay(1).atStartOfDay();

        themPhieu(tu, "100000", false);
        themPhieu(den.minusSeconds(1), "200000", false);
        themPhieu(tu.plusDays(5), "900000", true);
        themPhieu(tu.minusSeconds(1), "700000", false);
        themPhieu(den, "800000", false);

        assertEquals(0, new BigDecimal("300000").compareTo(
                dao.tongThu(tu, den)));
    }

    @Test
    void ac047_khongCoPhieuTraVeKhong() {
        YearMonth thang = YearMonth.now();
        assertEquals(0, BigDecimal.ZERO.compareTo(dao.tongThu(
                thang.atDay(1).atStartOfDay(),
                thang.plusMonths(1).atDay(1).atStartOfDay())));
    }

    private void themPhieu(LocalDateTime thoiDiem, String soTien,
            boolean daHuy) throws SQLException {
        int id;
        String sql = "INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, "
                + "hinh_thuc, nguoi_thu, thoi_diem) "
                + "VALUES (YEAR(?), ?, ?, ?, 'TIEN_MAT', ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql,
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(thoiDiem));
            ps.setInt(2, demSo(thoiDiem.getYear()) + 1);
            ps.setInt(3, hoId);
            ps.setBigDecimal(4, new BigDecimal(soTien));
            ps.setInt(5, quanTri.id());
            ps.setTimestamp(6, Timestamp.valueOf(thoiDiem));
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                id = khoa.getInt(1);
            }
        }
        if (daHuy) {
            try (Connection kn = nguon.moKetNoi();
                    PreparedStatement ps = kn.prepareStatement(
                            "UPDATE phieu_thu SET da_huy = TRUE, "
                            + "nguoi_huy = ?, thoi_diem_huy = ?, "
                            + "ly_do_huy = 'Kiểm thử' WHERE id = ?")) {
                ps.setInt(1, quanTri.id());
                ps.setTimestamp(2, Timestamp.valueOf(thoiDiem.plusHours(1)));
                ps.setInt(3, id);
                ps.executeUpdate();
            }
        }
    }

    private int demSo(int nam) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "SELECT COALESCE(MAX(so), 0) FROM phieu_thu "
                        + "WHERE nam = ?")) {
            ps.setInt(1, nam);
            try (ResultSet kq = ps.executeQuery()) {
                kq.next();
                return kq.getInt(1);
            }
        }
    }
}
