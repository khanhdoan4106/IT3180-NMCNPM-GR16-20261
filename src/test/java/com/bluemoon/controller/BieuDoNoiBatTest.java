package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BaoCaoThuDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.NoDongDao;
import com.bluemoon.dao.ThongKeKhoanThuDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TongQuanKhoanThu;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.NoDongService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.ThongKeKhoanThuService;
import com.bluemoon.util.BieuDoCotCoNhan;
import com.bluemoon.util.BieuDoThanhNgang;
import com.bluemoon.util.GiaoDienThu;
import com.bluemoon.util.KhungBieuDo;
import com.bluemoon.util.NhanTrangThai.Kieu;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import javafx.scene.Node;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Biểu đồ trên màn có bảng: cùng số với bảng, bấm là lọc hoặc chọn. */
class BieuDoNoiBatTest {

    private static final double TRIEU = 1_000_000;
    private static final double SAI_SO = 1e-6;
    private static final YearMonth THANG = YearMonth.now().minusMonths(1);

    private Map<String, Object> o;

    @BeforeEach
    void dangNhap() {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    @Test
    void hoNoDong_TongCotBangSoHoVaBamCotThiLocBang() throws Exception {
        GiaoDienThu.chay(() -> {
            moHoNoDong(List.of(no(1, 1), no(2, 1), no(3, 2), no(4, 3),
                    no(5, 4), no(6, 7)));
            BieuDoCotCoNhan bieuDo = (BieuDoCotCoNhan) o.get("bieuDo");
            TableView<?> bang = (TableView<?>) o.get("bang");
            assertEquals(6, tongCot(bieuDo), SAI_SO);
            assertEquals(Map.of("1 tháng", "2 hộ", "2 tháng", "1 hộ",
                    "3 tháng", "1 hộ", "từ 4 tháng", "2 hộ"),
                    bieuDo.chuDauCot());
            // Mở ra xem nợ từ 3 tháng: hai cột đầu nằm ngoài phần lọc.
            assertEquals(3, bang.getItems().size());
            assertTrue(mo(bieuDo, "1 tháng"));
            assertFalse(mo(bieuDo, "3 tháng"));

            bam(bieuDo.vung("1 tháng"));
            assertEquals(2, bang.getItems().size());
            assertEquals("300.000 đ", chu("theTongNo"));
            Button boLoc = (Button) o.get("nutBoCot");
            assertEquals("Bỏ lọc nợ 1 tháng", boLoc.getText());
            assertTrue(mo(bieuDo, "3 tháng"));

            boLoc.fire();
            assertEquals(6, bang.getItems().size());
            assertFalse(boLoc.isVisible());

            bam(bieuDo.vung("từ 4 tháng"));
            assertEquals(2, bang.getItems().size());
            chonSo("chonMucNo", 2);
            assertEquals(4, bang.getItems().size());
            assertFalse(boLoc.isVisible());
            return null;
        });
    }

    @Test
    void hoNoDong_KhongAiNoThiChiCoMotCau() throws Exception {
        GiaoDienThu.chay(() -> {
            moHoNoDong(List.of());
            KhungBieuDo khung = (KhungBieuDo) o.get("khungBieuDo");
            assertFalse(khung.isDangVe());
            assertTrue(khung.lookupAll(".chu-phu").stream().anyMatch(n ->
                    n.isVisible() && n instanceof Label nhan
                            && "Không hộ nào còn nợ.".equals(
                                    nhan.getText())));
            return null;
        });
    }

    @Test
    void thongKe_TongThanhBangTongBangVaBamThanhThiChonKhoan()
            throws Exception {
        List<TongQuanKhoanThu> cacKhoan = List.of(
                khoan(1, "Phí dịch vụ", 6_262_500, 4_007_500),
                khoan(2, "Phí quản lý", 8_767_500, 8_767_500),
                khoan(3, "Tên khoản rất dài dùng để thử, bản một",
                        100_000, 0),
                khoan(4, "Tên khoản rất dài dùng để thử, bản hai",
                        200_000, 50_000));
        GiaoDienThu.chay(() -> {
            moThongKe(cacKhoan);
            BieuDoThanhNgang bieuDo = (BieuDoThanhNgang) o.get("bieuDo");
            TongQuanKhoanThu tong = TongQuanKhoanThu.tong(cacKhoan);
            assertEquals(tong.daThu().doubleValue() / TRIEU,
                    tongThanh(bieuDo, 0), SAI_SO);
            assertEquals(tong.conThieu().doubleValue() / TRIEU,
                    tongThanh(bieuDo, 1) + tongThanh(bieuDo, 2), SAI_SO);
            // Tháng trước đã quá hạn nên không có phần "chưa tới hạn".
            assertEquals(0, tongThanh(bieuDo, 2), SAI_SO);
            // Hai tên dài rút gọn giống nhau vẫn là hai thanh.
            assertEquals(4, bieuDo.getData().get(0).getData().stream()
                    .map(XYChart.Data::getYValue).distinct().count());

            bam(bieuDo.vung("Phí quản lý"));
            TableView<?> bang = (TableView<?>) o.get("bangKhoan");
            assertEquals(cacKhoan.get(1),
                    bang.getSelectionModel().getSelectedItem());
            assertTrue(bieuDo.vung("Phí quản lý") != null);
            return null;
        });
    }

    @Test
    void baoCaoThu_TongCotBangTongBangKeCaKhiLocHinhThuc()
            throws Exception {
        GiaoDienThu.chay(() -> {
            moBaoCaoThu(List.of(thu(1, 5, 300_000, HinhThucThanhToan
                    .TIEN_MAT), thu(2, 5, 200_000,
                            HinhThucThanhToan.CHUYEN_KHOAN),
                    thu(3, 9, 450_000, HinhThucThanhToan.TIEN_MAT)));
            BieuDoCotCoNhan bieuDo = (BieuDoCotCoNhan) o.get("bieuDo");
            assertEquals(THANG.lengthOfMonth(),
                    bieuDo.getData().get(0).getData().size());
            assertEquals(tongBang() / TRIEU, tongCot(bieuDo), SAI_SO);
            assertEquals(0.95, tongCot(bieuDo), SAI_SO);

            chonSo("chonHinhThuc", HinhThucThanhToan.CHUYEN_KHOAN);
            assertEquals(1, ((TableView<?>) o.get("bang")).getItems()
                    .size());
            assertEquals(tongBang() / TRIEU, tongCot(bieuDo), SAI_SO);
            assertEquals(0.2, tongCot(bieuDo), SAI_SO);
            return null;
        });
    }

    @Test
    void baoCaoThu_CauReChuotDuSo() {
        assertEquals("Ngày 05/11/2026: 2 phiếu\nTiền mặt: 300.000 đ\n"
                + "Chuyển khoản: 200.000 đ\nTổng: 500.000 đ",
                BaoCaoThuController.cauReChuot(
                        java.time.LocalDate.of(2026, 11, 5),
                        new com.bluemoon.model.ThuTrongNgay(2,
                                new BigDecimal("300000"),
                                new BigDecimal("200000"))));
    }

    @Test
    void cuaSoThapThiThuGonVaBamNutThiHien() throws Exception {
        GiaoDienThu.chay(() -> {
            moHoNoDong(List.of(no(1, 1)));
            KhungBieuDo khung = (KhungBieuDo) o.get("khungBieuDo");
            assertFalse(khung.isDangVe());
            khung.lookupAll(".so-bam").stream()
                    .map(javafx.scene.control.Hyperlink.class::cast)
                    .filter(n -> "Hiện biểu đồ".equals(n.getText()))
                    .forEach(javafx.scene.control.Hyperlink::fire);
            assertTrue(khung.isDangVe());
            return null;
        });
    }

    @Test
    void tamTru_ChiCon0Den7NgayCoNhanCam() {
        assertEquals(Kieu.CANH_BAO,
                TamTruTamVangController.kieuConLai("Hết hôm nay"));
        assertEquals(Kieu.CANH_BAO,
                TamTruTamVangController.kieuConLai("Còn 7 ngày"));
        assertNull(TamTruTamVangController.kieuConLai("Còn 8 ngày"));
        assertNull(TamTruTamVangController.kieuConLai("Hết hạn 3 ngày"));
        assertNull(TamTruTamVangController.kieuConLai("5 ngày nữa"));
    }

    private void moHoNoDong(List<HoNoDong> cacHo) {
        NoDongDao dao = (NoDongDao) Proxy.newProxyInstance(
                NoDongDao.class.getClassLoader(),
                new Class<?>[] {NoDongDao.class}, (p, ham, thamSo) ->
                        !"danhSachNoTu".equals(ham.getName()) ? List.of()
                                : cacHo.stream().filter(h -> h.soThangNo()
                                        >= (int) thamSo[0]).toList());
        o = GiaoDienThu.moMan("no-dong.fxml",
                new NoDongController(new NoDongService(dao)));
    }

    private void moThongKe(List<TongQuanKhoanThu> cacKhoan) {
        List<KhoanPhi> danhMuc = cacKhoan.stream().map(k -> new KhoanPhi(
                k.khoanPhiId(), k.tenKhoan(), LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.values()[0], BigDecimal.ONE, null, null,
                TrangThaiKhoanPhi.DANG_THU, null)).toList();
        o = GiaoDienThu.moMan("thong-ke-khoan-thu.fxml",
                new ThongKeKhoanThuController(new ThongKeKhoanThuService(
                        dao(KhoanPhiDao.class, ten -> ten.startsWith("tim")
                                ? Optional.of(danhMuc.get(0)) : danhMuc),
                        dao(ThongKeKhoanThuDao.class, ten -> switch (ten) {
                            case "cacThangDaChot" -> List.of(THANG);
                            case "tongQuan" -> cacKhoan;
                            case "tongThu" -> BigDecimal.ZERO;
                            default -> List.of();
                        }))));
    }

    private void moBaoCaoThu(List<ChiTietBaoCaoThu> cacDong) {
        o = GiaoDienThu.moMan("bao-cao-thu.fxml", new BaoCaoThuController(
                new BaoCaoThuService(dao(BaoCaoThuDao.class, ten ->
                        switch (ten) {
                            case "thangGanNhatCoThu" -> Optional.of(THANG);
                            case "cacThangCoPhieuThu" -> List.of(THANG);
                            default -> cacDong;
                        }))));
    }

    private static HoNoDong no(int id, int soThang) {
        return new HoNoDong(id, "A010" + id, "Chủ hộ " + id, null,
                THANG.minusMonths(soThang), soThang,
                new BigDecimal("150000"), BigDecimal.ZERO, true);
    }

    private static TongQuanKhoanThu khoan(int id, String ten, long phaiThu,
            long daThu) {
        return new TongQuanKhoanThu(id, ten, BigDecimal.valueOf(phaiThu),
                BigDecimal.valueOf(daThu));
    }

    private static ChiTietBaoCaoThu thu(int id, int ngay, long tien,
            HinhThucThanhToan hinhThuc) {
        BigDecimal so = BigDecimal.valueOf(tien);
        return new ChiTietBaoCaoThu(id, "PT-" + id, "A010" + id, "Chủ hộ",
                THANG.atDay(ngay).atTime(9, 0), so, 1, "Phí dịch vụ", so,
                false, hinhThuc, null);
    }

    private static <T> T dao(Class<T> lop, Function<String, Object> tra) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop},
                (p, ham, thamSo) -> tra.apply(ham.getName())));
    }

    @SuppressWarnings("unchecked")
    private double tongBang() {
        return ((TableView<DongBaoCaoThu>) o.get("bang")).getItems()
                .stream().mapToDouble(d -> d.tongTien().doubleValue())
                .sum();
    }

    private static double tongCot(BieuDoCotCoNhan bieuDo) {
        return bieuDo.getData().stream().flatMap(c -> c.getData().stream())
                .mapToDouble(d -> d.getYValue().doubleValue()).sum();
    }

    private static double tongThanh(BieuDoThanhNgang bieuDo, int chuoi) {
        return bieuDo.getData().get(chuoi).getData().stream()
                .mapToDouble(d -> d.getXValue().doubleValue()).sum();
    }

    private static boolean mo(BieuDoCotCoNhan bieuDo, String moc) {
        return bieuDo.vung(moc).getStyleClass().contains("mo");
    }

    private static void bam(Node vung) {
        vung.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "",
                KeyCode.ENTER, false, false, false, false));
    }

    private String chu(String ten) {
        return ((Label) o.get(ten)).getText();
    }

    @SuppressWarnings("unchecked")
    private <T> void chonSo(String ten, T giaTri) {
        ((ComboBox<T>) o.get(ten)).setValue(giaTri);
    }
}
