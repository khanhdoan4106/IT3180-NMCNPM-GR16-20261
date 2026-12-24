package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BaoCaoThuDao;
import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.dao.TraCuuPhiDao;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.util.GiaoDienThu;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Các màn thu phí mở ra là có số liệu, chưa cần chọn hay tìm gì. */
class MoManCoDuLieuTest {

    private static final YearMonth NAY = YearMonth.now();
    private static final YearMonth TRUOC = NAY.minusMonths(1);

    private final List<YearMonth> coPhieu = new ArrayList<>(List.of(TRUOC));
    private Map<String, Object> o;

    @BeforeEach
    void dangNhap() {
        PhienKiemThu.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    @Test
    void phieuThuMoThangGanNhatCoPhieu() throws Exception {
        GiaoDienThu.chay(() -> {
            moPhieuThu();
            assertEquals(TRUOC, thang("chonThang"));
            assertTrue(chu("nhanThangMoSan").contains(
                    "chưa có phiếu, đang xem tháng"));

            // Tự chọn tháng trống thì giữ đúng tháng đó, kể cả khi tải lại.
            chonThang("chonThang", NAY);
            assertFalse(((Label) o.get("nhanThangMoSan")).isVisible());
            ((Label) o.get("nhanThangMoSan")).getScene().getRoot()
                    .lookupAll(".button").stream().map(Button.class::cast)
                    .filter(nut -> "Tải lại".equals(nut.getText()))
                    .forEach(Button::fire);
            assertEquals(NAY, thang("chonThang"));

            coPhieu.add(0, NAY);
            moPhieuThu();
            assertEquals(NAY, thang("chonThang"));
            assertFalse(((Label) o.get("nhanThangMoSan")).isVisible());
            return null;
        });
    }

    @Test
    void baoCaoThuMoThangGanNhatCoPhieu() throws Exception {
        GiaoDienThu.chay(() -> {
            moBaoCaoThu();
            assertEquals(TRUOC, thang("oThang"));
            assertTrue(chu("thongBao").contains("đang xem tháng"));
            chonThang("oThang", NAY);
            assertFalse(chu("thongBao").contains("đang xem tháng"));

            coPhieu.clear();
            moBaoCaoThu();
            assertEquals(NAY, thang("oThang"));
            assertTrue(chu("thongBao").contains("không có dữ liệu thu"));
            return null;
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    void traCuuPhiHoConNoTruocVaTongHopCaToaNha() throws Exception {
        List<HoTraCuuPhi> cacHo = List.of(ho(1, "A0101", 0, 0),
                ho(2, "A0102", 3, 900000), ho(3, "B0202", 1, 350000));
        GiaoDienThu.chay(() -> {
            o = GiaoDienThu.moMan("tra-cuu-phi.fxml", new TraCuuPhiController(
                    new TraCuuPhiService(dao(TraCuuPhiDao.class, ten ->
                            "layDanhSachHoTraCuu".equals(ten) ? cacHo
                                    : List.of()))));
            TableView<HoTraCuuPhi> bang =
                    (TableView<HoTraCuuPhi>) o.get("bangHo");
            assertEquals(List.of("A0102", "B0202", "A0101"), bang.getItems()
                    .stream().map(HoTraCuuPhi::maCanHo).toList());
            VBox tongHop = (VBox) o.get("khungTongHop");
            assertTrue(tongHop.isVisible());
            assertEquals("2 hộ", chu("nhanSoHoNo"));
            assertEquals("1.250.000 đ", chu("nhanTongNo"));
            assertEquals("1 hộ", chu("nhanSoHoNoLau"));

            // Tìm chỉ thu hẹp danh sách, tổng vẫn là cả tòa nhà.
            ((TextField) o.get("oTimKiem")).setText("a010");
            assertEquals("1.250.000 đ", chu("nhanTongNo"));
            bang.getSelectionModel().select(0);
            assertFalse(tongHop.isVisible());
            assertTrue(((VBox) o.get("khungMotHo")).isVisible());
            return null;
        });
    }

    private static HoTraCuuPhi ho(int id, String ma, int soThang, long no) {
        return new HoTraCuuPhi(id, ma, "Chủ hộ " + ma, true, soThang,
                soThang, BigDecimal.valueOf(no));
    }

    private void moPhieuThu() {
        o = GiaoDienThu.moMan("phieu-thu.fxml", new BienLaiController(
                new BienLaiService(dao(BienLaiDao.class, ten ->
                        switch (ten) {
                            case "cacThangCoPhieu" -> List.copyOf(coPhieu);
                            case "dem" -> 0;
                            default -> List.of();
                        })), new PhieuThuService(
                                dao(PhieuThuDao.class, ten -> null))));
    }

    private void moBaoCaoThu() {
        o = GiaoDienThu.moMan("bao-cao-thu.fxml", new BaoCaoThuController(
                new BaoCaoThuService(dao(BaoCaoThuDao.class, ten ->
                        switch (ten) {
                            case "thangGanNhatCoThu" ->
                                    coPhieu.stream().findFirst();
                            case "cacThangCoPhieuThu" ->
                                    List.copyOf(coPhieu);
                            default -> List.<ChiTietBaoCaoThu>of();
                        }))));
    }

    private static <T> T dao(Class<T> lop, Function<String, Object> tra) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop},
                (p, ham, thamSo) -> tra.apply(ham.getName())));
    }

    private YearMonth thang(String ten) {
        return (YearMonth) ((ComboBox<?>) o.get(ten)).getValue();
    }

    @SuppressWarnings("unchecked")
    private void chonThang(String ten, YearMonth thang) {
        ((ComboBox<YearMonth>) o.get(ten)).setValue(thang);
    }

    private String chu(String ten) {
        return ((Label) o.get(ten)).getText();
    }
}
