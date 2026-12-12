package com.bluemoon.model;

import java.time.LocalDate;

/**
 * Thông tin khai báo của một nhân khẩu: dùng khi thêm vào hộ (US-002) và
 * khi sửa (US-029; lúc sửa không dùng ngày của đợt tạm trú).
 * Các trường tùy chọn bám sát Giả định 47.
 *
 * @param hoId định danh hộ gia đình (bắt buộc)
 * @param hoTen họ tên nhân khẩu (bắt buộc)
 * @param ngaySinh ngày sinh (bắt buộc, không sau hôm nay)
 * @param gioiTinh giới tính (bắt buộc)
 * @param quanHe mã quan hệ với chủ hộ (bắt buộc)
 * @param soCccd số CCCD (bắt buộc nếu từ đủ 14 tuổi)
 * @param danToc dân tộc (tùy chọn - dữ liệu nhạy cảm)
 * @param tonGiao tôn giáo (tùy chọn - dữ liệu nhạy cảm)
 * @param ngheNghiep nghề nghiệp (tùy chọn)
 * @param loaiCuTru loại cư trú (bắt buộc)
 * @param noiThuongTru nơi thường trú (bắt buộc với người tạm trú)
 * @param tamTruTu ngày bắt đầu đợt tạm trú đầu tiên (giả định 9)
 * @param tamTruDen ngày kết thúc đợt tạm trú đầu tiên (giả định 9)
 * @param lyLich các trường lý lịch tùy chọn, không {@code null}
 */
public record YeuCauThemNhanKhau(
        int hoId,
        String hoTen,
        LocalDate ngaySinh,
        String gioiTinh,
        String quanHe,
        String soCccd,
        String danToc,
        String tonGiao,
        String ngheNghiep,
        LoaiCuTru loaiCuTru,
        String noiThuongTru,
        LocalDate tamTruTu,
        LocalDate tamTruDen,
        LyLichBoSung lyLich) {

    /** Yêu cầu không có lý lịch bổ sung. */
    public YeuCauThemNhanKhau(int hoId, String hoTen, LocalDate ngaySinh,
            String gioiTinh, String quanHe, String soCccd, String danToc,
            String tonGiao, String ngheNghiep, LoaiCuTru loaiCuTru,
            String noiThuongTru, LocalDate tamTruTu, LocalDate tamTruDen) {
        this(hoId, hoTen, ngaySinh, gioiTinh, quanHe, soCccd, danToc,
                tonGiao, ngheNghiep, loaiCuTru, noiThuongTru, tamTruTu,
                tamTruDen, LyLichBoSung.TRONG);
    }

    /** Yêu cầu cho người thường trú. */
    public YeuCauThemNhanKhau(int hoId, String hoTen, LocalDate ngaySinh,
            String gioiTinh, String quanHe, String soCccd, String danToc,
            String tonGiao, String ngheNghiep) {
        this(hoId, hoTen, ngaySinh, gioiTinh, quanHe, soCccd, danToc,
                tonGiao, ngheNghiep, LoaiCuTru.THUONG_TRU, null, null, null);
    }
}
