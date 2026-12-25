package com.bluemoon.model;

import java.time.LocalDate;

/**
 * Một dòng của danh sách nhân khẩu cả tòa nhà.
 *
 * @param nk thông tin trên danh sách
 * @param maCanHo mã căn hộ
 * @param dangO người này còn ở hay đã chuyển đi
 * @param dangTamVang đang trong một đợt tạm vắng
 * @param conHanTamTru đang trong một đợt tạm trú
 * @param hetHanTamTru ngày cuối của đợt tạm trú đã qua gần nhất,
 *        {@code null} khi không có
 * @param tamTruTu ngày đầu của đợt tạm trú sắp tới, {@code null} khi không
 *        có
 */
public record CuDan(NhanKhau nk, String maCanHo, boolean dangO,
        boolean dangTamVang, boolean conHanTamTru, LocalDate hetHanTamTru,
        LocalDate tamTruTu) {

    /**
     * Người không có đợt tạm trú nào ngoài đợt đang còn hạn.
     *
     * @param nk thông tin trên danh sách
     * @param maCanHo mã căn hộ
     * @param dangO người này còn ở hay đã chuyển đi
     * @param dangTamVang đang trong một đợt tạm vắng
     * @param conHanTamTru đang trong một đợt tạm trú
     */
    public CuDan(NhanKhau nk, String maCanHo, boolean dangO,
            boolean dangTamVang, boolean conHanTamTru) {
        this(nk, maCanHo, dangO, dangTamVang, conHanTamTru, null, null);
    }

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
