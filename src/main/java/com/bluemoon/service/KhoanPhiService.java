package com.bluemoon.service;

import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauTaoKhoanTuNguyen;
import com.bluemoon.util.ChuNhap;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.TimKiem;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Nghiệp vụ quản lý danh mục khoản thu, tính phí tự động và cập nhật đơn giá
 * (US-005, US-006, EPIC-02). Mọi thao tác kiểm quyền bằng {@link PhanQuyen}.
 */
public class KhoanPhiService {

    /** Độ dài tên tối đa cho phép. */
    public static final int TEN_TOI_DA = 100;

    /** Ghi chú tối đa (cột khoan_phi.ghi_chu). */
    private static final int GHI_CHU_TOI_DA = 255;

    /** Đơn giá phí dịch vụ tối thiểu: 2.500 đ/m² (AC-015, AC-017). */
    public static final BigDecimal PHI_DICH_VU_TOI_THIEU =
            BigDecimal.valueOf(2500);

    /** Đơn giá phí dịch vụ tối đa: 16.500 đ/m² (AC-015, AC-017). */
    public static final BigDecimal PHI_DICH_VU_TOI_DA =
            BigDecimal.valueOf(16500);

    /** Đơn giá phí quản lý tối thiểu: 7.000 đ/m² (AC-016, giả định 14). */
    public static final BigDecimal PHI_QUAN_LY_TOI_THIEU =
            BigDecimal.valueOf(7000);

    /**
     * Đơn giá, số tiền cố định lớn nhất: 100 triệu đồng. Vừa cột
     * khoan_phi.don_gia DECIMAL(12, 2), và diện tích lớn nhất 9.999,99 m²
     * nhân mức này vẫn vừa phai_nop.so_tien DECIMAL(14, 2).
     */
    public static final BigDecimal DON_GIA_TOI_DA =
            BigDecimal.valueOf(100_000_000);

    /**
     * Các ô nhập trên form tạo khoản thu tự nguyện, phục vụ báo lỗi từng ô
     * theo quy ước giao diện.
     */
    public enum O {
        /** Tên khoản thu. */
        TEN,
        /** Cách tính đóng góp. */
        CACH_TINH,
        /** Số tiền cố định nếu có. */
        DON_GIA,
        /** Ngày bắt đầu đợt thu. */
        TU_NGAY,
        /** Ngày kết thúc đợt thu. */
        DEN_NGAY,
        /** Ghi chú khoản thu. */
        GHI_CHU
    }

    private final KhoanPhiDao khoanPhiDao;

    /**
     * Khởi tạo service với DAO được chỉ định.
     *
     * @param khoanPhiDao DAO truy cập dữ liệu khoản phí
     */
    public KhoanPhiService(KhoanPhiDao khoanPhiDao) {
        this.khoanPhiDao = khoanPhiDao;
    }

    /**
     * Lấy toàn bộ danh sách các khoản thu trong hệ thống (AC-019).
     *
     * @return danh sách khoản thu
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     */
    public List<KhoanPhi> layDanhSach() {
        PhanQuyen.yeuCau(ManHinh.DANH_MUC_KHOAN_THU);
        return khoanPhiDao.layDanhSach();
    }

    /**
     * Tìm kiếm khoản thu theo tên (không phân biệt hoa thường và dấu).
     *
     * @param tuKhoa từ khóa người dùng gõ
     * @return danh sách khoản thu khớp từ khóa
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     */
    public List<KhoanPhi> timKiem(String tuKhoa) {
        List<KhoanPhi> danhSach = layDanhSach();
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return danhSach;
        }
        List<KhoanPhi> ketQua = new ArrayList<>();
        for (KhoanPhi kp : danhSach) {
            if (TimKiem.khop(kp.ten(), tuKhoa)) {
                ketQua.add(kp);
            }
        }
        return ketQua;
    }

    /**
     * Các khoản phí bắt buộc có đơn giá, không lọc theo từ khóa tìm kiếm,
     * dùng cho ô chọn đổi đơn giá và phần tính thử (US-005, US-024).
     *
     * @return danh sách khoản bắt buộc
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     */
    public List<KhoanPhi> layKhoanBatBuoc() {
        List<KhoanPhi> ketQua = new ArrayList<>();
        for (KhoanPhi kp : layDanhSach()) {
            if (kp.loai() == LoaiKhoanPhi.BAT_BUOC
                    && kp.cachTinh() != CachTinhPhi.THU_HO
                    && kp.donGia() != null) {
                ketQua.add(kp);
            }
        }
        return ketQua;
    }

    /**
     * Tạo một khoản thu tự nguyện mới theo từng đợt (US-006, AC-019..AC-021).
     *
     * @param yc dữ liệu khoản thu cần tạo
     * @return mã định danh của khoản thu vừa tạo
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     * @throws LoiNhapLieu khi thông tin nhập vào không hợp lệ hoặc bị trùng
     */
    public int taoKhoanTuNguyen(YeuCauTaoKhoanTuNguyen yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(
                ManHinh.DANH_MUC_KHOAN_THU);

        KhoanPhi moi = kiemTraKhoanTuNguyen(0, yc);

        // AC-020: kiểm tra trùng tên trong cùng đợt (cùng ngày bắt đầu)
        if (khoanPhiDao.tonTaiTenTrongDot(moi.ten(), moi.tuNgay())) {
            throw loiTrungTen(moi.ten());
        }

        return khoanPhiDao.them(moi, nguoiDung);
    }

    /**
     * Sửa khoản thu tự nguyện đang thu (US-030, AC-089..AC-091, AC-093).
     *
     * @param id mã khoản thu
     * @param yc thông tin mới
     * @return {@code false} khi không có gì đổi; không ghi gì
     * @throws LoiKhongCoQuyen khi không phải Quản trị viên
     * @throws LoiNhapLieu khi thông tin nhập vào không hợp lệ hoặc bị trùng
     * @throws IllegalArgumentException khi khoản không sửa được (bắt buộc,
     *         đã đóng) hoặc thời gian thu bỏ sót phiếu đã lập
     */
    public boolean suaKhoanTuNguyen(int id, YeuCauTaoKhoanTuNguyen yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(
                ManHinh.DANH_MUC_KHOAN_THU);
        KhoanPhi moi = kiemTraKhoanTuNguyen(id, yc);
        if (khoanPhiDao.tonTaiTenKhac(moi.ten(), moi.tuNgay(), id)) {
            throw loiTrungTen(moi.ten());
        }
        return khoanPhiDao.suaTuNguyen(moi, nguoiDung);
    }

    /**
     * Đóng khoản tự nguyện: không còn ở màn Đóng góp, vẫn có trong thống
     * kê, báo cáo (AC-092).
     *
     * @param id mã khoản thu
     */
    public void dongKhoan(int id) {
        khoanPhiDao.doiTrangThai(id, TrangThaiKhoanPhi.DA_DONG,
                PhanQuyen.yeuCau(ManHinh.DANH_MUC_KHOAN_THU));
    }

    /**
     * Mở lại khoản đã đóng (AC-092, giả định 59).
     *
     * @param id mã khoản thu
     */
    public void moLaiKhoan(int id) {
        khoanPhiDao.doiTrangThai(id, TrangThaiKhoanPhi.DANG_THU,
                PhanQuyen.yeuCau(ManHinh.DANH_MUC_KHOAN_THU));
    }

    private static LoiNhapLieu loiTrungTen(String ten) {
        return new LoiNhapLieu(Collections.singletonMap(O.TEN,
                String.format(KhoanPhiDao.LOI_TRUNG_TEN, ten)));
    }

    /** Kiểm tra form khoản tự nguyện, dùng chung cho tạo và sửa. */
    private KhoanPhi kiemTraKhoanTuNguyen(int id,
            YeuCauTaoKhoanTuNguyen yc) {
        if (yc == null) {
            throw new LoiNghiepVu("Dữ liệu khoản thu không hợp lệ.");
        }
        Map<O, String> loi = new LinkedHashMap<>();
        String tenChuanHoa = kiemTraTen(yc.ten(), loi);
        kiemTraCachTinhVaDonGia(yc.cachTinh(), yc.donGia(), loi);
        kiemTraThoiGian(yc.tuNgay(), yc.denNgay(), loi);
        String ghiChuLuu = ChuNhap.gon(yc.ghiChu());
        if (ghiChuLuu != null && ghiChuLuu.length() > GHI_CHU_TOI_DA) {
            loi.put(O.GHI_CHU, "Ghi chú tối đa " + GHI_CHU_TOI_DA
                    + " ký tự.");
        }
        if (!loi.isEmpty()) {
            throw new LoiNhapLieu(loi);
        }
        BigDecimal donGiaLuu = (yc.cachTinh() == CachTinhPhi.KHONG_CO_DINH)
                ? null : yc.donGia();
        return new KhoanPhi(id, tenChuanHoa, LoaiKhoanPhi.TU_NGUYEN,
                yc.cachTinh(), donGiaLuu, yc.tuNgay(), yc.denNgay(),
                TrangThaiKhoanPhi.DANG_THU, ghiChuLuu);
    }

    private String kiemTraTen(String ten, Map<O, String> loi) {
        String tenTrim = ChuNhap.gon(ten);
        if (tenTrim == null) {
            loi.put(O.TEN, "Vui lòng nhập tên khoản thu.");
            return "";
        }
        if (tenTrim.length() > TEN_TOI_DA) {
            loi.put(O.TEN, "Tên khoản thu không được dài quá "
                    + TEN_TOI_DA + " ký tự.");
        }
        return tenTrim;
    }

    private void kiemTraCachTinhVaDonGia(
            CachTinhPhi cachTinh, BigDecimal donGia, Map<O, String> loi) {
        if (cachTinh == null) {
            loi.put(O.CACH_TINH, "Vui lòng chọn hình thức đóng góp.");
            return;
        }
        if (cachTinh == CachTinhPhi.THEO_DIEN_TICH) {
            loi.put(O.CACH_TINH,
                    "Khoản tự nguyện không thể tính theo diện tích.");
            return;
        }
        if (cachTinh == CachTinhPhi.CO_DINH_THEO_HO) {
            if (donGia == null) {
                loi.put(O.DON_GIA, "Vui lòng nhập số tiền cố định.");
            } else if (donGia.compareTo(BigDecimal.ZERO) <= 0) {
                loi.put(O.DON_GIA, "Số tiền cố định phải lớn hơn 0 đ.");
            } else {
                kiemTraMucTien(donGia)
                        .ifPresent(cau -> loi.put(O.DON_GIA, cau));
            }
        }
    }

    /**
     * Câu báo khi số tiền lớn hơn mức tối đa hoặc lẻ quá hai chữ số thập
     * phân; không để MySQL tự làm tròn.
     */
    private static Optional<String> kiemTraMucTien(BigDecimal soTien) {
        if (soTien.compareTo(DON_GIA_TOI_DA) > 0) {
            return Optional.of(SoTien.vuotMuc(DON_GIA_TOI_DA));
        }
        if (soTien.stripTrailingZeros().scale() > 2) {
            return Optional.of("Số tiền có tối đa 2 chữ số thập phân.");
        }
        return Optional.empty();
    }

    private void kiemTraThoiGian(
            java.time.LocalDate tuNgay,
            java.time.LocalDate denNgay,
            Map<O, String> loi) {
        if (tuNgay == null) {
            loi.put(O.TU_NGAY, "Vui lòng chọn ngày bắt đầu.");
        }
        if (denNgay == null) {
            loi.put(O.DEN_NGAY,
                    "Vui lòng chọn ngày kết thúc.");
        }
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
            loi.put(O.DEN_NGAY,
                    "Ngày kết thúc không được trước ngày bắt đầu.");
        }
    }

    /**
     * Tự động tính phí theo diện tích và đơn giá (AC-015, AC-018).
     * Phí = Diện tích × Đơn giá, làm tròn đến hàng đơn vị đồng.
     *
     * @param dienTich diện tích căn hộ (m²)
     * @param donGia đơn giá áp dụng (đ/m²)
     * @return số tiền phải nộp
     */
    public BigDecimal tinhPhi(BigDecimal dienTich, BigDecimal donGia) {
        if (dienTich == null || dienTich.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (donGia == null || donGia.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return dienTich.multiply(donGia).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * Tìm khoản phí theo mã định danh.
     *
     * @param id mã khoản thu
     * @return thông tin khoản thu nếu có
     * @throws LoiKhongCoQuyen khi không có quyền
     */
    public Optional<KhoanPhi> timTheoId(int id) {
        PhanQuyen.yeuCau(ManHinh.DANH_MUC_KHOAN_THU);
        return khoanPhiDao.timTheoId(id);
    }

    /**
     * Tìm khoản phí theo tên chính xác.
     *
     * @param ten tên khoản thu
     * @return thông tin khoản thu nếu có
     * @throws LoiKhongCoQuyen khi không có quyền
     */
    public Optional<KhoanPhi> timTheoTen(String ten) {
        PhanQuyen.yeuCau(ManHinh.DANH_MUC_KHOAN_THU);
        return khoanPhiDao.timTheoTen(ten);
    }

    /**
     * Cập nhật đơn giá cho khoản phí bắt buộc và ghi nhật ký (US-005, TS-002).
     * Chỉ Quản trị viên mới được thực hiện (AC-016, giả định 51).
     *
     * @param khoanPhiId mã khoản thu cần cập nhật đơn giá
     * @param donGiaMoi đơn giá mới
     * @return {@code false} khi bằng đơn giá đang lưu; không ghi gì
     * @throws LoiKhongCoQuyen khi không phải Quản trị viên
     * @throws LoiNhapLieu khi đơn giá không hợp lệ hoặc ngoài khoảng quy định
     * @throws LoiNghiepVu khi khoản phí không tồn tại hoặc không phải bắt buộc
     */
    public boolean capNhatDonGia(int khoanPhiId, BigDecimal donGiaMoi) {
        NguoiDung nguoiDung = PhanQuyen.chiQuanTriVien(
                "Chỉ Quản trị viên được cập nhật đơn giá.");

        if (donGiaMoi == null) {
            throw new LoiNhapLieu(Collections.singletonMap(
                    O.DON_GIA, "Vui lòng nhập đơn giá mới."));
        }
        if (donGiaMoi.compareTo(BigDecimal.ZERO) <= 0) {
            throw new LoiNhapLieu(Collections.singletonMap(
                    O.DON_GIA, "Đơn giá phải lớn hơn 0."));
        }
        KhoanPhi kp = khoanPhiDao.timTheoId(khoanPhiId).orElseThrow(
                () -> new LoiNghiepVu("Khoản thu không tồn tại."));

        if (kp.loai() != LoaiKhoanPhi.BAT_BUOC) {
            throw new LoiNghiepVu(
                    "Chỉ có thể đổi đơn giá của khoản bắt buộc.");
        }
        if (kp.cachTinh() == CachTinhPhi.THU_HO
                || kp.cachTinh() == CachTinhPhi.CO_DINH_THEO_HO
                || kp.cachTinh() == CachTinhPhi.KHONG_CO_DINH) {
            throw new LoiNghiepVu(
                    "Không thể đổi đơn giá của khoản này.");
        }

        String donVi = donVi(kp.cachTinh());
        if (kp.cachTinh() == CachTinhPhi.THEO_DIEN_TICH
                && kp.ten().toLowerCase(Locale.ROOT).contains("dịch vụ")) {
            if (donGiaMoi.compareTo(PHI_DICH_VU_TOI_THIEU) < 0
                    || donGiaMoi.compareTo(PHI_DICH_VU_TOI_DA) > 0) {
                throw new LoiNhapLieu(Collections.singletonMap(
                        O.DON_GIA,
                        "Đơn giá phí dịch vụ phải từ 2.500 đến 16.500 đ/m²."));
            }
        } else if (kp.cachTinh() == CachTinhPhi.THEO_DIEN_TICH
                && kp.ten().toLowerCase(Locale.ROOT).contains("quản lý")) {
            if (donGiaMoi.compareTo(PHI_QUAN_LY_TOI_THIEU) < 0) {
                throw new LoiNhapLieu(Collections.singletonMap(
                        O.DON_GIA,
                        "Đơn giá phí quản lý phải từ 7.000 đ/m² trở lên."));
            }
        }

        // Khoản có khoảng giá riêng đã báo theo khoảng đó ở trên.
        Optional<String> loiMuc = kiemTraMucTien(donGiaMoi);
        if (loiMuc.isPresent()) {
            throw new LoiNhapLieu(
                    Collections.singletonMap(O.DON_GIA, loiMuc.get()));
        }
        if (kp.donGia() != null && kp.donGia().compareTo(donGiaMoi) == 0) {
            return false;
        }

        Locale viVn = Locale.forLanguageTag("vi-VN");
        BigDecimal donGiaCu = kp.donGia() == null
                ? BigDecimal.ZERO : kp.donGia();
        String noiDung = String.format(viVn,
                "Đổi đơn giá từ %,.0f %s thành %,.0f %s",
                donGiaCu, donVi, donGiaMoi, donVi);

        khoanPhiDao.capNhatDonGia(khoanPhiId, donGiaMoi, nguoiDung, noiDung);
        return true;
    }

    private static String donVi(CachTinhPhi cachTinh) {
       return switch (cachTinh) {
           case THEO_DIEN_TICH -> "đ/m²";
           case THEO_XE_MAY, THEO_O_TO -> "đ/xe/tháng";
           default -> "đ";
       };
    }
}
