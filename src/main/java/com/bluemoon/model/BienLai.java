package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Dữ liệu phiếu thu dùng để xem trước và in biên lai (US-013). */
public record BienLai(
        int id,
        String soBienLai,
        String maCanHo,
        String tenChuHo,
        String hinhThuc,
        String nguoiNop,
        String nguoiThu,
        int nguoiThuId,
        boolean trongNgay,
        LocalDateTime thoiDiem,
        BigDecimal tongTien,
        int soLanIn,
        boolean daHuy,
        String nguoiHuy,
        LocalDateTime thoiDiemHuy,
        String lyDoHuy,
        List<DongBienLai> cacKhoan,
        String ghiChu) {

    public BienLai {
        cacKhoan = List.copyOf(cacKhoan);
    }
}
