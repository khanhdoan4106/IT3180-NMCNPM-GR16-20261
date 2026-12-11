package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoNhanKhauDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.service.BaoCaoNhanKhauService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.ChiaTrang;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.XuatExcel;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/** Điều khiển màn hình báo cáo nhân khẩu tạm vắng. */
public class BaoCaoNhanKhauController {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final System.Logger NHAT_KY = System.getLogger(
            BaoCaoNhanKhauController.class.getName());

    /** Chiều cao một dòng khi in, tính bằng điểm (1/72 inch). */
    private static final double DONG_IN_CAO = 18;

    /** Phần tiêu đề và chân trang chiếm chỗ trên mỗi trang in. */
    private static final double PHAN_DAU_CHAN_IN = 90;

    private final BaoCaoNhanKhauService service =
            new BaoCaoNhanKhauService(new BaoCaoNhanKhauDaoJdbc());

    @FXML private DatePicker oNgayBaoCao;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private Label thongBaoRong;
    @FXML private Label ngayBaoCaoIn;
    @FXML private TableView<DongBaoCaoNhanKhau> bang;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotHoTen;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotNgaySinh;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotCccd;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotCanHo;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotTuNgay;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotDenNgay;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotLyDo;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotNoiDen;
    @FXML private Button nutXuatExcel;
    @FXML private Button nutIn;

    /** Ngày của lần lập báo cáo gần nhất thành công; null khi chưa lập. */
    private LocalDate ngayDaLap;

    /** Khởi tạo bộ điều khiển và mặc định báo cáo hôm nay. */
    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(
                thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
        thongBaoRong.managedProperty().bind(
                thongBaoRong.visibleProperty());
        Ngay.ganDinhDang(oNgayBaoCao);
        oNgayBaoCao.setValue(LocalDate.now());
        oNgayBaoCao.valueProperty().addListener(
                (o, cu, moi) -> capNhatNut());
        cauHinhBang();
        taiBaoCao();
    }

    private void cauHinhBang() {
        cotHoTen.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().hoTen()));
        cotNgaySinh.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().ngaySinh().format(NGAY)));
        cotCccd.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().soCccd())));
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotTuNgay.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tuNgay().format(NGAY)));
        cotDenNgay.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().denNgay().format(NGAY)));
        cotLyDo.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().lyDo())));
        cotNoiDen.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().noiDen())));
        CotBang.hienDuNoiDung(cotHoTen);
        CotBang.rutGonCoChuThich(cotLyDo);
        CotBang.rutGonCoChuThich(cotNoiDen);
        CotBang.gianTheoBang(bang, cotHoTen, cotLyDo, cotNoiDen);
    }

    private static String giaTri(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }

    /** Tải danh sách tạm vắng theo ngày được chọn. */
    @FXML
    private void taiBaoCao() {
        anThongBao();
        LocalDate ngay = oNgayBaoCao.getValue();
        if (ngay == null) {
            hienLoi("Vui lòng chọn ngày báo cáo.");
            return;
        }
        ngayDaLap = null;
        try {
            List<DongBaoCaoNhanKhau> duLieu = service.lapBaoCao(ngay);
            bang.setItems(FXCollections.observableArrayList(duLieu));
            ngayBaoCaoIn.setText("Ngày báo cáo: " + ngay.format(NGAY));
            ngayDaLap = ngay;
            boolean rong = duLieu.isEmpty();
            thongBaoRong.setVisible(rong);
            if (rong) {
                thongBaoRong.setText(
                        "Không có dữ liệu nhân khẩu tạm vắng tại ngày "
                        + ngay.format(NGAY) + ".");
            }
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            hienLoi(loi.getMessage());
        }
        capNhatNut();
    }

    /**
     * Chỉ cho xuất và in khi bảng đang hiện đúng báo cáo của ngày trong ô:
     * đổi ngày mà chưa lập lại thì tắt hai nút.
     */
    private void capNhatNut() {
        boolean duocDung = ngayDaLap != null
                && ngayDaLap.equals(oNgayBaoCao.getValue())
                && !bang.getItems().isEmpty();
        nutXuatExcel.setDisable(!duocDung);
        nutIn.setDisable(!duocDung);
    }

    private boolean baoCaoConDung() {
        if (ngayDaLap == null || bang.getItems().isEmpty()) {
            hienLoi("Không có dữ liệu. Chọn ngày rồi bấm Lập báo cáo.");
            return false;
        }
        if (!ngayDaLap.equals(oNgayBaoCao.getValue())) {
            hienLoi("Ngày báo cáo đã đổi. Bấm Lập báo cáo trước khi "
                    + "xuất hoặc in.");
            return false;
        }
        return true;
    }

    /** Mở hộp thoại lưu và xuất báo cáo thành tệp Excel. */
    @FXML
    private void xuatExcel() {
        anThongBao();
        if (!baoCaoConDung()) {
            return;
        }
        LocalDate ngay = ngayDaLap;
        FileChooser chonTep = new FileChooser();
        chonTep.setTitle("Lưu báo cáo nhân khẩu tạm vắng");
        chonTep.setInitialFileName("bao-cao-tam-vang-"
                + ngay + ".xlsx");
        chonTep.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel (*.xlsx)", "*.xlsx"));
        Window cuaSo = bang.getScene() == null
                ? null : bang.getScene().getWindow();
        java.io.File tep = chonTep.showSaveDialog(cuaSo);
        if (tep == null) {
            return;
        }
        try {
            XuatExcel.xuatTamVang(Path.of(tep.toURI()), ngay,
                    bang.getItems());
            hienThanhCong("Đã xuất báo cáo Excel thành công.");
        } catch (IOException | IllegalArgumentException loi) {
            NHAT_KY.log(System.Logger.Level.WARNING,
                    "Không xuất được tệp Excel " + tep, loi);
            hienLoi("Không lưu được tệp Excel. Nếu tệp đang mở trong "
                    + "Excel, hãy đóng tệp rồi thử lại.");
        }
    }

    /**
     * In báo cáo, đủ mọi trang; có thể chọn máy in PDF trong hộp thoại hệ
     * thống. Màn xem trước để Sprint 4.
     */
    @FXML
    private void inBaoCao() {
        anThongBao();
        if (!baoCaoConDung()) {
            return;
        }
        PrinterJob congViec = PrinterJob.createPrinterJob();
        if (congViec == null) {
            hienLoi("Không tìm thấy máy in. "
                    + "Hãy bật máy in hoặc cài máy in PDF trong Windows "
                    + "rồi bấm in lại.");
            return;
        }
        Printer mayIn = congViec.getPrinter();
        congViec.getJobSettings().setPageLayout(mayIn.createPageLayout(
                Paper.A4, PageOrientation.LANDSCAPE,
                Printer.MarginType.DEFAULT));
        Window cuaSo = bang.getScene() == null
                ? null : bang.getScene().getWindow();
        if (!congViec.showPrintDialog(cuaSo)) {
            congViec.cancelJob();
            return;
        }
        PageLayout khoGiay = congViec.getJobSettings().getPageLayout();
        int soDong = Math.max(1, (int) ((khoGiay.getPrintableHeight()
                - PHAN_DAU_CHAN_IN) / DONG_IN_CAO));
        List<List<DongBaoCaoNhanKhau>> cacTrang =
                ChiaTrang.chia(List.copyOf(bang.getItems()), soDong);
        for (int i = 0; i < cacTrang.size(); i++) {
            VBox trang = taoTrangIn(cacTrang.get(i), i + 1, cacTrang.size(),
                    khoGiay.getPrintableWidth());
            if (!congViec.printPage(khoGiay, trang)) {
                congViec.cancelJob();
                hienLoi("Không in được báo cáo. "
                        + "Hãy kiểm tra máy in đang bật, còn giấy "
                        + "rồi bấm in lại.");
                return;
            }
        }
        congViec.endJob();
        hienThanhCong("Đã gửi " + cacTrang.size()
                + " trang báo cáo tới máy in.");
    }

    private VBox taoTrangIn(List<DongBaoCaoNhanKhau> dong, int soTrang,
            int tongTrang, double rong) {
        List<TableColumn<DongBaoCaoNhanKhau, ?>> cot = bang.getColumns();
        double tongRongCot = cot.stream()
                .mapToDouble(TableColumn::getPrefWidth).sum();
        GridPane luoi = new GridPane();
        luoi.setHgap(4);
        for (int c = 0; c < cot.size(); c++) {
            double rongCot = cot.get(c).getPrefWidth() / tongRongCot
                    * (rong - 4 * (cot.size() - 1));
            luoi.add(oIn(cot.get(c).getText(), rongCot, true), c, 0);
            for (int r = 0; r < dong.size(); r++) {
                Object giaTri = cot.get(c).getCellData(dong.get(r));
                luoi.add(oIn(giaTri == null ? "" : giaTri.toString(),
                        rongCot, false), c, r + 1);
            }
        }
        Label tieuDe = new Label("DANH SÁCH NHÂN KHẨU TẠM VẮNG");
        tieuDe.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        Label ngay = new Label("Ngày báo cáo: " + ngayDaLap.format(NGAY));
        Label chanTrang = new Label("Trang " + soTrang + "/" + tongTrang);
        chanTrang.setStyle("-fx-font-size: 9px;");
        VBox trang = new VBox(6, tieuDe, ngay, luoi, chanTrang);
        trang.setPadding(Insets.EMPTY);
        trang.setPrefWidth(rong);
        new Scene(trang);
        trang.applyCss();
        trang.layout();
        return trang;
    }

    private static Label oIn(String chu, double rong, boolean dau) {
        Label o = new Label(chu);
        o.setMinWidth(rong);
        o.setPrefWidth(rong);
        o.setMaxWidth(rong);
        o.setMinHeight(DONG_IN_CAO);
        o.setStyle("-fx-font-size: 10px;"
                + (dau ? " -fx-font-weight: bold;" : ""));
        return o;
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        thongBaoRong.setVisible(false);
    }

    private void hienLoi(String noiDung) {
        thongBaoLoi.setText(noiDung);
        thongBaoLoi.setVisible(true);
    }

    private void hienThanhCong(String noiDung) {
        thongBaoThanhCong.setText(noiDung);
        thongBaoThanhCong.setVisible(true);
    }
}
