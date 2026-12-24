package com.bluemoon.dao;

import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoChuaDongDu;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/** Truy vấn số liệu tổng hợp cho nhóm Thống kê (EPIC-04). */
public interface ThongKeDao {

    /**
     * Tổng tiền trên các phiếu thu chưa hủy trong khoảng thời gian.
     *
     * @param tu thời điểm bắt đầu, tính cả thời điểm này
     * @param den thời điểm kết thúc, không tính thời điểm này
     * @return tổng tiền; bằng 0 khi không có phiếu
     */
    BigDecimal tongThu(LocalDateTime tu, LocalDateTime den);

    /**
     * Tiền thu hộ trên các phiếu chưa hủy trong khoảng thời gian.
     *
     * @param tu thời điểm bắt đầu, tính cả thời điểm này
     * @param den thời điểm kết thúc, không tính thời điểm này
     * @return tổng tiền; bằng 0 khi không có
     */
    BigDecimal tongThuHo(LocalDateTime tu, LocalDateTime den);

    /**
     * Công nợ chưa đóng của mọi tháng, cùng cách tính với Tra cứu phí và
     * Hộ nợ đọng.
     *
     * @param soThang số tháng nợ để đếm hộ nợ lâu
     * @return tổng nợ và số hộ nợ từ {@code soThang} tháng
     */
    CongNoConLai congNoConLai(int soThang);

    /**
     * Công nợ của các tháng đã chốt trong khoảng [tu, den).
     *
     * @param tu tháng đầu, tính cả tháng này
     * @param den tháng kết thúc, không tính tháng này
     * @return số liệu các tháng đã chốt, tăng dần theo tháng
     */
    List<ThongKeCongNoThang> congNoTheoThang(YearMonth tu, YearMonth den);

    /**
     * Tiền trên các phiếu chưa hủy do một người lập, mọi khoản trong phiếu.
     *
     * @param nguoiThuId tài khoản lập phiếu
     * @param tu thời điểm bắt đầu, tính cả thời điểm này
     * @param den thời điểm kết thúc, không tính thời điểm này
     * @return số phiếu, tiền mặt, chuyển khoản
     */
    ThuTrongNgay thuCuaNguoi(int nguoiThuId, LocalDateTime tu,
            LocalDateTime den);

    /**
     * Hộ chưa đóng đủ của tháng đã chốt gần nhất.
     *
     * @return rỗng khi chưa chốt tháng nào
     */
    Optional<HoChuaDongDu> hoChuaDongDu();
}
