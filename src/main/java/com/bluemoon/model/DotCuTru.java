package com.bluemoon.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;

/**
 * Một đợt tạm trú, tạm vắng trong danh sách chung của tòa nhà.
 *
 * @param dot nội dung đợt
 * @param hoId hộ của người khai báo
 * @param maCanHo mã căn hộ
 * @param conO người và hộ còn đang ở
 */
public record DotCuTru(TamTruTamVang dot, int hoId, String maCanHo,
        boolean conO) {

    /** Còn từ 0 đến 7 ngày là sắp hết hạn (giả định 90). */
    public static final int SO_NGAY_SAP_HET = 7;

    /** Đợt tạm vắng; không thì là tạm trú. */
    public boolean tamVang() {
        return "TAM_VANG".equals(dot.loai());
    }

    /**
     * Tình trạng của đợt.
     *
     * @param ngay ngày đang xét
     */
    public TinhTrangDot tinhTrang(LocalDate ngay) {
        if (!conO) {
            return TinhTrangDot.DA_CHUYEN_DI;
        }
        if (dot.denNgay().isBefore(ngay)) {
            return TinhTrangDot.HET_HAN;
        }
        if (dot.tuNgay().isAfter(ngay)) {
            return TinhTrangDot.SAP_TOI;
        }
        return soNgayCon(ngay) <= SO_NGAY_SAP_HET ? TinhTrangDot.SAP_HET_HAN
                : TinhTrangDot.DANG_HIEU_LUC;
    }

    /** Số ngày từ ngày đang xét tới ngày kết thúc; âm khi đã hết hạn. */
    public long soNgayCon(LocalDate ngay) {
        return ChronoUnit.DAYS.between(ngay, dot.denNgay());
    }

    /**
     * Thời gian còn lại, vd "Còn 5 ngày", "Đã hết hạn 3 ngày".
     *
     * @param ngay ngày đang xét
     * @return chữ hiện; {@code null} khi người đã chuyển đi
     */
    public String conLai(LocalDate ngay) {
        long con = soNgayCon(ngay);
        return switch (tinhTrang(ngay)) {
            case SAP_HET_HAN, DANG_HIEU_LUC -> con == 0
                    ? "Hết hôm nay" : "Còn " + con + " ngày";
            case SAP_TOI -> ChronoUnit.DAYS.between(ngay, dot.tuNgay())
                    + " ngày nữa";
            case HET_HAN -> "Đã hết hạn " + -con + " ngày";
            case DA_CHUYEN_DI -> null;
        };
    }

    /** Chữ trạng thái của đợt, vd "Đang tạm vắng". */
    public String nhanTrangThai(LocalDate ngay) {
        return switch (tinhTrang(ngay)) {
            case SAP_HET_HAN -> "Sắp hết hạn";
            case DANG_HIEU_LUC -> tamVang() ? "Đang tạm vắng"
                    : "Đang tạm trú";
            case SAP_TOI -> "Sắp tới";
            case HET_HAN -> "Đã hết hạn";
            case DA_CHUYEN_DI -> "Đã chuyển đi";
        };
    }

    /**
     * Thứ tự trong danh sách: đang hiệu lực (gần hết hạn trước), sắp tới,
     * đã hết hạn (mới nhất trước), người đã chuyển đi.
     *
     * @param ngay ngày đang xét
     */
    public static Comparator<DotCuTru> thuTu(LocalDate ngay) {
        return Comparator
                .comparing((DotCuTru d) -> d.tinhTrang(ngay))
                .thenComparingLong(d -> khoaNgay(d, ngay))
                .thenComparing(DotCuTru::maCanHo)
                .thenComparing(d -> d.dot().id());
    }

    private static long khoaNgay(DotCuTru d, LocalDate ngay) {
        return switch (d.tinhTrang(ngay)) {
            case SAP_HET_HAN, DANG_HIEU_LUC -> d.dot().denNgay().toEpochDay();
            case SAP_TOI -> d.dot().tuNgay().toEpochDay();
            case HET_HAN, DA_CHUYEN_DI -> -d.dot().denNgay().toEpochDay();
        };
    }
}
