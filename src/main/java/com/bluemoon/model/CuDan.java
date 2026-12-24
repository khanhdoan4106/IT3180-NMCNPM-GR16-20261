package com.bluemoon.model;

/**
 * Một dòng của danh sách nhân khẩu cả tòa nhà.
 *
 * @param nk thông tin trên danh sách
 * @param maCanHo mã căn hộ
 * @param dangO người này còn ở hay đã chuyển đi
 * @param dangTamVang đang trong một đợt tạm vắng
 * @param conHanTamTru đang trong một đợt tạm trú
 */
public record CuDan(NhanKhau nk, String maCanHo, boolean dangO,
        boolean dangTamVang, boolean conHanTamTru) {

    /** Người này là chủ hộ. */
    public boolean laChuHo() {
        return QuanHe.CHU_HO.name().equals(nk.quanHe());
    }

    /** Còn ở, loại Tạm trú mà không có đợt tạm trú nào còn hạn. */
    public boolean thieuDotTamTru() {
        return dangO && nk.loaiCuTru() == LoaiCuTru.TAM_TRU
                && !conHanTamTru;
    }

    /** Chữ của cột Trạng thái. */
    public String trangThai() {
        return !dangO ? "Đã chuyển đi"
                : dangTamVang ? "Đang tạm vắng" : "Đang ở";
    }
}
