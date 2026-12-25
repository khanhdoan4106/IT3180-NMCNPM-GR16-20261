package com.bluemoon.util;

import com.bluemoon.model.VaiTro;
import com.bluemoon.service.PhienDangNhap;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Nạp màn hình vào vùng thân của cửa sổ chính theo {@link ManHinh}.
 * Mọi màn hình đều mở qua đây nên chỉ cần chặn chưa đăng nhập (AC-059) và
 * chặn màn vai trò không được mở (US-022, {@link ManHinh#duocMo}) ở một
 * chỗ.
 */
public final class DieuHuong {

    /** Thư mục chứa tệp FXML trong resources. */
    private static final String THU_MUC_VIEW = "/com/bluemoon/view/";

    /** Cách cửa sổ chính mở màn hình, để màn này mở được màn khác. */
    private static Consumer<ManHinh> cachMo = manHinh -> { };

    private static Object thuMoSan;

    /** Cạnh biểu tượng trước tiêu đề trang, tính bằng điểm ảnh. */
    private static final double CANH_BIEU_TUONG = 26;

    private final Pane vungThan;
    private final Runnable khiChuaDangNhap;

    /**
     * Tạo bộ điều hướng cho một vùng thân.
     *
     * @param vungThan vùng hiện màn hình; nội dung cũ được thay khi mở
     * @param khiChuaDangNhap việc làm khi mở màn hình mà chưa đăng nhập,
     *        thường là về màn đăng nhập (AC-059)
     */
    public DieuHuong(Pane vungThan, Runnable khiChuaDangNhap) {
        this.vungThan = vungThan;
        this.khiChuaDangNhap = khiChuaDangNhap;
    }

    /**
     * Cửa sổ chính đăng ký cách mở màn hình (gồm đánh dấu nút menu).
     *
     * @param cach việc mở một màn hình
     */
    public static void datCachMo(Consumer<ManHinh> cach) {
        cachMo = cach;
    }

    /**
     * Một màn hình yêu cầu mở màn khác, vd nút trên Trang chính; đi qua
     * cửa sổ chính nên vẫn kiểm tra đăng nhập và quyền như bấm menu.
     *
     * @param manHinh màn hình cần mở
     */
    public static void yeuCauMo(ManHinh manHinh) {
        yeuCauMo(manHinh, null);
    }

    /**
     * Như {@link #yeuCauMo(ManHinh)}, kèm thứ cần mở sẵn ở màn đó.
     *
     * @param manHinh màn hình cần mở
     * @param moSan vd tháng cần chốt; {@code null} khi mở như bấm menu
     */
    public static void yeuCauMo(ManHinh manHinh, Object moSan) {
        thuMoSan = moSan;
        try {
            cachMo.accept(manHinh);
        } finally {
            thuMoSan = null;
        }
    }

    /**
     * Thứ màn trước nhờ mở sẵn; màn hình gọi trong {@code initialize}.
     *
     * @param <T> kiểu màn hình nhận được
     * @param kieu lớp của kiểu đó
     * @return thứ cần mở sẵn, rỗng khi mở từ menu
     */
    public static <T> Optional<T> moSan(Class<T> kieu) {
        return Optional.ofNullable(thuMoSan).filter(kieu::isInstance)
                .map(kieu::cast);
    }

    /**
     * Mở một màn hình, thay màn hình đang hiện. Chưa đăng nhập thì không
     * mở mà chạy việc {@code khiChuaDangNhap}. Vai trò không được mở màn
     * đó (US-022) thì mở Trang chính kèm một dòng báo.
     *
     * @param manHinh màn hình cần mở
     * @return màn hình thật sự đang hiện; {@code null} khi chưa đăng nhập
     * @throws IllegalStateException khi thiếu hoặc lỗi tệp FXML (lỗi lập
     *         trình, cần sửa mã)
     */
    public ManHinh mo(ManHinh manHinh) {
        // AC-059: chưa đăng nhập thì không mở màn hình chức năng nào.
        if (!PhienDangNhap.daDangNhap()) {
            vungThan.getChildren().clear();
            khiChuaDangNhap.run();
            return null;
        }
        VaiTro vaiTro = PhienDangNhap.nguoiDung().orElseThrow().vaiTro();
        if (!manHinh.duocMo(vaiTro)) {
            Node trangChinh = napMan(ManHinh.TRANG_CHINH);
            if (trangChinh instanceof Pane trang) {
                trang.getChildren().add(0, baoKhongCoQuyen(manHinh, vaiTro));
            }
            vungThan.getChildren().setAll(trangChinh);
            return ManHinh.TRANG_CHINH;
        }
        vungThan.getChildren().setAll(napMan(manHinh));
        return manHinh;
    }

    /**
     * Câu báo khi vai trò không được mở màn hình (US-022).
     *
     * @param manHinh màn hình bị từ chối
     * @param vaiTro vai trò người đang đăng nhập
     * @return câu báo tiếng Việt
     */
    static String cauKhongCoQuyen(ManHinh manHinh, VaiTro vaiTro) {
        return "Tài khoản " + vaiTro.getTen() + " không có quyền mở “"
                + manHinh.getTen() + "”. Đã về “Trang chính”.";
    }

    private static Label baoKhongCoQuyen(ManHinh manHinh, VaiTro vaiTro) {
        Label bao = new Label(cauKhongCoQuyen(manHinh, vaiTro));
        bao.getStyleClass().add("thong-bao-loi");
        bao.setWrapText(true);
        bao.setMinHeight(Region.USE_PREF_SIZE);
        return bao;
    }

    /** Nạp màn hình và đặt biểu tượng của màn trước tiêu đề trang. */
    private static Node napMan(ManHinh manHinh) {
        Node man = napFxml(manHinh.getTepFxml());
        String hinh = BieuTuong.cua(manHinh);
        if (hinh != null && man.lookup(".dau-trang") instanceof HBox dau) {
            StackPane o = new StackPane(
                    BieuTuong.tao(hinh, CANH_BIEU_TUONG));
            o.getStyleClass().add("o-bieu-tuong-trang");
            dau.getChildren().add(0, o);
        }
        return man;
    }

    private static Node napFxml(String tep) {
        URL viTri = DieuHuong.class.getResource(THU_MUC_VIEW + tep);
        if (viTri == null) {
            throw new IllegalStateException("Không có tệp view/" + tep);
        }
        try {
            FormNhapDo.boTatCa();
            Node manHinh = FXMLLoader.load(viTri);
            GiaoDienChung.apDung(manHinh);
            return manHinh;
        } catch (IOException e) {
            throw new IllegalStateException("Không nạp được view/" + tep, e);
        }
    }
}
