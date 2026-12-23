package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauLapPhieu;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử hộp trắng {@link PhieuThuService#kiemTra}: mỗi test đi một
 * đường cơ bản K1–K12 trong {@code docs/testing/test-case.md}, mục 4.2.
 * DAO giả, không cần MySQL.
 */
class PhieuThuServiceTest {

    /** DAO giả: ghi lại phiếu được gửi xuống, không lưu gì thật. */
    private static final class PhieuThuDaoGia implements PhieuThuDao {
        private final List<YeuCauLapPhieu> daLap = new ArrayList<>();
        private NguoiDung nguoiThu;
        private final List<String> huy = new ArrayList<>();
        private RuntimeException loiHuy;

        @Override
        public Optional<PhieuThu> timPhieu(PhieuChuaRo chuaRo) {
            return Optional.empty();
        }

        @Override
        public String huyPhieu(int phieuId, String lyDo, NguoiDung nguoi,
                boolean chiPhieuCuaMinh) {
            huy.add(phieuId + "|" + lyDo + "|" + chiPhieuCuaMinh);
            if (loiHuy != null) {
                throw loiHuy;
            }
            return "PT-2026-00001";
        }

        @Override
        public PhieuThu lapPhieu(YeuCauLapPhieu yc, NguoiDung nguoiThu) {
            daLap.add(yc);
            this.nguoiThu = nguoiThu;
            return new PhieuThu(daLap.size(), 2026, daLap.size(), yc.hoId(),
                    BigDecimal.ZERO, yc.hinhThuc(),
                    LocalDateTime.of(2026, 12, 3, 9, 0));
        }

        @Override
        public Map<Integer, TrangThaiDongGop> dongGopCuaHo(int hoId) {
            return Map.of();
        }
    }

    private static final HinhThucThanhToan TIEN_MAT =
            HinhThucThanhToan.TIEN_MAT;

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    private static YeuCauLapPhieu phieu(List<DongPhieuThu> cacDong,
            HinhThucThanhToan hinhThuc) {
        return new YeuCauLapPhieu(1, cacDong, hinhThuc, null, null);
    }

    private static DongPhieuThu quy(int id, String soTien) {
        return DongPhieuThu.dongGop(id, new BigDecimal(soTien));
    }

    private static String loi(YeuCauLapPhieu yc) {
        return assertThrows(LoiNghiepVu.class,
                () -> PhieuThuService.kiemTra(yc)).getMessage();
    }

    @Test
    void k1_chuaChonHoBiTuChoi() {
        assertEquals("Vui lòng chọn hộ gia đình.", loi(null));
        assertEquals("Vui lòng chọn hộ gia đình.", loi(new YeuCauLapPhieu(0,
                List.of(quy(10, "50000")), TIEN_MAT, null, null)));
    }

    @Test
    void k2_phieuKhongCoDongNaoBiTuChoi() {
        assertEquals("Phiếu chưa có khoản nào.",
                loi(phieu(List.of(), TIEN_MAT)));
        assertEquals("Phiếu chưa có khoản nào.", loi(phieu(null, TIEN_MAT)));
    }

    @Test
    void k3_soTienAmHoacTrongBiTuChoi() {
        assertEquals("Số tiền không được để trống hay âm.",
                loi(phieu(List.of(quy(10, "-1")), TIEN_MAT)));
        assertEquals("Số tiền không được để trống hay âm.",
                loi(phieu(List.of(DongPhieuThu.dongGop(10, null)),
                        TIEN_MAT)));
    }

    @Test
    void k4_soTienCoSoLeBiTuChoi() {
        assertEquals("Số tiền tính theo đồng, không có số lẻ.",
                loi(phieu(List.of(quy(10, "50000.5")), TIEN_MAT)));
        // 50000.00 vẫn là số nguyên đồng.
        PhieuThuService.kiemTra(phieu(List.of(quy(10, "50000.00")),
                TIEN_MAT));
    }

    @Test
    void k5_haiDongCungMotQuyBiTuChoi() {
        assertEquals("Mỗi khoản chỉ ghi một lần trong một phiếu.",
                loi(phieu(List.of(quy(10, "50000"), quy(10, "20000")),
                        TIEN_MAT)));
    }

    @Test
    void k6_haiDongCungMotKhoanPhaiNopBiTuChoi() {
        DongPhieuThu dong = DongPhieuThu.khoanPhaiNop(15, 101,
                new BigDecimal("362500"));
        assertEquals("Mỗi khoản chỉ ghi một lần trong một phiếu.",
                loi(phieu(List.of(dong, dong), TIEN_MAT)));
    }

    @Test
    void k7_coTienMaChuaChonHinhThucBiTuChoi() {
        assertEquals("Vui lòng chọn hình thức thanh toán.",
                loi(phieu(List.of(quy(10, "1")), null)));
    }

    @Test
    void k8_bienDoDaiHoTenNguoiNop() {
        YeuCauLapPhieu du = new YeuCauLapPhieu(1, List.of(quy(10, "1000")),
                TIEN_MAT, "a".repeat(100), null);
        assertSame(du, PhieuThuService.kiemTra(du));
        assertEquals("Họ tên người nộp tối đa 100 ký tự.",
                loi(new YeuCauLapPhieu(1, List.of(quy(10, "1000")), TIEN_MAT,
                        "a".repeat(101), null)));
    }

    @Test
    void k9_bienDoDaiGhiChu() {
        YeuCauLapPhieu du = new YeuCauLapPhieu(1, List.of(quy(10, "1000")),
                TIEN_MAT, null, "g".repeat(255));
        assertSame(du, PhieuThuService.kiemTra(du));
        assertEquals("Ghi chú tối đa 255 ký tự.",
                loi(new YeuCauLapPhieu(1, List.of(quy(10, "1000")), TIEN_MAT,
                        null, "g".repeat(256))));
    }

    @Test
    void k10_phieuToan0dThiBoHinhThucThanhToan() {
        YeuCauLapPhieu yc = phieu(List.of(quy(10, "0"), quy(11, "0")),
                TIEN_MAT);
        YeuCauLapPhieu ketQua = PhieuThuService.kiemTra(yc);
        assertNull(ketQua.hinhThuc());
        assertEquals(yc.cacDong(), ketQua.cacDong());
    }

    @Test
    void k11_ac022_dongGop1dCoHinhThucLaHopLe() {
        YeuCauLapPhieu yc = phieu(List.of(quy(10, "1"), quy(11, "0")),
                HinhThucThanhToan.CHUYEN_KHOAN);
        assertSame(yc, PhieuThuService.kiemTra(yc));
    }

    @Test
    void k12_dongKhoanPhaiNopHopLe() {
        YeuCauLapPhieu yc = phieu(List.of(
                DongPhieuThu.khoanPhaiNop(15, 101, new BigDecimal("362500")),
                DongPhieuThu.khoanPhaiNop(16, 102, new BigDecimal("507500"))),
                TIEN_MAT);
        assertSame(yc, PhieuThuService.kiemTra(yc));
    }

    @Test
    void us014_thuQuyChiDuocHuyPhieuCuaMinhConQuanTriThiMoiPhieu() {
        PhieuThuDaoGia dao = new PhieuThuDaoGia();
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy01", "Nguyễn Văn Hùng",
                VaiTro.THU_QUY));
        new PhieuThuService(dao).huyPhieu(7, "  Thu\n\nnhầm  ");
        PhienDangNhap.batDau(new NguoiDung(1, "admin", "Quản trị",
                VaiTro.QUAN_TRI));
        new PhieuThuService(dao).huyPhieu(8, "Thu nhầm");

        assertEquals(List.of("7|Thu nhầm|true", "8|Thu nhầm|false"),
                dao.huy);
    }

    @Test
    void us014_thieuLyDoHoacQuaDaiThiKhongHuy() {
        PhieuThuDaoGia dao = new PhieuThuDaoGia();
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy01", "Nguyễn Văn Hùng",
                VaiTro.THU_QUY));
        PhieuThuService service = new PhieuThuService(dao);

        for (String lyDo : new String[] {null, "", "   "}) {
            assertEquals("Vui lòng nhập lý do hủy phiếu.", assertThrows(
                    LoiNghiepVu.class, () -> service.huyPhieu(7, lyDo))
                    .getMessage());
        }
        assertThrows(LoiNghiepVu.class,
                () -> service.huyPhieu(7, "a".repeat(201)));
        assertTrue(dao.huy.isEmpty());
        service.huyPhieu(7, "a".repeat(200));
        assertEquals(1, dao.huy.size());
    }

    @Test
    void us014_chuaDangNhapKhongHuyDuocVaLoiNghiepVuGiuCauBao() {
        PhieuThuDaoGia dao = new PhieuThuDaoGia();
        PhieuThuService service = new PhieuThuService(dao);
        PhienDangNhap.ketThuc();
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.huyPhieu(7, "Thu nhầm"));
        assertTrue(dao.huy.isEmpty());

        PhienDangNhap.batDau(new NguoiDung(2, "thuquy01", "Nguyễn Văn Hùng",
                VaiTro.THU_QUY));
        dao.loiHuy = new IllegalStateException("Phiếu đã hủy trước đó.");
        assertEquals("Phiếu đã hủy trước đó.", assertThrows(
                LoiNghiepVu.class, () -> service.huyPhieu(7, "Thu nhầm"))
                .getMessage());
    }

    @Test
    void ac037_nguoiThuLaNguoiDangDangNhap() {
        PhieuThuDaoGia dao = new PhieuThuDaoGia();
        NguoiDung thuQuy = new NguoiDung(2, "thuquy01", "Nguyễn Văn Hùng",
                VaiTro.THU_QUY);
        PhienDangNhap.batDau(thuQuy);

        new PhieuThuService(dao).lapPhieu(
                phieu(List.of(quy(10, "50000")), TIEN_MAT));

        assertEquals(thuQuy, dao.nguoiThu);
        assertEquals(1, dao.daLap.size());
    }

    @Test
    void chuaDangNhapThiKhongLapDuocPhieu() {
        PhieuThuDaoGia dao = new PhieuThuDaoGia();
        assertThrows(LoiKhongCoQuyen.class, () -> new PhieuThuService(dao)
                .lapPhieu(phieu(List.of(quy(10, "50000")), TIEN_MAT)));
        assertTrue(dao.daLap.isEmpty());
    }

    @Test
    void giaDinh34_daoTuChoiKhoanPhaiNopThanhLoiNghiepVu() {
        String cauBao = "Số tiền khoản Phí dịch vụ tháng 12/2026 vừa đổi "
                + "thành 300.000 đ. Vui lòng tra cứu lại công nợ của hộ rồi "
                + "thu.";
        PhieuThuDao dao = new PhieuThuDao() {
            @Override
            public PhieuThu lapPhieu(YeuCauLapPhieu yc, NguoiDung nguoiThu) {
                throw new IllegalStateException(cauBao);
            }

            @Override
            public Map<Integer, TrangThaiDongGop> dongGopCuaHo(int hoId) {
                return Map.of();
            }

            @Override
            public Optional<PhieuThu> timPhieu(PhieuChuaRo chuaRo) {
                return Optional.empty();
            }

            @Override
            public String huyPhieu(int phieuId, String lyDo,
                    NguoiDung nguoiHuy, boolean chiPhieuCuaMinh) {
                return "";
            }
        };
        PhienDangNhap.batDau(new NguoiDung(2, "thuquy01", "Nguyễn Văn Hùng",
                VaiTro.THU_QUY));

        LoiNghiepVu loi = assertThrows(LoiNghiepVu.class,
                () -> new PhieuThuService(dao).lapPhieu(phieu(List.of(
                        DongPhieuThu.khoanPhaiNop(3, 7,
                                new BigDecimal("377500"))), TIEN_MAT)));
        assertEquals(cauBao, loi.getMessage());
    }
}
