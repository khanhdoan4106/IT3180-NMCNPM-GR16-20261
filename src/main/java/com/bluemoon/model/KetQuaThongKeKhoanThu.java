package com.bluemoon.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Kết quả thống kê của một khoản thu trong đợt được chọn. Khoản bắt buộc:
 * mỗi hộ phải nộp một dòng, bỏ khoản 0 đ. Khoản tự nguyện: mỗi hộ đã đóng
 * góp một dòng.
 *
 * @param khoanPhi khoản thu
 * @param moTaDot mô tả tháng hoặc khoảng thời gian
 * @param tongThu tổng tiền trên các phiếu chưa hủy
 * @param cacHo tình hình nộp của từng hộ
 */
public record KetQuaThongKeKhoanThu(
        KhoanPhi khoanPhi, String moTaDot, BigDecimal tongThu,
        List<HoThuKhoan> cacHo) {

    /**
     * Tổng số tiền các hộ phải nộp (khoản bắt buộc).
     *
     * @return cộng cột Phải nộp
     */
    public BigDecimal phaiThu() {
        return cacHo.stream().map(HoThuKhoan::phaiNop)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Phần chưa thu (khoản bắt buộc).
     *
     * @return phải thu trừ đã thu
     */
    public BigDecimal conThieu() {
        return phaiThu().subtract(tongThu);
    }

    /**
     * Số hộ đã đóng, hoặc đã đóng góp.
     *
     * @return số hộ
     */
    public int soHoDaDong() {
        return (int) cacHo.stream().filter(HoThuKhoan::daDong).count();
    }

    /**
     * Tỷ lệ số hộ đã đóng, làm tròn xuống.
     *
     * @return phần trăm; 0 khi không hộ nào phải nộp
     */
    public int tyLeHo() {
        return TongQuanKhoanThu.phanTram(BigDecimal.valueOf(soHoDaDong()),
                BigDecimal.valueOf(cacHo.size()));
    }

    /**
     * Số tiền trung bình của mỗi hộ đã đóng, tròn đến đồng.
     *
     * @return 0 khi chưa hộ nào đóng
     */
    public BigDecimal trungBinhMoiHo() {
        int soHo = soHoDaDong();
        return soHo == 0 ? BigDecimal.ZERO : tongThu.divide(
                BigDecimal.valueOf(soHo), 0, RoundingMode.HALF_UP);
    }
}
