package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongBienLai;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.util.TimKiem;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bản JDBC của {@link BienLaiDao}. */
public class BienLaiDaoJdbc implements BienLaiDao {

    /** Chủ hộ tại lúc in (giả định 37); mỗi hộ tối đa một (chu_ho_cua). */
    private static final String CHU_HO = "LEFT JOIN nhan_khau ch "
            + "ON ch.ho_id = h.id AND ch.quan_he = 'CHU_HO' ";

    private static final String NGUOI_HUY =
            "LEFT JOIN tai_khoan th ON th.id = p.nguoi_huy ";

    private static final String TU_BANG =
            "FROM phieu_thu p JOIN ho_gia_dinh h ON h.id = p.ho_id "
            + "JOIN tai_khoan t ON t.id = p.nguoi_thu "
            + CHU_HO
            + NGUOI_HUY;

    private static final String SQL_CHON = "SELECT p.id, p.nam, p.so, "
            + "h.ma_can_ho, ch.ho_ten AS ten_chu_ho, p.hinh_thuc, "
            + "p.nguoi_nop, t.ho_ten AS nguoi_thu, "
            + "p.thoi_diem, p.tong_tien, p.so_lan_in, p.da_huy, "
            + "th.ho_ten AS nguoi_huy, p.thoi_diem_huy, p.ly_do_huy, "
            + "p.ghi_chu, "
            + "p.nguoi_thu AS nguoi_thu_id, "
            + "DATE(p.thoi_diem) = CURDATE() AS trong_ngay "
            + TU_BANG;

    private static final String SQL_PHIEU = SQL_CHON + "WHERE p.id = ?";

    /** Số biên lai như trên giấy, xem {@code PhieuThu.soBienLai}. */
    private static final String SO_BIEN_LAI = "CONCAT('PT-', p.nam, '-', "
            + "LPAD(p.so, GREATEST(5, LENGTH(p.so)), '0'))";

    private static final String SQL_CAC_KHOAN = "SELECT kp.ten, d.thang, "
            + "ct.so_tien, COALESCE(pn.so_luong, 1) AS so_luong, "
            + "kp.cach_tinh FROM phieu_thu_chi_tiet ct "
            + "LEFT JOIN phai_nop pn ON pn.id = ct.phai_nop_id "
            + "LEFT JOIN dot_thu d ON d.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = ct.khoan_phi_id "
            + "WHERE ct.phieu_thu_id = ? "
            + "ORDER BY ct.id";

    private static final String SQL_GHI_NHAN_IN = "UPDATE phieu_thu "
            + "SET so_lan_in = so_lan_in + 1 WHERE id = ? "
            + "AND tong_tien > 0";

    private final NguonKetNoi nguonKetNoi;

    /** Dùng cấu hình CSDL mặc định của ứng dụng. */
    public BienLaiDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public BienLaiDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
    }

    @Override
    public List<BienLai> tim(LocPhieuThu loc, Integer sauId, int gioiHan) {
        List<Object> thamSo = new ArrayList<>();
        String sql = SQL_CHON + dieuKien(loc, thamSo);
        if (sauId != null) {
            // Phiếu lập thêm trong lúc xem không làm lặp dòng đã hiện.
            sql += " AND (p.thoi_diem, p.id) < (SELECT m.thoi_diem, m.id "
                    + "FROM phieu_thu m WHERE m.id = ?)";
            thamSo.add(sauId);
        }
        sql += " ORDER BY p.thoi_diem DESC, p.id DESC LIMIT ?";
        thamSo.add(gioiHan);
        List<BienLai> ketQua = new ArrayList<>();
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            TraCuuNhatKyDaoJdbc.dat(ps, thamSo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(docPhieu(rs, List.of()));
                }
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<BienLai> phieuVuaLap(int nguoiThuId, int gioiHan) {
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_CHON
                        + "WHERE p.nguoi_thu = ? "
                        + "ORDER BY p.thoi_diem DESC, p.id DESC LIMIT ?")) {
            ps.setInt(1, nguoiThuId);
            ps.setInt(2, gioiHan);
            List<BienLai> ketQua = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(docPhieu(rs, List.of()));
                }
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public int dem(LocPhieuThu loc) {
        List<Object> thamSo = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM phieu_thu p "
                + "JOIN ho_gia_dinh h ON h.id = p.ho_id "
                + dieuKien(loc, thamSo);
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            TraCuuNhatKyDaoJdbc.dat(ps, thamSo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<YearMonth> cacThangCoPhieu() {
        return new BaoCaoThuDaoJdbc(nguonKetNoi).cacThangCoPhieuThu();
    }

    /**
     * Số biên lai khớp thì lấy phiếu ở mọi tháng, để phiếu cũ luôn tìm ra
     * mà in lại; mã căn hộ chỉ tìm trong tháng đang chọn.
     */
    private static String dieuKien(LocPhieuThu loc, List<Object> thamSo) {
        StringBuilder sql = new StringBuilder("WHERE (TRUE");
        if (loc.thang() != null) {
            sql.append(" AND p.thoi_diem >= ? AND p.thoi_diem < ?");
            thamSo.add(loc.thang().atDay(1).atStartOfDay());
            thamSo.add(loc.thang().plusMonths(1).atDay(1).atStartOfDay());
        }
        String mau = TimKiem.mauLike(loc.tuKhoa());
        if (mau != null) {
            sql.append(" AND h.ma_can_ho LIKE ? ESCAPE '!' OR ")
                    .append(SO_BIEN_LAI).append(" LIKE ? ESCAPE '!'");
            thamSo.add(mau);
            thamSo.add(mau);
        }
        sql.append(")");
        if (loc.daHuy() != null) {
            sql.append(" AND p.da_huy = ?");
            thamSo.add(loc.daHuy());
        }
        if (loc.hinhThuc() != null) {
            sql.append(" AND p.hinh_thuc = ?");
            thamSo.add(loc.hinhThuc().name());
        }
        return sql.toString();
    }

    @Override
    public Optional<BienLai> tim(int phieuId) {
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_PHIEU)) {
            ps.setInt(1, phieuId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(docPhieu(rs, cacKhoan(kn, phieuId)));
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public void kiemTraNguoiIn(NguoiDung nguoi) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            new NhatKyDaoJdbc(nguonKetNoi).kiemTraNguoiGhi(kn, nguoi);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public int ghiNhanDaIn(int phieuId, NguoiDung nguoi) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                new NhatKyDaoJdbc(nguonKetNoi).kiemTraNguoiGhi(kn, nguoi);
                int soLanIn = tangSoLanIn(kn, phieuId);
                kn.commit();
                return soLanIn;
            } catch (SQLException | RuntimeException e) {
                kn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static int tangSoLanIn(Connection kn, int phieuId)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_GHI_NHAN_IN)) {
            ps.setInt(1, phieuId);
            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException(
                        "Phiếu không tồn tại hoặc không thu tiền.");
            }
            try (PreparedStatement doc = kn.prepareStatement(
                    "SELECT so_lan_in FROM phieu_thu WHERE id = ?")) {
                doc.setInt(1, phieuId);
                try (ResultSet rs = doc.executeQuery()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        }
    }

    private static List<DongBienLai> cacKhoan(Connection kn, int phieuId)
            throws SQLException {
        List<DongBienLai> ketQua = new ArrayList<>();
        try (PreparedStatement ps = kn.prepareStatement(SQL_CAC_KHOAN)) {
            ps.setInt(1, phieuId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date thang = rs.getDate("thang");
                    ketQua.add(new DongBienLai(
                            LoaiDichVuThuHo.tenHienThi(rs.getString("ten")),
                            thang == null ? null
                                    : YearMonth.from(thang.toLocalDate()),
                            rs.getBigDecimal("so_tien"),
                            rs.getInt("so_luong"),
                            CachTinhPhi.valueOf(rs.getString("cach_tinh"))));
                }
            }
        }
        return ketQua;
    }

    private static BienLai docPhieu(ResultSet rs, List<DongBienLai> cacKhoan)
            throws SQLException {
        int nam = rs.getInt("nam");
        int so = rs.getInt("so");
        Timestamp timestamp = rs.getTimestamp("thoi_diem");
        Timestamp huy = rs.getTimestamp("thoi_diem_huy");
        return new BienLai(rs.getInt("id"),
                com.bluemoon.model.PhieuThu.soBienLai(nam, so),
                rs.getString("ma_can_ho"), rs.getString("ten_chu_ho"),
                rs.getString("hinh_thuc"),
                rs.getString("nguoi_nop"), rs.getString("nguoi_thu"),
                rs.getInt("nguoi_thu_id"), rs.getBoolean("trong_ngay"),
                timestamp.toLocalDateTime(), rs.getBigDecimal("tong_tien"),
                rs.getInt("so_lan_in"), rs.getBoolean("da_huy"),
                rs.getString("nguoi_huy"),
                huy == null ? null : huy.toLocalDateTime(),
                rs.getString("ly_do_huy"), cacKhoan,
                rs.getString("ghi_chu"));
    }
}
