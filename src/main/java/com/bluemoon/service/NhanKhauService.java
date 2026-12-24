package com.bluemoon.service;

import com.bluemoon.dao.NhanKhauDao;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.LyLichBoSung;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NguoiTimThay;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.util.ManHinh;
import java.time.LocalDate;
import java.time.Period;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Xử lý nghiệp vụ nhân khẩu: kiểm tra ngày sinh, độ tuổi cấp CCCD, thông tin
 * cư trú, chặn trùng lặp.
 */
public class NhanKhauService {

    /** Gõ ít hơn mức này thì chưa tìm người trong cả tòa nhà. */
    public static final int SO_KY_TU_TOI_THIEU = 2;

    /** Số người tối đa hiện khi tìm trong cả tòa nhà. */
    public static final int SO_NGUOI_TIM_TOI_DA = 50;

    /** Ô của form nhân khẩu có câu báo riêng. */
    public enum O {
        /** Hộ gia đình. */
        HO,
        /** Họ và tên. */
        HO_TEN,
        /** Ngày sinh. */
        NGAY_SINH,
        /** Giới tính. */
        GIOI_TINH,
        /** Quan hệ với chủ hộ. */
        QUAN_HE,
        /** Bí danh. */
        BI_DANH,
        /** Số CCCD. */
        CCCD,
        /** Ngày cấp CCCD. */
        NGAY_CAP,
        /** Nơi cấp CCCD. */
        NOI_CAP,
        /** Nơi sinh. */
        NOI_SINH,
        /** Quê quán. */
        QUE_QUAN,
        /** Dân tộc. */
        DAN_TOC,
        /** Tôn giáo. */
        TON_GIAO,
        /** Nghề nghiệp. */
        NGHE_NGHIEP,
        /** Nơi làm việc. */
        NOI_LAM_VIEC,
        /** Loại cư trú. */
        LOAI_CU_TRU,
        /** Nơi thường trú của người tạm trú. */
        NOI_THUONG_TRU,
        /** Ngày bắt đầu tạm trú. */
        TAM_TRU_TU,
        /** Ngày kết thúc tạm trú. */
        TAM_TRU_DEN,
        /** Ghi chú. */
        GHI_CHU
    }

    private static final int TUOI_CAP_CCCD = 14;

    private final NhanKhauDao nhanKhauDao;

    /** Khởi tạo Service với DAO tiêm vào. */
    public NhanKhauService(NhanKhauDao nhanKhauDao) {
        this.nhanKhauDao = nhanKhauDao;
    }

    /**
     * Lấy danh sách thành viên đang ở của một hộ.
     *
     * @param hoId mã ID của hộ gia đình
     * @return danh sách nhân khẩu
     */
    public List<NhanKhau> layDanhSachTheoHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        return nhanKhauDao.layDanhSachTheoHo(hoId);
    }

    /**
     * Tìm người trong cả tòa nhà, kể cả người đã chuyển đi.
     *
     * @param tuKhoa họ tên hoặc số CCCD, ít nhất
     *        {@link #SO_KY_TU_TOI_THIEU} ký tự
     * @return tối đa {@link #SO_NGUOI_TIM_TOI_DA} người; rỗng khi từ khóa
     *         ngắn hơn
     */
    public List<NguoiTimThay> timTrongToaNha(String tuKhoa) {
        PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        if (tuKhoa == null
                || tuKhoa.strip().length() < SO_KY_TU_TOI_THIEU) {
            return List.of();
        }
        return nhanKhauDao.timTrongToaNha(tuKhoa.strip(),
                SO_NGUOI_TIM_TOI_DA);
    }

    /**
     * Kiểm tra dữ liệu và thêm mới nhân khẩu vào hộ. Người tạm trú được lưu
     * cùng đợt tạm trú đầu tiên (giả định 8, 9).
     *
     * @param yc thông tin nhân khẩu cần lưu
     * @return định danh (id) của nhân khẩu vừa tạo
     */
    public int themNhanKhau(YeuCauThemNhanKhau yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        kiemTraTruongBatBuoc(yc);
        Map<O, String> loi = new EnumMap<>(O.class);
        if (QuanHe.tuMa(yc.quanHe()) == QuanHe.CHU_HO) {
            loi.put(O.QUAN_HE, "Mỗi hộ chỉ có một chủ hộ.");
        }
        if (yc.loaiCuTru() == LoaiCuTru.TAM_TRU) {
            kiemTraThoiHanTamTru(yc, loi);
        }
        YeuCauThemNhanKhau daChuanHoa = kiemTraVaChuanHoa(yc, loi);
        String cccd = daChuanHoa.soCccd();
        if (cccd != null && nhanKhauDao.tonTaiCccdDangO(cccd)) {
            throw new LoiNhapLieu(Map.of(O.CCCD,
                    String.format(NhanKhauDao.LOI_TRUNG_CCCD, cccd)));
        }
        return nhanKhauDao.themNhanKhau(daChuanHoa, nguoiDung);
    }

    /**
     * Thông tin của một nhân khẩu để đưa lên form sửa, gồm cả dân tộc, tôn
     * giáo nên chỉ Quản trị viên đọc được (giả định 48).
     *
     * @param nhanKhauId mã nhân khẩu
     * @return thông tin đang lưu
     * @throws IllegalArgumentException khi không có nhân khẩu này
     */
    public YeuCauThemNhanKhau layThongTin(int nhanKhauId) {
        PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        return nhanKhauDao.layThongTin(nhanKhauId).orElseThrow(
                () -> new IllegalArgumentException(
                        "Không tìm thấy nhân khẩu."));
    }

    /**
     * Sửa thông tin nhân khẩu đang ở (US-029, AC-084..AC-088), cùng phần
     * kiểm tra với thêm nhân khẩu. Ngày của đợt tạm trú không sửa ở đây.
     *
     * @param nhanKhauId mã nhân khẩu
     * @param yc thông tin mới
     * @return {@code false} khi không có trường nào đổi; không ghi gì
     * @throws IllegalArgumentException nếu thiếu hoặc sai dữ liệu, đổi chủ
     *         hộ, hoặc người đã chuyển đi
     */
    public boolean suaNhanKhau(int nhanKhauId, YeuCauThemNhanKhau yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        if (nhanKhauId <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn nhân khẩu trong danh sách.");
        }
        kiemTraTruongBatBuoc(yc);
        YeuCauThemNhanKhau daChuanHoa =
                kiemTraVaChuanHoa(yc, new EnumMap<>(O.class));
        String cccd = daChuanHoa.soCccd();
        if (cccd != null && nhanKhauDao.cccdCuaNguoiKhac(cccd, nhanKhauId)) {
            throw new LoiNhapLieu(Map.of(O.CCCD,
                    String.format(NhanKhauDao.LOI_TRUNG_CCCD, cccd)));
        }
        return nhanKhauDao.suaNhanKhau(nhanKhauId, daChuanHoa, nguoiDung);
    }

    /**
     * Kiểm tra ngày sinh, CCCD, lý lịch, độ dài; bỏ khoảng trắng thừa. Mọi
     * ô sai được gom vào {@code loi} rồi báo một lần.
     */
    private static YeuCauThemNhanKhau kiemTraVaChuanHoa(
            YeuCauThemNhanKhau yc, Map<O, String> loi) {
        if (yc.ngaySinh().isAfter(LocalDate.now())) {
            loi.put(O.NGAY_SINH, "Ngày sinh không được sau ngày hôm nay.");
        }
        boolean tamTru = yc.loaiCuTru() == LoaiCuTru.TAM_TRU;
        if (tamTru && chuanHoa(yc.noiThuongTru()) == null) {
            loi.put(O.NOI_THUONG_TRU,
                    "Người tạm trú bắt buộc nhập nơi thường trú.");
        }

        String cccd = chuanHoa(yc.soCccd());
        if (cccd != null) {
            if (!cccd.matches("\\d{12}")) {
                loi.put(O.CCCD, "Số CCCD phải gồm đúng 12 chữ số.");
            }
        } else {
            int tuoi = Period.between(yc.ngaySinh(), LocalDate.now())
                    .getYears();
            if (tuoi >= TUOI_CAP_CCCD) {
                loi.put(O.CCCD,
                        "Công dân từ đủ 14 tuổi bắt buộc nhập số CCCD.");
            }
        }

        YeuCauThemNhanKhau gon = new YeuCauThemNhanKhau(
                yc.hoId(),
                gon(O.HO_TEN, "Họ tên", yc.hoTen(), 100, loi),
                yc.ngaySinh(),
                yc.gioiTinh(),
                yc.quanHe(),
                cccd,
                gon(O.DAN_TOC, "Dân tộc", yc.danToc(), 50, loi),
                gon(O.TON_GIAO, "Tôn giáo", yc.tonGiao(), 50, loi),
                gon(O.NGHE_NGHIEP, "Nghề nghiệp", yc.ngheNghiep(), 100, loi),
                yc.loaiCuTru(),
                tamTru ? gon(O.NOI_THUONG_TRU, "Nơi thường trú",
                        yc.noiThuongTru(), 200, loi) : null,
                tamTru ? yc.tamTruTu() : null,
                tamTru ? yc.tamTruDen() : null,
                lyLichDaKiemTra(yc, cccd != null, loi));
        LoiNhapLieu.baoNeuCo(loi);
        return gon;
    }

    private static LyLichBoSung lyLichDaKiemTra(YeuCauThemNhanKhau yc,
            boolean coCccd, Map<O, String> loi) {
        LyLichBoSung ll = yc.lyLich();
        LocalDate ngayCap = ll.ngayCapCccd();
        String noiCap = gon(O.NOI_CAP, "Nơi cấp CCCD", ll.noiCapCccd(), 150,
                loi);
        if (!coCccd && (ngayCap != null || noiCap != null)) {
            loi.put(ngayCap != null ? O.NGAY_CAP : O.NOI_CAP,
                    "Chưa có số CCCD thì để "
                    + "trống ngày cấp và nơi cấp CCCD.");
        } else if (ngayCap != null && (ngayCap.isAfter(LocalDate.now())
                || ngayCap.isBefore(yc.ngaySinh()))) {
            loi.put(O.NGAY_CAP, "Ngày cấp CCCD phải từ ngày "
                    + "sinh đến ngày hôm nay.");
        }
        return new LyLichBoSung(
                gon(O.BI_DANH, "Bí danh", ll.biDanh(), 100, loi),
                gon(O.NOI_SINH, "Nơi sinh", ll.noiSinh(), 150, loi),
                gon(O.QUE_QUAN, "Quê quán", ll.queQuan(), 150, loi),
                gon(O.NOI_LAM_VIEC, "Nơi làm việc", ll.noiLamViec(), 150,
                        loi),
                ngayCap, noiCap,
                gon(O.GHI_CHU, "Ghi chú", ll.ghiChu(), 500, loi));
    }

    /** Bỏ khoảng trắng hai đầu; trống thì null; dài quá cột CSDL thì báo. */
    private static String gon(O o, String truong, String chuoi,
            int daiToiDa, Map<O, String> loi) {
        String kq = chuanHoa(chuoi);
        if (kq != null && kq.length() > daiToiDa) {
            loi.put(o, truong + " tối đa " + daiToiDa + " ký tự.");
        }
        return kq;
    }

    private void kiemTraTruongBatBuoc(YeuCauThemNhanKhau yc) {
        Map<O, String> thieu = new LinkedHashMap<>();
        if (yc.hoId() <= 0) {
            thieu.put(O.HO, "chọn hộ gia đình");
        }
        if (yc.hoTen() == null || yc.hoTen().isBlank()) {
            thieu.put(O.HO_TEN, "nhập họ tên");
        }
        if (yc.ngaySinh() == null) {
            thieu.put(O.NGAY_SINH, "chọn ngày sinh");
        }
        if (yc.gioiTinh() == null || yc.gioiTinh().isBlank()) {
            thieu.put(O.GIOI_TINH, "chọn giới tính");
        }
        if (yc.quanHe() == null || yc.quanHe().isBlank()) {
            thieu.put(O.QUAN_HE, "chọn quan hệ");
        }
        if (yc.loaiCuTru() == null) {
            thieu.put(O.LOAI_CU_TRU, "chọn loại cư trú");
        }
        LoiNhapLieu.baoThieu(thieu);
    }

    private static void kiemTraThoiHanTamTru(YeuCauThemNhanKhau yc,
            Map<O, String> loi) {
        if (yc.tamTruTu() == null || yc.tamTruDen() == null) {
            loi.put(yc.tamTruTu() == null ? O.TAM_TRU_TU : O.TAM_TRU_DEN,
                    "Người tạm trú bắt buộc nhập thời hạn tạm trú.");
        } else if (yc.tamTruDen().isBefore(yc.tamTruTu())) {
            loi.put(O.TAM_TRU_DEN,
                    "Ngày kết thúc tạm trú không được trước ngày bắt đầu.");
        }
    }

    private static String chuanHoa(String chuoi) {
        return (chuoi == null || chuoi.isBlank()) ? null : chuoi.trim();
    }

    /**
     * Kiểm tra quyền, dữ liệu đầu vào và đổi chủ hộ (US-026).
     *
     * @param yc thông tin đổi chủ hộ
     */
    public void doiChuHo(YeuCauDoiChuHo yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        if (yc == null || yc.hoId() <= 0) {
            throw new IllegalArgumentException("Vui lòng chọn hộ gia đình.");
        }
        if (yc.chuHoMoiId() <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn thành viên làm chủ hộ mới.");
        }
        if (!yc.chuHoCuRoiHo()
                && (yc.quanHeMoiChuHoCu() == null
                        || yc.quanHeMoiChuHoCu() == QuanHe.CHU_HO)) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn quan hệ mới hợp lệ cho chủ hộ cũ.");
        }
        nhanKhauDao.doiChuHo(yc, nguoiDung);
    }

    /**
     * Nhân khẩu đã chuyển đi của hộ, để xem cùng danh sách đang ở.
     *
     * @param hoId mã hộ
     * @return danh sách đã chuyển đi
     */
    public List<NhanKhau> layDanhSachDaChuyenDiTheoHo(int hoId) {
        PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        return nhanKhauDao.layDanhSachDaChuyenDiTheoHo(hoId);
    }

    /**
     * Đánh dấu một nhân khẩu chuyển đi (US-002, AC-076).
     *
     * @param nhanKhauId mã nhân khẩu đang ở
     * @throws IllegalArgumentException khi chưa chọn hoặc không chuyển đi
     *         được (chủ hộ, đã chuyển đi)
     */
    public void chuyenDi(int nhanKhauId) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        if (nhanKhauId <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn nhân khẩu trong danh sách.");
        }
        nhanKhauDao.chuyenDi(nhanKhauId, nguoiDung);
    }
}
