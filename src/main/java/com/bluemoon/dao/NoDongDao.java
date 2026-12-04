package com.bluemoon.dao;

import com.bluemoon.model.HoNoDong;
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
}
