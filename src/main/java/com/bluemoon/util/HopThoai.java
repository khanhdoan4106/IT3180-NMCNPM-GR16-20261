package com.bluemoon.util;

import com.bluemoon.service.CanHoi;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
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

    /** Lớp phủ sau hộp thoại: màu chữ (-mau-chu) đậm 28%. */
    /** Danh sách lưu ý dài hơn mức này thì cuộn trong hộp. */
    private static final double CAO_LUU_Y = 280;

    static final Color MAU_TOI = Color.rgb(15, 23, 42, 0.28);

    private static final String KHOA_SO_HOP = "bluemoon.soHopDangMo";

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
            hinhCacNut(khung);
            khung.getButtonTypes().addListener(
                    (InvalidationListener) o -> hinhCacNut(khung));
            hopThoai.showingProperty().addListener((o, cu, moi) -> {
                Window chu = hopThoai.getOwner();
                if (moi && chu != null && chu.getScene() != null) {
                    lamToiNen(chu.getScene().getRoot(),
                            hopThoai.showingProperty());
                }
            });
        }
        // Hộp báo lúc khởi động chưa có cửa sổ nào để lấy biểu tượng.
        if (khung.getScene().getWindow() instanceof Stage cuaSo) {
            cuaSo.getIcons().setAll(NhanDien.bieuTuong());
        }
        // Hộp thoại đứng giữa cửa sổ đang dùng, không giữa màn hình.
        if (hopThoai.getOwner() == null) {
            Window.getWindows().stream().filter(Window::isFocused)
                    .findFirst().ifPresent(hopThoai::initOwner);
        }
    }

    /** Nút chính của hộp thoại có biểu tượng như nút chính của màn. */
    private static void hinhCacNut(DialogPane khung) {
        for (ButtonType loai : khung.getButtonTypes()) {
            if (khung.lookupButton(loai) instanceof Button nut
                    && nut.getGraphic() == null && nut.getProperties()
                            .putIfAbsent("bluemoon.hinhNut", true) == null) {
                GiaoDienChung.hinhNutChinh(nut);
            }
        }
    }

    /**
     * Làm tối nhẹ nội dung phía sau hộp thoại cho tới khi hộp không còn
     * hiện nữa, dù đóng bằng nút, Esc hay bị đóng từ mã. Vẽ bằng hiệu ứng
     * trên nút gốc nên không đổi bố cục; hộp mở chồng hộp thì mỗi hộp làm
     * tối cửa sổ chủ của nó.
     *
     * @param nen nút gốc của cửa sổ chủ
     * @param dangHien trạng thái đang hiện của hộp thoại
     */
    static void lamToiNen(Parent nen, ObservableBooleanValue dangHien) {
        doiSoHop(nen, 1);
        dangHien.addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> o,
                    Boolean cu, Boolean moi) {
                if (!moi) {
                    dangHien.removeListener(this);
                    doiSoHop(nen, -1);
                }
            }
        });
    }

    /** Đếm hộp đang mở trên một nền; hộp cuối cùng đóng thì hết tối. */
    private static void doiSoHop(Parent nen, int them) {
        int so = (int) nen.getProperties().getOrDefault(KHOA_SO_HOP, 0)
                + them;
        nen.getProperties().put(KHOA_SO_HOP, so);
        if (so == 0) {
            nen.setEffect(null);
        } else if (so == 1 && them > 0) {
            ColorInput lop = new ColorInput(0, 0, 0, 0, MAU_TOI);
            lop.widthProperty().bind(Bindings.createDoubleBinding(
                    () -> nen.getLayoutBounds().getWidth(),
                    nen.layoutBoundsProperty()));
            lop.heightProperty().bind(Bindings.createDoubleBinding(
                    () -> nen.getLayoutBounds().getHeight(),
                    nen.layoutBoundsProperty()));
            nen.setEffect(new Blend(BlendMode.SRC_ATOP, null, lop));
        }
    }

    /**
     * Phần đầu của hộp có form hoặc danh sách: tiêu đề cùng kiểu với hộp
     * báo, hộp hỏi, và một dòng phụ.
     *
     * @param tieuDe tên việc, viết như câu (vd "Đổi chủ hộ")
     * @param moTa dòng phụ dưới tiêu đề
     * @return phần đầu, đặt làm phần tử đầu tiên của nội dung hộp
     */
    public static VBox phanDau(String tieuDe, String moTa) {
        Label chuTieuDe = doanVan(tieuDe);
        chuTieuDe.getStyleClass().add("tieu-de-hop-thoai");
        Label chuMoTa = doanVan(moTa);
        chuMoTa.getStyleClass().add("mo-ta-khung");
        VBox dau = new VBox(chuTieuDe, chuMoTa);
        dau.getStyleClass().add("dau-khung");
        return dau;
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
     * Danh sách điều cần lưu ý sau một việc, mỗi điều một dòng.
     *
     * @param tieuDe vd "Lưu ý sau khi chốt tháng 12/2026"
     * @param cacY các điều cần lưu ý
     */
    public static void baoLuuY(String tieuDe, List<String> cacY) {
        ScrollPane cuon = new ScrollPane(doanVan(cacY.stream()
                .map(y -> "• " + y).collect(Collectors.joining("\n"))));
        cuon.getStyleClass().add("cuon-form");
        cuon.setFitToWidth(true);
        cuon.setMaxHeight(CAO_LUU_Y);
        hienKhoi(tieuDe, cuon, BieuTuong.CANH_BAO, "canh-bao");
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
        return hoi(tieuDe, noiDung, chuNut, chuNutKhong, "nut-nguy-hiem");
    }

    /**
     * Hỏi lại trước một việc bình thường nhưng cần xem kỹ (thu tiền, lưu
     * thay đổi): nút đồng ý là nút chính, vẫn chọn sẵn nút còn lại.
     *
     * @param tieuDe câu hỏi ngắn
     * @param noiDung hệ quả của việc đó
     * @param chuNut chữ trên nút đồng ý, vd "Thu 552.000 đ"
     * @param chuNutKhong chữ trên nút không làm
     * @return {@code true} khi người dùng bấm nút đồng ý
     */
    public static boolean hoiLai(String tieuDe, String noiDung,
            String chuNut, String chuNutKhong) {
        return hoi(tieuDe, noiDung, chuNut, chuNutKhong, "nut-chinh");
    }

    /**
     * Hỏi lại những điều lạ trong dữ liệu vừa nhập, gộp trong một hộp.
     *
     * @param canHoi các điều cần hỏi; rỗng thì không hỏi
     * @return {@code true} khi được lưu tiếp
     */
    public static boolean hoiLai(List<CanHoi> canHoi) {
        if (canHoi.isEmpty()) {
            return true;
        }
        boolean mot = canHoi.size() == 1;
        return hoiLai(mot ? canHoi.get(0).cauHoi() : "Vẫn lưu thông tin này?",
                canHoi.stream().map(c -> (mot ? "" : "• ") + c.lyDo())
                        .collect(Collectors.joining("\n"))
                        + (mot ? " " : "\n\n")
                        + "Vui lòng kiểm tra lại trước khi lưu.",
                "Vẫn lưu", "Sửa lại");
    }

    private static boolean hoi(String tieuDe, String noiDung, String chuNut,
            String chuNutKhong, String lopNut) {
        ButtonType dongY = new ButtonType(chuNut,
                ButtonBar.ButtonData.OK_DONE);
        ButtonType huy = new ButtonType(chuNutKhong,
                ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert hopThoai = tao(tieuDe, doanVan(noiDung), BieuTuong.CANH_BAO,
                "canh-bao", dongY, huy);
        chonSanNutAnToan(hopThoai, dongY, huy);
        hopThoai.getDialogPane().lookupButton(dongY).getStyleClass()
                .setAll("button", lopNut);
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
