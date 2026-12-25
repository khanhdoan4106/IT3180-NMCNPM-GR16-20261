package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauLapPhieu;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Đóng góp tự nguyện (US-007) và phần lập phiếu dùng chung, với DAO giả.
 * Mọi ngày tính theo hôm nay của đồng hồ test.
 */
class DongGopServiceTest {

    private static final LocalDate HOM_NAY = LocalDate.now();
    private static final Clock DONG_HO = Clock.fixed(
            HOM_NAY.atTime(9, 0).atZone(ZoneId.systemDefault()).toInstant(),
            ZoneId.systemDefault());

    private final List<KhoanPhi> cacKhoan = new ArrayList<>();
    private final PhieuThuGia phieuDao = new PhieuThuGia();
    private DongGopService service;

    @BeforeEach
    void datLai() {
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        cacKhoan.add(quy(10, "Quỹ vì người nghèo", HOM_NAY.minusDays(5),
                HOM_NAY.plusDays(20), TrangThaiKhoanPhi.DANG_THU));
        cacKhoan.add(quy(11, "Quỹ khuyến học", HOM_NAY.minusDays(1),
                HOM_NAY.plusDays(30), TrangThaiKhoanPhi.DANG_THU));
        cacKhoan.add(quy(12, "Quỹ đã hết hạn", HOM_NAY.minusDays(40),
                HOM_NAY.minusDays(1), TrangThaiKhoanPhi.DANG_THU));
        cacKhoan.add(quy(13, "Quỹ chưa mở", HOM_NAY.plusDays(1),
                HOM_NAY.plusDays(10), TrangThaiKhoanPhi.DANG_THU));
        cacKhoan.add(quy(14, "Quỹ đã đóng", HOM_NAY.minusDays(5),
                HOM_NAY.plusDays(5), TrangThaiKhoanPhi.DA_DONG));
        cacKhoan.add(new KhoanPhi(15, "Phí dịch vụ", LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.THEO_DIEN_TICH, BigDecimal.valueOf(5000),
                HOM_NAY.minusYears(1), null, TrangThaiKhoanPhi.DANG_THU,
                null));
        service = new DongGopService(new HoGia(), new KhoanGia(), phieuDao,
                DONG_HO);
    }

    @AfterEach
    void ketThuc() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void quyDangMoChiGomQuyTuNguyenTrongThoiGianThu() {
        assertEquals(List.of(10, 11), service.quyDangMo().stream()
                .map(KhoanPhi::id).toList());
    }

    @Test
    void ac024_nhieuQuyLuuRiengTungDongTrongMotPhieu() {
        Map<Integer, BigDecimal> soTien = new LinkedHashMap<>();
        soTien.put(10, new BigDecimal("150000"));
        soTien.put(11, new BigDecimal("50000"));

        PhieuThu phieu = service.ghiDongGop(1, soTien,
                HinhThucThanhToan.TIEN_MAT, "Nguyễn Văn A", null);

        assertEquals(1, phieuDao.daLap.size());
        YeuCauLapPhieu yc = phieuDao.daLap.get(0);
        assertEquals(List.of(DongPhieuThu.dongGop(10,
                new BigDecimal("150000")), DongPhieuThu.dongGop(11,
                new BigDecimal("50000"))), yc.cacDong());
        assertEquals(0, new BigDecimal("200000")
                .compareTo(phieu.tongTien()));
        // AC-037: người thu là người đang đăng nhập.
        assertEquals(2, phieuDao.nguoiThu);
    }

    @Test
    void ac023_ghi0dLaKhongDongVaKhongCanHinhThuc() {
        PhieuThu phieu = service.ghiDongGop(1,
                Map.of(10, BigDecimal.ZERO), HinhThucThanhToan.TIEN_MAT,
                null, null);

        assertNull(phieuDao.daLap.get(0).hinhThuc());
        assertEquals(0, phieu.tongTien().signum());
        assertTrue(new TrangThaiDongGop(1, BigDecimal.ZERO).khongDong());
        assertEquals("Không đóng góp",
                new TrangThaiDongGop(1, BigDecimal.ZERO).getNhan());
        assertEquals("Chưa đóng góp", TrangThaiDongGop.CHUA_THU.getNhan());
        assertEquals("Đã đóng góp",
                new TrangThaiDongGop(2, BigDecimal.TEN).getNhan());
    }

    @Test
    void giaDinh29_khongGhi0dChoQuyDaCoLanGhi() {
        phieuDao.dongGop.put(10, new TrangThaiDongGop(1,
                new BigDecimal("50000")));

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.ghiDongGop(1, Map.of(10, BigDecimal.ZERO),
                        HinhThucThanhToan.TIEN_MAT, null, null));
        assertEquals("Hộ đã có lần ghi cho Quỹ vì người nghèo nên không thể "
                + "ghi 0 đ.", loi.getMessage());
        assertTrue(phieuDao.daLap.isEmpty());
        // Đóng thêm tiền vẫn được (giả định 29: đóng nhiều lần).
        service.ghiDongGop(1, Map.of(10, BigDecimal.TEN),
                HinhThucThanhToan.TIEN_MAT, null, null);
        assertEquals(1, phieuDao.daLap.size());
    }

    @Test
    void quyKhongConMoBiTuChoi() {
        assertThrows(LoiNghiepVu.class, () -> service.ghiDongGop(1,
                Map.of(12, BigDecimal.TEN), HinhThucThanhToan.TIEN_MAT, null,
                null));
        assertThrows(LoiNghiepVu.class, () -> service.ghiDongGop(1,
                Map.of(15, BigDecimal.TEN), HinhThucThanhToan.TIEN_MAT, null,
                null));
        assertTrue(phieuDao.daLap.isEmpty());
    }

    @Test
    void thieuDuLieuBiTuChoiTruocKhiGhi() {
        assertThrows(LoiNghiepVu.class, () -> service.ghiDongGop(1,
                Map.of(), HinhThucThanhToan.TIEN_MAT, null, null));
        assertThrows(LoiNghiepVu.class, () -> service.ghiDongGop(0,
                Map.of(10, BigDecimal.TEN), HinhThucThanhToan.TIEN_MAT, null,
                null));
        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.ghiDongGop(1, Map.of(10, BigDecimal.TEN), null,
                        null, null));
        assertEquals("Vui lòng chọn hình thức thanh toán.", loi.getMessage());
        assertThrows(LoiNghiepVu.class, () -> service.ghiDongGop(1,
                Map.of(10, new BigDecimal("-1")), HinhThucThanhToan.TIEN_MAT,
                null, null));
        assertThrows(LoiNghiepVu.class, () -> service.ghiDongGop(1,
                Map.of(10, new BigDecimal("10.5")),
                HinhThucThanhToan.TIEN_MAT, null, null));
        assertThrows(LoiNghiepVu.class, () -> service.ghiDongGop(1,
                Map.of(10, BigDecimal.TEN), HinhThucThanhToan.TIEN_MAT,
                "x".repeat(101), null));
        assertTrue(phieuDao.daLap.isEmpty());
    }

    @Test
    void quanTriVienCungGhiDuoc() {
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        service.ghiDongGop(1, Map.of(11, BigDecimal.TEN),
                HinhThucThanhToan.CHUYEN_KHOAN, null, null);
        assertEquals(1, phieuDao.nguoiThu);
    }

    @Test
    void chuaDangNhapBiTuChoiTruocKhiDocGhi() {
        PhienDangNhap.ketThuc();

        assertThrows(LoiKhongCoQuyen.class, service::quyDangMo);
        assertThrows(LoiKhongCoQuyen.class, service::danhSachHo);
        assertThrows(LoiKhongCoQuyen.class, () -> service.dongGopCuaHo(1));
        assertThrows(LoiKhongCoQuyen.class, () -> service.ghiDongGop(1,
                Map.of(10, BigDecimal.TEN), HinhThucThanhToan.TIEN_MAT, null,
                null));
        assertThrows(LoiKhongCoQuyen.class, () -> new PhieuThuService(
                phieuDao).lapPhieu(new YeuCauLapPhieu(1, List.of(
                        DongPhieuThu.dongGop(10, BigDecimal.TEN)),
                        HinhThucThanhToan.TIEN_MAT, null, null)));
        assertTrue(phieuDao.daLap.isEmpty());
    }

    @Test
    void phanLapPhieuDungChungNhanKhoanPhaiNop() {
        PhieuThuService chung = new PhieuThuService(phieuDao);

        chung.lapPhieu(new YeuCauLapPhieu(1, List.of(
                DongPhieuThu.khoanPhaiNop(15, 101, new BigDecimal("362500")),
                DongPhieuThu.dongGop(10, BigDecimal.ZERO)),
                HinhThucThanhToan.TIEN_MAT, null, null));

        assertFalse(phieuDao.daLap.get(0).cacDong().get(0).laDongGop());
        assertThrows(LoiNghiepVu.class, () -> chung.lapPhieu(
                new YeuCauLapPhieu(1, List.of(
                        DongPhieuThu.khoanPhaiNop(15, 101, BigDecimal.TEN),
                        DongPhieuThu.khoanPhaiNop(15, 101, BigDecimal.TEN)),
                        HinhThucThanhToan.TIEN_MAT, null, null)));
        assertThrows(LoiNghiepVu.class, () -> chung.lapPhieu(
                new YeuCauLapPhieu(1, List.of(),
                        HinhThucThanhToan.TIEN_MAT, null, null)));
    }

    @Test
    void ac033_thuChiKhoanBatBuocKhongNhapQuyVanLapDuocPhieu() {
        PhieuThu phieu = service.thuTien(1, List.of(khoanNo()), Map.of(),
                HinhThucThanhToan.TIEN_MAT, null, null);

        assertEquals(List.of(khoanNo()), phieuDao.daLap.get(0).cacDong());
        assertEquals(0, new BigDecimal("362500")
                .compareTo(phieu.tongTien()));
    }

    @Test
    void thuChiQuyKhongChonKhoanBatBuoc() {
        service.thuTien(1, List.of(), Map.of(10, BigDecimal.TEN),
                HinhThucThanhToan.TIEN_MAT, null, null);

        assertEquals(List.of(DongPhieuThu.dongGop(10, BigDecimal.TEN)),
                phieuDao.daLap.get(0).cacDong());
    }

    @Test
    void thuCaKhoanBatBuocVaQuyTrongMotPhieu() {
        service.thuTien(1, List.of(khoanNo()), Map.of(10, BigDecimal.TEN),
                HinhThucThanhToan.CHUYEN_KHOAN, null, null);

        assertEquals(List.of(khoanNo(),
                DongPhieuThu.dongGop(10, BigDecimal.TEN)),
                phieuDao.daLap.get(0).cacDong());
    }

    @Test
    void khongChonKhoanVaKhongNhapQuyThiBaoLoi() {
        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> service.thuTien(1, List.of(), Map.of(),
                        HinhThucThanhToan.TIEN_MAT, null, null));

        assertEquals("Vui lòng chọn khoản cần thu hoặc nhập tiền đóng góp.",
                loi.getMessage());
        assertTrue(phieuDao.daLap.isEmpty());
    }

    private static DongPhieuThu khoanNo() {
        return DongPhieuThu.khoanPhaiNop(15, 101, new BigDecimal("362500"));
    }

    private static KhoanPhi quy(int id, String ten, LocalDate tu,
            LocalDate den, TrangThaiKhoanPhi trangThai) {
        return new KhoanPhi(id, ten, LoaiKhoanPhi.TU_NGUYEN,
                CachTinhPhi.KHONG_CO_DINH, null, tu, den, trangThai, null);
    }

    /** Chỉ đọc danh sách khoản; không mở kết nối. */
    private final class KhoanGia extends KhoanPhiDaoJdbc {
        KhoanGia() {
            super(() -> {
                throw new java.sql.SQLException("Không dùng CSDL");
            });
        }

        @Override
        public List<KhoanPhi> layDanhSach() {
            return new ArrayList<>(cacKhoan);
        }
    }

    /** Chỉ đọc danh sách hộ; không mở kết nối. */
    private static final class HoGia extends HoGiaDinhDaoJdbc {
        HoGia() {
            super(() -> {
                throw new java.sql.SQLException("Không dùng CSDL");
            });
        }

        @Override
        public List<HoGiaDinh> layDanhSachDangO() {
            return List.of();
        }
    }

    /** Ghi lại phiếu được yêu cầu lập. */
    private static final class PhieuThuGia implements PhieuThuDao {
        private final List<YeuCauLapPhieu> daLap = new ArrayList<>();
        private final Map<Integer, TrangThaiDongGop> dongGop =
                new HashMap<>();
        private int nguoiThu;

        @Override
        public Optional<PhieuThu> timPhieu(PhieuChuaRo chuaRo) {
            return Optional.empty();
        }

        @Override
        public String huyPhieu(int phieuId, String lyDo, NguoiDung nguoi,
                boolean chiPhieuCuaMinh) {
            return "PT-2026-00001";
        }

        @Override
        public PhieuThu lapPhieu(YeuCauLapPhieu yc, NguoiDung nguoi) {
            daLap.add(yc);
            nguoiThu = nguoi.id();
            BigDecimal tong = yc.cacDong().stream().map(DongPhieuThu::soTien)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new PhieuThu(daLap.size(), HOM_NAY.getYear(),
                    daLap.size(), yc.hoId(), tong, yc.hinhThuc(),
                    LocalDateTime.now());
        }

        @Override
        public Map<Integer, TrangThaiDongGop> dongGopCuaHo(int hoId) {
            return dongGop;
        }
    }
}
