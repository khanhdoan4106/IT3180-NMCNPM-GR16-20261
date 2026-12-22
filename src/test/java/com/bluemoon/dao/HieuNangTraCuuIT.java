package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.NoDongService;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.ThongKeKhoanThuService;
import com.bluemoon.service.TraCuuPhiService;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * NFR-005, AC-032: các màn tra cứu trả kết quả dưới 3 giây trên MySQL thật
 * với dữ liệu cỡ một chung cư sau một năm: 500 hộ, 2.000 nhân khẩu, 12 tháng
 * đã chốt (12.000 khoản phải nộp), 5.500 phiếu thu.
 *
 * <p>Đo từ lúc gọi tầng nghiệp vụ tới khi có kết quả, gồm cả mở kết nối,
 * không gồm thời gian vẽ giao diện.
 */
class HieuNangTraCuuIT {

    private static final long GIOI_HAN_MS = 3000;
    private static final NguonKetNoi NGUON = CsdlKiemThu.nguonUngDung();

    /** Tháng đã chốt đầu tiên; mọi tháng đều ở quá khứ. */
    private static final YearMonth THANG_DAU =
            YearMonth.now().minusMonths(12);

    @BeforeAll
    static void sinhDuLieu() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        NguoiDung quanTri = CsdlKiemThu.taoQuanTriVien(NGUON);
        PhienKiemThu.batDau(quanTri);
        int nguoi = quanTri.id();
        String ngayDau = THANG_DAU.atDay(1).toString();
        try (Connection kn = NGUON.moKetNoi();
                Statement lenh = kn.createStatement()) {
            kn.setAutoCommit(false);
            lenh.execute("SET SESSION cte_max_recursion_depth = 5000");
            lenh.executeUpdate("INSERT INTO ho_gia_dinh (ma_can_ho, "
                    + "loai_can_ho, tang, dien_tich, ngay_chuyen_den) "
                    + day(500) + "SELECT CONCAT('A', LPAD(n, 4, '0')), "
                    + "'CAN_HO', 1 + n % 30, 50 + n % 70, '" + ngayDau
                    + "' FROM so");
            lenh.executeUpdate("INSERT INTO nhan_khau (ho_id, ho_ten, "
                    + "ngay_sinh, gioi_tinh, quan_he) "
                    + day(4) + "SELECT h.id, CONCAT('Người ', h.id, '-', n), "
                    + "'1990-01-01', 'NAM', IF(n = 1, 'CHU_HO', 'KHAC') "
                    + "FROM ho_gia_dinh h CROSS JOIN so");
            lenh.executeUpdate("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                    + "don_gia, tu_ngay) VALUES ('Phí dịch vụ', 'BAT_BUOC', "
                    + "'THEO_DIEN_TICH', 5000, '" + ngayDau + "'), "
                    + "('Phí quản lý', 'BAT_BUOC', 'THEO_DIEN_TICH', 7000, '"
                    + ngayDau + "')");
            lenh.executeUpdate("INSERT INTO khoan_phi (ten, loai, cach_tinh, "
                    + "tu_ngay, den_ngay) VALUES ('Quỹ khuyến học', "
                    + "'TU_NGUYEN', 'KHONG_CO_DINH', '" + ngayDau + "', '"
                    + LocalDate.now() + "')");
            lenh.executeUpdate("INSERT INTO dot_thu (thang, nguoi_chot) "
                    + day(12) + "SELECT DATE_ADD('" + ngayDau
                    + "', INTERVAL n - 1 MONTH), " + nguoi + " FROM so");
            lenh.executeUpdate("INSERT INTO phai_nop (dot_thu_id, ho_id, "
                    + "khoan_phi_id, dien_tich, don_gia, so_tien_goc, "
                    + "so_tien) SELECT d.id, h.id, k.id, h.dien_tich, "
                    + "k.don_gia, h.dien_tich * k.don_gia, "
                    + "h.dien_tich * k.don_gia FROM dot_thu d "
                    + "CROSS JOIN ho_gia_dinh h CROSS JOIN khoan_phi k "
                    + "WHERE k.loai = 'BAT_BUOC'");
            // 400 hộ đóng đủ 9 tháng đầu, 100 hộ còn lại đóng 5 tháng đầu.
            lenh.executeUpdate("INSERT INTO phieu_thu (nam, so, ho_id, "
                    + "tong_tien, hinh_thuc, nguoi_thu, thoi_diem) "
                    + "SELECT YEAR(d.thang), ROW_NUMBER() OVER (PARTITION BY "
                    + "YEAR(d.thang) ORDER BY d.thang, p.ho_id), p.ho_id, "
                    + "SUM(p.so_tien), 'TIEN_MAT', " + nguoi + ", "
                    + "TIMESTAMP(d.thang, '09:00:00') FROM phai_nop p "
                    + "JOIN dot_thu d ON d.id = p.dot_thu_id "
                    + "WHERE d.thang < DATE_ADD('" + ngayDau + "', INTERVAL "
                    + "IF(p.ho_id % 5 = 0, 5, 9) MONTH) "
                    + "GROUP BY d.thang, p.ho_id");
            lenh.executeUpdate("INSERT INTO phieu_thu_chi_tiet "
                    + "(phieu_thu_id, khoan_phi_id, phai_nop_id, so_tien) "
                    + "SELECT t.id, p.khoan_phi_id, p.id, p.so_tien "
                    + "FROM phai_nop p "
                    + "JOIN dot_thu d ON d.id = p.dot_thu_id "
                    + "JOIN phieu_thu t ON t.ho_id = p.ho_id "
                    + "AND t.thoi_diem = TIMESTAMP(d.thang, '09:00:00')");
            // Thêm 1.600 phiếu đóng góp tự nguyện trong tháng đầu.
            lenh.executeUpdate("INSERT INTO phieu_thu (nam, so, ho_id, "
                    + "tong_tien, hinh_thuc, nguoi_thu, thoi_diem) "
                    + day(1600) + "SELECT " + THANG_DAU.getYear()
                    + ", 50000 + n, (SELECT MIN(id) FROM ho_gia_dinh) "
                    + "+ n % 500, 20000, 'TIEN_MAT', " + nguoi + ", '"
                    + ngayDau + " 10:00:00' FROM so");
            lenh.executeUpdate("INSERT INTO phieu_thu_chi_tiet "
                    + "(phieu_thu_id, khoan_phi_id, so_tien) "
                    + "SELECT t.id, k.id, 20000 FROM phieu_thu t "
                    + "JOIN khoan_phi k ON k.loai = 'TU_NGUYEN' "
                    + "WHERE t.so > 50000");
            kn.commit();
            // Vừa chèn hàng loạt thì MySQL chưa có thống kê bảng và chọn kế
            // hoạch chậm; CSDL dùng hằng ngày luôn đã có thống kê.
            lenh.execute("ANALYZE TABLE ho_gia_dinh, nhan_khau, khoan_phi, "
                    + "dot_thu, phai_nop, phieu_thu, phieu_thu_chi_tiet");
        }
        assertEquals(500, dem("ho_gia_dinh"));
        assertEquals(2000, dem("nhan_khau"));
        assertEquals(12000, dem("phai_nop"));
        assertEquals(5700, dem("phieu_thu"));
    }

    @AfterAll
    static void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void traCuuPhiDuoi3Giay() {
        TraCuuPhiService service =
                new TraCuuPhiService(new TraCuuPhiDaoJdbc(NGUON));

        var ds = do_("Tra cứu phí: danh sách hộ", () -> service.timHo(""));
        assertEquals(500, ds.size());
        var no = do_("Tra cứu phí: khoản nợ một hộ",
                () -> service.layCongNoCuaHo(ds.get(0).hoId()));
        assertTrue(!no.cacKhoanNo().isEmpty());
    }

    @Test
    void hoNoDongDuoi3Giay() {
        NoDongService service = new NoDongService(new NoDongDaoJdbc(NGUON));

        assertEquals(500,
                do_("Hộ nợ đọng", service::danhSachNoDong).size());
    }

    @Test
    void thongKeTheoKhoanThuDuoi3Giay() {
        ThongKeKhoanThuService service = new ThongKeKhoanThuService(
                new KhoanPhiDaoJdbc(NGUON),
                new ThongKeKhoanThuDaoJdbc(NGUON));

        for (var khoan : service.danhSachKhoan()) {
            var thang = service.cacThangDaChot(khoan.id());
            var kq = do_("Thống kê theo khoản thu: " + khoan.ten(),
                    () -> service.thongKe(khoan.id(),
                            thang.isEmpty() ? null : thang.get(0)));
            assertTrue(kq.tongThu().signum() > 0);
        }
    }

    @Test
    void baoCaoThuDuoi3Giay() {
        BaoCaoThuService service =
                new BaoCaoThuService(new BaoCaoThuDaoJdbc(NGUON));

        var baoCao = do_("Báo cáo thu tháng nhiều phiếu nhất",
                () -> service.taoBaoCao(THANG_DAU));
        assertEquals(2100, baoCao.cacPhieu().size());
    }

    /** Chạy, in thời gian ra log và chặn nếu quá giới hạn. */
    private static <T> T do_(String ten, Supplier<T> viec) {
        long batDau = System.nanoTime();
        T ketQua = viec.get();
        long ms = (System.nanoTime() - batDau) / 1_000_000;
        System.out.println("[NFR-005] " + ten + ": " + ms + " ms");
        assertTrue(ms < GIOI_HAN_MS, ten + " mất " + ms + " ms");
        return ketQua;
    }

    /** Bảng tạm {@code so(n)} gồm các số từ 1 đến {@code toi}. */
    private static String day(int toi) {
        return "WITH RECURSIVE so (n) AS (SELECT 1 UNION ALL "
                + "SELECT n + 1 FROM so WHERE n < " + toi + ") ";
    }

    private static int dem(String bang) throws SQLException {
        try (Connection kn = NGUON.moKetNoi();
                Statement lenh = kn.createStatement();
                ResultSet kq = lenh.executeQuery(
                        "SELECT COUNT(*) FROM " + bang)) {
            kq.next();
            return kq.getInt(1);
        }
    }
}
