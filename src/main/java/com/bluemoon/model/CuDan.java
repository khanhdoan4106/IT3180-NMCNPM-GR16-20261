package com.bluemoon.model;

/**
 * Một dòng của danh sách nhân khẩu cả tòa nhà.
 *
 * @param nk thông tin trên danh sách
 * @param maCanHo mã căn hộ
 * @param dangO người này còn ở hay đã chuyển đi
 * @param dangTamVang đang trong một đợt tạm vắng
 */
public record CuDan(NhanKhau nk, String maCanHo, boolean dangO,
        boolean dangTamVang) {

    /** Người này là chủ hộ. */
    public boolean laChuHo() {
        return QuanHe.CHU_HO.name().equals(nk.quanHe());
    }

    /** Chữ của cột Trạng thái. */
    public String trangThai() {
        return !dangO ? "Đã chuyển đi"
                : dangTamVang ? "Đang tạm vắng" : "Đang ở";
    }
}
