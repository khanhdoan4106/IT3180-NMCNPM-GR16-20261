package com.bluemoon.service;

import com.bluemoon.dao.LoiPhieuChuaRo;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.util.ChuNhap;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Lập phiếu thu, dùng chung cho đóng góp tự nguyện (US-007, UC018) và thu
 * khoản bắt buộc (US-011, UC017). Quản trị viên và Thủ quỹ được lập phiếu
 * ({@code ManHinh.THU_PHI}, AC-060).
 *
 * <p>Cách US-011 dùng: dựng mỗi khoản phải nộp được chọn thành
 * {@link DongPhieuThu#khoanPhaiNop}, gom vào {@link YeuCauLapPhieu} kèm
 * hình thức thanh toán, người nộp, ghi chú rồi gọi {@link #lapPhieu}. Khoản
 * khác hộ, khác khoản thu, vừa được thu hoặc vừa bị sửa ở máy khác bị từ
 * chối cả phiếu trong giao dịch lập phiếu (giả định 23, 34).
 */
public class PhieuThuService {

    /** Họ tên người nộp tối đa (cột phieu_thu.nguoi_nop). */
    public static final int NGUOI_NOP_TOI_DA = 100;

    /** Ghi chú tối đa (cột phieu_thu.ghi_chu). */
    public static final int GHI_CHU_TOI_DA = 255;

    /** Câu báo khi có thu tiền mà chưa chọn hình thức (AC-038). */
    public static final String LOI_THIEU_HINH_THUC =
            "Vui lòng chọn hình thức thanh toán.";

    /** Lý do hủy tối đa (cột phieu_thu.ly_do_huy). */
    public static final int LY_DO_HUY_TOI_DA = 200;

    /**
     * Phiếu của lần thu trước chưa rõ đã lưu hay chưa. Dùng chung cho mọi
     * màn thu và giữ cả khi chuyển màn, để không lập phiếu mới trước khi
     * kiểm xong.
     */
    private static volatile PhieuChuaRo chuaRo;

    private final PhieuThuDao phieuThuDao;

    /**
     * Dùng DAO chỉ định.
     *
     * @param phieuThuDao DAO lập phiếu
     */
    public PhieuThuService(PhieuThuDao phieuThuDao) {
        this.phieuThuDao = phieuThuDao;
    }

    /**
     * Kiểm tra rồi lập một phiếu thu; người thu là người đang đăng nhập
     * (AC-037), thời điểm và số biên lai do DAO lấy trong giao dịch.
     *
     * @param yc dữ liệu phiếu
     * @return phiếu vừa lập kèm số biên lai
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNghiepVu khi dữ liệu phiếu không hợp lệ, hộ đã chuyển đi
     *         mà phiếu có đóng góp, hoặc một khoản phải nộp không còn khớp
     *         CSDL (giả định 34)
     * @throws LoiPhieuDaLuuTruoc khi phiếu chưa rõ của lần trước đã lưu;
     *         lần này không lập phiếu
     * @throws LoiPhieuChuaRo khi mất kết nối lúc lưu và chưa kiểm được
     */
    public PhieuThu lapPhieu(YeuCauLapPhieu yc) {
        NguoiDung nguoiThu = PhanQuyen.yeuCau(ManHinh.THU_PHI);
        kiemPhieuTruoc();
        YeuCauLapPhieu daKiem = kiemTra(yc);
        try {
            return phieuThuDao.lapPhieu(daKiem, nguoiThu);
        } catch (LoiPhieuChuaRo e) {
            chuaRo = e.phieu();
            throw e;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
    }

    /**
     * Kiểm phiếu chưa rõ của lần trước, nếu có; gọi trước mọi lần lập phiếu.
     *
     * @throws LoiPhieuDaLuuTruoc khi phiếu đó đã lưu
     * @throws LoiPhieuChuaRo khi vẫn chưa kiểm được
     */
    void kiemPhieuTruoc() {
        PhieuChuaRo truoc = chuaRo;
        if (truoc == null) {
            return;
        }
        Optional<PhieuThu> daLuu = phieuThuDao.timPhieu(truoc);
        chuaRo = null;
        if (daLuu.isPresent()) {
            throw new LoiPhieuDaLuuTruoc(truoc, daLuu.get());
        }
    }

    /**
     * Phiếu của lần thu trước còn chưa rõ đã lưu hay chưa.
     *
     * @return phiếu cần kiểm, rỗng khi không có
     */
    public static Optional<PhieuChuaRo> phieuChuaRo() {
        return Optional.ofNullable(chuaRo);
    }

    /**
     * Mô tả ngắn để tìm lại phiếu chưa rõ.
     *
     * @param phieu phiếu chưa rõ
     * @return vd "PT-2026-00051 (hộ A0101, 350.000 đ)"
     */
    public static String moTa(PhieuChuaRo phieu) {
        return phieu.phieu().soBienLai() + " (hộ " + phieu.maCanHo() + ", "
                + SoTien.dinhDangDong(phieu.phieu().tongTien()) + ")";
    }

    /** Bỏ phiếu chưa rõ đang giữ, để mỗi test bắt đầu từ đầu. */
    static void quenPhieuChuaRo() {
        chuaRo = null;
    }

    /**
     * Hủy phiếu thu lập nhầm trong ngày (US-014, AC-041 – AC-043). Quản
     * trị viên hủy được mọi phiếu, Thủ quỹ chỉ hủy phiếu mình lập (giả
     * định 28).
     *
     * @param phieuId mã phiếu thu
     * @param lyDo lý do hủy, bắt buộc
     * @return số biên lai của phiếu vừa hủy
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNghiepVu khi thiếu lý do, lý do quá dài, phiếu đã hủy,
     *         không lập trong ngày hoặc do người khác lập
     */
    public String huyPhieu(int phieuId, String lyDo) {
        NguoiDung nguoiHuy = PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        String daCat = kiemTraLyDo(lyDo);
        try {
            return phieuThuDao.huyPhieu(phieuId, daCat, nguoiHuy,
                    nguoiHuy.vaiTro() != VaiTro.QUAN_TRI);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
    }

    /**
     * @param lyDo lý do người dùng nhập
     * @return lý do đã bỏ khoảng trắng thừa và xuống dòng
     * @throws LoiNghiepVu khi để trống hoặc dài quá
     */
    public static String kiemTraLyDo(String lyDo) {
        // Gộp xuống dòng thành dấu cách để lý do in gọn trên biên lai.
        String daCat = lyDo == null ? ""
                : Objects.requireNonNullElse(
                        ChuNhap.gon(lyDo.replaceAll("\\s+", " ")), "");
        if (daCat.isEmpty()) {
            throw new LoiNghiepVu("Vui lòng nhập lý do hủy phiếu.");
        }
        if (daCat.length() > LY_DO_HUY_TOI_DA) {
            throw new LoiNghiepVu("Lý do hủy tối đa " + LY_DO_HUY_TOI_DA
                    + " ký tự.");
        }
        return daCat;
    }

    /**
     * Kiểm tra phiếu, không cần đăng nhập (dùng lại trong Service khác).
     *
     * @param yc dữ liệu phiếu
     * @return phiếu đã chuẩn hóa: tổng 0 đ thì không ghi hình thức
     * @throws LoiNghiepVu khi dữ liệu không hợp lệ
     */
    static YeuCauLapPhieu kiemTra(YeuCauLapPhieu yc) {
        if (yc == null || yc.hoId() <= 0) {
            throw new LoiNghiepVu("Vui lòng chọn hộ gia đình.");
        }
        List<DongPhieuThu> cacDong = yc.cacDong();
        if (cacDong == null || cacDong.isEmpty()) {
            throw new LoiNghiepVu("Phiếu chưa có khoản nào.");
        }
        BigDecimal tong = BigDecimal.ZERO;
        Set<Integer> quyDaCo = new HashSet<>();
        Set<Integer> phaiNopDaCo = new HashSet<>();
        for (DongPhieuThu d : cacDong) {
            BigDecimal soTien = d.soTien();
            if (soTien == null || soTien.signum() < 0) {
                throw new LoiNghiepVu("Số tiền không được để trống hoặc âm.");
            }
            if (soTien.stripTrailingZeros().scale() > 0) {
                throw new LoiNghiepVu("Số tiền tính theo đồng, không có số "
                        + "lẻ.");
            }
            boolean trung = d.laDongGop() ? !quyDaCo.add(d.khoanPhiId())
                    : !phaiNopDaCo.add(d.phaiNopId());
            if (trung) {
                throw new LoiNghiepVu("Mỗi khoản chỉ ghi một lần trong một "
                        + "phiếu.");
            }
            tong = tong.add(soTien);
        }
        if (tong.signum() > 0 && yc.hinhThuc() == null) {
            throw new LoiNghiepVu(LOI_THIEU_HINH_THUC);
        }
        String nguoiNop = ChuNhap.gon(yc.nguoiNop());
        String ghiChu = ChuNhap.gon(yc.ghiChu());
        if (nguoiNop != null && nguoiNop.length() > NGUOI_NOP_TOI_DA) {
            throw new LoiNghiepVu("Họ và tên người nộp tối đa "
                    + NGUOI_NOP_TOI_DA + " ký tự.");
        }
        if (ghiChu != null && ghiChu.length() > GHI_CHU_TOI_DA) {
            throw new LoiNghiepVu("Ghi chú tối đa " + GHI_CHU_TOI_DA
                    + " ký tự.");
        }
        // Giả định 30: phiếu chỉ gồm khoản 0 đ không thu tiền.
        return new YeuCauLapPhieu(yc.hoId(), cacDong,
                tong.signum() == 0 ? null : yc.hinhThuc(), nguoiNop, ghiChu);
    }
}
