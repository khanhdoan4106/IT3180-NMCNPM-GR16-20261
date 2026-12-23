package com.bluemoon.util;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Hộp thoại cùng giao diện với cửa sổ chính (docs/design/ui.md): gắn CSS
 * dùng chung, biểu tượng phẳng, nút "Đóng" tiếng Việt, câu báo dài tự
 * xuống dòng.
 */
public final class HopThoai {

    /** CSS dùng chung, cùng tệp cửa sổ chính đang dùng (xem App). */
    static final String TEP_CSS = "/com/bluemoon/css/giao-dien.css";

    /** Tên trên thanh tiêu đề hộp thoại, trùng tên cửa sổ chính. */
    static final String TEN_UNG_DUNG = "BlueMoon – Quản lý chung cư";

    /** Bề rộng hộp thoại báo, tính bằng điểm ảnh. */
    private static final double RONG = 520;

    /** Cạnh biểu tượng trước tiêu đề, tính bằng điểm ảnh. */
    private static final double CANH_BIEU_TUONG = 28;

    private HopThoai() {
    }

    /**
     * Gắn CSS dùng chung cho hộp thoại; gọi trước khi hiện. Gọi nhiều lần
     * không gắn trùng.
     *
     * @param hopThoai hộp thoại hoặc {@link Alert} cần gắn
     */
    public static void ganKieu(Dialog<?> hopThoai) {
        String css = duongDanCss();
        DialogPane khung = hopThoai.getDialogPane();
        if (!khung.getStylesheets().contains(css)) {
            khung.getStylesheets().add(css);
            // Nội dung thường đặt sau khi gắn kiểu.
            khung.contentProperty().addListener((o, cu, moi) ->
                    GiaoDienChung.apDungHopThoai(moi));
            GiaoDienChung.apDungHopThoai(khung.getContent());
        }
        // Hộp thoại đứng giữa cửa sổ đang dùng, không giữa màn hình.
        if (hopThoai.getOwner() == null) {
            Window.getWindows().stream().filter(Window::isFocused)
                    .findFirst().ifPresent(hopThoai::initOwner);
        }
    }

    /**
     * Hiện hộp thoại báo lỗi và chờ người dùng bấm "Đóng".
     *
     * @param tieuDe câu ngắn nói việc gì không làm được
     * @param noiDung câu báo nói rõ sai ở đâu và cách sửa (ui.md)
     */
    public static void baoLoi(String tieuDe, String noiDung) {
        hien(tieuDe, noiDung, BieuTuong.NO_DONG, "xau");
    }

    /**
     * Hiện hộp thoại báo đã làm xong và chờ người dùng bấm "Đóng".
     *
     * @param tieuDe câu ngắn nói việc đã xong
     * @param noiDung chi tiết, có thể rỗng
     */
    public static void baoThanhCong(String tieuDe, String noiDung) {
        hien(tieuDe, noiDung, BieuTuong.HOAN_THANH, "tot");
    }

    /**
     * Như {@link #baoThanhCong(String, String)} nhưng nội dung là một khối
     * riêng, vd ô chép mật khẩu tạm.
     *
     * @param tieuDe câu ngắn nói việc đã xong
     * @param noiDung khối nội dung
     */
    public static void baoThanhCong(String tieuDe, Node noiDung) {
        hienKhoi(tieuDe, noiDung, BieuTuong.HOAN_THANH, "tot");
    }

    /**
     * Báo đã lưu một tệp, có nút mở tệp và mở thư mục chứa tệp. Hộp vẫn
     * mở sau khi bấm; máy không mở được thì báo ngay trong hộp.
     *
     * @param tieuDe câu ngắn nói việc đã xong
     * @param tep tệp vừa lưu
     */
    public static void baoDaLuuTep(String tieuDe, Path tep) {
        Label duongDan = doanVan("Đã lưu tại: " + tep.toAbsolutePath());
        Label loi = doanVan("");
        loi.getStyleClass().add("thong-bao-loi");
        loi.setVisible(false);
        loi.managedProperty().bind(loi.visibleProperty());
        ButtonType moTep = new ButtonType("Mở tệp",
                ButtonBar.ButtonData.LEFT);
        ButtonType moThuMuc = new ButtonType("Mở thư mục",
                ButtonBar.ButtonData.LEFT);
        Alert hopThoai = tao(tieuDe, new VBox(12, duongDan, loi),
                BieuTuong.HOAN_THANH, "tot", moTep, moThuMuc,
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));
        ganNutMo(hopThoai, moTep, tep, MoTep.LOI_MO_TEP, loi);
        ganNutMo(hopThoai, moThuMuc, tep.toAbsolutePath().getParent(),
                MoTep.LOI_MO_THU_MUC, loi);
        hopThoai.showAndWait();
    }

    private static void ganNutMo(Alert hopThoai, ButtonType nut, Path cai,
            String cauLoi, Label loi) {
        DialogPane khung = hopThoai.getDialogPane();
        khung.lookupButton(nut).addEventFilter(ActionEvent.ACTION, e -> {
            e.consume();
            loi.setVisible(false);
            MoTep.mo(cai, () -> {
                loi.setText(Files.exists(cai) ? cauLoi
                        : MoTep.LOI_KHONG_THAY);
                loi.setVisible(true);
                khung.getScene().getWindow().sizeToScene();
            });
        });
    }

    /**
     * Hỏi xác nhận trước một việc không hoàn tác được. Nút đồng ý ghi rõ
     * việc đó (ui.md), kiểu nút nguy hiểm; nút còn lại là "Hủy".
     *
     * @param tieuDe câu hỏi ngắn, vd "Đánh dấu hộ A0601 chuyển đi?"
     * @param noiDung hệ quả của việc đó
     * @param chuNut chữ trên nút đồng ý, vd "Đánh dấu chuyển đi"
     * @return {@code true} khi người dùng bấm nút đồng ý
     */
    public static boolean xacNhan(String tieuDe, String noiDung,
            String chuNut) {
        return xacNhan(tieuDe, noiDung, chuNut, "Hủy");
    }

    /**
     * Như {@link #xacNhan(String, String, String)} nhưng đặt được chữ trên
     * nút còn lại, cho việc mà chữ "Hủy" dễ hiểu nhầm (vd hủy phiếu).
     *
     * @param tieuDe câu hỏi ngắn
     * @param noiDung hệ quả của việc đó
     * @param chuNut chữ trên nút đồng ý
     * @param chuNutKhong chữ trên nút không làm
     * @return {@code true} khi người dùng bấm nút đồng ý
     */
    public static boolean xacNhan(String tieuDe, String noiDung,
            String chuNut, String chuNutKhong) {
        ButtonType dongY = new ButtonType(chuNut,
                ButtonBar.ButtonData.OK_DONE);
        ButtonType huy = new ButtonType(chuNutKhong,
                ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert hopThoai = tao(tieuDe, doanVan(noiDung), BieuTuong.CANH_BAO,
                "canh-bao", dongY, huy);
        chonSanNutAnToan(hopThoai, dongY, huy);
        return hopThoai.showAndWait().orElse(huy) == dongY;
    }

    /**
     * Tô nút làm việc không hoàn tác bằng kiểu nguy hiểm và chọn sẵn nút
     * còn lại: lỡ nhấn Enter thì không chạy việc đó.
     *
     * @param hopThoai hộp thoại đã có đủ nút
     * @param nguyHiem nút làm việc không hoàn tác
     * @param anToan nút thôi, không làm
     */
    public static void chonSanNutAnToan(Dialog<?> hopThoai,
            ButtonType nguyHiem, ButtonType anToan) {
        DialogPane khung = hopThoai.getDialogPane();
        khung.lookupButton(nguyHiem).getStyleClass().add("nut-nguy-hiem");
        ((Button) khung.lookupButton(nguyHiem)).setDefaultButton(false);
        ((Button) khung.lookupButton(anToan)).setDefaultButton(true);
    }

    /**
     * Đường dẫn CSS dùng chung dạng URL để gắn vào stylesheet.
     *
     * @return URL của tệp CSS
     * @throws IllegalStateException khi thiếu tệp CSS (lỗi đóng gói)
     */
    static String duongDanCss() {
        URL viTri = HopThoai.class.getResource(TEP_CSS);
        if (viTri == null) {
            throw new IllegalStateException("Không có tệp " + TEP_CSS);
        }
        return viTri.toExternalForm();
    }

    private static void hien(String tieuDe, String noiDung,
            String bieuTuong, String kieu) {
        hienKhoi(tieuDe, doanVan(noiDung == null ? "" : noiDung), bieuTuong,
                kieu);
    }

    private static void hienKhoi(String tieuDe, Node noiDung,
            String bieuTuong, String kieu) {
        tao(tieuDe, noiDung, bieuTuong, kieu,
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE))
                .showAndWait();
    }

    /**
     * Dựng hộp thoại: biểu tượng phẳng và tiêu đề ở trên, nội dung ở dưới.
     * Dùng {@code AlertType.NONE} để không có biểu tượng và nền mặc định
     * của JavaFX.
     */
    private static Alert tao(String tieuDe, Node noiDung, String bieuTuong,
            String kieu, ButtonType... cacNut) {
        Alert hopThoai = new Alert(Alert.AlertType.NONE, "", cacNut);
        hopThoai.setTitle(TEN_UNG_DUNG);
        StackPane oHinh = new StackPane(
                BieuTuong.tao(bieuTuong, CANH_BIEU_TUONG));
        oHinh.getStyleClass().addAll("o-bieu-tuong", kieu);
        Label chuTieuDe = doanVan(tieuDe);
        chuTieuDe.getStyleClass().add("tieu-de-hop-thoai");
        HBox.setHgrow(chuTieuDe, Priority.ALWAYS);
        HBox dau = new HBox(oHinh, chuTieuDe);
        dau.setAlignment(Pos.CENTER_LEFT);
        dau.getStyleClass().add("dau-hop-thoai");
        DialogPane khung = hopThoai.getDialogPane();
        khung.getStyleClass().add("hop-bao");
        khung.setHeader(dau);
        khung.setContent(noiDung);
        khung.setPrefWidth(RONG);
        khung.setMinHeight(Region.USE_PREF_SIZE);
        ganKieu(hopThoai);
        return hopThoai;
    }

    private static Label doanVan(String chu) {
        Label nhan = new Label(chu);
        nhan.setWrapText(true);
        nhan.setMinHeight(Region.USE_PREF_SIZE);
        return nhan;
    }
}
