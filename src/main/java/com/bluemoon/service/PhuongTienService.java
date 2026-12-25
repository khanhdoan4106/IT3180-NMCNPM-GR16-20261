package com.bluemoon.service;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.util.ManHinh;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ quản lý phương tiện theo hộ gia đình (US-024: AC-101 – AC-105,
 * AC-109).
 */
public class PhuongTienService {

    /** Ô của form phương tiện có câu báo riêng. */
    public enum O {
        /** Hộ gia đình. */
        HO,
        /** Loại xe. */
        LOAI_XE,
        /** Biển số. */
        BIEN_SO,
        /** Ngày bắt đầu gửi. */
        NGAY_BAT_DAU
    }

    /** Biển số sau chuẩn hóa: chữ hoa và chữ số, dài 5 đến 15 ký tự. */
    private static final Pattern MAU_BIEN_SO =
            Pattern.compile("^[A-Z0-9]{5,15}$");

    /** Có ít nhất một chữ và một số. */
    private static final Pattern CO_CHU_VA_SO =
            Pattern.compile("^(?=.*[A-Z])(?=.*[0-9])");

    private final PhuongTienDao dao;

    /**
     * Khởi tạo dịch vụ quản lý phương tiện.
     *
     * @param dao lớp truy cập dữ liệu phương tiện
     */
    public PhuongTienService(PhuongTienDao dao) {
        this.dao = dao;
    }

    /**
     * Tìm kiếm phương tiện theo biển số hoặc mã căn hộ (AC-101, AC-105).
     *
     * @param tuKhoa từ khóa tìm kiếm; rỗng để lấy toàn bộ
     * @return danh sách phương tiện
     */
    public List<PhuongTien> timKiem(String tuKhoa) {
        PhanQuyen.yeuCau(ManHinh.PHUONG_TIEN);
        return dao.timKiem(tuKhoa);
    }

    /**
     * Số xe đang gửi của một hộ, báo trước khi đánh dấu hộ chuyển đi: các
     * xe này ngừng gửi cùng hộ.
     *
     * @param hoId mã hộ
     * @return số xe chưa ngừng gửi
     */
    public long soXeDangGui(int hoId) {
        return timKiem("").stream()
                .filter(xe -> xe.hoId() == hoId && xe.dangGui()).count();
    }

    /**
     * Đăng ký phương tiện mới cho hộ đang ở (AC-101, AC-102, AC-103).
     *
     * @param hoId mã hộ gia đình đang ở
     * @param loai loại phương tiện
     * @param bienSo biển số xe thô người dùng nhập
     * @param ngayBatDau ngày bắt đầu gửi
     * @return mã phương tiện vừa tạo
     */
    public int dangKy(int hoId, LoaiPhuongTien loai, String bienSo,
            LocalDate ngayBatDau) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.PHUONG_TIEN);
        kiemTraBatBuoc(hoId, loai, bienSo, ngayBatDau);
        String bienChuan = kiemTraBienSo(0, hoId, bienSo, ngayBatDau);

        PhuongTien moi = new PhuongTien(
                0, hoId, null, loai, bienChuan, ngayBatDau, null);
        try {
            return dao.them(moi, nguoiDung);
        } catch (LoiCsdl | IllegalArgumentException loi) {
            kiemTraBienSo(0, hoId, bienSo, ngayBatDau);
            throw loi;
        }
    }

    /**
     * Sửa biển số, loại xe hoặc ngày bắt đầu của xe đang gửi (AC-104).
     *
     * @param id mã phương tiện đang gửi
     * @param hoId mã hộ của phương tiện
     * @param loai loại xe mới
     * @param bienSo biển số mới
     * @param ngayBatDau ngày bắt đầu mới
     * @return {@code false} khi không có gì đổi; không ghi gì
     */
    public boolean capNhat(int id, int hoId, LoaiPhuongTien loai,
            String bienSo, LocalDate ngayBatDau) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.PHUONG_TIEN);
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn phương tiện cần sửa.");
        }
        kiemTraBatBuoc(hoId, loai, bienSo, ngayBatDau);
        String bienChuan = kiemTraBienSo(id, hoId, bienSo, ngayBatDau);

        PhuongTien sua = new PhuongTien(
                id, hoId, null, loai, bienChuan, ngayBatDau, null);
        try {
            return dao.capNhat(sua, nguoiDung);
        } catch (LoiCsdl | IllegalArgumentException loi) {
            kiemTraBienSo(id, hoId, bienSo, ngayBatDau);
            throw loi;
        }
    }

    /**
     * Kiểm tra dữ liệu trước khi hỏi xác nhận, chưa lưu gì.
     *
     * @param id mã phương tiện đang sửa, 0 khi đăng ký mới
     * @param hoId hộ của xe, 0 khi chưa chọn
     * @param loai loại xe
     * @param bienSo biển số người dùng nhập
     * @param ngayBatDau ngày bắt đầu gửi
     * @throws IllegalArgumentException khi thiếu, sai hoặc trùng biển số
     */
    public void kiemTra(int id, int hoId, LoaiPhuongTien loai, String bienSo,
            LocalDate ngayBatDau) {
        PhanQuyen.yeuCau(ManHinh.PHUONG_TIEN);
        kiemTraBatBuoc(hoId, loai, bienSo, ngayBatDau);
        kiemTraBienSo(id, hoId, bienSo, ngayBatDau);
    }

    /**
     * Ngừng gửi một phương tiện đang gửi (AC-105).
     *
     * @param id mã phương tiện
     * @param ngayNgung ngày ngừng gửi
     */
    public void ngungGui(int id, LocalDate ngayNgung) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.PHUONG_TIEN);
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn phương tiện cần ngừng gửi.");
        }
        if (ngayNgung == null) {
            throw new IllegalArgumentException(
                    "Vui lòng chọn ngày ngừng gửi.");
        }
        dao.ngungGui(id, ngayNgung, nguoiDung);
    }

    /**
     * Chuẩn hóa biển số theo giả định 66: chữ hoa, bỏ dấu cách, chấm, gạch.
     *
     * @param bienSo biển số thô
     * @return biển số đã chuẩn hóa
     */
    public static String chuanHoaBienSo(String bienSo) {
        if (bienSo == null) {
            return "";
        }
        return bienSo.trim()
                .replaceAll("[\\s.\\-]+", "")
                .toUpperCase(Locale.ROOT);
    }

    private static void kiemTraBatBuoc(int hoId, LoaiPhuongTien loai,
            String bienSo, LocalDate ngayBatDau) {
        Map<O, String> loi = new EnumMap<>(O.class);
        if (hoId <= 0) {
            loi.put(O.HO, "Vui lòng chọn hộ gia đình.");
        }
        if (loai == null) {
            loi.put(O.LOAI_XE, "Vui lòng chọn loại xe.");
        }
        if (bienSo == null || bienSo.isBlank()) {
            loi.put(O.BIEN_SO, "Vui lòng nhập biển số xe.");
        }
        if (ngayBatDau == null) {
            loi.put(O.NGAY_BAT_DAU, "Vui lòng chọn ngày bắt đầu gửi.");
        }
        LoiNhapLieu.baoNeuCo(loi);
    }

    /**
     * Kiểm dạng biển số, trùng với xe đang gửi, và xe cùng biển còn gửi ở
     * hộ khác tới sau ngày bắt đầu mới. Xe đang sửa mà giữ nguyên biển số cũ
     * thì không xét lại chữ và số.
     *
     * @return biển số đã chuẩn hóa
     */
    private String kiemTraBienSo(int id, int hoId, String bienSo,
            LocalDate ngayBatDau) {
        String chuan = chuanHoaBienSo(bienSo);
        if (!MAU_BIEN_SO.matcher(chuan).matches()) {
            throw loiBienSo("Biển số không hợp lệ (chỉ gồm chữ, số, 5–15 ký "
                    + "tự).");
        }
        Optional<PhuongTien> trung = dao.timDangGuiTheoBienSo(chuan);
        if (trung.isPresent() && trung.get().id() != id) {
            throw loiBienSo("Biển số " + chuan + " đang được căn hộ "
                    + trung.get().maCanHo() + " gửi.");
        }
        if (trung.isEmpty() && !CO_CHU_VA_SO.matcher(chuan).find()) {
            throw loiBienSo("Biển số phải có cả chữ và số, ví dụ "
                    + "30A12345.");
        }
        Optional<PhuongTien> conGui = dao.conGuiOHoKhac(chuan, hoId,
                ngayBatDau);
        if (conGui.isPresent()) {
            throw loiBienSo(PhuongTienDao.cauConGui(conGui.get()));
        }
        return chuan;
    }

    private static LoiNhapLieu loiBienSo(String cau) {
        return new LoiNhapLieu(Map.of(O.BIEN_SO, cau));
    }
}