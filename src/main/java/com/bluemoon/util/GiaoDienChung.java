package com.bluemoon.util;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;

/**
 * Quy tắc giao diện dùng chung (ui.md) áp cho cả một màn hình vừa nạp,
 * để không phải gọi riêng ở từng controller: bảng theo
 * {@link CotBang#chuanHoa}, lưới form ba cột theo {@link LuoiForm}.
 */
public final class GiaoDienChung {

    /** Lớp CSS của lưới form. */
    private static final String LOP_LUOI_FORM = "luoi-form";

    private GiaoDienChung() {
    }

    /**
     * Chạy {@code viec} khi nhấp đúp vào một dòng có dữ liệu của bảng; nhấp
     * đúp tiêu đề cột hay phần trống thì không.
     *
     * @param bang bảng
     * @param viec việc cần làm với dòng đang chọn
     */
    public static void khiNhapDupDong(TableView<?> bang, Runnable viec) {
        bang.setOnMouseClicked(suKien -> {
            if (suKien.getClickCount() != 2
                    || suKien.getButton() != MouseButton.PRIMARY) {
                return;
            }
            Node nut = suKien.getPickResult().getIntersectedNode();
            while (nut != null && !(nut instanceof TableRow<?>)) {
                nut = nut.getParent();
            }
            if (nut instanceof TableRow<?> dong && !dong.isEmpty()) {
                viec.run();
            }
        });
    }

    /**
     * Áp quy tắc chung cho mọi nút trong cây, kể cả nội dung khung cuộn và
     * các tab (chưa nằm trong cây con khi chưa hiện).
     *
     * @param goc nút gốc của màn hình
     */
    public static void apDung(Node goc) {
        if (goc == null) {
            return;
        }
        if (goc instanceof TableView<?> bang) {
            CotBang.chuanHoa(bang);
        } else if (goc instanceof GridPane luoi
                && luoi.getStyleClass().contains(LOP_LUOI_FORM)
                && luoi.getColumnConstraints().size() == LuoiForm.SO_COT_RONG) {
            LuoiForm.gan(luoi);
        }
        if (goc instanceof ScrollPane cuon) {
            apDung(cuon.getContent());
        } else if (goc instanceof TabPane cacTab) {
            for (Tab tab : cacTab.getTabs()) {
                apDung(tab.getContent());
            }
        } else if (goc instanceof Parent cha) {
            for (Node con : cha.getChildrenUnmodifiable()) {
                apDung(con);
            }
        }
    }
}
