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
import com.bluemoon.model.LocCuDan;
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
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.NutGiaiThich;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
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
                null), maCanHo(hoId), dangO, tamVang, id != 5);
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

    /** Loại Tạm trú mà không có đợt còn hạn: nêu số chênh, bấm để lọc. */
    @Test
    void tamTruThieuDotConHan() throws Exception {
        cacNguoi = List.of(cacNguoi.get(0), cacNguoi.get(2), nguoi(5, 2,
                "Người hết đợt", "CON", LoaiCuTru.TAM_TRU, true, false));
        GiaoDienThu.chay(() -> {
            moMan();
            DaiSoLoc dai = (DaiSoLoc) o.get("daiSo");
            NutGiaiThich thieu = (NutGiaiThich) dai.lookup(".luu-y");
            assertEquals("1", thieu.getText());
            assertTrue(thieu.getAccessibleText().startsWith("Lưu ý: 1"));
            assertEquals("Người hết đợt, B0202: chưa khai báo",
                    thieu.cacY().get(0));
            assertEquals(1, thieu.cacY().size());
            assertEquals("Bấm để chỉ xem những người này.",
                    thieu.getCauBam());

            thieu.fire();
            assertEquals(List.of(5), cacMa());
            assertEquals(LocCuDan.TAM_TRU.ordinal(), dai.getDangChon());
            // Bấm liền tay bị coi là bấm kép nên phải chờ.
            Thread.sleep(600);
            thieu.fire();
            assertEquals(List.of(3, 5), cacMa());

            Thread.sleep(600);
            thieu.fire();
            assertEquals(List.of(5), cacMa());
            dai.setDangChon(LocCuDan.DANG_O.ordinal());
            assertEquals(List.of(1, 3, 5), cacMa());
            return null;
        });
    }

    /** Nêu tối đa năm người, mỗi người đúng lý do của mình. */
    @Test
    void dauLuuYNeuTenVaLyDo() {
        LocalDate ngay = LocalDate.of(2026, 12, 15);
        CuDan goc = nguoi(5, 2, "An", "CON", LoaiCuTru.TAM_TRU, true,
                false);
        CuDan het = new CuDan(goc.nk(), "B0202", true, false, false, ngay,
                null);
        CuDan sapToi = new CuDan(goc.nk(), "B0202", true, false, false,
                ngay, ngay.plusDays(20));
        List<String> cau = NhanKhauController.cauThieuDot(
                List.of(goc, het, sapToi, goc, goc, goc, goc))
                .lines().toList();
        assertEquals("An, B0202: chưa khai báo", cau.get(0));
        assertEquals("An, B0202: đã hết hạn 15/12/2026", cau.get(1));
        assertEquals("An, B0202: đợt mới từ 04/01/2027", cau.get(2));
        assertEquals("và 2 người khác", cau.get(5));
        assertEquals(6, cau.size());
    }

    @Test
    void aiCungConHanThiKhongGhiChenh() throws Exception {
        GiaoDienThu.chay(() -> {
            moMan();
            assertFalse(((DaiSoLoc) o.get("daiSo")).lookup(".luu-y")
                    .isVisible());
            return null;
        });
    }

    /** Mã căn hộ dài vẫn hiện đủ ở cửa sổ nhỏ, có thanh cuộn. */
    @Test
    void maCanHoKhongBiCat() throws Exception {
        cacNguoi = IntStream.range(0, 60).mapToObj(i -> new CuDan(
                nguoi(1, 1, "Tên", "CON", LoaiCuTru.THUONG_TRU, true,
                        false).nk(), "PH-W0" + i, true, false, true))
                .toList();
        GiaoDienThu.chay(() -> {
            moMan();
            bang().getScene().getWindow().setWidth(1120);
            bang().getScene().getRoot().layout();
            return null;
        });
        GiaoDienThu.chay(() -> {
            Text chu = new Text("PH-W059");
            chu.setFont(Font.font("Be Vietnam Pro SemiBold", 16));
            TableColumn<?, ?> cot = (TableColumn<?, ?>) o.get("cotCanHo");
            double canCo = chu.getLayoutBounds().getWidth() + 26;
            assertTrue(cot.getWidth() >= canCo,
                    cot.getWidth() + " < " + canCo);
            return null;
        });
    }

    /** Đủ 12 chữ số CCCD ở ba cỡ cửa sổ, lúc mở màn và khi đang lọc. */
    @Test
    void soCccdLuonHienDu() throws Exception {
        cacNguoi = IntStream.range(0, 60).mapToObj(i -> new CuDan(
                new NhanKhau(i, 1, i < 40 ? "Nguyễn Văn Bình" : "Lê Hoa",
                        LocalDate.of(1990, 1, 1), "NU",
                        i % 9 == 0 ? null : "0382970007" + (10 + i % 80),
                        "CON", LoaiCuTru.THUONG_TRU, null),
                "PH-W0" + i, true, false, true)).toList();
        for (int rong : new int[] {1120, 1366, 1920}) {
            GiaoDienThu.chay(() -> {
                moMan();
                bang().getScene().getWindow().setWidth(rong);
                return null;
            });
            for (String chuTim : new String[] {"", "binh", "038297000711"}) {
                GiaoDienThu.chay(() -> {
                    ((TextField) o.get("oTim")).setText(chuTim);
                    bang().getScene().getRoot().layout();
                    return null;
                });
                GiaoDienThu.chay(() -> {
                    bang().getScene().getRoot().layout();
                    assertEquals(List.of(), cccdBiCat(),
                            rong + " “" + chuTim + "”");
                    return null;
                });
            }
        }
    }

    /** Chữ đang vẽ trong ô Số CCCD khác với số thật, tức là bị cắt. */
    private List<String> cccdBiCat() {
        List<String> biCat = new ArrayList<>();
        int daXem = 0;
        for (Node n : bang().lookupAll(".table-cell")) {
            if (n instanceof TableCell<?, ?> oBang
                    && oBang.getTableColumn() == o.get("cotCccd")
                    && oBang.getText() != null
                    && oBang.getText().length() == 12
                    && oBang.lookup(".text") instanceof Text chu) {
                daXem++;
                if (!chu.getText().equals(oBang.getText())) {
                    biCat.add(chu.getText());
                }
            }
        }
        assertTrue(daXem > 0, "Chưa thấy ô CCCD nào.");
        return biCat;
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
            ((TextField) o.get("oTim")).setText("duc");
            assertEquals(List.of(4), cacMa());
            ((TextField) o.get("oTim")).setText("%%");
            assertEquals(List.of(), cacMa());
            ((TextField) o.get("oTim")).setText("minh");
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
            for (String ten : List.of("nutMoForm", "nutDoiChuHo",
                    "nutLichSu")) {
                assertTrue(nut(ten).isDisabled(), ten);
            }
            KhungNut khung = (KhungNut) o.get("khungMoForm");
            assertTrue(khung.cauDangNhac().contains("một người trong bảng"));
            bang().getSelectionModel().select(2);
            assertFalse(nut("nutDoiChuHo").isDisabled());
            assertEquals("", khung.cauDangNhac());
            nut("nutMoForm").fire();
            assertTrue(((Label) o.get("tieuDeForm")).getText()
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
