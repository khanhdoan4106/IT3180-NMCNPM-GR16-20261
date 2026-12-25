package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.DongBienLai;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.ChiaTrang;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.InAn;
import com.bluemoon.util.SoTienBangChu;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.beans.binding.BooleanExpression;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Xem trước rồi in biên lai của một phiếu thu (US-013). Dùng chung cho màn
 * Phiếu thu và hai tab lập phiếu ở màn Thu phí.
 */
final class InBienLai {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    /** Khoảng cách giữa các dòng của biên lai. */
    private static final double KHOANG_DONG = 2;
    /** Chừa thêm dưới đáy vùng in để không dòng nào sát mép. */
    private static final double DU_PHONG = 4;
    /** Khoảng trống để ký dưới "Người nộp", "Người thu": hơn 2 cm (57 pt). */
    static final double CHO_KY = 60;
    /** Lề giấy A5, tính bằng điểm (0,5 inch). */
    private static final double LE_A5 = 36;

    private final BienLaiService bienLai;
    private final Consumer<String> baoLoi;
    private final Consumer<String> baoDaIn;

    /**
     * Tạo phần in cho một màn.
     *
     * @param bienLai nghiệp vụ biên lai
     * @param baoLoi hiện câu báo lỗi trên màn đang mở
     * @param baoDaIn hiện câu báo đã gửi tới máy in
     */
    InBienLai(BienLaiService bienLai, Consumer<String> baoLoi,
            Consumer<String> baoDaIn) {
        this.bienLai = bienLai;
        this.baoLoi = baoLoi;
        this.baoDaIn = baoDaIn;
    }

    /**
     * Hàng câu báo và nút "In biên lai" chỉ chiếm chỗ khi có chữ hoặc nút.
     *
     * @param hang hàng chứa hai câu báo và nút
     * @param nut nút in biên lai, đang ẩn
     */
    static void ganHang(HBox hang, Button nut) {
        nut.managedProperty().bind(nut.visibleProperty());
        BooleanExpression coGi = BooleanExpression.booleanExpression(
                new SimpleBooleanProperty(false));
        for (Node con : hang.getChildren()) {
            coGi = coGi.or(con.visibleProperty());
        }
        hang.managedProperty().bind(coGi);
    }

    /**
     * Hiện nút "In biên lai" cho phiếu vừa lập; phiếu 0 đ không có biên lai
     * nên không hiện nút.
     *
     * @param nut nút cạnh câu báo lập phiếu
     * @param phieu phiếu vừa lập
     */
    void hienNut(Button nut, PhieuThu phieu) {
        nut.setOnAction(suKien -> xemTruoc(phieu.id(),
                nut.getScene().getWindow()));
        nut.setVisible(BienLaiService.coBienLai(phieu.tongTien()));
    }

    /**
     * Mở hộp xem trước; bấm "In" thì chọn máy in và in.
     *
     * @param phieuId mã phiếu thu
     * @param cuaSo cửa sổ đang mở
     */
    void xemTruoc(int phieuId, Window cuaSo) {
        try {
            BienLai dayDu = bienLai.tim(phieuId).orElseThrow(
                    () -> new IllegalArgumentException(
                            "Không tìm thấy phiếu thu."));
            BienLaiService.kiemTraDuocIn(dayDu);
            boolean inLai = dayDu.soLanIn() > 0;
            ButtonType nutChonMayIn = new ButtonType("In",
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
                    .ifPresent(boQua -> in(dayDu, inLai, cuaSo));
        } catch (LoiCsdl | LoiKhongCoQuyen | IllegalArgumentException e) {
            baoLoi.accept(CauBaoThuPhi.khiDoc(e));
        }
    }

    private void in(BienLai phieu, boolean inLai, Window cuaSo) {
        PrinterJob congViec = PrinterJob.createPrinterJob();
        if (congViec == null) {
            baoLoi.accept("Không tìm thấy máy in. Vui lòng bật máy in hoặc cài "
                    + "máy in PDF trong Windows rồi thử lại.");
            return;
        }
        Printer mayIn = congViec.getPrinter();
        PageLayout khoGiay = mayIn.createPageLayout(Paper.A5,
                PageOrientation.PORTRAIT, LE_A5, LE_A5, LE_A5, LE_A5);
        congViec.getJobSettings().setPageLayout(khoGiay);
        if (!congViec.showPrintDialog(cuaSo)) {
            congViec.cancelJob();
            return;
        }
        PageLayout trangIn = congViec.getJobSettings().getPageLayout();
        bienLai.kiemTraNguoiIn();
        if (!InAn.gui(congViec, trangIn, taoCacTrangIn(phieu, inLai,
                trangIn.getPrintableWidth(),
                trangIn.getPrintableHeight()))) {
            baoLoi.accept(InAn.CHUA_IN_DUOC);
            return;
        }
        try {
            bienLai.ghiNhanDaIn(phieu.id());
            baoDaIn.accept("Đã gửi biên lai " + phieu.soBienLai()
                    + " tới máy in.");
        } catch (LoiCsdl | LoiKhongCoQuyen | IllegalArgumentException e) {
            baoLoi.accept("Biên lai đã được gửi tới máy in nhưng chưa ghi được "
                    + "số lần in. Vui lòng bấm “Tải lại” rồi kiểm tra.");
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
        HBox tieuDe = new HBox(8, nhan("BIÊN LAI THU TIỀN", 18, true));
        tieuDe.setAlignment(Pos.BASELINE_CENTER);
        if (inLai) {
            // Cùng dòng với tiêu đề: bản in lại không dài hơn bản đầu.
            tieuDe.getChildren().add(nhan("– BẢN IN LẠI", 14, true));
        }
        VBox dau = new VBox(KHOANG_DONG,
                giua("BAN QUẢN TRỊ CHUNG CƯ BLUEMOON", 14, true), tieuDe);
        dau.getChildren().addAll(
                haiCot(nhan("Số biên lai: " + phieu.soBienLai(), 14, true),
                        nhan("Căn hộ: " + phieu.maCanHo(), 14, false)),
                nhan("Chủ hộ: " + giaTri(phieu.tenChuHo()), 14, false),
                nhan("Người nộp: " + giaTri(phieu.nguoiNop()), 14, false),
                nhan("Người thu: " + phieu.nguoiThu(), 14, false),
                haiCot(nhan("Ngày thu: "
                        + NGAY_GIO.format(phieu.thoiDiem()), 14, false),
                        nhan(giaTriHinhThuc(phieu.hinhThuc()), 14, false)),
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
     * Các khoản thu; phiếu đã hủy thêm người hủy và lý do dưới khoản cuối.
     * Đặt ở phần thân để lý do dài được sang trang chứ không đẩy mất chỗ
     * ký, và đi liền khoản cuối để trang cuối luôn có một khoản.
     */
    private static List<Region> phanThan(BienLai phieu) {
        List<Region> than = new ArrayList<>();
        for (DongBienLai dong : phieu.cacKhoan()) {
            than.add(hangKhoan(dong));
        }
        if (phieu.daHuy()) {
            Label moTa = nhan(BienLaiController.moTaHuy(phieu), 14, false);
            than.add(than.isEmpty() ? moTa
                    : new VBox(KHOANG_DONG, than.removeLast(), moTa));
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
        kyTen.setPadding(new Insets(0, 24, CHO_KY, 24));
        VBox cuoi = new VBox(KHOANG_DONG,
                haiCot(nhan("TỔNG CỘNG", 14, true),
                        nhan(tien(phieu.tongTien()), 14, true)),
                nhan("Bằng chữ: " + SoTienBangChu.doc(phieu.tongTien()), 14,
                        false),
                kyTen);
        if (!phieu.daHuy()) {
            cuoi.getChildren().add(2,
                    nhan("Cảm ơn quý cư dân!", 14, false));
        }
        return cuoi;
    }

    /** Hai thông tin ngắn trên một dòng, thông tin sau sát lề phải. */
    private static HBox haiCot(Label trai, Label phai) {
        trai.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(trai, Priority.ALWAYS);
        phai.setMinWidth(Region.USE_PREF_SIZE);
        return new HBox(12, trai, phai);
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
