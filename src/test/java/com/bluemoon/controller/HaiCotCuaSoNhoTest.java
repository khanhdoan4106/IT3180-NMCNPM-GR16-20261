package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.NoDongDao;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.dao.ThongKeKhoanThuDao;
import com.bluemoon.dao.TraCuuNhatKyDao;
import com.bluemoon.dao.TraCuuPhiDao;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TongQuanKhoanThu;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.KhoanPhiService;
import com.bluemoon.service.NhatKyService;
import com.bluemoon.service.NoDongService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.service.ThongKeKhoanThuService;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.util.ChiaDoi;
import com.bluemoon.util.GiaoDienThu;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Ở cửa sổ nhỏ nhất, danh sách và chi tiết đứng cạnh nhau. */
class HaiCotCuaSoNhoTest {

    private static final YearMonth THANG = YearMonth.of(2026, 12);
    private static final List<TongQuanKhoanThu> KHOAN = List.of(
            new TongQuanKhoanThu(1, "Phí dịch vụ", new BigDecimal("300"),
                    new BigDecimal("100")),
            new TongQuanKhoanThu(2, "Phí quản lý", new BigDecimal("700"),
                    new BigDecimal("400")));

    /** Bề rộng khung nội dung khi cửa sổ 1120×645. */
    private static final double RONG = 760;

    /** Số lượt vẽ để bảng bớt cột rồi chia lại bề rộng. */
    private static final int SO_LUOT = 4;

    /** Bề rộng thanh cuộn dọc của bảng. */
    private static final double THANH_CUON = 14;

    /** Đủ cho "999.999.999 đ". */
    private static final double COT_TIEN = 142;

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
    void phieuThu() throws Exception {
        kiem("phieu-thu.fxml", () -> new BienLaiController(
                new BienLaiService(dao(BienLaiDao.class)),
                new PhieuThuService(dao(PhieuThuDao.class))));
    }

    @Test
    void danhMucKhoanThu() throws Exception {
        kiem("danh-muc-khoan-thu.fxml", () -> new DanhMucKhoanThuController(
                new KhoanPhiService(dao(KhoanPhiDao.class))));
    }

    @Test
    void traCuuPhi() throws Exception {
        kiem("tra-cuu-phi.fxml", () -> new TraCuuPhiController(
                new TraCuuPhiService(dao(TraCuuPhiDao.class))));
    }

    @Test
    void noDong() throws Exception {
        kiem("no-dong.fxml", () -> new NoDongController(
                new NoDongService(dao(NoDongDao.class))));
    }

    @Test
    void nhatKy() throws Exception {
        kiem("nhat-ky.fxml", () -> new NhatKyController(
                new NhatKyService(dao(TraCuuNhatKyDao.class))));
    }

    @Test
    void quanLyTaiKhoan() throws Exception {
        kiem("quan-ly-tai-khoan.fxml", QuanLyTaiKhoanController::new);
    }

    /** Dòng tổng nằm ngoài bảng nên bảng cuộn tới đâu cũng thấy. */
    @Test
    void thongKeLuonThayDongTong() throws Exception {
        Map<String, Object> o = kiem("thong-ke-khoan-thu.fxml",
                () -> new ThongKeKhoanThuController(
                        new ThongKeKhoanThuService(dao(KhoanPhiDao.class),
                                dao(ThongKeKhoanThuDao.class))));

        GiaoDienThu.chay(() -> {
            assertEquals(KHOAN, ((TableView<?>) o.get("bangKhoan"))
                    .getItems());
            HBox tong = (HBox) o.get("dongTong");
            assertEquals(List.of("Tổng cộng", "500 đ"), tong.getChildren()
                    .stream().filter(Node::isVisible)
                    .map(n -> ((Label) n).getText()).toList());
            // Số đã ẩn ở bảng thì ghi dưới dòng tổng.
            assertEquals("Phải thu: 1.000 đ\nĐã thu: 500 đ (50%)",
                    ((Label) o.get("nhanTongPhu")).getText());
            ScrollPane cuon = (ScrollPane) o.get("cuonTrang");
            assertTrue(tong.localToScene(tong.getBoundsInLocal()).getMaxY()
                    <= cuon.localToScene(cuon.getBoundsInLocal())
                            .getMaxY());
            return null;
        });
    }

    private interface TaoMan {
        Object tao();
    }

    private static Map<String, Object> kiem(String tep, TaoMan man)
            throws Exception {
        Map<String, Object> o = GiaoDienThu.chay(
                () -> GiaoDienThu.moMan(tep, man.tao()));
        ChiaDoi chia = GiaoDienThu.chay(() -> {
            ChiaDoi khung = tim(((ScrollPane) o.get("cuonTrang"))
                    .getContent());
            // Chưa có dòng nào thì phần chi tiết ẩn; hiện ra để đo.
            khung.getChildren().forEach(n -> n.setVisible(true));
            khung.setMaxWidth(RONG);
            // Tra cứu phí: chọn hộ thì mới có bảng từng khoản.
            if (o.containsKey("khungMotHo")) {
                ((TableView<?>) o.get("bangHo")).getSelectionModel()
                        .select(0);
            }
            return khung;
        });
        for (int i = 0; i < SO_LUOT; i++) {
            GiaoDienThu.chay(() -> {
                chia.getScene().getRoot().applyCss();
                chia.getScene().getRoot().layout();
                return null;
            });
        }
        GiaoDienThu.chay(() -> {
            assertEquals(RONG, chia.getWidth(), 1);
            assertTrue(chia.isHaiCot(), "rộng " + chia.getWidth());
            Node chiTiet = chia.getChildren().get(1);
            assertTrue(chiTiet.getLayoutX() > 0);
            assertEquals(0, chiTiet.getLayoutY());
            // Cả hai phần nằm gọn trong khung, trang không cuộn thêm.
            ScrollPane cuon = (ScrollPane) o.get("cuonTrang");
            assertTrue(chia.getHeight()
                    <= cuon.getViewportBounds().getHeight() + 1,
                    chia.getHeight() + " trong "
                            + cuon.getViewportBounds().getHeight());
            for (Object giaTri : o.values()) {
                if (giaTri instanceof TableView<?> bang) {
                    kiemBang(bang);
                }
            }
            return null;
        });
        return o;
    }

    private static void kiemBang(TableView<?> bang) {
        double tong = 0;
        for (TableColumn<?, ?> cot : bang.getVisibleLeafColumns()) {
            tong += cot.getWidth();
            if (cot.getStyleClass().contains("cot-tien")) {
                assertTrue(cot.getWidth() >= COT_TIEN,
                        bang.getId() + ": " + cot.getWidth());
            }
        }
        assertTrue(tong <= bang.getWidth() + 1, bang.getId()
                + " cuộn ngang: " + tong + " trong " + bang.getWidth());
        double it = bang.getVisibleLeafColumns().stream()
                .mapToDouble(cot -> cot.getStyleClass()
                        .contains("cot-nhan-dien")
                        ? cot.getMinWidth() : cot.getWidth()).sum();
        assertFalse(bang.getVisibleLeafColumns().stream().anyMatch(cot ->
                cot.getStyleClass().contains("cot-nhan-dien"))
                && it + THANH_CUON > bang.getWidth(),
                bang.getId() + " hết chỗ khi có thanh cuộn: " + it);
    }

    private static ChiaDoi tim(Node nut) {
        if (nut instanceof ChiaDoi chia) {
            return chia;
        }
        return nut instanceof Parent cha ? cha.getChildrenUnmodifiable()
                .stream().map(HaiCotCuaSoNhoTest::tim)
                .filter(n -> n != null).findFirst().orElse(null) : null;
    }

    /** DAO trống, riêng thống kê có một tháng và hai khoản. */
    private static <T> T dao(Class<T> lop) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop}, (o, ham, thamSo) ->
                        switch (ham.getName()) {
                            case "cacThangDaChot" -> List.of(THANG);
                            case "tongQuan" -> KHOAN;
                            case "dem" -> 0;
                            case "layDanhSachHoTraCuu" -> List.of(
                                    new HoTraCuuPhi(1, "A0101", "Chủ hộ",
                                            true, 1, 1, BigDecimal.TEN));
                            default -> List.of();
                        }));
    }
}
