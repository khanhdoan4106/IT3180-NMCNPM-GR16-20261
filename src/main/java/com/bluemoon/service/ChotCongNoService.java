package com.bluemoon.service;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDao;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KetQuaChotCongNo;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Chốt công nợ theo tháng (US-009, UC014): tạo khoản phải nộp của mỗi khoản
 * bắt buộc cho mọi hộ đang ở. Quản trị viên và Thủ quỹ được làm (giả định
 * 51); mọi hàm kiểm quyền bằng {@code ManHinh.CHOT_CONG_NO} trước khi gọi
 * DAO.
 */
public class ChotCongNoService {

    /** Tháng hiển thị cho người dùng, vd "11/2026". */
    public static final DateTimeFormatter DINH_DANG_THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");

    private final HoGiaDinhDao hoGiaDinhDao;
    private final KhoanPhiDao khoanPhiDao;
    private final DotThuDao dotThuDao;
    private final PhaiNopDao phaiNopDao;
    private final Clock dongHo;

    /**
     * Dùng đồng hồ hệ thống.
     *
     * @param hoGiaDinhDao đọc hộ đang ở
     * @param khoanPhiDao đọc khoản bắt buộc
     * @param dotThuDao đọc đợt thu
     * @param phaiNopDao ghi và đọc khoản phải nộp
     */
    public ChotCongNoService(HoGiaDinhDao hoGiaDinhDao,
            KhoanPhiDao khoanPhiDao, DotThuDao dotThuDao,
            PhaiNopDao phaiNopDao) {
        this(hoGiaDinhDao, khoanPhiDao, dotThuDao, phaiNopDao,
                Clock.systemDefaultZone());
    }

    /**
     * Dùng đồng hồ chỉ định (test).
     *
     * @param hoGiaDinhDao đọc hộ đang ở
     * @param khoanPhiDao đọc khoản bắt buộc
     * @param dotThuDao đọc đợt thu
     * @param phaiNopDao ghi và đọc khoản phải nộp
     * @param dongHo đồng hồ để biết tháng hiện tại
     */
    public ChotCongNoService(HoGiaDinhDao hoGiaDinhDao,
            KhoanPhiDao khoanPhiDao, DotThuDao dotThuDao,
            PhaiNopDao phaiNopDao, Clock dongHo) {
        this.hoGiaDinhDao = hoGiaDinhDao;
        this.khoanPhiDao = khoanPhiDao;
        this.dotThuDao = dotThuDao;
        this.phaiNopDao = phaiNopDao;
        this.dongHo = dongHo;
    }

    /**
     * Tháng hiện tại theo đồng hồ của Service.
     *
     * @return tháng hiện tại
     */
    public YearMonth thangHienTai() {
        return YearMonth.now(dongHo);
    }

    /**
     * Đợt thu của tháng, để màn hình cho biết tháng đã chốt hay chưa.
     *
     * @param thang tháng cần xem
     * @return đợt thu nếu đã chốt
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     */
    public Optional<DotThu> xemDotThu(YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.CHOT_CONG_NO);
        if (thang == null) {
            return Optional.empty();
        }
        return dotThuDao.timTheoThang(thang.atDay(1));
    }

    /**
     * Câu nhắc chốt công nợ trên Trang chính (giả định 15): chỉ người được
     * dùng màn Chốt công nợ và chỉ khi tháng hiện tại chưa có đợt thu. Lỗi
     * CSDL khi kiểm tra thì không nhắc, để Trang chính vẫn mở được.
     *
     * @return câu nhắc, vd "Công nợ tháng 12/2026 chưa được chốt."; rỗng
     *         khi không cần nhắc
     */
    public Optional<String> cauNhacChot() {
        Optional<NguoiDung> nguoiDung = PhienDangNhap.nguoiDung();
        if (nguoiDung.isEmpty()
                || !ManHinh.CHOT_CONG_NO.duocMo(nguoiDung.get().vaiTro())) {
            return Optional.empty();
        }
        YearMonth thang = thangHienTai();
        try {
            if (xemDotThu(thang).isPresent()) {
                return Optional.empty();
            }
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            return Optional.empty();
        }
        return Optional.of("Công nợ tháng " + thang.format(DINH_DANG_THANG)
                + " chưa được chốt.");
    }

    /**
     * Các khoản phải nộp của tháng.
     *
     * @param thang tháng cần xem
     * @return danh sách khoản, rỗng khi tháng chưa chốt
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     */
    public List<PhaiNop> danhSachPhaiNop(YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.CHOT_CONG_NO);
        if (thang == null) {
            return List.of();
        }
        return phaiNopDao.danhSachTheoThang(thang.atDay(1));
    }

    /**
     * Chốt công nợ một tháng (AC-027–029, giả định 15, 32).
     *
     * @param thang tháng cần chốt: tháng hiện tại hoặc tháng đã qua
     * @return kết quả chốt
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNghiepVu khi chưa chọn tháng, tháng chưa tới hoặc tháng
     *         không có khoản bắt buộc
     * @throws com.bluemoon.dao.LoiCsdl khi lỗi CSDL; không có gì được ghi
     */
    public KetQuaChotCongNo chot(YearMonth thang) {
        NguoiDung nguoiChot = PhanQuyen.yeuCau(ManHinh.CHOT_CONG_NO);
        if (thang == null) {
            throw new LoiNghiepVu("Vui lòng chọn tháng cần chốt.");
        }
        String tenThang = thang.format(DINH_DANG_THANG);
        if (thang.isAfter(thangHienTai())) {
            throw new LoiNghiepVu("Chưa đến tháng " + tenThang
                    + ". Chỉ chốt được tháng hiện tại hoặc tháng đã qua.");
        }
        LocalDate dauThang = thang.atDay(1);
        LocalDate cuoiThang = thang.atEndOfMonth();

        List<KhoanPhi> khoanBatBuoc = khoanBatBuocTrongThang(
                dauThang, cuoiThang);
        if (khoanBatBuoc.isEmpty()) {
            // UC014 6a: không tạo đợt thu.
            throw new LoiNghiepVu("Chưa có khoản phí bắt buộc cho tháng "
                    + tenThang + ".");
        }

        List<String> canhBao = new ArrayList<>();
        List<PhaiNop> canTao = new ArrayList<>();
        int soHo = 0;
        for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDangO()) {
            // Giả định 32: hộ chuyển đến sau tháng chốt chưa tính.
            if (ho.ngayChuyenDen() != null
                    && ho.ngayChuyenDen().isAfter(cuoiThang)) {
                continue;
            }
            BigDecimal dienTich = ho.dienTich();
            if (dienTich == null || dienTich.signum() <= 0) {
                canhBao.add("Hộ " + ho.maCanHo()
                        + " chưa có diện tích, đã bỏ qua.");
                continue;
            }
            soHo++;
            for (KhoanPhi kp : khoanBatBuoc) {
                BigDecimal soTien = tinhTien(dienTich, kp.donGia());
                canTao.add(new PhaiNop(0, 0, ho.id(), ho.maCanHo(),
                        ho.tenChuHo(), kp.id(), kp.ten(), dienTich,
                        kp.donGia(), soTien, soTien, null, null, null));
            }
        }
        if (canTao.isEmpty()) {
            canhBao.add("Không có hộ nào đang ở trong tháng " + tenThang
                    + " để chốt.");
            return new KetQuaChotCongNo(0, dauThang, 0, 0, 0,
                    BigDecimal.ZERO, canhBao);
        }

        PhaiNopDao.KetQuaGhi ghi = phaiNopDao.ghiChot(dauThang, canTao,
                nguoiChot, "Công nợ tháng " + tenThang,
                kq -> noiDungNhatKy(kq, canhBao));
        return new KetQuaChotCongNo(ghi.dotThuId(), dauThang, soHo,
                ghi.soKhoanTaoMoi(), ghi.soKhoanDaCo(), ghi.tongTienDot(),
                canhBao);
    }

    /**
     * Khoản bắt buộc có hiệu lực trong tháng (giả định 32), có đơn giá.
     */
    private List<KhoanPhi> khoanBatBuocTrongThang(LocalDate dauThang,
            LocalDate cuoiThang) {
        List<KhoanPhi> ketQua = new ArrayList<>();
        for (KhoanPhi kp : khoanPhiDao.layDanhSach()) {
            if (kp.loai() != LoaiKhoanPhi.BAT_BUOC || kp.donGia() == null) {
                continue;
            }
            boolean batDauKipThang = !kp.tuNgay().isAfter(cuoiThang);
            boolean chuaHetHan = kp.denNgay() == null
                    || !kp.denNgay().isBefore(dauThang);
            if (batDauKipThang && chuaHetHan) {
                ketQua.add(kp);
            }
        }
        return ketQua;
    }

    /**
     * Số tiền = diện tích × đơn giá, làm tròn đến đồng như tính thử US-005
     * ({@link KhoanPhiService#tinhPhi}).
     */
    static BigDecimal tinhTien(BigDecimal dienTich, BigDecimal donGia) {
        return dienTich.multiply(donGia).setScale(0, RoundingMode.HALF_UP);
    }

    private static String noiDungNhatKy(PhaiNopDao.KetQuaGhi kq,
            List<String> canhBao) {
        StringBuilder nd = new StringBuilder(String.format(VI_VN,
                "Tạo %d khoản phải nộp cho %d hộ, %,.0f đ",
                kq.soKhoanTaoMoi(), kq.soHoCoKhoanMoi(), kq.tienTaoMoi()));
        if (kq.soKhoanDaCo() > 0) {
            nd.append(String.format(VI_VN,
                    "; chốt bổ sung, giữ nguyên %d khoản đã có",
                    kq.soKhoanDaCo()));
        }
        if (!canhBao.isEmpty()) {
            nd.append("; bỏ qua ").append(canhBao.size())
                    .append(" hộ chưa có diện tích");
        }
        return nd.toString();
    }
}
