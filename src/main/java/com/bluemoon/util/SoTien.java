package com.bluemoon.util;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Đọc số tiền người dùng gõ vào ô nhập (docs/design/ui.md): số nguyên
 * đồng, không có phần lẻ; được viết dấu chấm ngăn cách hàng nghìn nhưng
 * mỗi nhóm sau dấu chấm phải đủ 3 chữ số (10.500, 1.250.000), hoặc viết
 * liền (10500). Dùng chung cho mọi ô tiền: số tiền đóng góp, đơn giá, số
 * tiền cố định của khoản thu.
 */
public final class SoTien {

    /** Câu báo dưới ô khi số tiền sai định dạng. */
    public static final String SAI_DINH_DANG =
            "Số tiền ghi theo đồng, ví dụ 10.500 hoặc 10500.";

    /** Số chữ số tối đa, khớp cột tiền DECIMAL(14, 2) trong schema.sql. */
    public static final int CHU_SO_TOI_DA = 12;

    /**
     * Viết liền: 0 hoặc không có số 0 ở đầu. Có dấu chấm: nhóm đầu 1–3
     * chữ số, các nhóm sau đủ 3 chữ số; tổng tối đa 12 chữ số.
     */
    private static final Pattern DUNG_DANG = Pattern.compile(
            "0|[1-9]\\d{0,11}|[1-9]\\d{0,2}(\\.\\d{3}){1,3}");

    private SoTien() {
    }

    /**
     * Viết số tiền như khi gõ vào ô: dấu chấm ngăn cách hàng nghìn, không
     * kèm đơn vị, vd 50000 thành "50.000".
     *
     * @param soTien số tiền (đồng)
     * @return chuỗi đọc lại được bằng {@link #doc}
     */
    public static String dinhDang(BigDecimal soTien) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f", soTien);
    }

    /**
     * Viết số tiền kèm đơn vị để hiển thị, vd 50000 thành "50.000 đ".
     *
     * @param soTien số tiền (đồng)
     * @return số có dấu chấm ngăn cách hàng nghìn và " đ"
     */
    public static String dinhDangDong(BigDecimal soTien) {
        return dinhDang(soTien) + " đ";
    }

    /**
     * Đọc số tiền, bỏ khoảng trắng hai đầu.
     *
     * @param chuoi chữ trong ô nhập
     * @return số tiền (đồng), hoặc {@code null} khi trống hay sai định dạng
     */
    public static BigDecimal doc(String chuoi) {
        if (chuoi == null) {
            return null;
        }
        String gon = chuoi.strip();
        if (!DUNG_DANG.matcher(gon).matches()) {
            return null;
        }
        return new BigDecimal(gon.replace(".", ""));
    }
}
