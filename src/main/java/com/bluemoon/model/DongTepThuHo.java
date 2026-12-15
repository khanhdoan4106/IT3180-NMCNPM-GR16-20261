package com.bluemoon.model;

import java.util.List;

/**
 * Một dòng của tệp CSV thu hộ kèm kết quả kiểm tra, để hiện bảng xem trước
 * (AC-110 – AC-112). Các cột giữ nguyên chữ trong tệp, kể cả khi sai.
 *
 * @param soDong số dòng trong tệp, dòng tiêu đề là 1
 * @param maCanHo cột {@code ma_can_ho}
 * @param loaiDichVu cột {@code loai_dich_vu}
 * @param ky cột {@code ky}, dạng {@code MM/yyyy}
 * @param soTien cột {@code so_tien}
 * @param loi các lý do dòng sai, rỗng khi dòng hợp lệ
 */
public record DongTepThuHo(
        int soDong,
        String maCanHo,
        String loaiDichVu,
        String ky,
        String soTien,
        List<String> loi) {

    /**
     * Dòng có nhập được không.
     *
     * @return {@code true} khi không có lỗi
     */
    public boolean hopLe() {
        return loi.isEmpty();
    }
}
