package com.bluemoon.dao;

import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.KhoanNo;
import java.util.List;

/** Truy vấn các hộ còn nợ phí bắt buộc từ một số tháng đã chốt. */
public interface NoDongDao {

    /**
     * Danh sách hộ nợ từ số tháng tối thiểu trở lên.
     *
     * @param soThangToiThieu số tháng nợ tối thiểu
     * @return danh sách xếp theo số tháng nợ giảm dần, rồi mã căn hộ
     */
    List<HoNoDong> danhSachNoTu(int soThangToiThieu);

    /**
     * Từng khoản bắt buộc hộ còn nợ, gồm cả thu hộ.
     *
     * @param hoId mã hộ
     * @return các khoản, cũ nhất trước
     */
    List<KhoanNo> cacKhoanNo(int hoId);
}
