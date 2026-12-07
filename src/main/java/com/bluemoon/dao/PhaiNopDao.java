package com.bluemoon.dao;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Truy cập bảng {@code phai_nop}: khoản phải nộp của từng hộ trong tháng đã
 * chốt (US-009, US-008).
 */
public interface PhaiNopDao {

    /**
     * Đối tượng và nội dung ghi nhật ký khi sửa số tiền phải nộp (US-008,
     * TS-002).
     *
     * @param doiTuong đối tượng thao tác (tên hộ, khoản thu, tháng)
     * @param noiDung chi tiết số tiền trước, sau và ghi chú
     */
    record NhatKySua(String doiTuong, String noiDung) {
    }

    /**
     * Lập thông tin ghi nhật ký từ bản ghi {@code phai_nop} trước khi sửa và
     * tháng của đợt thu.
     */
    @FunctionalInterface
    interface TaoNhatKySua {

        /**
         * Lập cặp đối tượng và nội dung nhật ký.
         *
         * @param truocKhiSua bản ghi trước khi cập nhật
         * @param thang ngày 1 của tháng chốt công nợ
         * @return đối tượng và nội dung nhật ký
         */
        NhatKySua lap(PhaiNop truocKhiSua, LocalDate thang);
    }

    /**
     * Kết quả một lần ghi chốt công nợ.
     *
     * @param dotThuId mã đợt thu của tháng
     * @param soKhoanTaoMoi số khoản phải nộp vừa thêm
     * @param soKhoanDaCo số khoản trong danh sách đã có từ lần chốt trước
     * @param soHoCoKhoanMoi số hộ có ít nhất một khoản vừa thêm
     * @param tienTaoMoi tổng tiền các khoản vừa thêm
     * @param tongTienDot tổng tiền phải nộp của cả đợt sau lần chốt này
     */
    record KetQuaGhi(int dotThuId, int soKhoanTaoMoi, int soKhoanDaCo,
            int soHoCoKhoanMoi, BigDecimal tienTaoMoi,
            BigDecimal tongTienDot) {
    }

    /**
     * Chốt công nợ một tháng trong một giao dịch (UC014 bước 8): tạo đợt thu
     * nếu chưa có, thêm các khoản chưa có (bỏ qua cặp hộ – khoản đã có),
     * ghi nhật ký {@code CHOT_CONG_NO} khi có khoản mới. Lỗi bất kỳ, kể cả
     * lỗi ghi nhật ký, thì hủy toàn bộ giao dịch.
     *
     * @param thang ngày 1 của tháng chốt
     * @param canTao các khoản cần có (hộ, khoản, diện tích, đơn giá, số tiền)
     * @param nguoiChot người chốt, ghi vào đợt thu và nhật ký
     * @param doiTuongNhatKy đối tượng ghi nhật ký, vd "Công nợ tháng 11/2026"
     * @param noiDungNhatKy lập nội dung nhật ký từ kết quả ghi
     * @return số khoản đã thêm, đã có và tổng tiền
     * @throws LoiCsdl khi lỗi CSDL, gồm cả trùng tháng hay trùng khoản do hai
     *         máy cùng chốt
     */
    KetQuaGhi ghiChot(LocalDate thang, List<PhaiNop> canTao,
            NguoiDung nguoiChot, String doiTuongNhatKy,
            Function<KetQuaGhi, String> noiDungNhatKy);

    /**
     * Các khoản phải nộp của một tháng, kèm mã căn hộ, chủ hộ, tên khoản;
     * xếp theo mã căn hộ rồi tên khoản.
     *
     * @param thang ngày 1 của tháng
     * @return danh sách khoản, rỗng khi tháng chưa chốt
     */
    List<PhaiNop> danhSachTheoThang(LocalDate thang);

    /**
     * Tìm một khoản phải nộp theo mã định danh.
     *
     * @param id mã khoản phải nộp
     * @return khoản phải nộp nếu có
     */
    Optional<PhaiNop> timTheoId(int id);

    /**
     * Số biên lai của phiếu thu còn hiệu lực đã thu khoản phải nộp này
     * (AC-026), nếu có.
     *
     * @param phaiNopId mã khoản phải nộp
     * @return số biên lai (vd {@code PT-2026-00001}), rỗng nếu chưa thu
     */
    Optional<String> soBienLaiDaThu(int phaiNopId);

    /**
     * Cập nhật số tiền phải nộp của một khoản (US-008, AC-025, AC-026) và ghi
     * nhật ký {@code SUA_SO_TIEN_PHAI_NOP} trong cùng một giao dịch. Khóa dòng
     * {@code phai_nop} trước khi cập nhật; từ chối nếu khoản đã thuộc phiếu
     * thu còn hiệu lực; {@code so_tien_goc} giữ nguyên.
     *
     * @param phaiNopId mã khoản phải nộp
     * @param soTienMoi số tiền mới (&ge; 0)
     * @param ghiChu ghi chú lý do điều chỉnh, có thể {@code null}
     * @param nguoiSua người thực hiện sửa
     * @param taoNhatKy lập đối tượng và nội dung nhật ký từ bản ghi và tháng
     *        trước khi sửa
     * @return bản ghi sau khi cập nhật
     * @throws IllegalArgumentException khi không tìm thấy khoản phải nộp
     * @throws IllegalStateException khi khoản đã có phiếu thu còn hiệu lực
     * @throws LoiCsdl khi lỗi CSDL hoặc lỗi ghi nhật ký (hủy toàn bộ)
     */
    PhaiNop capNhatSoTien(int phaiNopId, BigDecimal soTienMoi, String ghiChu,
            NguoiDung nguoiSua, TaoNhatKySua taoNhatKy);
}
