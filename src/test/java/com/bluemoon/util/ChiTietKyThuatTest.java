package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.controller.DangNhapController;
import com.bluemoon.dao.LoaiLoiCsdl;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.junit.jupiter.api.Test;

/** Mục "Chi tiết kỹ thuật" thu gọn dưới câu báo lỗi CSDL. */
class ChiTietKyThuatTest {

    @Test
    void thuGonLucDauBamMoiHienVaBoDiKhiDoiCau() throws Exception {
        GiaoDienThu.chay(() -> {
            Label nhan = new Label();
            GiaoDienChung.apDung(nhan);
            assertNull(nhan.getGraphic());

            LoaiLoiCsdl loai = LoaiLoiCsdl.KHONG_TOI_MAY_CHU;
            nhan.setText("Phiếu chưa lưu. " + loai.thongDiep());
            VBox khoi = (VBox) nhan.getGraphic();
            Hyperlink nut = (Hyperlink) khoi.getChildren().get(0);
            assertEquals(1, khoi.getChildren().size());
            assertEquals(ChiTietKyThuat.MO, nut.getText());

            nut.fire();
            assertTrue(((Text) khoi.getChildren().get(1)).getText()
                    .startsWith(loai.chiTiet()));
            assertEquals(ChiTietKyThuat.THU, nut.getText());
            nut.fire();
            assertEquals(1, khoi.getChildren().size());

            nhan.setText("Vui lòng nhập biển số.");
            assertNull(nhan.getGraphic());
            return null;
        });
    }

    /** Cửa sổ nhỏ nhất, mở chi tiết: khung không đè dòng phiên bản. */
    @Test
    void manDangNhapDuChoChoMoiCauLoi() throws Exception {
        GiaoDienThu.chay(() -> {
            Map<String, Object> man = GiaoDienThu.moMan(
                    "dang-nhap.fxml", new DangNhapController());
            Label thongBao = (Label) man.get("thongBao");
            Label phienBan = (Label) man.get("phienBan");
            Parent goc = thongBao.getScene().getRoot();
            thongBao.setVisible(true);
            goc.resize(1106, 608);
            for (LoaiLoiCsdl loai : LoaiLoiCsdl.values()) {
                thongBao.setText(loai.thongDiep());
                VBox khoi = (VBox) thongBao.getGraphic();
                ((Hyperlink) khoi.getChildren().get(0)).fire();
                goc.applyCss();
                goc.layout();
                goc.layout();
                double day = duoi(thongBao.getParent());
                double tren = phienBan.localToScene(
                        phienBan.getLayoutBounds()).getMinY();
                assertTrue(tren >= day, loai + ": khung tới " + day
                        + ", phiên bản từ " + tren);
            }
            GiaoDienThu.dongHet();
            return null;
        });
    }

    private static double duoi(Node o) {
        return o.localToScene(o.getLayoutBounds()).getMaxY();
    }
}
