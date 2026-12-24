package com.bluemoon.model;

import java.util.List;

/**
 * Một phần kết quả tra cứu, tải từng phần để màn mở nhanh.
 *
 * @param cacDong các dòng của phần này
 * @param tong số dòng khớp bộ lọc trong CSDL
 * @param <T> kiểu của một dòng
 */
public record TrangDuLieu<T>(List<T> cacDong, int tong) {

    /** Số dòng mỗi lần tải. */
    public static final int SO_DONG = 200;

    /** Không cho sửa danh sách sau khi tạo. */
    public TrangDuLieu {
        cacDong = List.copyOf(cacDong);
    }
}
