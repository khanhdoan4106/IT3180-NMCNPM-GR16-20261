package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BaoCaoThuDao;
import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.NoDongDao;
import com.bluemoon.dao.PhaiNopDao;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.dao.ThongKeDao;
import com.bluemoon.dao.ThuHoDao;
import com.bluemoon.dao.TraCuuPhiDao;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.NoDongService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.service.ThuHoService;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.util.GiaoDienThu;
import com.bluemoon.util.KhungNut;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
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

    private String goiY(String ma) {
        Tooltip goiY = ((Control) o.get(ma)).getTooltip();
        return goiY == null ? "" : goiY.getText();
    }

    @Test
    void phieuThuMoThangGanNhatCoPhieu() throws Exception {
        GiaoDienThu.chay(() -> {
            moPhieuThu();
            assertEquals(TRUOC, thang("chonThang"));
            assertTrue(goiY("chonThang").contains(
                    "chưa có phiếu, đang xem tháng"));

            // Tự chọn tháng trống thì giữ đúng tháng đó, kể cả khi tải lại.
            chonThang("chonThang", NAY);
            assertEquals("", goiY("chonThang"));
            ((Node) o.get("chonThang")).getScene().getRoot()
                    .lookupAll(".button").stream().map(Button.class::cast)
                    .filter(nut -> "Tải lại".equals(nut.getText()))
                    .forEach(Button::fire);
            assertEquals(NAY, thang("chonThang"));

            coPhieu.add(0, NAY);
            moPhieuThu();
            assertEquals(NAY, thang("chonThang"));
            assertEquals("", goiY("chonThang"));
            return null;
        });
    }

    @Test
    void baoCaoThuMoThangGanNhatCoPhieu() throws Exception {
        GiaoDienThu.chay(() -> {
            moBaoCaoThu();
            assertEquals(TRUOC, thang("oThang"));
            assertTrue(goiY("oThang").contains("đang xem tháng"));
            chonThang("oThang", NAY);
            assertEquals("", goiY("oThang"));

            coPhieu.clear();
            moBaoCaoThu();
            assertEquals(NAY, thang("oThang"));
            assertTrue(((KhungNut) o.get("khungXuat")).cauDangNhac()
                    .contains("không có dữ liệu thu"));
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

    /** Tháng chưa chốt: hiện các tháng đã chốt, bấm thì mở tháng đó. */
    @Test
    @SuppressWarnings("unchecked")
    void thangChuaChotHienCacThangDaChot() throws Exception {
        List<ThongKeCongNoThang> cacThang = List.of(
                thangChot(NAY.minusMonths(2)), thangChot(TRUOC));
        DotThu dot = new DotThu(1, TRUOC.atDay(1),
                2, "Thủ quỹ", LocalDateTime.now());
        ChotCongNoService service = new ChotCongNoService(
                dao(HoGiaDinhDao.class, ten -> List.of()),
                dao(KhoanPhiDao.class, ten -> List.of()),
                dao(PhuongTienDao.class, ten -> List.of()),
                DotThuGia.voi(dot),
                dao(PhaiNopDao.class, ten -> List.of()));
        GiaoDienThu.chay(() -> {
            o = GiaoDienThu.moMan("chot-cong-no.fxml",
                    new ChotCongNoController(service, new ThongKeService(
                            dao(ThongKeDao.class, ten -> cacThang))));
            VBox khung = (VBox) o.get("khungThang");
            TableView<ThongKeCongNoThang> bang =
                    (TableView<ThongKeCongNoThang>) o.get("bangThang");
            assertTrue(khung.isVisible());
            assertFalse(((VBox) o.get("khungKhoan")).isVisible());
            assertEquals(List.of(TRUOC, NAY.minusMonths(2)), bang.getItems()
                    .stream().map(ThongKeCongNoThang::thang).toList());
            assertEquals("700 đ", bang.getColumns().get(2)
                    .getCellData(0));
            assertEquals("300 đ", bang.getColumns().get(3)
                    .getCellData(0));
            assertEquals("70%", bang.getColumns().get(4).getCellData(0));

            bang.getSelectionModel().select(0);
            nhanEnter(bang);
            assertEquals(TRUOC, thang("cboThang"));
            assertFalse(khung.isVisible());
            assertTrue(((VBox) o.get("khungKhoan")).isVisible());
            return null;
        });
    }

    /** Chưa tháng nào chốt thì giữ câu báo cách làm, không có bảng trống. */
    @Test
    void chuaChotThangNaoThiChiCachLam() throws Exception {
        ChotCongNoService service = new ChotCongNoService(
                dao(HoGiaDinhDao.class, ten -> List.of()),
                dao(KhoanPhiDao.class, ten -> List.of()),
                dao(PhuongTienDao.class, ten -> List.of()),
                DotThuGia.voi(null),
                dao(PhaiNopDao.class, ten -> List.of()));
        GiaoDienThu.chay(() -> {
            o = GiaoDienThu.moMan("chot-cong-no.fxml",
                    new ChotCongNoController(service, new ThongKeService(
                            dao(ThongKeDao.class, ten -> List.of()))));
            assertFalse(((VBox) o.get("khungThang")).isVisible());
            assertTrue(chu("lblBangTrong").contains("chưa chốt. Bấm"));
            return null;
        });
    }

    /** Bước 1 hiện các kỳ đã nhập; chưa nhập kỳ nào thì ẩn bảng. */
    @Test
    void nhapThuHoHienCacKyDaNhap() throws Exception {
        dangNhapQuanTri();
        List<KyThuHo> cacKy = new ArrayList<>(List.of(new KyThuHo(
                "Thu hộ tiền điện", TRUOC, 6, new BigDecimal("3481000"),
                new BigDecimal("865000"))));
        GiaoDienThu.chay(() -> {
            moNhapThuHo(cacKy);
            assertTrue(((VBox) o.get("vungDaNhap")).isVisible());
            TableView<?> bang = (TableView<?>) o.get("bangDaNhap");
            assertEquals("6", bang.getColumns().get(2).getCellData(0));
            assertEquals("865.000 đ", bang.getColumns().get(4)
                    .getCellData(0));
            cacKy.clear();
            moNhapThuHo(cacKy);
            assertFalse(((VBox) o.get("vungDaNhap")).isVisible());
            return null;
        });
    }

    /** Không hộ nào nợ 3 tháng: nói rõ, chỉ sang mức 1 tháng, không tự đổi. */
    @Test
    void khongHoNoBaThangThiChiSangMucMotThang() throws Exception {
        dangNhapQuanTri();
        HoNoDong ho = new HoNoDong(1, "A0101", "Nguyễn An", "0912345678",
                TRUOC, 1, new BigDecimal("300"), BigDecimal.ZERO, true);
        NoDongDao noDong = (NoDongDao) Proxy.newProxyInstance(
                NoDongDao.class.getClassLoader(),
                new Class<?>[] {NoDongDao.class}, (p, ham, thamSo) ->
                        "danhSachNoTu".equals(ham.getName())
                                && thamSo[0].equals(1) ? List.of(ho)
                                : List.of());
        GiaoDienThu.chay(() -> {
            o = GiaoDienThu.moMan("no-dong.fxml",
                    new NoDongController(new NoDongService(noDong)));
            assertEquals("Không có hộ nợ từ 3 tháng.", chu("bangTrong"));
            assertEquals("Có 1 hộ nợ từ 1 tháng.", chu("nhanMucThap"));
            assertEquals(3, ((ComboBox<?>) o.get("chonMucNo")).getValue());
            assertFalse(((VBox) o.get("khungChiTiet")).isVisible());

            ((Button) o.get("nutMucThap")).fire();
            assertEquals(1, ((ComboBox<?>) o.get("chonMucNo")).getValue());
            assertEquals(ho, ((TableView<?>) o.get("bang"))
                    .getSelectionModel().getSelectedItem());
            assertTrue(((VBox) o.get("khungChiTiet")).isVisible());
            return null;
        });
    }

    private static void dangNhapQuanTri() {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
    }

    private void moNhapThuHo(List<KyThuHo> cacKy) {
        o = GiaoDienThu.moMan("nhap-thu-ho.fxml", new NhapThuHoController(
                new ThuHoService(dao(HoGiaDinhDao.class, ten -> List.of()),
                        DotThuGia.voi(null),
                        dao(ThuHoDao.class, ten -> cacKy))));
    }

    private static ThongKeCongNoThang thangChot(YearMonth thang) {
        return new ThongKeCongNoThang(thang, new BigDecimal("1000"),
                new BigDecimal("600"), new BigDecimal("100"),
                new BigDecimal("300"), true);
    }

    private static void nhanEnter(TableView<?> bang) {
        bang.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "",
                KeyCode.ENTER, false, false, false, false));
    }

    /** Đợt thu của đúng một tháng đã chốt. */
    private static final class DotThuGia {
        static DotThuDao voi(DotThu dot) {
            return (DotThuDao) Proxy.newProxyInstance(
                    DotThuDao.class.getClassLoader(),
                    new Class<?>[] {DotThuDao.class}, (p, ham, thamSo) ->
                            Optional.ofNullable(dot).filter(d -> thamSo
                                    != null && String.valueOf(thamSo[0])
                                    .startsWith(YearMonth.from(d.thang())
                                            .toString())));
        }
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
