package com.bluemoon.controller;

import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.ThongBaoPhiDaoJdbc;
import com.bluemoon.model.DongThongBaoPhi;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoThongBaoPhi;
import com.bluemoon.model.ThongBaoPhiHo;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.ThongBaoPhiService;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * Điều khiển màn hình Thông báo phí (US-015, UC015,
 * {@code thong-bao-phi.fxml}).
 */
public class ThongBaoPhiController {

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter GIO_CHOT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ThongBaoPhiService service;

    @FXML
    private ComboBox<YearMonth> cboThang;
    @FXML
    private Label lblTrangThaiThang;
    @FXML
    private TextField oTimKiem;
    @FXML
    private CheckBox oHienDaChuyenDi;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;
    @FXML
    private Label lblTieuDeBang;
    @FXML
    private Label lblTongBang;
    @FXML
    private Label lblBangTrong;
    @FXML
    private Button nutXemTruoc;
    @FXML
    private Button nutInHo;
    @FXML
    private Button nutInTatCa;
    @FXML
    private TableView<HoThongBaoPhi> bangHo;
    @FXML
    private TableColumn<HoThongBaoPhi, String> cotMaCanHo;
    @FXML
    private TableColumn<HoThongBaoPhi, String> cotChuHo;
    @FXML
    private TableColumn<HoThongBaoPhi, String> cotTrangThai;
    @FXML
    private TableColumn<HoThongBaoPhi, String> cotThangNay;
    @FXML
    private TableColumn<HoThongBaoPhi, String> cotNoTruoc;
    @FXML
    private TableColumn<HoThongBaoPhi, String> cotTongCanDong;

    /** Dùng các DAO JDBC mặc định. */
    public ThongBaoPhiController() {
        this(new ThongBaoPhiService(new HoGiaDinhDaoJdbc(),
                new DotThuDaoJdbc(), new ThongBaoPhiDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (kiểm thử).
     *
     * @param service nghiệp vụ thông báo phí
     */
    public ThongBaoPhiController(ThongBaoPhiService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());

        cboThang.setConverter(new StringConverter<>() {
            @Override
            public String toString(YearMonth thang) {
                return thang == null ? "" : "Tháng " + tenThang(thang);
            }

            @Override
            public YearMonth fromString(String s) {
                return null;
            }
        });
        cboThang.valueProperty().addListener((o, cu, moi) -> {
            anThongBao();
            napBangHo();
        });
        oTimKiem.textProperty().addListener((o, cu, moi) -> napBangHo());
        oHienDaChuyenDi.selectedProperty().addListener(
                (o, cu, moi) -> napBangHo());

        cauHinhBang();
        nutXemTruoc.disableProperty().bind(
                bangHo.getSelectionModel().selectedItemProperty().isNull());
        nutInHo.disableProperty().bind(
                bangHo.getSelectionModel().selectedItemProperty().isNull());
        bangHo.setOnMouseClicked(suKien -> {
            if (suKien.getClickCount() == 2
                    && bangHo.getSelectionModel().getSelectedItem() != null) {
                xemTruocHo();
            }
        });

        taiLai();
    }

    private void cauHinhBang() {
        cotMaCanHo.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().tenChuHo()));
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().dangO() ? "Đang ở" : "Đã chuyển đi"));
        NhanTrangThai.gan(cotTrangThai);
        cotThangNay.setCellValueFactory(d -> new SimpleStringProperty(
                soTien(d.getValue().tienThangNay())));
        cotNoTruoc.setCellValueFactory(d -> new SimpleStringProperty(
                soTien(d.getValue().tienNoTruoc())));
        cotTongCanDong.setCellValueFactory(d -> new SimpleStringProperty(
                soTien(d.getValue().tongCanDong())));
    }

    /** Nạp lại danh sách tháng đã chốt và bảng hộ. */
    @FXML
    public void taiLai() {
        anThongBao();
        YearMonth dangChon = cboThang.getValue();
        try {
            List<YearMonth> cacThang = service.danhSachThangDaChot();
            cboThang.setItems(FXCollections.observableArrayList(cacThang));
            if (cacThang.isEmpty()) {
                cboThang.setValue(null);
                nutInTatCa.setDisable(true);
                lblTrangThaiThang.setText("Chưa có tháng nào được chốt.");
                lblTieuDeBang.setText("DANH SÁCH HỘ");
                lblTongBang.setText("");
                lblBangTrong.setText("Chưa có tháng nào được chốt công nợ.");
                bangHo.getItems().clear();
                return;
            }
            nutInTatCa.setDisable(false);
            YearMonth chon = (dangChon != null && cacThang.contains(dangChon))
                    ? dangChon : cacThang.get(0);
            if (!chon.equals(cboThang.getValue())) {
                cboThang.setValue(chon);
            } else {
                napBangHo();
            }
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            bangHo.getItems().clear();
            nutInTatCa.setDisable(true);
            hienLoi(e.getMessage());
        }
    }

    /** Mở màn xem trước thông báo phí cho hộ đang chọn (giả định 27). */
    @FXML
    public void xemTruocHo() {
        anThongBao();
        Optional<ThongBaoPhiHo> tb = docThongBaoHoDangChon();
        if (tb.isEmpty()) {
            return;
        }
        moHopThoaiXemTruoc(tb.get());
    }

    /** In thông báo phí cho hộ đang chọn (AC-044, AC-045). */
    @FXML
    public void inHo() {
        anThongBao();
        Optional<ThongBaoPhiHo> tb = docThongBaoHoDangChon();
        if (tb.isEmpty()) {
            return;
        }
        inDanhSach(List.of(tb.get()));
    }

    /** In thông báo phí cho mọi hộ đang ở còn khoản cần đóng (giả định 35). */
    @FXML
    public void inTatCa() {
        anThongBao();
        YearMonth thang = cboThang.getValue();
        try {
            List<ThongBaoPhiHo> ds = service.taoThongBaoTatCa(thang);
            inDanhSach(ds);
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
        }
    }

    private Optional<ThongBaoPhiHo> docThongBaoHoDangChon() {
        YearMonth thang = cboThang.getValue();
        HoThongBaoPhi chon = bangHo.getSelectionModel().getSelectedItem();
        if (chon == null) {
            hienLoi("Vui lòng chọn một hộ trong danh sách.");
            return Optional.empty();
        }
        try {
            return Optional.of(service.taoThongBaoChoHo(thang, chon.hoId()));
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
            return Optional.empty();
        }
    }

    private void napBangHo() {
        YearMonth thang = cboThang.getValue();
        if (thang == null) {
            bangHo.getItems().clear();
            return;
        }
        String ten = tenThang(thang);
        lblTieuDeBang.setText("CÔNG NỢ THÁNG " + ten);
        try {
            Optional<DotThu> dot = service.xemDotThu(thang);
            lblTrangThaiThang.setText(dot.map(d -> "Chốt lúc "
                    + d.ngayChot().format(GIO_CHOT) + ".").orElse(""));
            List<HoThongBaoPhi> ds = service.danhSachHo(thang,
                    oTimKiem.getText(), oHienDaChuyenDi.isSelected());
            bangHo.getItems().setAll(ds);
            long soHoConNo = ds.stream()
                    .filter(h -> h.tongCanDong().signum() > 0).count();
            BigDecimal tong = BigDecimal.ZERO;
            for (HoThongBaoPhi h : ds) {
                tong = tong.add(h.tongCanDong());
            }
            lblTongBang.setText(ds.size() + " hộ (" + soHoConNo
                    + " hộ còn khoản cần đóng), tổng " + soTien(tong) + ".");
            lblBangTrong.setText("Không có hộ nào khớp điều kiện.");
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            bangHo.getItems().clear();
            lblTongBang.setText("");
            hienLoi(e.getMessage());
        }
    }

    private void moHopThoaiXemTruoc(ThongBaoPhiHo tb) {
        Dialog<Void> hopThoai = new Dialog<>();
        hopThoai.setTitle("Xem trước thông báo phí – Hộ " + tb.maCanHo());
        ButtonType loaiIn = new ButtonType(
                "In thông báo", ButtonBar.ButtonData.OK_DONE);
        hopThoai.getDialogPane().getButtonTypes().addAll(loaiIn,
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));

        VBox trang = taoTrangThongBao(tb, 560, false);
        trang.setPadding(new Insets(24));
        trang.setStyle("-fx-background-color: white; "
                + "-fx-border-color: #CBD5E1; -fx-border-radius: 8; "
                + "-fx-background-radius: 8;");

        ScrollPane cuon = new ScrollPane(trang);
        cuon.setFitToWidth(true);
        cuon.setPrefSize(620, 520);
        cuon.getStyleClass().add("cuon-form");

        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(cuon);
        hopThoai.getDialogPane().lookupButton(loaiIn).getStyleClass()
                .add("nut-chinh");
        hopThoai.setResultConverter(nut -> {
            if (nut == loaiIn) {
                inDanhSach(List.of(tb));
            }
            return null;
        });
        hopThoai.showAndWait();
    }

    private void inDanhSach(List<ThongBaoPhiHo> danhSach) {
        PrinterJob congViec = PrinterJob.createPrinterJob();
        if (congViec == null) {
            hienLoi("Không tìm thấy máy in khả dụng.");
            return;
        }
        Printer mayIn = congViec.getPrinter();
        congViec.getJobSettings().setPageLayout(mayIn.createPageLayout(
                Paper.A4, PageOrientation.PORTRAIT,
                Printer.MarginType.DEFAULT));
        Window cuaSo = bangHo.getScene() == null
                ? null : bangHo.getScene().getWindow();
        if (!congViec.showPrintDialog(cuaSo)) {
            congViec.cancelJob();
            return;
        }
        PageLayout khoGiay = congViec.getJobSettings().getPageLayout();
        double rong = khoGiay.getPrintableWidth();
        for (ThongBaoPhiHo tb : danhSach) {
            VBox trang = taoTrangThongBao(tb, rong, true);
            if (!congViec.printPage(khoGiay, trang)) {
                congViec.cancelJob();
                hienLoi("Không thể in thông báo phí.");
                return;
            }
        }
        congViec.endJob();
        hienThanhCong("Đã gửi " + danhSach.size()
                + " trang thông báo phí tới máy in.");
    }

    /**
     * Dựng một trang thông báo phí (giả định 35, ui.md: chữ trang in giữ 14
     * px).
     */
    static VBox taoTrangThongBao(ThongBaoPhiHo tb, double rong,
            boolean deIn) {
        String thangStr = tenThang(tb.thang());
        Label donVi = nhan("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON",
                "-fx-font-size: 14px; -fx-font-weight: bold;");
        Label tieuDe = nhan("THÔNG BÁO THU PHÍ THÁNG " + thangStr,
                "-fx-font-size: 18px; -fx-font-weight: bold;");

        String dongHo = "Căn hộ: " + tb.maCanHo()
                + "   |   Chủ hộ: " + tb.tenChuHo()
                + (tb.dangO() ? "" : " (Đã chuyển đi)");
        Label thongTinHo = nhan(dongHo, "-fx-font-size: 14px;");
        Label ngayLap = nhan("Ngày lập: " + Ngay.dinhDang(LocalDate.now()),
                "-fx-font-size: 14px;");

        VBox trang = new VBox(10, donVi, tieuDe, thongTinHo, ngayLap,
                new Separator());
        trang.setPrefWidth(rong);
        trang.setPadding(Insets.EMPTY);

        if (!tb.cacKhoanThangNay().isEmpty()) {
            trang.getChildren().addAll(
                    nhan("CÁC KHOẢN PHÍ THÁNG " + thangStr,
                            "-fx-font-size: 14px; -fx-font-weight: bold;"),
                    taoBangKhoan(tb.cacKhoanThangNay(), false, rong),
                    hangTong("Cộng tháng " + thangStr + ":",
                            soTien(tb.tongThangNay()), false));
        }

        if (!tb.cacKhoanNoTruoc().isEmpty()) {
            trang.getChildren().addAll(
                    nhan("CÁC KHOẢN THÁNG TRƯỚC CHƯA ĐÓNG",
                            "-fx-font-size: 14px; -fx-font-weight: bold;"),
                    taoBangKhoan(tb.cacKhoanNoTruoc(), true, rong),
                    hangTong("Cộng nợ tháng trước:",
                            soTien(tb.tongNoTruoc()), false));
        }

        trang.getChildren().addAll(
                new Separator(),
                hangTong("TỔNG CỘNG CẦN ĐÓNG:",
                        soTien(tb.tongCanDong()), true),
                nhan("Quý cư dân vui lòng nộp đủ trước ngày "
                        + Ngay.dinhDang(tb.thang().atEndOfMonth())
                        + ". Xin cảm ơn!",
                        "-fx-font-size: 14px;"));

        if (deIn) {
            new Scene(trang);
            trang.applyCss();
            trang.layout();
        }
        return trang;
    }

    private static GridPane taoBangKhoan(List<DongThongBaoPhi> ds,
            boolean kemThang, double rong) {
        GridPane luoi = new GridPane();
        luoi.setHgap(8);
        luoi.setVgap(4);
        luoi.setPrefWidth(rong);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(34);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(28);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(18);
        ColumnConstraints c4 = new ColumnConstraints();
        c4.setPercentWidth(20);
        luoi.getColumnConstraints().addAll(c1, c2, c3, c4);

        luoi.add(oBang("Khoản thu", true, false), 0, 0);
        luoi.add(oBang("Chi tiết tính", true, false), 1, 0);
        luoi.add(oBang("Hạn nộp", true, false), 2, 0);
        luoi.add(oBang("Số tiền", true, true), 3, 0);

        for (int i = 0; i < ds.size(); i++) {
            DongThongBaoPhi d = ds.get(i);
            String ten = kemThang
                    ? d.tenKhoanPhi() + " (" + tenThang(d.thangDot()) + ")"
                    : d.tenKhoanPhi();
            String chiTiet = DienTich.dinhDang(d.dienTich())
                    + " × " + soTien(d.donGia());
            luoi.add(oBang(ten, false, false), 0, i + 1);
            luoi.add(oBang(chiTiet, false, false), 1, i + 1);
            luoi.add(oBang(Ngay.dinhDang(d.hanNop()), false, false), 2, i + 1);
            luoi.add(oBang(soTien(d.soTien()), false, true), 3, i + 1);
        }
        return luoi;
    }

    private static HBox hangTong(String nhanText, String giaTri, boolean dam) {
        Label benTrai = nhan(nhanText, "-fx-font-size: "
                + (dam ? "16px; -fx-font-weight: bold;" : "14px;"));
        Label benPhai = nhan(giaTri, "-fx-font-size: "
                + (dam ? "16px" : "14px") + "; -fx-font-weight: bold;");
        HBox dong = new HBox(12, benTrai, benPhai);
        HBox.setHgrow(benTrai, Priority.ALWAYS);
        benTrai.setMaxWidth(Double.MAX_VALUE);
        dong.setAlignment(Pos.CENTER_RIGHT);
        return dong;
    }

    private static Label oBang(String chu, boolean dau, boolean canPhai) {
        Label o = nhan(chu, "-fx-font-size: 14px;"
                + (dau ? " -fx-font-weight: bold;" : ""));
        o.setMaxWidth(Double.MAX_VALUE);
        if (canPhai) {
            o.setAlignment(Pos.CENTER_RIGHT);
        }
        return o;
    }

    private static Label nhan(String chu, String kieu) {
        Label l = new Label(chu);
        l.setWrapText(true);
        l.setStyle(kieu);
        return l;
    }

    private static String tenThang(YearMonth thang) {
        return thang.format(ChotCongNoService.DINH_DANG_THANG);
    }

    private static String soTien(BigDecimal giaTri) {
        return String.format(VI_VN, "%,.0f đ", giaTri);
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
    }

    private void hienLoi(String cau) {
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(cau);
        thongBaoLoi.setVisible(true);
    }

    private void hienThanhCong(String cau) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(cau);
        thongBaoThanhCong.setVisible(true);
    }
}
