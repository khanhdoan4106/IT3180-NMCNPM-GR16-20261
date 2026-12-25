package com.bluemoon.service;

import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.util.ChuNhap;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.TimKiem;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ quản lý hộ gia đình (US-001).
 */
public class HoGiaDinhService {

    /** Ô của form hộ gia đình có câu báo riêng. */
    public enum O {
        /** Mã căn hộ. */
        MA_CAN_HO,
        /** Loại căn hộ. */
        LOAI_CAN_HO,
        /** Tầng. */
        TANG,
        /** Diện tích. */
        DIEN_TICH,
        /** Tên chủ hộ. */
        TEN_CHU_HO,
        /** Ngày sinh chủ hộ. */
        NGAY_SINH,
        /** Giới tính chủ hộ. */
        GIOI_TINH,
        /** Số CCCD chủ hộ. */
        CCCD,
        /** Số điện thoại. */
        SO_DIEN_THOAI,
        /** Ngày chuyển đến. */
        NGAY_CHUYEN_DEN,
        /** Loại cư trú chủ hộ. */
        LOAI_CU_TRU,
        /** Nơi thường trú của chủ hộ tạm trú. */
        NOI_THUONG_TRU,
        /** Ngày bắt đầu tạm trú. */
        TAM_TRU_TU,
        /** Ngày kết thúc tạm trú. */
        TAM_TRU_DEN
    }

    private static final String LOI_TRUOC_NGAY_SINH =
            "Ngày chuyển đến không được trước ngày sinh của chủ hộ.";
    private static final int TANG_TOI_THIEU = 1;
    private static final int TANG_TOI_DA = 30;
    private static final int TUOI_BAT_BUOC_CCCD = 14;
    /** Cột ho_gia_dinh.dien_tich là DECIMAL(6,2). */
    private static final BigDecimal DIEN_TICH_TOI_DA =
            new BigDecimal("9999.99");
    private static final int SO_LE_DIEN_TICH = 2;
    /** Độ dài cột ho_gia_dinh.ma_can_ho. */
    private static final int DAI_MA_CAN_HO = 20;
    /** Chỉ chữ, số, dấu chấm, gạch ngang; có cả chữ và số. */
    private static final Pattern MAU_MA_CAN_HO = Pattern.compile(
            "(?=.*\\p{L})(?=.*[0-9])[\\p{L}0-9.-]+");
    /** Độ dài cột nhan_khau.ho_ten. */
    private static final int DAI_HO_TEN = 100;
    /** Độ dài cột nhan_khau.noi_thuong_tru. */
    private static final int DAI_NOI_THUONG_TRU = 200;

    private final HoGiaDinhDao hoGiaDinhDao;

    /**
     * Tạo service với DAO được cung cấp.
     *
     * @param hoGiaDinhDao DAO truy cập hộ gia đình
     */
    public HoGiaDinhService(HoGiaDinhDao hoGiaDinhDao) {
        this.hoGiaDinhDao = hoGiaDinhDao;
    }

    /**
     * Lấy danh sách các hộ gia đình đang ở.
     *
     * @return danh sách hộ đang ở
     */
    public List<HoGiaDinh> layDanhSachDangO() {
        PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        return hoGiaDinhDao.layDanhSachDangO();
    }

    /**
     * Tìm kiếm hộ đang ở theo mã căn hộ hoặc tên chủ hộ (không phân biệt
     * hoa thường và dấu theo giả định 40).
     *
     * @param tuKhoa từ khóa tìm kiếm
     * @return danh sách hộ khớp từ khóa
     */
    public List<HoGiaDinh> timKiem(String tuKhoa) {
        PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        List<HoGiaDinh> tatCa = hoGiaDinhDao.layDanhSachDangO();
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return tatCa;
        }
        String chuan = TimKiem.boDau(tuKhoa.trim());
        List<HoGiaDinh> ketQua = new ArrayList<>();
        for (HoGiaDinh ho : tatCa) {
            if (TimKiem.boDau(ho.maCanHo()).contains(chuan)
                    || TimKiem.boDau(ho.tenChuHo()).contains(chuan)) {
                ketQua.add(ho);
            }
        }
        return ketQua;
    }

    /**
     * Tìm hộ, có thể gồm cả hộ đã chuyển đi (xếp sau các hộ đang ở).
     *
     * @param tuKhoa mã căn hộ hoặc tên chủ hộ, không phân biệt dấu
     * @param caDaChuyenDi {@code true} để gồm cả hộ đã chuyển đi
     * @return danh sách hộ khớp
     */
    public List<HoGiaDinh> timKiem(String tuKhoa, boolean caDaChuyenDi) {
        List<HoGiaDinh> ketQua = new ArrayList<>(timKiem(tuKhoa));
        if (caDaChuyenDi) {
            String chuan = tuKhoa == null ? "" : TimKiem.boDau(tuKhoa.trim());
            for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDaChuyenDi()) {
                if (chuan.isEmpty()
                        || TimKiem.boDau(ho.maCanHo()).contains(chuan)
                        || TimKiem.boDau(ho.tenChuHo()).contains(chuan)) {
                    ketQua.add(ho);
                }
            }
        }
        return ketQua;
    }

    /**
     * Mã các hộ đã chuyển đi, để màn hình ghi trạng thái từng dòng.
     *
     * @return tập mã hộ
     */
    public java.util.Set<Integer> maHoDaChuyenDi() {
        PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        java.util.Set<Integer> ma = new java.util.HashSet<>();
        for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDaChuyenDi()) {
            ma.add(ho.id());
        }
        return ma;
    }

    /**
     * Tổng nợ của hộ, báo trước khi đánh dấu chuyển đi (giả định 21).
     *
     * @param hoId mã hộ
     * @return tổng tiền các khoản chưa thu
     */
    public BigDecimal tongNoCuaHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        kiemTraChonHo(hoId);
        return hoGiaDinhDao.tongNoCuaHo(hoId);
    }

    /**
     * Đánh dấu hộ và mọi nhân khẩu đang ở chuyển đi (US-001, AC-076).
     *
     * @param hoId mã hộ đang ở
     * @return số nhân khẩu chuyển đi cùng hộ
     * @throws IllegalArgumentException khi chưa chọn hộ hoặc hộ đã chuyển đi
     */
    public int chuyenDi(int hoId) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        kiemTraChonHo(hoId);
        return hoGiaDinhDao.chuyenDi(hoId, nguoiDung);
    }

    private static void kiemTraChonHo(int hoId) {
        if (hoId <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn một hộ trong bảng.");
        }
    }

    /**
     * Kiểm tra dữ liệu và thêm mới hộ gia đình (AC-001..AC-004).
     *
     * @param yc thông tin hộ và chủ hộ cần thêm
     * @return định danh hộ mới
     * @throws IllegalArgumentException nếu thiếu hoặc sai dữ liệu nghiệp vụ
     */
    public int themHoGiaDinh(YeuCauThemHo yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        return hoGiaDinhDao.themHoGiaDinh(soatThem(yc, Map.of()), nguoiDung);
    }

    /**
     * Kiểm tra mọi ô của hộ sắp thêm, chưa lưu gì.
     *
     * @param yc thông tin hộ và chủ hộ cần thêm
     * @param loiDinhDang câu báo của các ô mà màn hình không đọc được (vd
     *        tầng không phải số), để báo cùng một lần với các ô sai khác
     * @return điều lạ cần hỏi lại trước khi lưu, rỗng khi không có
     * @throws LoiNhapLieu khi thiếu hoặc sai, kèm câu báo của mọi ô sai
     */
    public List<CanHoi> kiemTraThem(YeuCauThemHo yc,
            Map<O, String> loiDinhDang) {
        PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        YeuCauThemHo gon = soatThem(yc, loiDinhDang);
        List<CanHoi> hoi = new ArrayList<>(CanHoi.chuHoNhoTuoi(
                "Chủ hộ chưa đủ 18 tuổi?", gon.tenChuHo(),
                gon.ngaySinhChuHo()));
        hoi.addAll(CanHoi.quaGia(gon.tenChuHo(), gon.ngaySinhChuHo()));
        hoi.addAll(CanHoi.dotDai(gon.tamTruTu(), gon.tamTruDen()));
        return hoi;
    }

    /** Báo mọi ô thiếu, ô sai trong một lần; trả về dữ liệu để lưu. */
    private YeuCauThemHo soatThem(YeuCauThemHo yc,
            Map<O, String> loiDinhDang) {
        if (yc == null) {
            throw new IllegalArgumentException("Dữ liệu hộ không hợp lệ.");
        }
        // Lưu chữ hoa để một căn hộ chỉ có một cách viết mã.
        String ma = ChuNhap.gon(yc.maCanHo());
        boolean tamTru = yc.loaiCuTruChuHo() == LoaiCuTru.TAM_TRU;
        YeuCauThemHo gon = new YeuCauThemHo(
                ma == null ? null : ma.toUpperCase(Locale.ROOT),
                yc.loaiCanHo(),
                yc.tang(),
                yc.dienTich(),
                dienThoaiDeLuu(yc.soDienThoai()),
                yc.ngayChuyenDen(),
                ChuNhap.gon(yc.tenChuHo()),
                yc.ngaySinhChuHo(),
                yc.gioiTinhChuHo(),
                ChuNhap.gon(yc.cccdChuHo()),
                yc.loaiCuTruChuHo(),
                tamTru ? ChuNhap.gon(yc.noiThuongTruChuHo()) : null,
                tamTru ? yc.tamTruTu() : null,
                tamTru ? yc.tamTruDen() : null);
        Map<O, String> loi = new EnumMap<>(O.class);
        kiemTraMienGiaTri(gon, loi);
        baoMoiOSai(truongConThieu(gon), loi, loiDinhDang);
        return gon;
    }

    /**
     * Gộp ô thiếu, ô sai và ô không đọc được. Chỉ có ô thiếu thì câu chung
     * liệt kê các ô đó.
     */
    private static void baoMoiOSai(Map<O, String> thieu, Map<O, String> loi,
            Map<O, String> loiDinhDang) {
        thieu.keySet().removeAll(loiDinhDang.keySet());
        if (loi.isEmpty() && loiDinhDang.isEmpty()) {
            LoiNhapLieu.baoThieu(thieu);
            return;
        }
        Map<O, String> tatCa = new EnumMap<>(loi);
        thieu.forEach((o, viec) -> tatCa.put(o, "Vui lòng " + viec + "."));
        tatCa.putAll(loiDinhDang);
        throw new LoiNhapLieu(tatCa);
    }

    /**
     * Sửa thông tin hộ đang ở (US-028, AC-080..AC-083). Mã căn hộ không
     * sửa được; hộ đã chuyển đi bị từ chối (giả định 53).
     *
     * @param yc thông tin mới của hộ
     * @return {@code false} khi không có trường nào đổi; không ghi gì
     * @throws IllegalArgumentException nếu thiếu hoặc sai dữ liệu, hoặc hộ
     *         đã chuyển đi
     */
    public boolean suaHoGiaDinh(YeuCauSuaHo yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        kiemTraSua(yc, Map.of());
        return hoGiaDinhDao.suaHo(new YeuCauSuaHo(yc.hoId(),
                yc.loaiCanHo(), yc.tang(), yc.dienTich(),
                dienThoaiDeLuu(yc.soDienThoai()), yc.ngayChuyenDen()),
                nguoiDung);
    }

    /**
     * Kiểm tra dữ liệu sửa và cho biết có phải nhắc trước khi lưu không:
     * đổi diện tích của hộ đã có tháng chốt công nợ (AC-082).
     *
     * @param cu thông tin hộ đang hiện trên màn hình
     * @param yc thông tin mới của hộ
     * @param loiDinhDang câu báo của các ô mà màn hình không đọc được
     * @return tháng chốt gần nhất cần nhắc, rỗng khi không phải nhắc
     * @throws IllegalArgumentException nếu thiếu hoặc sai dữ liệu
     */
    public Optional<YearMonth> thangChotCanNhac(HoGiaDinh cu,
            YeuCauSuaHo yc, Map<O, String> loiDinhDang) {
        PhanQuyen.yeuCau(ManHinh.HO_GIA_DINH);
        kiemTraSua(yc, loiDinhDang);
        return cu.dienTich().compareTo(yc.dienTich()) == 0 ? Optional.empty()
                : hoGiaDinhDao.thangChotGanNhat(yc.hoId());
    }

    private void kiemTraSua(YeuCauSuaHo yc,
            Map<O, String> loiDinhDang) {
        kiemTraChonHo(yc == null ? 0 : yc.hoId());
        Map<O, String> loi = new EnumMap<>(O.class);
        kiemTraNgayChuyenDen(yc.ngayChuyenDen(), loi);
        if (yc.ngayChuyenDen() != null
                && hoGiaDinhDao.doiNgayDenTruocNgaySinhChuHo(yc.hoId(),
                        yc.ngayChuyenDen())) {
            loi.put(O.NGAY_CHUYEN_DEN, LOI_TRUOC_NGAY_SINH);
        }
        kiemTraThongTinHo(yc.tang(), yc.dienTich(), yc.soDienThoai(), loi);
        baoMoiOSai(truongHoConThieu(yc.loaiCanHo(), yc.tang(),
                yc.dienTich(), yc.ngayChuyenDen()), loi, loiDinhDang);
    }

    /** Các trường bắt buộc của hộ, dùng chung khi thêm và khi sửa. */
    private static Map<O, String> truongHoConThieu(Object loaiCanHo,
            Integer tang, BigDecimal dienTich, LocalDate ngayChuyenDen) {
        Map<O, String> thieu = new LinkedHashMap<>();
        if (loaiCanHo == null) {
            thieu.put(O.LOAI_CAN_HO, "chọn loại căn hộ");
        }
        if (tang == null) {
            thieu.put(O.TANG, "nhập tầng");
        }
        if (dienTich == null) {
            thieu.put(O.DIEN_TICH, "nhập diện tích");
        }
        if (ngayChuyenDen == null) {
            thieu.put(O.NGAY_CHUYEN_DEN, "chọn ngày chuyển đến");
        }
        return thieu;
    }

    /**
     * Hộ ở ngày mai trở đi vẫn hiện "Đang ở" nhưng không được chốt công nợ
     * (giả định 32), nên chỉ nhận tới hôm nay.
     */
    private static void kiemTraNgayChuyenDen(LocalDate ngay,
            Map<O, String> loi) {
        if (ngay != null && ngay.isAfter(LocalDate.now())) {
            loi.put(O.NGAY_CHUYEN_DEN,
                    "Ngày chuyển đến không được sau ngày hôm nay.");
        }
    }

    /** Miền giá trị của hộ, dùng chung khi thêm và khi sửa; bỏ ô trống. */
    private static void kiemTraThongTinHo(Integer tang, BigDecimal dienTich,
            String soDienThoai, Map<O, String> loi) {
        if (tang != null && (tang < TANG_TOI_THIEU || tang > TANG_TOI_DA)) {
            loi.put(O.TANG, "Tầng phải nằm trong khoảng từ 1 đến 30.");
        }
        if (dienTich == null) {
            loi.remove(O.DIEN_TICH);
        } else if (dienTich.compareTo(BigDecimal.ZERO) <= 0) {
            loi.put(O.DIEN_TICH, "Diện tích căn hộ phải lớn hơn 0.");
        } else if (dienTich.compareTo(DIEN_TICH_TOI_DA) > 0) {
            loi.put(O.DIEN_TICH, "Diện tích căn hộ tối đa 9.999,99 m².");
        } else if (dienTich.stripTrailingZeros().scale() > SO_LE_DIEN_TICH) {
            loi.put(O.DIEN_TICH,
                    "Diện tích căn hộ có tối đa hai chữ số thập phân.");
        }
        if (!TaiKhoanService.soDienThoaiHopLe(
                TaiKhoanService.gonSoDienThoai(soDienThoai))) {
            loi.put(O.SO_DIEN_THOAI,
                    TaiKhoanService.LOI_SO_DIEN_THOAI);
        }
    }

    private static Map<O, String> truongConThieu(YeuCauThemHo yc) {
        Map<O, String> thieu = new LinkedHashMap<>();
        if (trong(yc.maCanHo())) {
            thieu.put(O.MA_CAN_HO, "nhập mã căn hộ");
        }
        thieu.putAll(truongHoConThieu(yc.loaiCanHo(), yc.tang(),
                yc.dienTich(), yc.ngayChuyenDen()));
        if (trong(yc.tenChuHo())) {
            thieu.put(O.TEN_CHU_HO, "nhập tên chủ hộ");
        }
        if (yc.ngaySinhChuHo() == null) {
            thieu.put(O.NGAY_SINH, "chọn ngày sinh chủ hộ");
        }
        if (trong(yc.gioiTinhChuHo())) {
            thieu.put(O.GIOI_TINH, "chọn giới tính chủ hộ");
        }
        if (yc.loaiCuTruChuHo() == null) {
            thieu.put(O.LOAI_CU_TRU, "chọn loại cư trú chủ hộ");
        }
        return thieu;
    }

    /** Chữ dài quá cột CSDL thì báo đúng ô, không để MySQL từ chối. */
    private static void kiemTraDoDai(O o, String truong, String chuoi,
            int toiDa, Map<O, String> loi) {
        if (chuoi != null && chuoi.length() > toiDa) {
            loi.put(o, truong + " tối đa " + toiDa + " ký tự.");
        }
    }

    private void kiemTraMienGiaTri(YeuCauThemHo yc, Map<O, String> loi) {
        kiemTraMaCanHo(yc.maCanHo(), loi);
        kiemTraNgayChuyenDen(yc.ngayChuyenDen(), loi);
        kiemTraThongTinHo(yc.tang(), yc.dienTich(), yc.soDienThoai(), loi);
        kiemTraDoDai(O.TEN_CHU_HO, "Tên chủ hộ", yc.tenChuHo(), DAI_HO_TEN,
                loi);
        LocalDate ngaySinh = yc.ngaySinhChuHo();
        if (ngaySinh != null) {
            if (ngaySinh.isAfter(LocalDate.now())) {
                loi.put(O.NGAY_SINH,
                        "Ngày sinh chủ hộ không được sau ngày hôm nay.");
            } else if (yc.ngayChuyenDen() != null
                    && yc.ngayChuyenDen().isBefore(ngaySinh)) {
                loi.put(O.NGAY_CHUYEN_DEN, LOI_TRUOC_NGAY_SINH);
            }
        }
        kiemTraCccd(yc.cccdChuHo(), ngaySinh, loi);
        if (yc.loaiCuTruChuHo() == LoaiCuTru.TAM_TRU) {
            kiemTraChuHoTamTru(yc, loi);
        }
    }

    private void kiemTraMaCanHo(String ma, Map<O, String> loi) {
        kiemTraDoDai(O.MA_CAN_HO, "Mã căn hộ", ma, DAI_MA_CAN_HO, loi);
        if (ma == null || loi.containsKey(O.MA_CAN_HO)) {
            return;
        }
        if (!MAU_MA_CAN_HO.matcher(ma).matches()) {
            loi.put(O.MA_CAN_HO, "Mã căn hộ phải có cả chữ và số, ngoài ra "
                    + "chỉ được có dấu chấm, gạch ngang, ví dụ A0601.");
        } else if (hoGiaDinhDao.tonTaiMaCanHoDangO(ma)) {
            loi.put(O.MA_CAN_HO, "Mã căn hộ " + ma + " đã tồn tại.");
        }
    }

    private void kiemTraCccd(String cccd, LocalDate ngaySinh,
            Map<O, String> loi) {
        if (cccd == null) {
            if (ngaySinh != null && Period.between(ngaySinh, LocalDate.now())
                    .getYears() >= TUOI_BAT_BUOC_CCCD) {
                loi.put(O.CCCD,
                        "Vui lòng nhập số CCCD: chủ hộ đã đủ 14 tuổi.");
            }
        } else if (!cccd.matches("\\d{12}")) {
            loi.put(O.CCCD, "Số CCCD phải gồm đúng 12 chữ số.");
        } else if (hoGiaDinhDao.tonTaiCccdDangO(cccd)) {
            loi.put(O.CCCD, "Số CCCD " + cccd + " đã tồn tại.");
        }
    }

    /** Chủ hộ tạm trú cần nơi thường trú và đợt tạm trú đầu (giả định 10). */
    private void kiemTraChuHoTamTru(YeuCauThemHo yc,
            Map<O, String> loi) {
        if (trong(yc.noiThuongTruChuHo())) {
            loi.put(O.NOI_THUONG_TRU,
                    "Vui lòng nhập nơi thường trú của chủ hộ tạm trú.");
        }
        kiemTraDoDai(O.NOI_THUONG_TRU, "Nơi thường trú",
                yc.noiThuongTruChuHo(), DAI_NOI_THUONG_TRU, loi);
        if (yc.tamTruTu() == null || yc.tamTruDen() == null) {
            loi.put(yc.tamTruTu() == null ? O.TAM_TRU_TU : O.TAM_TRU_DEN,
                    "Vui lòng nhập thời hạn tạm trú của chủ hộ tạm trú.");
        } else if (yc.tamTruDen().isBefore(yc.tamTruTu())) {
            loi.put(O.TAM_TRU_DEN,
                    "Ngày kết thúc tạm trú không được trước ngày bắt đầu.");
        }
        if (yc.tamTruTu() != null && yc.ngaySinhChuHo() != null
                && yc.tamTruTu().isBefore(yc.ngaySinhChuHo())) {
            loi.put(O.TAM_TRU_TU, TamTruTamVangService.LOI_TRUOC_NGAY_SINH);
        }
    }

    private static boolean trong(String chuoi) {
        return chuoi == null || chuoi.isBlank();
    }

    private static String dienThoaiDeLuu(String soDienThoai) {
        return ChuNhap.gon(TaiKhoanService.gonSoDienThoai(soDienThoai));
    }
}