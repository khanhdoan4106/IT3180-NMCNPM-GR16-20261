package com.bluemoon.service;

import com.bluemoon.dao.ThongKeDao;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoChuaDongDu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.VaiTro;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Nghiệp vụ số liệu tổng hợp trên Trang chính (US-016). */
public class ThongKeService {

    private static final Set<VaiTro> VAI_TRO_XEM_TONG_THU =
            PhanQuyen.XEM_TONG_THU_THANG;
    private static final int SO_THANG_BIEU_DO = 6;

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
        BigDecimal tong = thongKeDao.tongThu(thang.atDay(1).atStartOfDay(),
                thang.plusMonths(1).atDay(1).atStartOfDay());
        return tong == null ? BigDecimal.ZERO : tong;
    }

    /**
     * Tiền thu hộ đã nhận trong tháng hiện tại. Cộng với
     * {@link #tongThuThangHienTai()} bằng "Tổng đã nhận" ở Báo cáo thu.
     *
     * @return tổng tiền, bằng 0 nếu tháng chưa thu hộ khoản nào
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đúng vai trò
     */
    public BigDecimal thuHoThangHienTai() {
        PhanQuyen.yeuCau(VAI_TRO_XEM_TONG_THU,
                "Chỉ Quản trị viên và Thủ quỹ được xem tổng thu tháng.");
        YearMonth thang = YearMonth.now(dongHo);
        return thongKeDao.tongThuHo(thang.atDay(1).atStartOfDay(),
                thang.plusMonths(1).atDay(1).atStartOfDay());
    }

    /**
     * Tổng công nợ chưa đóng của mọi tháng đã chốt và số hộ nợ lâu, bằng
     * tổng ở màn Hộ nợ đọng từ 1 tháng (giả định 83).
     *
     * @return tổng nợ, số hộ nợ từ ba tháng
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đúng vai trò
     */
    public CongNoConLai congNoConLai() {
        PhanQuyen.yeuCau(VAI_TRO_XEM_TONG_THU,
                "Chỉ Quản trị viên và Thủ quỹ được xem công nợ thống kê.");
        return thongKeDao.congNoConLai(NoDongService.SO_THANG_NO_TOI_THIEU);
    }

    /**
     * Tiền người đang đăng nhập đã thu hôm nay, để đối chiếu tiền đang giữ:
     * chỉ phiếu còn hiệu lực, gồm mọi khoản kể cả thu hộ (giả định 92).
     *
     * @return số phiếu, tiền mặt, chuyển khoản
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đúng vai trò
     */
    public ThuTrongNgay toiThuHomNay() {
        NguoiDung toi = PhanQuyen.yeuCau(VAI_TRO_XEM_TONG_THU,
                "Chỉ Quản trị viên và Thủ quỹ được xem tiền đã thu.");
        LocalDate homNay = LocalDate.now(dongHo);
        return thongKeDao.thuCuaNguoi(toi.id(), homNay.atStartOfDay(),
                homNay.plusDays(1).atStartOfDay());
    }

    /**
     * Số hộ chưa đóng đủ của tháng đã chốt gần nhất.
     *
     * @return rỗng khi chưa chốt tháng nào
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đúng vai trò
     */
    public Optional<HoChuaDongDu> hoChuaDongDu() {
        PhanQuyen.yeuCau(VAI_TRO_XEM_TONG_THU,
                "Chỉ Quản trị viên và Thủ quỹ được xem công nợ thống kê.");
        return thongKeDao.hoChuaDongDu();
    }

    /**
     * Công nợ sáu tháng gần nhất, tính theo tháng chốt chứ không theo ngày
     * thu; tháng chưa chốt vẫn có nhãn nhưng không có cột (giả định 46).
     *
     * @return đúng sáu tháng, từ cũ đến hiện tại
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đúng vai trò
     */
    public List<ThongKeCongNoThang> congNoSauThangGanNhat() {
        PhanQuyen.yeuCau(VAI_TRO_XEM_TONG_THU,
                "Chỉ Quản trị viên và Thủ quỹ được xem công nợ thống kê.");
        YearMonth thangCuoi = YearMonth.now(dongHo);
        YearMonth thangDau = thangCuoi.minusMonths(SO_THANG_BIEU_DO - 1);
        Map<YearMonth, ThongKeCongNoThang> daChot = new HashMap<>();
        for (ThongKeCongNoThang duLieu : thongKeDao.congNoTheoThang(
                thangDau, thangCuoi.plusMonths(1))) {
            daChot.put(duLieu.thang(), duLieu);
        }

        List<ThongKeCongNoThang> ketQua = new ArrayList<>();
        for (int i = 0; i < SO_THANG_BIEU_DO; i++) {
            YearMonth thang = thangDau.plusMonths(i);
            ThongKeCongNoThang duLieu = daChot.get(thang);
            ketQua.add(duLieu == null ? chuaChot(thang) : duLieu);
        }
        return List.copyOf(ketQua);
    }

    /**
     * Các tháng đã chốt trong sáu tháng gần nhất, đúng số liệu của biểu đồ
     * ở Trang chính; màn Chốt công nợ hiện khi tháng đang chọn chưa chốt.
     *
     * @return các tháng đã chốt, mới nhất trước
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đúng vai trò
     */
    public List<ThongKeCongNoThang> thangDaChotGanDay() {
        return congNoSauThangGanNhat().stream()
                .filter(ThongKeCongNoThang::daChot)
                .sorted(Comparator.comparing(ThongKeCongNoThang::thang)
                        .reversed()).toList();
    }

    private static ThongKeCongNoThang chuaChot(YearMonth thang) {
        return new ThongKeCongNoThang(thang, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, false);
    }
}
