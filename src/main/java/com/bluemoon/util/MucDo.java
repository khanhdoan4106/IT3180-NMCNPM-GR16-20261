package com.bluemoon.util;

import com.bluemoon.service.NoDongService;
import com.bluemoon.util.NhanTrangThai.Kieu;
import java.time.LocalDate;
import java.time.YearMonth;
import javafx.scene.Node;

/**
 * Ngưỡng đổi số liệu thành màu (ui.md, "Ý nghĩa của màu"). Mọi màn hỏi ở
 * đây, không tự đặt ngưỡng.
 */
public final class MucDo {

    private MucDo() {
    }

    /**
     * Số tháng hộ còn nợ.
     *
     * @param soThang số tháng đã chốt chưa đóng đủ
     * @return 0 là đủ, 1–2 cam, từ 3 tháng đỏ
     */
    public static Kieu noThang(int soThang) {
        return soThang <= 0 ? Kieu.TOT
                : soThang < NoDongService.SO_THANG_NO_TOI_THIEU
                        ? Kieu.CANH_BAO : Kieu.XAU;
    }

    /**
     * Khoản của một tháng nộp đúng hạn tới hết tháng đó.
     *
     * @param thang tháng của khoản
     * @param ngay ngày xem
     * @return đã qua hạn nộp
     */
    public static boolean quaHan(YearMonth thang, LocalDate ngay) {
        return thang.isBefore(YearMonth.from(ngay));
    }

    /**
     * Đặt ý nghĩa cho một số hoặc một ô của dải số, thay ý nghĩa cũ.
     *
     * @param nut nhãn số hoặc ô số
     * @param kieu ý nghĩa
     */
    public static void dat(Node nut, Kieu kieu) {
        for (Kieu k : Kieu.values()) {
            nut.getStyleClass().remove(lop(k));
        }
        nut.getStyleClass().add(lop(kieu));
    }

    /**
     * Lớp CSS khai báo màu của một ý nghĩa.
     *
     * @param kieu ý nghĩa
     * @return vd "y-canh-bao"
     */
    public static String lop(Kieu kieu) {
        return "y-" + kieu.getLop();
    }
}
