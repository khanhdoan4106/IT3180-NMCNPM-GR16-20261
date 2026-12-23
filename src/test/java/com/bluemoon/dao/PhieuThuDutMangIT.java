package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.dao.NguonDutMang.Luc;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.DongGopService;
import com.bluemoon.service.LoiPhieuDaLuuTruoc;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Đứt mạng khi lưu phiếu thu trên MySQL thật: bấm lưu lại không được ghi
 * thêm phiếu, ở cả tab Thu khoản bắt buộc lẫn Đóng góp tự nguyện.
 */
class PhieuThuDutMangIT {

    private static final LocalDate HOM_NAY = LocalDate.now();
    private static final BigDecimal TIEN_QUY = new BigDecimal("50000");
    private static final BigDecimal TIEN_PHI = new BigDecimal("350000");

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final NguonDutMang mang = new NguonDutMang(nguon);
    private final PhieuThuDaoJdbc dao = new PhieuThuDaoJdbc(mang);
    private final DongGopService service = new DongGopService(
            new HoGiaDinhDaoJdbc(mang), new KhoanPhiDaoJdbc(mang), dao);
    private NguoiDung thuNgan;
    private int hoId;
    private int quy;
    private DongPhieuThu khoanNo;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        thuNgan = CsdlKiemThu.taoQuanTriVien(nguon);
        PhienKiemThu.batDau(thuNgan);
        PhienKiemThu.quenPhieuChuaRo();
        hoId = themHo("A-101", "Nguyễn Văn A", "001090000001");
        quy = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, tu_ngay, "
                + "den_ngay) VALUES ('Quỹ', 'TU_NGUYEN', 'KHONG_CO_DINH', '"
                + HOM_NAY.minusDays(5) + "', '" + HOM_NAY.plusDays(20)
                + "')");
        int phi = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "don_gia, tu_ngay) VALUES ('Phí dịch vụ', 'BAT_BUOC', "
                + "'THEO_DIEN_TICH', 5000, '" + HOM_NAY.withDayOfMonth(1)
                + "')");
        int dot = chen("INSERT INTO dot_thu (thang, nguoi_chot) VALUES ('"
                + HOM_NAY.withDayOfMonth(1) + "', " + thuNgan.id() + ")");
        int no = chen("INSERT INTO phai_nop (dot_thu_id, ho_id, "
                + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, so_tien) "
                + "VALUES (" + dot + ", " + hoId + ", " + phi
                + ", 70, 5000, 350000, 350000)");
        khoanNo = DongPhieuThu.khoanPhaiNop(phi, no, TIEN_PHI);
    }

    @AfterEach
    void dangXuat() {
        PhienKiemThu.quenPhieuChuaRo();
        PhienDangNhap.ketThuc();
    }

    /** Ba kiểu phiếu: tab Thu khoản, tab Đóng góp, phiếu gộp cả hai. */
    static Stream<String> cacPhieu() {
        return Stream.of("Thu khoản", "Đóng góp", "Phiếu gộp");
    }

    @ParameterizedTest
    @MethodSource("cacPhieu")
    void dutSauCommitMaKiemDuocThiBaoThanhCong(String kieu)
            throws SQLException {
        mang.dut(Luc.SAU_COMMIT, 0);

        PhieuThu phieu = luu(kieu);

        assertEquals(1, phieu.so());
        assertEquals(phieu.id(), dem("SELECT id FROM phieu_thu"));
        soPhieuVaBoDem(1, 1);
        assertTrue(PhieuThuService.phieuChuaRo().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("cacPhieu")
    void dutSauCommitBamLaiHaiLanVanMotPhieu(String kieu)
            throws SQLException {
        // Từ chối hai lần mở: lần kiểm ngay lúc đó và lần bấm lại thứ nhất.
        mang.dut(Luc.SAU_COMMIT, 2);

        LoiPhieuChuaRo loi = assertThrows(LoiPhieuChuaRo.class,
                () -> luu(kieu));
        assertEquals(1, loi.phieu().phieu().so());
        assertThrows(LoiPhieuChuaRo.class, () -> luu(kieu));
        LoiPhieuDaLuuTruoc daLuu = assertThrows(LoiPhieuDaLuuTruoc.class,
                () -> luu(kieu));

        assertTrue(daLuu.getMessage().contains(
                "đã được lưu từ lần trước. Không lập thêm phiếu."));
        assertEquals(dem("SELECT id FROM phieu_thu"), daLuu.phieu().id());
        soPhieuVaBoDem(1, 1);
        assertTrue(PhieuThuService.phieuChuaRo().isEmpty());
    }

    @ParameterizedTest
    @MethodSource("cacPhieu")
    void commitKhongToiMayChuThiBaoChuaLuuVaBamLaiDuoc(String kieu)
            throws SQLException {
        mang.dut(Luc.TRUOC_COMMIT, 0);

        chacChanChuaLuu(kieu);
        luu(kieu);

        soPhieuVaBoDem(1, 1);
    }

    @ParameterizedTest
    @MethodSource("cacPhieu")
    void commitKhongToiMayChuBamLaiHaiLanVanMotPhieu(String kieu)
            throws SQLException {
        mang.dut(Luc.TRUOC_COMMIT, 2);

        assertThrows(LoiPhieuChuaRo.class, () -> luu(kieu));
        assertThrows(LoiPhieuChuaRo.class, () -> luu(kieu));
        soPhieuVaBoDem(0, 0);
        PhieuThu phieu = luu(kieu);

        assertEquals(1, phieu.so());
        soPhieuVaBoDem(1, 1);
    }

    @ParameterizedTest
    @MethodSource("cacPhieu")
    void dutKhiDangGhiThiChacChanChuaLuu(String kieu) throws SQLException {
        mang.dut(Luc.DANG_GHI, 5);

        chacChanChuaLuu(kieu);
    }

    @ParameterizedTest
    @MethodSource("cacPhieu")
    void daCommitMaLoiLucDongKetNoiVanLaThanhCong(String kieu)
            throws SQLException {
        mang.dut(Luc.LUC_DONG, 5);

        assertEquals(1, luu(kieu).so());
        soPhieuVaBoDem(1, 1);
    }

    @Test
    void chuyenTabBamLuuVanKiemPhieuTruoc() throws SQLException {
        mang.dut(Luc.SAU_COMMIT, 1);

        assertThrows(LoiPhieuChuaRo.class, () -> luu("Thu khoản"));
        assertThrows(LoiPhieuDaLuuTruoc.class, () -> luu("Đóng góp"));
        soPhieuVaBoDem(1, 1);
        // Kiểm xong thì lần thu khác của hộ lưu bình thường.
        assertEquals(2, luu("Đóng góp").so());
        soPhieuVaBoDem(2, 2);
    }

    @Test
    void soDaCapChoPhieuKhacThiKhongNhanNham() throws SQLException {
        mang.dut(Luc.TRUOC_COMMIT, 1);
        assertThrows(LoiPhieuChuaRo.class, () -> luu("Đóng góp"));

        // Máy khác lập phiếu cho hộ khác và nhận đúng số 1.
        int hoKhac = themHo("A-102", "Trần Thị B", "001090000002");
        PhieuThu mayKhac = new PhieuThuDaoJdbc(nguon).lapPhieu(
                new YeuCauLapPhieu(hoKhac, List.of(DongPhieuThu.dongGop(quy,
                        TIEN_QUY)), HinhThucThanhToan.TIEN_MAT, null, null),
                thuNgan);
        assertEquals(1, mayKhac.so());

        assertEquals(2, luu("Đóng góp").so());
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu WHERE ho_id = "
                + hoId));
        soPhieuVaBoDem(2, 2);
    }

    @Test
    void timPhieuChoGiaoDichCuKetThuc() throws Exception {
        LocalDateTime luc = LocalDateTime.now().withNano(0);
        PhieuChuaRo chuaRo = new PhieuChuaRo(new PhieuThu(0, luc.getYear(),
                7, hoId, TIEN_QUY, HinhThucThanhToan.TIEN_MAT, luc),
                thuNgan.id(), "A-101");
        ExecutorService mayChu = Executors.newSingleThreadExecutor();
        try (Connection cu = nguon.moKetNoi();
                Statement st = cu.createStatement()) {
            cu.setAutoCommit(false);
            st.executeQuery("SELECT id FROM ho_gia_dinh WHERE id = " + hoId
                    + " FOR UPDATE").close();
            try (PreparedStatement ps = cu.prepareStatement("INSERT INTO "
                    + "phieu_thu (nam, so, ho_id, tong_tien, hinh_thuc, "
                    + "nguoi_thu, thoi_diem) VALUES (?, 7, " + hoId
                    + ", 50000, 'TIEN_MAT', " + thuNgan.id() + ", ?)")) {
                ps.setInt(1, luc.getYear());
                ps.setTimestamp(2, Timestamp.valueOf(luc));
                ps.executeUpdate();
            }
            Future<Optional<PhieuThu>> tim = mayChu.submit(
                    () -> dao.timPhieu(chuaRo));
            assertThrows(TimeoutException.class,
                    () -> tim.get(1, TimeUnit.SECONDS));
            cu.commit();
            assertTrue(tim.get(9, TimeUnit.SECONDS).isPresent());
        } finally {
            mayChu.shutdownNow();
        }
    }

    private void chacChanChuaLuu(String kieu) throws SQLException {
        LoiCsdl loi = assertThrows(LoiCsdl.class, () -> luu(kieu));
        assertFalse(loi instanceof LoiPhieuChuaRo);
        assertTrue(PhieuThuService.phieuChuaRo().isEmpty());
        soPhieuVaBoDem(0, 0);
    }

    /** Bấm lưu ở tab tương ứng, gọi đúng hàm mà controller gọi. */
    private PhieuThu luu(String kieu) {
        return switch (kieu) {
            case "Thu khoản" -> service.thuTien(hoId, List.of(khoanNo),
                    Map.of(), HinhThucThanhToan.TIEN_MAT, null, null);
            case "Phiếu gộp" -> service.thuTien(hoId, List.of(khoanNo),
                    Map.of(quy, TIEN_QUY), HinhThucThanhToan.CHUYEN_KHOAN,
                    null, null);
            default -> service.ghiDongGop(hoId, Map.of(quy, TIEN_QUY),
                    HinhThucThanhToan.TIEN_MAT, null, null);
        };
    }

    private void soPhieuVaBoDem(int soPhieu, int soCuoi)
            throws SQLException {
        assertEquals(soPhieu, dem("SELECT COUNT(*) FROM phieu_thu"));
        assertEquals(soCuoi, dem("SELECT COALESCE(MAX(so_cuoi), 0) FROM "
                + "bo_dem_bien_lai"));
    }

    private int themHo(String ma, String chuHo, String cccd) {
        return new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo(ma,
                LoaiCanHo.CAN_HO, 1, new BigDecimal("70.00"), "0912345678",
                HOM_NAY.minusDays(30), chuHo, HOM_NAY.minusYears(40), "NAM",
                cccd), thuNgan);
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement st = kn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private int chen(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql,
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }
}
