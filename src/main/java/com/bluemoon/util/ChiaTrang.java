package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Chia danh sách thành từng trang khi in. */
public final class ChiaTrang {

    private ChiaTrang() {
    }

    /**
     * Một trang in: các dòng của trang và trang có in phần tổng cuối hay
     * không.
     *
     * @param dong các dòng của trang, theo thứ tự
     * @param coTong {@code true} nếu phần tổng cuối nằm ở trang này
     * @param <T> kiểu dòng
     */
    public record Trang<T>(List<T> dong, boolean coTong) {

        /**
         * Sao chép danh sách dòng để trang không đổi về sau.
         *
         * @param dong các dòng của trang
         * @param coTong trang có phần tổng cuối hay không
         */
        public Trang {
            dong = List.copyOf(dong);
        }
    }

    /**
     * Chia các dòng theo chiều cao vào các trang; phần tổng cuối chỉ nằm ở
     * trang cuối và không bị cắt: nếu trang cuối không còn đủ chỗ cho phần
     * tổng thì phần tổng sang trang mới cùng dòng cuối cùng, để trang cuối
     * không chỉ có tổng. Dòng quá cao để đi cùng phần tổng thì ở lại trang
     * trước. Dòng cao hơn cả trang vẫn được đặt riêng một trang.
     *
     * @param ds các dòng cần chia, theo thứ tự
     * @param cao chiều cao của từng dòng
     * @param caoTrang chiều cao dành cho các dòng trên một trang, lớn hơn 0
     * @param caoTong chiều cao phần tổng cuối, từ 0 đến {@code caoTrang}
     * @param <T> kiểu dòng
     * @return ít nhất một trang; danh sách rỗng cho một trang chỉ có tổng
     */
    public static <T> List<Trang<T>> chiaCoTong(List<T> ds,
            ToDoubleFunction<T> cao, double caoTrang, double caoTong) {
        if (caoTrang <= 0 || caoTong < 0 || caoTong > caoTrang) {
            throw new IllegalArgumentException(
                    "Chiều cao trang hoặc phần tổng không hợp lệ.");
        }
        List<Trang<T>> cacTrang = new ArrayList<>();
        List<T> dangXep = new ArrayList<>();
        double conLai = caoTrang;
        for (T dong : ds) {
            double h = cao.applyAsDouble(dong);
            if (!dangXep.isEmpty() && h > conLai) {
                cacTrang.add(new Trang<>(dangXep, false));
                dangXep = new ArrayList<>();
                conLai = caoTrang;
            }
            dangXep.add(dong);
            conLai -= h;
        }
        if (caoTong <= conLai) {
            cacTrang.add(new Trang<>(dangXep, true));
        } else {
            List<T> theoTong = new ArrayList<>();
            if (dangXep.size() > 1 && cao.applyAsDouble(
                    dangXep.getLast()) + caoTong <= caoTrang) {
                theoTong.add(dangXep.removeLast());
            }
            cacTrang.add(new Trang<>(dangXep, false));
            cacTrang.add(new Trang<>(theoTong, true));
        }
        return cacTrang;
    }

    /**
     * Như {@link #chiaCoTong(List, ToDoubleFunction, double, double)} với
     * mọi dòng cao một đơn vị.
     *
     * @param ds các dòng cần chia
     * @param soDongMoiTrang số dòng tối đa của một trang, lớn hơn 0
     * @param soDongTong số dòng phần tổng chiếm, từ 0 đến
     *     {@code soDongMoiTrang}
     * @param <T> kiểu dòng
     * @return ít nhất một trang
     */
    public static <T> List<Trang<T>> chiaCoTong(List<T> ds,
            int soDongMoiTrang, int soDongTong) {
        return chiaCoTong(ds, d -> 1, soDongMoiTrang, soDongTong);
    }

    /**
     * Chia danh sách thành các trang liên tiếp, mỗi trang tối đa
     * {@code soDongMoiTrang} dòng.
     *
     * @param ds danh sách cần chia
     * @param soDongMoiTrang số dòng tối đa của một trang, lớn hơn 0
     * @param <T> kiểu phần tử
     * @return các trang theo thứ tự; danh sách rỗng thì không có trang nào
     */
    public static <T> List<List<T>> chia(List<T> ds, int soDongMoiTrang) {
        if (soDongMoiTrang <= 0) {
            throw new IllegalArgumentException(
                    "Số dòng mỗi trang phải lớn hơn 0.");
        }
        List<List<T>> trang = new ArrayList<>();
        for (int dau = 0; dau < ds.size(); dau += soDongMoiTrang) {
            int cuoi = Math.min(dau + soDongMoiTrang, ds.size());
            trang.add(List.copyOf(ds.subList(dau, cuoi)));
        }
        return trang;
    }
}
