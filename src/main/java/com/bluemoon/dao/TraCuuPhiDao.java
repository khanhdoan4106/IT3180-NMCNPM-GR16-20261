package com.bluemoon.dao;

import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import java.util.List;

/**
 * Truy cập dữ liệu tra cứu công nợ phí của các hộ gia đình (US-010).
 */
public interface TraCuuPhiDao {

    /**
     * Lấy danh sách hộ phục vụ tra cứu phí: gồm toàn bộ hộ đang ở và các hộ
     * đã chuyển đi nhưng vẫn còn khoản phải nộp chưa đóng lớn hơn 0
     * (giả định 21, 33, 39).
     *
     * @return danh sách hộ kèm tổng nợ hiện tại
     */
    List<HoTraCuuPhi> layDanhSachHoTraCuu();

    /**
     * Lấy chi tiết các khoản phí bắt buộc chưa đóng (số tiền lớn hơn 0) của
     * một hộ, sắp xếp từ tháng cũ đến tháng mới (giả định 33).
     *
     * @param hoId định danh hộ gia đình
     * @return danh sách khoản chưa đóng
     */
    List<KhoanNo> layKhoanNoTheoHo(int hoId);
}