package com.bluemoon.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Đọc số tiền nguyên đồng thành chữ tiếng Việt để in biên lai. */
public final class SoTienBangChu {

    private static final String[] CHU_SO = {
        "không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy",
        "tám", "chín"
    };
    private static final String[] TEN_NHOM = {"", "nghìn", "triệu", "tỷ"};

    private SoTienBangChu() {
    }

    /**
     * Đọc số tiền không âm, tối đa 12 chữ số.
     *
     * @param soTien số tiền nguyên đồng
     * @return số tiền bằng chữ, kết thúc bằng "đồng"
     */
    public static String doc(BigDecimal soTien) {
        if (soTien == null || soTien.signum() < 0
                || soTien.stripTrailingZeros().scale() > 0
                || soTien.compareTo(new BigDecimal("999999999999")) > 0) {
            throw new IllegalArgumentException(
                    "Số tiền cần đọc phải là số nguyên từ 0 đến "
                            + "999.999.999.999.");
        }
        long giaTri = soTien.longValueExact();
        if (giaTri == 0) {
            return "Không đồng";
        }
        int[] cacNhomSo = new int[TEN_NHOM.length];
        for (int bac = 0; bac < cacNhomSo.length; bac++) {
            cacNhomSo[bac] = (int) (giaTri % 1000);
            giaTri /= 1000;
        }
        List<String> cacNhom = new ArrayList<>();
        for (int bac = cacNhomSo.length - 1; bac >= 0; bac--) {
            int nhom = cacNhomSo[bac];
            if (nhom > 0) {
                boolean docDayDu = !cacNhom.isEmpty();
                String ten = docNhom(nhom, docDayDu);
                if (!TEN_NHOM[bac].isEmpty()) {
                    ten += " " + TEN_NHOM[bac];
                }
                cacNhom.add(ten);
            }
        }
        String ketQua = String.join(" ", cacNhom) + " đồng";
        return Character.toUpperCase(ketQua.charAt(0))
                + ketQua.substring(1);
    }

    private static String docNhom(int so, boolean docDayDu) {
        int tram = so / 100;
        int chuc = so / 10 % 10;
        int donVi = so % 10;
        List<String> tu = new ArrayList<>();
        if (tram > 0 || docDayDu) {
            tu.add(CHU_SO[tram]);
            tu.add("trăm");
        }
        if (chuc == 0 && donVi > 0) {
            if (tram > 0 || docDayDu) {
                tu.add("lẻ");
            }
            tu.add(CHU_SO[donVi]);
        } else if (chuc == 1) {
            tu.add("mười");
            if (donVi > 0) {
                tu.add(donVi == 5 ? "lăm" : CHU_SO[donVi]);
            }
        } else if (chuc > 1) {
            tu.add(CHU_SO[chuc]);
            tu.add("mươi");
            if (donVi > 0) {
                tu.add(switch (donVi) {
                    case 1 -> "mốt";
                    case 4 -> "tư";
                    case 5 -> "lăm";
                    default -> CHU_SO[donVi];
                });
            }
        }
        return String.join(" ", tu);
    }
}
