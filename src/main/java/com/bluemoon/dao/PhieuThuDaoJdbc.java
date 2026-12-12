package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.YeuCauLapPhieu;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Bản JDBC của {@link PhieuThuDao}. */
public class PhieuThuDaoJdbc implements PhieuThuDao {

    /** Câu báo khi hộ đã chuyển đi mà phiếu có dòng đóng góp. */
    public static final String LOI_HO_DA_CHUYEN_DI =
            "Hộ đã chuyển đi chỉ thu các khoản còn nợ.";

    /** Câu báo khi công nợ đã thay đổi ở máy khác. */
    public static final String LOI_KHOAN_NO_THAY_DOI =
            "Khoản nợ vừa được thu hoặc thay đổi. Hãy tải lại công nợ.";

    /** Số biên lai lớn nhất trong một năm (chk_bdbl_so_cuoi). */
    static final int SO_TOI_DA = 99999;

    private static final String SQL_KHOA_HO = "SELECT ma_can_ho, trang_thai "
            + "FROM ho_gia_dinh WHERE id = ? FOR UPDATE";

    private static final String SQL_GIO_MAY_CHU = "SELECT NOW()";

    private static final String SQL_KHOA_KHOAN_PHAI_NOP = "SELECT pn.ho_id, "
            + "pn.khoan_phi_id, pn.so_tien, ct.id AS da_thu "
            + "FROM phai_nop pn LEFT JOIN phieu_thu_chi_tiet ct "
            + "ON ct.phai_nop_da_thu = pn.id WHERE pn.id = ? FOR UPDATE";

    private static final String SQL_TAO_DEM = "INSERT IGNORE INTO "
            + "bo_dem_bien_lai (nam, so_cuoi) VALUES (?, 0)";

    private static final String SQL_KHOA_DEM = "SELECT so_cuoi FROM "
            + "bo_dem_bien_lai WHERE nam = ? FOR UPDATE";

    private static final String SQL_TANG_DEM = "UPDATE bo_dem_bien_lai "
            + "SET so_cuoi = ? WHERE nam = ?";

    private static final String SQL_THEM_PHIEU = "INSERT INTO phieu_thu "
            + "(nam, so, ho_id, tong_tien, hinh_thuc, nguoi_thu, nguoi_nop, "
            + "thoi_diem, ghi_chu) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_THEM_DONG = "INSERT INTO "
            + "phieu_thu_chi_tiet (phieu_thu_id, khoan_phi_id, phai_nop_id, "
            + "so_tien) VALUES (?, ?, ?, ?)";

    private static final String SQL_TEN_KHOAN =
            "SELECT ten FROM khoan_phi WHERE id = ?";

    private static final String SQL_DONG_GOP_CUA_HO = "SELECT "
            + "ct.khoan_phi_id, COUNT(*) AS so_lan, SUM(ct.so_tien) AS tong "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu p ON p.id = ct.phieu_thu_id "
            + "WHERE p.ho_id = ? AND p.da_huy = FALSE "
            + "AND ct.phai_nop_id IS NULL GROUP BY ct.khoan_phi_id";

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;

    /** Dùng CSDL theo {@code config/db.properties}. */
    public PhieuThuDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public PhieuThuDaoJdbc(NguonKetNoi nguonKetNoi) {
        this(nguonKetNoi, new NhatKyDaoJdbc(nguonKetNoi));
    }

    /**
     * Dùng nguồn kết nối và DAO nhật ký chỉ định (test rollback).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     * @param nhatKyDao DAO ghi nhật ký trên cùng kết nối
     */
    public PhieuThuDaoJdbc(NguonKetNoi nguonKetNoi, NhatKyDao nhatKyDao) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = nhatKyDao;
    }

    @Override
    public PhieuThu lapPhieu(YeuCauLapPhieu yc, NguoiDung nguoiThu) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                String maCanHo = khoaHo(kn, yc);
                khoaVaKiemTraKhoanNo(kn, yc);
                LocalDateTime thoiDiem = gioMayChu(kn);
                int nam = thoiDiem.getYear();
                int so = capSo(kn, nam);
                BigDecimal tong = BigDecimal.ZERO;
                for (DongPhieuThu d : yc.cacDong()) {
                    tong = tong.add(d.soTien());
                }
                int phieuId = themPhieu(kn, yc, nguoiThu, nam, so, tong,
                        thoiDiem);
                List<String> moTa = new ArrayList<>();
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_THEM_DONG)) {
                    for (DongPhieuThu d : yc.cacDong()) {
                        ps.setInt(1, phieuId);
                        ps.setInt(2, d.khoanPhiId());
                        if (d.phaiNopId() == null) {
                            ps.setNull(3, Types.INTEGER);
                        } else {
                            ps.setInt(3, d.phaiNopId());
                        }
                        ps.setBigDecimal(4, d.soTien());
                        ps.addBatch();
                        moTa.add(moTaDong(kn, d));
                    }
                    ps.executeBatch();
                }
                String soBienLai = PhieuThu.soBienLai(nam, so);
                nhatKyDao.ghi(kn, nguoiThu.id(), ThaoTac.LAP_PHIEU_THU,
                        "Phiếu " + soBienLai + " (hộ " + maCanHo + ")",
                        noiDung(moTa, tong, yc));
                kn.commit();
                return new PhieuThu(phieuId, nam, so, yc.hoId(), tong,
                        yc.hinhThuc(), thoiDiem);
            } catch (SQLException | RuntimeException loi) {
                try {
                    kn.rollback();
                } catch (SQLException loiHoanTac) {
                    loi.addSuppressed(loiHoanTac);
                }
                if (loi instanceof SQLException sql && laThuTrung(sql)) {
                    throw new IllegalArgumentException(
                            LOI_KHOAN_NO_THAY_DOI, sql);
                }
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static void khoaVaKiemTraKhoanNo(Connection kn,
            YeuCauLapPhieu yc) throws SQLException {
        List<DongPhieuThu> ds = yc.cacDong().stream()
                .filter(d -> !d.laDongGop())
                .sorted(Comparator.comparing(DongPhieuThu::phaiNopId))
                .toList();
        Set<Integer> daKiemTra = new HashSet<>();
        try (PreparedStatement ps = kn.prepareStatement(
                SQL_KHOA_KHOAN_PHAI_NOP)) {
            for (DongPhieuThu d : ds) {
                if (d.phaiNopId() <= 0 || d.khoanPhiId() <= 0
                        || !daKiemTra.add(d.phaiNopId())) {
                    throw new IllegalArgumentException(
                            LOI_KHOAN_NO_THAY_DOI);
                }
                ps.setInt(1, d.phaiNopId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt("ho_id") != yc.hoId()
                            || rs.getInt("khoan_phi_id") != d.khoanPhiId()
                            || rs.getObject("da_thu") != null
                            || rs.getBigDecimal("so_tien") == null
                            || rs.getBigDecimal("so_tien").compareTo(
                                    d.soTien()) != 0) {
                        throw new IllegalArgumentException(
                                LOI_KHOAN_NO_THAY_DOI);
                    }
                }
            }
        }
    }

    private static boolean laThuTrung(SQLException loi) {
        for (SQLException e = loi; e != null; e = e.getNextException()) {
            if (e.getErrorCode() == 1062 && e.getMessage() != null
                    && e.getMessage().contains(
                            "uq_ptct_phai_nop_da_thu")) {
                return true;
            }
        }
        return false;
    }

    /** Khóa dòng hộ; hộ đã chuyển đi chỉ thu khoản còn nợ (giả định 39). */
    private static String khoaHo(Connection kn, YeuCauLapPhieu yc)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_HO)) {
            ps.setInt(1, yc.hoId());
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy hộ gia đình.");
                }
                boolean daChuyenDi = "DA_CHUYEN_DI"
                        .equals(kq.getString("trang_thai"));
                if (daChuyenDi && yc.cacDong().stream()
                        .anyMatch(DongPhieuThu::laDongGop)) {
                    throw new IllegalArgumentException(LOI_HO_DA_CHUYEN_DI);
                }
                return kq.getString("ma_can_ho");
            }
        }
    }

    private static LocalDateTime gioMayChu(Connection kn)
            throws SQLException {
        try (Statement lenh = kn.createStatement();
                ResultSet kq = lenh.executeQuery(SQL_GIO_MAY_CHU)) {
            kq.next();
            return kq.getTimestamp(1).toLocalDateTime().withNano(0);
        }
    }

    /**
     * Cấp số tiếp theo của năm: tạo dòng đếm nếu chưa có, khóa dòng rồi
     * tăng. Giao dịch hoàn tác thì số không tăng, nên số liên tục.
     */
    private static int capSo(Connection kn, int nam) throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_TAO_DEM)) {
            ps.setInt(1, nam);
            ps.executeUpdate();
        }
        int so;
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_DEM)) {
            ps.setInt(1, nam);
            try (ResultSet kq = ps.executeQuery()) {
                kq.next();
                so = kq.getInt(1) + 1;
            }
        }
        if (so > SO_TOI_DA) {
            throw new IllegalStateException("Đã hết số biên lai của năm "
                    + nam + ".");
        }
        try (PreparedStatement ps = kn.prepareStatement(SQL_TANG_DEM)) {
            ps.setInt(1, so);
            ps.setInt(2, nam);
            ps.executeUpdate();
        }
        return so;
    }

    private static int themPhieu(Connection kn, YeuCauLapPhieu yc,
            NguoiDung nguoiThu, int nam, int so, BigDecimal tong,
            LocalDateTime thoiDiem) throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_THEM_PHIEU,
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, nam);
            ps.setInt(2, so);
            ps.setInt(3, yc.hoId());
            ps.setBigDecimal(4, tong);
            if (yc.hinhThuc() == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, yc.hinhThuc().name());
            }
            ps.setInt(6, nguoiThu.id());
            datChuoi(ps, 7, yc.nguoiNop());
            ps.setTimestamp(8, Timestamp.valueOf(thoiDiem));
            datChuoi(ps, 9, yc.ghiChu());
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }

    private static void datChuoi(PreparedStatement ps, int viTri,
            String giaTri) throws SQLException {
        if (giaTri == null || giaTri.isBlank()) {
            ps.setNull(viTri, Types.VARCHAR);
        } else {
            ps.setString(viTri, giaTri.strip());
        }
    }

    /** Vd "Quỹ vì người nghèo 50.000 đ", "Quỹ khuyến học 0 đ (không đóng)". */
    private static String moTaDong(Connection kn, DongPhieuThu d)
            throws SQLException {
        String ten;
        try (PreparedStatement ps = kn.prepareStatement(SQL_TEN_KHOAN)) {
            ps.setInt(1, d.khoanPhiId());
            try (ResultSet kq = ps.executeQuery()) {
                ten = kq.next() ? kq.getString(1) : "Khoản thu";
            }
        }
        String mt = ten + " " + soTien(d.soTien());
        return d.laDongGop() && d.soTien().signum() == 0
                ? mt + " (không đóng)" : mt;
    }

    private static String noiDung(List<String> moTa, BigDecimal tong,
            YeuCauLapPhieu yc) {
        String nd = String.join("; ", moTa) + "; tổng " + soTien(tong)
                + (yc.hinhThuc() == null ? ", không thu tiền"
                        : ", " + yc.hinhThuc().getNhan().toLowerCase(VI_VN));
        return nd.length() <= 1000 ? nd : nd.substring(0, 999) + "…";
    }

    private static String soTien(BigDecimal giaTri) {
        return String.format(VI_VN, "%,.0f đ", giaTri);
    }

    @Override
    public Map<Integer, TrangThaiDongGop> dongGopCuaHo(int hoId) {
        Map<Integer, TrangThaiDongGop> ketQua = new HashMap<>();
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        SQL_DONG_GOP_CUA_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                while (kq.next()) {
                    ketQua.put(kq.getInt("khoan_phi_id"),
                            new TrangThaiDongGop(kq.getInt("so_lan"),
                                    kq.getBigDecimal("tong")));
                }
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}
