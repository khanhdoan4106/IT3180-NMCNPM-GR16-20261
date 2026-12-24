package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauThemHo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử tích hợp tra cứu phí trên MySQL (US-010). */
class TraCuuPhiDaoJdbcIT {

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final HoGiaDinhDaoJdbc hoDao = new HoGiaDinhDaoJdbc(nguon);
    private final TraCuuPhiDaoJdbc dao = new TraCuuPhiDaoJdbc(nguon);
    private NguoiDung quanTri;

    @BeforeEach
    void datLaiCsdl() throws Exception {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
    }

    @Test
    void traCuuGomHoChuyenDiConNoVaBoQuaKhoanKhongDong() throws Exception {
        int hoDangO = hoDao.themHoGiaDinh(new YeuCauThemHo(
                "A101", LoaiCanHo.CAN_HO, 1, new BigDecimal("70.00"),
                "0901111111", LocalDate.of(2026, 1, 1),
                "Nguyễn Văn A", LocalDate.of(1990, 1, 1), "NAM",
                "001090000001"), quanTri);
        int hoChuyenDiConNo = hoDao.themHoGiaDinh(new YeuCauThemHo(
                "A102", LoaiCanHo.CAN_HO, 1, new BigDecimal("60.00"),
                "0902222222", LocalDate.of(2026, 1, 1),
                "Trần Thị B", LocalDate.of(1991, 2, 2), "NU",
                "001091000002"), quanTri);
        int hoChuyenDiHetNo = hoDao.themHoGiaDinh(new YeuCauThemHo(
                "A103", LoaiCanHo.CAN_HO, 1, new BigDecimal("65.00"),
                "0903333333", LocalDate.of(2026, 1, 1),
                "Lê Văn C", LocalDate.of(1992, 3, 3), "NAM",
                "001092000003"), quanTri);

        int dotId = chenDotThu(LocalDate.of(2026, 11, 1));
        int phiDvId = chenKhoanPhiBatBuoc("Phí dịch vụ", 8000L);
        int phiQlId = chenKhoanPhiBatBuoc("Phí quản lý", 7000L);

        // Hộ đang ở: 1 khoản chưa đóng > 0, 1 khoản sửa về 0 đ
        chenPhaiNop(dotId, hoDangO, phiDvId,
                new BigDecimal("70.00"), 8000L, 560000L, 560000L);
        chenPhaiNop(dotId, hoDangO, phiQlId,
                new BigDecimal("70.00"), 7000L, 490000L, 0L);

        // Hộ chuyển đi còn nợ: 1 khoản chưa đóng > 0
        chenPhaiNop(dotId, hoChuyenDiConNo, phiDvId,
                new BigDecimal("60.00"), 8000L, 480000L, 480000L);
        danhDauHoChuyenDi(hoChuyenDiConNo);

        // Hộ chuyển đi hết nợ: đã lập phiếu thu hợp lệ
        int pnDaThuId = chenPhaiNop(dotId, hoChuyenDiHetNo, phiDvId,
                new BigDecimal("65.00"), 8000L, 520000L, 520000L);
        chenPhieuThuHopLe(hoChuyenDiHetNo, phiDvId, pnDaThuId, 520000L);
        danhDauHoChuyenDi(hoChuyenDiHetNo);

        List<HoTraCuuPhi> dsHo = dao.layDanhSachHoTraCuu();
        assertEquals(2, dsHo.size());

        HoTraCuuPhi ho1 = dsHo.get(0);
        assertEquals("A101", ho1.maCanHo());
        assertTrue(ho1.dangO());
        assertEquals(1, ho1.soKhoanNo());
        assertEquals(1, ho1.soThangNo());
        assertEquals(0, BigDecimal.valueOf(560000).compareTo(ho1.tongNo()));

        HoTraCuuPhi ho2 = dsHo.get(1);
        assertEquals("A102", ho2.maCanHo());
        assertEquals("Trần Thị B", ho2.tenChuHo());
        assertFalse(ho2.dangO());
        assertEquals(0, BigDecimal.valueOf(480000).compareTo(ho2.tongNo()));

        // Tổng của tab Tra cứu phí bằng thẻ "Còn nợ" ở Trang chính.
        chenPhaiNop(chenDotThu(LocalDate.of(2026, 10, 1)), hoDangO, phiDvId,
                new BigDecimal("70.00"), 8000L, 100000L, 100000L);
        List<HoTraCuuPhi> cacHo = dao.layDanhSachHoTraCuu();
        assertEquals(2, cacHo.get(0).soThangNo());
        CongNoConLai trangChinh = new ThongKeDaoJdbc(nguon).congNoConLai(2);
        assertEquals(0, trangChinh.tongNo().compareTo(cacHo.stream()
                .map(HoTraCuuPhi::tongNo)
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        assertEquals(trangChinh.soHoNoLau(), cacHo.stream()
                .filter(h -> h.soThangNo() >= 2).count());

        List<KhoanNo> noHo1 = dao.layKhoanNoTheoHo(hoDangO);
        assertEquals(2, noHo1.size());
        assertEquals("Phí dịch vụ", noHo1.get(1).tenKhoanPhi());
        assertEquals(2026, noHo1.get(1).nam());
        assertEquals(11, noHo1.get(1).thang());
        assertEquals(0, BigDecimal.valueOf(560000)
                .compareTo(noHo1.get(1).soTien()));
    }

    private int chenDotThu(LocalDate thang) throws Exception {
        String sql = "INSERT INTO dot_thu (thang, nguoi_chot) VALUES (?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(thang));
            ps.setInt(2, quanTri.id());
            ps.executeUpdate();
            try (ResultSet kq = ps.getGeneratedKeys()) {
                kq.next();
                return kq.getInt(1);
            }
        }
    }

    private int chenKhoanPhiBatBuoc(String ten, long donGia)
            throws Exception {
        String sql = "INSERT INTO khoan_phi "
                + "(ten, loai, cach_tinh, don_gia, tu_ngay) "
                + "VALUES (?, 'BAT_BUOC', 'THEO_DIEN_TICH', ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ten);
            ps.setBigDecimal(2, BigDecimal.valueOf(donGia));
            ps.setDate(3, Date.valueOf(LocalDate.of(2026, 1, 1)));
            ps.executeUpdate();
            try (ResultSet kq = ps.getGeneratedKeys()) {
                kq.next();
                return kq.getInt(1);
            }
        }
    }

    private int chenPhaiNop(int dotId, int hoId, int phiId,
            BigDecimal dienTich, long donGia, long soTienGoc, long soTien)
            throws Exception {
        String sql = "INSERT INTO phai_nop "
                + "(dot_thu_id, ho_id, khoan_phi_id, dien_tich, don_gia, "
                + "so_tien_goc, so_tien) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, dotId);
            ps.setInt(2, hoId);
            ps.setInt(3, phiId);
            ps.setBigDecimal(4, dienTich);
            ps.setBigDecimal(5, BigDecimal.valueOf(donGia));
            ps.setBigDecimal(6, BigDecimal.valueOf(soTienGoc));
            ps.setBigDecimal(7, BigDecimal.valueOf(soTien));
            ps.executeUpdate();
            try (ResultSet kq = ps.getGeneratedKeys()) {
                kq.next();
                return kq.getInt(1);
            }
        }
    }

    private void chenPhieuThuHopLe(int hoId, int phiId, int phaiNopId,
            long soTien) throws Exception {
        String sqlPhieu = "INSERT INTO phieu_thu "
                + "(nam, so, ho_id, tong_tien, hinh_thuc, "
                + "nguoi_thu, thoi_diem) "
                + "VALUES (?, ?, ?, ?, 'TIEN_MAT', ?, ?)";
        String sqlCt = "INSERT INTO phieu_thu_chi_tiet "
                + "(phieu_thu_id, khoan_phi_id, phai_nop_id, "
                + "so_tien, con_hieu_luc) VALUES (?, ?, ?, ?, TRUE)";
        try (Connection kn = nguon.moKetNoi()) {
            int phieuId;
            try (PreparedStatement ps = kn.prepareStatement(
                    sqlPhieu, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, 2026);
                ps.setInt(2, 1);
                ps.setInt(3, hoId);
                ps.setBigDecimal(4, BigDecimal.valueOf(soTien));
                ps.setInt(5, quanTri.id());
                ps.setTimestamp(6, Timestamp.valueOf(
                        LocalDateTime.of(2026, 11, 15, 10, 0)));
                ps.executeUpdate();
                try (ResultSet kq = ps.getGeneratedKeys()) {
                    kq.next();
                    phieuId = kq.getInt(1);
                }
            }
            try (PreparedStatement ps = kn.prepareStatement(sqlCt)) {
                ps.setInt(1, phieuId);
                ps.setInt(2, phiId);
                ps.setInt(3, phaiNopId);
                ps.setBigDecimal(4, BigDecimal.valueOf(soTien));
                ps.executeUpdate();
            }
        }
    }

    private void danhDauHoChuyenDi(int hoId) throws Exception {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps1 = kn.prepareStatement(
                        "UPDATE ho_gia_dinh SET trang_thai = 'DA_CHUYEN_DI' "
                        + "WHERE id = ?");
                PreparedStatement ps2 = kn.prepareStatement(
                        "UPDATE nhan_khau SET trang_thai = 'DA_CHUYEN_DI' "
                        + "WHERE ho_id = ?")) {
            ps1.setInt(1, hoId);
            ps1.executeUpdate();
            ps2.setInt(1, hoId);
            ps2.executeUpdate();
        }
    }
}