package com.bluemoon.util;

import java.util.List;

/**
 * Một mốc trên trục ngang của biểu đồ cột cạnh nhau hoặc đường.
 *
 * @param ten tên mốc, không trùng trong một biểu đồ
 * @param nhan chữ dưới trục, {@code null} khi không cần ghi
 * @param cacSo số của mốc theo thứ tự chuỗi; {@code null} ở một vị trí là
 *        không có số (không vẽ, đường không nối qua)
 * @param thayCot chữ hiện ở chân mốc khi không có gì để vẽ, vd "Chưa chốt";
 *        rỗng khi không cần
 * @param vung chú thích khi rê chuột và việc khi bấm
 */
public record MocBieuDo(String ten, String nhan, List<Double> cacSo,
        String thayCot, VungMoc vung) {

    /**
     * Số của một chuỗi.
     *
     * @param chuoi vị trí chuỗi, từ 0
     * @return số, {@code null} khi mốc không có số
     */
    public Double so(int chuoi) {
        return cacSo == null || chuoi >= cacSo.size() ? null
                : cacSo.get(chuoi);
    }
}
