package com.bluemoon.controller;

import com.bluemoon.util.HopThoai;
import com.bluemoon.util.TimKiem;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import javafx.scene.Node;
import javafx.stage.FileChooser;

/** Hỏi nơi lưu, ghi tệp Excel rồi báo kết quả; dùng chung các màn. */
final class LuuExcel {

    /** Việc ghi tệp. */
    interface Ghi {

        /**
         * Ghi tệp Excel.
         *
         * @param tep nơi lưu
         * @throws IOException khi không ghi được
         */
        void vao(Path tep) throws IOException;
    }

    private LuuExcel() {
    }

    /**
     * Hỏi nơi lưu rồi ghi tệp; người dùng hủy thì không làm gì.
     *
     * @param nut một nút trên màn đang mở
     * @param tenTep tên tệp gợi ý, chưa có đuôi
     * @param cauXong tiêu đề hộp báo khi lưu xong
     * @param ghi việc ghi tệp
     */
    static void luu(Node nut, String tenTep, String cauXong, Ghi ghi) {
        FileChooser chonTep = new FileChooser();
        chonTep.setTitle("Lưu tệp Excel");
        chonTep.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Tệp Excel (*.xlsx)", "*.xlsx"));
        chonTep.setInitialFileName(tenTep + ".xlsx");
        File tep = chonTep.showSaveDialog(nut.getScene().getWindow());
        if (tep == null) {
            return;
        }
        try {
            ghi.vao(tep.toPath());
            HopThoai.baoDaLuuTep(cauXong, tep.toPath());
        } catch (IOException | IllegalArgumentException loi) {
            HopThoai.baoLoi("Không thể lưu tệp",
                    "Không lưu được tệp Excel. Hãy đóng tệp nếu đang mở "
                            + "trong Excel rồi thử lại.");
        }
    }

    /**
     * Tên dùng được trong tên tệp, vd "Quỹ vì biển đảo" thành
     * "quy-vi-bien-dao".
     *
     * @param ten tên có dấu
     * @return chữ thường không dấu, nối bằng gạch ngang
     */
    static String tenTep(String ten) {
        return TimKiem.boDau(ten).replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
