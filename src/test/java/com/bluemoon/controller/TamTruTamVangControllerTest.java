package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.TamTruTamVangDao;
import com.bluemoon.model.DotCuTru;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.TamTruTamVangService;
import com.bluemoon.util.DaiSoLoc;
import com.bluemoon.util.GiaoDienThu;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.LoiDuoiO;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Màn Tạm trú, tạm vắng: mở ra là có dữ liệu, cách đọc ô chữ khi lưu. */
class TamTruTamVangControllerTest {

    private static final LocalDate NAY = LocalDate.now();

    private final List<YeuCauKhaiBao> daLuu = new ArrayList<>();
    private List<DotCuTru> cacDot = List.of(
            dot(1, 1, "A0101", "Bùi Thị Ngọc", -20, -3, true),
            dot(2, 2, "B0202", "Lý Thị Kim", -3, 5, true),
            dot(3, 2, "B0202", "Vương Đức Minh", -3, 5, false));
    private Map<String, Object> o;

    private static DotCuTru dot(int id, int hoId, String maCanHo,
            String ten, int tu, int den, boolean conO) {
        return new DotCuTru(new TamTruTamVang(id, id, ten, "00100" + id,
                "TAM_VANG", null, NAY.plusDays(tu), NAY.plusDays(den),
                "Công tác", "Huế"), hoId, maCanHo, conO);
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    @Test
    void moManLaThayMoiDotCuaToaNha() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            assertEquals(List.of(2, 1, 3), cacMa());

            ((DaiSoLoc) o.get("daiSo")).setDangChon(0);
            assertEquals(List.of(2), cacMa());
            ((DaiSoLoc) o.get("daiSo")).setDangChon(4);

            TextField oTim = (TextField) o.get("oTim");
            for (String chu : new String[] {"ngoc", "a0101", "001001"}) {
                oTim.setText(chu);
                assertEquals(List.of(1), cacMa(), chu);
            }
            oTim.clear();
            chonHo("oHoGiaDinh", 1);
            assertEquals(List.of(2, 3), cacMa());
            chonHo("oHoGiaDinh", -1);
            assertEquals(3, cacMa().size());
            return null;
        });
    }

    @Test
    void nguoiDaChuyenDiChiXem() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            bang().getSelectionModel().select(2);
            assertTrue(((Button) o.get("nutSua")).isDisabled());
            assertTrue(((KhungNut) o.get("khungSua")).cauDangNhac()
                    .contains("đã chuyển đi"));
            return null;
        });
    }

    @Test
    void chuaCoDotNaoThiNoiCachThem() throws Exception {
        cacDot = List.of();
        GiaoDienThu.chay(() -> {
            moMan();
            assertTrue(((Label) o.get("bangTrong")).getText()
                    .contains("Thêm khai báo"));
            return null;
        });
    }

    /** Chưa lọc theo hộ thì chọn hộ ngay trong form. */
    @Test
    void themKhiChuaChonHo() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            ((Button) o.get("nutMoForm")).fire();
            Button luu = (Button) o.get("nutLuu");
            ngay("oTuNgay").setValue(NAY);
            ngay("oDenNgay").setValue(NAY.plusDays(2));
            luu.fire();
            assertEquals("Vui lòng chọn hộ gia đình.", LoiDuoiO.cauDangHien(
                    (ComboBox<?>) o.get("oHoForm")));
            assertEquals(0, daLuu.size());

            chonHo("oHoForm", 1);
            chonHo("oNhanKhau", 0);
            ((ComboBox<?>) o.get("oLoaiKhaiBao")).getSelectionModel()
                    .select(1);
            // Nút chặn bấm lặp trong 400 ms.
            Thread.sleep(450);
            luu.fire();
            assertEquals(1, daLuu.size());
            assertEquals(20, daLuu.get(0).nhanKhauId());
            return null;
        });
    }

    /** Sửa từ danh sách chung: form tự điền hộ và người, khóa hai ô đó. */
    @Test
    void suaTuDanhSachChung() throws Exception {
        cacDot = List.of(dot(20, 2, "B0202", "Lý Thị Kim", -3, 5, true));
        GiaoDienThu.chay(() -> {
            moMan();
            bang().getSelectionModel().select(0);
            ((Button) o.get("nutSua")).fire();
            ComboBox<?> oHo = (ComboBox<?>) o.get("oHoForm");
            assertEquals(2, ((HoGiaDinh) oHo.getValue()).id());
            assertTrue(oHo.isDisabled());
            assertEquals(20, ((NguoiTrongHo) ((ComboBox<?>)
                    o.get("oNhanKhau")).getValue()).id());
            return null;
        });
    }

    private void moMan() {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
        o = GiaoDienThu.moMan("tam-tru-tam-vang.fxml",
                new TamTruTamVangController(new HoGiaDinhService(
                        dao(HoGiaDinhDao.class)), new TamTruTamVangService(
                                dao(TamTruTamVangDao.class))));
    }

    private <T> T dao(Class<T> lop) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop}, (p, ham, thamSo) ->
                switch (ham.getName()) {
                    case "layTatCa" -> cacDot;
                    case "layNguoiTrongHo" -> List.of(new NguoiTrongHo(
                            (int) thamSo[0] * 10, "Người", null));
                    case "layLoaiCuTru" -> LoaiCuTru.THUONG_TRU;
                    case "coDotChongNgay" -> false;
                    case "layNgaySinh" -> LocalDate.of(1990, 1, 1);
                    case "themKhaiBao" -> {
                        daLuu.add((YeuCauKhaiBao) thamSo[0]);
                        yield 9;
                    }
                    default -> List.of(ho(1, "A0101"), ho(2, "B0202"));
                }));
    }

    private static HoGiaDinh ho(int id, String maCanHo) {
        return new HoGiaDinh(id, maCanHo, LoaiCanHo.CAN_HO, 1,
                new BigDecimal("50"), "Chủ hộ " + maCanHo, null, 1, NAY);
    }

    private void chonHo(String oChon, int viTri) {
        ((ComboBox<?>) o.get(oChon)).getSelectionModel().select(viTri);
    }

    private DatePicker ngay(String ten) {
        return (DatePicker) o.get(ten);
    }

    @SuppressWarnings("unchecked")
    private TableView<DotCuTru> bang() {
        return (TableView<DotCuTru>) o.get("bang");
    }

    private List<Integer> cacMa() {
        return bang().getItems().stream().map(d -> d.dot().id()).toList();
    }

    @Test
    void ac094_oKhongCoGiaTriDocThanhNullChuKhongLoi() {
        // Sửa đợt không có số giấy: setText(null) rồi getText() trả null.
        assertNull(TamTruTamVangController.gonHoacNull(null));
        assertNull(TamTruTamVangController.gonHoacNull(""));
        assertNull(TamTruTamVangController.gonHoacNull("   "));
    }

    @Test
    void chuCoNoiDungDuocCatKhoangTrang() {
        assertEquals("TV-01",
                TamTruTamVangController.gonHoacNull(" TV-01 "));
    }
}
