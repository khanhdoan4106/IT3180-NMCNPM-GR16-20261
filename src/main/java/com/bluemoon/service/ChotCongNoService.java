package com.bluemoon.service;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDao;
import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KetQuaChotCongNo;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.util.ChuNhap;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Chốt công nợ theo tháng (US-009, UC014, US-024): tính các khoản bắt buộc
 * theo diện tích hoặc số phương tiện đủ điều kiện trong tháng. Quản trị
 * viên và Thủ quỹ được làm (giả định 51); mọi hàm kiểm quyền bằng
 * {@code ManHinh.CHOT_CONG_NO} trước khi gọi DAO.
 */
public class ChotCongNoService {

    /** Tháng hiển thị cho người dùng, vd "11/2026". */
    public static final DateTimeFormatter DINH_DANG_THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    /** Độ dài tối đa của ghi chú điều chỉnh (cột phai_nop.ghi_chu). */
    public static final int GHI_CHU_TOI_DA = 200;

    /** Giới hạn số tiền phải nộp tối đa khớp kiểu DECIMAL(14, 2). */
    public static final BigDecimal SO_TIEN_TOI_DA =
            new BigDecimal("999999999999");

    private static final int SO_THANG_NHAC = 6;
    private static final int DOI_TUONG_TOI_DA = 150;
    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");

    /** Các ô nhập khi sửa số tiền phải nộp (US-008). */
    public enum O {
        /** Số tiền phải nộp mới. */
        SO_TIEN,
        /** Ghi chú lý do điều chỉnh. */
        GHI_CHU
    }

    /** Câu báo khi giảm số tiền mà chưa ghi lý do (giả định 74). */
    static final String LOI_THIEU_LY_DO =
            "Vui lòng ghi lý do khi giảm số tiền phải nộp.";

    private final HoGiaDinhDao hoGiaDinhDao;
    private final KhoanPhiDao khoanPhiDao;
    private final PhuongTienDao phuongTienDao;
    private final DotThuDao dotThuDao;
    private final PhaiNopDao phaiNopDao;
    private final Clock dongHo;

    /**
     * Dùng đồng hồ hệ thống.
     *
     * @param hoGiaDinhDao đọc hộ đang ở
     * @param khoanPhiDao đọc khoản bắt buộc
     * @param phuongTienDao đọc phương tiện được tính phí trong tháng
     * @param dotThuDao đọc đợt thu
     * @param phaiNopDao ghi và đọc khoản phải nộp
     */
    public ChotCongNoService(HoGiaDinhDao hoGiaDinhDao,
            KhoanPhiDao khoanPhiDao, PhuongTienDao phuongTienDao,
            DotThuDao dotThuDao,
            PhaiNopDao phaiNopDao) {
        this(hoGiaDinhDao, khoanPhiDao, phuongTienDao, dotThuDao, phaiNopDao,
                Clock.systemDefaultZone());
    }

    /**
     * Dùng đồng hồ chỉ định (test).
     *
     * @param hoGiaDinhDao đọc hộ đang ở
     * @param khoanPhiDao đọc khoản bắt buộc
     * @param phuongTienDao đọc phương tiện được tính phí trong tháng
     * @param dotThuDao đọc đợt thu
     * @param phaiNopDao ghi và đọc khoản phải nộp
     * @param dongHo đồng hồ để biết tháng hiện tại
     */
    public ChotCongNoService(HoGiaDinhDao hoGiaDinhDao,
            KhoanPhiDao khoanPhiDao, PhuongTienDao phuongTienDao,
            DotThuDao dotThuDao,
            PhaiNopDao phaiNopDao, Clock dongHo) {
        this.hoGiaDinhDao = hoGiaDinhDao;
        this.khoanPhiDao = khoanPhiDao;
        this.phuongTienDao = phuongTienDao;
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
     * Các tháng cần nhắc chốt trên Trang chính (giả định 15, 84): tháng này
     * nếu chưa chốt, và các tháng bị bỏ quên trong sáu tháng gần nhất kể từ
     * lần chốt đầu tiên. Lỗi CSDL khi kiểm tra thì không nhắc, để Trang
     * chính vẫn mở được.
     *
     * @return các tháng, cũ nhất trước; rỗng khi không cần nhắc hoặc người
     *         đăng nhập không được dùng màn Chốt công nợ
     */
    public List<YearMonth> cacThangChuaChot() {
        Optional<NguoiDung> nguoiDung = PhienDangNhap.nguoiDung();
        if (nguoiDung.isEmpty()
                || !ManHinh.CHOT_CONG_NO.duocMo(nguoiDung.get().vaiTro())) {
            return List.of();
        }
        List<YearMonth> daChot;
        try {
            daChot = dotThuDao.danhSachThangDaChot();
        } catch (LoiCsdl e) {
            return List.of();
        }
        YearMonth hienTai = thangHienTai();
        YearMonth dauTien = daChot.stream().min(YearMonth::compareTo)
                .orElse(hienTai);
        List<YearMonth> ketQua = new ArrayList<>();
        for (int i = SO_THANG_NHAC - 1; i >= 0; i--) {
            YearMonth thang = hienTai.minusMonths(i);
            if (!daChot.contains(thang)
                    && (i == 0 || thang.isAfter(dauTien))) {
                ketQua.add(thang);
            }
        }
        return ketQua;
    }

    /**
     * Câu nhắc của các tháng chưa chốt.
     *
     * @param cacThang các tháng ở {@link #cacThangChuaChot()}
     * @return vd "Công nợ tháng 10/2026, 12/2026 chưa được chốt."
     */
    public static String cauNhacChot(List<YearMonth> cacThang) {
        return "Công nợ tháng " + cacThang.stream()
                .map(DINH_DANG_THANG::format)
                .collect(Collectors.joining(", ")) + " chưa được chốt.";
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
     * Chốt công nợ một tháng (AC-027–029, AC-106, giả định 15, 32, 62).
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
            throw new LoiNghiepVu("Chưa đến tháng " + tenThang + ". Chỉ có thể "
                    + "chốt tháng hiện tại hoặc tháng đã qua.");
        }
        LocalDate dauThang = thang.atDay(1);
        LocalDate cuoiThang = thang.atEndOfMonth();

        List<KhoanPhi> khoanBatBuoc = khoanBatBuocTrongThang(
                dauThang, cuoiThang);
        if (khoanBatBuoc.isEmpty()) {
            // UC014 6a: không tạo đợt thu.
            throw new LoiNghiepVu("Chưa có khoản thu bắt buộc cho tháng "
                    + tenThang + ".");
        }

        List<String> canhBao = new ArrayList<>();
        List<PhaiNop> canTao = new ArrayList<>();
        Map<Integer, Map<LoaiPhuongTien, Integer>> soXeTheoHo =
                new HashMap<>();
        boolean coPhiXe = khoanBatBuoc.stream().anyMatch(kp ->
                kp.cachTinh() == CachTinhPhi.THEO_XE_MAY
                        || kp.cachTinh() == CachTinhPhi.THEO_O_TO);
        if (coPhiXe) {
            for (PhuongTien xe : moiBienMotLan(
                    phuongTienDao.danhSachTinhPhi(thang))) {
                soXeTheoHo.computeIfAbsent(xe.hoId(),
                        boQua -> new HashMap<>())
                        .merge(xe.loai(), 1, Integer::sum);
            }
        }
        List<String> chuaDen = new ArrayList<>();
        for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDangO()) {
            // Giả định 32: hộ chuyển đến sau tháng chốt chưa tính.
            if (ho.ngayChuyenDen() != null
                    && ho.ngayChuyenDen().isAfter(cuoiThang)) {
                chuaDen.add(ho.maCanHo());
                continue;
            }
            BigDecimal dienTich = ho.dienTich();
            if (dienTich == null || dienTich.signum() <= 0) {
                canhBao.add("Hộ " + ho.maCanHo()
                        + " chưa có diện tích, đã bỏ qua.");
                continue;
            }
            for (KhoanPhi kp : khoanBatBuoc) {
                int soLuong = switch (kp.cachTinh()) {
                    case THEO_DIEN_TICH -> 1;
                    case THEO_XE_MAY -> soXeTheoHo
                            .getOrDefault(ho.id(), Map.of())
                            .getOrDefault(LoaiPhuongTien.XE_MAY, 0);
                    case THEO_O_TO -> soXeTheoHo
                            .getOrDefault(ho.id(), Map.of())
                            .getOrDefault(LoaiPhuongTien.O_TO, 0);
                    default -> 0;
                };
                if (soLuong == 0) {
                    continue;
                }
                BigDecimal soTien = kp.cachTinh()
                        == CachTinhPhi.THEO_DIEN_TICH
                        ? tinhTien(dienTich, kp.donGia())
                        : tinhTien(BigDecimal.valueOf(soLuong), kp.donGia());
                canTao.add(new PhaiNop(0, 0, ho.id(), ho.maCanHo(),
                        ho.tenChuHo(), kp.id(), kp.ten(), kp.cachTinh(),
                        dienTich, kp.donGia(), soLuong, soTien, soTien, null,
                        null, null, null));
            }
        }
        int thieuDienTich = canhBao.size();
        if (!chuaDen.isEmpty()) {
            canhBao.add("Bỏ qua " + chuaDen.size() + " hộ có ngày chuyển "
                    + "đến sau tháng " + tenThang + ": "
                    + String.join(", ", chuaDen) + ".");
        }
        if (canTao.isEmpty()) {
            canhBao.add("Không có hộ nào được tạo khoản phải nộp tháng "
                    + tenThang + ".");
            return new KetQuaChotCongNo(0, dauThang, 0, 0, 0,
                    BigDecimal.ZERO, canhBao);
        }

        PhaiNopDao.KetQuaGhi ghi = phaiNopDao.ghiChot(dauThang, canTao,
                nguoiChot, "Công nợ tháng " + tenThang,
                kq -> noiDungNhatKy(kq, thieuDienTich, chuaDen));
        return new KetQuaChotCongNo(ghi.dotThuId(), dauThang,
                ghi.soHoCoKhoanMoi(), ghi.soKhoanTaoMoi(),
                ghi.soKhoanDaCo(), ghi.tongTienDot(),
                canhBao);
    }

    /**
     * Kiểm tra khoản phải nộp có được sửa số tiền không (AC-026): từ chối
     * nếu khoản đã có thanh toán và yêu cầu hủy phiếu thu trước.
     *
     * @param phaiNopId mã khoản phải nộp
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNghiepVu khi chưa chọn khoản hoặc khoản đã có phiếu thu
     * @throws com.bluemoon.dao.LoiCsdl khi lỗi đọc CSDL
     */
    public void kiemTraDuocSuaSoTien(int phaiNopId) {
        PhanQuyen.yeuCau(ManHinh.CHOT_CONG_NO);
        if (phaiNopId <= 0) {
            throw new LoiNghiepVu("Vui lòng chọn khoản phải nộp cần sửa.");
        }
        Optional<String> soBienLai = phaiNopDao.soBienLaiDaThu(phaiNopId);
        if (soBienLai.isPresent()) {
            throw new LoiNghiepVu("Khoản này đã thu ở phiếu " + soBienLai.get()
                    + " nên không thể sửa. Vui lòng hủy phiếu thu trước.");
        }
    }

    /**
     * Cập nhật lại số tiền phải nộp của một hộ trước khi hộ đóng (US-008,
     * AC-025, AC-026). Cho phép đặt về 0 đ (miễn giảm, giả định 33); giữ
     * nguyên {@code so_tien_goc}, từ chối nếu đã có thanh toán và ghi nhật
     * ký {@code SUA_SO_TIEN_PHAI_NOP}.
     *
     * @param phaiNopId mã khoản phải nộp cần sửa
     * @param soTienMoi số tiền mới (&ge; 0, nguyên đồng)
     * @param ghiChu lý do điều chỉnh, bắt buộc khi số mới nhỏ hơn số đang
     *        lưu (giả định 74)
     * @return khoản phải nộp sau khi cập nhật
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không đủ quyền
     * @throws LoiNhapLieu khi số tiền hoặc ghi chú không hợp lệ
     * @throws LoiNghiepVu khi chưa chọn khoản, không tồn tại hoặc đã thu
     * @throws com.bluemoon.dao.LoiCsdl khi lỗi CSDL; không có gì được ghi
     */
    public PhaiNop suaSoTien(int phaiNopId, BigDecimal soTienMoi,
            String ghiChu) {
        NguoiDung nguoiSua = PhanQuyen.yeuCau(ManHinh.CHOT_CONG_NO);
        if (phaiNopId <= 0) {
            throw new LoiNghiepVu("Vui lòng chọn khoản phải nộp cần sửa.");
        }

        Map<O, String> loi = new LinkedHashMap<>();
        kiemTraSoTienSua(soTienMoi, loi);
        String ghiChuGon = kiemTraGhiChu(ghiChu, loi);
        if (!loi.isEmpty()) {
            throw new LoiNhapLieu(loi);
        }

        BigDecimal soTienChuan = soTienMoi.setScale(
                0, RoundingMode.UNNECESSARY);
        try {
            return phaiNopDao.capNhatSoTien(phaiNopId, soTienChuan, ghiChuGon,
                    nguoiSua, (truoc, thang) -> {
                        if (canLyDo(truoc.soTien(), soTienChuan)
                                && ghiChuGon == null) {
                            throw new LoiNhapLieu(Map.of(O.GHI_CHU,
                                    LOI_THIEU_LY_DO));
                        }
                        return taoNhatKySua(truoc, thang, soTienChuan,
                                ghiChuGon);
                    });
        } catch (LoiNhapLieu e) {
            throw e;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
    }

    /**
     * Giảm số tiền phải nộp thì phải ghi lý do (giả định 74).
     *
     * @param dangLuu số tiền đang lưu
     * @param soTienMoi số tiền người dùng nhập, có thể {@code null}
     * @return {@code true} khi số mới nhỏ hơn số đang lưu
     */
    public static boolean canLyDo(BigDecimal dangLuu, BigDecimal soTienMoi) {
        return soTienMoi != null && soTienMoi.compareTo(dangLuu) < 0;
    }

    /**
     * Ngừng nhầm rồi đăng ký lại thì một xe có hai dòng trong tháng: trong
     * một hộ mỗi biển số chỉ tính một lần, theo loại xe của lần đăng ký mới
     * nhất. Xe chuyển sang hộ khác vẫn tính ở cả hai hộ (giả định 62).
     */
    private static Collection<PhuongTien> moiBienMotLan(
            List<PhuongTien> cacXe) {
        Map<String, PhuongTien> moiNhat = new LinkedHashMap<>();
        for (PhuongTien xe : cacXe) {
            moiNhat.merge(xe.hoId() + ":" + xe.bienSo(), xe,
                    (a, b) -> a.id() > b.id() ? a : b);
        }
        return moiNhat.values();
    }

    private static void kiemTraSoTienSua(BigDecimal soTien,
            Map<O, String> loi) {
        if (soTien == null) {
            loi.put(O.SO_TIEN, "Vui lòng nhập số tiền mới.");
            return;
        }
        if (soTien.signum() < 0) {
            loi.put(O.SO_TIEN, "Số tiền phải nộp không được âm.");
            return;
        }
        if (soTien.stripTrailingZeros().scale() > 0) {
            loi.put(O.SO_TIEN, "Số tiền tính theo đồng, không có số lẻ.");
            return;
        }
        if (soTien.compareTo(SO_TIEN_TOI_DA) > 0) {
            loi.put(O.SO_TIEN, SoTien.vuotMuc(SO_TIEN_TOI_DA));
        }
    }

    private static String kiemTraGhiChu(String ghiChu, Map<O, String> loi) {
        String gon = ChuNhap.gon(ghiChu);
        if (gon != null && gon.length() > GHI_CHU_TOI_DA) {
            loi.put(O.GHI_CHU, "Ghi chú tối đa " + GHI_CHU_TOI_DA + " ký tự.");
        }
        return gon;
    }

    private static PhaiNopDao.NhatKySua taoNhatKySua(PhaiNop truoc,
            LocalDate thang, BigDecimal soTienMoi, String ghiChu) {
        String tenThang = thang == null ? ""
                : " (" + YearMonth.from(thang).format(DINH_DANG_THANG) + ")";
        String doiTuong = "Hộ " + truoc.maCanHo() + " – "
                + truoc.tenKhoanPhi() + tenThang;
        if (doiTuong.length() > DOI_TUONG_TOI_DA) {
            doiTuong = doiTuong.substring(0, DOI_TUONG_TOI_DA);
        }
        boolean giuTien = truoc.soTien().compareTo(soTienMoi) == 0;
        StringBuilder noiDung = new StringBuilder(giuTien
                ? String.format(VI_VN, "Sửa ghi chú, giữ số tiền %,.0f đ",
                        soTienMoi)
                : String.format(VI_VN,
                "Sửa số tiền từ %,.0f đ thành %,.0f đ "
                + "(số tiền ban đầu %,.0f đ)",
                truoc.soTien(), soTienMoi, truoc.soTienGoc()));
        if (ghiChu != null) {
            noiDung.append("; ghi chú: ").append(ghiChu);
        } else if (truoc.ghiChu() != null) {
            noiDung.append("; xóa ghi chú");
        }
        return new PhaiNopDao.NhatKySua(doiTuong, noiDung.toString());
    }

    /**
     * Khoản bắt buộc có hiệu lực trong tháng (giả định 32), có đơn giá.
     */
    private List<KhoanPhi> khoanBatBuocTrongThang(LocalDate dauThang,
            LocalDate cuoiThang) {
        List<KhoanPhi> ketQua = new ArrayList<>();
        for (KhoanPhi kp : khoanPhiDao.layDanhSach()) {
            // Thu hộ không phải khoản phí có đơn giá cần chốt công nợ.
            if (kp.loai() != LoaiKhoanPhi.BAT_BUOC
                    || kp.donGia() == null
                    || kp.cachTinh() == CachTinhPhi.CO_DINH_THEO_HO) {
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
            int thieuDienTich, List<String> chuaDen) {
        StringBuilder nd = new StringBuilder(String.format(VI_VN,
                "Tạo %d khoản phải nộp cho %d hộ, %,.0f đ",
                kq.soKhoanTaoMoi(), kq.soHoCoKhoanMoi(), kq.tienTaoMoi()));
        if (kq.soKhoanDaCo() > 0) {
            nd.append(String.format(VI_VN,
                    "; chốt bổ sung, giữ nguyên %d khoản đã có",
                    kq.soKhoanDaCo()));
        }
        if (thieuDienTich > 0) {
            nd.append("; bỏ qua ").append(thieuDienTich)
                    .append(" hộ chưa có diện tích");
        }
        if (!chuaDen.isEmpty()) {
            nd.append("; bỏ qua ").append(chuaDen.size())
                    .append(" hộ chuyển đến sau tháng này");
        }
        return nd.toString();
    }
}
