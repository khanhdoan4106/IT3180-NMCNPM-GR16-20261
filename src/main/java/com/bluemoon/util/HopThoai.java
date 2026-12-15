package com.bluemoon.util;

import java.net.URL;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;

/**
 * Hộp thoại cùng giao diện với cửa sổ chính (docs/design/ui.md): gắn CSS
 * dùng chung, nút "Đóng" tiếng Việt, câu báo dài tự xuống dòng.
 */
public final class HopThoai {

    /** CSS dùng chung, cùng tệp cửa sổ chính đang dùng (xem App). */
    static final String TEP_CSS = "/com/bluemoon/css/giao-dien.css";

    /** Tên trên thanh tiêu đề hộp thoại, trùng tên cửa sổ chính. */
    static final String TEN_UNG_DUNG = "BlueMoon – Quản lý chung cư";

    /** Bề rộng hộp thoại báo, tính bằng điểm ảnh. */
    private static final double RONG = 520;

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
        }
    }

    /**
     * Hiện hộp thoại báo lỗi và chờ người dùng bấm "Đóng".
     *
     * @param tieuDe câu ngắn nói việc gì không làm được
     * @param noiDung câu báo nói rõ sai ở đâu và cách sửa (ui.md)
     */
    public static void baoLoi(String tieuDe, String noiDung) {
        hien(Alert.AlertType.ERROR, tieuDe, noiDung);
    }

    /**
     * Hiện hộp thoại báo đã làm xong và chờ người dùng bấm "Đóng".
     *
     * @param tieuDe câu ngắn nói việc đã xong
     * @param noiDung chi tiết, có thể rỗng
     */
    public static void baoThanhCong(String tieuDe, String noiDung) {
        hien(Alert.AlertType.INFORMATION, tieuDe, noiDung);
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
        Alert hopThoai = new Alert(Alert.AlertType.CONFIRMATION, "",
                dongY, huy);
        hopThoai.setTitle(TEN_UNG_DUNG);
        hopThoai.setHeaderText(tieuDe);
        Label chu = new Label(noiDung);
        chu.setWrapText(true);
        hopThoai.getDialogPane().setContent(chu);
        hopThoai.getDialogPane().setPrefWidth(RONG);
        hopThoai.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        hopThoai.getDialogPane().lookupButton(dongY).getStyleClass()
                .add("nut-nguy-hiem");
        // Mặc định là Hủy: lỡ nhấn Enter không chạy việc không hoàn tác.
        ((javafx.scene.control.Button) hopThoai.getDialogPane()
                .lookupButton(dongY)).setDefaultButton(false);
        ((javafx.scene.control.Button) hopThoai.getDialogPane()
                .lookupButton(huy)).setDefaultButton(true);
        ganKieu(hopThoai);
        return hopThoai.showAndWait().orElse(huy) == dongY;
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

    private static void hien(Alert.AlertType loai, String tieuDe,
            String noiDung) {
        Alert hopThoai = new Alert(loai, "",
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));
        hopThoai.setTitle(TEN_UNG_DUNG);
        hopThoai.setHeaderText(tieuDe);
        Label chu = new Label(noiDung == null ? "" : noiDung);
        chu.setWrapText(true);
        hopThoai.getDialogPane().setContent(chu);
        hopThoai.getDialogPane().setPrefWidth(RONG);
        hopThoai.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        ganKieu(hopThoai);
        hopThoai.showAndWait();
    }
}
