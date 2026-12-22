package com.bluemoon.controller;

import com.bluemoon.dao.BienLaiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhieuThuDaoJdbc;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.DongBienLai;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.util.ChiaTrang;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.TimKiem;
import com.bluemoon.util.SoTienBangChu;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** Màn hình Phiếu thu: xem, in biên lai (US-013), hủy phiếu (US-014). */
public class BienLaiController {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    /** Khoảng cách giữa các dòng của biên lai. */
    private static final double KHOANG_DONG = 2;
    /** Chừa thêm dưới đáy vùng in để không dòng nào sát mép. */
    private static final double DU_PHONG = 4;
    private final BienLaiService bienLai = new BienLaiService(
            new BienLaiDaoJdbc());

    private final PhieuThuService phieuThu = new PhieuThuService(
            new PhieuThuDaoJdbc());

    private final ObservableList<BienLai> cacPhieu =
            FXCollections.observableArrayList();

    private static final String LOI_IN =
            "Không in được biên lai. Hãy kiểm tra máy in đang bật, còn giấy "
                    + "rồi bấm in lại.";
    private static final String CHUA_CO_PHIEU = "Chưa có phiếu thu nào. "
            + "Phiếu lập ở màn Thu phí sẽ hiện ở đây.";

    @FXML private TextField oTim;
    @FXML private Label moTaBang;
    @FXML private TableColumn<BienLai, String> cotNguoiThu;
    @FXML private TableView<BienLai> bangPhieu;
    @FXML private TableColumn<BienLai, String> cotSo;
    @FXML private TableColumn<BienLai, String> cotHo;
    @FXML private TableColumn<BienLai, String> cotNgay;
    @FXML private TableColumn<BienLai, String> cotTong;
    @FXML private TableColumn<BienLai, String> cotSoLanIn;
    @FXML private TableColumn<BienLai, String> cotTrangThai;
    @FXML private Button nutIn;
    @FXML private Button nutHuy;
    @FXML private Label ghiChuPhieu;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
        cotSo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().soBienLai()));
        cotHo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().maCanHo()));
        cotNgay.setCellValueFactory(c -> new SimpleStringProperty(
                NGAY_GIO.format(c.getValue().thoiDiem())));
        cotTong.setCellValueFactory(c -> new SimpleStringProperty(
                tien(c.getValue().tongTien())));
        cotSoLanIn.setCellValueFactory(c -> new SimpleStringProperty(
                Integer.toString(c.getValue().soLanIn())));
        cotTrangThai.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().daHuy() ? "Đã hủy" : "Còn hiệu lực"));
        bangPhieu.getSelectionModel().selectedItemProperty()
                .addListener((obs, cu, moi) -> chonPhieu(moi));
        NhanTrangThai.gan(cotTrangThai);
        cotNguoiThu.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().nguoiThu()));
        FilteredList<BienLai> daLoc = new FilteredList<>(cacPhieu);
        SortedList<BienLai> daXep = new SortedList<>(daLoc);
        daXep.comparatorProperty().bind(bangPhieu.comparatorProperty());
        bangPhieu.setItems(daXep);
        chonPhieu(null);
        Label trong = new Label(CHUA_CO_PHIEU);
        bangPhieu.setPlaceholder(trong);
        GiaoDienChung.ganSoDong(moTaBang, bangPhieu, "phiếu");
        oTim.textProperty().addListener((obs, cu, moi) -> {
            daLoc.setPredicate(phieu -> khop(phieu, moi));
            trong.setText(GiaoDienChung.cauBangTrong(moi,
                    CHUA_CO_PHIEU, "phiếu"));
        });
        taiLai();
    }

    @FXML
    private void taiLai() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        try {
            BienLai chon = bangPhieu.getSelectionModel().getSelectedItem();
            cacPhieu.setAll(bienLai.danhSachMoiNhat());
            bangPhieu.getSelectionModel().clearSelection();
            if (chon != null) {
                CotBang.chonDong(bangPhieu, p -> p.id() == chon.id());
            }
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            hienLoi(e.getMessage());
        }
    }

    /** Số biên lai hoặc mã căn hộ chứa từ khóa; rỗng thì hiện tất cả. */
    static boolean khop(BienLai phieu, String tuKhoa) {
        return TimKiem.khop(phieu.soBienLai(), tuKhoa)
                || TimKiem.khop(phieu.maCanHo(), tuKhoa);
    }

    /**
     * Bật nút theo phiếu đang chọn; dưới bảng ghi ai đã hủy, hoặc vì sao
     * không hủy được.
     */
    private void chonPhieu(BienLai phieu) {
        nutIn.setDisable(phieu == null || phieu.tongTien().signum() <= 0);
        String ghiChu = "Chọn một phiếu trong danh sách để xem, in biên lai "
                + "hoặc hủy.";
        boolean huyDuoc = false;
        if (phieu != null && phieu.daHuy()) {
            ghiChu = "Phiếu " + phieu.soBienLai() + " đã hủy. "
                    + moTaHuy(phieu);
        } else if (phieu != null) {
            Optional<String> lyDo = bienLai.lyDoKhongHuy(phieu);
            huyDuoc = lyDo.isEmpty();
            ghiChu = "Đang chọn phiếu " + phieu.soBienLai() + ". "
                    + (nutIn.isDisabled()
                            ? "Phiếu không thu tiền nên không có biên lai. "
                            : "")
                    + lyDo.map(s -> "Không hủy được: " + s).orElse("");
        }
        nutHuy.setDisable(!huyDuoc);
        ghiChuPhieu.setText(ghiChu);
    }

    private static String moTaHuy(BienLai phieu) {
        return "Người hủy: " + phieu.nguoiHuy() + ", lúc "
                + NGAY_GIO.format(phieu.thoiDiemHuy()) + ". Lý do: "
                + phieu.lyDoHuy();
    }

    /** Hỏi lý do, hỏi xác nhận rồi hủy phiếu đang chọn (US-014). */
    @FXML
    private void huyPhieu() {
        BienLai chon = bangPhieu.getSelectionModel().getSelectedItem();
        if (chon == null || chon.daHuy()) {
            return;
        }
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        Optional<String> lyDo = hoiLyDo(chon);
        if (lyDo.isEmpty() || !HopThoai.xacNhan(
                "Hủy phiếu " + chon.soBienLai() + "?",
                "Phiếu của hộ " + chon.maCanHo() + ", số tiền "
                + tien(chon.tongTien()) + ". Các khoản phí trong phiếu trở "
                + "lại chưa đóng, tiền đóng góp trong phiếu không còn được "
                + "tính. Phiếu vẫn được lưu và không khôi phục lại được.",
                "Hủy phiếu", "Không hủy")) {
            return;
        }
        try {
            String so = phieuThu.huyPhieu(chon.id(), lyDo.get());
            taiLai();
            thongBaoThanhCong.setText("Đã hủy phiếu " + so + " của hộ "
                    + chon.maCanHo() + ", số tiền " + tien(chon.tongTien())
                    + ".");
            thongBaoThanhCong.setVisible(true);
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            // Phiếu có thể vừa đổi ở máy khác: nạp lại rồi mới báo.
            taiLai();
            hienLoi(e.getMessage());
        }
    }

    private Optional<String> hoiLyDo(BienLai phieu) {
        ButtonType tiepTuc = new ButtonType("Tiếp tục",
                ButtonBar.ButtonData.OK_DONE);
        ButtonType dong = new ButtonType("Đóng",
                ButtonBar.ButtonData.CANCEL_CLOSE);
        Dialog<String> hopThoai = new Dialog<>();
        hopThoai.setTitle("Hủy phiếu " + phieu.soBienLai());
        hopThoai.getDialogPane().getButtonTypes().setAll(tiepTuc, dong);
        TextArea oLyDo = new TextArea();
        oLyDo.setId("oLyDo");
        oLyDo.setWrapText(true);
        oLyDo.setPrefRowCount(3);
        GiaoDienChung.tabRaKhoiO(oLyDo);
        Label loi = new Label();
        loi.getStyleClass().add("thong-bao-loi");
        loi.setWrapText(true);
        loi.managedProperty().bind(loi.textProperty().isNotEmpty());
        Label nhanLyDo = new Label("Lý do hủy *");
        nhanLyDo.getStyleClass().add("nhan-truong");
        VBox noiDung = new VBox(8, nhanLyDo, oLyDo, loi);
        noiDung.getStyleClass().add("noi-dung");
        noiDung.setPrefWidth(500);
        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(noiDung);
        Button nutTiepTuc = (Button) hopThoai.getDialogPane()
                .lookupButton(tiepTuc);
        nutTiepTuc.getStyleClass().add("nut-chinh");
        nutTiepTuc.addEventFilter(ActionEvent.ACTION, suKien -> {
            try {
                PhieuThuService.kiemTraLyDo(oLyDo.getText());
            } catch (LoiNghiepVu e) {
                loi.setText(e.getMessage());
                hopThoai.getDialogPane().getScene().getWindow().sizeToScene();
                oLyDo.requestFocus();
                suKien.consume();
            }
        });
        // JavaFX đặt tiêu điểm vào nút mặc định sau khi hiện: chờ một nhịp.
        hopThoai.setOnShown(suKien -> Platform.runLater(
                oLyDo::requestFocus));
        hopThoai.setResultConverter(nut -> nut == tiepTuc
                ? oLyDo.getText() : null);
        return hopThoai.showAndWait();
    }

    @FXML
    private void xemTruocVaIn() {
        BienLai chon = bangPhieu.getSelectionModel().getSelectedItem();
        try {
            BienLaiService.kiemTraDuocIn(chon);
            BienLai dayDu = bienLai.tim(chon.id()).orElseThrow(
                    () -> new IllegalArgumentException(
                            "Không tìm thấy phiếu thu."));
            BienLaiService.kiemTraDuocIn(dayDu);
            boolean inLai = dayDu.soLanIn() > 0;
            ButtonType nutChonMayIn = new ButtonType("Chọn máy in và in",
                    ButtonBar.ButtonData.OK_DONE);
            ButtonType nutDong = new ButtonType("Đóng",
                    ButtonBar.ButtonData.CANCEL_CLOSE);
            Dialog<ButtonType> hopThoai = new Dialog<>();
            hopThoai.setTitle("Xem trước " + dayDu.soBienLai());
            hopThoai.getDialogPane().getButtonTypes()
                    .setAll(nutChonMayIn, nutDong);
            ScrollPane xemTruoc = new ScrollPane(
                    taoNoiDung(dayDu, inLai, 520));
            xemTruoc.setFitToWidth(true);
            xemTruoc.setPrefViewportWidth(560);
            xemTruoc.setPrefViewportHeight(480);
            xemTruoc.getStyleClass().add("cuon-form");
            HopThoai.ganKieu(hopThoai);
            hopThoai.getDialogPane().setContent(xemTruoc);
            hopThoai.getDialogPane().lookupButton(nutChonMayIn)
                    .getStyleClass().add("nut-chinh");
            hopThoai.showAndWait().filter(nutChonMayIn::equals)
                    .ifPresent(boQua -> in(dayDu, inLai));
        } catch (LoiCsdl | LoiKhongCoQuyen | IllegalArgumentException e) {
            hienLoi(e.getMessage());
        }
    }

    private void in(BienLai phieu, boolean inLai) {
        PrinterJob congViec = PrinterJob.createPrinterJob();
        if (congViec == null) {
            hienLoi("Không tìm thấy máy in. Hãy bật máy in hoặc cài máy in "
                    + "PDF trong Windows rồi bấm in lại.");
            return;
        }
        Printer mayIn = congViec.getPrinter();
        PageLayout khoGiay = mayIn.createPageLayout(Paper.A5,
                PageOrientation.PORTRAIT, Printer.MarginType.DEFAULT);
        congViec.getJobSettings().setPageLayout(khoGiay);
        Window cuaSo = bangPhieu.getScene() == null ? null
                : bangPhieu.getScene().getWindow();
        if (!congViec.showPrintDialog(cuaSo)) {
            congViec.cancelJob();
            return;
        }
        PageLayout trangIn = congViec.getJobSettings().getPageLayout();
        bienLai.kiemTraNguoiIn();
        for (VBox trang : taoCacTrangIn(phieu, inLai,
                trangIn.getPrintableWidth(), trangIn.getPrintableHeight())) {
            if (!congViec.printPage(trangIn, trang)) {
                congViec.cancelJob();
                hienLoi(LOI_IN);
                return;
            }
        }
        if (!congViec.endJob()) {
            congViec.cancelJob();
            hienLoi(LOI_IN);
            return;
        }
        try {
            bienLai.ghiNhanDaIn(phieu.id());
            taiLai();
            thongBaoThanhCong.setText("Đã gửi biên lai " + phieu.soBienLai()
                    + " tới máy in.");
            thongBaoThanhCong.setVisible(true);
        } catch (LoiCsdl | LoiKhongCoQuyen | IllegalArgumentException e) {
            hienLoi("Biên lai đã được gửi tới máy in nhưng không ghi được "
                    + "số lần in. Hãy tải lại danh sách.");
        }
    }

    /** Cả biên lai trên một trang dài, dùng cho màn xem trước. */
    static VBox taoNoiDung(BienLai phieu, boolean inLai, double rong) {
        VBox trang = new VBox(KHOANG_DONG, taoPhanDau(phieu, inLai));
        trang.getChildren().addAll(phanThan(phieu));
        trang.getChildren().add(taoPhanCuoi(phieu));
        trang.setPadding(new Insets(24));
        trang.setPrefWidth(rong);
        trang.setMaxWidth(rong);
        return trang;
    }

    /**
     * Các trang in, như thông báo phí (giả định 35): mỗi trang lặp lại phần
     * đầu và có "Trang i/n"; tổng tiền và chỗ ký chỉ ở trang cuối.
     *
     * @param phieu biên lai cần in
     * @param inLai có ghi "BẢN IN LẠI" hay không
     * @param rong chiều rộng vùng in
     * @param cao chiều cao vùng in
     * @return các trang theo thứ tự, ít nhất một trang
     */
    static List<VBox> taoCacTrangIn(BienLai phieu, boolean inLai,
            double rong, double cao) {
        List<Region> cacDong = phanThan(phieu);
        VBox phanDau = taoPhanDau(phieu, inLai);
        VBox phanCuoi = taoPhanCuoi(phieu);
        Label chan = chanTrang(1, 1);
        VBox doThu = new VBox(KHOANG_DONG, phanDau, chan, phanCuoi);
        doThu.getChildren().addAll(cacDong);
        // Đo sau khi áp CSS: đo trước thì tính theo cỡ chữ mặc định, dòng
        // dài bị thiếu chỗ và in thành "...".
        new Scene(doThu);
        doThu.applyCss();
        doThu.resize(rong, doThu.prefHeight(rong));
        doThu.layout();

        double caoKhuDong = cao - DU_PHONG - phanDau.getHeight()
                - chan.getHeight() - 2 * KHOANG_DONG;
        double caoCuoi = phanCuoi.getHeight() + KHOANG_DONG;
        List<ChiaTrang.Trang<Region>> cacTrang = ChiaTrang.chiaCoTong(cacDong,
                d -> d.getHeight() + KHOANG_DONG, caoKhuDong,
                Math.min(caoCuoi, caoKhuDong));
        doThu.getChildren().clear();

        List<VBox> ketQua = new ArrayList<>();
        for (int i = 0; i < cacTrang.size(); i++) {
            VBox dau = taoPhanDau(phieu, inLai);
            if (cacTrang.get(i).dong().isEmpty()) {
                // Trang chỉ có tổng: bỏ tiêu đề "CÁC KHOẢN THU" cuối đầu.
                dau.getChildren().remove(dau.getChildren().size() - 1);
            }
            VBox trang = new VBox(KHOANG_DONG, dau);
            trang.getChildren().addAll(cacTrang.get(i).dong());
            if (cacTrang.get(i).coTong()) {
                trang.getChildren().add(phanCuoi);
            }
            Region dem = new Region();
            VBox.setVgrow(dem, Priority.ALWAYS);
            trang.getChildren().addAll(dem,
                    chanTrang(i + 1, cacTrang.size()));
            trang.setStyle("-fx-background-color: white;");
            danTrang(trang, rong, cao);
            ketQua.add(trang);
        }
        return ketQua;
    }

    /** Dàn trang chưa hiện: đặt cỡ trước, nếu không nhãn co thành "...". */
    private static void danTrang(VBox trang, double rong, double cao) {
        trang.setPrefSize(rong, cao);
        trang.setMaxSize(rong, cao);
        new Scene(trang);
        trang.applyCss();
        trang.resize(rong, cao);
        trang.layout();
    }

    private static VBox taoPhanDau(BienLai phieu, boolean inLai) {
        VBox dau = new VBox(KHOANG_DONG,
                giua("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON", 14, true),
                giua("BIÊN LAI THU TIỀN", 18, true));
        if (inLai) {
            dau.getChildren().add(giua("BẢN IN LẠI", 14, true));
        }
        dau.getChildren().addAll(
                nhan("Số biên lai: " + phieu.soBienLai(), 14, true),
                nhan("Căn hộ: " + phieu.maCanHo(), 14, false),
                nhan("Chủ hộ: " + giaTri(phieu.tenChuHo()), 14, false),
                nhan("Người nộp: " + giaTri(phieu.nguoiNop()), 14, false),
                nhan("Ngày thu: " + NGAY_GIO.format(phieu.thoiDiem()), 14,
                        false),
                nhan("Người thu: " + phieu.nguoiThu(), 14, false),
                nhan("Hình thức: " + giaTriHinhThuc(phieu.hinhThuc()), 14,
                        false),
                nhan("CÁC KHOẢN THU", 14, true));
        if (phieu.daHuy()) {
            // Ngay dưới tiêu đề, trang nào cũng có.
            Label daHuy = giua("ĐÃ HỦY", 18, true);
            daHuy.getStyleClass().add("thong-bao-loi");
            daHuy.setStyle(daHuy.getStyle() + " -fx-text-fill: #B91C1C;");
            dau.getChildren().add(2, daHuy);
        }
        return dau;
    }

    /**
     * Các khoản thu; phiếu đã hủy thêm người hủy và lý do ở cuối. Đặt ở
     * phần thân để lý do dài được sang trang chứ không đẩy mất chỗ ký.
     */
    private static List<Region> phanThan(BienLai phieu) {
        List<Region> than = new ArrayList<>();
        for (DongBienLai dong : phieu.cacKhoan()) {
            than.add(hangKhoan(dong));
        }
        if (phieu.daHuy()) {
            than.add(nhan(moTaHuy(phieu), 14, false));
        }
        return than;
    }

    private static HBox hangKhoan(DongBienLai dong) {
        Label ten = nhan(dong.moTa(), 14, false);
        ten.setMaxWidth(Double.MAX_VALUE);
        Label soTien = nhan(tien(dong.soTien()), 14, false);
        soTien.setMinWidth(Region.USE_PREF_SIZE);
        HBox.setHgrow(ten, Priority.ALWAYS);
        return new HBox(12, ten, soTien);
    }

    private static VBox taoPhanCuoi(BienLai phieu) {
        Region giuaHaiChuKy = new Region();
        HBox.setHgrow(giuaHaiChuKy, Priority.ALWAYS);
        HBox kyTen = new HBox(nhan("Người nộp", 14, true), giuaHaiChuKy,
                nhan("Người thu", 14, true));
        kyTen.setPadding(new Insets(0, 24, 0, 24));
        VBox cuoi = new VBox(KHOANG_DONG,
                nhan("TỔNG CỘNG: " + tien(phieu.tongTien()), 14, true),
                nhan("Bằng chữ: " + SoTienBangChu.doc(phieu.tongTien()), 14,
                        false),
                kyTen);
        if (!phieu.daHuy()) {
            cuoi.getChildren().add(2,
                    nhan("Cảm ơn quý cư dân!", 14, false));
        }
        return cuoi;
    }

    private static Label giua(String chu, int coChu, boolean dam) {
        Label l = nhan(chu, coChu, dam);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setAlignment(Pos.CENTER);
        return l;
    }

    private static Label chanTrang(int soTrang, int tongTrang) {
        Label chan = nhan("Trang " + soTrang + "/" + tongTrang, 14, false);
        chan.setMaxWidth(Double.MAX_VALUE);
        chan.setAlignment(Pos.CENTER_RIGHT);
        return chan;
    }

    private static Label nhan(String chu, int coChu, boolean dam) {
        Label nhan = new Label(chu);
        nhan.setWrapText(true);
        nhan.setStyle("-fx-font-size: " + coChu + "px;"
                + (dam ? " -fx-font-weight: bold;" : ""));
        return nhan;
    }

    private void hienLoi(String noiDung) {
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(noiDung);
        thongBaoLoi.setVisible(true);
    }

    private static String giaTri(String chu) {
        return chu == null || chu.isBlank() ? "(không ghi)" : chu;
    }

    private static String giaTriHinhThuc(String ma) {
        if ("TIEN_MAT".equals(ma)) return "Tiền mặt";
        if ("CHUYEN_KHOAN".equals(ma)) return "Chuyển khoản";
        return "Không thu tiền";
    }

    private static String tien(BigDecimal soTien) {
        return NumberFormat.getIntegerInstance(VI).format(soTien) + " đ";
    }
}
