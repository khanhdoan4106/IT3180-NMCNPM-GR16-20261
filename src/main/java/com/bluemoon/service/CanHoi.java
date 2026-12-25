package com.bluemoon.service;

import com.bluemoon.util.Ngay;
import java.time.LocalDate;
import java.util.List;

/**
 * Điều lạ nhưng vẫn có thể đúng trong dữ liệu vừa nhập: hỏi lại người dùng
 * rồi mới lưu, không chặn (giả định 94).
 *
 * @param cauHoi câu hỏi khi chỉ có một điều này
 * @param lyDo câu nói rõ điều lạ, đứng riêng được
 */
public record CanHoi(String cauHoi, String lyDo) {

    private static final int TUOI_THANH_NIEN = 18;
    private static final int TUOI_LON_NHAT = 120;
    private static final int SO_NAM_CUA_DOT = 5;

    /**
     * Chủ hộ còn thiếu tuổi thành niên.
     *
     * @param cauHoi câu hỏi của nơi gọi
     * @param hoTen họ tên chủ hộ
     * @param ngaySinh ngày sinh, có thể {@code null}
     * @return điều cần hỏi, rỗng khi đã đủ 18 tuổi
     */
    public static List<CanHoi> chuHoNhoTuoi(String cauHoi, String hoTen,
            LocalDate ngaySinh) {
        return !chuaDu18(ngaySinh, LocalDate.now()) ? List.of()
                : List.of(new CanHoi(cauHoi, hoTen + " sinh ngày "
                        + Ngay.dinhDang(ngaySinh) + ", chưa đủ 18 tuổi."));
    }

    /**
     * Người này còn thiếu tuổi thành niên hay không.
     *
     * @param ngaySinh ngày sinh, có thể {@code null}
     * @param homNay ngày tính tuổi
     * @return {@code true} khi chưa đủ 18 tuổi
     */
    public static boolean chuaDu18(LocalDate ngaySinh, LocalDate homNay) {
        return ngaySinh != null
                && ngaySinh.plusYears(TUOI_THANH_NIEN).isAfter(homNay);
    }

    /**
     * Ngày sinh khiến người đó trên 120 tuổi, thường do gõ nhầm năm.
     *
     * @param hoTen họ tên
     * @param ngaySinh ngày sinh
     * @return điều cần hỏi, rỗng khi không quá 120 tuổi
     */
    static List<CanHoi> quaGia(String hoTen, LocalDate ngaySinh) {
        return ngaySinh.plusYears(TUOI_LON_NHAT + 1)
                .isAfter(LocalDate.now()) ? List.of()
                : List.of(new CanHoi("Ngày sinh là "
                        + Ngay.dinhDang(ngaySinh) + "?", hoTen + " sinh ngày "
                        + Ngay.dinhDang(ngaySinh) + ", trên 120 tuổi."));
    }

    /**
     * Đợt tạm trú, tạm vắng dài hơn 5 năm.
     *
     * @param tuNgay ngày bắt đầu
     * @param denNgay ngày kết thúc
     * @return điều cần hỏi, rỗng khi đợt không quá 5 năm
     */
    static List<CanHoi> dotDai(LocalDate tuNgay, LocalDate denNgay) {
        return tuNgay == null || denNgay == null
                || !denNgay.isAfter(tuNgay.plusYears(SO_NAM_CUA_DOT))
                ? List.of() : List.of(new CanHoi("Đợt dài hơn 5 năm?",
                        "Đợt từ ngày " + Ngay.dinhDang(tuNgay) + " đến ngày "
                        + Ngay.dinhDang(denNgay) + " dài hơn 5 năm."));
    }

    /**
     * Xe bắt đầu gửi từ trước khi hộ chuyển đến.
     *
     * @param ngayGui ngày bắt đầu gửi
     * @param ngayDen ngày hộ chuyển đến, có thể {@code null}
     * @return điều cần hỏi, rỗng khi ngày gửi hợp lý
     */
    public static List<CanHoi> guiTruocKhiDen(LocalDate ngayGui,
            LocalDate ngayDen) {
        return ngayDen == null || !ngayGui.isBefore(ngayDen) ? List.of()
                : List.of(new CanHoi("Ngày bắt đầu gửi là "
                        + Ngay.dinhDang(ngayGui) + "?", "Ngày bắt đầu gửi "
                        + Ngay.dinhDang(ngayGui) + " trước ngày hộ chuyển đến "
                        + Ngay.dinhDang(ngayDen) + "."));
    }
}
