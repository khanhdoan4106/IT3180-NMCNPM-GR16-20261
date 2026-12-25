package com.bluemoon.util;

import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Node;

/**
 * Gửi các trang tới máy in, dùng chung cho biên lai, thông báo phí và báo
 * cáo nhân khẩu.
 */
public final class InAn {

    /**
     * Câu báo khi chưa in được. JavaFX trả về cùng một kết quả khi người
     * dùng bấm Hủy và khi máy in hỏng, nên câu này đúng cho cả hai.
     */
    public static final String CHUA_IN_DUOC = "Chưa in được. Vui lòng kiểm tra "
            + "máy in rồi thử lại, hoặc bỏ qua thông báo này nếu bạn đã hủy "
            + "lệnh in.";

    private InAn() {
    }

    /**
     * Gửi mọi trang rồi kết thúc lệnh in.
     *
     * @param congViec lệnh in người dùng đã chọn máy in
     * @param khoGiay khổ giấy
     * @param cacTrang các trang theo thứ tự
     * @return {@code false} khi chưa in được; lệnh in đã được bỏ
     */
    public static boolean gui(PrinterJob congViec, PageLayout khoGiay,
            List<? extends Node> cacTrang) {
        return gui(cacTrang, t -> congViec.printPage(khoGiay, t),
                congViec::endJob, congViec::cancelJob);
    }

    /**
     * Báo khi {@link #gui} trả về {@code false}. Máy in ra tệp chỉ dừng khi
     * người dùng bấm Hủy ở hộp lưu của Windows, nên không báo gì.
     *
     * @param congViec lệnh in chưa in được
     * @param baoLoi nơi hiện câu báo
     */
    public static void baoChuaIn(PrinterJob congViec,
            Consumer<String> baoLoi) {
        if (!inRaTep(congViec.getPrinter().getName())) {
            baoLoi.accept(CHUA_IN_DUOC);
        }
    }

    /** Vd "Microsoft Print to PDF", "Microsoft XPS Document Writer". */
    static boolean inRaTep(String tenMayIn) {
        String ten = tenMayIn.toLowerCase(Locale.ROOT);
        return ten.contains("pdf") || ten.contains("xps");
    }

    /** Phần không phụ thuộc máy in, tách ra để kiểm thử. */
    static <T> boolean gui(List<T> cacTrang, Predicate<T> inTrang,
            BooleanSupplier ketThuc, Runnable bo) {
        for (T trang : cacTrang) {
            if (!inTrang.test(trang)) {
                bo.run();
                return false;
            }
        }
        if (!ketThuc.getAsBoolean()) {
            bo.run();
            return false;
        }
        return true;
    }
}
