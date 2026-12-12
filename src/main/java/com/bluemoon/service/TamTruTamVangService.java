package com.bluemoon.service;

import com.bluemoon.dao.TamTruTamVangDao;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.util.ManHinh;
import java.util.List;

/** Xử lý nghiệp vụ tạm trú, tạm vắng. */
public class TamTruTamVangService {

    private final TamTruTamVangDao dao;

    /** Khởi tạo dịch vụ. */
    public TamTruTamVangService(TamTruTamVangDao dao) {
        this.dao = dao;
    }

    /** Lấy danh sách nhân khẩu đang ở trong hộ. */
    public List<NguoiTrongHo> layNguoiTrongHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.TAM_TRU_TAM_VANG);
        return dao.layNguoiTrongHo(hoId);
    }

    /** Lấy lịch sử khai báo theo hộ. */
    public List<TamTruTamVang> layDanhSachTheoHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.TAM_TRU_TAM_VANG);
        return dao.layDanhSachTheoHo(hoId);
    }

    /** Kiểm tra hợp lệ và thêm khai báo mới. */
    public int themKhaiBao(YeuCauKhaiBao yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.TAM_TRU_TAM_VANG);
        if (yc.nhanKhauId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn nhân khẩu.");
        }
        kiemTraThongTin(yc);
        kiemTraLoaiCuTru(yc);
        if (dao.coDotChongNgay(yc.nhanKhauId(), yc.tuNgay(), yc.denNgay())) {
            throw new IllegalArgumentException(TamTruTamVangDao.LOI_CHONG_NGAY);
        }

        String diaChi = "TAM_TRU".equals(yc.loai())
                ? null : yc.diaChiTamVang();
        return dao.themKhaiBao(new YeuCauKhaiBao(yc.nhanKhauId(), yc.loai(),
                yc.soGiay(), yc.tuNgay(), yc.denNgay(), yc.lyDo(), diaChi),
                nguoiDung);
    }

    /**
     * Sửa một đợt tạm trú, tạm vắng (US-031, AC-094..AC-097). Người của đợt
     * giữ nguyên.
     *
     * @param dotId đợt cần sửa
     * @param yc thông tin mới
     * @return {@code false} khi không có gì đổi; không ghi gì
     * @throws IllegalArgumentException khi thiếu hoặc sai thông tin, hoặc
     *         người của đợt đã chuyển đi
     */
    public boolean suaKhaiBao(int dotId, YeuCauKhaiBao yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.TAM_TRU_TAM_VANG);
        if (dotId <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn đợt khai báo trong danh sách.");
        }
        kiemTraThongTin(yc);
        if ("TAM_TRU".equals(yc.loai()) && !trong(yc.diaChiTamVang())) {
            throw new IllegalArgumentException(
                    "Đợt tạm trú không ghi nơi đến.");
        }
        return dao.suaKhaiBao(dotId, new YeuCauKhaiBao(yc.nhanKhauId(),
                yc.loai(), gon(yc.soGiay()), yc.tuNgay(), yc.denNgay(),
                gon(yc.lyDo()), gon(yc.diaChiTamVang())), nguoiDung);
    }

    /** Phần kiểm tra chung của thêm và sửa đợt. */
    private static void kiemTraThongTin(YeuCauKhaiBao yc) {
        if (yc.tuNgay() == null || yc.denNgay() == null) {
            throw new IllegalArgumentException("Vui lòng nhập đủ ngày tháng.");
        }
        if (yc.tuNgay().isAfter(yc.denNgay())) {
            throw new IllegalArgumentException(
                    "Ngày bắt đầu không được lớn hơn ngày kết thúc.");
        }
        if (!"TAM_TRU".equals(yc.loai()) && !"TAM_VANG".equals(yc.loai())) {
            throw new IllegalArgumentException("Loại khai báo không hợp lệ.");
        }
        kiemTraDoDai("Số giấy", yc.soGiay(), 30);
        kiemTraDoDai("Lý do", yc.lyDo(), 200);
        kiemTraDoDai("Nơi đến", yc.diaChiTamVang(), 200);
    }

    private static void kiemTraDoDai(String truong, String chu, int toiDa) {
        if (chu != null && chu.strip().length() > toiDa) {
            throw new IllegalArgumentException(
                    truong + " tối đa " + toiDa + " ký tự.");
        }
    }

    private static boolean trong(String chu) {
        return chu == null || chu.isBlank();
    }

    private static String gon(String chu) {
        return trong(chu) ? null : chu.strip();
    }

    /** Tạm trú chỉ ghi cho người tạm trú, tạm vắng cho người thường trú. */
    private void kiemTraLoaiCuTru(YeuCauKhaiBao yc) {
        LoaiCuTru loaiCuTru = dao.layLoaiCuTru(yc.nhanKhauId());
        if (loaiCuTru == null) {
            throw new IllegalArgumentException(
                    "Không tìm thấy nhân khẩu đang ở trong hộ.");
        }
        if ("TAM_TRU".equals(yc.loai())
                && loaiCuTru == LoaiCuTru.THUONG_TRU) {
            throw new IllegalArgumentException(
                    TamTruTamVangDao.LOI_THUONG_TRU);
        }
        if ("TAM_VANG".equals(yc.loai())
                && loaiCuTru == LoaiCuTru.TAM_TRU) {
            throw new IllegalArgumentException(TamTruTamVangDao.LOI_TAM_TRU);
        }
    }
}
