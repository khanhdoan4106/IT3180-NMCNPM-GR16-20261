package com.bluemoon.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Gom các trường đã đổi thành nội dung nhật ký "trường: cũ → mới; ...".
 * Giá trị trống ghi "(trống)" (docs/design/nhat-ky-thao-tac.md).
 */
final class NoiDungThayDoi {

    /** Cột nhat_ky.noi_dung là VARCHAR(1000). */
    private static final int TOI_DA = 1000;

    /** Độ dài mỗi giá trị khi cả nội dung quá {@link #TOI_DA}. */
    private static final int GIA_TRI_RUT_GON = 40;

    private record Muc(String truong, String cu, String moi) {
        String viet(int daiToiDa) {
            return truong + ": " + rutGon(cu, daiToiDa) + " → "
                    + rutGon(moi, daiToiDa);
        }
    }

    private final List<Muc> cacMuc = new ArrayList<>();

    /**
     * Ghi nhận một trường, bỏ qua nếu giá trị không đổi.
     *
     * @param truong tên trường hiện cho người dùng
     * @param cu giá trị cũ, {@code null} hoặc rỗng khi trống
     * @param moi giá trị mới
     * @return chính đối tượng này
     */
    NoiDungThayDoi them(String truong, String cu, String moi) {
        if (!Objects.equals(cu, moi)) {
            cacMuc.add(new Muc(truong, cu, moi));
        }
        return this;
    }

    /** Nội dung nhật ký; chuỗi rỗng khi không có trường nào đổi. */
    String noiDung() {
        String nd = viet(Integer.MAX_VALUE);
        if (nd.length() > TOI_DA) {
            nd = viet(GIA_TRI_RUT_GON);
        }
        return rutGon(nd, TOI_DA);
    }

    private String viet(int daiToiDa) {
        return String.join("; ", cacMuc.stream()
                .map(m -> m.viet(daiToiDa)).toList());
    }

    private static String rutGon(String chu, int daiToiDa) {
        if (chu == null) {
            return "(trống)";
        }
        return chu.length() <= daiToiDa ? chu
                : chu.substring(0, daiToiDa - 1) + "…";
    }
}
