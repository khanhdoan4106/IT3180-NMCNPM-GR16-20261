package com.bluemoon.service;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.ThongBaoPhiDao;
import com.bluemoon.model.DongThongBaoPhi;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.HoThongBaoPhi;
import com.bluemoon.model.ThongBaoPhiHo;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.TimKiem;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Nghiệp vụ lập và chuẩn bị dữ liệu in thông báo phí hằng tháng (US-015,
 * UC015, AC-044, AC-045). Chỉ Quản trị viên được dùng
 * ({@code ManHinh.THONG_BAO_PHI}); luôn lọc theo tháng đã chốt công nợ
 * (giả định 35) và bỏ qua khoản đã thu hoặc đã sửa về 0 đ (giả định 33).
 */
public class ThongBaoPhiService {

    private final HoGiaDinhDao hoGiaDinhDao;
    private final DotThuDao dotThuDao;
    private final ThongBaoPhiDao thongBaoPhiDao;

    /**
     * Khởi tạo dịch vụ thông báo phí.
     *
     * @param hoGiaDinhDao đọc danh sách hộ đang ở và đã chuyển đi
     * @param dotThuDao kiểm tra tháng đã chốt công nợ
     * @param thongBaoPhiDao đọc các khoản chưa đóng đến tháng thông báo
     */
    public ThongBaoPhiService(HoGiaDinhDao hoGiaDinhDao,
            DotThuDao dotThuDao, ThongBaoPhiDao thongBaoPhiDao) {
        this.hoGiaDinhDao = hoGiaDinhDao;
        this.dotThuDao = dotThuDao;
        this.thongBaoPhiDao = thongBaoPhiDao;
    }

    /**
     * Các tháng đã chốt công nợ, mới nhất ở trên.
     *
     * @return danh sách tháng đã chốt
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     */
    public List<YearMonth> danhSachThangDaChot() {
        PhanQuyen.yeuCau(ManHinh.THONG_BAO_PHI);
        return thongBaoPhiDao.danhSachThangDaChot();
    }

    /**
     * Thông tin đợt chốt công nợ của tháng.
     *
     * @param thang tháng cần xem
     * @return đợt thu nếu tháng đã chốt
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     */
    public Optional<DotThu> xemDotThu(YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.THONG_BAO_PHI);
        if (thang == null) {
            return Optional.empty();
        }
        return dotThuDao.timTheoThang(thang.atDay(1));
    }

    /**
     * Danh sách hộ kèm tổng hợp khoản cần đóng trong tháng đã chốt để hiển
     * thị trên màn Thông báo phí.
     *
     * @param thang tháng đã chốt công nợ
     * @param tuKhoa lọc theo mã căn hộ hoặc chủ hộ (bỏ qua nếu trống)
     * @param gomDaChuyenDi {@code true} để hiện thêm hộ đã chuyển đi (giả
     *        định 35: in riêng từng hộ khi cần)
     * @return danh sách hộ khớp điều kiện
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     * @throws LoiNghiepVu khi tháng chưa chọn hoặc chưa chốt công nợ
     */
    public List<HoThongBaoPhi> danhSachHo(YearMonth thang, String tuKhoa,
            boolean gomDaChuyenDi) {
        PhanQuyen.yeuCau(ManHinh.THONG_BAO_PHI);
        yeuCauThangDaChot(thang);

        Map<Integer, List<DongThongBaoPhi>> theoHo =
                nhomTheoHo(thongBaoPhiDao.layKhoanChuaDongDenThang(
                        thang.atDay(1)));

        List<HoThongBaoPhi> ketQua = new ArrayList<>();
        themHoVaoBang(hoGiaDinhDao.layDanhSachDangO(), true, thang, tuKhoa,
                theoHo, ketQua);
        if (gomDaChuyenDi) {
            themHoVaoBang(hoGiaDinhDao.layDanhSachDaChuyenDi(), false, thang,
                    tuKhoa, theoHo, ketQua);
        }
        return ketQua;
    }

    /**
     * Tạo thông báo phí cho một hộ cụ thể (AC-044, AC-045), gồm cả hộ đã
     * chuyển đi khi in riêng (giả định 35).
     *
     * @param thang tháng đã chốt công nợ
     * @param hoId mã hộ gia đình
     * @return thông báo phí chi tiết của hộ
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     * @throws LoiNghiepVu khi tháng chưa chốt, không tìm thấy hộ hoặc hộ
     *         không có khoản cần đóng (AC-045)
     */
    public ThongBaoPhiHo taoThongBaoChoHo(YearMonth thang, int hoId) {
        PhanQuyen.yeuCau(ManHinh.THONG_BAO_PHI);
        yeuCauThangDaChot(thang);
        if (hoId <= 0) {
            throw new LoiNghiepVu("Vui lòng chọn hộ gia đình.");
        }

        HoThongTin ho = timHo(hoId).orElseThrow(() -> new LoiNghiepVu(
                "Không tìm thấy hộ gia đình."));
        List<DongThongBaoPhi> chuaDong =
                thongBaoPhiDao.layKhoanChuaDongCuaHoDenThang(
                        hoId, thang.atDay(1));

        ThongBaoPhiHo thongBao = dungThongBao(thang, ho.ho(), ho.dangO(),
                chuaDong);
        if (!thongBao.coKhoanCanDong()) {
            throw new LoiNghiepVu("Hộ " + ho.ho().maCanHo()
                    + " không có khoản cần đóng.");
        }
        return thongBao;
    }

    /**
     * Tạo danh sách thông báo phí để "In cho tất cả" (giả định 35): chỉ gồm
     * các hộ đang ở còn ít nhất một khoản cần đóng.
     *
     * @param thang tháng đã chốt công nợ
     * @return danh sách thông báo phí, mỗi phần tử tương ứng một trang in
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     * @throws LoiNghiepVu khi tháng chưa chốt hoặc không có hộ đang ở nào còn
     *         khoản cần đóng
     */
    public List<ThongBaoPhiHo> taoThongBaoTatCa(YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.THONG_BAO_PHI);
        yeuCauThangDaChot(thang);

        Map<Integer, List<DongThongBaoPhi>> theoHo =
                nhomTheoHo(thongBaoPhiDao.layKhoanChuaDongDenThang(
                        thang.atDay(1)));

        List<ThongBaoPhiHo> ketQua = new ArrayList<>();
        for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDangO()) {
            List<DongThongBaoPhi> chuaDong = theoHo.getOrDefault(
                    ho.id(), List.of());
            ThongBaoPhiHo tb = dungThongBao(thang, ho, true, chuaDong);
            if (tb.coKhoanCanDong()) {
                ketQua.add(tb);
            }
        }
        if (ketQua.isEmpty()) {
            throw new LoiNghiepVu("Không có hộ đang ở nào còn khoản cần "
                    + "đóng trong tháng "
                    + thang.format(ChotCongNoService.DINH_DANG_THANG) + ".");
        }
        return ketQua;
    }

    private void yeuCauThangDaChot(YearMonth thang) {
        if (thang == null) {
            throw new LoiNghiepVu("Vui lòng chọn tháng đã chốt công nợ.");
        }
        if (dotThuDao.timTheoThang(thang.atDay(1)).isEmpty()) {
            throw new LoiNghiepVu("Tháng "
                    + thang.format(ChotCongNoService.DINH_DANG_THANG)
                    + " chưa được chốt công nợ.");
        }
    }

    private Optional<HoThongTin> timHo(int hoId) {
        for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDangO()) {
            if (ho.id() == hoId) {
                return Optional.of(new HoThongTin(ho, true));
            }
        }
        for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDaChuyenDi()) {
            if (ho.id() == hoId) {
                return Optional.of(new HoThongTin(ho, false));
            }
        }
        return Optional.empty();
    }

    private static Map<Integer, List<DongThongBaoPhi>> nhomTheoHo(
            List<ThongBaoPhiDao.KhoanChuaDongHo> ds) {
        Map<Integer, List<DongThongBaoPhi>> nhom = new LinkedHashMap<>();
        for (ThongBaoPhiDao.KhoanChuaDongHo item : ds) {
            nhom.computeIfAbsent(item.hoId(), k -> new ArrayList<>())
                    .add(item.dong());
        }
        return nhom;
    }

    private static void themHoVaoBang(List<HoGiaDinh> danhSach, boolean dangO,
            YearMonth thang, String tuKhoa,
            Map<Integer, List<DongThongBaoPhi>> theoHo,
            List<HoThongBaoPhi> ketQua) {
        for (HoGiaDinh ho : danhSach) {
            if (!khopTuKhoa(ho, tuKhoa)) {
                continue;
            }
            ThongBaoPhiHo tb = dungThongBao(thang, ho, dangO,
                    theoHo.getOrDefault(ho.id(), List.of()));
            ketQua.add(new HoThongBaoPhi(
                    ho.id(), ho.maCanHo(), ho.tenChuHo(), dangO,
                    tb.cacKhoanThangNay().size(), tb.tongThangNay(),
                    tb.cacKhoanNoTruoc().size(), tb.tongNoTruoc(),
                    tb.tongCanDong()));
        }
    }

    private static boolean khopTuKhoa(HoGiaDinh ho, String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return true;
        }
        return TimKiem.khop(ho.maCanHo(), tuKhoa)
                || TimKiem.khop(ho.tenChuHo(), tuKhoa);
    }

    private static ThongBaoPhiHo dungThongBao(YearMonth thang, HoGiaDinh ho,
            boolean dangO, List<DongThongBaoPhi> chuaDong) {
        List<DongThongBaoPhi> thangNay = new ArrayList<>();
        List<DongThongBaoPhi> noTruoc = new ArrayList<>();
        BigDecimal tongThangNay = BigDecimal.ZERO;
        BigDecimal tongNoTruoc = BigDecimal.ZERO;

        for (DongThongBaoPhi d : chuaDong) {
            if (d.soTien() == null || d.soTien().signum() <= 0) {
                continue;
            }
            if (d.thangDot().equals(thang)) {
                thangNay.add(d);
                tongThangNay = tongThangNay.add(d.soTien());
            } else if (d.thangDot().isBefore(thang)) {
                noTruoc.add(d);
                tongNoTruoc = tongNoTruoc.add(d.soTien());
            }
        }
        BigDecimal tongCanDong = tongThangNay.add(tongNoTruoc);
        return new ThongBaoPhiHo(thang, ho.id(), ho.maCanHo(), ho.tenChuHo(),
                dangO, List.copyOf(thangNay), List.copyOf(noTruoc),
                tongThangNay, tongNoTruoc, tongCanDong);
    }

    private record HoThongTin(HoGiaDinh ho, boolean dangO) {
    }
}
