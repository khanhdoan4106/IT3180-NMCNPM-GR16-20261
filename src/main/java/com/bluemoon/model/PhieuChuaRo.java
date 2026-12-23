package com.bluemoon.model;

/**
 * Phiếu thu chưa rõ đã lưu hay chưa: kết nối đứt đúng lúc commit nên không
 * nhận được trả lời của máy chủ. Giữ lại để kiểm trước khi lập phiếu khác.
 *
 * @param phieu phiếu đã gửi đi lưu, kèm số biên lai được cấp lúc đó
 * @param nguoiThuId tài khoản đã lập phiếu
 * @param maCanHo mã căn hộ, để ghi vào câu báo
 */
public record PhieuChuaRo(PhieuThu phieu, int nguoiThuId, String maCanHo) {
}
