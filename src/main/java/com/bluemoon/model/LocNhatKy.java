package com.bluemoon.model;

import java.time.LocalDate;

/**
 * Bộ lọc của màn Nhật ký; phần nào {@code null} thì không lọc theo phần đó.
 *
 * @param tuNgay từ đầu ngày này
 * @param denNgay đến hết ngày này
 * @param tenDangNhap người thực hiện
 * @param thaoTac loại thao tác
 * @param tuKhoa chữ tìm trong đối tượng và nội dung
 */
public record LocNhatKy(LocalDate tuNgay, LocalDate denNgay,
        String tenDangNhap, ThaoTac thaoTac, String tuKhoa) {

    /** Số ngày xem khi vừa mở màn, tính cả hôm nay. */
    public static final int SO_NGAY_MAC_DINH = 30;

    /**
     * Bộ lọc khi vừa mở màn.
     *
     * @param homNay ngày hiện tại
     * @return 30 ngày gần nhất, không lọc gì thêm
     */
    public static LocNhatKy macDinh(LocalDate homNay) {
        return new LocNhatKy(homNay.minusDays(SO_NGAY_MAC_DINH - 1L),
                homNay, null, null, null);
    }
}
