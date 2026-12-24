package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.util.ManHinh;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienThu;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Viền tiêu điểm chỉ hiện khi đi bằng phím, không ở lại mục menu cũ. */
class TieuDiemMenuTest {

    private static final Path CSS = Path.of(
            "src/main/resources/com/bluemoon/css/giao-dien.css");

    @BeforeEach
    void dangNhap() {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    /** Ô nhập và bảng vẫn đổi viền khi bấm chuột vào, nút thì không. */
    @Test
    void nutVaOChonChiVeVienKhiDiBangPhim() throws Exception {
        Pattern sai = Pattern.compile(
                "(button|check-box|the-so-lieu)[^,{]*:focused");
        for (String dong : Files.readAllLines(CSS)) {
            assertFalse(sai.matcher(dong).find(), dong);
        }
    }

    /**
     * Mở màn từ thẻ hoặc tác vụ nhanh: tiêu điểm sang mục của màn mới, chưa
     * vẽ viền; bấm Tab thì mục kế tiếp có viền.
     */
    @Test
    void moManTuTacVuNhanhThiRoiMucCu() throws Exception {
        assumeFalse(Files.exists(KetNoiCsdl.TEP_CAU_HINH));
        Scene canh = GiaoDienThu.chay(() -> {
            Parent goc = new FXMLLoader(getClass().getResource(
                    "/com/bluemoon/view/cua-so-chinh.fxml")).load();
            Scene moi = new Scene(goc, 1120, 645);
            moi.getStylesheets().add(CSS.toUri().toString());
            Stage cuaSo = new Stage();
            cuaSo.setScene(moi);
            cuaSo.show();
            return moi;
        });
        assertEquals("Trang chính", tieuDiem(canh).getText());

        for (ManHinh man : List.of(ManHinh.THU_PHI, ManHinh.HO_GIA_DINH)) {
            GiaoDienThu.chay(() -> {
                DieuHuong.yeuCauMo(ManHinh.TRANG_CHINH);
                return null;
            });
            GiaoDienThu.chay(() -> {
                // Khung cuộn chỉ có nút con sau khi đã dựng giao diện.
                canh.getRoot().applyCss();
                canh.getRoot().layout();
                Button tacVu = canh.getRoot().lookupAll(".nut-tac-vu")
                        .stream().map(Button.class::cast)
                        .filter(n -> man.getTen().equals(n.getText()))
                        .findFirst().orElseThrow();
                tacVu.requestFocus();
                tacVu.fire();
                return null;
            });
            Button nut = tieuDiem(canh);
            assertEquals(man.getTen(), nut.getText());
            assertTrue(nut.getStyleClass().contains("dang-mo"));
            assertFalse(nut.isFocusVisible());
        }

        GiaoDienThu.chay(() -> {
            canh.getFocusOwner().fireEvent(new KeyEvent(
                    KeyEvent.KEY_PRESSED, "", "", KeyCode.TAB, false, false,
                    false, false));
            return null;
        });
        assertTrue(tieuDiem(canh).isFocusVisible());
    }

    /** Lượt chạy sau: các việc hẹn bằng runLater đã xong. */
    private static Button tieuDiem(Scene canh) throws Exception {
        GiaoDienThu.chay(() -> null);
        return GiaoDienThu.chay(() -> (Button) canh.getFocusOwner());
    }
}
