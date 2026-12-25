package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.DoiChieuQuy;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.util.XuatExcel;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Kiểm thử tích hợp MySQL tách tiền thu hộ khỏi số thu (US-025 phần 2). */
class ThuHoTachSoThuIT {

    @TempDir
    Path thuMucTam;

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

    /**
     * Tiền mặt + Chuyển khoản = Tổng đã nhận = tiền chung cư + thu hộ, với
     * phiếu gộp, phiếu đã hủy, phiếu 0 đ và phiếu của tháng khác.
     */
    @Test
    void doiChieuQuyKhopTienChungCuCongThuHo() throws SQLException {
        int dot12 = chenDotThu(LocalDate.of(2026, 12, 1));
        int pnQlA = chenPhaiNop(dot12, hoAId, phiQlId,
                new BigDecimal("500000"));
        int pnDienA = chenPhaiNop(dot12, hoAId, tienDienId,
                new BigDecimal("400000"));
        int pnQlB = chenPhaiNop(dot12, hoBId, phiQlId,
                new BigDecimal("300000"));
        int pnDienB = chenPhaiNop(dot12, hoBId, tienDienId,
                BigDecimal.ZERO);
        int pnNuocB = chenPhaiNop(dot12, hoBId, tienNuocId,
                new BigDecimal("90000"));
        LocalDateTime t = LocalDateTime.of(2026, 12, 10, 9, 0);

        int gop = chenPhieuThu(2026, 1, hoAId, new BigDecimal("900000"), t,
                false, "TIEN_MAT");
        chenChiTietPhieu(gop, phiQlId, pnQlA, new BigDecimal("500000"),
                true);
        chenChiTietPhieu(gop, tienDienId, pnDienA,
                new BigDecimal("400000"), true);
        int chuyenKhoan = chenPhieuThu(2026, 2, hoBId,
                new BigDecimal("300000"), t.plusHours(1), false,
                "CHUYEN_KHOAN");
        chenChiTietPhieu(chuyenKhoan, phiQlId, pnQlB,
                new BigDecimal("300000"), true);
        int khongDong = chenPhieuThu(2026, 3, hoBId, BigDecimal.ZERO,
                t.plusHours(2), false, null);
        chenChiTietPhieu(khongDong, tienDienId, pnDienB, BigDecimal.ZERO,
                true);
        int daHuy = chenPhieuThu(2026, 4, hoBId, new BigDecimal("90000"),
                t.plusHours(3), true, "CHUYEN_KHOAN");
        chenChiTietPhieu(daHuy, tienNuocId, pnNuocB,
                new BigDecimal("90000"), false);
        int thangSau = chenPhieuThu(2027, 1, hoBId,
                new BigDecimal("90000"), LocalDateTime.of(2027, 1, 1, 0, 0),
                false, "TIEN_MAT");
        chenChiTietPhieu(thangSau, tienNuocId, pnNuocB,
                new BigDecimal("90000"), true);

        BaoCaoThu baoCao;
        PhienKiemThu.batDau(quanTri);
        try {
            baoCao = new BaoCaoThuService(new BaoCaoThuDaoJdbc(nguon))
                    .taoBaoCao(YearMonth.of(2026, 12));
        } finally {
            PhienDangNhap.ketThuc();
        }

        DoiChieuQuy quy = baoCao.doiChieuQuy();
        assertEquals(0, new BigDecimal("900000").compareTo(quy.tienMat()));
        assertEquals(0, new BigDecimal("300000")
                .compareTo(quy.chuyenKhoan()));
        assertEquals(0, new BigDecimal("1200000")
                .compareTo(quy.tongDaNhan()));
        assertEquals(0, new BigDecimal("400000").compareTo(quy.thuHo()));
        assertEquals(0, quy.tongDaNhan().compareTo(
                baoCao.tongTien().add(baoCao.thuHo().tongTien())));
    }

    @Test
    void baoCaoThu_CacThangCoPhieuKeCaPhieuDaHuyMoiNhatTruoc()
            throws SQLException {
        BaoCaoThuDaoJdbc dao = new BaoCaoThuDaoJdbc(nguon);
        assertTrue(dao.cacThangCoPhieuThu().isEmpty());

        BigDecimal tien = new BigDecimal("500000");
        chenPhieuThu(2026, 1, hoAId, tien,
                LocalDateTime.of(2026, 1, 1, 0, 0), false);
        chenPhieuThu(2026, 2, hoAId, tien,
                LocalDateTime.of(2026, 12, 31, 23, 59), false);
        chenPhieuThu(2026, 3, hoBId, tien,
                LocalDateTime.of(2026, 12, 5, 9, 0), false);
        chenPhieuThu(2025, 1, hoBId, tien,
                LocalDateTime.of(2025, 12, 31, 23, 59), true);

        assertEquals(List.of(YearMonth.of(2026, 12), YearMonth.of(2026, 1),
                YearMonth.of(2025, 12)), dao.cacThangCoPhieuThu());
        assertEquals(Optional.of(YearMonth.of(2026, 12)),
                dao.thangGanNhatCoThu(YearMonth.of(2027, 1)));
        assertEquals(Optional.of(YearMonth.of(2026, 1)),
                dao.thangGanNhatCoThu(YearMonth.of(2026, 11)));
        // Tháng chỉ còn phiếu đã hủy thì báo cáo trống, không mở sẵn.
        assertEquals(Optional.empty(),
                dao.thangGanNhatCoThu(YearMonth.of(2025, 12)));
    }

    /**
     * US-018 (AC-050), AC-118: đi hết đường từ MySQL qua DAO, Service tới
     * tệp .xlsx rồi đọc lại tệp.
     */
    @Test
    void ac050_ac118_baoCaoThuTuMySqlRaTepExcelDungTongVaTachThuHo()
            throws Exception {
        int dot12 = chenDotThu(LocalDate.of(2026, 12, 1));
        int pnQlA = chenPhaiNop(dot12, hoAId, phiQlId,
                new BigDecimal("525000"));
        int pnDienA = chenPhaiNop(dot12, hoAId, tienDienId,
                new BigDecimal("400000"));
        int pnQlB = chenPhaiNop(dot12, hoBId, phiQlId,
                new BigDecimal("300000"));
        int pnNuocB = chenPhaiNop(dot12, hoBId, tienNuocId,
                new BigDecimal("90000"));

        // Phiếu 1 gộp phí chung cư với tiền điện; phiếu 2 chỉ phí chung cư.
        LocalDateTime t1 = LocalDateTime.of(2026, 12, 10, 9, 0);
        int phieu1 = chenPhieuThu(2026, 1, hoAId,
                new BigDecimal("925000"), t1, false);
        chenChiTietPhieu(phieu1, phiQlId, pnQlA,
                new BigDecimal("525000"), true);
        chenChiTietPhieu(phieu1, tienDienId, pnDienA,
                new BigDecimal("400000"), true);
        int phieu2 = chenPhieuThu(2026, 2, hoBId,
                new BigDecimal("300000"), t1.plusHours(1), false);
        chenChiTietPhieu(phieu2, phiQlId, pnQlB,
                new BigDecimal("300000"), true);
        // Phiếu 3 đã hủy, có cả hai loại khoản: không được tính ở đâu cả.
        int phieuHuy = chenPhieuThu(2026, 3, hoBId,
                new BigDecimal("390000"), t1.plusHours(2), true);
        chenChiTietPhieu(phieuHuy, phiQlId, pnQlB,
                new BigDecimal("300000"), false);
        chenChiTietPhieu(phieuHuy, tienNuocId, pnNuocB,
                new BigDecimal("90000"), false);

        Path tep = thuMucTam.resolve("bao-cao-thu-2026-12.xlsx");
        PhienKiemThu.batDau(quanTri);
        try {
            XuatExcel.xuatBaoCaoThu(tep,
                    new BaoCaoThuService(new BaoCaoThuDaoJdbc(nguon))
                            .taoBaoCao(YearMonth.of(2026, 12)));
        } finally {
            PhienDangNhap.ketThuc();
        }

        try (var workbook = WorkbookFactory.create(tep.toFile())) {
            Sheet trang = workbook.getSheetAt(0);
            // Mục chung cư: hai phiếu còn hiệu lực rồi tới dòng tổng.
            assertEquals(List.of("STT", "Căn hộ", "Chủ hộ",
                    "Phí quản lý", "Tổng", "Ngày thu", "Số biên lai",
                    "Hình thức", "Ghi chú"), chuCuaDong(trang, 1));
            assertEquals("PT-2026-00001", chu(trang, 2, 6));
            assertEquals(525000, tien(trang, 2, 3));
            assertEquals(525000, tien(trang, 2, 4));
            assertEquals("PT-2026-00002", chu(trang, 3, 6));
            assertEquals(300000, tien(trang, 3, 3));
            assertEquals(300000, tien(trang, 3, 4));
            assertEquals("Tổng cộng", chu(trang, 4, 2));
            assertEquals(825000, tien(trang, 4, 3));
            assertEquals(825000, tien(trang, 4, 4));

            // Mục tiền điện, nước, internet riêng: chỉ có phiếu 1.
            assertEquals("Tiền điện, nước, internet", chu(trang, 6, 0));
            assertEquals(List.of("STT", "Căn hộ", "Chủ hộ",
                    "Tiền điện", "Tổng", "Ngày thu", "Số biên lai",
                    "Hình thức", "Ghi chú"), chuCuaDong(trang, 7));
            assertEquals("PT-2026-00001", chu(trang, 8, 6));
            assertEquals(400000, tien(trang, 8, 3));
            assertEquals("Tổng cộng", chu(trang, 9, 2));
            assertEquals(400000, tien(trang, 9, 3));
            assertEquals(400000, tien(trang, 9, 4));

            // Mục "Đối chiếu quỹ": 825.000 đ chung cư + 400.000 đ thu hộ.
            assertEquals("Đối chiếu quỹ", chu(trang, 11, 0));
            assertEquals("Tiền mặt", chu(trang, 12, 2));
            assertEquals(1225000, tien(trang, 12, 3));
            assertEquals("Chuyển khoản", chu(trang, 13, 2));
            assertEquals(0, tien(trang, 13, 3));
            assertEquals("Tổng đã nhận", chu(trang, 14, 2));
            assertEquals(1225000, tien(trang, 14, 3));
            assertEquals("Trong đó tiền điện, nước, internet",
                    chu(trang, 15, 2));
            assertEquals(400000, tien(trang, 15, 3));
            assertEquals(15, trang.getLastRowNum());

            // Phiếu đã hủy không xuất hiện ở bất kỳ ô nào.
            for (Row dong : trang) {
                for (Cell o : dong) {
                    assertNotEquals("PT-2026-00003", o.toString());
                }
            }
        }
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

    private static String chu(Sheet trang, int dong, int cot) {
        return trang.getRow(dong).getCell(cot).getStringCellValue();
    }

    private static List<String> chuCuaDong(Sheet trang, int dong) {
        List<String> ketQua = new ArrayList<>();
        trang.getRow(dong).forEach(
                o -> ketQua.add(o.getStringCellValue()));
        return ketQua;
    }

    /** Ô tiền phải là kiểu số, không phải chữ. */
    private static long tien(Sheet trang, int dong, int cot) {
        Cell o = trang.getRow(dong).getCell(cot);
        assertEquals(CellType.NUMERIC, o.getCellType());
        return (long) o.getNumericCellValue();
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
        return chenPhieuThu(nam, so, hoId, tong, thoiDiem, daHuy,
                "TIEN_MAT");
    }

    private int chenPhieuThu(int nam, int so, int hoId, BigDecimal tong,
            LocalDateTime thoiDiem, boolean daHuy, String hinhThuc)
            throws SQLException {
        String sql = "INSERT INTO phieu_thu "
                + "(nam, so, ho_id, tong_tien, hinh_thuc, nguoi_thu, "
                + "thoi_diem, da_huy, nguoi_huy, thoi_diem_huy, ly_do_huy) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, nam);
            ps.setInt(2, so);
            ps.setInt(3, hoId);
            ps.setBigDecimal(4, tong);
            ps.setString(5, hinhThuc);
            ps.setInt(6, quanTri.id());
            ps.setObject(7, thoiDiem);
            ps.setBoolean(8, daHuy);
            if (daHuy) {
                ps.setInt(9, quanTri.id());
                ps.setObject(10, thoiDiem.plusMinutes(5));
                ps.setString(11, "Thu nhầm");
            } else {
                ps.setNull(9, java.sql.Types.INTEGER);
                ps.setNull(10, java.sql.Types.TIMESTAMP);
                ps.setNull(11, java.sql.Types.VARCHAR);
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