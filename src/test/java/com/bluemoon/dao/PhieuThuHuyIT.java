package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Hủy phiếu thu qua Service trên MySQL thật (US-014). */
class PhieuThuHuyIT {

    private static final LocalDate HOM_NAY = LocalDate.now();
    private static final YearMonth THANG = YearMonth.from(HOM_NAY);
    private static final BigDecimal KHONG = BigDecimal.ZERO;

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final PhieuThuDaoJdbc dao = new PhieuThuDaoJdbc(nguon);
    private final PhieuThuService service = new PhieuThuService(dao);
    private NguoiDung quanTri;
    private NguoiDung thuQuy;
    private int hoId;
    private int phiDichVu;
    private int quy;
    private int phaiNopId;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        thuQuy = new NguoiDung(chen("INSERT INTO tai_khoan (ten_dang_nhap, "
                + "mat_khau_bam, ho_ten, vai_tro) VALUES ('test-quy', "
                + "'test-hash', 'Test Quy', 'THU_QUY')"), "test-quy",
                "Test Quy", VaiTro.THU_QUY);
        hoId = new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo(
                "A-101", LoaiCanHo.CAN_HO, 1, new BigDecimal("70.00"),
                "0912345678", HOM_NAY.minusDays(30), "Nguyễn Văn A",
                HOM_NAY.minusYears(40), "NAM", "001090000001"), quanTri);
        phiDichVu = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                + "don_gia, tu_ngay) VALUES ('Phí dịch vụ', 'BAT_BUOC', "
                + "'THEO_DIEN_TICH', 5000, '" + HOM_NAY.minusYears(1) + "')");
        quy = chen("INSERT INTO khoan_phi (ten, loai, cach_tinh, tu_ngay, "
                + "den_ngay) VALUES ('Quỹ khuyến học', 'TU_NGUYEN', "
                + "'KHONG_CO_DINH', '" + HOM_NAY.minusDays(5) + "', '"
                + HOM_NAY.plusDays(20) + "')");
        int dot = chen("INSERT INTO dot_thu (thang, nguoi_chot) VALUES ('"
                + THANG.atDay(1) + "', " + quanTri.id() + ")");
        phaiNopId = chen("INSERT INTO phai_nop (dot_thu_id, ho_id, "
                + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, so_tien) "
                + "VALUES (" + dot + ", " + hoId + ", " + phiDichVu
                + ", 70, 5000, 350000, 350000)");
    }

    @Test
    void ac041_huyThiCongNoVaSoLieuThuTroLaiNhuChuaThu()
            throws SQLException {
        PhieuThu phieu = lap(thuQuy);
        assertEquals(0, soKhoanNo());
        PhienKiemThu.batDau(thuQuy);

        assertEquals(phieu.soBienLai(),
                service.huyPhieu(phieu.id(), "  Thu nhầm hộ  "));

        assertEquals(1, soKhoanNo());
        assertBang("350000", new TraCuuPhiDaoJdbc(nguon)
                .layDanhSachHoTraCuu().get(0).tongNo());
        assertEquals(1, new NoDongDaoJdbc(nguon).danhSachNoTu(1).size());
        assertEquals(1, new ThongBaoPhiDaoJdbc(nguon)
                .layKhoanChuaDongCuaHoDenThang(hoId, THANG.atDay(1)).size());
        assertBang("0", new ThongKeDaoJdbc(nguon).tongThu(
                HOM_NAY.atStartOfDay(), LocalDateTime.now().plusDays(1)));
        assertBang("350000", new ThongKeDaoJdbc(nguon)
                .congNoTheoThang(THANG, THANG.plusMonths(1)).get(0).conNo());
        assertTrue(new BaoCaoThuDaoJdbc(nguon).layDuLieuTheoThang(THANG)
                .isEmpty());
        assertBang("0", new ThongKeKhoanThuDaoJdbc(nguon)
                .tongThu(phiDichVu, THANG));
        assertBang("0", new ThongKeKhoanThuDaoJdbc(nguon)
                .tongThu(quy, THANG));
        assertTrue(dao.dongGopCuaHo(hoId).isEmpty());
        // Thu lại được khoản đó; phiếu hủy giữ số, phiếu mới lấy số sau.
        assertEquals(2, lap(thuQuy).so());
    }

    @Test
    void ac043_phieuHuyConNguyenKemNguoiHuyThoiDiemLyDoVaNhatKy()
            throws SQLException {
        PhieuThu phieu = lap(thuQuy);
        PhienKiemThu.batDau(quanTri);

        service.huyPhieu(phieu.id(), "Thu nhầm hộ");

        BienLai luu = new BienLaiDaoJdbc(nguon).tim(phieu.id())
                .orElseThrow();
        assertTrue(luu.daHuy());
        assertEquals("Test Admin", luu.nguoiHuy());
        assertEquals("Thu nhầm hộ", luu.lyDoHuy());
        assertEquals(HOM_NAY, luu.thoiDiemHuy().toLocalDate());
        assertEquals(2, luu.cacKhoan().size());
        assertEquals(2, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet "
                + "WHERE con_hieu_luc = FALSE"));
        NhatKy nk = new NhatKyDaoJdbc(nguon).danhSachMoiNhat(1).get(0);
        assertEquals(ThaoTac.HUY_PHIEU_THU, nk.thaoTac());
        assertEquals("Phiếu " + phieu.soBienLai() + " (hộ A-101)",
                nk.doiTuong());
        assertEquals("Tổng 400.000 đ; lý do: Thu nhầm hộ", nk.noiDung());
        // Biên lai phiếu đã hủy vẫn in lại được và đếm lần in.
        assertEquals(1, new BienLaiDaoJdbc(nguon)
                .ghiNhanDaIn(phieu.id(), quanTri));
    }

    @Test
    void danhSachChoBietNguoiThuVaPhieuCoTrongNgayKhong()
            throws SQLException {
        lap(thuQuy);
        BienLai homNay = moiNhat();
        sua("UPDATE phieu_thu SET thoi_diem = thoi_diem - INTERVAL 1 DAY, "
                + "nam = YEAR(thoi_diem)");
        BienLai homQua = moiNhat();

        assertEquals(thuQuy.id(), homNay.nguoiThuId());
        assertTrue(homNay.trongNgay());
        assertTrue(!homQua.trongNgay());
    }

    private BienLai moiNhat() {
        return new BienLaiDaoJdbc(nguon).tim(
                new LocPhieuThu(null, null, null, null), null, 1).get(0);
    }

    @Test
    void khongHuyDuocPhieuDaHuy() throws SQLException {
        PhieuThu phieu = lap(thuQuy);
        PhienKiemThu.batDau(thuQuy);
        service.huyPhieu(phieu.id(), "Lần một");

        biTuChoi(phieu, "Phiếu " + phieu.soBienLai() + " đã hủy trước đó.");
        assertEquals("Lần một", chu("SELECT ly_do_huy FROM phieu_thu"));
    }

    @Test
    void thuQuyKhongHuyDuocPhieuNguoiKhacLap() throws SQLException {
        PhieuThu phieu = lap(quanTri);
        PhienKiemThu.batDau(thuQuy);

        biTuChoi(phieu, "Phiếu " + phieu.soBienLai() + " do người khác lập. "
                + "Thủ quỹ chỉ có thể hủy phiếu do mình lập. Vui lòng nhờ Quản "
                + "trị viên.");
        conHieuLuc();
    }

    @Test
    void ac042_phieuNgayTruocKhongHuyDuocKeCaQuanTri() throws SQLException {
        PhieuThu phieu = lap(thuQuy);
        sua("UPDATE phieu_thu SET thoi_diem = thoi_diem - INTERVAL 1 DAY, "
                + "nam = YEAR(thoi_diem)");
        PhienKiemThu.batDau(quanTri);

        biTuChoi(phieu, "Phiếu " + phieu.soBienLai() + " không lập trong hôm "
                + "nay nên không thể hủy.");
        conHieuLuc();
    }

    @Test
    void giaDinh28_huyMotPhieuChiLoaiDongGopCuaPhieuDo() throws SQLException {
        PhieuThu giu = dao.lapPhieu(dongGop("20000"), thuQuy);
        PhieuThu huy = lap(thuQuy);
        PhienKiemThu.batDau(thuQuy);

        service.huyPhieu(huy.id(), "Thu nhầm");

        assertEquals(1, dao.dongGopCuaHo(hoId).get(quy).soLan());
        assertBang("20000", dao.dongGopCuaHo(hoId).get(quy).tong());
        assertBang("20000", new ThongKeKhoanThuDaoJdbc(nguon)
                .tongThu(quy, THANG));
        // Hủy nốt: hộ trở lại "chưa thu" nên ghi 0 đ được (giả định 29).
        service.huyPhieu(giu.id(), "Thu nhầm");
        dao.lapPhieu(dongGop("0"), thuQuy);
        assertTrue(dao.dongGopCuaHo(hoId).get(quy).khongDong());
    }

    @Test
    void giaDinh38_trongNgayTinhTheoGioMayChuDuLieu() throws SQLException {
        PhieuThu phieu = lap(thuQuy);
        PhienKiemThu.batDau(thuQuy);
        // Đồng hồ máy chủ CSDL chạy sang ngày mai, máy thu ngân giữ nguyên.
        PhieuThuService ngayMai = new PhieuThuService(new PhieuThuDaoJdbc(
                () -> {
                    Connection kn = nguon.moKetNoi();
                    try (Statement lenh = kn.createStatement()) {
                        lenh.execute("SET timestamp = "
                                + "UNIX_TIMESTAMP() + 86400");
                    }
                    return kn;
                }));

        assertThrows(LoiNghiepVu.class,
                () -> ngayMai.huyPhieu(phieu.id(), "Thu nhầm"));
        conHieuLuc();
        // Đầu ngày hôm nay vẫn là "trong ngày", trước đó một giây thì không.
        sua("UPDATE phieu_thu SET thoi_diem = "
                + "TIMESTAMP(CURDATE()) - INTERVAL 1 SECOND, "
                + "nam = YEAR(thoi_diem)");
        assertThrows(LoiNghiepVu.class,
                () -> service.huyPhieu(phieu.id(), "Thu nhầm"));
        sua("UPDATE phieu_thu SET thoi_diem = TIMESTAMP(CURDATE()), "
                + "nam = YEAR(thoi_diem)");
        service.huyPhieu(phieu.id(), "Thu nhầm");
    }

    private YeuCauLapPhieu dongGop(String soTien) {
        return new YeuCauLapPhieu(hoId, List.of(DongPhieuThu.dongGop(quy,
                new BigDecimal(soTien))), new BigDecimal(soTien).signum() == 0
                        ? null : HinhThucThanhToan.TIEN_MAT, null, null);
    }

    @Test
    void taiKhoanBiKhoaKhongHuyDuoc() throws SQLException {
        PhieuThu phieu = lap(thuQuy);
        sua("UPDATE tai_khoan SET hoat_dong = FALSE WHERE id = "
                + thuQuy.id());
        PhienKiemThu.batDau(thuQuy);

        assertThrows(LoiTaiKhoanHetQuyen.class,
                () -> service.huyPhieu(phieu.id(), "Thu nhầm"));
        conHieuLuc();
    }

    @Test
    void loiGhiNhatKyThiHoanTacCaGiaoDich() throws SQLException {
        PhieuThu phieu = lap(thuQuy);
        PhienKiemThu.batDau(thuQuy);
        PhieuThuService loi = new PhieuThuService(
                new PhieuThuDaoJdbc(nguon, new NhatKyDao() {
                    @Override
                    public void ghi(Connection kn, int taiKhoanId,
                            ThaoTac thaoTac, String doiTuong, String noiDung)
                            throws SQLException {
                        throw new SQLException("Lỗi giả lập.");
                    }

                    @Override
                    public List<NhatKy> danhSachMoiNhat(int gioiHan) {
                        return List.of();
                    }
                }));

        assertThrows(LoiCsdl.class,
                () -> loi.huyPhieu(phieu.id(), "Thu nhầm"));
        conHieuLuc();
    }

    @Test
    void haiMayCungHuyChiMotMayThanhCong() throws Exception {
        PhieuThu phieu = lap(thuQuy);
        CountDownLatch cho = new CountDownLatch(1);
        ExecutorService may = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> kq = List.of(may.submit(() -> huy(cho,
                    phieu)), may.submit(() -> huy(cho, phieu)));
            cho.countDown();
            int thanhCong = 0;
            for (Future<Boolean> f : kq) {
                thanhCong += f.get(30, TimeUnit.SECONDS) ? 1 : 0;
            }
            assertEquals(1, thanhCong);
            assertEquals(1, dem("SELECT COUNT(*) FROM nhat_ky "
                    + "WHERE thao_tac = 'HUY_PHIEU_THU'"));
        } finally {
            may.shutdownNow();
        }
    }

    private boolean huy(CountDownLatch cho, PhieuThu phieu)
            throws InterruptedException {
        cho.await();
        try {
            dao.huyPhieu(phieu.id(), "Thu nhầm", thuQuy, true);
            return true;
        } catch (IllegalStateException e) {
            return false;
        }
    }

    private PhieuThu lap(NguoiDung nguoiThu) {
        return dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(phiDichVu, phaiNopId,
                        new BigDecimal("350000")),
                DongPhieuThu.dongGop(quy, new BigDecimal("50000"))),
                HinhThucThanhToan.TIEN_MAT, null, null), nguoiThu);
    }

    private void biTuChoi(PhieuThu phieu, String cau) {
        assertEquals(cau, assertThrows(LoiNghiepVu.class,
                () -> service.huyPhieu(phieu.id(), "Thử lại"))
                .getMessage());
    }

    private void conHieuLuc() throws SQLException {
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu WHERE da_huy"));
        assertEquals(2, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet "
                + "WHERE con_hieu_luc"));
        assertEquals(0, soKhoanNo());
    }

    private int soKhoanNo() {
        return new TraCuuPhiDaoJdbc(nguon).layKhoanNoTheoHo(hoId).size();
    }

    private static void assertBang(String mong, BigDecimal thuc) {
        assertEquals(0, new BigDecimal(mong).compareTo(thuc),
                () -> mong + " khác " + thuc);
    }

    private void sua(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate(sql);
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

    private int dem(String sql) throws SQLException {
        return Integer.parseInt(chu(sql));
    }

    private String chu(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql);
                ResultSet kq = ps.executeQuery()) {
            kq.next();
            return kq.getString(1);
        }
    }
}
