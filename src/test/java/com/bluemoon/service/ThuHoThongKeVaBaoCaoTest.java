package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BaoCaoThuDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.ThongKeKhoanThuDao;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import com.bluemoon.util.XuatExcel;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Kiểm thử đơn vị tách thu hộ khỏi thống kê và báo cáo thu (AC-117, 118). */
class ThuHoThongKeVaBaoCaoTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);
    private static final LocalDate NGAY = LocalDate.of(2026, 1, 1);

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    @Test
    void thongKeKhoanThu_AnVaChanKhoanThuHo() {
        PhienDangNhap.batDau(QUAN_TRI);
        KhoanPhi phiQl = new KhoanPhi(1, "Phí quản lý",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                new BigDecimal("7000"), NGAY, null,
                TrangThaiKhoanPhi.DANG_THU, null);
        KhoanPhi tienDien = new KhoanPhi(2, "Tiền điện",
                LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THU_HO, null,
                NGAY, null, TrangThaiKhoanPhi.DANG_THU, null);

        ThongKeKhoanThuService service = new ThongKeKhoanThuService(
                taoKhoanPhiDaoGia(List.of(phiQl, tienDien)),
                new ThongKeKhoanThuDao() {
                    @Override
                    public List<YearMonth> cacThangDaChot() {
                        return List.of();
                    }

                    @Override
                    public List<com.bluemoon.model.TongQuanKhoanThu> tongQuan(
                            YearMonth thang) {
                        return List.of();
                    }

                    @Override
                    public List<com.bluemoon.model.HoThuKhoan> cacHoPhaiNop(
                            int id, YearMonth thang) {
                        return List.of();
                    }

                    @Override
                    public List<com.bluemoon.model.HoThuKhoan> cacHoDongGop(
                            int id) {
                        return List.of();
                    }

                    @Override
                    public List<YearMonth> cacThangDaChot(int khoanPhiId) {
                        return List.of(YearMonth.of(2026, 12));
                    }

                    @Override
                    public BigDecimal tongThu(int id, YearMonth thang) {
                        return BigDecimal.ZERO;
                    }
                });

        List<KhoanPhi> ds = service.danhSachKhoan();
        assertEquals(1, ds.size());
        assertEquals("Phí quản lý", ds.get(0).ten());
        assertThrows(IllegalArgumentException.class,
                () -> service.cacThangDaChot(2));
        assertThrows(IllegalArgumentException.class,
                () -> service.thongKe(2, YearMonth.of(2026, 12)));
    }

    @Test
    void baoCaoThu_TachPhieuGopVaXuatExcelCoMucThuHo(@TempDir Path thuMuc)
            throws IOException {
        PhienDangNhap.batDau(QUAN_TRI);
        YearMonth thang = YearMonth.of(2026, 12);
        LocalDateTime ngay = thang.atDay(10).atTime(9, 30);

        List<ChiTietBaoCaoThu> chiTiet = List.of(
                new ChiTietBaoCaoThu(1, "PT-2026-00001", "A0601",
                        "Nguyễn Văn An", ngay, new BigDecimal("620000"),
                        1, "Phí quản lý", new BigDecimal("100000"), false,
                        HinhThucThanhToan.TIEN_MAT, null),
                new ChiTietBaoCaoThu(1, "PT-2026-00001", "A0601",
                        "Nguyễn Văn An", ngay, new BigDecimal("620000"),
                        10, "Tiền điện", new BigDecimal("400000"), true,
                        HinhThucThanhToan.TIEN_MAT, null),
                new ChiTietBaoCaoThu(1, "PT-2026-00001", "A0601",
                        "Nguyễn Văn An", ngay, new BigDecimal("620000"),
                        11, "Tiền nước", new BigDecimal("120000"), true,
                        HinhThucThanhToan.TIEN_MAT, null));

        BaoCaoThu baoCao = new BaoCaoThuService(daoGia(chiTiet))
                .taoBaoCao(thang);

        assertTrue(baoCao.coDuLieu());
        assertEquals(1, baoCao.cacPhieu().size());
        assertEquals(0, new BigDecimal("100000")
                .compareTo(baoCao.cacPhieu().get(0).tongTien()));
        assertEquals(0, new BigDecimal("100000")
                .compareTo(baoCao.tongTien()));

        assertFalse(baoCao.thuHo().laRong());
        assertEquals(2, baoCao.thuHo().cacDichVu().size());
        assertEquals(1, baoCao.thuHo().cacPhieu().size());
        assertEquals(0, new BigDecimal("520000")
                .compareTo(baoCao.thuHo().tongTien()));

        Path tep = thuMuc.resolve("bao-cao-gop.xlsx");
        XuatExcel.xuatBaoCaoThu(tep, baoCao);
        List<String> tatCaO = docTatCaText(tep);
        assertTrue(tatCaO.contains("Tiền điện, nước, internet"));
        assertTrue(tatCaO.contains("Tiền điện"));
        assertTrue(tatCaO.contains("Tiền nước"));
        assertTrue(tatCaO.contains("520.000 đ"));
    }

    @Test
    void baoCaoThu_ThangChiCoThuHoVanXuatDuocExcel(@TempDir Path thuMuc)
            throws IOException {
        PhienDangNhap.batDau(QUAN_TRI);
        YearMonth thang = YearMonth.of(2026, 11);
        LocalDateTime ngay = thang.atDay(12).atTime(14, 0);

        List<ChiTietBaoCaoThu> chiTiet = List.of(
                new ChiTietBaoCaoThu(2, "PT-2026-00002", "A0602",
                        "Trần Thị Bình", ngay, new BigDecimal("220000"),
                        12, "Tiền internet", new BigDecimal("220000"), true,
                        HinhThucThanhToan.TIEN_MAT, null));

        BaoCaoThu baoCao = new BaoCaoThuService(daoGia(chiTiet))
                .taoBaoCao(thang);

        assertTrue(baoCao.coDuLieu());
        assertTrue(baoCao.cacPhieu().isEmpty());
        assertEquals(1, baoCao.thuHo().cacPhieu().size());

        Path tep = thuMuc.resolve("chi-co-thu-ho.xlsx");
        XuatExcel.xuatBaoCaoThu(tep, baoCao);
        List<String> tatCaO = docTatCaText(tep);
        assertTrue(tatCaO.contains("Tiền điện, nước, internet"));
        assertTrue(tatCaO.contains("Tiền internet"));
        assertTrue(tatCaO.contains("220.000 đ"));
    }

    /** Chữ hiển thị của mọi ô; ô tiền là số nên đọc theo dạng hiển thị. */
    private static List<String> docTatCaText(Path tep) throws IOException {
        List<String> ketQua = new ArrayList<>();
        DataFormatter dinhDang = new DataFormatter(
                Locale.forLanguageTag("vi-VN"));
        try (var in = Files.newInputStream(tep);
                Workbook wb = new XSSFWorkbook(in)) {
            Sheet sheet = wb.getSheetAt(0);
            for (Row row : sheet) {
                row.forEach(cell -> ketQua.add(
                        dinhDang.formatCellValue(cell)));
            }
        }
        return ketQua;
    }

    private static BaoCaoThuDao daoGia(List<ChiTietBaoCaoThu> chiTiet) {
        return new BaoCaoThuDao() {
            @Override
            public List<ChiTietBaoCaoThu> layDuLieuTheoThang(
                    YearMonth thang) {
                return chiTiet;
            }

            @Override
            public List<YearMonth> cacThangCoPhieuThu() {
                return List.of();
            }

            @Override
            public Optional<YearMonth> thangGanNhatCoThu(YearMonth den) {
                return Optional.empty();
            }
        };
    }

    private static KhoanPhiDao taoKhoanPhiDaoGia(List<KhoanPhi> ds) {
        return (KhoanPhiDao) Proxy.newProxyInstance(
                KhoanPhiDao.class.getClassLoader(),
                new Class<?>[] {KhoanPhiDao.class},
                (proxy, method, args) -> {
                    if ("layDanhSach".equals(method.getName())) {
                        return ds;
                    }
                    if ("timTheoId".equals(method.getName())) {
                        int id = (Integer) args[0];
                        return ds.stream()
                                .filter(k -> k.id() == id)
                                .findFirst();
                    }
                    throw new UnsupportedOperationException(
                            method.getName());
                });
    }
}