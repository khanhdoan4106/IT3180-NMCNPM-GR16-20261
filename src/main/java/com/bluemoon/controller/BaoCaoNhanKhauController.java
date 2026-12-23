package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoNhanKhauDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.service.BaoCaoNhanKhauService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.ChiaTrang;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.InAn;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.XuatExcel;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntFunction;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/** Điều khiển màn hình báo cáo nhân khẩu tạm vắng, tạm trú. */
public class BaoCaoNhanKhauController {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final System.Logger NHAT_KY = System.getLogger(
            BaoCaoNhanKhauController.class.getName());

    private static final String TAM_VANG = "Tạm vắng";
    private static final String TAM_TRU = "Tạm trú";

    /** Vùng in A4 ngang khi máy chưa cài máy in, tính bằng điểm. */
    private static final double RONG_IN_A4 = 770;
    private static final double CAO_IN_A4 = 523;

    /** Chiều cao một dòng khi in, tính bằng điểm (1/72 inch). */
    private static final double DONG_IN_CAO = 18;

    /** Phần tiêu đề và chân trang chiếm chỗ trên mỗi trang in. */
    private static final double PHAN_DAU_CHAN_IN = 90;

    private static final String CHUA_LAP =
            "Chọn ngày và lập báo cáo để xem dữ liệu.";

    private final BaoCaoNhanKhauService service =
            new BaoCaoNhanKhauService(new BaoCaoNhanKhauDaoJdbc());

    @FXML private ComboBox<String> oLoai;
    @FXML private DatePicker oNgayBaoCao;
    @FXML private Label tieuDeBang;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotThuongTru;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotSoGiay;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private Label thongBaoRong;
    @FXML private Label ngayBaoCaoIn;
    @FXML private Label bangTrong;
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
        Ngay.dat(oNgayBaoCao, LocalDate.now());
        oNgayBaoCao.valueProperty().addListener(
                (o, cu, moi) -> capNhatNut());
        cauHinhBang();
        oLoai.getItems().setAll(TAM_VANG, TAM_TRU);
        oLoai.setValue(TAM_VANG);
        oLoai.valueProperty().addListener((o, cu, moi) -> doiLoai());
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
        cotThuongTru.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().noiThuongTru())));
        cotSoGiay.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().soGiay())));
        CotBang.hienDuNoiDung(cotHoTen);
        CotBang.rutGonCoChuThich(cotThuongTru);
        CotBang.rutGonCoChuThich(cotLyDo);
        CotBang.rutGonCoChuThich(cotNoiDen);
        CotBang.gianTheoBang(bang, cotHoTen, cotThuongTru, cotLyDo,
                cotNoiDen);
    }

    private boolean tamTru() {
        return TAM_TRU.equals(oLoai.getValue());
    }

    /** "tạm vắng" hoặc "tạm trú", theo loại đang chọn. */
    private String tenLoai() {
        return tamTru() ? "tạm trú" : "tạm vắng";
    }

    /** Đổi cột theo loại rồi lập lại, để bảng không lẫn hai loại. */
    private void doiLoai() {
        cotThuongTru.setVisible(tamTru());
        cotSoGiay.setVisible(tamTru());
        cotNoiDen.setVisible(!tamTru());
        tieuDeBang.setText("DANH SÁCH NHÂN KHẨU "
                + tenLoai().toUpperCase(Locale.ROOT));
        taiBaoCao();
    }

    private static String giaTri(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }

    /** Tải danh sách theo loại và ngày được chọn. */
    @FXML
    private void taiBaoCao() {
        anThongBao();
        if (!Ngay.hopLe(oNgayBaoCao)) {
            capNhatNut();
            return;
        }
        LocalDate ngay = oNgayBaoCao.getValue();
        if (ngay == null) {
            hienLoi("Vui lòng chọn ngày báo cáo.");
            return;
        }
        ngayDaLap = null;
        bangTrong.setText(CHUA_LAP);
        try {
            List<DongBaoCaoNhanKhau> duLieu = tamTru()
                    ? service.lapDanhSachTamTru(ngay)
                    : service.lapBaoCao(ngay);
            bang.setItems(FXCollections.observableArrayList(duLieu));
            ngayBaoCaoIn.setText("Ngày báo cáo: " + ngay.format(NGAY));
            ngayDaLap = ngay;
            boolean rong = duLieu.isEmpty();
            thongBaoRong.setVisible(rong);
            if (rong) {
                String cau = "Không có dữ liệu nhân khẩu " + tenLoai()
                        + " tại ngày " + ngay.format(NGAY) + ".";
                thongBaoRong.setText(cau);
                bangTrong.setText(cau);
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
            hienLoi("Không có dữ liệu. Chọn ngày rồi bấm "
                    + "“Lập báo cáo”.");
            return false;
        }
        if (!ngayDaLap.equals(oNgayBaoCao.getValue())) {
            hienLoi("Ngày báo cáo đã đổi. Bấm “Lập báo cáo” trước khi "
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
        chonTep.setTitle("Lưu báo cáo nhân khẩu " + tenLoai());
        chonTep.setInitialFileName((tamTru()
                ? "bao-cao-tam-tru-" : "bao-cao-tam-vang-")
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
            if (tamTru()) {
                XuatExcel.xuatTamTru(Path.of(tep.toURI()), ngay,
                        bang.getItems());
            } else {
                XuatExcel.xuatTamVang(Path.of(tep.toURI()), ngay,
                        bang.getItems());
            }
            hienThanhCong("Đã lưu báo cáo nhân khẩu " + tenLoai()
                    + " tại: " + tep.getAbsolutePath());
        } catch (IOException | IllegalArgumentException loi) {
            NHAT_KY.log(System.Logger.Level.WARNING,
                    "Không xuất được tệp Excel " + tep, loi);
            hienLoi("Không lưu được tệp Excel. Nếu tệp đang mở trong "
                    + "Excel, hãy đóng tệp rồi thử lại.");
        }
    }

    /** Mở hộp xem trước từng trang; bấm "In" mới gửi máy in (AC-100). */
    @FXML
    private void inBaoCao() {
        anThongBao();
        if (!baoCaoConDung()) {
            return;
        }
        Printer mayIn = Printer.getDefaultPrinter();
        PageLayout khoGiay = mayIn == null ? null : khoNgang(mayIn);
        moXemTruoc(khoGiay == null
                ? taoCacTrangIn(RONG_IN_A4, CAO_IN_A4)
                : taoCacTrangIn(khoGiay.getPrintableWidth(),
                        khoGiay.getPrintableHeight()));
    }

    private static PageLayout khoNgang(Printer mayIn) {
        return mayIn.createPageLayout(Paper.A4, PageOrientation.LANDSCAPE,
                Printer.MarginType.DEFAULT);
    }

    private void moXemTruoc(List<VBox> cacTrang) {
        Dialog<ButtonType> hopThoai = new Dialog<>();
        hopThoai.setTitle("Xem trước bản in");
        ButtonType loaiIn =
                new ButtonType("In", ButtonBar.ButtonData.OK_DONE);
        hopThoai.getDialogPane().getButtonTypes().addAll(loaiIn,
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));

        ScrollPane cuon = new ScrollPane();
        cuon.setPrefSize(840, 440);
        cuon.getStyleClass().add("cuon-form");
        Button truoc = new Button("Trang trước");
        Button sau = new Button("Trang sau");
        Label soTrang = new Label();
        int[] dangXem = {0};
        Runnable hien = () -> {
            VBox trang = cacTrang.get(dangXem[0]);
            trang.setStyle("-fx-background-color: white; "
                    + "-fx-padding: 16; -fx-border-color: #CBD5E1;");
            cuon.setContent(trang);
            cuon.setVvalue(0);
            soTrang.setText("Trang " + (dangXem[0] + 1) + "/"
                    + cacTrang.size());
            truoc.setDisable(dangXem[0] == 0);
            sau.setDisable(dangXem[0] == cacTrang.size() - 1);
        };
        truoc.setOnAction(e -> {
            dangXem[0]--;
            hien.run();
        });
        sau.setOnAction(e -> {
            dangXem[0]++;
            hien.run();
        });
        hien.run();
        HBox chuyenTrang = new HBox(12, truoc, soTrang, sau);
        chuyenTrang.setAlignment(Pos.CENTER);

        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(new VBox(10, cuon, chuyenTrang));
        hopThoai.getDialogPane().lookupButton(loaiIn).getStyleClass()
                .add("nut-chinh");
        hopThoai.showAndWait().filter(loaiIn::equals)
                .ifPresent(nut -> guiMayIn());
    }

    /** Gửi mọi trang tới máy in người dùng chọn. */
    private void guiMayIn() {
        PrinterJob congViec = PrinterJob.createPrinterJob();
        if (congViec == null) {
            hienLoi("Không tìm thấy máy in. "
                    + "Hãy bật máy in hoặc cài máy in PDF trong Windows "
                    + "rồi bấm in lại.");
            return;
        }
        congViec.getJobSettings()
                .setPageLayout(khoNgang(congViec.getPrinter()));
        Window cuaSo = bang.getScene() == null
                ? null : bang.getScene().getWindow();
        if (!congViec.showPrintDialog(cuaSo)) {
            congViec.cancelJob();
            return;
        }
        PageLayout khoGiay = congViec.getJobSettings().getPageLayout();
        List<VBox> cacTrang = taoCacTrangIn(khoGiay.getPrintableWidth(),
                khoGiay.getPrintableHeight());
        for (VBox trang : cacTrang) {
            new Scene(trang);
            trang.applyCss();
            // Gốc của Scene chưa hiện nên rộng 0; không đặt kích thước thì
            // tiêu đề, ngày và "Trang i/n" rộng 0 và in ra thành "...".
            trang.resize(khoGiay.getPrintableWidth(),
                    trang.prefHeight(khoGiay.getPrintableWidth()));
            trang.layout();
        }
        if (!InAn.gui(congViec, khoGiay, cacTrang)) {
            hienLoi(InAn.CHUA_IN_DUOC);
            return;
        }
        hienThanhCong("Đã gửi " + cacTrang.size()
                + " trang báo cáo tới máy in.");
    }

    /**
     * Dựng các trang in: chữ dài xuống dòng trong ô nên chia trang theo
     * chiều cao thật của từng dòng.
     */
    private List<VBox> taoCacTrangIn(double rong, double cao) {
        List<TableColumn<DongBaoCaoNhanKhau, ?>> cot =
                new ArrayList<>();
        bang.getColumns().stream().filter(TableColumn::isVisible)
                .forEach(cot::add);
        double tong = cot.stream()
                .mapToDouble(TableColumn::getPrefWidth).sum();
        double[] rongCot = cot.stream()
                .mapToDouble(c -> c.getPrefWidth() / tong
                        * (rong - 4 * (cot.size() - 1)))
                .toArray();
        List<GridPane> cacDong = new ArrayList<>();
        for (DongBaoCaoNhanKhau dong : bang.getItems()) {
            cacDong.add(dongIn(rongCot, c -> {
                Object giaTri = cot.get(c).getCellData(dong);
                return giaTri == null ? "" : giaTri.toString();
            }, false));
        }
        List<ChiaTrang.Trang<GridPane>> chia = ChiaTrang.chiaCoTong(cacDong,
                d -> caoThat(d, rong), cao - PHAN_DAU_CHAN_IN, 0);

        List<VBox> ketQua = new ArrayList<>();
        for (int i = 0; i < chia.size(); i++) {
            Label tieuDe = new Label(tieuDeBang.getText());
            tieuDe.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            Label ngay =
                    new Label("Ngày báo cáo: " + ngayDaLap.format(NGAY));
            ngay.setStyle("-fx-font-size: 10px;");
            Label chanTrang =
                    new Label("Trang " + (i + 1) + "/" + chia.size());
            chanTrang.setStyle("-fx-font-size: 9px;");
            VBox trang = new VBox(6, tieuDe, ngay,
                    dongIn(rongCot, c -> cot.get(c).getText(), true));
            trang.getChildren().addAll(chia.get(i).dong());
            trang.getChildren().add(chanTrang);
            trang.setPadding(Insets.EMPTY);
            trang.setPrefWidth(rong);
            trang.setMaxWidth(rong);
            // Không đặt nền thì trang in lấy nền xám của .root.
            trang.setStyle("-fx-background-color: white;");
            ketQua.add(trang);
        }
        return ketQua;
    }

    private static GridPane dongIn(double[] rongCot,
            IntFunction<String> chu, boolean dau) {
        GridPane luoi = new GridPane();
        luoi.setHgap(4);
        for (int c = 0; c < rongCot.length; c++) {
            Label o = new Label(chu.apply(c));
            o.setWrapText(true);
            o.setMinWidth(rongCot[c]);
            o.setPrefWidth(rongCot[c]);
            o.setMaxWidth(rongCot[c]);
            o.setMinHeight(DONG_IN_CAO);
            o.setStyle("-fx-font-size: 10px;"
                    + (dau ? " -fx-font-weight: bold;" : ""));
            luoi.add(o, c, 0);
        }
        return luoi;
    }

    /** Chiều cao của một dòng in, kể cả khoảng cách tới dòng sau. */
    private static double caoThat(GridPane dong, double rong) {
        VBox khung = new VBox(dong);
        new Scene(khung);
        khung.applyCss();
        double cao = dong.prefHeight(rong) + 6;
        khung.getChildren().clear();
        return cao;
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
