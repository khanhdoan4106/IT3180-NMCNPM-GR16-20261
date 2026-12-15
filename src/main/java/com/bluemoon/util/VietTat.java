package com.bluemoon.util;

import java.util.Locale;

/**
 * Chữ ngắn trên khung cửa sổ chính: ô viết tắt của mục menu, ô viết tắt
 * tên người dùng và đường dẫn ở thanh đầu (docs/design/ui.md).
 */
public final class VietTat {

    private VietTat() {
    }

    /**
     * Hai chữ đứng trước tên mục trên menu, không trùng nhau.
     *
     * @param manHinh màn hình
     * @return hai chữ in hoa
     */
    public static String cua(ManHinh manHinh) {
        return switch (manHinh) {
            case TRANG_CHINH -> "TC";
            case HO_GIA_DINH -> "HG";
            case NHAN_KHAU -> "NK";
            case TAM_TRU_TAM_VANG -> "TT";
            case PHUONG_TIEN -> "PX";
            case BAO_CAO_NHAN_KHAU -> "BN";
            case DANH_MUC_KHOAN_THU -> "KT";
            case CHOT_CONG_NO -> "CN";
            case NHAP_THU_HO -> "TH";
            case THONG_BAO_PHI -> "TB";
            case THU_PHI -> "TP";
            case PHIEU_THU -> "PT";
            case NO_DONG -> "NĐ";
            case THONG_KE_KHOAN_THU -> "TK";
            case BAO_CAO_THU -> "BT";
            case TAI_KHOAN -> "ND";
            case NHAT_KY -> "NT";
        };
    }

    /**
     * Chữ viết tắt tên người: chữ đầu của họ và của tên.
     *
     * @param hoTen họ tên, có thể {@code null}
     * @return vd "NH" với "Nguyễn Thị Thu Hương"; rỗng khi không có tên
     */
    public static String tenNguoi(String hoTen) {
        if (hoTen == null || hoTen.isBlank()) {
            return "";
        }
        String[] tu = hoTen.strip().split("\\s+");
        String tat = tu.length == 1
                ? tu[0].substring(0, Math.min(2, tu[0].length()))
                : tu[0].substring(0, 1) + tu[tu.length - 1].substring(0, 1);
        return tat.toUpperCase(Locale.ROOT);
    }

    /**
     * Đường dẫn ở thanh đầu. Bỏ tên nhóm khi trùng tên màn hình.
     *
     * @param manHinh màn hình đang mở
     * @return vd "BlueMoon / Hộ gia đình / Nhân khẩu"
     */
    public static String duongDan(ManHinh manHinh) {
        NhomMenu nhom = manHinh.getNhom();
        String ten = manHinh.getTen();
        if (nhom == null || nhom.getTen().equals(ten)) {
            return "BlueMoon / " + ten;
        }
        return "BlueMoon / " + nhom.getTen() + " / " + ten;
    }
}
