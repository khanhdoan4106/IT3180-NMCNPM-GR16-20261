package com.bluemoon.dao;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.util.Ngay;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Đọc, ghi bảng {@code phuong_tien} (US-024). Các hàm ghi nhận người thực
 * hiện và ghi nhật ký trong cùng giao dịch (AC-109). Biển số truyền vào đã
 * được Service chuẩn hóa (giả định 66). Lỗi CSDL ném {@link LoiCsdl}.
 */
public interface PhuongTienDao {

    /**
     * Danh sách xe cho màn Phương tiện, gồm cả xe đã ngừng (AC-101, AC-105).
     *
     * @param tuKhoa một phần biển số hoặc mã căn hộ; rỗng thì lấy tất cả
     * @return danh sách kèm mã căn hộ, xếp theo căn hộ rồi biển số
     */
    List<PhuongTien> timKiem(String tuKhoa);

    /**
     * Xe đang gửi đang dùng biển số này, để báo trùng kèm căn hộ (AC-102).
     *
     * @param bienSo biển số đã chuẩn hóa
     * @return xe đang gửi nếu có
     */
    Optional<PhuongTien> timDangGuiTheoBienSo(String bienSo);

    /**
     * Xe cùng biển số ở hộ khác đã hẹn ngày ngừng nhưng còn gửi tới sau
     * ngày cho trước. Ngừng đúng ngày đó thì không tính là còn gửi.
     *
     * @param bienSo biển số đã chuẩn hóa
     * @param hoId hộ sắp gửi xe
     * @param tuNgay ngày bắt đầu gửi mới
     * @return xe còn gửi ở hộ khác nếu có
     */
    Optional<PhuongTien> conGuiOHoKhac(String bienSo, int hoId,
            LocalDate tuNgay);

    /**
     * Câu báo khi xe còn gửi ở hộ khác.
     *
     * @param xe xe đã hẹn ngày ngừng
     * @return câu báo có biển số, căn hộ và ngày
     */
    static String cauConGui(PhuongTien xe) {
        return "Biển số " + xe.bienSo() + " còn gửi ở căn hộ "
                + xe.maCanHo() + " đến hết ngày "
                + Ngay.dinhDang(xe.ngayNgung()) + ".";
    }

    /**
     * Đăng ký xe mới (AC-101), ghi nhật ký {@code THEM_PHUONG_TIEN}.
     *
     * @param xe xe cần lưu; {@code id}, {@code maCanHo}, {@code ngayNgung}
     *        bỏ qua
     * @param nguoiDung người thực hiện
     * @return mã xe vừa tạo
     * @throws LoiCsdl loại {@code TRUNG_KHOA} khi biển số đang được xe khác
     *         gửi (AC-102)
     */
    int them(PhuongTien xe, NguoiDung nguoiDung);

    /**
     * Sửa biển số, loại xe, ngày bắt đầu của xe đang gửi (AC-104), ghi nhật
     * ký {@code SUA_PHUONG_TIEN}. Khoản phải nộp đã chốt không đổi.
     *
     * @param xe xe với giá trị mới
     * @param nguoiDung người thực hiện
     * @return {@code false} khi không có gì đổi; không ghi CSDL, nhật ký
     * @throws LoiCsdl loại {@code TRUNG_KHOA} khi biển số mới đang được xe
     *         khác gửi (AC-102)
     */
    boolean capNhat(PhuongTien xe, NguoiDung nguoiDung);

    /**
     * Ngừng gửi một xe, không xóa (AC-105), ghi nhật ký
     * {@code NGUNG_PHUONG_TIEN}.
     *
     * @param id mã xe đang gửi
     * @param ngayNgung ngày ngừng, không trước ngày bắt đầu
     * @param nguoiDung người thực hiện
     */
    void ngungGui(int id, LocalDate ngayNgung, NguoiDung nguoiDung);

    /**
     * Xe được tính phí trong tháng, dùng khi chốt công nợ (AC-106, giả định
     * 62): ngày bắt đầu không sau ngày cuối tháng, và đang gửi hoặc ngày
     * ngừng không trước ngày đầu tháng.
     *
     * @param thang tháng chốt
     * @return các xe được tính, mỗi xe một dòng
     */
    List<PhuongTien> danhSachTinhPhi(YearMonth thang);
}
