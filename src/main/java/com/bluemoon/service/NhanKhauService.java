package com.bluemoon.service;

import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.dao.NhanKhauDao;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.util.ManHinh;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/**
 * Xử lý nghiệp vụ nhân khẩu: kiểm tra ngày sinh, độ tuổi cấp CCCD, thông tin
 * cư trú, chặn trùng lặp.
 */
public class NhanKhauService {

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
     * Kiểm tra dữ liệu và thêm mới nhân khẩu vào hộ. Người tạm trú được lưu
     * cùng đợt tạm trú đầu tiên (giả định 8, 9).
     *
     * @param yc thông tin nhân khẩu cần lưu
     * @return định danh (id) của nhân khẩu vừa tạo
     */
    public int themNhanKhau(YeuCauThemNhanKhau yc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.NHAN_KHAU);
        kiemTraTruongBatBuoc(yc);
        LocalDate homNay = LocalDate.now();
        if (yc.ngaySinh().isAfter(homNay)) {
            throw new IllegalArgumentException(
                    "Ngày sinh không được sau ngày hôm nay.");
        }
        if (QuanHe.tuMa(yc.quanHe()) == QuanHe.CHU_HO) {
            throw new IllegalArgumentException("Mỗi hộ chỉ có một chủ hộ.");
        }
        boolean tamTru = yc.loaiCuTru() == LoaiCuTru.TAM_TRU;
        if (tamTru) {
            kiemTraTamTru(yc);
        }

        String cccd = chuanHoa(yc.soCccd());
        if (cccd != null) {
            if (!cccd.matches("\\d{12}")) {
                throw new IllegalArgumentException(
                        "Số CCCD phải gồm đúng 12 chữ số.");
            }
            if (nhanKhauDao.tonTaiCccdDangO(cccd)) {
                throw new IllegalArgumentException(
                        "Số CCCD " + cccd + " đã tồn tại trong hệ thống.");
            }
        } else {
            int tuoi = Period.between(yc.ngaySinh(), homNay).getYears();
            if (tuoi >= TUOI_CAP_CCCD) {
                throw new IllegalArgumentException(
                        "Công dân từ đủ 14 tuổi bắt buộc nhập số CCCD.");
            }
        }

        YeuCauThemNhanKhau daChuanHoa = new YeuCauThemNhanKhau(
                yc.hoId(),
                yc.hoTen().trim(),
                yc.ngaySinh(),
                yc.gioiTinh(),
                yc.quanHe(),
                cccd,
                chuanHoa(yc.danToc()),
                chuanHoa(yc.tonGiao()),
                chuanHoa(yc.ngheNghiep()),
                yc.loaiCuTru(),
                tamTru ? chuanHoa(yc.noiThuongTru()) : null,
                tamTru ? yc.tamTruTu() : null,
                tamTru ? yc.tamTruDen() : null);

        return nhanKhauDao.themNhanKhau(daChuanHoa, nguoiDung);
    }

    private void kiemTraTruongBatBuoc(YeuCauThemNhanKhau yc) {
        List<String> thieu = new ArrayList<>();
        if (yc.hoId() <= 0) {
            thieu.add("hộ gia đình");
        }
        if (yc.hoTen() == null || yc.hoTen().isBlank()) {
            thieu.add("họ tên");
        }
        if (yc.ngaySinh() == null) {
            thieu.add("ngày sinh");
        }
        if (yc.gioiTinh() == null || yc.gioiTinh().isBlank()) {
            thieu.add("giới tính");
        }
        if (yc.quanHe() == null || yc.quanHe().isBlank()) {
            thieu.add("quan hệ");
        }
        if (yc.loaiCuTru() == null) {
            thieu.add("loại cư trú");
        }
        if (!thieu.isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập đầy đủ: " + String.join(", ", thieu));
        }
    }

    private void kiemTraTamTru(YeuCauThemNhanKhau yc) {
        if (chuanHoa(yc.noiThuongTru()) == null) {
            throw new IllegalArgumentException(
                    "Người tạm trú bắt buộc nhập nơi thường trú.");
        }
        if (yc.tamTruTu() == null || yc.tamTruDen() == null) {
            throw new IllegalArgumentException(
                    "Người tạm trú bắt buộc nhập thời hạn tạm trú.");
        }
        if (yc.tamTruDen().isBefore(yc.tamTruTu())) {
            throw new IllegalArgumentException(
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
