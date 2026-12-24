package com.bluemoon.util;

/**
 * Vùng của một mốc trên biểu đồ: rê chuột xem đủ số, bấm để mở hoặc lọc.
 *
 * @param chuThich chữ hiện khi rê chuột, đủ mọi số của mốc
 * @param khiBam việc làm khi bấm, {@code null} khi mốc chỉ để xem
 * @param lop các lớp CSS cách nhau bằng dấu cách: {@link #NOI_BAT},
 *        {@link #MO}, {@link #CHUA_CO}; rỗng khi mốc bình thường
 */
public record VungMoc(String chuThich, Runnable khiBam, String lop) {

    /** Mốc cần nhìn trước: tháng này, mục đang chọn. */
    public static final String NOI_BAT = "noi-bat";

    /** Mốc nằm ngoài phần đang lọc. */
    public static final String MO = "mo";

    /** Mốc chưa có số liệu, vẽ khung nét đứt. */
    public static final String CHUA_CO = "chua-co";
}
