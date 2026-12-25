package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.util.Ngay;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** {@link PhuongTienDao} trên MySQL (US-024, AC-101 – AC-109). */
public class PhuongTienDaoJdbc implements PhuongTienDao {

    private static final String SQL_TIM_KIEM =
            "SELECT pt.id, pt.ho_id, h.ma_can_ho, pt.loai, pt.bien_so, "
            + "pt.ngay_bat_dau, pt.ngay_ngung "
            + "FROM phuong_tien pt "
            + "JOIN ho_gia_dinh h ON h.id = pt.ho_id "
            + "ORDER BY h.ma_can_ho ASC, pt.bien_so ASC";

    private static final String SQL_TIM_DANG_GUI_BIEN_SO =
            "SELECT pt.id, pt.ho_id, h.ma_can_ho, pt.loai, pt.bien_so, "
            + "pt.ngay_bat_dau, pt.ngay_ngung "
            + "FROM phuong_tien pt "
            + "JOIN ho_gia_dinh h ON h.id = pt.ho_id "
            + "WHERE pt.bien_so_dang_gui = ? LIMIT 1";

    private static final String SQL_CON_GUI_HO_KHAC =
            "SELECT pt.id, pt.ho_id, h.ma_can_ho, pt.loai, pt.bien_so, "
            + "pt.ngay_bat_dau, pt.ngay_ngung "
            + "FROM phuong_tien pt "
            + "JOIN ho_gia_dinh h ON h.id = pt.ho_id "
            + "WHERE pt.bien_so = ? AND pt.ho_id <> ? AND pt.ngay_ngung > ? "
            + "ORDER BY pt.ngay_ngung DESC LIMIT 1";

    private static final String SQL_KIEM_TRA_HO_DANG_O =
            "SELECT ma_can_ho, trang_thai FROM ho_gia_dinh "
            + "WHERE id = ? FOR UPDATE";

    private static final String SQL_THEM =
            "INSERT INTO phuong_tien (ho_id, loai, bien_so, ngay_bat_dau) "
            + "VALUES (?, ?, ?, ?)";

    private static final String SQL_CAP_NHAT =
            "UPDATE phuong_tien "
            + "SET loai = ?, bien_so = ?, ngay_bat_dau = ? "
            + "WHERE id = ? AND ngay_ngung IS NULL";

    private static final String SQL_KHOA_XE =
            "SELECT (SELECT h.ma_can_ho FROM ho_gia_dinh h "
            + "WHERE h.id = pt.ho_id) AS ma_can_ho, pt.ho_id, "
            + "pt.loai, pt.bien_so, pt.ngay_bat_dau, pt.ngay_ngung "
            + "FROM phuong_tien pt "
            + "WHERE pt.id = ? FOR UPDATE";

    private static final String SQL_NGUNG_GUI =
            "UPDATE phuong_tien SET ngay_ngung = ? WHERE id = ?";

    private static final String SQL_DANH_SACH_TINH_PHI =
            "SELECT pt.id, pt.ho_id, h.ma_can_ho, pt.loai, pt.bien_so, "
            + "pt.ngay_bat_dau, pt.ngay_ngung "
            + "FROM phuong_tien pt "
            + "JOIN ho_gia_dinh h ON h.id = pt.ho_id "
            + "WHERE pt.ngay_bat_dau <= ? "
            + "AND (pt.ngay_ngung IS NULL OR pt.ngay_ngung >= ?) "
            + "ORDER BY h.ma_can_ho ASC, pt.bien_so ASC";

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;

    /** Dùng cấu hình mặc định trong {@code config/db.properties}. */
    public PhuongTienDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định (test).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public PhuongTienDaoJdbc(NguonKetNoi nguonKetNoi) {
        this(nguonKetNoi, new NhatKyDaoJdbc(nguonKetNoi));
    }

    /**
     * Dùng DAO nhật ký chỉ định để kiểm tra giao dịch và rollback.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     * @param nhatKyDao DAO ghi nhật ký trên cùng kết nối
     */
    public PhuongTienDaoJdbc(NguonKetNoi nguonKetNoi,
            NhatKyDao nhatKyDao) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = nhatKyDao;
    }

    @Override
    public List<PhuongTien> timKiem(String tuKhoa) {
        String loc = chuanHoaTuKhoa(tuKhoa);
        List<PhuongTien> ketQua = new ArrayList<>();
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_TIM_KIEM);
                ResultSet kq = ps.executeQuery()) {
            while (kq.next()) {
                PhuongTien xe = docDong(kq);
                if (loc.isEmpty() || khopTuKhoa(xe, loc)) {
                    ketQua.add(xe);
                }
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<PhuongTien> timDangGuiTheoBienSo(String bienSo) {
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        SQL_TIM_DANG_GUI_BIEN_SO)) {
            ps.setString(1, bienSo);
            try (ResultSet kq = ps.executeQuery()) {
                if (kq.next()) {
                    return Optional.of(docDong(kq));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<PhuongTien> conGuiOHoKhac(String bienSo, int hoId,
            LocalDate tuNgay) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            return docConGui(kn, bienSo, hoId, tuNgay);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static Optional<PhuongTien> docConGui(Connection kn,
            String bienSo, int hoId, LocalDate tuNgay) throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(
                SQL_CON_GUI_HO_KHAC)) {
            ps.setString(1, bienSo);
            ps.setInt(2, hoId);
            ps.setDate(3, Date.valueOf(tuNgay));
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next() ? Optional.of(docDong(kq))
                        : Optional.empty();
            }
        }
    }

    /**
     * Kiểm lại sau khi ghi, trước khi commit. Giao dịch đọc ở mức READ
     * COMMITTED nên thấy ngày ngừng máy khác vừa lưu.
     */
    private static void chanConGui(Connection kn, PhuongTien xe, int hoId)
            throws SQLException {
        Optional<PhuongTien> conGui = docConGui(kn, xe.bienSo(), hoId,
                xe.ngayBatDau());
        if (conGui.isPresent()) {
            throw new IllegalArgumentException(
                    PhuongTienDao.cauConGui(conGui.get()));
        }
    }

    private static void moGiaoDich(Connection kn) throws SQLException {
        kn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        kn.setAutoCommit(false);
    }

    @Override
    public int them(PhuongTien xe, NguoiDung nguoiDung) {
        int co = Statement.RETURN_GENERATED_KEYS;
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            moGiaoDich(kn);
            try {
                String maCanHo = khoaHoDangO(kn, xe.hoId());
                int idMoi;
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_THEM, co)) {
                    ps.setInt(1, xe.hoId());
                    ps.setString(2, xe.loai().name());
                    ps.setString(3, xe.bienSo());
                    ps.setDate(4, Date.valueOf(xe.ngayBatDau()));
                    ps.executeUpdate();
                    try (ResultSet khoa = ps.getGeneratedKeys()) {
                        khoa.next();
                        idMoi = khoa.getInt(1);
                    }
                }
                chanConGui(kn, xe, xe.hoId());
                String doiTuong = doiTuong(maCanHo, xe.bienSo());
                String noiDung = "Đăng ký " + xe.loai().getTen()
                        + ", bắt đầu gửi ngày "
                        + Ngay.dinhDang(xe.ngayBatDau());
                nhatKyDao.ghi(kn, nguoiDung, ThaoTac.THEM_PHUONG_TIEN,
                        doiTuong, noiDung);
                kn.commit();
                return idMoi;
            } catch (SQLException | RuntimeException loi) {
                hoanTac(kn, loi);
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public boolean capNhat(PhuongTien xe, NguoiDung nguoiDung) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            moGiaoDich(kn);
            try {
                ThongTinXe truoc = khoaVaDocXeDangGui(kn, xe.id());
                String noiDung = noiDungSua(truoc, xe);
                if (noiDung.isEmpty()) {
                    kn.rollback();
                    return false;
                }
                try (PreparedStatement ps = kn.prepareStatement(SQL_CAP_NHAT)) {
                    ps.setString(1, xe.loai().name());
                    ps.setString(2, xe.bienSo());
                    ps.setDate(3, Date.valueOf(xe.ngayBatDau()));
                    ps.setInt(4, xe.id());
                    ps.executeUpdate();
                }
                chanConGui(kn, xe, truoc.hoId());
                nhatKyDao.ghi(kn, nguoiDung, ThaoTac.SUA_PHUONG_TIEN,
                        doiTuong(truoc.maCanHo(), xe.bienSo()), noiDung);
                kn.commit();
                return true;
            } catch (SQLException | RuntimeException loi) {
                hoanTac(kn, loi);
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    /** Chỉ ghi phần đã đổi; rỗng khi không có gì đổi. */
    private static String noiDungSua(ThongTinXe truoc, PhuongTien xe) {
        List<String> doi = new ArrayList<>();
        if (truoc.loai() != xe.loai()) {
            doi.add("loại xe từ " + truoc.loai().getTen() + " thành "
                    + xe.loai().getTen());
        }
        if (!truoc.bienSo().equals(xe.bienSo())) {
            doi.add("biển số từ " + truoc.bienSo() + " thành "
                    + xe.bienSo());
        }
        if (!truoc.ngayBatDau().equals(xe.ngayBatDau())) {
            doi.add("ngày bắt đầu từ " + Ngay.dinhDang(truoc.ngayBatDau())
                    + " thành " + Ngay.dinhDang(xe.ngayBatDau()));
        }
        return doi.isEmpty() ? "" : "Sửa " + String.join(", ", doi);
    }

    @Override
    public void ngungGui(int id, LocalDate ngayNgung, NguoiDung nguoiDung) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                ThongTinXe xe = khoaVaDocXeDangGui(kn, id);
                kiemTraNgayNgung(xe.ngayBatDau(), ngayNgung);
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_NGUNG_GUI)) {
                    ps.setDate(1, Date.valueOf(ngayNgung));
                    ps.setInt(2, id);
                    if (ps.executeUpdate() != 1) {
                        throw new IllegalArgumentException(
                                "Phương tiện không tồn tại hoặc đã ngừng gửi.");
                    }
                }
                nhatKyDao.ghi(kn, nguoiDung, ThaoTac.NGUNG_PHUONG_TIEN,
                        doiTuong(xe.maCanHo(), xe.bienSo()),
                        "Ngừng gửi từ ngày " + Ngay.dinhDang(ngayNgung));
                kn.commit();
            } catch (SQLException | RuntimeException loi) {
                hoanTac(kn, loi);
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<PhuongTien> danhSachTinhPhi(YearMonth thang) {
        if (thang == null) {
            throw new IllegalArgumentException("Vui lòng chọn tháng tính phí.");
        }
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        SQL_DANH_SACH_TINH_PHI)) {
            ps.setDate(1, Date.valueOf(thang.atEndOfMonth()));
            ps.setDate(2, Date.valueOf(thang.atDay(1)));
            try (ResultSet kq = ps.executeQuery()) {
                List<PhuongTien> ketQua = new ArrayList<>();
                while (kq.next()) {
                    ketQua.add(docDong(kq));
                }
                return ketQua;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    /** Khóa dòng hộ đang ở, trả về mã căn hộ. */
    private static String khoaHoDangO(Connection kn, int hoId)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(
                SQL_KIEM_TRA_HO_DANG_O)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy hộ gia đình.");
                }
                if (!"DANG_O".equals(kq.getString("trang_thai"))) {
                    throw new IllegalArgumentException(
                            "Chỉ có thể đăng ký phương tiện cho hộ đang ở.");
                }
                return kq.getString("ma_can_ho");
            }
        }
    }

    private static ThongTinXe khoaVaDocXeDangGui(Connection kn, int id)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_XE)) {
            ps.setInt(1, id);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy phương tiện.");
                }
                if (kq.getDate("ngay_ngung") != null) {
                    throw new IllegalArgumentException(
                            "Phương tiện đã ngừng gửi trước đó.");
                }
                return new ThongTinXe(kq.getInt("ho_id"),
                        kq.getString("ma_can_ho"),
                        LoaiPhuongTien.valueOf(kq.getString("loai")),
                        kq.getString("bien_so"),
                        kq.getDate("ngay_bat_dau").toLocalDate());
            }
        }
    }

    private static void kiemTraNgayNgung(LocalDate ngayBatDau,
            LocalDate ngayNgung) {
        if (ngayNgung.isBefore(ngayBatDau)) {
            throw new IllegalArgumentException(
                    "Ngày ngừng gửi không được trước ngày bắt đầu.");
        }
    }

    private static String doiTuong(String maCanHo, String bienSo) {
        return "Phương tiện " + bienSo + " (hộ " + maCanHo + ")";
    }

    private static void hoanTac(Connection kn, Exception loi) {
        try {
            kn.rollback();
        } catch (SQLException loiRollback) {
            loi.addSuppressed(loiRollback);
        }
    }

    private static String chuanHoaTuKhoa(String tuKhoa) {
        if (tuKhoa == null) {
            return "";
        }
        return tuKhoa.trim().replaceAll("[\\s.\\-]+", "")
                .toUpperCase(Locale.ROOT);
    }

    private static boolean khopTuKhoa(PhuongTien xe, String loc) {
        String canHo = xe.maCanHo() == null ? ""
                : xe.maCanHo().toUpperCase(Locale.ROOT);
        return canHo.contains(loc) || xe.bienSo().contains(loc);
    }

    private static PhuongTien docDong(ResultSet kq) throws SQLException {
        Date ngayNgung = kq.getDate("ngay_ngung");
        return new PhuongTien(
                kq.getInt("id"),
                kq.getInt("ho_id"),
                kq.getString("ma_can_ho"),
                LoaiPhuongTien.valueOf(kq.getString("loai")),
                kq.getString("bien_so"),
                kq.getDate("ngay_bat_dau").toLocalDate(),
                ngayNgung == null ? null : ngayNgung.toLocalDate());
    }

    private record ThongTinXe(int hoId, String maCanHo,
            LoaiPhuongTien loai, String bienSo, LocalDate ngayBatDau) {
    }
}