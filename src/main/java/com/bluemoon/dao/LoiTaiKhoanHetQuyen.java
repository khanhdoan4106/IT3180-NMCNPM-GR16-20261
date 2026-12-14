package com.bluemoon.dao;

/**
 * Người đang thao tác vừa bị khóa tài khoản hoặc bị đổi vai trò (giả định
 * 17): thao tác ghi bị từ chối, giao dịch được hoàn tác.
 *
 * <p>Không kế thừa {@link LoiCsdl} để màn hình không bắt như một lỗi lưu
 * thường: {@code App} nhận lỗi này và đưa về màn đăng nhập.
 */
public class LoiTaiKhoanHetQuyen extends RuntimeException {

    /** Câu báo hiện trên màn đăng nhập. */
    public static final String CAU_BAO = "Tài khoản đã bị khóa hoặc đổi "
            + "quyền, vui lòng đăng nhập lại.";

    private static final long serialVersionUID = 1L;

    /** Tạo lỗi với câu báo chung. */
    public LoiTaiKhoanHetQuyen() {
        super(CAU_BAO);
    }

    /**
     * Tìm lỗi này trong chuỗi nguyên nhân: lỗi từ hàm gắn trong FXML bị
     * JavaFX bọc lại.
     *
     * @param loi lỗi nhận được, có thể {@code null}
     * @return {@code true} nếu do tài khoản bị khóa hoặc đổi vai trò
     */
    public static boolean coTrong(Throwable loi) {
        for (Throwable e = loi; e != null; e = e.getCause()) {
            if (e instanceof LoiTaiKhoanHetQuyen) {
                return true;
            }
        }
        return false;
    }
}
