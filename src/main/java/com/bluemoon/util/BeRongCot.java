package com.bluemoon.util;

/**
 * Bề rộng cột của biểu đồ cột theo docs/design/ui.md, mục "Quy tắc biểu
 * đồ": cột rộng khoảng {@link #TY_LE_COT} khoảng cách giữa hai mốc, không
 * quá {@link #TOI_DA} điểm ảnh. Phép tính không phụ thuộc JavaFX để kiểm
 * thử được khi không có màn hình.
 */
public final class BeRongCot {

    /** Cột chiếm 45% khoảng cách giữa hai mốc (ui.md, Quy tắc biểu đồ). */
    public static final double TY_LE_COT = 0.45;

    /** Cột rộng tối đa 72 px (ui.md, Quy tắc biểu đồ). */
    public static final double TOI_DA = 72;

    private BeRongCot() {
    }

    /**
     * Bề rộng một cột.
     *
     * @param beRongVungVe bề rộng vùng vẽ (trục X), điểm ảnh
     * @param soMoc số mốc trên trục X
     * @return bề rộng cột; 0 khi chưa có mốc hoặc vùng vẽ
     */
    public static double cot(double beRongVungVe, int soMoc) {
        if (soMoc <= 0 || beRongVungVe <= 0) {
            return 0;
        }
        return Math.min(TY_LE_COT * beRongVungVe / soMoc, TOI_DA);
    }

    /**
     * Khoảng trống giữa hai cột liền nhau ({@code categoryGap} của
     * {@code StackedBarChart}): khoảng mốc trừ bề rộng cột.
     *
     * @param beRongVungVe bề rộng vùng vẽ (trục X), điểm ảnh
     * @param soMoc số mốc trên trục X
     * @return khoảng trống; 0 khi chưa có mốc hoặc vùng vẽ
     */
    public static double khoangGiuaCot(double beRongVungVe, int soMoc) {
        if (soMoc <= 0 || beRongVungVe <= 0) {
            return 0;
        }
        return beRongVungVe / soMoc - cot(beRongVungVe, soMoc);
    }
}
