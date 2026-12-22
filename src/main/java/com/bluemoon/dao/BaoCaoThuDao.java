package com.bluemoon.dao;

import com.bluemoon.model.ChiTietBaoCaoThu;
import java.time.YearMonth;
import java.util.List;

/** Truy vấn dữ liệu phiếu thu cho báo cáo Excel (US-018). */
public interface BaoCaoThuDao {

    /**
     * Lấy các dòng chi tiết của phiếu thu chưa hủy trong tháng.
     *
     * @param thang tháng báo cáo
     * @return các dòng chi tiết, rỗng nếu tháng không có phiếu
     */
    List<ChiTietBaoCaoThu> layDuLieuTheoThang(YearMonth thang);

    /**
     * Các tháng đã có phiếu thu, kể cả tháng chỉ còn phiếu đã hủy.
     *
     * @return các tháng, mới nhất trước; rỗng khi chưa có phiếu nào
     */
    List<YearMonth> cacThangCoPhieuThu();
}
