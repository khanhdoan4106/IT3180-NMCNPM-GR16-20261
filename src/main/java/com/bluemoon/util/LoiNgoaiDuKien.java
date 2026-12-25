package com.bluemoon.util;

import com.bluemoon.dao.LoiCsdl;
import java.util.Optional;
import java.util.function.Consumer;
import javafx.application.Platform;

/**
 * Báo lỗi không nơi nào bắt, thay vì chỉ ghi ra cửa sổ dòng lệnh. Nhiều lỗi
 * liên tiếp chỉ hiện một hộp.
 */
public final class LoiNgoaiDuKien {

    static final String CAU = "Đã xảy ra lỗi ngoài dự kiến. Vui lòng thử lại. "
            + "Nếu vẫn lỗi, vui lòng liên hệ Quản trị viên.";

    private static final String GOI_UNG_DUNG = "com.bluemoon.";

    private static boolean dangHien;
    private static String chiTiet = "";

    private LoiNgoaiDuKien() {
    }

    /**
     * Hiện hộp báo; đang có hộp thì bỏ qua. Gọi trên luồng giao diện.
     *
     * @param loi lỗi không nơi nào bắt
     */
    public static void bao(Throwable loi) {
        // Chờ lượt sau: lỗi có thể xảy ra lúc đang vẽ, khi đó chưa mở được
        // hộp thoại.
        bao(loi, Platform::runLater,
                () -> HopThoai.baoLoi("Đã xảy ra lỗi", CAU));
    }

    static void bao(Throwable loi, Consumer<Runnable> luotSau,
            Runnable hienHop) {
        if (dangHien) {
            return;
        }
        dangHien = true;
        chiTiet = moTa(loi);
        luotSau.accept(() -> {
            try {
                hienHop.run();
            } finally {
                dangHien = false;
            }
        });
    }

    /**
     * Phần kỹ thuật của câu báo đang hiện: lỗi này hoặc lỗi CSDL.
     *
     * @param cau câu đang hiện, có thể {@code null}
     * @return chi tiết, rỗng khi câu không phải câu báo lỗi
     */
    static Optional<String> chiTietCua(String cau) {
        return CAU.equals(cau) ? Optional.of(chiTiet)
                : LoiCsdl.chiTietCua(cau);
    }

    /**
     * Loại lỗi gốc và chỗ xảy ra trong mã. Không lấy câu của lỗi vì câu đó
     * có thể mang dữ liệu cư dân hay thông tin kết nối.
     */
    static String moTa(Throwable loi) {
        Throwable goc = loi;
        while (goc.getCause() != null && goc.getCause() != goc) {
            goc = goc.getCause();
        }
        for (StackTraceElement dong : goc.getStackTrace()) {
            if (dong.getClassName().startsWith(GOI_UNG_DUNG)) {
                return goc.getClass().getSimpleName() + " tại "
                        + dong.getClassName().substring(
                                GOI_UNG_DUNG.length())
                        + "." + dong.getMethodName() + ", dòng "
                        + dong.getLineNumber() + ".";
            }
        }
        return goc.getClass().getSimpleName() + ".";
    }
}
