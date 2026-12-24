package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * Tổng hợp nợ phí bắt buộc theo hộ, gồm phần thu hộ tách rõ (US-017,
 * AC-119).
 *
 * @param hoId mã hộ gia đình
 * @param maCanHo mã căn hộ
 * @param tenChuHo họ tên chủ hộ
 * @param soDienThoai số điện thoại của hộ, có thể {@code null}
 * @param noTuThang tháng cũ nhất còn nợ, có thể {@code null}
 * @param soThangNo số tháng đã chốt còn ít nhất một khoản chưa thu
 * @param tongTienNo tổng số tiền còn nợ (gồm cả khoản thu hộ)
 * @param tienThuHo phần tiền thu hộ trong tổng nợ
 * @param dangO {@code false} khi hộ đã chuyển đi
 */
public record HoNoDong(
        int hoId,
        String maCanHo,
        String tenChuHo,
        String soDienThoai,
        YearMonth noTuThang,
        int soThangNo,
        BigDecimal tongTienNo,
        BigDecimal tienThuHo,
        boolean dangO) {

    /** Chuẩn hóa giá trị rỗng của tiền thu hộ về 0. */
    public HoNoDong {
        if (tienThuHo == null) {
            tienThuHo = BigDecimal.ZERO;
        }
    }

    /**
     * Khởi tạo không có phần thu hộ, số điện thoại.
     *
     * @param hoId mã hộ gia đình
     * @param maCanHo mã căn hộ
     * @param tenChuHo họ tên chủ hộ
     * @param soThangNo số tháng nợ
     * @param tongTienNo tổng số tiền còn nợ
     * @param dangO {@code false} khi hộ đã chuyển đi
     */
    public HoNoDong(int hoId, String maCanHo, String tenChuHo,
            int soThangNo, BigDecimal tongTienNo, boolean dangO) {
        this(hoId, maCanHo, tenChuHo, null, null, soThangNo, tongTienNo,
                BigDecimal.ZERO, dangO);
    }

    /** @return cùng hộ này, không kèm số điện thoại */
    public HoNoDong boSoDienThoai() {
        return new HoNoDong(hoId, maCanHo, tenChuHo, null, noTuThang,
                soThangNo, tongTienNo, tienThuHo, dangO);
    }
}
