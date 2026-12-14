package com.bluemoon.service;

import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.model.BienLai;
import com.bluemoon.util.ManHinh;
import java.util.List;
import java.util.Optional;

/**
 * Nghiệp vụ xem và in biên lai (US-013). Mọi hàm chỉ cho vai trò mở được
 * màn Phiếu thu (phan-quyen.md mục 1).
 */
public class BienLaiService {

    private final BienLaiDao bienLaiDao;

    /**
     * @param bienLaiDao DAO đọc phiếu thu
     */
    public BienLaiService(BienLaiDao bienLaiDao) {
        this.bienLaiDao = bienLaiDao;
    }

    /**
     * @return tối đa 500 phiếu mới nhất
     */
    public List<BienLai> danhSachMoiNhat() {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        return bienLaiDao.danhSachMoiNhat();
    }

    /**
     * @param phieuId mã phiếu thu
     * @return thông tin phiếu nếu tồn tại
     */
    public Optional<BienLai> tim(int phieuId) {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        return bienLaiDao.tim(phieuId);
    }

    /**
     * Kiểm tra phiếu đủ điều kiện xem/in.
     *
     * @param bienLai phiếu cần in
     */
    public static void kiemTraDuocIn(BienLai bienLai) {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        if (bienLai == null) {
            throw new IllegalArgumentException("Vui lòng chọn phiếu thu.");
        }
        if (bienLai.daHuy()) {
            throw new IllegalArgumentException(
                    "Phiếu đã hủy, không thể in biên lai.");
        }
        if (bienLai.tongTien().signum() <= 0) {
            throw new IllegalArgumentException(
                    "Phiếu không thu tiền, không thể in biên lai.");
        }
    }

    /**
     * Gọi trước khi gửi tới máy in: tài khoản bị khóa thì không được in.
     *
     * @throws com.bluemoon.dao.LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa
     *         hoặc đổi vai trò
     */
    public void kiemTraNguoiIn() {
        bienLaiDao.kiemTraNguoiIn(PhanQuyen.yeuCau(ManHinh.PHIEU_THU));
    }

    /**
     * Ghi nhận một lần in thành công.
     *
     * @param phieuId mã phiếu
     * @return số lần in mới
     */
    public int ghiNhanDaIn(int phieuId) {
        return bienLaiDao.ghiNhanDaIn(phieuId,
                PhanQuyen.yeuCau(ManHinh.PHIEU_THU));
    }
}
