package com.bluemoon.service;

import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lập phiếu thu, dùng chung cho đóng góp tự nguyện (US-007, UC018) và thu
 * khoản bắt buộc (US-011, UC017). Quản trị viên và Thủ quỹ được lập phiếu
 * ({@code ManHinh.THU_PHI}, AC-060).
 *
 * <p>Cách US-011 dùng: dựng mỗi khoản phải nộp được chọn thành
 * {@link DongPhieuThu#khoanPhaiNop}, gom vào {@link YeuCauLapPhieu} kèm
 * hình thức thanh toán, người nộp, ghi chú rồi gọi {@link #lapPhieu}. Khoản
 * khác hộ, khác khoản thu, vừa được thu hoặc vừa bị sửa ở máy khác bị từ
 * chối cả phiếu trong giao dịch lập phiếu (giả định 23, 34).
 */
public class PhieuThuService {

    /** Họ tên người nộp tối đa (cột phieu_thu.nguoi_nop). */
    public static final int NGUOI_NOP_TOI_DA = 100;

    /** Ghi chú tối đa (cột phieu_thu.ghi_chu). */
    public static final int GHI_CHU_TOI_DA = 255;

    private final PhieuThuDao phieuThuDao;

    /**
     * Dùng DAO chỉ định.
     *
     * @param phieuThuDao DAO lập phiếu
     */
    public PhieuThuService(PhieuThuDao phieuThuDao) {
        this.phieuThuDao = phieuThuDao;
    }

    /**
     * Kiểm tra rồi lập một phiếu thu; người thu là người đang đăng nhập
     * (AC-037), thời điểm và số biên lai do DAO lấy trong giao dịch.
     *
     * @param yc dữ liệu phiếu
     * @return phiếu vừa lập kèm số biên lai
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNghiepVu khi dữ liệu phiếu không hợp lệ, hộ đã chuyển đi
     *         mà phiếu có đóng góp, hoặc một khoản phải nộp không còn khớp
     *         CSDL (giả định 34)
     */
    public PhieuThu lapPhieu(YeuCauLapPhieu yc) {
        NguoiDung nguoiThu = PhanQuyen.yeuCau(ManHinh.THU_PHI);
        YeuCauLapPhieu daKiem = kiemTra(yc);
        try {
            return phieuThuDao.lapPhieu(daKiem, nguoiThu);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
    }

    /**
     * Kiểm tra phiếu, không cần đăng nhập (dùng lại trong Service khác).
     *
     * @param yc dữ liệu phiếu
     * @return phiếu đã chuẩn hóa: tổng 0 đ thì không ghi hình thức
     * @throws LoiNghiepVu khi dữ liệu không hợp lệ
     */
    static YeuCauLapPhieu kiemTra(YeuCauLapPhieu yc) {
        if (yc == null || yc.hoId() <= 0) {
            throw new LoiNghiepVu("Vui lòng chọn hộ gia đình.");
        }
        List<DongPhieuThu> cacDong = yc.cacDong();
        if (cacDong == null || cacDong.isEmpty()) {
            throw new LoiNghiepVu("Phiếu chưa có khoản nào.");
        }
        BigDecimal tong = BigDecimal.ZERO;
        Set<Integer> quyDaCo = new HashSet<>();
        Set<Integer> phaiNopDaCo = new HashSet<>();
        for (DongPhieuThu d : cacDong) {
            BigDecimal soTien = d.soTien();
            if (soTien == null || soTien.signum() < 0) {
                throw new LoiNghiepVu("Số tiền không được để trống hay âm.");
            }
            if (soTien.stripTrailingZeros().scale() > 0) {
                throw new LoiNghiepVu("Số tiền tính theo đồng, không có số "
                        + "lẻ.");
            }
            boolean trung = d.laDongGop() ? !quyDaCo.add(d.khoanPhiId())
                    : !phaiNopDaCo.add(d.phaiNopId());
            if (trung) {
                throw new LoiNghiepVu("Mỗi khoản chỉ ghi một lần trong một "
                        + "phiếu.");
            }
            tong = tong.add(soTien);
        }
        if (tong.signum() > 0 && yc.hinhThuc() == null) {
            throw new LoiNghiepVu("Vui lòng chọn hình thức thanh toán.");
        }
        if (yc.nguoiNop() != null
                && yc.nguoiNop().strip().length() > NGUOI_NOP_TOI_DA) {
            throw new LoiNghiepVu("Họ tên người nộp tối đa "
                    + NGUOI_NOP_TOI_DA + " ký tự.");
        }
        if (yc.ghiChu() != null
                && yc.ghiChu().strip().length() > GHI_CHU_TOI_DA) {
            throw new LoiNghiepVu("Ghi chú tối đa " + GHI_CHU_TOI_DA
                    + " ký tự.");
        }
        // Giả định 30: phiếu chỉ gồm khoản 0 đ không thu tiền.
        return tong.signum() == 0 && yc.hinhThuc() != null
                ? new YeuCauLapPhieu(yc.hoId(), cacDong, null, yc.nguoiNop(),
                        yc.ghiChu())
                : yc;
    }
}
