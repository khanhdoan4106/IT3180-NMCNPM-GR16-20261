package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.dao.TraCuuNhatKyDao;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.LocNhatKy;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.NhatKyService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.util.GiaoDienThu;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.PickResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Ô lọc trên màn thật: chọn ngày trên lịch, chọn mục sau "Tải lại". */
class OLocTest {

    private static final LocalDateTime LUC = LocalDate.now().atTime(8, 0);
    private static final LocalDate HOM_QUA = LocalDate.now().minusDays(1);

    /** Mã 2 ghi hôm nay, mã 1 ghi hôm qua. */
    private static final List<NhatKy> NHAT_KY = List.of(
            new NhatKy(2, LUC, "thuquy", ThaoTac.values()[0], "B", "sau"),
            new NhatKy(1, LUC.minusDays(1), "admin", ThaoTac.values()[0],
                    "A", "trước"));

    /** Mã 2 lập tháng này, mã 1 lập tháng trước. */
    private static final List<BienLai> PHIEU = List.of(phieu(2, LUC),
            phieu(1, LUC.minusMonths(1)));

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
    void chonNgayTrenLichThiLocTheoNgayMoi() throws Exception {
        GiaoDienThu.chay(() -> {
            Map<String, Object> o = moNhatKy();
            assertEquals(List.of(2, 1), maNhatKy(o));
            DatePicker oDenNgay = (DatePicker) o.get("oDenNgay");

            bamNgay(oDenNgay, HOM_QUA);

            assertEquals(HOM_QUA, oDenNgay.getValue());
            assertEquals(List.of(1), maNhatKy(o));
            return null;
        });
    }

    @Test
    void nhatKyTaiLaiRoiChonMoiNguoiThiDanhSachDoi() throws Exception {
        GiaoDienThu.chay(() -> {
            Map<String, Object> o = moNhatKy();
            ComboBox<?> chonNguoi = (ComboBox<?>) o.get("chonNguoi");
            bamMuc(chonNguoi, chonNguoi.getItems().indexOf("admin"));
            assertEquals(List.of(1), maNhatKy(o));

            bamTaiLai(o, "bangNhatKy");
            assertEquals("admin", chonNguoi.getValue());
            assertEquals(List.of(1), maNhatKy(o));

            bamMuc(chonNguoi, 0);
            assertEquals(List.of(2, 1), maNhatKy(o));
            return null;
        });
    }

    @Test
    void phieuThuTaiLaiRoiChonTatCaCacThangThiDanhSachDoi()
            throws Exception {
        GiaoDienThu.chay(() -> {
            Map<String, Object> o = moPhieuThu();
            assertEquals(List.of(2), maPhieu(o));

            bamTaiLai(o, "bangPhieu");
            assertEquals(List.of(2), maPhieu(o));

            bamMuc((ComboBox<?>) o.get("chonThang"), 0);
            assertEquals(List.of(2, 1), maPhieu(o));
            return null;
        });
    }

    /** Mở lịch rồi bấm chuột trái vào một ngày. */
    private static void bamNgay(DatePicker o, LocalDate ngay) {
        o.show();
        DateCell oNgay = ((DatePickerSkin) o.getSkin()).getPopupContent()
                .lookupAll(".day-cell").stream().map(n -> (DateCell) n)
                .filter(n -> ngay.equals(n.getItem())).findFirst()
                .orElseThrow();
        oNgay.fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 1, 1, 1, 1,
                MouseButton.PRIMARY, 1, false, false, false, false, true,
                false, false, true, false, true,
                new PickResult(oNgay, 1, 1)));
    }

    /** Mở danh sách thả rồi chọn một mục trong đó. */
    private static void bamMuc(ComboBox<?> o, int viTri) {
        o.show();
        ((ListView<?>) ((ComboBoxListViewSkin<?>) o.getSkin())
                .getPopupContent()).getSelectionModel().select(viTri);
        o.hide();
    }

    private static void bamTaiLai(Map<String, Object> o, String bang) {
        ((TableView<?>) o.get(bang)).getScene().getRoot()
                .lookupAll(".button").stream()
                .filter(n -> n instanceof Button nut
                        && "Tải lại".equals(nut.getText()))
                .map(n -> (Button) n).findFirst().orElseThrow().fire();
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> maNhatKy(Map<String, Object> o) {
        return ((TableView<NhatKy>) o.get("bangNhatKy")).getItems()
                .stream().map(NhatKy::id).toList();
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> maPhieu(Map<String, Object> o) {
        return ((TableView<BienLai>) o.get("bangPhieu")).getItems()
                .stream().map(BienLai::id).toList();
    }

    private static Map<String, Object> moNhatKy() {
        TraCuuNhatKyDao dao = new TraCuuNhatKyDao() {
            @Override
            public List<NhatKy> tim(LocNhatKy loc, Integer sauId,
                    int gioiHan) {
                return NHAT_KY.stream().filter(n -> {
                    LocalDate ngay = n.thoiDiem().toLocalDate();
                    return !ngay.isBefore(loc.tuNgay())
                            && !ngay.isAfter(loc.denNgay())
                            && (loc.tenDangNhap() == null || loc
                                    .tenDangNhap().equals(n.tenDangNhap()));
                }).toList();
            }

            @Override
            public int dem(LocNhatKy loc) {
                return tim(loc, null, 0).size();
            }

            @Override
            public List<String> cacNguoiThucHien() {
                return List.of("admin", "thuquy");
            }
        };
        return GiaoDienThu.moMan("nhat-ky.fxml",
                new NhatKyController(new NhatKyService(dao)));
    }

    private static Map<String, Object> moPhieuThu() {
        BienLaiDao dao = (BienLaiDao) Proxy.newProxyInstance(
                BienLaiDao.class.getClassLoader(),
                new Class<?>[] {BienLaiDao.class}, (o, ham, thamSo) ->
                switch (ham.getName()) {
                    case "tim" -> locPhieu((LocPhieuThu) thamSo[0]);
                    case "dem" -> locPhieu((LocPhieuThu) thamSo[0]).size();
                    case "cacThangCoPhieu" -> PHIEU.stream()
                            .map(p -> YearMonth.from(p.thoiDiem())).toList();
                    default -> throw new UnsupportedOperationException(
                            ham.getName());
                });
        return GiaoDienThu.moMan("phieu-thu.fxml", new BienLaiController(
                new BienLaiService(dao), new PhieuThuService(
                        DaoThuPhiGia.giaDao(PhieuThuDao.class, "", null))));
    }

    private static List<BienLai> locPhieu(LocPhieuThu loc) {
        return PHIEU.stream().filter(p -> loc.thang() == null
                || loc.thang().equals(YearMonth.from(p.thoiDiem())))
                .toList();
    }

    private static BienLai phieu(int id, LocalDateTime luc) {
        return new BienLai(id, "PT-2026-0000" + id, "A0101", "Chủ hộ",
                "TIEN_MAT", null, "Thủ quỹ", 1, true, luc,
                new BigDecimal("350000"), 0, false, null, null, null,
                List.of(), null);
    }
}
