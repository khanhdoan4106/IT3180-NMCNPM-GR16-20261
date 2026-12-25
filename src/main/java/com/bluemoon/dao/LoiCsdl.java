package com.bluemoon.dao;

import com.bluemoon.config.LoiCauHinh;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Lỗi truy cập CSDL, dùng chung cho mọi DAO. DAO bắt {@link SQLException}
 * và ném lỗi này; {@link #getMessage()} là câu báo tiếng Việt hiện được
 * ngay cho người dùng, lỗi gốc giữ ở {@link #getCause()} để gỡ lỗi. Phần
 * kỹ thuật lấy bằng {@link #chiTietCua}.
 */
public class LoiCsdl extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Mã lỗi MySQL: sai tên đăng nhập hoặc mật khẩu. */
    static final int MA_SAI_DANG_NHAP = 1045;
    /** Mã lỗi MySQL: không có quyền trên CSDL. */
    static final int MA_KHONG_QUYEN_CSDL = 1044;
    /** Mã lỗi MySQL: không có quyền trên bảng. */
    static final int MA_KHONG_QUYEN_BANG = 1142;
    /** Mã lỗi MySQL: CSDL không tồn tại. */
    static final int MA_KHONG_CO_CSDL = 1049;
    /** Mã lỗi MySQL: bảng không tồn tại. */
    static final int MA_KHONG_CO_BANG = 1146;

    /** Mã lỗi MySQL: chờ khóa quá lâu. */
    static final int MA_CHO_KHOA = 1205;
    /** Mã lỗi MySQL: hai giao dịch chờ khóa của nhau. */
    static final int MA_KHOA_CHEO = 1213;

    /** SQLState riêng của ứng dụng, xem {@link #chuaLuu}. */
    private static final String TT_CHUA_LUU = "BM001";

    /** Chi tiết của lần lỗi gần nhất, theo loại lỗi. */
    private static final Map<LoaiLoiCsdl, String> CHI_TIET =
            new EnumMap<>(LoaiLoiCsdl.class);

    /**
     * Tạo lỗi với câu báo mặc định của loại lỗi.
     *
     * @param loai loại lỗi
     * @param nguyenNhan lỗi gốc, có thể {@code null}
     */
    public LoiCsdl(LoaiLoiCsdl loai, Throwable nguyenNhan) {
        super(loai.thongDiep(), nguyenNhan);
        synchronized (CHI_TIET) {
            CHI_TIET.put(loai, loai.chiTiet() + maLoi(nguyenNhan));
        }
    }

    /**
     * Lỗi ném ra giữa giao dịch, trước khi commit, khi MySQL không trả lại
     * dòng vừa ghi. Nơi gọi phải hoàn tác rồi mới báo.
     *
     * @return lỗi để ném
     */
    static SQLException chuaLuu() {
        return new SQLException("Không nhận lại được dòng vừa ghi",
                TT_CHUA_LUU);
    }

    /**
     * Phần kỹ thuật của một câu báo đang hiện: nguyên nhân, cách sửa và mã
     * lỗi. Không lấy câu gốc của MySQL vì câu đó có thể mang tên đăng nhập,
     * địa chỉ máy chủ.
     *
     * @param cau câu đang hiện trên màn hình, có thể {@code null}
     * @return chi tiết, rỗng khi câu không phải lỗi CSDL
     */
    public static Optional<String> chiTietCua(String cau) {
        if (cau == null) {
            return Optional.empty();
        }
        for (LoaiLoiCsdl loai : LoaiLoiCsdl.values()) {
            if (cau.contains(loai.thongDiep())
                    || loai == LoaiLoiCsdl.KHONG_TOI_MAY_CHU
                    && cau.contains(LoiPhieuChuaRo.NGUYEN_NHAN)) {
                synchronized (CHI_TIET) {
                    return Optional.of(
                            CHI_TIET.getOrDefault(loai, loai.chiTiet()));
                }
            }
        }
        return Optional.empty();
    }

    /** Chỉ lấy hai mã số, không lấy câu gốc. */
    private static String maLoi(Throwable nguyenNhan) {
        if (!(nguyenNhan instanceof SQLException loi)
                || loi.getErrorCode() == 0 && loi.getSQLState() == null) {
            return "";
        }
        return " Mã lỗi " + loi.getErrorCode() + (loi.getSQLState() == null
                ? "" : ", SQLState " + loi.getSQLState()) + ".";
    }

    /**
     * Đổi một {@link SQLException} thành lỗi có câu báo cho người dùng.
     *
     * @param loi lỗi từ JDBC
     * @return lỗi đã phân loại, giữ {@code loi} làm nguyên nhân
     */
    public static LoiCsdl tu(SQLException loi) {
        return new LoiCsdl(phanLoai(loi), loi);
    }

    /**
     * Phân loại lỗi theo mã lỗi MySQL và SQLState (nhóm {@code 08} là lỗi
     * đường kết nối).
     *
     * @param loi lỗi từ JDBC
     * @return loại lỗi
     */
    static LoaiLoiCsdl phanLoai(SQLException loi) {
        if (loi instanceof LoiCauHinh) {
            return LoaiLoiCsdl.THIEU_CAU_HINH;
        }
        // Hoàn tác hỏng thì lỗi hoàn tác nằm ở getSuppressed().
        if (TT_CHUA_LUU.equals(loi.getSQLState())
                && loi.getSuppressed().length == 0) {
            return LoaiLoiCsdl.CHUA_LUU;
        }
        switch (loi.getErrorCode()) {
            case MA_SAI_DANG_NHAP:
                return LoaiLoiCsdl.SAI_DANG_NHAP;
            case MA_KHONG_QUYEN_CSDL:
            case MA_KHONG_QUYEN_BANG:
                return LoaiLoiCsdl.KHONG_CO_QUYEN;
            case MA_KHONG_CO_CSDL:
            case MA_KHONG_CO_BANG:
                return LoaiLoiCsdl.CHUA_DUNG_CSDL;
            case MA_CHO_KHOA:
            case MA_KHOA_CHEO:
                return LoaiLoiCsdl.DANG_BAN;
            default:
                break;
        }
        String trangThai = loi.getSQLState();
        if (trangThai != null && trangThai.startsWith("08")) {
            return LoaiLoiCsdl.KHONG_TOI_MAY_CHU;
        }
        return LoaiLoiCsdl.KHAC;
    }
}
