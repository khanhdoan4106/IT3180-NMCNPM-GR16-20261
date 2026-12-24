package com.bluemoon.util;

/**
 * Vùng của một mốc trên biểu đồ: rê chuột xem đủ số, bấm để mở hoặc lọc.
 *
 * @param chuThich chữ hiện khi rê chuột, đủ mọi số của mốc
 * @param khiBam việc làm khi bấm, {@code null} khi mốc chỉ để xem
 * @param lop {@link #NOI_BAT} hoặc rỗng khi mốc bình thường
 */
public record VungMoc(String chuThich, Runnable khiBam, String lop) {

    /** Mục đang chọn. */
    public static final String NOI_BAT = "noi-bat";
}
