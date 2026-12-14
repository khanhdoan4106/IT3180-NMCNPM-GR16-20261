package com.bluemoon.model;

import java.time.LocalDate;

/**
 * Các trường lý lịch tùy chọn của nhân khẩu, dùng cho báo cáo gửi công an
 * phường (giả định 47). Trường trống là {@code null}.
 *
 * @param biDanh     bí danh
 * @param noiSinh    nơi sinh
 * @param queQuan    quê quán
 * @param noiLamViec nơi làm việc
 * @param ngayCapCccd ngày cấp CCCD, chỉ có khi đã có số CCCD
 * @param noiCapCccd nơi cấp CCCD, chỉ có khi đã có số CCCD
 * @param ghiChu     ghi chú
 */
public record LyLichBoSung(
        String biDanh,
        String noiSinh,
        String queQuan,
        String noiLamViec,
        LocalDate ngayCapCccd,
        String noiCapCccd,
        String ghiChu) {

    /** Không có trường nào. */
    public static final LyLichBoSung TRONG =
            new LyLichBoSung(null, null, null, null, null, null, null);
}
