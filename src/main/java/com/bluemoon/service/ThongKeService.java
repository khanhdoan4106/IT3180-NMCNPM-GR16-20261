package com.bluemoon.service;

import com.bluemoon.dao.ThongKeDao;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Set;

/** Nghiệp vụ số liệu tổng hợp trên Trang chính (US-016). */
public class ThongKeService {

    private static final Set<VaiTro> VAI_TRO_XEM_TONG_THU =
            PhanQuyen.XEM_TONG_THU_THANG;

    private final ThongKeDao thongKeDao;
    private final Clock dongHo;

    /**
     * Dùng đồng hồ hệ thống.
     *
     * @param thongKeDao DAO truy vấn số liệu
     */
    public ThongKeService(ThongKeDao thongKeDao) {
        this(thongKeDao, Clock.systemDefaultZone());
    }

    /**
     * Dùng đồng hồ chỉ định để kiểm thử ranh giới tháng.
     *
     * @param thongKeDao DAO truy vấn số liệu
     * @param dongHo đồng hồ xác định tháng hiện tại
     */
    public ThongKeService(ThongKeDao thongKeDao, Clock dongHo) {
        this.thongKeDao = thongKeDao;
        this.dongHo = dongHo;
    }

    /**
     * Tổng tiền phiếu thu chưa hủy trong tháng hiện tại (AC-046, AC-047).
     *
     * @return tổng tiền, bằng 0 nếu tháng chưa có giao dịch
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đúng vai trò
     */
    public BigDecimal tongThuThangHienTai() {
        PhanQuyen.yeuCau(VAI_TRO_XEM_TONG_THU,
                "Chỉ Quản trị viên và Thủ quỹ được xem tổng thu tháng.");
        YearMonth thang = YearMonth.now(dongHo);
        LocalDateTime tu = thang.atDay(1).atStartOfDay();
        LocalDateTime den = thang.plusMonths(1).atDay(1).atStartOfDay();
        BigDecimal tong = thongKeDao.tongThu(tu, den);
        return tong == null ? BigDecimal.ZERO : tong;
    }
}
