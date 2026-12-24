package com.bluemoon.model;

import java.math.BigDecimal;
import java.util.Comparator;

/**
 * Thông tin tóm tắt của một hộ gia đình trên màn tra cứu phí (US-010).
 *
 * @param hoId định danh hộ gia đình
 * @param maCanHo mã căn hộ
 * @param tenChuHo họ tên chủ hộ
 * @param dangO {@code true} nếu hộ đang ở, {@code false} nếu đã chuyển đi
 * @param soThangNo số tháng còn khoản bắt buộc chưa đóng
 * @param soKhoanNo số khoản bắt buộc chưa đóng có số tiền lớn hơn 0
 * @param tongNo tổng công nợ bắt buộc chưa đóng (đơn vị: đồng)
 */
public record HoTraCuuPhi(
        int hoId,
        String maCanHo,
        String tenChuHo,
        boolean dangO,
        int soThangNo,
        int soKhoanNo,
        BigDecimal tongNo) {

    /** Nợ nhiều tháng trước, rồi nợ nhiều tiền, rồi theo mã căn hộ. */
    public static final Comparator<HoTraCuuPhi> NO_LAU_TRUOC =
            Comparator.comparingInt(HoTraCuuPhi::soThangNo).reversed()
                    .thenComparing(HoTraCuuPhi::tongNo,
                            Comparator.reverseOrder())
                    .thenComparing(HoTraCuuPhi::maCanHo);

    /** Hộ còn khoản bắt buộc chưa đóng. */
    public boolean conNo() {
        return tongNo.signum() > 0;
    }
}