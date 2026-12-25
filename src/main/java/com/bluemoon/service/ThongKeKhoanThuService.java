package com.bluemoon.service;

import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.ThongKeKhoanThuDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HoThuKhoan;
import com.bluemoon.model.KetQuaThongKeKhoanThu;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.TongQuanKhoanThu;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Nghiệp vụ thống kê tổng thu theo khoản (US-019, AC-117). */
public class ThongKeKhoanThuService {

    private static final DateTimeFormatter DINH_DANG_THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final KhoanPhiDao khoanPhiDao;
    private final ThongKeKhoanThuDao thongKeDao;

    /**
     * Dùng DAO chỉ định.
     *
     * @param khoanPhiDao DAO danh mục khoản thu
     * @param thongKeDao DAO truy vấn số liệu
     */
    public ThongKeKhoanThuService(KhoanPhiDao khoanPhiDao,
            ThongKeKhoanThuDao thongKeDao) {
        this.khoanPhiDao = khoanPhiDao;
        this.thongKeDao = thongKeDao;
    }

    /**
     * Danh sách khoản thu của chung cư để chọn thống kê, bỏ khoản thu hộ.
     *
     * @return danh sách khoản thu
     */
    public List<KhoanPhi> danhSachKhoan() {
        PhanQuyen.yeuCau(ManHinh.THONG_KE_KHOAN_THU);
        return khoanPhiDao.layDanhSach().stream()
                .filter(kp -> kp.cachTinh() != CachTinhPhi.THU_HO)
                .toList();
    }

    /**
     * Các tháng đã chốt có khoản phải nộp.
     *
     * @param khoanPhiId mã khoản thu
     * @return các tháng đã chốt
     */
    public List<YearMonth> cacThangDaChot(int khoanPhiId) {
        PhanQuyen.yeuCau(ManHinh.THONG_KE_KHOAN_THU);
        KhoanPhi khoan = timKhoan(khoanPhiId);
        if (khoan.loai() != LoaiKhoanPhi.BAT_BUOC) {
            return List.of();
        }
        return thongKeDao.cacThangDaChot(khoanPhiId);
    }

    /**
     * Mọi tháng đã chốt công nợ, cho bảng tổng quan.
     *
     * @return các tháng đã chốt
     */
    public List<YearMonth> cacThangDaChot() {
        PhanQuyen.yeuCau(ManHinh.THONG_KE_KHOAN_THU);
        return thongKeDao.cacThangDaChot();
    }

    /**
     * Tình hình thu mọi khoản bắt buộc trong một tháng, không gồm thu hộ.
     *
     * @param thang tháng đã chốt
     * @return mỗi khoản một dòng, chưa có dòng tổng
     */
    public List<TongQuanKhoanThu> tongQuan(YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.THONG_KE_KHOAN_THU);
        return thongKeDao.tongQuan(thang);
    }

    /**
     * Tính tổng thu của khoản theo đợt quy định, kèm tình hình từng hộ.
     *
     * @param khoanPhiId mã khoản thu
     * @param thang tháng chốt với khoản bắt buộc, null với khoản tự nguyện
     * @return kết quả tổng thu
     */
    public KetQuaThongKeKhoanThu thongKe(int khoanPhiId, YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.THONG_KE_KHOAN_THU);
        KhoanPhi khoan = timKhoan(khoanPhiId);
        String moTa;
        List<HoThuKhoan> cacHo;
        if (khoan.loai() == LoaiKhoanPhi.BAT_BUOC) {
            if (thang == null || !thongKeDao.cacThangDaChot(khoanPhiId)
                    .contains(thang)) {
                throw new IllegalArgumentException(
                        "Vui lòng chọn tháng đã chốt của khoản thu.");
            }
            moTa = thang.format(DINH_DANG_THANG);
            cacHo = thongKeDao.cacHoPhaiNop(khoanPhiId, thang);
        } else {
            moTa = DINH_DANG_NGAY.format(khoan.tuNgay())
                    + " – " + DINH_DANG_NGAY.format(khoan.denNgay());
            thang = null;
            cacHo = thongKeDao.cacHoDongGop(khoanPhiId);
        }
        BigDecimal tong = thongKeDao.tongThu(khoanPhiId, thang);
        return new KetQuaThongKeKhoanThu(khoan, moTa,
                tong == null ? BigDecimal.ZERO : tong, cacHo);
    }

    private KhoanPhi timKhoan(int id) {
        KhoanPhi khoan = khoanPhiDao.timTheoId(id).orElseThrow(
                () -> new IllegalArgumentException(
                        "Không tìm thấy khoản thu đã chọn."));
        if (khoan.cachTinh() == CachTinhPhi.THU_HO) {
            throw new IllegalArgumentException(
                    "Tiền điện, nước, internet không có trong thống kê theo "
                    + "khoản thu.");
        }
        return khoan;
    }
}