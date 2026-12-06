package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;

/** Chia danh sách thành từng trang khi in. */
public final class ChiaTrang {

    private ChiaTrang() {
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
