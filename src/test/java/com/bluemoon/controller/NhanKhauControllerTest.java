package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BienDongNhanKhauDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.NhanKhauDao;
import com.bluemoon.model.CuDan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.service.BienDongNhanKhauService;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.NhanKhauService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.util.DaiSoLoc;
import com.bluemoon.util.GiaoDienThu;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Màn Nhân khẩu: mở ra là thấy mọi người đang ở, gõ hay chọn để lọc. */
class NhanKhauControllerTest {

    private List<CuDan> cacNguoi = List.of(
            nguoi(1, 1, "Bùi Thị Ngọc", "CHU_HO", LoaiCuTru.THUONG_TRU,
                    true, false),
            nguoi(2, 1, "Đặng Gia Huy", "CON", LoaiCuTru.THUONG_TRU,
                    true, true),
            nguoi(3, 2, "Lý Thị Kim", "CHU_HO", LoaiCuTru.TAM_TRU,
                    true, false),
            nguoi(4, 2, "Vương Đức Minh", "CON", LoaiCuTru.THUONG_TRU,
                    false, false));
    private YeuCauThemNhanKhau daThem;
    private Map<String, Object> o;

    private static CuDan nguoi(int id, int hoId, String ten, String quanHe,
            LoaiCuTru loai, boolean dangO, boolean tamVang) {
        return new CuDan(new NhanKhau(id, hoId, ten,
                LocalDate.of(1990, 1, 1), "NU", "00100" + id, quanHe, loai,
                null), maCanHo(hoId), dangO, tamVang);
    }

    private static String maCanHo(int hoId) {
        return hoId == 1 ? "A0101" : "B0202";
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    @Test
    void moManLaThayMoiNguoiDangO() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            assertEquals(List.of(1, 2, 3), cacMa());

            TextField oTim = (TextField) o.get("oTim");
            for (String chu : new String[] {"ngoc", "001001", "bui thi"}) {
                oTim.setText(chu);
                assertEquals(List.of(1), cacMa(), chu);
            }
            oTim.setText("b0202");
            assertEquals(List.of(3), cacMa());
            oTim.clear();
            assertEquals(3, cacMa().size());

            DaiSoLoc dai = (DaiSoLoc) o.get("daiSo");
            List<List<Integer>> mongDoi = List.of(List.of(1, 2, 3),
                    List.of(1, 2), List.of(3), List.of(2));
            for (int i = 0; i < mongDoi.size(); i++) {
                dai.setDangChon(i);
                assertEquals(mongDoi.get(i), cacMa());
            }
            return null;
        });
    }

    @Test
    void timNguoiDaChuyenDi() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            ((TextField) o.get("oTim")).setText("minh");
            assertEquals(List.of(), cacMa());
            assertTrue(((Label) o.get("bangTrong")).getText()
                    .contains("đã chuyển đi"));
            ((CheckBox) o.get("oHienDaChuyenDi")).fire();
            assertEquals(List.of(4), cacMa());
            bang().getSelectionModel().select(0);
            assertTrue(nut("nutSua").isDisabled());
            assertFalse(nut("nutXem").isDisabled());
            return null;
        });
    }

    /** Dân tộc, tôn giáo chỉ có trong hộp chi tiết (giả định 48). */
    @Test
    void danhSachKhongCoDanTocTonGiao() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            for (TableColumn<CuDan, ?> cot : bang().getColumns()) {
                assertFalse(cot.getText().matches(".*(Dân tộc|Tôn giáo).*"));
            }
            return null;
        });
    }

    /** Nút theo hộ: tắt khi chưa có hộ, theo người chọn, rồi theo bộ lọc. */
    @Test
    void nutTheoHo() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            Label goiY = (Label) o.get("goiYChon");
            for (String ten : List.of("nutMoForm", "nutDoiChuHo",
                    "nutLichSu")) {
                assertTrue(nut(ten).isDisabled(), ten);
            }
            assertTrue(goiY.getText().contains("Chọn hộ"));
            bang().getSelectionModel().select(2);
            assertFalse(nut("nutDoiChuHo").isDisabled());
            nut("nutMoForm").fire();
            assertTrue(((Label) o.get("moTaForm")).getText()
                    .contains("B0202"));
            ((TextField) o.get("oHoTen")).setText("Lý An");
            ((DatePicker) o.get("oNgaySinh")).setValue(
                    LocalDate.now().minusYears(3));
            nut("nutLuu").fire();
            assertEquals(2, daThem.hoId());

            bang().getSelectionModel().clearSelection();
            ComboBox<?> oHo = (ComboBox<?>) o.get("oHoGiaDinh");
            oHo.getSelectionModel().select(0);
            assertEquals(List.of(1, 2), cacMa());
            assertFalse(nut("nutMoForm").isDisabled());
            assertFalse(nut("nutLichSu").isDisabled());
            return null;
        });
    }

    @Test
    void chuaCoAiThiNoiViecCanLam() throws Exception {
        cacNguoi = List.of();
        GiaoDienThu.chay(() -> {
            moMan();
            assertTrue(((Label) o.get("bangTrong")).getText()
                    .contains("Hộ gia đình"));
            return null;
        });
    }

    private void moMan() {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
        o = GiaoDienThu.moMan("nhan-khau.fxml", new NhanKhauController(
                new HoGiaDinhService(dao(HoGiaDinhDao.class)),
                new NhanKhauService(dao(NhanKhauDao.class)),
                new BienDongNhanKhauService(
                        dao(BienDongNhanKhauDao.class))));
    }

    private <T> T dao(Class<T> lop) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop}, (p, ham, thamSo) ->
                switch (ham.getName()) {
                    case "layTatCa" -> cacNguoi;
                    case "tonTaiCccdDangO" -> false;
                    case "themNhanKhau" -> {
                        daThem = (YeuCauThemNhanKhau) thamSo[0];
                        yield 9;
                    }
                    default -> List.of(ho(1), ho(2));
                }));
    }

    private static HoGiaDinh ho(int id) {
        return new HoGiaDinh(id, maCanHo(id), LoaiCanHo.CAN_HO, 1,
                new BigDecimal("50"), "Chủ hộ " + id, null, 1,
                LocalDate.now());
    }

    private Button nut(String ten) {
        return (Button) o.get(ten);
    }

    @SuppressWarnings("unchecked")
    private TableView<CuDan> bang() {
        return (TableView<CuDan>) o.get("bang");
    }

    private List<Integer> cacMa() {
        return bang().getItems().stream().map(c -> c.nk().id()).toList();
    }
}
