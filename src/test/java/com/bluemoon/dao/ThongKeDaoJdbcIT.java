package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoChuaDongDu;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.PhienKiemThu;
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
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử truy vấn tổng thu và công nợ tháng trên MySQL thật (US-016). */
class ThongKeDaoJdbcIT {

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final ThongKeDaoJdbc dao = new ThongKeDaoJdbc(nguon);
    private NguoiDung quanTri;
    private int hoId;
    private int khoanThuChungCuId;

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
        khoanThuChungCuId = themKhoanPhiChungCu("Phí quản lý");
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
    void mocThangKhongLechKhiMayDatMuiGioKhac() throws SQLException {
        YearMonth thang = YearMonth.now();
        LocalDateTime tu = thang.atDay(1).atStartOfDay();
        LocalDateTime den = thang.plusMonths(1).atDay(1).atStartOfDay();
        themPhieu(tu.plusMinutes(30), "100000", false);
        themPhieu(den.plusMinutes(30), "200000", false);
        TimeZone cu = TimeZone.getDefault();
        try {
            for (String mui : new String[] {"America/New_York", "UTC",
                    "Pacific/Auckland"}) {
                TimeZone.setDefault(TimeZone.getTimeZone(mui));
                assertEquals(0, new BigDecimal("100000").compareTo(
                        dao.tongThu(tu, den)), mui);
            }
        } finally {
            TimeZone.setDefault(cu);
        }
    }

    @Test
    void ac047_khongCoPhieuTraVeKhong() {
        YearMonth thang = YearMonth.now();
        assertEquals(0, BigDecimal.ZERO.compareTo(dao.tongThu(
                thang.atDay(1).atStartOfDay(),
                thang.plusMonths(1).atDay(1).atStartOfDay())));
    }

    @Test
    void bieuDoPhanLoaiDungHanTreHanVaBoQuaPhieuHuy()
            throws SQLException {
        YearMonth thang = YearMonth.now().minusMonths(1);
        int dotThuId = themDotThu(thang);
        int dungHanId = themKhoanPhaiNop(dotThuId, "Phí A", "600000");
        int treHanId = themKhoanPhaiNop(dotThuId, "Phí B", "200000");
        themKhoanPhaiNop(dotThuId, "Phí C", "500000");
        int huyId = themKhoanPhaiNop(dotThuId, "Phí D", "100000");

        themPhieuChoKhoan(thang.atEndOfMonth().atTime(23, 59, 59),
                dungHanId, new BigDecimal("600000"), false);
        themPhieuChoKhoan(thang.plusMonths(1).atDay(1).atStartOfDay(),
                treHanId, new BigDecimal("200000"), false);
        themPhieuChoKhoan(thang.atEndOfMonth().atTime(12, 0),
                huyId, new BigDecimal("100000"), true);

        List<ThongKeCongNoThang> ketQua = dao.congNoTheoThang(
                thang, thang.plusMonths(1));

        assertEquals(1, ketQua.size());
        ThongKeCongNoThang duLieu = ketQua.get(0);
        assertEquals(0, new BigDecimal("1400000").compareTo(
                duLieu.tongPhaiNop()));
        assertEquals(0, new BigDecimal("600000").compareTo(
                duLieu.thuDungHan()));
        assertEquals(0, new BigDecimal("200000").compareTo(
                duLieu.thuTreHan()));
        assertEquals(0, new BigDecimal("600000").compareTo(
                duLieu.conNo()));
        assertEquals(57, duLieu.tyLeThu());
    }

    /** Thẻ "Còn nợ" = tổng cột ở Tra cứu phí; số hộ = màn Hộ nợ đọng. */
    @Test
    void conNoKhopTraCuuPhiVaHoNoDong() throws SQLException {
        YearMonth nay = YearMonth.now();
        int thuHoId = themKhoanPhi("Thu hộ điện", "THU_HO");
        for (int i = 0; i < 3; i++) {
            int dot = themDotThu(nay.minusMonths(i));
            themKhoanPhaiNop(dot, "Phí " + i, "100000");
            themNo(dot, thuHoId, "30000");
            themKhoanPhaiNop(dot, "Miễn " + i, "0");
        }
        int daThu = themKhoanPhaiNop(themDotThu(nay.minusMonths(3)), "Phí 3",
                "500000");
        themPhieuChoKhoan(nay.atDay(1).atStartOfDay(), daThu,
                new BigDecimal("500000"), false);

        soVoiCacMan("390000", 1);
        // Phần chênh giữa thẻ "Còn nợ" và biểu đồ đúng bằng nợ thu hộ.
        CongNoConLai conNo = dao.congNoConLai(3);
        assertEquals(0, new BigDecimal("90000").compareTo(conNo.thuHo()));
        assertEquals(0, conNo.tongNo().subtract(conNo.thuHo()).compareTo(
                dao.congNoTheoThang(nay.minusMonths(5), nay.plusMonths(1))
                        .stream().map(ThongKeCongNoThang::conNo)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)));

        // Hộ đã chuyển đi vẫn tính; phiếu bị hủy thì khoản trở lại nợ.
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE ho_gia_dinh SET trang_thai = "
                    + "'DA_CHUYEN_DI'");
        }
        soVoiCacMan("390000", 1);
        assertEquals(0, dao.congNoConLai(4).soHoNoLau());
    }

    @Test
    void daThuCongThuHoBangTongDaNhan() throws SQLException {
        YearMonth nay = YearMonth.now();
        LocalDateTime tu = nay.atDay(1).atStartOfDay();
        LocalDateTime den = nay.plusMonths(1).atDay(1).atStartOfDay();
        int dot = themDotThu(nay);
        int thuHo = themNo(dot, themKhoanPhi("Thu hộ nước", "THU_HO"),
                "118000");
        int huy = themNo(dot, themKhoanPhi("Thu hộ điện", "THU_HO"),
                "900000");
        themPhieu(tu, "960000", false);
        themPhieuChoKhoan(tu.plusHours(1), thuHo, new BigDecimal("118000"),
                false);
        themPhieuChoKhoan(tu.plusHours(2), huy, new BigDecimal("900000"),
                true);

        assertEquals(0, new BigDecimal("960000").compareTo(
                dao.tongThu(tu, den)));
        assertEquals(0, new BigDecimal("118000").compareTo(
                dao.tongThuHo(tu, den)));
        PhienKiemThu.batDau(quanTri);
        assertEquals(0, new BigDecimal("1078000").compareTo(
                new BaoCaoThuService(new BaoCaoThuDaoJdbc(nguon))
                        .taoBaoCao(nay).doiChieuQuy().tongDaNhan()));
    }

    private void soVoiCacMan(String tong, int soHo) {
        CongNoConLai conNo = dao.congNoConLai(3);
        assertEquals(0, new BigDecimal(tong).compareTo(conNo.tongNo()));
        assertEquals(soHo, conNo.soHoNoLau());
        assertEquals(0, conNo.tongNo().compareTo(new TraCuuPhiDaoJdbc(nguon)
                .layDanhSachHoTraCuu().stream().map(HoTraCuuPhi::tongNo)
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        assertEquals(new NoDongDaoJdbc(nguon).danhSachNoTu(3).size(),
                conNo.soHoNoLau());
    }

    /** Giả định 92: bỏ phiếu hủy, phiếu của người khác, phiếu hôm khác. */
    @Test
    void toiThuHomNayChiPhieuConHieuLucCuaMinh() throws SQLException {
        LocalDateTime dau = LocalDate.now().atStartOfDay();
        LocalDateTime cuoi = dau.plusDays(1);
        int thuHo = themNo(themDotThu(YearMonth.now()),
                themKhoanPhi("Thu hộ điện", "THU_HO"), "30000");
        themPhieu(dau, "100000", false);
        themPhieuChoKhoan(dau.plusMinutes(1), thuHo,
                new BigDecimal("30000"), false);
        themPhieu(dau.plusMinutes(2), "900000", true);
        themPhieu(dau.minusSeconds(1), "700000", false);
        themPhieu(dau.plusMinutes(3), "250000", false);
        chay("UPDATE phieu_thu SET hinh_thuc = 'CHUYEN_KHOAN' "
                + "WHERE tong_tien = 250000");

        ThuTrongNgay toi = dao.thuCuaNguoi(quanTri.id(), dau, cuoi);
        assertEquals(3, toi.soPhieu());
        assertEquals(0, new BigDecimal("130000").compareTo(toi.tienMat()));
        assertEquals(0, new BigDecimal("250000").compareTo(
                toi.chuyenKhoan()));
        ThuTrongNgay khac = dao.thuCuaNguoi(quanTri.id() + 1000, dau, cuoi);
        assertEquals(0, khac.soPhieu());
        assertEquals(0, khac.tong().signum());

        List<BienLai> vuaLap = new BienLaiDaoJdbc(nguon)
                .phieuVuaLap(quanTri.id(), 2);
        // So theo số tiền: máy chạy test có thể khác múi giờ với MySQL.
        assertEquals(List.of(250000, 900000), vuaLap.stream()
                .map(b -> b.tongTien().intValue()).toList());
        assertTrue(vuaLap.get(1).daHuy());
    }

    @Test
    void hoChuaDongDuCuaThangChotGanNhat() throws SQLException {
        assertTrue(dao.hoChuaDongDu().isEmpty());
        YearMonth thang = YearMonth.of(2026, 1);
        themKhoanPhaiNop(themDotThu(thang.minusMonths(1)), "Cũ", "100000");
        int dot = themDotThu(thang);
        int khoan = themKhoanPhaiNop(dot, "Mới", "200000");
        assertEquals(new HoChuaDongDu(thang, 1, 1),
                dao.hoChuaDongDu().orElseThrow());
        themPhieuChoKhoan(thang.atDay(5).atStartOfDay(), khoan,
                new BigDecimal("200000"), false);
        assertEquals(new HoChuaDongDu(thang, 0, 1),
                dao.hoChuaDongDu().orElseThrow());
    }

    private void chay(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate(sql);
        }
    }

    @Test
    void csdlTrongThiConNoVaThuHoBangKhong() {
        YearMonth thang = YearMonth.now();
        assertEquals(0, BigDecimal.ZERO.compareTo(
                dao.congNoConLai(3).tongNo()));
        assertEquals(0, dao.congNoConLai(3).soHoNoLau());
        assertEquals(0, BigDecimal.ZERO.compareTo(dao.tongThuHo(
                thang.atDay(1).atStartOfDay(),
                thang.plusMonths(1).atDay(1).atStartOfDay())));
        assertEquals(List.of(),
                new DotThuDaoJdbc(nguon).danhSachThangDaChot());
    }

    @Test
    void cacThangDaChotMoiTruocVaCoTenNguoiChot() throws SQLException {
        YearMonth thang = YearMonth.of(2026, 1);
        themDotThu(thang.minusMonths(1));
        themDotThu(thang);
        DotThuDaoJdbc dotThu = new DotThuDaoJdbc(nguon);

        assertEquals(List.of(thang, thang.minusMonths(1)),
                dotThu.danhSachThangDaChot());
        assertEquals(quanTri.hoTen(), dotThu.timTheoThang(thang.atDay(1))
                .orElseThrow().tenNguoiChot());
    }

    private int themDotThu(YearMonth thang) throws SQLException {
        String sql = "INSERT INTO dot_thu (thang, nguoi_chot) VALUES (?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql,
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, java.sql.Date.valueOf(thang.atDay(1)));
            ps.setInt(2, quanTri.id());
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }

    private int themKhoanPhiChungCu(String ten) throws SQLException {
        return themKhoanPhi(ten, "THEO_DIEN_TICH");
    }

    private int themKhoanPhi(String ten, String cachTinh)
            throws SQLException {
        String sqlKhoan = "INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "don_gia, tu_ngay, trang_thai) VALUES (?, 'BAT_BUOC', "
                + "?, ?, ?, 'DANG_THU')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sqlKhoan,
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ten);
            ps.setString(2, cachTinh);
            ps.setBigDecimal(3, "THU_HO".equals(cachTinh) ? null
                    : BigDecimal.ONE);
            ps.setDate(4, java.sql.Date.valueOf(
                    YearMonth.now().minusMonths(1).atDay(1)));
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }

    private int themKhoanPhaiNop(int dotThuId, String ten, String soTien)
            throws SQLException {
        return themNo(dotThuId, themKhoanPhiChungCu(ten), soTien);
    }

    private int themNo(int dotThuId, int khoanPhiId, String soTien)
            throws SQLException {
        String sqlPhaiNop = "INSERT INTO phai_nop (dot_thu_id, ho_id, "
                + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, so_tien) "
                + "VALUES (?, ?, ?, 70, 1, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sqlPhaiNop,
                        Statement.RETURN_GENERATED_KEYS)) {
            BigDecimal tien = new BigDecimal(soTien);
            ps.setInt(1, dotThuId);
            ps.setInt(2, hoId);
            ps.setInt(3, khoanPhiId);
            ps.setBigDecimal(4, tien);
            ps.setBigDecimal(5, tien);
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }

    private void themPhieuChoKhoan(LocalDateTime thoiDiem, int phaiNopId,
            BigDecimal soTien, boolean daHuy) throws SQLException {
        int phieuId;
        int nam = thoiDiem.getYear();
        String sqlPhieu = "INSERT INTO phieu_thu (nam, so, ho_id, "
                + "tong_tien, hinh_thuc, nguoi_thu, thoi_diem) "
                + "VALUES (?, ?, ?, ?, 'TIEN_MAT', ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sqlPhieu,
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, nam);
            ps.setInt(2, demSo(nam) + 1);
            ps.setInt(3, hoId);
            ps.setBigDecimal(4, soTien);
            ps.setInt(5, quanTri.id());
            ps.setObject(6, thoiDiem);
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                phieuId = khoa.getInt(1);
            }
        }

        String sqlDong = "INSERT INTO phieu_thu_chi_tiet "
                + "(phieu_thu_id, khoan_phi_id, phai_nop_id, so_tien) "
                + "SELECT ?, khoan_phi_id, id, ? FROM phai_nop WHERE id = ?";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sqlDong)) {
            ps.setInt(1, phieuId);
            ps.setBigDecimal(2, soTien);
            ps.setInt(3, phaiNopId);
            ps.executeUpdate();
        }
        if (daHuy) {
            try (Connection kn = nguon.moKetNoi();
                    PreparedStatement ps = kn.prepareStatement(
                            "UPDATE phieu_thu SET da_huy = TRUE, "
                            + "nguoi_huy = ?, thoi_diem_huy = ?, "
                            + "ly_do_huy = 'Kiểm thử' WHERE id = ?")) {
                ps.setInt(1, quanTri.id());
                ps.setObject(2, thoiDiem.plusHours(1));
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

    private void themPhieu(LocalDateTime thoiDiem, String soTien,
            boolean daHuy) throws SQLException {
        int id;
        BigDecimal tien = new BigDecimal(soTien);
        String sql = "INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, "
                + "hinh_thuc, nguoi_thu, thoi_diem) "
                + "VALUES (YEAR(?), ?, ?, ?, 'TIEN_MAT', ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql,
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, thoiDiem);
            ps.setInt(2, demSo(thoiDiem.getYear()) + 1);
            ps.setInt(3, hoId);
            ps.setBigDecimal(4, tien);
            ps.setInt(5, quanTri.id());
            ps.setObject(6, thoiDiem);
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                id = khoa.getInt(1);
            }
        }
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "INSERT INTO phieu_thu_chi_tiet "
                        + "(phieu_thu_id, khoan_phi_id, so_tien, "
                        + "con_hieu_luc) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, id);
            ps.setInt(2, khoanThuChungCuId);
            ps.setBigDecimal(3, tien);
            ps.setBoolean(4, !daHuy);
            ps.executeUpdate();
        }
        if (daHuy) {
            try (Connection kn = nguon.moKetNoi();
                    PreparedStatement ps = kn.prepareStatement(
                            "UPDATE phieu_thu SET da_huy = TRUE, "
                            + "nguoi_huy = ?, thoi_diem_huy = ?, "
                            + "ly_do_huy = 'Kiểm thử' WHERE id = ?")) {
                ps.setInt(1, quanTri.id());
                ps.setObject(2, thoiDiem.plusHours(1));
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