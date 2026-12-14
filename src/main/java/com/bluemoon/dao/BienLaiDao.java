package com.bluemoon.dao;

import com.bluemoon.model.BienLai;
import java.util.List;
import java.util.Optional;

/** Đọc thông tin phiếu thu và ghi nhận số lần in biên lai. */
public interface BienLaiDao {

    /**
     * Danh sách phiếu thu mới nhất.
     *
     * @return tối đa 500 phiếu thu
     */
    List<BienLai> danhSachMoiNhat();

    /**
     * Đọc một phiếu thu kèm các khoản.
     *
     * @param phieuId mã phiếu thu
     * @return phiếu nếu tồn tại
     */
    Optional<BienLai> tim(int phieuId);

    /**
     * Tăng số lần in sau khi máy in đã nhận biên lai.
     *
     * @param phieuId mã phiếu thu
     * @return số lần in mới
     */
    int ghiNhanDaIn(int phieuId);
}
