package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Bản JDBC của {@link PhieuThuDao}. */
public class PhieuThuDaoJdbc implements PhieuThuDao {

    /** Câu báo khi hộ đã chuyển đi mà phiếu có dòng đóng góp. */
    public static final String LOI_HO_DA_CHUYEN_DI =
            "Hộ đã chuyển đi chỉ thu các khoản còn nợ.";

    /** Số biên lai lớn nhất trong một năm (chk_bdbl_so_cuoi). */
    static final int SO_TOI_DA = 99999;

    /** Câu nhắc cuối mỗi lỗi khoản phải nộp (giả định 34). */
    public static final String TRA_CUU_LAI = " Vui lòng tra cứu lại công "
            + "nợ của hộ rồi thu.";

    /**
     * Khóa một khoản phải nộp kèm tên khoản và tháng; chỉ khóa dòng
     * {@code phai_nop}, không khóa khoản thu và đợt thu dùng chung.
     */
    private static final String SQL_KHOA_PHAI_NOP = "SELECT pn.ho_id, "
            + "pn.khoan_phi_id, pn.so_tien, kp.ten, dt.thang "
            + "FROM phai_nop pn "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "WHERE pn.id = ? FOR UPDATE OF pn";

    /** Số biên lai của phiếu còn hiệu lực đã thu khoản phải nộp. */
    private static final String SQL_PHIEU_DA_THU = "SELECT p.nam, p.so "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu p ON p.id = ct.phieu_thu_id "
            + "WHERE ct.phai_nop_da_thu = ?";

    private static final String SQL_KHOA_HO = "SELECT ma_can_ho, trang_thai "
            + "FROM ho_gia_dinh WHERE id = ? FOR UPDATE";

    /**
     * Giao dịch cũ còn treo trên máy chủ thì chỉ chờ 10 giây rồi báo chưa
     * rõ, không để màn hình đứng lâu.
     */
    private static final String SQL_CHO_KHOA =
            "SET SESSION innodb_lock_wait_timeout = 10";

    /** Số biên lai có thể đã cấp cho phiếu khác nên khớp cả bốn cột sau. */
    private static final String SQL_TIM_PHIEU = "SELECT id FROM phieu_thu "
            + "WHERE nam = ? AND so = ? AND ho_id = ? AND nguoi_thu = ? "
            + "AND thoi_diem = ? AND tong_tien = ?";

    /** Chủ hộ lúc thu, ghi làm người nộp khi để trống (giả định 49). */
    private static final String SQL_CHU_HO = "SELECT ho_ten FROM nhan_khau "
            + "WHERE ho_id = ? AND quan_he = 'CHU_HO'";

    private static final String SQL_HO_CUA_PHIEU =
            "SELECT ho_id FROM phieu_thu WHERE id = ?";

    /** Ngày của phiếu so với ngày máy chủ dữ liệu (giả định 38). */
    private static final String SQL_KHOA_PHIEU = "SELECT nam, so, "
            + "tong_tien, nguoi_thu, da_huy, "
            + "DATE(thoi_diem) = CURDATE() AS trong_ngay "
            + "FROM phieu_thu WHERE id = ? FOR UPDATE";

    private static final String SQL_HUY_PHIEU = "UPDATE phieu_thu "
            + "SET da_huy = TRUE, nguoi_huy = ?, thoi_diem_huy = NOW(), "
            + "ly_do_huy = ? WHERE id = ?";

    /** Cột phai_nop_da_thu thành NULL, khoản phải nộp thu lại được. */
    private static final String SQL_BO_HIEU_LUC = "UPDATE "
            + "phieu_thu_chi_tiet SET con_hieu_luc = FALSE "
            + "WHERE phieu_thu_id = ?";

    private static final String SQL_GIO_MAY_CHU = "SELECT NOW()";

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

    /** Lớn nhất vừa cột phieu_thu.tong_tien DECIMAL(14, 2). */
    private static final BigDecimal TONG_TOI_DA =
            new BigDecimal("999999999999");

    private static final String SQL_CO_LAN_GHI = "SELECT kp.ten "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu p ON p.id = ct.phieu_thu_id "
            + "JOIN khoan_phi kp ON kp.id = ct.khoan_phi_id "
            + "WHERE p.ho_id = ? AND p.da_huy = FALSE "
            + "AND ct.phai_nop_id IS NULL AND ct.khoan_phi_id = ? LIMIT 1";

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");

    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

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
        PhieuChuaRo daGui = null;
        boolean daLuu = false;
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                PhieuChuaRo daGhi = ghiPhieu(kn, yc, nguoiThu);
                // Từ đây lỗi thì chưa biết máy chủ đã lưu hay chưa.
                daGui = daGhi;
                kn.commit();
                daLuu = true;
            } catch (SQLException | RuntimeException loi) {
                try {
                    kn.rollback();
                } catch (SQLException loiHoanTac) {
                    loi.addSuppressed(loiHoanTac);
                }
                throw loi;
            }
        } catch (SQLException e) {
            if (daGui == null) {
                throw LoiCsdl.tu(e);
            }
            // Đã commit mà lỗi lúc đóng kết nối thì phiếu vẫn lưu xong.
            if (!daLuu) {
                return timPhieu(daGui).orElseThrow(() -> LoiCsdl.tu(e));
            }
        }
        return daGui.phieu();
    }

    /** Ghi phiếu, các dòng và nhật ký; người gọi commit. */
    private PhieuChuaRo ghiPhieu(Connection kn, YeuCauLapPhieu yc,
            NguoiDung nguoiThu) throws SQLException {
        String maCanHo = khoaHo(kn, yc);
        kiemTraGhiKhongDong(kn, yc);
        kiemTraKhoanPhaiNop(kn, yc);
        LocalDateTime thoiDiem = gioMayChu(kn);
        int nam = thoiDiem.getYear();
        int so = capSo(kn, nam);
        BigDecimal tong = BigDecimal.ZERO;
        for (DongPhieuThu d : yc.cacDong()) {
            tong = tong.add(d.soTien());
        }
        if (tong.compareTo(TONG_TOI_DA) > 0) {
            throw new IllegalStateException("Tổng tiền phiếu lớn hơn "
                    + SoTien.dinhDangDong(TONG_TOI_DA)
                    + ", không lưu được.");
        }
        int phieuId = themPhieu(kn, yc, nguoiThu, nam, so, tong, thoiDiem);
        List<String> moTa = new ArrayList<>();
        try (PreparedStatement ps = kn.prepareStatement(SQL_THEM_DONG)) {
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
        nhatKyDao.ghi(kn, nguoiThu, ThaoTac.LAP_PHIEU_THU,
                "Phiếu " + PhieuThu.soBienLai(nam, so) + " (hộ " + maCanHo
                        + ")", noiDung(moTa, tong, yc));
        return new PhieuChuaRo(new PhieuThu(phieuId, nam, so, yc.hoId(),
                tong, yc.hinhThuc(), thoiDiem), nguoiThu.id(), maCanHo);
    }

    @Override
    public Optional<PhieuThu> timPhieu(PhieuChuaRo chuaRo) {
        PhieuThu p = chuaRo.phieu();
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try (Statement lenh = kn.createStatement()) {
                lenh.execute(SQL_CHO_KHOA);
            }
            try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_HO)) {
                ps.setInt(1, p.hoId());
                ps.executeQuery().close();
            }
            try (PreparedStatement ps = kn.prepareStatement(SQL_TIM_PHIEU)) {
                ps.setInt(1, p.nam());
                ps.setInt(2, p.so());
                ps.setInt(3, p.hoId());
                ps.setInt(4, chuaRo.nguoiThuId());
                ps.setTimestamp(5, Timestamp.valueOf(p.thoiDiem()));
                ps.setBigDecimal(6, p.tongTien());
                try (ResultSet kq = ps.executeQuery()) {
                    return kq.next() ? Optional.of(new PhieuThu(
                            kq.getInt(1), p.nam(), p.so(), p.hoId(),
                            p.tongTien(), p.hinhThuc(), p.thoiDiem()))
                            : Optional.empty();
                }
            } finally {
                kn.rollback();
            }
        } catch (SQLException e) {
            throw new LoiPhieuChuaRo(chuaRo, e);
        }
    }

    @Override
    public String huyPhieu(int phieuId, String lyDo, NguoiDung nguoiHuy,
            boolean chiPhieuCuaMinh) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                String maCanHo = khoaHoCuaPhieu(kn, phieuId);
                String soBienLai;
                BigDecimal tong;
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_KHOA_PHIEU)) {
                    ps.setInt(1, phieuId);
                    try (ResultSet kq = ps.executeQuery()) {
                        kq.next();
                        soBienLai = PhieuThu.soBienLai(kq.getInt("nam"),
                                kq.getInt("so"));
                        tong = kq.getBigDecimal("tong_tien");
                        kiemTraDuocHuy(kq, soBienLai, nguoiHuy,
                                chiPhieuCuaMinh);
                    }
                }
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_HUY_PHIEU)) {
                    ps.setInt(1, nguoiHuy.id());
                    ps.setString(2, lyDo);
                    ps.setInt(3, phieuId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_BO_HIEU_LUC)) {
                    ps.setInt(1, phieuId);
                    ps.executeUpdate();
                }
                nhatKyDao.ghi(kn, nguoiHuy, ThaoTac.HUY_PHIEU_THU,
                        "Phiếu " + soBienLai + " (hộ " + maCanHo + ")",
                        "Tổng " + SoTien.dinhDangDong(tong) + "; lý do: "
                                + lyDo);
                kn.commit();
                return soBienLai;
            } catch (SQLException | RuntimeException loi) {
                try {
                    kn.rollback();
                } catch (SQLException loiHoanTac) {
                    loi.addSuppressed(loiHoanTac);
                }
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    /** Khóa hộ trước phiếu, cùng thứ tự khóa với lập phiếu. */
    private static String khoaHoCuaPhieu(Connection kn, int phieuId)
            throws SQLException {
        int hoId;
        try (PreparedStatement ps = kn.prepareStatement(SQL_HO_CUA_PHIEU)) {
            ps.setInt(1, phieuId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy phiếu thu.");
                }
                hoId = kq.getInt(1);
            }
        }
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                kq.next();
                return kq.getString("ma_can_ho");
            }
        }
    }

    private static void kiemTraDuocHuy(ResultSet phieu, String soBienLai,
            NguoiDung nguoiHuy, boolean chiPhieuCuaMinh)
            throws SQLException {
        if (phieu.getBoolean("da_huy")) {
            throw new IllegalStateException("Phiếu " + soBienLai
                    + " đã hủy trước đó.");
        }
        if (chiPhieuCuaMinh && phieu.getInt("nguoi_thu") != nguoiHuy.id()) {
            throw new IllegalStateException("Phiếu " + soBienLai + " do "
                    + "người khác lập. Thủ quỹ chỉ hủy được phiếu do mình "
                    + "lập; hãy nhờ Quản trị viên.");
        }
        if (!phieu.getBoolean("trong_ngay")) {
            throw new IllegalStateException("Phiếu " + soBienLai + " không "
                    + "lập trong hôm nay nên không hủy được.");
        }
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

    /**
     * 0 đ chỉ ghi khi hộ chưa có lần nào cho quỹ (giả định 29). Đọc sau khi
     * đã khóa dòng hộ, nên hai máy cùng ghi cho một hộ không lọt cả hai.
     */
    private static void kiemTraGhiKhongDong(Connection kn, YeuCauLapPhieu yc)
            throws SQLException {
        for (DongPhieuThu d : yc.cacDong()) {
            if (!d.laDongGop() || d.soTien().signum() != 0) {
                continue;
            }
            try (PreparedStatement ps = kn.prepareStatement(SQL_CO_LAN_GHI)) {
                ps.setInt(1, yc.hoId());
                ps.setInt(2, d.khoanPhiId());
                try (ResultSet kq = ps.executeQuery()) {
                    if (kq.next()) {
                        throw new IllegalStateException(String.format(
                                LOI_DA_CO_LAN_GHI, kq.getString(1)));
                    }
                }
            }
        }
    }

    /**
     * Khóa và đối chiếu từng khoản phải nộp trên phiếu với CSDL (giả định
     * 23, 34): phải thuộc đúng hộ, đúng khoản thu, số tiền bằng số tiền
     * hiện tại và chưa nằm trong phiếu còn hiệu lực. Sai một dòng thì từ
     * chối cả phiếu. Khóa theo thứ tự mã tăng dần để hai máy cùng thu
     * không chờ nhau vòng tròn. Dòng đóng góp tự nguyện bỏ qua.
     */
    private static void kiemTraKhoanPhaiNop(Connection kn, YeuCauLapPhieu yc)
            throws SQLException {
        List<DongPhieuThu> cacDong = new ArrayList<>();
        for (DongPhieuThu d : yc.cacDong()) {
            if (!d.laDongGop()) {
                cacDong.add(d);
            }
        }
        cacDong.sort((a, b) -> Integer.compare(a.phaiNopId(), b.phaiNopId()));
        for (DongPhieuThu d : cacDong) {
            kiemTraMotKhoan(kn, yc.hoId(), d);
        }
    }

    private static void kiemTraMotKhoan(Connection kn, int hoId,
            DongPhieuThu d) throws SQLException {
        String moTa;
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_PHAI_NOP)) {
            ps.setInt(1, d.phaiNopId());
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalStateException("Không tìm thấy khoản "
                            + "phải nộp trên phiếu." + TRA_CUU_LAI);
                }
                moTa = kq.getString("ten") + " tháng " + kq.getDate("thang")
                        .toLocalDate().format(THANG);
                if (kq.getInt("ho_id") != hoId) {
                    throw new IllegalStateException("Khoản " + moTa
                            + " không thuộc hộ đang thu." + TRA_CUU_LAI);
                }
                if (kq.getInt("khoan_phi_id") != d.khoanPhiId()) {
                    throw new IllegalStateException("Khoản " + moTa
                            + " không khớp khoản thu ghi trên phiếu."
                            + TRA_CUU_LAI);
                }
                BigDecimal hienTai = kq.getBigDecimal("so_tien");
                if (hienTai.compareTo(d.soTien()) != 0) {
                    throw new IllegalStateException("Số tiền khoản " + moTa
                            + " vừa đổi thành "
                            + SoTien.dinhDangDong(hienTai) + "."
                            + TRA_CUU_LAI);
                }
            }
        }
        try (PreparedStatement ps = kn.prepareStatement(SQL_PHIEU_DA_THU)) {
            ps.setInt(1, d.phaiNopId());
            try (ResultSet kq = ps.executeQuery()) {
                if (kq.next()) {
                    throw new IllegalStateException("Khoản " + moTa
                            + " đã được thu ở phiếu " + PhieuThu.soBienLai(
                                    kq.getInt("nam"), kq.getInt("so"))
                            + "." + TRA_CUU_LAI);
                }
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
            datChuoi(ps, 7, yc.nguoiNop() == null || yc.nguoiNop().isBlank()
                    ? tenChuHo(kn, yc.hoId()) : yc.nguoiNop());
            ps.setTimestamp(8, Timestamp.valueOf(thoiDiem));
            datChuoi(ps, 9, yc.ghiChu());
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }

    /** Tên chủ hộ hiện tại, {@code null} khi hộ chưa có chủ hộ. */
    private static String tenChuHo(Connection kn, int hoId)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_CHU_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next() ? kq.getString(1) : null;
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
        String mt = ten + " " + SoTien.dinhDangDong(d.soTien());
        return d.laDongGop() && d.soTien().signum() == 0
                ? mt + " (không đóng)" : mt;
    }

    private static String noiDung(List<String> moTa, BigDecimal tong,
            YeuCauLapPhieu yc) {
        String nd = String.join("; ", moTa) + "; tổng "
                + SoTien.dinhDangDong(tong)
                + (yc.hinhThuc() == null ? ", không thu tiền"
                        : ", " + yc.hinhThuc().getNhan().toLowerCase(VI_VN));
        return nd.length() <= 1000 ? nd : nd.substring(0, 999) + "…";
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
