package com.bluemoon.dao;

import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.model.KhoanThuHo;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.NguoiDung;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;

/**
 * Đọc, ghi khoản thu hộ (US-025). Không có bảng riêng: mỗi khoản là một dòng
 * {@code phai_nop} của khoản thu {@code THU_HO}. Hộ đang ở lấy từ
 * {@link HoGiaDinhDao}, tháng đã chốt lấy từ {@link DotThuDao}. Lỗi CSDL ném
 * {@link LoiCsdl}.
 */
public interface ThuHoDao {

    /**
     * Khóa để phát hiện trùng (giả định 71): mỗi hộ, mỗi dịch vụ, mỗi tháng
     * một khoản.
     *
     * @param hoId hộ
     * @param dichVu dịch vụ
     */
    record KhoaThuHo(int hoId, LoaiDichVuThuHo dichVu) {
    }

    /**
     * Các khoản thu hộ đã nhập của một tháng, để báo dòng trùng (AC-112).
     *
     * @param ky tháng phải nộp
     * @return khóa hộ, dịch vụ đã có
     */
    Set<KhoaThuHo> daNhap(YearMonth ky);

    /**
     * Các kỳ đã nhập, mỗi dịch vụ một dòng, đọc bằng một câu truy vấn.
     *
     * @return kỳ mới nhất trước, trong kỳ theo thứ tự danh mục khoản thu
     */
    List<KyThuHo> cacKyDaNhap();

    /**
     * Ghi mọi khoản trong một giao dịch (AC-113): dòng {@code phai_nop} vào
     * đợt thu của kỳ, với {@code don_gia = so_tien = so_tien_goc} và
     * {@code dien_tich} chép từ hộ; kèm một dòng nhật ký
     * {@code NHAP_THU_HO} (số khoản, tổng tiền, tên tệp). Lỗi giữa chừng thì
     * không còn gì.
     *
     * @param khoan các khoản đã qua kiểm tra, không rỗng; có thể nhiều kỳ
     * @param tenTep tên tệp, ghi vào nhật ký
     * @param nguoiDung người nhập
     * @return số khoản và tổng tiền đã ghi
     * @throws LoiCsdl loại {@code TRUNG_KHOA} khi khoản đã được nhập trước
     *         (AC-112)
     */
    KetQuaNhapThuHo nhap(List<KhoanThuHo> khoan, String tenTep,
            NguoiDung nguoiDung);
}
