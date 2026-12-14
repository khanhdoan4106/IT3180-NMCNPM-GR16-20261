package com.bluemoon.dao;

import com.bluemoon.model.DongThongBaoPhi;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Truy cập các khoản phí chưa thanh toán phục vụ lập và in thông báo phí
 * hằng tháng (US-015).
 */
public interface ThongBaoPhiDao {

    /**
     * Một khoản chưa đóng gắn với mã hộ gia đình.
     *
     * @param hoId mã hộ gia đình
     * @param dong chi tiết khoản cần đóng
     */
    record KhoanChuaDongHo(int hoId, DongThongBaoPhi dong) {
    }

    /**
     * Các tháng đã chốt công nợ, mới nhất ở trên (giả định 35).
     *
     * @return danh sách tháng đã chốt
     */
    List<YearMonth> danhSachThangDaChot();

    /**
     * Mọi khoản phải nộp chưa đóng (số tiền &gt; 0, chưa thuộc phiếu thu còn
     * hiệu lực) của các đợt có tháng không sau {@code thangChot}.
     *
     * @param thangChot ngày 1 của tháng lập thông báo
     * @return danh sách khoản chưa đóng kèm mã hộ
     */
    List<KhoanChuaDongHo> layKhoanChuaDongDenThang(LocalDate thangChot);

    /**
     * Các khoản phải nộp chưa đóng (số tiền &gt; 0, chưa thuộc phiếu thu còn
     * hiệu lực) của một hộ trong tháng {@code thangChot} và các tháng trước.
     *
     * @param hoId mã hộ gia đình
     * @param thangChot ngày 1 của tháng lập thông báo
     * @return danh sách khoản chưa đóng của hộ
     */
    List<DongThongBaoPhi> layKhoanChuaDongCuaHoDenThang(
            int hoId, LocalDate thangChot);
}
