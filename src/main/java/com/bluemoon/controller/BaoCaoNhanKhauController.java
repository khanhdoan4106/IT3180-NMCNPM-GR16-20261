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
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.OSo;
import com.bluemoon.util.XuatExcel;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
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

    /** Cỡ chữ khi in, thử từ lớn tới nhỏ; nhỏ nhất là 12 (ui.md). */
    private static final int[] CO_CHU_IN = {14, 13, 12};

    /** Cột chữ dài hẹp hơn mức này thì giảm cỡ chữ cả bảng. */
    static final double COT_DAI_TOI_THIEU = 100;

    /** Cột chữ ngắn rộng hơn mức này thì xuống dòng (số giấy quá dài). */
    private static final double COT_NGAN_TOI_DA = 140;

    /** Khoảng cách giữa hai cột và giữa hai dòng khi in. */
    private static final double KHOANG_IN = 6;

    private static final String PHONG_IN = "Be Vietnam Pro";

    private static final String CHUA_LAP =
            "Chọn ngày rồi bấm “Lập báo cáo” để xem dữ liệu.";

    private final BaoCaoNhanKhauService service =
            new BaoCaoNhanKhauService(new BaoCaoNhanKhauDaoJdbc());

    /** Bề rộng bảng đủ mọi cột, theo loại báo cáo. */
    private static final double DU_COT_TAM_VANG = 1100;
    private static final double DU_COT_TAM_TRU = 1180;

    /** Dưới mức này "Đến ngày" ghi dưới "Từ ngày". */
    private static final double DU_HAI_COT_NGAY = 880;

    /** Dưới mức này bảng tạm trú bớt cả cột số giấy. */
    private static final double DU_COT_SO_GIAY = 920;

    @FXML private ComboBox<String> oLoai;
    @FXML private DatePicker oNgayBaoCao;
    @FXML private OSo soNguoi;
    @FXML private OSo soCanHo;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotThuongTru;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotSoGiay;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private OSo ngayBaoCaoIn;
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
    @FXML private KhungNut khungXuat;
    @FXML private Button nutLap;
    @FXML private Button nutIn;
    @FXML private KhungNut khungIn;

    /** Ngày của lần lập báo cáo gần nhất thành công; null khi chưa lập. */
    private LocalDate ngayDaLap;

    /** Khởi tạo bộ điều khiển và mặc định báo cáo hôm nay. */
    @FXML
    private void initialize() {
        bang.widthProperty().addListener((o, cu, moi) -> botCotTheoCo());
        thongBaoLoi.managedProperty().bind(
                thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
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
        CotBang.haiDong(cotTuNgay, d -> cotDenNgay.isVisible() ? null
                : "đến " + d.denNgay().format(NGAY));
        CotBang.rutGonCoChuThich(cotThuongTru);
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
        cotNoiDen.setVisible(!tamTru());
        botCotTheoCo();
        taiBaoCao();
    }

    /** Cửa sổ hẹp bớt cột trên màn; bản in và tệp Excel vẫn đủ cột. */
    private void botCotTheoCo() {
        double rong = bang.getWidth();
        boolean du = rong <= 0 || rong >= (tamTru() ? DU_COT_TAM_TRU
                : DU_COT_TAM_VANG);
        cotNgaySinh.setVisible(du);
        cotCccd.setVisible(du);
        // Hẹp nữa thì "Đến ngày" thành dòng phụ, nhường chỗ cho lý do, nơi đến.
        boolean haiCotNgay = rong <= 0 || rong >= DU_HAI_COT_NGAY;
        if (haiCotNgay != cotDenNgay.isVisible()) {
            cotDenNgay.setVisible(haiCotNgay);
            bang.refresh();
        }
        cotSoGiay.setVisible(tamTru() && (du || rong >= DU_COT_SO_GIAY));
    }

    /** Cột có trong bản in, không phụ thuộc cửa sổ đang rộng hay hẹp. */
    private boolean coTrongBanIn(TableColumn<DongBaoCaoNhanKhau, ?> cot) {
        return cot.isVisible() || cot == cotNgaySinh || cot == cotCccd
                || cot == cotDenNgay || cot == cotSoGiay && tamTru();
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
            LoiDuoiO.hien(oNgayBaoCao, "Vui lòng chọn ngày báo cáo.");
            oNgayBaoCao.requestFocus();
            return;
        }
        ngayDaLap = null;
        bangTrong.setText(CHUA_LAP);
        try {
            List<DongBaoCaoNhanKhau> duLieu = tamTru()
                    ? service.lapDanhSachTamTru(ngay)
                    : service.lapBaoCao(ngay);
            bang.setItems(FXCollections.observableArrayList(duLieu));
            ngayDaLap = ngay;
            CotBang.daTai(bang);
            if (duLieu.isEmpty()) {
                bangTrong.setText("Không có nhân khẩu " + tenLoai()
                        + " ngày " + ngay.format(NGAY)
                        + ". Chọn loại hoặc ngày khác.");
            }
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang, "Chưa tải được dữ liệu. Bấm “Lập báo "
                    + "cáo” để thử lại.");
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
        ngayBaoCaoIn.setSo(ngayDaLap == null ? "–"
                : ngayDaLap.format(NGAY));
        soNguoi.setSo(ngayDaLap == null ? "–"
                : String.valueOf(bang.getItems().size()));
        soCanHo.setSo(ngayDaLap == null ? "–" : String.valueOf(
                bang.getItems().stream().map(DongBaoCaoNhanKhau::maCanHo)
                        .distinct().count()));
        String nhac = ngayDaLap != null
                && !ngayDaLap.equals(oNgayBaoCao.getValue())
                ? "Ngày báo cáo đã thay đổi. Bấm “Lập báo cáo” để cập nhật."
                : "Không có dữ liệu để in hoặc xuất.";
        khungXuat.setNhac(nhac);
        khungIn.setNhac(nhac);
        nutXuatExcel.setDisable(!duocDung);
        nutIn.setDisable(!duocDung);
        // Mỗi lúc một nút chính: có báo cáo thì việc tiếp theo là in.
        nutLap.getStyleClass().remove("nut-chinh");
        nutIn.getStyleClass().remove("nut-chinh");
        (duocDung ? nutIn : nutLap).getStyleClass().add("nut-chinh");
    }

    private boolean baoCaoConDung() {
        if (ngayDaLap == null || bang.getItems().isEmpty()) {
            hienLoi("Không có dữ liệu. Vui lòng chọn ngày rồi bấm “Lập báo "
                    + "cáo”.");
            return false;
        }
        if (!ngayDaLap.equals(oNgayBaoCao.getValue())) {
            hienLoi("Ngày báo cáo đã thay đổi. Vui lòng bấm “Lập báo cáo” "
                    + "trước khi xuất hoặc in.");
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
            HopThoai.baoDaLuuTep("Đã xuất báo cáo nhân khẩu " + tenLoai(),
                    tep.toPath());
        } catch (IOException | IllegalArgumentException loi) {
            NHAT_KY.log(System.Logger.Level.WARNING,
                    "Không xuất được tệp Excel " + tep, loi);
            hienLoi("Chưa lưu được tệp Excel. Vui lòng đóng tệp nếu đang mở "
                    + "trong Excel rồi thử lại.");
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
            hienLoi("Không tìm thấy máy in. Vui lòng bật máy in hoặc cài máy "
                    + "in PDF trong Windows rồi thử lại.");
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
            InAn.baoChuaIn(congViec, this::hienLoi);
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
        List<TableColumn<DongBaoCaoNhanKhau, ?>> cot = bang.getColumns()
                .stream().filter(this::coTrongBanIn).toList();
        List<List<String>> chu = new ArrayList<>();
        for (DongBaoCaoNhanKhau dong : bang.getItems()) {
            chu.add(cot.stream().map(c -> chuIn(c.getCellData(dong)))
                    .toList());
        }
        int coChu = 0;
        double[] rongCot = {};
        for (int co : CO_CHU_IN) {
            coChu = co;
            double[] can = rongCan(cot, chu, co);
            rongCot = chiaRong(rong, can);
            if (duRong(can, rongCot)) {
                break;
            }
        }

        List<GridPane> cacDong = new ArrayList<>();
        for (List<String> dong : chu) {
            cacDong.add(dongIn(rongCot, dong, coChu, false));
        }
        double caoKhuDong = cao - caoThat(trangIn(rongCot, cot, coChu,
                List.of(), "Trang 1/1"), rong);
        List<ChiaTrang.Trang<GridPane>> chia = ChiaTrang.chiaCoTong(cacDong,
                d -> caoThat(d, rong) + KHOANG_IN, caoKhuDong, 0);

        List<VBox> ketQua = new ArrayList<>();
        for (int i = 0; i < chia.size(); i++) {
            VBox trang = trangIn(rongCot, cot, coChu, chia.get(i).dong(),
                    "Trang " + (i + 1) + "/" + chia.size());
            trang.setPadding(Insets.EMPTY);
            trang.setPrefWidth(rong);
            trang.setMaxWidth(rong);
            // Không đặt nền thì trang in lấy nền xám của .root.
            trang.setStyle("-fx-background-color: white;");
            ketQua.add(trang);
        }
        return ketQua;
    }

    /** Một trang: tiêu đề, ngày, hàng tên cột, các dòng và số trang. */
    private VBox trangIn(double[] rongCot,
            List<TableColumn<DongBaoCaoNhanKhau, ?>> cot, int coChu,
            List<GridPane> cacDong, String soTrang) {
        VBox trang = new VBox(KHOANG_IN,
                nhanIn("DANH SÁCH NHÂN KHẨU "
                        + tenLoai().toUpperCase(Locale.ROOT), 18, true),
                nhanIn("Ngày báo cáo: " + ngayDaLap.format(NGAY), 14, false),
                dongIn(rongCot, cot.stream().map(TableColumn::getText)
                        .toList(), coChu, true));
        trang.getChildren().addAll(cacDong);
        trang.getChildren().add(nhanIn(soTrang, 14, false));
        return trang;
    }

    private static String chuIn(Object giaTri) {
        String chu = giaTri == null ? "" : giaTri.toString();
        return chu.isBlank() ? "–" : chu;
    }

    /** Cột họ tên, địa chỉ, lý do: chữ dài, được xuống dòng. */
    private boolean chuDai(TableColumn<DongBaoCaoNhanKhau, ?> cot) {
        return cot == cotHoTen || cot == cotThuongTru || cot == cotLyDo
                || cot == cotNoiDen;
    }

    /**
     * Bề rộng để mọi ô của cột nằm trên một dòng; cột chữ dài ghi số âm,
     * là cột được xuống dòng khi giấy không đủ rộng.
     */
    private double[] rongCan(List<TableColumn<DongBaoCaoNhanKhau, ?>> cot,
            List<List<String>> chu, int coChu) {
        double[] rong = new double[cot.size()];
        for (int c = 0; c < rong.length; c++) {
            // Tên cột được xuống dòng giữa hai từ.
            for (String tu : cot.get(c).getText().split(" ")) {
                rong[c] = Math.max(rong[c], rongChu(tu, coChu, true));
            }
            for (List<String> dong : chu) {
                rong[c] = Math.max(rong[c],
                        rongChu(dong.get(c), coChu, false));
            }
            rong[c] = chuDai(cot.get(c)) ? -rong[c]
                    : Math.min(rong[c], COT_NGAN_TOI_DA);
        }
        return rong;
    }

    /**
     * Chia bề rộng giấy: cột ngắn lấy đủ, phần còn lại chia đều cho các
     * cột chữ dài; cột dài nào cần ít hơn phần chia thì nhường chỗ thừa
     * cho cột dài khác.
     *
     * @param rong bề rộng vùng in
     * @param can bề rộng mỗi cột cần, số âm ở cột chữ dài
     * @return bề rộng mọi cột
     */
    static double[] chiaRong(double rong, double[] can) {
        double conLai = rong - KHOANG_IN * (can.length - 1);
        double[] ketQua = new double[can.length];
        List<Integer> cotDai = new ArrayList<>();
        for (int c = 0; c < can.length; c++) {
            if (can[c] < 0) {
                cotDai.add(c);
            } else {
                ketQua[c] = can[c];
                conLai -= can[c];
            }
        }
        cotDai.sort(Comparator.comparingDouble(c -> -can[c]));
        for (int i = 0; i < cotDai.size(); i++) {
            int c = cotDai.get(i);
            ketQua[c] = Math.min(-can[c], conLai / (cotDai.size() - i));
            conLai -= ketQua[c];
        }
        return ketQua;
    }

    /** Cột chữ dài nào cũng đủ chữ hoặc rộng từ mức tối thiểu. */
    private static boolean duRong(double[] can, double[] rongCot) {
        for (int c = 0; c < can.length; c++) {
            if (rongCot[c] < Math.min(-can[c], COT_DAI_TOI_THIEU)) {
                return false;
            }
        }
        return true;
    }

    private static double rongChu(String chu, int coChu, boolean dam) {
        Text mau = new Text(chu);
        mau.setFont(Font.font(PHONG_IN,
                dam ? FontWeight.BOLD : FontWeight.NORMAL, coChu));
        return Math.ceil(mau.getLayoutBounds().getWidth()) + 2;
    }

    private static Label nhanIn(String chu, int coChu, boolean dam) {
        Label nhan = new Label(chu);
        nhan.setStyle("-fx-font-family: '" + PHONG_IN + "'; -fx-font-size: "
                + coChu + "px;" + (dam ? " -fx-font-weight: bold;" : ""));
        return nhan;
    }

    private static GridPane dongIn(double[] rongCot, List<String> chu,
            int coChu, boolean dam) {
        GridPane luoi = new GridPane();
        luoi.setHgap(KHOANG_IN);
        for (int c = 0; c < rongCot.length; c++) {
            Label o = nhanIn(chu.get(c), coChu, dam);
            o.setWrapText(true);
            o.setMinHeight(Region.USE_PREF_SIZE);
            o.setAlignment(Pos.TOP_LEFT);
            o.setMinWidth(rongCot[c]);
            o.setPrefWidth(rongCot[c]);
            o.setMaxWidth(rongCot[c]);
            GridPane.setValignment(o, VPos.TOP);
            luoi.add(o, c, 0);
        }
        return luoi;
    }

    /** Chiều cao thật của một phần trang in, sau khi áp phông chữ. */
    private static double caoThat(Region phan, double rong) {
        VBox khung = new VBox(phan);
        new Scene(khung);
        khung.applyCss();
        double cao = phan.prefHeight(rong);
        khung.getChildren().clear();
        return cao;
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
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
