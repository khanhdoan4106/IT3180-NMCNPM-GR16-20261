package com.bluemoon.service;

import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangDuLieu;
import com.bluemoon.model.VaiTro;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

/**
 * Nghiệp vụ xem và in biên lai (US-013). Mọi hàm chỉ cho vai trò mở được
 * màn Phiếu thu (phan-quyen.md mục 1).
 */
public class BienLaiService {

    private final BienLaiDao bienLaiDao;

    /**
     * @param bienLaiDao DAO đọc phiếu thu
     */
    public BienLaiService(BienLaiDao bienLaiDao) {
        this.bienLaiDao = bienLaiDao;
    }

    /**
     * Các phiếu khớp bộ lọc, mới nhất trước.
     *
     * @param loc bộ lọc
     * @param sauId lấy tiếp sau phiếu này, {@code null} thì lấy từ đầu
     * @param soDong số phiếu cần lấy
     * @return các phiếu kèm tổng số phiếu khớp
     */
    public TrangDuLieu<BienLai> tim(LocPhieuThu loc, Integer sauId,
            int soDong) {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        return new TrangDuLieu<>(bienLaiDao.tim(loc, sauId, soDong),
                bienLaiDao.dem(loc));
    }

    /**
     * Các phiếu người đang đăng nhập vừa lập, kể cả phiếu đã hủy.
     *
     * @param soPhieu số phiếu nhiều nhất
     * @return phiếu mới nhất trước
     */
    public List<BienLai> phieuToiVuaLap(int soPhieu) {
        NguoiDung toi = PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        return bienLaiDao.phieuVuaLap(toi.id(), soPhieu);
    }

    /**
     * Tháng mở sẵn: tháng này, tháng này chưa có phiếu thì tháng gần nhất
     * có phiếu, kể cả phiếu đã hủy (giả định 91).
     *
     * @param hienTai tháng hiện tại
     * @return tháng nên xem trước
     */
    public YearMonth thangMoSan(YearMonth hienTai) {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        return bienLaiDao.cacThangCoPhieu().stream()
                .filter(t -> !t.isAfter(hienTai))
                .max(Comparator.naturalOrder()).orElse(hienTai);
    }

    /**
     * Các tháng chọn được: mọi tháng đã có phiếu và luôn có tháng này.
     *
     * @param hienTai tháng hiện tại
     * @return các tháng, mới nhất trước
     */
    public List<YearMonth> cacThangChonDuoc(YearMonth hienTai) {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        TreeSet<YearMonth> cacThang =
                new TreeSet<>(Comparator.reverseOrder());
        cacThang.add(hienTai);
        cacThang.addAll(bienLaiDao.cacThangCoPhieu());
        return List.copyOf(cacThang);
    }

    /**
     * @param phieuId mã phiếu thu
     * @return thông tin phiếu nếu tồn tại
     */
    public Optional<BienLai> tim(int phieuId) {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        return bienLaiDao.tim(phieuId);
    }

    /**
     * Vì sao người đang đăng nhập không hủy được phiếu này, để màn hình
     * tắt nút trước. {@link PhieuThuService#huyPhieu} vẫn kiểm lại khi đã
     * khóa phiếu; "trong ngày" theo giờ máy chủ lúc đọc danh sách.
     *
     * @param phieu phiếu chưa hủy
     * @return câu giải thích; rỗng khi hủy được
     */
    public Optional<String> lyDoKhongHuy(BienLai phieu) {
        NguoiDung nguoi = PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        if (nguoi.vaiTro() != VaiTro.QUAN_TRI
                && phieu.nguoiThuId() != nguoi.id()) {
            return Optional.of("Phiếu do người khác lập. Thủ quỹ chỉ có thể "
                    + "hủy phiếu do mình lập.");
        }
        return phieu.trongNgay() ? Optional.empty()
                : Optional.of("Phiếu không lập trong hôm nay nên không thể "
                + "hủy.");
    }

    /**
     * Phiếu 0 đ (hộ không đóng góp) chỉ để ghi nhận, không có biên lai.
     *
     * @param tongTien tổng tiền của phiếu
     * @return {@code true} khi phiếu có thu tiền
     */
    public static boolean coBienLai(BigDecimal tongTien) {
        return tongTien.signum() > 0;
    }

    /**
     * Kiểm tra phiếu đủ điều kiện xem/in.
     *
     * @param bienLai phiếu cần in
     */
    public static void kiemTraDuocIn(BienLai bienLai) {
        PhanQuyen.yeuCau(ManHinh.PHIEU_THU);
        if (bienLai == null) {
            throw new IllegalArgumentException("Vui lòng chọn phiếu thu.");
        }
        if (!coBienLai(bienLai.tongTien())) {
            throw new IllegalArgumentException(
                    "Phiếu không thu tiền nên không có biên lai.");
        }
    }

    /**
     * Gọi trước khi gửi tới máy in: tài khoản bị khóa thì không được in.
     *
     * @throws com.bluemoon.dao.LoiTaiKhoanHetQuyen khi tài khoản đã bị khóa
     *         hoặc đổi vai trò
     */
    public void kiemTraNguoiIn() {
        bienLaiDao.kiemTraNguoiIn(PhanQuyen.yeuCau(ManHinh.PHIEU_THU));
    }

    /**
     * Ghi nhận một lần in thành công.
     *
     * @param phieuId mã phiếu
     * @return số lần in mới
     */
    public int ghiNhanDaIn(int phieuId) {
        return bienLaiDao.ghiNhanDaIn(phieuId,
                PhanQuyen.yeuCau(ManHinh.PHIEU_THU));
    }
}
