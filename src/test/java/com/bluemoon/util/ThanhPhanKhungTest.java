package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.javafx.scene.SceneHelper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javafx.geometry.BoundingBox;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Các thành phần dùng chung của khung liền: (?), bước, nhãn lọc. */
class ThanhPhanKhungTest {

    private static final Path VIEW =
            Path.of("src/main/resources/com/bluemoon/view");

    @AfterEach
    void dongCuaSo() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    private static Scene hien(javafx.scene.Parent goc) {
        Scene canh = new Scene(goc, 820, 580);
        canh.getStylesheets().add(HopThoai.duongDanCss());
        Stage cuaSo = new Stage();
        cuaSo.setScene(canh);
        cuaSo.show();
        goc.applyCss();
        goc.layout();
        return canh;
    }

    private static void nhan(NutGiaiThich nut, KeyCode phim) {
        for (var loai : List.of(KeyEvent.KEY_PRESSED,
                KeyEvent.KEY_RELEASED)) {
            nut.fireEvent(new KeyEvent(loai, "", "", phim, false, false,
                    false, false));
        }
    }

    @Test
    void nutGiaiThichMoDongBangChuotVaPhim() throws Exception {
        GiaoDienThu.chay(() -> {
            NutGiaiThich nut = new NutGiaiThich();
            nut.setTieuDe("Cách tính");
            nut.setNoiDung("Ý một.\n\nÝ hai.");
            hien(new StackPane(nut));
            nut.requestFocus();

            assertFalse(nut.dangMo());
            nut.fire();
            assertTrue(nut.dangMo());
            nut.fire();
            assertFalse(nut.dangMo());
            for (KeyCode phim : List.of(KeyCode.ENTER, KeyCode.SPACE)) {
                NutGiaiThich khac = new NutGiaiThich();
                hien(new StackPane(khac));
                khac.requestFocus();
                nhan(khac, phim);
                assertTrue(khac.dangMo(), phim.name());
                nhan(khac, KeyCode.ESCAPE);
                assertFalse(khac.dangMo(), phim.name() + " rồi Esc");
            }

            assertEquals(List.of("Ý một.", "Ý hai."), nut.cacY());
            assertEquals("Giải thích: Cách tính", nut.getAccessibleText());
            assertTrue(nut.getWidth() >= 28 && nut.getHeight() >= 28);
            return null;
        });
    }

    /** Bấm chuột mở hộp, nhấn Esc: phím làm nút có viền tiêu điểm. */
    @Test
    void nhanEscSauKhiBamChuotThiHopKhongMoLai() throws Exception {
        GiaoDienThu.chay(() -> {
            NutGiaiThich nut = new NutGiaiThich();
            nut.setNoiDung("Ý một.");
            Scene canh = hien(new StackPane(nut));
            nut.requestFocus();
            nut.fire();
            assertTrue(nut.dangMo());

            SceneHelper.processKeyEvent(canh, new KeyEvent(
                    KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false,
                    false, false, false));

            assertFalse(nut.dangMo());
            return null;
        });
    }

    /** Con trỏ ở ô tiền thì Esc vẫn tới nút Hủy của hộp thoại. */
    @Test
    void nhanEscTrongOTienThiBamNutHuy() throws Exception {
        GiaoDienThu.chay(() -> {
            TextField oTien = new TextField("342500");
            DinhDangTien.gan(oTien);
            Button nutHuy = new Button("Hủy");
            nutHuy.setCancelButton(true);
            int[] soLan = new int[1];
            nutHuy.setOnAction(e -> soLan[0]++);
            Scene canh = hien(new StackPane(oTien, nutHuy));
            oTien.requestFocus();

            SceneHelper.processKeyEvent(canh, new KeyEvent(
                    KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false,
                    false, false, false));

            assertEquals(1, soLan[0]);
            assertEquals("342.500", oTien.getText());
            return null;
        });
    }

    /** Hộp ở mép nào của cửa sổ cũng nằm trọn trong cửa sổ. */
    @Test
    void hopGiaiThichKhongTranKhoiCuaSo() {
        double cao = 200;
        for (double x : new double[] {0, 500, 1090}) {
            for (double y : new double[] {0, 300, 610}) {
                Point2D cho = HopGiaiThich.viTri(
                        new BoundingBox(x, y, 28, 28), HopGiaiThich.RONG,
                        cao, 1120, 645);
                String ten = x + "," + y;
                assertTrue(cho.getX() >= 0 && cho.getX()
                        + HopGiaiThich.RONG <= 1120, ten);
                assertTrue(cho.getY() >= 0 && cho.getY() + cao <= 645, ten);
            }
        }
    }

    /** Mỗi (?), (!) trong FXML có tiêu đề ngắn và không quá bốn ý. */
    @Test
    void moiHopCoTieuDeVaToiDaBonY() throws IOException {
        Pattern the = Pattern.compile("<NutGiaiThich[^>]*>");
        int so = 0;
        int luuY = 0;
        try (Stream<Path> cacTep = Files.list(VIEW)) {
            for (Path tep : cacTep.toList()) {
                Matcher m = the.matcher(Files.readString(tep));
                while (m.find()) {
                    so++;
                    luuY += m.group().contains("luuY=\"true\"") ? 1 : 0;
                    String nut = m.group();
                    String ten = tep.getFileName() + ": " + nut;
                    assertTrue(nut.matches(
                            "(?s).*tieuDe=\"[^\"]{3,40}\".*"), ten);
                    assertTrue(nut.split("&#10;").length
                            <= NutGiaiThich.SO_Y_TOI_DA, ten);
                }
            }
        }
        assertTrue(so > luuY && luuY > 0);
    }

    @Test
    void buocXongDangLamVaChuaToi() throws Exception {
        assertEquals(ThanhBuoc.TrangThai.XONG, ThanhBuoc.trangThai(1, 2));
        assertEquals(ThanhBuoc.TrangThai.DANG_LAM,
                ThanhBuoc.trangThai(2, 2));
        assertEquals(ThanhBuoc.TrangThai.CHUA_TOI,
                ThanhBuoc.trangThai(3, 2));
    }

    @Test
    void nhanLocKemSoLuongVaLuonConMotNhan() throws Exception {
        GiaoDienThu.chay(() -> {
            NhanLoc loc = new NhanLoc();
            loc.setCacNhan("Tất cả|Có lỗi");
            hien(new StackPane(loc));
            loc.datSo(5, 2);
            ToggleButton dau = (ToggleButton) loc.getChildren().get(0);
            ToggleButton sau = (ToggleButton) loc.getChildren().get(1);

            assertEquals("Có lỗi  2", sau.getText());
            assertTrue(dau.isSelected());
            sau.fire();
            assertEquals(1, loc.getDangChon());
            sau.fire();
            assertTrue(sau.isSelected());
            assertEquals(1, loc.getDangChon());
            return null;
        });
    }

    @Test
    void chiaDoiDungCanhNhauKhiRongXepDocKhiHep() throws Exception {
        GiaoDienThu.chay(() -> {
            Region danhSach = new Region();
            danhSach.setPrefSize(300, 100);
            Region chiTiet = new Region();
            chiTiet.setPrefSize(300, 100);
            ChiaDoi chia = new ChiaDoi();
            chia.getChildren().addAll(danhSach, chiTiet);
            for (double rong : new double[] {ChiaDoi.NGUONG, 700}) {
                chia.resize(rong, 400);
                chia.layout();
                boolean canhNhau = rong >= ChiaDoi.NGUONG;
                assertEquals(canhNhau, chia.isHaiCot());
                assertEquals(canhNhau, chiTiet.getLayoutX() > 0);
                assertEquals(canhNhau, chiTiet.getLayoutY() == 0);
            }
            return null;
        });
    }
}
