package com.bluemoon.service;

import com.bluemoon.dao.TamTruTamVangDao;
import com.bluemoon.model.DotCuTru;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.util.ChuNhap;
import com.bluemoon.util.ManHinh;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Xử lý nghiệp vụ tạm trú, tạm vắng. */
public class TamTruTamVangService {

    /** Ô của form khai báo có câu báo riêng. */
    public enum O {
        /** Nhân khẩu. */
        NHAN_KHAU,
        /** Loại khai báo. */
        LOAI,
        /** Số giấy. */
        SO_GIAY,
        /** Nơi đến. */
        NOI_DEN,
        /** Từ ngày. */
        TU_NGAY,
        /** Đến ngày. */
        DEN_NGAY,
        /** Lý do. */
        LY_DO
    }

    /** Câu báo khi đợt bắt đầu trước ngày sinh. */
    static final String LOI_TRUOC_NGAY_SINH =
            "Ngày bắt đầu không được trước ngày sinh của người này.";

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

    /**
     * Mọi đợt của tòa nhà, việc cần để ý đứng trước.
     *
     * @param homNay ngày xét tình trạng của đợt
     */
    public List<DotCuTru> layTatCa(LocalDate homNay) {
        PhanQuyen.yeuCau(ManHinh.TAM_TRU_TAM_VANG);
        return dao.layTatCa().stream().sorted(DotCuTru.thuTu(homNay))
                .toList();
    }

    /** Kiểm tra hợp lệ và thêm khai báo mới. */
    public int themKhaiBao(YeuCauKhaiBao yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.TAM_TRU_TAM_VANG);
        soatThem(yc);
        String diaChi = "TAM_TRU".equals(yc.loai())
                ? null : ChuNhap.gon(yc.diaChiTamVang());
        return dao.themKhaiBao(new YeuCauKhaiBao(yc.nhanKhauId(), yc.loai(),
                ChuNhap.gon(yc.soGiay()), yc.tuNgay(), yc.denNgay(),
                ChuNhap.gon(yc.lyDo()), diaChi), nguoiDung);
    }

    private void soatThem(YeuCauKhaiBao yc) {
        kiemTraThongTin(yc);
        kiemTraLoaiCuTru(yc);
        kiemTraNgaySinh(yc);
        if (dao.coDotChongNgay(yc.nhanKhauId(), yc.tuNgay(), yc.denNgay())) {
            throw new LoiNhapLieu(Map.of(O.TU_NGAY,
                    TamTruTamVangDao.LOI_CHONG_NGAY));
        }
    }

    private void soatSua(YeuCauKhaiBao yc) {
        kiemTraThongTin(yc);
        kiemTraNgaySinh(yc);
        if ("TAM_TRU".equals(yc.loai())
                && ChuNhap.gon(yc.diaChiTamVang()) != null) {
            throw new LoiNhapLieu(Map.of(O.NOI_DEN,
                    "Chỉ ghi nơi đến khi khai báo tạm vắng."));
        }
    }

    /**
     * Kiểm tra dữ liệu, chưa lưu gì, và cho biết điều lạ cần hỏi lại.
     *
     * @param dangLuu đợt đang sửa, {@code null} khi thêm mới; giữ nguyên
     *        hai ngày thì không hỏi lại
     * @param yc thông tin sắp lưu
     * @return điều cần hỏi, rỗng khi không có
     * @throws LoiNhapLieu khi thiếu hoặc sai dữ liệu
     */
    public List<CanHoi> kiemTra(TamTruTamVang dangLuu, YeuCauKhaiBao yc) {
        PhanQuyen.yeuCau(ManHinh.TAM_TRU_TAM_VANG);
        if (dangLuu == null) {
            soatThem(yc);
        } else {
            soatSua(yc);
        }
        return dangLuu != null && yc.tuNgay().equals(dangLuu.tuNgay())
                && yc.denNgay().equals(dangLuu.denNgay()) ? List.of()
                : CanHoi.dotDai(yc.tuNgay(), yc.denNgay());
    }

    private void kiemTraNgaySinh(YeuCauKhaiBao yc) {
        LocalDate ngaySinh = dao.layNgaySinh(yc.nhanKhauId());
        if (ngaySinh != null && yc.tuNgay().isBefore(ngaySinh)) {
            throw new LoiNhapLieu(Map.of(O.TU_NGAY, LOI_TRUOC_NGAY_SINH));
        }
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
                    "Vui lòng chọn một đợt trong bảng.");
        }
        soatSua(yc);
        return dao.suaKhaiBao(dotId, new YeuCauKhaiBao(yc.nhanKhauId(),
                yc.loai(), ChuNhap.gon(yc.soGiay()), yc.tuNgay(), yc.denNgay(),
                ChuNhap.gon(yc.lyDo()), ChuNhap.gon(yc.diaChiTamVang())),
                nguoiDung);
    }

    /** Phần kiểm tra chung của thêm và sửa đợt. */
    private static void kiemTraThongTin(YeuCauKhaiBao yc) {
        Map<O, String> loi = new EnumMap<>(O.class);
        if (yc.nhanKhauId() <= 0) {
            loi.put(O.NHAN_KHAU, "Vui lòng chọn nhân khẩu.");
        }
        if (yc.tuNgay() == null) {
            loi.put(O.TU_NGAY, "Vui lòng chọn ngày bắt đầu.");
        }
        if (yc.denNgay() == null) {
            loi.put(O.DEN_NGAY, "Vui lòng chọn ngày kết thúc.");
        }
        if (yc.tuNgay() != null && yc.denNgay() != null
                && yc.tuNgay().isAfter(yc.denNgay())) {
            loi.put(O.DEN_NGAY,
                    "Ngày kết thúc không được trước ngày bắt đầu.");
        }
        if (!"TAM_TRU".equals(yc.loai()) && !"TAM_VANG".equals(yc.loai())) {
            loi.put(O.LOAI, "Loại khai báo không hợp lệ.");
        }
        kiemTraDoDai(O.SO_GIAY, "Số giấy", yc.soGiay(), 30, loi);
        kiemTraDoDai(O.NOI_DEN, "Nơi đến", yc.diaChiTamVang(), 200, loi);
        kiemTraDoDai(O.LY_DO, "Lý do", yc.lyDo(), 200, loi);
        LoiNhapLieu.baoNeuCo(loi);
    }

    private static void kiemTraDoDai(O o, String truong, String chu,
            int toiDa, Map<O, String> loi) {
        String gon = ChuNhap.gon(chu);
        if (gon != null && gon.length() > toiDa) {
            loi.put(o, truong + " tối đa " + toiDa + " ký tự.");
        }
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
            throw new LoiNhapLieu(Map.of(O.LOAI,
                    TamTruTamVangDao.LOI_THUONG_TRU));
        }
        if ("TAM_VANG".equals(yc.loai())
                && loaiCuTru == LoaiCuTru.TAM_TRU) {
            throw new LoiNhapLieu(
                    Map.of(O.LOAI, TamTruTamVangDao.LOI_TAM_TRU));
        }
    }
}
