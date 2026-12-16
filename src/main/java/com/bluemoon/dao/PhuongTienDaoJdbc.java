package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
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

/** {@link PhuongTienDao} trên MySQL (US-024 phần 1: AC-101 – AC-105). */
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

    private static final String SQL_KIEM_TRA_HO_DANG_O =
            "SELECT trang_thai FROM ho_gia_dinh WHERE id = ? FOR UPDATE";

    private static final String SQL_THEM =
            "INSERT INTO phuong_tien (ho_id, loai, bien_so, ngay_bat_dau) "
            + "VALUES (?, ?, ?, ?)";

    private static final String SQL_CAP_NHAT =
            "UPDATE phuong_tien "
            + "SET loai = ?, bien_so = ?, ngay_bat_dau = ? "
            + "WHERE id = ? AND ngay_ngung IS NULL";

    private static final String SQL_KHOA_XE =
            "SELECT ngay_bat_dau, ngay_ngung FROM phuong_tien "
            + "WHERE id = ? FOR UPDATE";

    private static final String SQL_NGUNG_GUI =
            "UPDATE phuong_tien SET ngay_ngung = ? WHERE id = ?";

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
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = new NhatKyDaoJdbc(nguonKetNoi);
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
    public int them(PhuongTien xe, NguoiDung nguoiDung) {
        int co = Statement.RETURN_GENERATED_KEYS;
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                kiemTraHoDangO(kn, xe.hoId());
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
                // TV3 Hùng sẽ bổ sung ghi nhật ký AC-109 qua nhatKyDao tại đây.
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
    public void capNhat(PhuongTien xe, NguoiDung nguoiDung) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try (PreparedStatement ps = kn.prepareStatement(SQL_CAP_NHAT)) {
                ps.setString(1, xe.loai().name());
                ps.setString(2, xe.bienSo());
                ps.setDate(3, Date.valueOf(xe.ngayBatDau()));
                ps.setInt(4, xe.id());
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException(
                            "Phương tiện không tồn tại hoặc đã ngừng gửi.");
                }
                // TV3 Hùng sẽ bổ sung ghi nhật ký AC-109 qua nhatKyDao tại đây.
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
    public void ngungGui(int id, LocalDate ngayNgung, NguoiDung nguoiDung) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                khoaVaKiemTraNgayNgung(kn, id, ngayNgung);
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_NGUNG_GUI)) {
                    ps.setDate(1, Date.valueOf(ngayNgung));
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                // TV3 Hùng sẽ bổ sung ghi nhật ký AC-109 qua nhatKyDao tại đây.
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
        throw new UnsupportedOperationException("Chưa làm: AC-106");
    }

    private static void kiemTraHoDangO(Connection kn, int hoId)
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
                            "Chỉ đăng ký phương tiện cho hộ đang ở.");
                }
            }
        }
    }

    private static void khoaVaKiemTraNgayNgung(Connection kn, int id,
            LocalDate ngayNgung) throws SQLException {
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
                LocalDate ngayBatDau = kq.getDate("ngay_bat_dau")
                        .toLocalDate();
                if (ngayNgung.isBefore(ngayBatDau)) {
                    throw new IllegalArgumentException(
                            "Ngày ngừng không được trước ngày bắt đầu.");
                }
            }
        }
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
}