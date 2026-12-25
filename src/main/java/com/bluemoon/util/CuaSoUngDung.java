package com.bluemoon.util;

import com.bluemoon.service.PhienDangNhap;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.function.BooleanSupplier;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * Cửa sổ duy nhất của ứng dụng, chuyển giữa màn đăng nhập và cửa sổ chính
 * (US-021). Ứng dụng mở lên là màn đăng nhập; chỉ sau khi đăng nhập đúng
 * mới vào cửa sổ chính.
 */
public final class CuaSoUngDung {

    /** Kích thước theo ui.md: đăng nhập 1120×645, màn hình chính 1440×1024. */
    private static final double RONG_DANG_NHAP = 1120;
    private static final double CAO_DANG_NHAP = 645;
    private static final double RONG_CHINH = 1440;
    private static final double CAO_CHINH = 1024;

    private static Stage cuaSo;
    private static String kieuDungChung;
    /** Câu báo chờ hiện trên màn đăng nhập (giả định 17: bị khóa). */
    private static String cauBaoDangNhap;
    /** Hỏi trước khi đóng cửa sổ; màn đăng nhập thì đóng luôn. */
    private static BooleanSupplier hoiKhiDong = () -> true;

    private CuaSoUngDung() {
    }

    /**
     * Gắn cửa sổ của ứng dụng, gọi một lần khi khởi động.
     *
     * @param stage cửa sổ JavaFX
     * @param tepCss đường dẫn CSS dùng chung
     */
    public static void gan(Stage stage, String tepCss) {
        cuaSo = stage;
        kieuDungChung = tepCss;
        cuaSo.setOnCloseRequest(e -> {
            if (!hoiKhiDong.getAsBoolean()) {
                e.consume();
            }
        });
    }

    /**
     * Cửa sổ chính đăng ký câu hỏi trước khi đóng cửa sổ.
     *
     * @param hoi trả về {@code false} để giữ cửa sổ mở
     */
    public static void datHoiKhiDong(BooleanSupplier hoi) {
        hoiKhiDong = hoi;
    }

    /** Hiện màn đăng nhập (khi mở ứng dụng, khi đăng xuất). */
    public static void hienDangNhap() {
        hien("dang-nhap.fxml", RONG_DANG_NHAP, CAO_DANG_NHAP);
    }

    /**
     * Hiện màn đăng nhập kèm một câu báo, vd tài khoản vừa bị khóa nên bị
     * đăng xuất (giả định 17).
     *
     * @param cauBao câu báo tiếng Việt
     */
    public static void hienDangNhap(String cauBao) {
        cauBaoDangNhap = cauBao;
        hienDangNhap();
    }

    /**
     * Kết thúc phiên, đóng các hộp thoại đang mở rồi về màn đăng nhập kèm
     * câu báo: thao tác ghi bị từ chối vì tài khoản bị khóa hoặc đổi vai
     * trò (giả định 17).
     *
     * @param cauBao câu báo tiếng Việt
     */
    public static void buocDangNhapLai(String cauBao) {
        PhienDangNhap.ketThuc();
        for (Window khac : List.copyOf(Window.getWindows())) {
            if (khac != cuaSo) {
                khac.hide();
            }
        }
        hienDangNhap(cauBao);
    }

    /**
     * Lấy câu báo chờ cho màn đăng nhập rồi xóa đi (chỉ hiện một lần).
     *
     * @return câu báo, {@code null} nếu không có
     */
    public static String layCauBaoDangNhap() {
        String cau = cauBaoDangNhap;
        cauBaoDangNhap = null;
        return cau;
    }

    /** Hiện cửa sổ chính sau khi đăng nhập đúng (AC-057, AC-059). */
    public static void hienCuaSoChinh() {
        if (!PhienDangNhap.daDangNhap()) {
            hienDangNhap();
            return;
        }
        hien("cua-so-chinh.fxml", RONG_CHINH, CAO_CHINH);
    }

    private static void hien(String tep, double rong, double cao) {
        URL viTri = CuaSoUngDung.class.getResource(
                "/com/bluemoon/view/" + tep);
        Parent goc;
        hoiKhiDong = () -> true;
        FormNhapDo.boTatCa();
        try {
            goc = FXMLLoader.load(viTri);
            GiaoDienChung.apDung(goc);
        } catch (IOException e) {
            throw new IllegalStateException("Không nạp được view/" + tep, e);
        }
        Scene canh = cuaSo.getScene();
        if (canh == null) {
            canh = new Scene(goc);
            canh.getStylesheets().add(kieuDungChung);
            cuaSo.setScene(canh);
        } else {
            canh.setRoot(goc);
        }
        datTrongManHinh(rong, cao);
        cuaSo.show();
    }

    /** Cửa sổ nằm trọn trong vùng dùng được, không đè thanh tác vụ. */
    private static void datTrongManHinh(double rong, double cao) {
        Rectangle2D may = manHinhDangDung();
        Rectangle2D nhoNhat = khungGiua(may, RONG_DANG_NHAP, CAO_DANG_NHAP);
        cuaSo.setMinWidth(nhoNhat.getWidth());
        cuaSo.setMinHeight(nhoNhat.getHeight());
        Rectangle2D khung = khungGiua(may, rong, cao);
        cuaSo.setWidth(khung.getWidth());
        cuaSo.setHeight(khung.getHeight());
        cuaSo.setX(khung.getMinX());
        cuaSo.setY(khung.getMinY());
    }

    private static Rectangle2D manHinhDangDung() {
        if (!cuaSo.isShowing()) {
            return Screen.getPrimary().getVisualBounds();
        }
        return Screen.getScreensForRectangle(cuaSo.getX(), cuaSo.getY(),
                cuaSo.getWidth(), cuaSo.getHeight()).stream().findFirst()
                .orElse(Screen.getPrimary()).getVisualBounds();
    }

    /**
     * Khung cửa sổ đứng giữa vùng dùng được, nhỏ lại cho vừa khi màn hình
     * hẹp hơn, vd máy 1366×768 phóng 125% chỉ còn khoảng 1093×574.
     *
     * @param may vùng dùng được của màn hình, đã trừ thanh tác vụ
     * @param rong bề rộng muốn có, kể cả khung cửa sổ
     * @param cao chiều cao muốn có, kể cả khung cửa sổ
     * @return vị trí và kích thước cửa sổ
     */
    static Rectangle2D khungGiua(Rectangle2D may, double rong, double cao) {
        double r = Math.min(rong, may.getWidth());
        double c = Math.min(cao, may.getHeight());
        return new Rectangle2D(may.getMinX() + (may.getWidth() - r) / 2,
                may.getMinY() + (may.getHeight() - c) / 2, r, c);
    }
}
