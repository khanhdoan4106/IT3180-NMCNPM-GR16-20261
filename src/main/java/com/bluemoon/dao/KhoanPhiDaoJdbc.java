package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Bản cài đặt JDBC của {@link KhoanPhiDao}.
 */
public class KhoanPhiDaoJdbc implements KhoanPhiDao {

    private static final String SQL_THEM = "INSERT INTO khoan_phi "
            + "(ten, loai, cach_tinh, don_gia, tu_ngay, den_ngay, "
            + "trang_thai, ghi_chu) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_CHON = "SELECT id, ten, loai, "
            + "cach_tinh, don_gia, tu_ngay, den_ngay, trang_thai, "
            + "ghi_chu FROM khoan_phi ";

    private static final String SQL_DANH_SACH = SQL_CHON
            + "ORDER BY id DESC";

    private static final String SQL_TIM_THEO_ID = SQL_CHON
            + "WHERE id = ?";

    private static final String SQL_TIM_THEO_TEN = SQL_CHON
            + "WHERE LOWER(TRIM(ten)) = LOWER(TRIM(?)) LIMIT 1";

    private static final String SQL_CAP_NHAT_DON_GIA = "UPDATE khoan_phi "
            + "SET don_gia = ? WHERE id = ?";

    private static final String SQL_KIEM_TRA_TRUNG = "SELECT 1 FROM "
            + "khoan_phi WHERE LOWER(TRIM(ten)) = LOWER(TRIM(?)) "
            + "AND tu_ngay = ? LIMIT 1";

    private static final String SQL_KHOA = SQL_CHON
            + "WHERE id = ? FOR UPDATE";

    private static final String SQL_TRUNG_KHOAN_KHAC = "SELECT 1 FROM "
            + "khoan_phi WHERE LOWER(TRIM(ten)) = LOWER(TRIM(?)) "
            + "AND tu_ngay = ? AND id <> ? LIMIT 1";

    private static final String SQL_SUA = "UPDATE khoan_phi SET ten = ?, "
            + "cach_tinh = ?, don_gia = ?, tu_ngay = ?, den_ngay = ?, "
            + "ghi_chu = ? WHERE id = ?";

    private static final String SQL_DOI_TRANG_THAI =
            "UPDATE khoan_phi SET trang_thai = ? WHERE id = ?";

    /** Ngày phiếu chưa hủy sớm nhất và muộn nhất của một khoản. */
    private static final String SQL_NGAY_PHIEU =
            "SELECT MIN(DATE(p.thoi_diem)), MAX(DATE(p.thoi_diem)) "
            + "FROM phieu_thu p JOIN phieu_thu_chi_tiet c "
            + "ON c.phieu_thu_id = p.id "
            + "WHERE c.khoan_phi_id = ? AND p.da_huy = FALSE";

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;

    /**
     * Khởi tạo DAO dùng cấu hình mặc định trong {@code config/db.properties}.
     */
    public KhoanPhiDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Khởi tạo DAO với nguồn kết nối chỉ định.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public KhoanPhiDaoJdbc(NguonKetNoi nguonKetNoi) {
        this(nguonKetNoi, new NhatKyDaoJdbc(nguonKetNoi));
    }

    /**
     * Khởi tạo DAO với nguồn kết nối và DAO nhật ký chỉ định.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     * @param nhatKyDao DAO ghi nhật ký thao tác
     */
    public KhoanPhiDaoJdbc(NguonKetNoi nguonKetNoi, NhatKyDao nhatKyDao) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = nhatKyDao;
    }

    @Override
    public int them(KhoanPhi kp) {
        return them(kp, null);
    }

    @Override
    public int them(KhoanPhi kp, NguoiDung nguoiDung) {
        try (Connection conn = nguonKetNoi.moKetNoi()) {
            conn.setAutoCommit(false);
            try {
                int id = chenKhoanPhi(conn, kp);
                if (nguoiDung != null
                        && kp.loai() == LoaiKhoanPhi.TU_NGUYEN) {
                    nhatKyDao.ghi(conn, nguoiDung,
                            ThaoTac.TAO_KHOAN_TU_NGUYEN,
                            "Khoản thu: " + kp.ten(),
                            noiDungTaoKhoanTuNguyen(kp));
                }
                conn.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException loiRollback) {
                    e.addSuppressed(loiRollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw doiLoi(e, kp.ten());
        }
    }

    /**
     * Hai máy cùng lưu một tên trong đợt thì ràng buộc của CSDL chặn máy
     * sau; đổi thành câu báo cho người dùng.
     */
    private static RuntimeException doiLoi(SQLException loi, String ten) {
        return String.valueOf(loi.getMessage()).contains("uq_kp_ten_dot")
                ? new IllegalArgumentException(
                        String.format(LOI_TRUNG_TEN, ten), loi)
                : LoiCsdl.tu(loi);
    }

    @Override
    public boolean tonTaiTenKhac(String ten, LocalDate tuNgay, int khoanId) {
        try (Connection conn = nguonKetNoi.moKetNoi();
                PreparedStatement ps =
                        conn.prepareStatement(SQL_TRUNG_KHOAN_KHAC)) {
            ps.setString(1, ten);
            ps.setDate(2, Date.valueOf(tuNgay));
            ps.setInt(3, khoanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public boolean suaTuNguyen(KhoanPhi moi, NguoiDung nguoiDung) {
        try (Connection conn = nguonKetNoi.moKetNoi()) {
            conn.setAutoCommit(false);
            try {
                KhoanPhi cu = khoaKhoanTuNguyen(conn, moi.id());
                if (cu.trangThai() != TrangThaiKhoanPhi.DANG_THU) {
                    throw new IllegalArgumentException("Khoản đã ngừng thu. "
                            + "Vui lòng bấm “Thu trở lại” trước khi sửa.");
                }
                String thayDoi = noiDungSua(cu, moi);
                if (thayDoi.isEmpty()) {
                    conn.rollback();
                    return false;
                }
                kiemTraGomMoiPhieu(conn, moi);
                try (PreparedStatement ps = conn.prepareStatement(SQL_SUA)) {
                    ps.setString(1, moi.ten());
                    ps.setString(2, moi.cachTinh().name());
                    ps.setBigDecimal(3, moi.donGia());
                    ps.setDate(4, Date.valueOf(moi.tuNgay()));
                    ps.setDate(5, Date.valueOf(moi.denNgay()));
                    ps.setString(6, moi.ghiChu());
                    ps.setInt(7, moi.id());
                    ps.executeUpdate();
                }
                nhatKyDao.ghi(conn, nguoiDung, ThaoTac.SUA_KHOAN_TU_NGUYEN,
                        "Khoản thu: " + cu.ten(), thayDoi);
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                hoanTac(conn, e);
                throw e;
            }
        } catch (SQLException e) {
            throw doiLoi(e, moi.ten());
        }
    }

    @Override
    public void doiTrangThai(int id, TrangThaiKhoanPhi moi,
            NguoiDung nguoiDung) {
        try (Connection conn = nguonKetNoi.moKetNoi()) {
            conn.setAutoCommit(false);
            try {
                KhoanPhi cu = khoaKhoanTuNguyen(conn, id);
                if (cu.trangThai() == moi) {
                    throw new IllegalArgumentException("Khoản đang ở trạng "
                            + "thái “" + moi.getTen() + "”.");
                }
                try (PreparedStatement ps =
                        conn.prepareStatement(SQL_DOI_TRANG_THAI)) {
                    ps.setString(1, moi.name());
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                nhatKyDao.ghi(conn, nguoiDung, ThaoTac.SUA_KHOAN_TU_NGUYEN,
                        "Khoản thu: " + cu.ten(),
                        new NoiDungThayDoi().them("Trạng thái",
                                cu.trangThai().getTen(), moi.getTen())
                                .noiDung());
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                hoanTac(conn, e);
                throw e;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static void hoanTac(Connection conn, Exception loi) {
        try {
            conn.rollback();
        } catch (SQLException loiRollback) {
            loi.addSuppressed(loiRollback);
        }
    }

    /** Khóa dòng khoản thu; phiếu mới cho khoản này phải chờ. */
    private KhoanPhi khoaKhoanTuNguyen(Connection conn, int id)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_KHOA)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Khoản thu không tồn tại.");
                }
                KhoanPhi kp = docKhoanPhi(rs);
                if (kp.loai() != LoaiKhoanPhi.TU_NGUYEN) {
                    throw new IllegalArgumentException("Không thể sửa hoặc "
                            + "ngừng thu khoản bắt buộc ở đây.");
                }
                return kp;
            }
        }
    }

    /** AC-091: thời gian thu phải gồm ngày của mọi phiếu chưa hủy. */
    private static void kiemTraGomMoiPhieu(Connection conn, KhoanPhi moi)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_NGAY_PHIEU)) {
            ps.setInt(1, moi.id());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Date somNhat = rs.getDate(1);
                if (somNhat == null) {
                    return;
                }
                if (moi.tuNgay().isAfter(somNhat.toLocalDate())) {
                    throw new IllegalArgumentException("Đã có phiếu thu ngày "
                            + Ngay.dinhDang(somNhat.toLocalDate()) + " nên "
                            + "ngày bắt đầu không được sau ngày này.");
                }
                LocalDate muonNhat = rs.getDate(2).toLocalDate();
                if (moi.denNgay().isBefore(muonNhat)) {
                    throw new IllegalArgumentException("Đã có phiếu thu "
                            + "ngày " + Ngay.dinhDang(muonNhat) + " nên ngày "
                            + "kết thúc không được trước ngày này.");
                }
            }
        }
    }

    private static String noiDungSua(KhoanPhi cu, KhoanPhi moi) {
        return new NoiDungThayDoi()
                .them("Tên", cu.ten(), moi.ten())
                .them("Hình thức", cu.cachTinh().getTen(),
                        moi.cachTinh().getTen())
                .them("Số tiền cố định", tien(cu.donGia()),
                        tien(moi.donGia()))
                .them("Ngày bắt đầu", ngay(cu.tuNgay()), ngay(moi.tuNgay()))
                .them("Ngày kết thúc", ngay(cu.denNgay()),
                        ngay(moi.denNgay()))
                .them("Ghi chú", cu.ghiChu(), moi.ghiChu())
                .noiDung();
    }

    private static String tien(BigDecimal soTien) {
        return soTien == null ? null : SoTien.dinhDang(soTien);
    }

    private static String ngay(LocalDate ngay) {
        return ngay == null ? null : Ngay.dinhDang(ngay);
    }

    private static int chenKhoanPhi(Connection conn, KhoanPhi kp)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                SQL_THEM, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kp.ten());
            ps.setString(2, kp.loai().name());
            ps.setString(3, kp.cachTinh().name());
            if (kp.donGia() == null) {
                ps.setNull(4, Types.DECIMAL);
            } else {
                ps.setBigDecimal(4, kp.donGia());
            }
            ps.setDate(5, Date.valueOf(kp.tuNgay()));
            if (kp.denNgay() == null) {
                ps.setNull(6, Types.DATE);
            } else {
                ps.setDate(6, Date.valueOf(kp.denNgay()));
            }
            ps.setString(7, kp.trangThai().name());
            if (kp.ghiChu() == null || kp.ghiChu().isBlank()) {
                ps.setNull(8, Types.VARCHAR);
            } else {
                ps.setString(8, kp.ghiChu().trim());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new LoiCsdl(LoaiLoiCsdl.KHAC, null);
            }
        }
    }

    static String noiDungTaoKhoanTuNguyen(KhoanPhi kp) {
        String noiDung = "Tạo khoản thu tự nguyện, hình thức "
                + kp.cachTinh().getTen() + ", từ ngày "
                + Ngay.dinhDang(kp.tuNgay());
        if (kp.denNgay() != null) {
            noiDung += " đến ngày " + Ngay.dinhDang(kp.denNgay());
        }
        if (kp.donGia() != null) {
            noiDung += ", số tiền cố định "
                    + SoTien.dinhDangDong(kp.donGia());
        }
        if (kp.ghiChu() != null && !kp.ghiChu().isBlank()) {
            noiDung += ", ghi chú: " + kp.ghiChu().trim();
        }
        return noiDung;
    }

    @Override
    public boolean tonTaiTenTrongDot(String ten, LocalDate tuNgay) {
        try (Connection conn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = conn.prepareStatement(
                        SQL_KIEM_TRA_TRUNG)) {
            ps.setString(1, ten);
            ps.setDate(2, Date.valueOf(tuNgay));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<KhoanPhi> layDanhSach() {
        try (Connection conn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = conn.prepareStatement(SQL_DANH_SACH);
                ResultSet rs = ps.executeQuery()) {
            List<KhoanPhi> ketQua = new ArrayList<>();
            while (rs.next()) {
                ketQua.add(docKhoanPhi(rs));
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<KhoanPhi> timTheoId(int id) {
        try (Connection conn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = conn.prepareStatement(SQL_TIM_THEO_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docKhoanPhi(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<KhoanPhi> timTheoTen(String ten) {
        try (Connection conn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = conn.prepareStatement(
                        SQL_TIM_THEO_TEN)) {
            ps.setString(1, ten);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docKhoanPhi(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public void capNhatDonGia(int id, BigDecimal donGiaMoi,
            NguoiDung nguoiDung, String noiDungNhatKy) {
        try (Connection conn = nguonKetNoi.moKetNoi()) {
            conn.setAutoCommit(false);
            try {
                String tenKhoan = "";
                try (PreparedStatement psDoc = conn.prepareStatement(
                        "SELECT ten FROM khoan_phi WHERE id = ? FOR UPDATE")) {
                    psDoc.setInt(1, id);
                    try (ResultSet rs = psDoc.executeQuery()) {
                        if (rs.next()) {
                            tenKhoan = LoaiDichVuThuHo.tenHienThi(
                                    rs.getString("ten"));
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        SQL_CAP_NHAT_DON_GIA)) {
                    ps.setBigDecimal(1, donGiaMoi);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }

                if (nguoiDung != null && nhatKyDao != null) {
                    nhatKyDao.ghi(conn, nguoiDung, ThaoTac.SUA_DON_GIA,
                            "Khoản thu: " + tenKhoan, noiDungNhatKy);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException loiRb) {
                    e.addSuppressed(loiRb);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private KhoanPhi docKhoanPhi(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String ten = LoaiDichVuThuHo.tenHienThi(rs.getString("ten"));
        LoaiKhoanPhi loai = LoaiKhoanPhi.valueOf(rs.getString("loai"));
        CachTinhPhi cachTinh = CachTinhPhi.valueOf(rs.getString("cach_tinh"));
        BigDecimal donGia = rs.getBigDecimal("don_gia");
        LocalDate tuNgay = rs.getDate("tu_ngay").toLocalDate();
        Date denNgaySql = rs.getDate("den_ngay");
        LocalDate denNgay = denNgaySql == null
                ? null : denNgaySql.toLocalDate();
        TrangThaiKhoanPhi trangThai = TrangThaiKhoanPhi.valueOf(
                rs.getString("trang_thai"));
        String ghiChu = rs.getString("ghi_chu");
        return new KhoanPhi(id, ten, loai, cachTinh, donGia, tuNgay, denNgay,
                trangThai, ghiChu);
    }
}
