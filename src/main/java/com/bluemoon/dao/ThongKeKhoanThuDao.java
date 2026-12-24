package com.bluemoon.dao;

import com.bluemoon.model.HoThuKhoan;
import com.bluemoon.model.TongQuanKhoanThu;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/** Truy vấn tổng thu theo khoản và đợt (US-019). */
public interface ThongKeKhoanThuDao {

    /**
     * Các tháng đã chốt có phát sinh khoản phải nộp của khoản bắt buộc.
     *
     * @param khoanPhiId mã khoản thu
     * @return các tháng đã chốt, tăng dần
     */
    List<YearMonth> cacThangDaChot(int khoanPhiId);

    /**
     * Tổng tiền trên phiếu chưa hủy trong đợt tương ứng.
     *
     * @param khoanPhiId mã khoản thu
     * @param thang tháng chốt; null với khoản tự nguyện
     * @return tổng tiền, bằng 0 nếu chưa có giao dịch
     */
    BigDecimal tongThu(int khoanPhiId, YearMonth thang);

    /**
     * Mọi tháng đã chốt công nợ.
     *
     * @return các tháng đã chốt, tăng dần
     */
    List<YearMonth> cacThangDaChot();

    /**
     * Phải thu, đã thu của từng khoản bắt buộc trong tháng, không gồm thu
     * hộ.
     *
     * @param thang tháng đã chốt
     * @return mỗi khoản một dòng, theo tên khoản
     */
    List<TongQuanKhoanThu> tongQuan(YearMonth thang);

    /**
     * Các hộ có khoản bắt buộc lớn hơn 0 đ trong tháng, gồm cả hộ đã
     * chuyển đi.
     *
     * @param khoanPhiId mã khoản thu
     * @param thang tháng đã chốt
     * @return mỗi hộ một dòng, theo mã căn hộ
     */
    List<HoThuKhoan> cacHoPhaiNop(int khoanPhiId, YearMonth thang);

    /**
     * Các hộ đã đóng góp khoản tự nguyện trong cả đợt.
     *
     * @param khoanPhiId mã khoản thu
     * @return mỗi hộ một dòng, theo mã căn hộ
     */
    List<HoThuKhoan> cacHoDongGop(int khoanPhiId);
}
