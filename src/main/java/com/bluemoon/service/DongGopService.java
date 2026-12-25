package com.bluemoon.service;

import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ghi nhận đóng góp tự nguyện (US-007, UC018): một hộ ghi được nhiều quỹ
 * đang mở trong một lần, mỗi quỹ một dòng của cùng phiếu thu (AC-022,
 * AC-024); 0 đ là "không đóng", khác "chưa thu" (AC-023, giả định 29).
 * Quản trị viên và Thủ quỹ được dùng ({@code ManHinh.THU_PHI}).
 */
public class DongGopService {

    private final HoGiaDinhDao hoGiaDinhDao;
    private final KhoanPhiDao khoanPhiDao;
    private final PhieuThuDao phieuThuDao;
    private final PhieuThuService phieuThuService;
    private final Clock dongHo;

    /**
     * Dùng đồng hồ hệ thống.
     *
     * @param hoGiaDinhDao đọc hộ đang ở
     * @param khoanPhiDao đọc các quỹ
     * @param phieuThuDao lập phiếu, đọc đóng góp đã ghi
     */
    public DongGopService(HoGiaDinhDao hoGiaDinhDao, KhoanPhiDao khoanPhiDao,
            PhieuThuDao phieuThuDao) {
        this(hoGiaDinhDao, khoanPhiDao, phieuThuDao,
                Clock.systemDefaultZone());
    }

    /**
     * Dùng đồng hồ chỉ định (test).
     *
     * @param hoGiaDinhDao đọc hộ đang ở
     * @param khoanPhiDao đọc các quỹ
     * @param phieuThuDao lập phiếu, đọc đóng góp đã ghi
     * @param dongHo đồng hồ để biết quỹ nào đang mở
     */
    public DongGopService(HoGiaDinhDao hoGiaDinhDao, KhoanPhiDao khoanPhiDao,
            PhieuThuDao phieuThuDao, Clock dongHo) {
        this.hoGiaDinhDao = hoGiaDinhDao;
        this.khoanPhiDao = khoanPhiDao;
        this.phieuThuDao = phieuThuDao;
        this.phieuThuService = new PhieuThuService(phieuThuDao);
        this.dongHo = dongHo;
    }

    /**
     * Các hộ đang ở để chọn hộ đóng góp (giả định 39: hộ đã chuyển đi
     * không ghi đóng góp).
     *
     * @return danh sách hộ đang ở
     */
    public List<HoGiaDinh> danhSachHo() {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        return hoGiaDinhDao.layDanhSachDangO();
    }

    /**
     * Các quỹ tự nguyện đang thu hôm nay: trạng thái đang thu và hôm nay
     * nằm trong thời gian thu của quỹ.
     *
     * @return danh sách quỹ đang mở
     */
    public List<KhoanPhi> quyDangMo() {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        LocalDate homNay = LocalDate.now(dongHo);
        List<KhoanPhi> ketQua = new ArrayList<>();
        for (KhoanPhi kp : khoanPhiDao.layDanhSach()) {
            if (kp.loai() == LoaiKhoanPhi.TU_NGUYEN
                    && kp.trangThai() == TrangThaiKhoanPhi.DANG_THU
                    && !kp.tuNgay().isAfter(homNay)
                    && (kp.denNgay() == null
                            || !kp.denNgay().isBefore(homNay))) {
                ketQua.add(kp);
            }
        }
        return ketQua;
    }

    /**
     * Tình trạng đóng góp của hộ theo từng quỹ.
     *
     * @param hoId mã hộ
     * @return theo mã quỹ; quỹ chưa có trong bản đồ là "chưa thu"
     */
    public Map<Integer, TrangThaiDongGop> dongGopCuaHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        return phieuThuDao.dongGopCuaHo(hoId);
    }

    /**
     * Ghi đóng góp của một hộ cho các quỹ đang mở thành một phiếu thu.
     *
     * @param hoId hộ đóng góp
     * @param soTienTheoQuy số tiền theo mã quỹ, giữ thứ tự nhập; 0 đ là
     *        không đóng
     * @param hinhThuc hình thức thanh toán, bắt buộc khi tổng lớn hơn 0
     * @param nguoiNop họ tên người nộp, tùy chọn
     * @param ghiChu ghi chú, tùy chọn
     * @return phiếu vừa lập
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNghiepVu khi chưa nhập quỹ nào, quỹ không còn mở hoặc ghi
     *         0 đ cho quỹ đã có lần ghi
     */
    public PhieuThu ghiDongGop(int hoId,
            Map<Integer, BigDecimal> soTienTheoQuy,
            HinhThucThanhToan hinhThuc, String nguoiNop, String ghiChu) {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        phieuThuService.kiemPhieuTruoc();
        List<DongPhieuThu> cacDong = taoCacDongGop(hoId, soTienTheoQuy);
        return phieuThuService.lapPhieu(new YeuCauLapPhieu(hoId, cacDong,
                hinhThuc, nguoiNop, ghiChu));
    }

    /**
     * Lập một phiếu gồm các khoản bắt buộc đã chọn và đóng góp kèm theo
     * (US-011). Được phép chỉ có khoản bắt buộc hoặc chỉ có đóng góp.
     *
     * @param hoId hộ nộp tiền
     * @param khoanBatBuoc các khoản phải nộp đã chọn, có thể rỗng
     * @param soTienTheoQuy số tiền theo mã quỹ, có thể rỗng
     * @param hinhThuc hình thức thanh toán, bắt buộc khi tổng lớn hơn 0
     * @param nguoiNop họ tên người nộp, tùy chọn
     * @param ghiChu ghi chú, tùy chọn
     * @return phiếu vừa lập
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNghiepVu khi không chọn khoản nào và không nhập quỹ nào,
     *         hoặc phiếu không hợp lệ
     */
    public PhieuThu thuTien(int hoId, List<DongPhieuThu> khoanBatBuoc,
            Map<Integer, BigDecimal> soTienTheoQuy,
            HinhThucThanhToan hinhThuc, String nguoiNop, String ghiChu) {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        phieuThuService.kiemPhieuTruoc();
        List<DongPhieuThu> cacDong = new ArrayList<>(khoanBatBuoc);
        if (!soTienTheoQuy.isEmpty()) {
            cacDong.addAll(taoCacDongGop(hoId, soTienTheoQuy));
        }
        if (cacDong.isEmpty()) {
            throw new LoiNghiepVu("Vui lòng chọn khoản cần thu hoặc nhập tiền "
                    + "đóng góp.");
        }
        return phieuThuService.lapPhieu(new YeuCauLapPhieu(hoId, cacDong,
                hinhThuc, nguoiNop, ghiChu));
    }

    /** Kiểm tra và tạo các dòng quỹ để ghép vào phiếu thu chung. */
    public List<DongPhieuThu> taoCacDongGop(int hoId,
            Map<Integer, BigDecimal> soTienTheoQuy) {
        PhanQuyen.yeuCau(ManHinh.THU_PHI);
        if (hoId <= 0) {
            throw new LoiNghiepVu("Vui lòng chọn hộ gia đình.");
        }
        if (soTienTheoQuy == null || soTienTheoQuy.isEmpty()) {
            throw new LoiNghiepVu("Vui lòng nhập số tiền cho ít nhất một quỹ. "
                    + "Ghi 0 nếu hộ không đóng góp.");
        }
        Map<Integer, KhoanPhi> dangMo = new LinkedHashMap<>();
        for (KhoanPhi kp : quyDangMo()) {
            dangMo.put(kp.id(), kp);
        }
        Map<Integer, TrangThaiDongGop> daGhi =
                phieuThuDao.dongGopCuaHo(hoId);
        List<DongPhieuThu> cacDong = new ArrayList<>();
        for (Map.Entry<Integer, BigDecimal> muc : soTienTheoQuy.entrySet()) {
            KhoanPhi quy = dangMo.get(muc.getKey());
            if (quy == null) {
                throw new LoiNghiepVu("Quỹ được chọn không còn mở. Vui lòng "
                        + "bấm “Tải lại” rồi chọn lại.");
            }
            BigDecimal soTien = muc.getValue();
            // Giả định 29: 0 đ chỉ ghi khi hộ chưa có lần nào cho quỹ.
            if (soTien != null && soTien.signum() == 0
                    && daGhi.containsKey(quy.id())) {
                throw new LoiNghiepVu("Hộ đã có lần ghi cho " + quy.ten() + " "
                        + "nên không thể ghi 0 đ.");
            }
            cacDong.add(DongPhieuThu.dongGop(quy.id(), soTien));
        }
        return cacDong;
    }
}
