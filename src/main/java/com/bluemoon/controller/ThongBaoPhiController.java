package com.bluemoon.controller;

import com.bluemoon.config.ThongTinThuPhi;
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
import com.bluemoon.util.ChiaTrang;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.InAn;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.beans.binding.Bindings;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * Điều khiển màn hình Thông báo phí (US-015, UC015,
 * {@code thong-bao-phi.fxml}).
 */
public class ThongBaoPhiController {

    /** Bảng hẹp hơn mức này thì bớt cột trạng thái. */
    private static final double BANG_HEP = 900;
    private static final DateTimeFormatter GIO_CHOT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    /** Khoảng cách giữa các dòng của trang thông báo. */
    private static final double KHOANG_DONG = 4;
    /** Khoảng cách giữa các dòng ở phần đầu và phần tổng. */
    private static final double KHOANG_KHOI = 6;
    private static final double KHOANG_COT = 8;
    /** Lề giấy A4, tính bằng điểm (0,5 inch) như biên lai. */
    private static final double LE_A4 = 36;
    /** Phần chừa thêm dưới đáy vùng in để không dòng nào sát mép. */
    private static final double DU_PHONG = 4;
    /** Đủ để "Phí dịch vụ (11/2026)" và hạn kèm "Quá hạn" nằm một dòng. */
    private static final double[] TY_LE_COT = {0.285, 0.255, 0.28, 0.18};
    private static final String[] DAU_BANG =
        {"Khoản thu", "Chi tiết tính", "Hạn nộp", "Số tiền"};

    private final ThongBaoPhiService service;

    @FXML
    private ComboBox<YearMonth> cboThang;
    @FXML
    private Label lblTrangThaiThang;
    @FXML
    private TextField oTimKiem;
    @FXML
    private Label nhanSoDong;
    @FXML
    private CheckBox oHienDaChuyenDi;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;
    @FXML
    private Label lblTongBang;
    @FXML
    private Label lblBangTrong;
    @FXML
    private Button nutXemTruoc;
    @FXML private KhungNut khungXemTruoc;
    @FXML
    private Button nutInHo;
    @FXML private KhungNut khungInHo;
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
        nutInHo.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !coKhoan(bangHo.getSelectionModel().getSelectedItem()),
                bangHo.getSelectionModel().selectedItemProperty()));
        GiaoDienChung.khiNhapDupDong(bangHo, this::xemTruocHo);
        khungXemTruoc.nhacTheo(bangHo, ThongBaoPhiController::nhacChon);
        khungInHo.nhacTheo(bangHo, ThongBaoPhiController::nhacChon);
        // Bảng hẹp: chỉ ghi "Đã chuyển đi" dưới tên hộ đã chuyển đi.
        bangHo.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            if (rong != cotTrangThai.isVisible()) {
                cotTrangThai.setVisible(rong);
                bangHo.refresh();
            }
        });

        taiLai();
    }

    /** Vì sao nút Xem trước, In hộ này đang tắt. */
    static String nhacChon(HoThongBaoPhi ho) {
        return ho == null ? "Chọn một hộ trong bảng để tiếp tục."
                : "Hộ " + ho.maCanHo() + " không còn khoản phải nộp.";
    }

    /** Hộ còn khoản cần đóng thì mới có thông báo để in. */
    private static boolean coKhoan(HoThongBaoPhi ho) {
        return ho != null
                && ho.soKhoanThangNay() + ho.soKhoanNoTruoc() > 0;
    }

    private void cauHinhBang() {
        cotMaCanHo.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().tenChuHo()));
        CotBang.haiDong(cotChuHo, ho -> cotTrangThai.isVisible()
                || ho.dangO() ? null : "Đã chuyển đi");
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().dangO() ? "Đang ở" : "Đã chuyển đi"));
        NhanTrangThai.gan(cotTrangThai);
        cotThangNay.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tienThangNay())));
        cotNoTruoc.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tienNoTruoc())));
        cotTongCanDong.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tongCanDong())));
    }

    /** Nạp lại danh sách tháng đã chốt và bảng hộ. */
    @FXML
    public void taiLai() {
        anThongBao();
        YearMonth dangChon = cboThang.getValue();
        try {
            List<YearMonth> cacThang = service.danhSachThangDaChot();
            cboThang.setItems(FXCollections.observableArrayList(cacThang));
            CotBang.daTai(bangHo);
            if (cacThang.isEmpty()) {
                cboThang.setValue(null);
                nutInTatCa.setDisable(true);
                lblTrangThaiThang.setText("Chưa có tháng nào được chốt.");
                lblTongBang.setText("–");
                lblBangTrong.setText("Chưa có tháng nào được chốt. Mở màn "
                        + "“Chốt công nợ” để chốt trước.");
                bangHo.getItems().clear();
                nhanSoDong.setText("");
                return;
            }
            YearMonth chon = (dangChon != null && cacThang.contains(dangChon))
                    ? dangChon : cacThang.get(0);
            if (!chon.equals(cboThang.getValue())) {
                cboThang.setValue(chon);
            } else {
                napBangHo();
            }
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            bangHo.getItems().clear();
            CotBang.chuaTaiDuoc(bangHo);
            nhanSoDong.setText("");
            lblTongBang.setText("–");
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
            hienLoi("Vui lòng chọn một hộ trong bảng.");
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
            nhanSoDong.setText("");
            return;
        }
        try {
            Optional<DotThu> dot = service.xemDotThu(thang);
            lblTrangThaiThang.setText(dot.map(d -> "Chốt lúc "
                    + d.ngayChot().format(GIO_CHOT)).orElse(""));
            List<HoThongBaoPhi> ds = service.danhSachHo(thang,
                    oTimKiem.getText(), oHienDaChuyenDi.isSelected());
            CotBang.daTai(bangHo);
            CotBang.napGiuCho(bangHo, ds, HoThongBaoPhi::hoId);
            List<HoThongBaoPhi> moiHo = oTimKiem.getText().isBlank() ? ds
                    : service.danhSachHo(thang, "",
                            oHienDaChuyenDi.isSelected());
            nhanSoDong.setText(GiaoDienChung.soDong(ds.size(),
                    moiHo.size(), "hộ"));
            // In mọi hộ đang ở còn khoản cần đóng, không theo ô tìm.
            nutInTatCa.setDisable(moiHo.stream().noneMatch(
                    h -> h.dangO() && coKhoan(h)));
            BigDecimal tong = BigDecimal.ZERO;
            for (HoThongBaoPhi h : ds) {
                tong = tong.add(h.tongCanDong());
            }
            lblTongBang.setText(SoTien.dinhDangDong(tong));
            lblBangTrong.setText(GiaoDienChung.cauBangTrong(
                    oTimKiem.getText(), "Tháng này không có hộ nào.", "hộ"));
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            bangHo.getItems().clear();
            CotBang.chuaTaiDuoc(bangHo);
            nhanSoDong.setText("");
            lblTongBang.setText("–");
            nutInTatCa.setDisable(true);
            hienLoi(e.getMessage());
        }
    }

    private void moHopThoaiXemTruoc(ThongBaoPhiHo tb) {
        Dialog<Void> hopThoai = new Dialog<>();
        hopThoai.setTitle("Xem trước thông báo phí – Hộ " + tb.maCanHo());
        ButtonType loaiIn = new ButtonType(
                "In", ButtonBar.ButtonData.OK_DONE);
        hopThoai.getDialogPane().getButtonTypes().addAll(loaiIn,
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));

        VBox trang = taoTrangThongBao(tb, 560);
        trang.setPadding(new Insets(24));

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
            hienLoi("Không tìm thấy máy in. Vui lòng bật máy in hoặc cài máy "
                    + "in PDF trong Windows rồi thử lại.");
            return;
        }
        Printer mayIn = congViec.getPrinter();
        congViec.getJobSettings().setPageLayout(mayIn.createPageLayout(
                Paper.A4, PageOrientation.PORTRAIT,
                LE_A4, LE_A4, LE_A4, LE_A4));
        Window cuaSo = bangHo.getScene() == null
                ? null : bangHo.getScene().getWindow();
        if (!congViec.showPrintDialog(cuaSo)) {
            congViec.cancelJob();
            return;
        }
        PageLayout khoGiay = congViec.getJobSettings().getPageLayout();
        List<VBox> cacTrang = new ArrayList<>();
        for (ThongBaoPhiHo tb : danhSach) {
            cacTrang.addAll(taoCacTrangIn(tb, khoGiay.getPrintableWidth(),
                    khoGiay.getPrintableHeight()));
        }
        if (!InAn.gui(congViec, khoGiay, cacTrang)) {
            hienLoi(InAn.CHUA_IN_DUOC);
            return;
        }
        hienThanhCong("Đã gửi " + cacTrang.size() + " trang thông báo phí của "
                + danhSach.size() + " hộ tới máy in.");
    }

    /**
     * Dựng cả thông báo phí của hộ trên một trang dài cho màn xem trước
     * (giả định 35, ui.md: chữ trang in giữ 14 px).
     */
    static VBox taoTrangThongBao(ThongBaoPhiHo tb, double rong) {
        VBox trang = new VBox(KHOANG_DONG, taoPhanDau(tb, true));
        for (DongIn d : taoCacDongThan(tb, rong)) {
            trang.getChildren().add(d.nut());
        }
        trang.getChildren().add(taoPhanTong(tb));
        trang.setPrefWidth(rong);
        trang.setPadding(Insets.EMPTY);
        return trang;
    }

    /**
     * Dựng các trang in thông báo phí của một hộ. Mỗi trang lặp lại phần
     * đầu và có "Trang i/n" của hộ; các dòng khoản phí chia theo chiều cao
     * vùng in; phần tổng cần đóng chỉ ở trang cuối và không bị cắt.
     *
     * @param tb thông báo phí của hộ
     * @param rong chiều rộng vùng in
     * @param cao chiều cao vùng in
     * @return các trang theo thứ tự, ít nhất một trang
     */
    static List<VBox> taoCacTrangIn(ThongBaoPhiHo tb, double rong,
            double cao) {
        List<DongIn> cacDong = taoCacDongThan(tb, rong);
        VBox phanTong = taoPhanTong(tb);
        VBox doThu = new VBox(KHOANG_DONG, taoPhanDau(tb, true),
                hangKhoan(DAU_BANG, true, rong), chanTrang(1, 1));
        for (DongIn d : cacDong) {
            doThu.getChildren().add(d.nut());
        }
        doThu.getChildren().add(phanTong);
        doThu.setPrefWidth(rong);
        doThu.setMaxWidth(rong);
        new Scene(doThu);
        doThu.applyCss();
        // Scene chưa hiện không tự đặt cỡ gốc: đặt cỡ trước khi dàn, nếu
        // không các nhãn bị dàn ở chiều rộng 0 và co thành "...".
        doThu.resize(rong, doThu.prefHeight(rong));
        doThu.layout();

        double caoKhuDong = cao - DU_PHONG;
        for (int i = 0; i < 3; i++) {
            caoKhuDong -= ((Region) doThu.getChildren().get(i)).getHeight()
                    + KHOANG_DONG;
        }
        double caoTong = phanTong.getHeight() + KHOANG_DONG;
        List<ChiaTrang.Trang<DongIn>> cacTrang = ChiaTrang.chiaCoTong(
                cacDong, d -> d.nut().getHeight() + KHOANG_DONG,
                caoKhuDong, Math.min(caoTong, caoKhuDong));
        doThu.getChildren().clear();

        List<VBox> ketQua = new ArrayList<>();
        for (int i = 0; i < cacTrang.size(); i++) {
            ChiaTrang.Trang<DongIn> t = cacTrang.get(i);
            VBox trang = new VBox(KHOANG_DONG,
                    taoPhanDau(tb, i == 0));
            if (!t.dong().isEmpty() && t.dong().get(0).laKhoan()) {
                trang.getChildren().add(hangKhoan(DAU_BANG, true, rong));
            }
            for (DongIn d : t.dong()) {
                trang.getChildren().add(d.nut());
            }
            if (t.coTong()) {
                trang.getChildren().add(phanTong);
            }
            Region dem = new Region();
            VBox.setVgrow(dem, Priority.ALWAYS);
            trang.getChildren().addAll(dem,
                    chanTrang(i + 1, cacTrang.size()));
            trang.setPrefSize(rong, cao);
            trang.setMaxSize(rong, cao);
            trang.setPadding(Insets.EMPTY);
            trang.setStyle("-fx-background-color: white;");
            new Scene(trang);
            trang.applyCss();
            trang.resize(rong, cao);
            trang.layout();
            ketQua.add(trang);
        }
        return ketQua;
    }

    /** Một dòng phần thân thông báo; {@code laKhoan} nếu là dòng khoản phí. */
    private record DongIn(Region nut, boolean laKhoan) {
    }

    /**
     * Phần đầu của một trang. Số phải đóng ghi ngay đầu trang 1 để in nhiều
     * trang vẫn thấy; các trang sau thì không lặp lại.
     */
    private static VBox taoPhanDau(ThongBaoPhiHo tb, boolean trangDau) {
        String thangStr = tenThang(tb.thang());
        Label donVi = nhan("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON",
                "-fx-font-size: 14px; -fx-font-weight: bold;");
        Label tieuDe = nhan("THÔNG BÁO THU PHÍ THÁNG " + thangStr,
                "-fx-font-size: 18px; -fx-font-weight: bold;");
        String dongHo = "Căn hộ: " + tb.maCanHo()
                + "   |   Chủ hộ: " + tb.tenChuHo()
                + (tb.dangO() ? "" : " (Đã chuyển đi)");
        Label thongTinHo = nhan(dongHo, "-fx-font-size: 14px;");
        HBox.setHgrow(thongTinHo, Priority.ALWAYS);
        Label ngayLap = nhan("Ngày lập: " + Ngay.dinhDang(LocalDate.now()),
                "-fx-font-size: 14px;");
        ngayLap.setMinWidth(Region.USE_PREF_SIZE);
        VBox phanDau = new VBox(KHOANG_KHOI, donVi, tieuDe,
                new HBox(12, thongTinHo, ngayLap));
        if (trangDau) {
            phanDau.getChildren().add(hangTong("TỔNG PHẢI NỘP:",
                    SoTien.dinhDangDong(tb.tongCanDong()), true));
        }
        phanDau.getChildren().add(new Separator());
        return phanDau;
    }

    private static List<DongIn> taoCacDongThan(ThongBaoPhiHo tb,
            double rong) {
        String thangStr = tenThang(tb.thang());
        List<DongIn> ds = new ArrayList<>();
        if (!tb.cacKhoanThangNay().isEmpty()) {
            themMuc(ds, "CÁC KHOẢN THU THÁNG " + thangStr,
                    tb.cacKhoanThangNay(), false, rong);
            ds.add(new DongIn(hangTong("Cộng tháng " + thangStr + ":",
                    SoTien.dinhDangDong(tb.tongThangNay()), false), false));
        }
        if (!tb.cacKhoanNoTruoc().isEmpty()) {
            themMuc(ds, "CÁC KHOẢN THÁNG TRƯỚC CHƯA NỘP",
                    tb.cacKhoanNoTruoc(), true, rong);
            ds.add(new DongIn(hangTong("Cộng nợ các tháng trước:",
                    SoTien.dinhDangDong(tb.tongNoTruoc()), false), false));
        }
        return ds;
    }

    private static void themMuc(List<DongIn> ds, String tieuDe,
            List<DongThongBaoPhi> cacKhoan, boolean kemThang, double rong) {
        VBox dauMuc = new VBox(KHOANG_DONG, nhan(tieuDe,
                "-fx-font-size: 14px; -fx-font-weight: bold;"),
                hangKhoan(DAU_BANG, true, rong));
        dauMuc.setPadding(new Insets(6, 0, 0, 0));
        ds.add(new DongIn(dauMuc, false));
        for (DongThongBaoPhi d : cacKhoan) {
            String ten = kemThang
                    ? d.tenKhoanPhi() + " (" + tenThang(d.thangDot()) + ")"
                    : d.tenKhoanPhi();
            String[] o = {ten, chiTietTinh(d),
                Ngay.hanNop(d.hanNop(), LocalDate.now()).replace('\n', ' '),
                SoTien.dinhDangDong(d.soTien())};
            ds.add(new DongIn(hangKhoan(o, false, rong), true));
        }
    }

    /**
     * Chữ ở cột "Chi tiết tính" của thông báo: số xe hoặc diện tích nhân
     * đơn giá. Tiền thu hộ lấy theo hóa đơn của nhà cung cấp, không có
     * đơn giá. Khoản đã sửa tiền ghi thêm số gốc, vì số tiền không còn bằng
     * phép nhân; lý do sửa không in cho cư dân.
     *
     * @param d khoản trong thông báo
     * @return chữ in ở cột chi tiết
     */
    static String chiTietTinh(DongThongBaoPhi d) {
        String cach = switch (d.cachTinh()) {
            case THU_HO -> "Theo hóa đơn của nhà cung cấp";
            case THEO_XE_MAY, THEO_O_TO -> d.soLuong() + " xe × "
                    + SoTien.dinhDangDong(d.donGia());
            default -> DienTich.dinhDang(d.dienTich()) + " × "
                    + SoTien.dinhDangDong(d.donGia());
        };
        return d.daDieuChinh() ? cach + "\nĐã điều chỉnh, số gốc "
                + SoTien.dinhDangDong(d.soTienGoc()) : cach;
    }

    /**
     * Câu nhắc hạn nộp cuối thông báo; khoản đã quá hạn tính tới ngày in thì
     * không nhắc một ngày đã qua.
     *
     * @param cacKhoan các khoản trong thông báo
     * @param ngayIn ngày in
     * @return câu nhắc
     */
    static String cauHanNop(List<DongThongBaoPhi> cacKhoan,
            LocalDate ngayIn) {
        LocalDate han = cacKhoan.stream().map(DongThongBaoPhi::hanNop)
                .max(LocalDate::compareTo).orElse(ngayIn);
        if (han.isBefore(ngayIn)) {
            return "Các khoản trên đã quá hạn, kính đề nghị quý cư dân nộp "
                    + "ngay. Trân trọng cảm ơn!";
        }
        boolean coQuaHan = cacKhoan.stream()
                .anyMatch(d -> d.hanNop().isBefore(ngayIn));
        return "Kính đề nghị quý cư dân nộp đủ trước hoặc trong ngày "
                + Ngay.dinhDang(han) + "."
                + (coQuaHan ? " Các khoản ghi “Quá hạn” kính "
                        + "đề nghị nộp ngay." : "")
                + " Trân trọng cảm ơn!";
    }

    private static VBox taoPhanTong(ThongBaoPhiHo tb) {
        List<DongThongBaoPhi> cacKhoan =
                new ArrayList<>(tb.cacKhoanNoTruoc());
        cacKhoan.addAll(tb.cacKhoanThangNay());
        VBox phanTong = new VBox(KHOANG_KHOI, new Separator(),
                hangTong("TỔNG CỘNG PHẢI NỘP:",
                        SoTien.dinhDangDong(tb.tongCanDong()), true),
                nhan(cauHanNop(cacKhoan, LocalDate.now()),
                        "-fx-font-size: 14px;"));
        for (String dong : ThongTinThuPhi.cacDong(ThongTinThuPhi.TEP)) {
            phanTong.getChildren().add(nhan(dong, "-fx-font-size: 14px;"));
        }
        phanTong.setPadding(new Insets(6, 0, 0, 0));
        return phanTong;
    }

    private static Label chanTrang(int soTrang, int tongTrang) {
        Label chan = nhan("Trang " + soTrang + "/" + tongTrang,
                "-fx-font-size: 14px;");
        chan.setMaxWidth(Double.MAX_VALUE);
        chan.setAlignment(Pos.CENTER_RIGHT);
        return chan;
    }

    /** Một hàng bảng khoản phí: bốn cột theo tỷ lệ chiều rộng trang. */
    private static GridPane hangKhoan(String[] o, boolean dau, double rong) {
        GridPane hang = new GridPane();
        hang.setHgap(KHOANG_COT);
        hang.setPrefWidth(rong);
        for (int c = 0; c < TY_LE_COT.length; c++) {
            ColumnConstraints cot = new ColumnConstraints();
            cot.setPercentWidth(TY_LE_COT[c] * 100);
            hang.getColumnConstraints().add(cot);
            Label l = nhan(o[c], "-fx-font-size: 14px;"
                    + (dau ? " -fx-font-weight: bold;" : ""));
            if (c == TY_LE_COT.length - 1) {
                l.setAlignment(Pos.CENTER_RIGHT);
                l.setPadding(new Insets(0, 4, 0, 0));
            }
            GridPane.setValignment(l, VPos.TOP);
            hang.add(l, c, 0);
        }
        return hang;
    }

    private static HBox hangTong(String nhanText, String giaTri, boolean dam) {
        Label benTrai = nhan(nhanText, "-fx-font-size: "
                + (dam ? "16px; -fx-font-weight: bold;" : "14px;"));
        Label benPhai = nhan(giaTri, "-fx-font-size: "
                + (dam ? "16px" : "14px") + "; -fx-font-weight: bold;");
        benPhai.setMinWidth(Region.USE_PREF_SIZE);
        HBox dong = new HBox(12, benTrai, benPhai);
        HBox.setHgrow(benTrai, Priority.ALWAYS);
        benTrai.setMaxWidth(Double.MAX_VALUE);
        dong.setAlignment(Pos.CENTER_RIGHT);
        dong.setPadding(new Insets(0, 4, 0, 0));
        return dong;
    }

    private static Label nhan(String chu, String kieu) {
        Label l = new Label(chu);
        l.setWrapText(true);
        l.setStyle(kieu);
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }

    private static String tenThang(YearMonth thang) {
        return thang.format(ChotCongNoService.DINH_DANG_THANG);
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
