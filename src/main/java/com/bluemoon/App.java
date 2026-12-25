package com.bluemoon;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.LoiTaiKhoanHetQuyen;
import com.bluemoon.util.CuaSoUngDung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.LoiNgoaiDuKien;
import com.bluemoon.util.NhanDien;
import java.sql.Connection;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Ứng dụng JavaFX BlueMoon. Khi mở, thử kết nối CSDL trước (AC-070); không
 * kết nối được thì báo lỗi bằng tiếng Việt rồi thoát. Kết nối được thì
 * hiện màn đăng nhập (US-021).
 */
public class App extends Application {

    /** Tên ứng dụng trên thanh tiêu đề cửa sổ. */
    static final String TEN_UNG_DUNG = "BlueMoon – Quản lý chung cư";

    /** Số giây chờ khi kiểm tra kết nối còn dùng được. */
    private static final int GIAY_CHO_KIEM_TRA = 5;

    private static final double CO_CHU_GOC = 16;

    /** Tệp CSS dùng chung cho mọi màn hình. */
    private static final String KIEU_DUNG_CHUNG = App.class
            .getResource("css/giao-dien.css").toExternalForm();

    private static final System.Logger NHAT_KY =
            System.getLogger(App.class.getName());

    @Override
    public void start(Stage cuaSo) {
        napPhongChu();
        try {
            kiemTraKetNoi();
        } catch (LoiCsdl loi) {
            baoLoiVaThoat(loi);
            return;
        }
        cuaSo.setTitle(TEN_UNG_DUNG);
        cuaSo.getIcons().setAll(NhanDien.bieuTuong());
        // US-021: mở lên là màn đăng nhập; đăng nhập đúng mới vào cửa sổ
        // chính.
        CuaSoUngDung.gan(cuaSo, KIEU_DUNG_CHUNG);
        veDangNhapKhiHetQuyen();
        CuaSoUngDung.hienDangNhap();
    }

    /**
     * Giả định 17: thao tác ghi bị từ chối vì tài khoản vừa bị khóa hoặc
     * đổi vai trò thì về màn đăng nhập, dù đang ở màn nào. Lỗi khác ghi như
     * trước và hiện hộp báo.
     */
    private static void veDangNhapKhiHetQuyen() {
        Thread luongGiaoDien = Thread.currentThread();
        Thread.UncaughtExceptionHandler truoc =
                luongGiaoDien.getUncaughtExceptionHandler();
        luongGiaoDien.setUncaughtExceptionHandler((luong, loi) -> {
            if (LoiTaiKhoanHetQuyen.coTrong(loi)) {
                CuaSoUngDung.buocDangNhapLai(LoiTaiKhoanHetQuyen.CAU_BAO);
            } else {
                truoc.uncaughtException(luong, loi);
                LoiNgoaiDuKien.bao(loi);
            }
        });
    }

    /** Nạp phông Be Vietnam Pro; CSS chỉ dùng bốn độ đậm này (ui.md). */
    private static void napPhongChu() {
        for (String tep : new String[] {"BeVietnamPro-Regular.ttf",
                "BeVietnamPro-Medium.ttf", "BeVietnamPro-SemiBold.ttf",
                "BeVietnamPro-Bold.ttf"}) {
            Font.loadFont(App.class.getResource("fonts/" + tep)
                    .toExternalForm(), CO_CHU_GOC);
        }
    }

    /**
     * Mở một kết nối và kiểm tra máy chủ còn trả lời.
     *
     * @throws LoiCsdl khi không kết nối được, kèm câu báo cho người dùng
     */
    static void kiemTraKetNoi() {
        try (Connection ketNoi = KetNoiCsdl.moKetNoi()) {
            if (!ketNoi.isValid(GIAY_CHO_KIEM_TRA)) {
                throw new SQLException("Máy chủ không trả lời", "08000");
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static void baoLoiVaThoat(LoiCsdl loi) {
        // Lỗi gốc chỉ ghi ở mức DEBUG để gỡ lỗi, không hiện cho người dùng.
        NHAT_KY.log(System.Logger.Level.DEBUG, "Không kết nối được cơ sở dữ "
                + "liệu",
                loi.getCause());
        HopThoai.baoLoi("Không mở được BlueMoon",
                loi.getMessage() + "\n\nỨng dụng sẽ đóng.");
        Platform.exit();
    }
}
