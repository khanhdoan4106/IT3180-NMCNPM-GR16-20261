package com.bluemoon.util;

import java.math.BigDecimal;
import java.text.Collator;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * So sánh hai ô của bảng theo giá trị, không theo chữ: số (tiền, đơn giá,
 * diện tích, số xe, số đếm), ngày, giờ và tháng. Ô trống luôn xếp cuối, dù
 * cột đang xếp tăng hay giảm. Các ô trong một cột khác loại thì số đứng
 * trước, rồi tới ngày, rồi tới chữ.
 */
final class SoSanhO implements Comparator<Object> {

    /** Chữ hiện thay cho ô không có giá trị. */
    private static final String KHONG_CO = "–";

    /** "1.200.000 đ", "7.000 đ/m²", "-50.000 đ", "68,50 m²", "3 tháng". */
    private static final Pattern SO = Pattern.compile(
            "([-−]?)(\\d{1,3}(?:\\.\\d{3})+|\\d+)(?:,(\\d+))?"
            + "(?:\\s*(?:đ(?:/\\S+)?|m²|xe|tháng|%))?");

    /**
     * "05/09/2026", có thể kèm " 09:00", " 09:00:30" hoặc phần chữ sau gạch
     * ngang như " – Quá hạn" ({@link Ngay#hanNopMotDong}).
     */
    private static final Pattern NGAY = Pattern.compile(
            "(\\d{1,2})/(\\d{1,2})/(\\d{4})"
            + "(?: (\\d{1,2}):(\\d{2})(?::(\\d{2}))?)?(?:\\s+–\\s.*)?");

    /** "12/2026". */
    private static final Pattern THANG = Pattern.compile(
            "(\\d{1,2})/(\\d{4})");

    /** "A0101", "12/GTT": có chữ số và không có chữ thường. */
    private static final Pattern MA = Pattern.compile(
            "\\P{Ll}*\\d\\P{Ll}*");

    /** Phân biệt chữ cái và dấu thanh, không phân biệt hoa thường. */
    private static final Collator CHU_VIET =
            Collator.getInstance(Locale.of("vi", "VN"));

    static {
        CHU_VIET.setStrength(Collator.SECONDARY);
    }

    private enum Loai { SO, NGAY, CHU }

    private record GiaTri(Loai loai, BigDecimal so, String chu) {
    }

    private final BooleanSupplier xepGiam;

    /**
     * Tạo bộ so sánh cho một cột.
     *
     * @param xepGiam cột có đang xếp giảm dần không; JavaFX đảo kết quả so
     *        sánh khi xếp giảm nên cần biết để ô trống vẫn ở cuối
     */
    SoSanhO(BooleanSupplier xepGiam) {
        this.xepGiam = xepGiam;
    }

    @Override
    public int compare(Object a, Object b) {
        boolean trongA = trong(a);
        boolean trongB = trong(b);
        if (trongA || trongB) {
            if (trongA && trongB) {
                return 0;
            }
            return trongA != xepGiam.getAsBoolean() ? 1 : -1;
        }
        if (a instanceof String chuA && b instanceof String chuB) {
            return soSanh(doc(chuA), doc(chuB));
        }
        return macDinh(a, b);
    }

    private static int soSanh(GiaTri a, GiaTri b) {
        int kq = a.loai().compareTo(b.loai());
        if (kq == 0 && a.loai() != Loai.CHU) {
            kq = a.so().compareTo(b.so());
        }
        if (kq != 0) {
            return kq;
        }
        return a.loai() == Loai.CHU ? soSanhChu(a.chu(), b.chu())
                : a.chu().compareTo(b.chu());
    }

    /**
     * So theo bảng chữ cái tiếng Việt, từng từ một: bộ so của Java bỏ qua
     * dấu cách khi so cả câu, nên "Hoàng An" sẽ đứng trước "Hoa Zung".
     */
    private static int soSanhChu(String a, String b) {
        String[] tuA = dungSan(a).split("\\s+");
        String[] tuB = dungSan(b).split("\\s+");
        for (int i = 0; i < Math.min(tuA.length, tuB.length); i++) {
            int kq = soSanhTu(tuA[i], tuB[i]);
            if (kq != 0) {
                return kq;
            }
        }
        int kq = Integer.compare(tuA.length, tuB.length);
        return kq != 0 ? kq : a.compareTo(b);
    }

    /** Mã (mã căn hộ, số giấy) đứng trước chữ, xếp theo ký tự. */
    private static int soSanhTu(String a, String b) {
        boolean maA = MA.matcher(a).matches();
        boolean maB = MA.matcher(b).matches();
        if (maA != maB) {
            return maA ? -1 : 1;
        }
        return maA ? a.compareTo(b) : CHU_VIET.compare(a, b);
    }

    private static String dungSan(String chu) {
        return Normalizer.normalize(chu, Normalizer.Form.NFC);
    }

    @SuppressWarnings("unchecked")
    private static int macDinh(Object a, Object b) {
        if (a instanceof Comparable<?> soDuoc
                && a.getClass() == b.getClass()) {
            return ((Comparable<Object>) soDuoc).compareTo(b);
        }
        return a.toString().compareTo(b.toString());
    }

    private static boolean trong(Object o) {
        return o == null || o instanceof String chu
                && (chu.isBlank() || chu.strip().equals(KHONG_CO));
    }

    private static GiaTri doc(String chu) {
        String gon = chu.strip();
        Matcher m = SO.matcher(gon);
        if (m.matches()) {
            BigDecimal so = new BigDecimal(m.group(2).replace(".", "")
                    + (m.group(3) == null ? "" : "." + m.group(3)));
            return new GiaTri(Loai.SO,
                    m.group(1).isEmpty() ? so : so.negate(), gon);
        }
        m = NGAY.matcher(gon);
        if (m.matches()) {
            return moc(gon, m.group(3), m.group(2), m.group(1), m.group(4),
                    m.group(5), m.group(6));
        }
        m = THANG.matcher(gon);
        if (m.matches()) {
            return moc(gon, m.group(2), m.group(1), null, null, null, null);
        }
        return new GiaTri(Loai.CHU, null, gon);
    }

    /** Ghép năm, tháng, ngày, giờ, phút, giây thành một số để so sánh. */
    private static GiaTri moc(String chu, String... phan) {
        long tong = 0;
        for (String p : phan) {
            tong = tong * 100 + (p == null ? 0 : Long.parseLong(p));
        }
        return new GiaTri(Loai.NGAY, BigDecimal.valueOf(tong), chu);
    }
}
