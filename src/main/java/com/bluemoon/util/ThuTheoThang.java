package com.bluemoon.util;

import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.ThuTrongNgay;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Các số của màn Báo cáo thu, tính từ cùng một danh sách phiếu nên ô tổng,
 * bảng và hai biểu đồ luôn khớp nhau.
 */
public final class ThuTheoThang {

    /** Mỗi khoảng bảy ngày; khoảng cuối tới hết tháng. */
    private static final int BAY_NGAY = 7;

    /**
     * Một khoảng ngày trong tháng.
     *
     * @param tu ngày đầu
     * @param den ngày cuối
     */
    public record Khoang(LocalDate tu, LocalDate den) {

        /** @return vd "8–14" */
        public String ten() {
            return tu.getDayOfMonth() == den.getDayOfMonth()
                    ? String.valueOf(tu.getDayOfMonth())
                    : tu.getDayOfMonth() + "–" + den.getDayOfMonth();
        }

        /**
         * Phiếu có thu trong khoảng này không.
         *
         * @param phieu phiếu cần xét
         * @return {@code true} khi ngày thu nằm trong khoảng
         */
        public boolean chua(DongBaoCaoThu phieu) {
            LocalDate ngay = phieu.thoiDiem().toLocalDate();
            return !ngay.isBefore(tu) && !ngay.isAfter(den);
        }
    }

    private ThuTheoThang() {
    }

    /**
     * Chia tháng thành 1–7, 8–14, 15–21, 22–28 và 29 tới hết tháng; tháng
     * 28 ngày chỉ có bốn khoảng.
     *
     * @param thang tháng cần chia
     * @return các khoảng theo thứ tự
     */
    public static List<Khoang> cacKhoang(YearMonth thang) {
        List<Khoang> ketQua = new ArrayList<>();
        for (int dau = 1; dau <= thang.lengthOfMonth(); dau += BAY_NGAY) {
            ketQua.add(new Khoang(thang.atDay(dau), thang.atDay(Math.min(
                    dau + BAY_NGAY - 1, thang.lengthOfMonth()))));
        }
        return ketQua;
    }

    /**
     * Mọi phiếu của tháng, mỗi biên lai một dòng với đủ tiền chung cư và
     * tiền thu hộ, đúng số tiền ghi trên biên lai.
     *
     * @param baoCao báo cáo của tháng
     * @return các phiếu theo thứ tự thu
     */
    public static List<DongBaoCaoThu> moiPhieu(BaoCaoThu baoCao) {
        Map<String, DongBaoCaoThu> theoSo = new LinkedHashMap<>();
        Stream.concat(baoCao.cacPhieu().stream(),
                baoCao.thuHo().cacPhieu().stream()).forEach(p ->
                theoSo.merge(p.soBienLai(), p, ThuTheoThang::gop));
        List<DongBaoCaoThu> ketQua = new ArrayList<>();
        theoSo.values().stream().sorted(Comparator
                .comparing(DongBaoCaoThu::thoiDiem)
                .thenComparing(DongBaoCaoThu::soBienLai))
                .forEach(p -> ketQua.add(new DongBaoCaoThu(
                        ketQua.size() + 1, p.soBienLai(), p.maCanHo(),
                        p.tenChuHo(), p.tienTheoKhoan(), p.tongTien(),
                        p.thoiDiem(), p.hinhThuc(), p.ghiChu())));
        return ketQua;
    }

    private static DongBaoCaoThu gop(DongBaoCaoThu a, DongBaoCaoThu b) {
        Map<Integer, BigDecimal> tien = new HashMap<>(a.tienTheoKhoan());
        b.tienTheoKhoan().forEach((k, v) -> tien.merge(k, v,
                BigDecimal::add));
        return new DongBaoCaoThu(a.stt(), a.soBienLai(), a.maCanHo(),
                a.tenChuHo(), tien, a.tongTien().add(b.tongTien()),
                a.thoiDiem(), a.hinhThuc(), a.ghiChu());
    }

    /**
     * Cộng tiền theo hình thức.
     *
     * @param cacPhieu các phiếu cần cộng
     * @return số phiếu, tiền mặt, chuyển khoản
     */
    public static ThuTrongNgay cong(List<DongBaoCaoThu> cacPhieu) {
        BigDecimal tienMat = BigDecimal.ZERO;
        BigDecimal chuyenKhoan = BigDecimal.ZERO;
        for (DongBaoCaoThu p : cacPhieu) {
            // Phiếu 0 đ không có hình thức, cộng vào đâu cũng bằng 0.
            if (p.hinhThuc() == HinhThucThanhToan.CHUYEN_KHOAN) {
                chuyenKhoan = chuyenKhoan.add(p.tongTien());
            } else {
                tienMat = tienMat.add(p.tongTien());
            }
        }
        return new ThuTrongNgay(cacPhieu.size(), tienMat, chuyenKhoan);
    }

    /**
     * Tiền cộng dồn tới từng ngày.
     *
     * @param thang tháng cần xem
     * @param homNay ngày hiện tại
     * @param cacPhieu các phiếu của tháng
     * @return mỗi ngày một số, dừng ở hôm nay với tháng hiện tại; tháng
     *         chưa tới thì rỗng
     */
    public static List<BigDecimal> congDon(YearMonth thang,
            LocalDate homNay, List<DongBaoCaoThu> cacPhieu) {
        BigDecimal[] theoNgay = new BigDecimal[thang.lengthOfMonth()];
        Arrays.fill(theoNgay, BigDecimal.ZERO);
        for (DongBaoCaoThu p : cacPhieu) {
            int ngay = p.thoiDiem().getDayOfMonth() - 1;
            theoNgay[ngay] = theoNgay[ngay].add(p.tongTien());
        }
        List<BigDecimal> ketQua = new ArrayList<>();
        BigDecimal tong = BigDecimal.ZERO;
        for (int i = 0; i < theoNgay.length
                && !thang.atDay(i + 1).isAfter(homNay); i++) {
            tong = tong.add(theoNgay[i]);
            ketQua.add(tong);
        }
        return ketQua;
    }

    /**
     * Phần trăm tiền mặt trên tổng, làm tròn; chuyển khoản là phần còn lại
     * nên hai số luôn đủ 100. Có tiền thì không ghi 0% hay 100%.
     *
     * @param thu tiền mặt và chuyển khoản
     * @return phần trăm tiền mặt, -1 khi tổng bằng 0
     */
    public static int phanTramTienMat(ThuTrongNgay thu) {
        if (thu.tong().signum() <= 0) {
            return -1;
        }
        int tyLe = thu.tienMat().multiply(BigDecimal.valueOf(100))
                .divide(thu.tong(), 0, RoundingMode.HALF_UP).intValue();
        return thu.tienMat().signum() == 0 ? 0
                : thu.chuyenKhoan().signum() == 0 ? 100
                : Math.max(1, Math.min(99, tyLe));
    }
}
