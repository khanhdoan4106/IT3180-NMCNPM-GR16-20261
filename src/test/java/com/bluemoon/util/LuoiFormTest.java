package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import javafx.scene.Node;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

/** Lưới form ba cột, hẹp thì hai cột (ui.md). */
class LuoiFormTest {

    @Test
    void duRongThiBaCotHepThiHaiCot() {
        assertEquals(3, LuoiForm.soCot(1030));
        assertEquals(3, LuoiForm.soCot(LuoiForm.NGUONG_HAI_COT));
        assertEquals(2, LuoiForm.soCot(899));
        assertEquals(2, LuoiForm.soCot(710));
    }

    @Test
    void chuaBietBeRongThiBaCot() {
        assertEquals(3, LuoiForm.soCot(0));
    }

    @Test
    void xepLaiGiuThuTuDoc() {
        GridPane luoi = new GridPane();
        Pane[] o = new Pane[5];
        for (int i = 0; i < o.length; i++) {
            o[i] = new Pane();
        }
        // Thêm lộn thứ tự để kiểm tra sắp theo hàng rồi cột.
        luoi.add(o[4], 1, 1);
        luoi.add(o[0], 0, 0);
        luoi.add(o[2], 2, 0);
        luoi.add(o[1], 1, 0);
        luoi.add(o[3], 0, 1);

        List<Node> theoThuTu = LuoiForm.theoThuTuDoc(luoi);
        assertEquals(List.of(o[0], o[1], o[2], o[3], o[4]), theoThuTu);

        LuoiForm.xep(luoi, theoThuTu, 2);
        assertEquals(2, luoi.getColumnConstraints().size());
        for (ColumnConstraints cot : luoi.getColumnConstraints()) {
            assertEquals(50.0, cot.getPercentWidth(), 1e-9);
        }
        int[][] viTri = {{0, 0}, {0, 1}, {1, 0}, {1, 1}, {2, 0}};
        for (int i = 0; i < o.length; i++) {
            Node oi = o[i];
            assertEquals(viTri[i][0], GridPane.getRowIndex(oi), "hàng " + i);
            assertEquals(viTri[i][1], GridPane.getColumnIndex(oi), "cột " + i);
        }

        LuoiForm.xep(luoi, theoThuTu, 3);
        assertEquals(3, luoi.getColumnConstraints().size());
        assertEquals(1, GridPane.getRowIndex(o[3]));
        assertEquals(0, GridPane.getColumnIndex(o[3]));
    }

    @Test
    void oBiAnThiCacOSauDonLen() {
        GridPane luoi = new GridPane();
        Pane[] o = new Pane[5];
        for (int i = 0; i < o.length; i++) {
            o[i] = new Pane();
            luoi.add(o[i], i % 3, i / 3);
        }
        LuoiForm.gan(luoi);

        o[1].setManaged(false);
        assertEquals(1, GridPane.getColumnIndex(o[2]));
        assertEquals(2, GridPane.getColumnIndex(o[3]));
        assertEquals(1, GridPane.getRowIndex(o[4]));
        assertEquals(0, GridPane.getColumnIndex(o[4]));

        o[1].setManaged(true);
        assertEquals(1, GridPane.getColumnIndex(o[1]));
        assertEquals(2, GridPane.getColumnIndex(o[2]));
        assertEquals(1, GridPane.getColumnIndex(o[4]));
    }
}
