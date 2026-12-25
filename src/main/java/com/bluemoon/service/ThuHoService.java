package com.bluemoon.service;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.ThuHoDao;
import com.bluemoon.model.DongTepThuHo;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.model.KhoanThuHo;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.util.ChuNhap;
import com.bluemoon.util.DocCsvThuHo;
import com.bluemoon.util.DocCsvThuHo.DongTho;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.SoTien;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Nghiệp vụ kiểm tra và nhập tệp CSV thông báo thu hộ điện, nước, internet
 * (US-025 phần 1: AC-110 – AC-113, AC-116; giả định 68 – 71). Chỉ Quản trị
 * viên được sử dụng ({@code ManHinh.NHAP_THU_HO}).
 */
public class ThuHoService {

    /** Số tiền tối đa cho mỗi khoản thu hộ (giả định 69). */
    public static final BigDecimal SO_TIEN_TOI_DA =
            new BigDecimal("100000000");

    private static final int MA_TRUNG_KHOA = 1062;
    private static final Pattern MAU_KY =
            Pattern.compile("^(0[1-9]|1[0-2])/(\\d{4})$");
    private static final Pattern MAU_SO_LIEN = Pattern.compile("^\\d+$");

    /**
     * Kết quả đọc và kiểm tra một tệp CSV thu hộ (chưa ghi vào CSDL).
     *
     * @param tenTep tên tệp đã chọn
     * @param cacDong mọi dòng trong tệp kèm kết quả kiểm tra
     * @param khoanHopLe danh sách khoản sẵn sàng ghi; rỗng nếu tệp còn lỗi
     * @param tongTienHopLe tổng tiền các dòng hợp lệ (đồng)
     */
    public record KetQuaXemTruoc(
            String tenTep,
            List<DongTepThuHo> cacDong,
            List<KhoanThuHo> khoanHopLe,
            BigDecimal tongTienHopLe) {

        /**
         * Số dòng hợp lệ trong tệp.
         *
         * @return số dòng không có lỗi
         */
        public int soDongHopLe() {
            int dem = 0;
            for (DongTepThuHo d : cacDong) {
                if (d.hopLe()) {
                    dem++;
                }
            }
            return dem;
        }

        /**
         * Số dòng có lỗi trong tệp.
         *
         * @return số dòng không hợp lệ
         */
        public int soDongLoi() {
            return cacDong.size() - soDongHopLe();
        }

        /**
         * Tệp có đủ điều kiện để nhập vào công nợ không (giả định 70).
         *
         * @return {@code true} khi có ít nhất một dòng và không có dòng lỗi
         */
        public boolean nhapDuoc() {
            return !cacDong.isEmpty() && soDongLoi() == 0;
        }
    }

    private record KhoaKy(int hoId, LoaiDichVuThuHo dichVu, YearMonth ky) {
    }

    private final HoGiaDinhDao hoGiaDinhDao;
    private final DotThuDao dotThuDao;
    private final ThuHoDao thuHoDao;

    /**
     * Khởi tạo dịch vụ nhập thu hộ.
     *
     * @param hoGiaDinhDao đọc danh sách hộ đang ở
     * @param dotThuDao kiểm tra tháng đã chốt công nợ
     * @param thuHoDao kiểm tra trùng và ghi các khoản thu hộ
     */
    public ThuHoService(HoGiaDinhDao hoGiaDinhDao, DotThuDao dotThuDao,
            ThuHoDao thuHoDao) {
        this.hoGiaDinhDao = hoGiaDinhDao;
        this.dotThuDao = dotThuDao;
        this.thuHoDao = thuHoDao;
    }

    /**
     * Các kỳ thu hộ đã nhập, hiện ở bước chọn tệp.
     *
     * @return mỗi dịch vụ của mỗi kỳ một dòng, kỳ mới nhất trước
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     */
    public List<KyThuHo> cacKyDaNhap() {
        PhanQuyen.yeuCau(ManHinh.NHAP_THU_HO);
        return thuHoDao.cacKyDaNhap();
    }

    /**
     * Đọc tệp CSV và kiểm tra toàn bộ dòng, chưa ghi gì vào CSDL (AC-110 –
     * AC-112).
     *
     * @param tep đường dẫn tệp CSV
     * @return kết quả xem trước từng dòng và các lý do lỗi (nếu có)
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     * @throws LoiNghiepVu khi tệp không đọc được, trống hoặc sai tiêu đề
     */
    public KetQuaXemTruoc xemTruoc(Path tep) {
        PhanQuyen.yeuCau(ManHinh.NHAP_THU_HO);
        if (tep == null || !Files.isRegularFile(tep)) {
            throw new LoiNghiepVu("Không tìm thấy tệp CSV đã chọn. Vui lòng "
                    + "chọn lại tệp.");
        }
        try {
            List<DongTho> dongTho = DocCsvThuHo.doc(tep);
            String tenTep = tep.getFileName() == null
                    ? tep.toString() : tep.getFileName().toString();
            return kiemTraCacDong(tenTep, dongTho);
        } catch (CharacterCodingException e) {
            throw new LoiNghiepVu("Tệp CSV không đúng bảng mã UTF-8. Vui lòng "
                    + "mở tệp bằng Excel, chọn Lưu thành (Save As), kiểu “CSV "
                    + "UTF-8”, rồi chọn lại tệp vừa lưu.");
        } catch (IOException e) {
            throw new LoiNghiepVu("Không mở được tệp CSV. Nếu tệp đang mở "
                    + "trong Excel, vui lòng đóng Excel rồi bấm “Kiểm tra "
                    + "lại”.");
        } catch (IllegalArgumentException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
    }

    /**
     * Đọc nội dung CSV từ {@link Reader} và kiểm tra toàn bộ dòng (chưa ghi
     * CSDL).
     *
     * @param tenTep tên tệp hiển thị và ghi nhật ký
     * @param nguon nguồn đọc nội dung CSV
     * @return kết quả xem trước
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     * @throws LoiNghiepVu khi nội dung trống hoặc sai tiêu đề
     */
    public KetQuaXemTruoc xemTruoc(String tenTep, Reader nguon) {
        PhanQuyen.yeuCau(ManHinh.NHAP_THU_HO);
        try {
            List<DongTho> dongTho = DocCsvThuHo.doc(nguon);
            String ten = Objects.requireNonNullElse(ChuNhap.gon(tenTep),
                    "thu-ho.csv");
            return kiemTraCacDong(ten, dongTho);
        } catch (IOException e) {
            throw new LoiNghiepVu("Không đọc được nội dung tệp CSV.");
        } catch (IllegalArgumentException e) {
            throw new LoiNghiepVu(e.getMessage());
        }
    }

    /**
     * Xác nhận nhập các khoản thu hộ hợp lệ vào công nợ trong một giao dịch
     * kèm nhật ký {@code NHAP_THU_HO} (AC-113).
     *
     * @param xemTruoc kết quả xem trước từ {@link #xemTruoc}
     * @return số khoản và tổng tiền đã ghi
     * @throws LoiKhongCoQuyen khi chưa đăng nhập hoặc không phải Quản trị viên
     * @throws LoiNghiepVu khi tệp trống, còn dòng sai hoặc bị trùng khi ghi
     */
    public KetQuaNhapThuHo nhap(KetQuaXemTruoc xemTruoc) {
        NguoiDung nguoiDung = PhanQuyen.yeuCau(ManHinh.NHAP_THU_HO);
        if (xemTruoc == null || xemTruoc.cacDong().isEmpty()) {
            throw new LoiNghiepVu("Chưa có dữ liệu thu hộ để nhập.");
        }
        if (!xemTruoc.nhapDuoc() || xemTruoc.khoanHopLe().isEmpty()) {
            throw new LoiNghiepVu("Tệp còn " + xemTruoc.soDongLoi() + " dòng "
                    + "sai nên không thể nhập. Vui lòng sửa tệp rồi bấm “Kiểm "
                    + "tra lại”.");
        }
        try {
            return thuHoDao.nhap(
                    xemTruoc.khoanHopLe(), xemTruoc.tenTep(), nguoiDung);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new LoiNghiepVu(e.getMessage());
        } catch (LoiCsdl e) {
            if (laTrungKhoa(e)) {
                throw new LoiNghiepVu(
                        "Một khoản thu hộ trong tệp đã được nhập trước đó. Vui "
                        + "lòng kiểm tra lại tệp.");
            }
            throw e;
        }
    }

    private KetQuaXemTruoc kiemTraCacDong(String tenTep,
            List<DongTho> cacDongTho) {
        if (cacDongTho.isEmpty()) {
            throw new LoiNghiepVu("Tệp CSV không có dòng dữ liệu nào.");
        }
        Map<String, HoGiaDinh> hoDangO = taiHoDangO();
        Map<YearMonth, Boolean> kyDaChot = new HashMap<>();
        Map<YearMonth, Set<ThuHoDao.KhoaThuHo>> daNhapTheoKy = new HashMap<>();
        Map<KhoaKy, Integer> dongTrongTep = new HashMap<>();

        List<DongTepThuHo> ketQuaDong = new ArrayList<>();
        List<KhoanThuHo> khoanHopLe = new ArrayList<>();
        BigDecimal tongTien = BigDecimal.ZERO;
        boolean coLoi = false;

        for (DongTho tho : cacDongTho) {
            List<String> loi = new ArrayList<>();
            if (tho.loiCauTruc() != null) {
                loi.add(tho.loiCauTruc());
            }
            HoGiaDinh ho = kiemTraCanHo(tho.maCanHo(), hoDangO, loi);
            LoaiDichVuThuHo dv = kiemTraDichVu(tho.loaiDichVu(), loi);
            YearMonth ky = kiemTraKy(tho.ky(), kyDaChot, loi);
            BigDecimal soTien = kiemTraSoTien(tho.soTien(), loi);

            if (ho != null && dv != null && ky != null) {
                kiemTraTrung(tho.soDong(), ho, dv, ky, tho.ky(),
                        dongTrongTep, daNhapTheoKy, loi);
            }

            DongTepThuHo dong = new DongTepThuHo(tho.soDong(), tho.maCanHo(),
                    tho.loaiDichVu(), tho.ky(), tho.soTien(),
                    List.copyOf(loi));
            ketQuaDong.add(dong);
            if (dong.hopLe()) {
                khoanHopLe.add(new KhoanThuHo(
                        ho.id(), ho.maCanHo(), dv, ky, soTien));
                tongTien = tongTien.add(soTien);
            } else {
                coLoi = true;
            }
        }

        List<KhoanThuHo> sanSangGhi = coLoi
                ? List.of() : List.copyOf(khoanHopLe);
        return new KetQuaXemTruoc(
                tenTep, List.copyOf(ketQuaDong), sanSangGhi, tongTien);
    }

    private Map<String, HoGiaDinh> taiHoDangO() {
        Map<String, HoGiaDinh> banDo = new HashMap<>();
        for (HoGiaDinh ho : hoGiaDinhDao.layDanhSachDangO()) {
            if (ho.maCanHo() != null) {
                banDo.put(ho.maCanHo().strip().toUpperCase(Locale.ROOT), ho);
            }
        }
        return banDo;
    }

    private static HoGiaDinh kiemTraCanHo(String maCanHo,
            Map<String, HoGiaDinh> hoDangO, List<String> loi) {
        if (maCanHo == null || maCanHo.isBlank()) {
            loi.add("Thiếu mã căn hộ");
            return null;
        }
        HoGiaDinh ho = hoDangO.get(maCanHo.strip().toUpperCase(Locale.ROOT));
        if (ho == null) {
            loi.add("Không có hộ đang ở với mã căn hộ “" + maCanHo + "”");
        }
        return ho;
    }

    private static LoaiDichVuThuHo kiemTraDichVu(String loaiDichVu,
            List<String> loi) {
        if (loaiDichVu == null || loaiDichVu.isBlank()) {
            loi.add("Thiếu loại dịch vụ");
            return null;
        }
        String chuan = loaiDichVu.strip().toUpperCase(Locale.ROOT);
        for (LoaiDichVuThuHo dv : LoaiDichVuThuHo.values()) {
            if (dv.name().equals(chuan)) {
                return dv;
            }
        }
        loi.add("Loại dịch vụ “" + loaiDichVu + "” không hợp lệ (chỉ nhận "
                + "DIEN, NUOC, INTERNET)");
        return null;
    }

    private YearMonth kiemTraKy(String kyChu, Map<YearMonth, Boolean> kyDaChot,
            List<String> loi) {
        if (kyChu == null || kyChu.isBlank()) {
            loi.add("Thiếu tháng (cột ky)");
            return null;
        }
        var khop = MAU_KY.matcher(kyChu.strip());
        if (!khop.matches()) {
            loi.add("Tháng “" + kyChu + "” sai dạng (cột ky ghi tháng/năm, ví "
                    + "dụ 12/2026)");
            return null;
        }
        int thang = Integer.parseInt(khop.group(1));
        int nam = Integer.parseInt(khop.group(2));
        YearMonth ky = YearMonth.of(nam, thang);
        boolean daChot = kyDaChot.computeIfAbsent(
                ky, k -> dotThuDao.timTheoThang(k.atDay(1)).isPresent());
        if (!daChot) {
            loi.add("Tháng " + kyChu + " chưa chốt công nợ");
            return null;
        }
        return ky;
    }

    private static BigDecimal kiemTraSoTien(String soTienChu,
            List<String> loi) {
        if (soTienChu == null || soTienChu.isBlank()) {
            loi.add("Thiếu số tiền");
            return null;
        }
        String gon = soTienChu.strip();
        if (!MAU_SO_LIEN.matcher(gon).matches()) {
            loi.add("Số tiền “" + soTienChu + "” phải là số nguyên dương viết "
                    + "liền, không dấu chấm");
            return null;
        }
        BigDecimal giaTri = new BigDecimal(gon);
        if (giaTri.signum() <= 0) {
            loi.add("Số tiền phải lớn hơn 0");
            return null;
        }
        if (giaTri.compareTo(SO_TIEN_TOI_DA) > 0) {
            loi.add("Số tiền tối đa là " + SoTien.dinhDangDong(SO_TIEN_TOI_DA));
            return null;
        }
        return giaTri;
    }

    private void kiemTraTrung(int soDong, HoGiaDinh ho, LoaiDichVuThuHo dv,
            YearMonth ky, String kyChu,
            Map<KhoaKy, Integer> dongTrongTep,
            Map<YearMonth, Set<ThuHoDao.KhoaThuHo>> daNhapTheoKy,
            List<String> loi) {
        KhoaKy khoaKy = new KhoaKy(ho.id(), dv, ky);
        Integer dongTruoc = dongTrongTep.putIfAbsent(khoaKy, soDong);
        if (dongTruoc != null) {
            loi.add("Trùng căn hộ, dịch vụ và tháng với dòng " + dongTruoc);
        }
        Set<ThuHoDao.KhoaThuHo> daNhap = daNhapTheoKy.computeIfAbsent(
                ky, thuHoDao::daNhap);
        if (daNhap.contains(new ThuHoDao.KhoaThuHo(ho.id(), dv))) {
            loi.add("Khoản " + dv.getTenKhoanThu() + " tháng " + kyChu + " của "
                    + "hộ " + ho.maCanHo() + " đã được nhập trước đó");
        }
    }

    private static boolean laTrungKhoa(LoiCsdl loi) {
        Throwable goc = loi.getCause();
        while (goc != null) {
            if (goc instanceof SQLException sql
                    && sql.getErrorCode() == MA_TRUNG_KHOA) {
                return true;
            }
            goc = goc.getCause();
        }
        return false;
    }
}
