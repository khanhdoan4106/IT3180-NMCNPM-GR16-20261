package com.bluemoon.controller;

import com.bluemoon.dao.BienLaiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.DongBienLai;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.SoTienBangChu;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** Màn hình xem, xem trước và in lại biên lai (US-013). */
public class BienLaiController {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final BienLaiService bienLai = new BienLaiService(
            new BienLaiDaoJdbc());

    @FXML private TableView<BienLai> bangPhieu;
    @FXML private TableColumn<BienLai, String> cotSo;
    @FXML private TableColumn<BienLai, String> cotHo;
    @FXML private TableColumn<BienLai, String> cotNgay;
    @FXML private TableColumn<BienLai, String> cotTong;
    @FXML private TableColumn<BienLai, String> cotSoLanIn;
    @FXML private TableColumn<BienLai, String> cotTrangThai;
    @FXML private Button nutIn;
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
                .addListener((obs, cu, moi) -> nutIn.setDisable(
                        moi == null || moi.daHuy()
                                || moi.tongTien().signum() <= 0));
        bangPhieu.setPlaceholder(new Label("Chưa có phiếu thu nào."));
        taiLai();
    }

    @FXML
    private void taiLai() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        try {
            bangPhieu.getItems().setAll(bienLai.danhSachMoiNhat());
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            hienLoi(e.getMessage());
        }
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
            xemTruoc.setPrefViewportHeight(620);
            hopThoai.getDialogPane().setContent(xemTruoc);
            hopThoai.showAndWait().filter(nutChonMayIn::equals)
                    .ifPresent(boQua -> in(dayDu, inLai));
        } catch (LoiCsdl | LoiKhongCoQuyen | IllegalArgumentException e) {
            hienLoi(e.getMessage());
        }
    }

    private void in(BienLai phieu, boolean inLai) {
        PrinterJob congViec = PrinterJob.createPrinterJob();
        if (congViec == null) {
            hienLoi("Không tìm thấy máy in khả dụng.");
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
        VBox trang = taoNoiDung(phieu, inLai,
                congViec.getJobSettings().getPageLayout()
                        .getPrintableWidth());
        new Scene(trang);
        trang.applyCss();
        trang.layout();
        bienLai.kiemTraNguoiIn();
        if (!congViec.printPage(
                congViec.getJobSettings().getPageLayout(), trang)
                || !congViec.endJob()) {
            congViec.cancelJob();
            hienLoi("Không thể gửi biên lai tới máy in.");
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

    private static VBox taoNoiDung(BienLai phieu, boolean inLai,
            double rong) {
        VBox trang = new VBox(10);
        trang.setPadding(new Insets(24));
        trang.setPrefWidth(rong);
        trang.setMaxWidth(rong);
        Label tenDonVi = nhan("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON", 12, true);
        Label tieuDe = nhan("BIÊN LAI THU TIỀN", 18, true);
        Label docLap = nhan("Độc lập - Tự do - Hạnh phúc", 10, false);
        tenDonVi.setMaxWidth(Double.MAX_VALUE);
        tieuDe.setMaxWidth(Double.MAX_VALUE);
        docLap.setMaxWidth(Double.MAX_VALUE);
        tenDonVi.setStyle(tenDonVi.getStyle() + "-fx-alignment: center;");
        tieuDe.setStyle(tieuDe.getStyle() + "-fx-alignment: center;");
        docLap.setStyle(docLap.getStyle() + "-fx-alignment: center;");
        trang.getChildren().addAll(tenDonVi, docLap, tieuDe);
        if (inLai) {
            Label banInLai = nhan("BẢN IN LẠI", 13, true);
            banInLai.setMaxWidth(Double.MAX_VALUE);
            banInLai.setStyle(banInLai.getStyle() + "-fx-alignment: center;");
            trang.getChildren().add(banInLai);
        }
        trang.getChildren().add(nhan("Số biên lai: " + phieu.soBienLai(),
                11, true));
        trang.getChildren().add(nhan("Căn hộ: " + phieu.maCanHo(), 11,
                false));
        trang.getChildren().add(nhan("Chủ hộ: " + giaTri(phieu.tenChuHo()),
                11, false));
        trang.getChildren().add(nhan("Người nộp: "
                + giaTri(phieu.nguoiNop()), 11, false));
        trang.getChildren().add(nhan("Ngày thu: "
                + NGAY_GIO.format(phieu.thoiDiem()), 11, false));
        trang.getChildren().add(nhan("Người thu: " + phieu.nguoiThu(), 11,
                false));
        trang.getChildren().add(nhan("Hình thức: "
                + giaTriHinhThuc(phieu.hinhThuc()), 11, false));
        trang.getChildren().add(nhan("CÁC KHOẢN THU", 11, true));
        for (DongBienLai dong : phieu.cacKhoan()) {
            HBox hang = new HBox(12);
            Label ten = nhan(dong.tenKhoan(), 10, false);
            Label soTien = nhan(tien(dong.soTien()), 10, false);
            ten.setWrapText(true);
            HBox.setHgrow(ten, Priority.ALWAYS);
            hang.getChildren().addAll(ten, soTien);
            trang.getChildren().add(hang);
        }
        trang.getChildren().add(nhan("TỔNG CỘNG: " + tien(phieu.tongTien()),
                13, true));
        Label bangChu = nhan("Bằng chữ: "
                + SoTienBangChu.doc(phieu.tongTien()), 10, false);
        bangChu.setWrapText(true);
        trang.getChildren().add(bangChu);
        trang.getChildren().add(nhan("Cảm ơn quý cư dân!", 10, false));
        HBox kyTen = new HBox(24,
                nhan("Người nộp", 10, true),
                nhan("Người thu", 10, true));
        trang.getChildren().add(kyTen);
        return trang;
    }

    private static Label nhan(String chu, int coChu, boolean dam) {
        Label nhan = new Label(chu);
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
