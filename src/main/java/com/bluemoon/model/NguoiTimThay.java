package com.bluemoon.model;

import java.time.LocalDate;

/**
 * Một người tìm thấy trong cả tòa nhà.
 *
 * @param id mã nhân khẩu
 * @param hoTen họ và tên
 * @param ngaySinh ngày sinh
 * @param hoId mã hộ
 * @param maCanHo mã căn hộ
 * @param dangO người này còn ở hay đã chuyển đi
 */
public record NguoiTimThay(int id, String hoTen, LocalDate ngaySinh,
        int hoId, String maCanHo, boolean dangO) {
}
