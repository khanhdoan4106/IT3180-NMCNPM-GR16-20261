package com.bluemoon.service;

import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;

/**
 * Lần bấm lưu này không lập phiếu mới: kiểm lại thì phiếu của lần trước,
 * lúc đó mất kết nối nên chưa rõ, thật ra đã lưu.
 */
public class LoiPhieuDaLuuTruoc extends LoiNghiepVu {

    private static final long serialVersionUID = 1L;

    private final transient PhieuThu phieu;

    /**
     * Tạo lỗi cho phiếu đã tìm thấy.
     *
     * @param chuaRo thông tin giữ từ lần trước
     * @param phieu phiếu đọc được từ CSDL
     */
    public LoiPhieuDaLuuTruoc(PhieuChuaRo chuaRo, PhieuThu phieu) {
        super("Phiếu " + PhieuThuService.moTa(chuaRo)
                + " đã được lưu từ lần trước. Không lập thêm phiếu.");
        this.phieu = phieu;
    }

    /**
     * Phiếu đã lưu từ lần trước.
     *
     * @return phiếu thu
     */
    public PhieuThu phieu() {
        return phieu;
    }
}
