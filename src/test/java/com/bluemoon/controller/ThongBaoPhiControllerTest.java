package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.ThongBaoPhiDao;
import com.bluemoon.dao.ThongBaoPhiDao.KhoanChuaDongHo;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.ThongBaoPhiService;
import com.bluemoon.util.GiaoDienThu;
import java.lang.reflect.Proxy;
import java.util.List;
import java.time.LocalDate;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongThongBaoPhi;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;
import java.util.Optional;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.Test;

/** Cột "Chi tiết tính" của thông báo phí in cho cư dân (AC-108, AC-114). */
class ThongBaoPhiControllerTest {

    @Test
    void phiTheoDienTichGhiDienTichNhanDonGia() {
        assertEquals("75,50 m² × 5.000 đ", chiTiet(
                CachTinhPhi.THEO_DIEN_TICH, "5000", 1));
    }

    @Test
    void phiGuiXeGhiSoXeNhanDonGia() {
        assertEquals("2 xe × 70.000 đ", chiTiet(
                CachTinhPhi.THEO_XE_MAY, "70000", 2));
        assertEquals("1 xe × 1.200.000 đ", chiTiet(
                CachTinhPhi.THEO_O_TO, "1200000", 1));
    }

    @Test
    void tienThuHoKhongGhiTheoDienTich() {
        assertEquals("Theo hóa đơn của nhà cung cấp", chiTiet(
                CachTinhPhi.THU_HO, "512000", 1));
    }

    private static String chiTiet(CachTinhPhi cachTinh, String donGia,
            int soLuong) {
        BigDecimal so = new BigDecimal(donGia);
        return ThongBaoPhiController.chiTietTinh(new DongThongBaoPhi(1,
                YearMonth.of(2026, 12), "Khoản", new BigDecimal("75.50"),
                so, so, so, soLuong, cachTinh));
    }

    @Test
    void khoanDaSuaTienGhiSoGoc() {
        assertEquals("68,50 m² × 7.000 đ\n"
                + "Đã điều chỉnh, số tiền ban đầu là 479.500 đ",
                ThongBaoPhiController.chiTietTinh(khoan(12, "100000",
                        CachTinhPhi.THEO_DIEN_TICH)));
        assertEquals("Theo hóa đơn của nhà cung cấp\n"
                + "Đã điều chỉnh, số tiền ban đầu là 479.500 đ",
                ThongBaoPhiController.chiTietTinh(khoan(11, "0",
                        CachTinhPhi.THU_HO)));
        assertEquals("68,50 m² × 7.000 đ", ThongBaoPhiController.chiTietTinh(
                khoan(12, "479500.00", CachTinhPhi.THEO_DIEN_TICH)));
    }

    @Test
    void cauNhacHanNopTheoNgayIn() {
        DongThongBaoPhi thang11 = khoan(11, "1", CachTinhPhi.THU_HO);
        DongThongBaoPhi thang12 = khoan(12, "1", CachTinhPhi.THU_HO);
        LocalDate cuoiThang = LocalDate.of(2026, 12, 31);

        assertEquals("Kính đề nghị quý cư dân nộp đủ trước hoặc trong ngày "
                + "31/12/2026. Trân trọng cảm "
                + "ơn!", ThongBaoPhiController.cauHanNop(
                        List.of(thang12), cuoiThang));
        assertEquals("Kính đề nghị quý cư dân nộp đủ trước hoặc trong ngày "
                + "31/12/2026. Các khoản ghi “Quá hạn” kính đề nghị nộp ngay. "
                + "Trân trọng cảm ơn!",
                ThongBaoPhiController.cauHanNop(List.of(thang11, thang12),
                        cuoiThang));
        assertEquals("Các khoản trên đã quá hạn, kính đề nghị quý cư dân nộp "
                + "ngay. Trân trọng cảm ơn!", ThongBaoPhiController.cauHanNop(
                        List.of(thang11, thang12), cuoiThang.plusDays(1)));
    }

    /** Không còn gì để in thì hai nút In đều tắt. */
    @Test
    void khongCoKhoanCanDongThiTatNutIn() throws Exception {
        assertEquals(List.of(true, true), nutInTat(List.of()));
        assertEquals(List.of(false, false), nutInTat(List.of(
                new KhoanChuaDongHo(1, khoan(12, "100000",
                        CachTinhPhi.THEO_DIEN_TICH)))));
    }

    /** Nút "In hộ này", "In cho tất cả" có tắt không, khi chọn dòng đầu. */
    private static List<Boolean> nutInTat(List<KhoanChuaDongHo> chuaDong)
            throws Exception {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
        YearMonth thang = YearMonth.of(2026, 12);
        ThongBaoPhiService service = new ThongBaoPhiService(
                dao(HoGiaDinhDao.class, List.of(new HoGiaDinh(1, "A0101",
                        LoaiCanHo.CAN_HO, 1, new BigDecimal("50"), "Chủ hộ",
                        null, 1, thang.atDay(1)))),
                dao(DotThuDao.class, Optional.of(new DotThu(1,
                        thang.atDay(1), 1, "Quản trị viên",
                        thang.atDay(1).atStartOfDay()))),
                (ThongBaoPhiDao) Proxy.newProxyInstance(
                        ThongBaoPhiDao.class.getClassLoader(),
                        new Class<?>[] {ThongBaoPhiDao.class},
                        (x, ham, thamSo) -> "danhSachThangDaChot".equals(
                                ham.getName()) ? List.of(thang)
                                : chuaDong));
        return GiaoDienThu.chay(() -> {
            try {
                Map<String, Object> o = GiaoDienThu.moMan(
                        "thong-bao-phi.fxml",
                        new ThongBaoPhiController(service));
                ((TableView<?>) o.get("bangHo")).getSelectionModel()
                        .select(0);
                return List.of(((Button) o.get("nutInHo")).isDisabled(),
                        ((Button) o.get("nutInTatCa")).isDisabled());
            } finally {
                GiaoDienThu.dongHet();
            }
        });
    }

    private static <T> T dao(Class<T> lop, Object traVe) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop}, (x, ham, thamSo) -> traVe));
    }

    private static DongThongBaoPhi khoan(int thang, String soTien,
            CachTinhPhi cachTinh) {
        return new DongThongBaoPhi(1, YearMonth.of(2026, thang), "Khoản",
                new BigDecimal("68.50"), new BigDecimal("7000"),
                new BigDecimal(soTien), new BigDecimal("479500"), 1,
                cachTinh);
    }
}
