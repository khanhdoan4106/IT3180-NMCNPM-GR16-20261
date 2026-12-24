package com.bluemoon.util;

import com.bluemoon.model.DotCuTru;
import com.bluemoon.service.NoDongService;
import com.bluemoon.util.NhanTrangThai.Kieu;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import javafx.scene.Node;

/**
 * Ngưỡng đổi số liệu thành ý nghĩa màu (ui.md, "Ý nghĩa của màu"): xanh lá
 * là đã thu, hoàn thành; cam là trễ, chưa đủ, sắp hết hạn; đỏ là quá hạn,
 * nợ lâu; xanh dương là thông tin chung; xám là không áp dụng. Mọi màn hỏi
 * ở đây, không tự đặt ngưỡng.
 */
public final class MucDo {

    private static final int DU = 100;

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
     * Tổng tiền các hộ còn nợ.
     *
     * @param tong tổng còn nợ
     * @param soHoNoLau số hộ nợ từ 3 tháng
     * @return 0 đồng là đủ, có hộ nợ lâu thì đỏ, còn lại cam
     */
    public static Kieu conNo(BigDecimal tong, int soHoNoLau) {
        return tong.signum() <= 0 ? Kieu.TOT
                : soHoNoLau > 0 ? Kieu.XAU : Kieu.CANH_BAO;
    }

    /**
     * Số ngày còn lại của một đợt tạm trú, tạm vắng.
     *
     * @param soNgay số ngày tới ngày kết thúc, âm khi đã qua
     * @return 0–7 ngày cam, nhiều hơn là còn hiệu lực, đã qua thì xám
     */
    public static Kieu conNgay(long soNgay) {
        return soNgay < 0 ? Kieu.TRUNG_TINH
                : soNgay <= DotCuTru.SO_NGAY_SAP_HET ? Kieu.CANH_BAO
                : Kieu.TOT;
    }

    /**
     * Tỷ lệ đã thu. Thu một phần khi chưa tới hạn chưa phải là xấu.
     *
     * @param phanTram tỷ lệ đã làm tròn xuống
     * @param quaHan đã qua hạn nộp
     * @return đủ 100% xanh lá; chưa đủ thì cam khi quá hạn, xanh dương khi
     *         chưa tới hạn
     */
    public static Kieu tyLe(int phanTram, boolean quaHan) {
        return phanTram >= DU ? Kieu.TOT
                : quaHan ? Kieu.CANH_BAO : Kieu.THONG_TIN;
    }

    /**
     * Hạn nộp của một khoản chưa đóng.
     *
     * @param han ngày cuối còn nộp đúng hạn
     * @param ngay ngày xem
     * @return quá hạn đỏ, còn 0–7 ngày cam, còn lại xanh dương
     */
    public static Kieu hanNop(LocalDate han, LocalDate ngay) {
        long con = ChronoUnit.DAYS.between(ngay, han);
        return con < 0 ? Kieu.XAU
                : con <= DotCuTru.SO_NGAY_SAP_HET ? Kieu.CANH_BAO
                : Kieu.THONG_TIN;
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
     * Tô một thẻ, một ô của dải số theo ý nghĩa, thay ý nghĩa cũ.
     *
     * @param nut thẻ hoặc ô số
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
