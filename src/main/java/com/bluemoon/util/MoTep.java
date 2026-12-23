package com.bluemoon.util;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javafx.application.Platform;

/**
 * Mở tệp vừa xuất hoặc thư mục chứa tệp bằng chương trình mặc định của
 * máy. Chạy ở luồng riêng vì Windows có thể chờ lâu.
 */
final class MoTep {

    static final String LOI_MO_TEP = "Máy này không mở được tệp. Tệp vẫn "
            + "đã lưu; hãy bấm “Mở thư mục” rồi mở tệp bằng Excel.";
    static final String LOI_MO_THU_MUC = "Máy này không mở được thư mục. "
            + "Tệp vẫn đã lưu ở đường dẫn trên.";

    static final String LOI_KHONG_THAY = "Không thấy ở đường dẫn trên nữa, "
            + "có thể vừa bị đổi tên hoặc xóa. Hãy xuất lại.";

    private static final System.Logger NHAT_KY =
            System.getLogger(MoTep.class.getName());

    private MoTep() {
    }

    /**
     * Mở một tệp hoặc thư mục.
     *
     * @param cai tệp hoặc thư mục
     * @param khiLoi việc làm ở luồng giao diện khi không mở được
     */
    static void mo(Path cai, Runnable khiLoi) {
        Thread luong = new Thread(() -> {
            if (!moDuoc(cai)) {
                Platform.runLater(khiLoi);
            }
        }, "mo-tep");
        luong.setDaemon(true);
        luong.start();
    }

    /**
     * Mở và chờ xong.
     *
     * @return {@code false} khi tệp không còn hoặc máy không mở được
     */
    static boolean moDuoc(Path cai) {
        try {
            if (!Files.exists(cai) || !Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(
                            Desktop.Action.OPEN)) {
                return false;
            }
            Desktop.getDesktop().open(cai.toFile());
            return true;
        } catch (IOException | RuntimeException | LinkageError loi) {
            NHAT_KY.log(System.Logger.Level.WARNING, "Không mở được " + cai,
                    loi);
            return false;
        }
    }
}
