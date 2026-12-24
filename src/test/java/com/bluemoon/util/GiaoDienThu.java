package com.bluemoon.util;

import com.bluemoon.service.PhienDangNhap;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Mở màn hình thật trong test đơn vị. Cửa sổ vẽ trong bộ nhớ (Monocle), nên
 * chạy được cả trên máy không có màn hình như CI.
 */
public final class GiaoDienThu {

    private static final int CHO_GIAY = 60;

    /** Cửa sổ 1120×645 trừ menu trái và thanh trên cùng. */
    private static final double RONG = 820;
    private static final double CAO = 580;

    private static boolean daMo;

    private GiaoDienThu() {
    }

    /**
     * Chạy một việc trên luồng giao diện và chờ xong.
     *
     * @param viec việc cần chạy
     * @param <T> kiểu kết quả
     * @return kết quả của việc đó
     * @throws Exception khi việc đó lỗi
     */
    public static synchronized <T> T chay(Callable<T> viec)
            throws Exception {
        if (!daMo) {
            System.setProperty("glass.platform", "Monocle");
            System.setProperty("monocle.platform", "Headless");
            System.setProperty("prism.order", "sw");
            System.setProperty("java.awt.headless", "true");
            CompletableFuture<Void> xong = new CompletableFuture<>();
            Platform.startup(() -> xong.complete(null));
            xong.get(CHO_GIAY, TimeUnit.SECONDS);
            Platform.setImplicitExit(false);
            daMo = true;
        }
        CompletableFuture<T> ketQua = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                ketQua.complete(viec.call());
            } catch (Throwable loi) {
                ketQua.completeExceptionally(loi);
            }
        });
        return ketQua.get(CHO_GIAY, TimeUnit.SECONDS);
    }

    /**
     * Mở một màn hình, rộng như vùng nội dung của cửa sổ nhỏ nhất.
     *
     * @param tep tên tệp FXML, vd {@code nhat-ky.fxml}
     * @param dieuKhien Controller đã gắn Service của test
     * @return các thành phần theo {@code fx:id}
     */
    public static Map<String, Object> moMan(String tep, Object dieuKhien) {
        FXMLLoader nap = new FXMLLoader(GiaoDienThu.class.getResource(
                "/com/bluemoon/view/" + tep));
        nap.setControllerFactory(lop -> dieuKhien);
        try {
            Parent goc = nap.load();
            Scene canh = new Scene(goc, RONG, CAO);
            canh.getStylesheets().add(HopThoai.duongDanCss());
            Stage cuaSo = new Stage();
            cuaSo.setScene(canh);
            cuaSo.show();
            GiaoDienChung.apDung(goc);
            goc.applyCss();
            goc.layout();
        } catch (IOException loi) {
            throw new UncheckedIOException(loi);
        }
        return nap.getNamespace();
    }

    /**
     * Đóng mọi cửa sổ đã mở, đăng xuất và quên form nhập dở, để test sau
     * không bị hộp hỏi "bỏ dữ liệu đang nhập" chặn lại.
     */
    public static void dongHet() {
        FormNhapDo.boTatCa();
        PhienDangNhap.ketThuc();
        List.copyOf(Window.getWindows()).forEach(Window::hide);
    }

    /**
     * Chạy một việc; hộp hỏi nào hiện ra trong lúc đó thì trả lời ngay.
     *
     * @param dongY {@code true} để bấm nút đồng ý, {@code false} để thôi
     * @param viec việc cần chạy
     * @return câu hỏi của từng hộp đã hiện
     */
    public static List<String> traLoi(boolean dongY, Runnable viec) {
        List<String> cauHoi = new ArrayList<>();
        ListChangeListener<Window> khiMo = doi -> {
            while (doi.next()) {
                for (Window cuaSo : doi.getAddedSubList()) {
                    Platform.runLater(() -> bam(cuaSo, dongY, cauHoi));
                }
            }
        };
        Window.getWindows().addListener(khiMo);
        try {
            viec.run();
        } finally {
            Window.getWindows().removeListener(khiMo);
        }
        return cauHoi;
    }

    private static void bam(Window cuaSo, boolean dongY,
            List<String> cauHoi) {
        if (cuaSo.getScene() == null || !(cuaSo.getScene().getRoot()
                instanceof DialogPane khung)) {
            return;
        }
        cauHoi.add(((Label) khung.lookup(".tieu-de-hop-thoai")).getText());
        ButtonType nut = khung.getButtonTypes().stream()
                .filter(n -> (n.getButtonData()
                        == ButtonBar.ButtonData.OK_DONE) == dongY)
                .findFirst().orElseThrow();
        ((Button) khung.lookupButton(nut)).fire();
    }
}
