package com.bluemoon.dao;

import java.util.Locale;
import java.time.LocalDate;
import java.math.BigDecimal;
import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.Ngay;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Bản JDBC của {@link HoGiaDinhDao}.
 */
public class HoGiaDinhDaoJdbc implements HoGiaDinhDao {

    private static final String SQL_DS_DANG_O =
            "SELECT h.id, h.ma_can_ho, h.loai_can_ho, "
            + "h.tang, h.dien_tich, "
            + "COALESCE(ch.ho_ten, '') AS ten_chu_ho, "
            + "h.so_dien_thoai, "
            + "(SELECT COUNT(*) FROM nhan_khau nk "
            + " WHERE nk.ho_id = h.id "
            + " AND nk.trang_thai = 'DANG_O') AS so_thanh_vien, "
            + "h.ngay_chuyen_den "
            + "FROM ho_gia_dinh h "
            + "LEFT JOIN nhan_khau ch ON ch.ho_id = h.id "
            + " AND ch.quan_he = 'CHU_HO' "
            + " AND ch.trang_thai = 'DANG_O' "
            + "WHERE h.trang_thai = 'DANG_O' "
            + "ORDER BY h.ma_can_ho";

    /** Hộ đã chuyển đi: chủ hộ và thành viên tính cả người đã chuyển đi. */
    private static final String SQL_DS_DA_CHUYEN_DI =
            "SELECT h.id, h.ma_can_ho, h.loai_can_ho, "
            + "h.tang, h.dien_tich, "
            + "COALESCE(ch.ho_ten, '') AS ten_chu_ho, "
            + "h.so_dien_thoai, "
            + "(SELECT COUNT(*) FROM nhan_khau nk "
            + " WHERE nk.ho_id = h.id) AS so_thanh_vien, "
            + "h.ngay_chuyen_den "
            + "FROM ho_gia_dinh h "
            + "LEFT JOIN nhan_khau ch ON ch.ho_id = h.id "
            + " AND ch.quan_he = 'CHU_HO' "
            + "WHERE h.trang_thai = 'DA_CHUYEN_DI' "
            + "ORDER BY h.ma_can_ho";

    /** Khoản phải nộp lớn hơn 0 đ chưa nằm trong phiếu thu còn hiệu lực. */
    private static final String SQL_TONG_NO =
            "SELECT COALESCE(SUM(pn.so_tien), 0) FROM phai_nop pn "
            + "WHERE pn.ho_id = ? AND pn.so_tien > 0 AND NOT EXISTS ("
            + "SELECT 1 FROM phieu_thu_chi_tiet ct "
            + "WHERE ct.phai_nop_da_thu = pn.id)";

    private static final String SQL_KHOA_HO =
            "SELECT ma_can_ho, trang_thai FROM ho_gia_dinh "
            + "WHERE id = ? FOR UPDATE";

    private static final String SQL_DOI_NGAY_TRUOC_NGAY_SINH =
            "SELECT 1 FROM ho_gia_dinh h JOIN nhan_khau ch "
            + "ON ch.ho_id = h.id AND ch.quan_he = 'CHU_HO' "
            + "WHERE h.id = ? AND h.ngay_chuyen_den <> ? "
            + "AND ch.ngay_sinh > ? LIMIT 1";

    private static final String SQL_DOC_HO =
            "SELECT loai_can_ho, tang, dien_tich, so_dien_thoai, "
            + "ngay_chuyen_den FROM ho_gia_dinh WHERE id = ?";

    private static final String SQL_SUA_HO =
            "UPDATE ho_gia_dinh SET loai_can_ho = ?, tang = ?, "
            + "dien_tich = ?, so_dien_thoai = ?, ngay_chuyen_den = ? "
            + "WHERE id = ?";

    private static final String SQL_THANG_CHOT_GAN_NHAT =
            "SELECT MAX(dt.thang) FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "WHERE pn.ho_id = ?";

    private static final String SQL_KHOA_NK_DANG_O =
            "SELECT id, ho_ten FROM nhan_khau "
            + "WHERE ho_id = ? AND trang_thai = 'DANG_O' "
            + "ORDER BY id FOR UPDATE";

    private static final String SQL_NK_CHUYEN_DI =
            "UPDATE nhan_khau SET trang_thai = 'DA_CHUYEN_DI' "
            + "WHERE ho_id = ? AND trang_thai = 'DANG_O'";

    private static final String SQL_HO_CHUYEN_DI =
            "UPDATE ho_gia_dinh SET trang_thai = 'DA_CHUYEN_DI' WHERE id = ?";
    
    private static final String SQL_KHOA_XE_DANG_GUI =
            "SELECT bien_so FROM phuong_tien "
            + "WHERE ho_id = ? AND ngay_ngung IS NULL "
            + "ORDER BY bien_so FOR UPDATE";

    private static final String SQL_NGUNG_XE_THEO_HO =
            "UPDATE phuong_tien "
            + "SET ngay_ngung = GREATEST(ngay_bat_dau, ?) "
            + "WHERE ho_id = ? AND ngay_ngung IS NULL";


    /** Nội dung nhật ký tối đa (cột nhat_ky.noi_dung là VARCHAR(1000)). */
    private static final int NOI_DUNG_TOI_DA = 1000;

    private static final String SQL_CO_MA_HO =
            "SELECT 1 FROM ho_gia_dinh "
            + "WHERE UPPER(ma_can_ho) = UPPER(?) "
            + "AND trang_thai = 'DANG_O' LIMIT 1";

    private static final String SQL_CO_CCCD =
            "SELECT 1 FROM nhan_khau "
            + "WHERE so_cccd = ? "
            + "AND trang_thai = 'DANG_O' LIMIT 1";

    private static final String SQL_THEM_HO =
            "INSERT INTO ho_gia_dinh "
            + "(ma_can_ho, loai_can_ho, tang, dien_tich, "
            + "so_dien_thoai, ngay_chuyen_den) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_THEM_CHU_HO =
            "INSERT INTO nhan_khau "
            + "(ho_id, ho_ten, ngay_sinh, gioi_tinh, "
            + "so_cccd, quan_he, loai_cu_tru, noi_thuong_tru) "
            + "VALUES (?, ?, ?, ?, ?, 'CHU_HO', ?, ?)";

    private static final String SQL_THEM_DOT_TAM_TRU =
            "INSERT INTO tam_tru_tam_vang (nhan_khau_id, loai, tu_ngay, "
            + "den_ngay) VALUES (?, 'TAM_TRU', ?, ?)";

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;
    private final BienDongNhanKhauDao bienDongDao;

    /** Dùng CSDL theo {@code config/db.properties}. */
    public HoGiaDinhDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối tùy chỉnh (ví dụ CSDL kiểm thử).
     *
     * @param nguonKetNoi nơi lấy kết nối
     */
    public HoGiaDinhDaoJdbc(NguonKetNoi nguonKetNoi) {
        this(nguonKetNoi, new NhatKyDaoJdbc(nguonKetNoi));
    }

    /**
     * Cho phép thay DAO nhật ký khi kiểm thử lỗi ghi nhật ký.
     *
     * @param nguonKetNoi nơi lấy kết nối
     * @param nhatKyDao DAO ghi nhật ký
     */
    public HoGiaDinhDaoJdbc(NguonKetNoi nguonKetNoi,
            NhatKyDao nhatKyDao) {
        this(nguonKetNoi, nhatKyDao,
                new BienDongNhanKhauDaoJdbc(nguonKetNoi));
    }

    /**
     * Cho phép thay cả DAO nhật ký và DAO biến động khi kiểm thử rollback.
     *
     * @param nguonKetNoi nơi lấy kết nối
     * @param nhatKyDao DAO ghi nhật ký
     * @param bienDongDao DAO ghi lịch sử biến động nhân khẩu
     */
    public HoGiaDinhDaoJdbc(NguonKetNoi nguonKetNoi, NhatKyDao nhatKyDao,
            BienDongNhanKhauDao bienDongDao) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = nhatKyDao;
        this.bienDongDao = bienDongDao;
    }

    @Override
    public List<HoGiaDinh> layDanhSachDangO() {
        return layDanhSach(SQL_DS_DANG_O);
    }

    @Override
    public List<HoGiaDinh> layDanhSachDaChuyenDi() {
        return layDanhSach(SQL_DS_DA_CHUYEN_DI);
    }

    private List<HoGiaDinh> layDanhSach(String sql) {
        List<HoGiaDinh> danhSach = new ArrayList<>();
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps = ketNoi.prepareStatement(sql);
                ResultSet kq = ps.executeQuery()) {
            while (kq.next()) {
                danhSach.add(new HoGiaDinh(
                        kq.getInt("id"),
                        kq.getString("ma_can_ho"),
                        LoaiCanHo.valueOf(kq.getString("loai_can_ho")),
                        kq.getInt("tang"),
                        kq.getBigDecimal("dien_tich"),
                        kq.getString("ten_chu_ho"),
                        kq.getString("so_dien_thoai"),
                        kq.getInt("so_thanh_vien"),
                        kq.getDate("ngay_chuyen_den").toLocalDate()));
            }
            return danhSach;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public BigDecimal tongNoCuaHo(int hoId) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            return tongNo(ketNoi, hoId);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static BigDecimal tongNo(Connection ketNoi, int hoId)
            throws SQLException {
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_TONG_NO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                kq.next();
                return kq.getBigDecimal(1);
            }
        }
    }

    @Override
    public int chuyenDi(int hoId, NguoiDung nguoiDung) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                String maCanHo = khoaHoDangO(ketNoi, hoId);
                List<Integer> cacId = new ArrayList<>();
                List<String> cacTen = new ArrayList<>();
                try (PreparedStatement ps = ketNoi.prepareStatement(
                        SQL_KHOA_NK_DANG_O)) {
                    ps.setInt(1, hoId);
                    try (ResultSet kq = ps.executeQuery()) {
                        while (kq.next()) {
                            cacId.add(kq.getInt("id"));
                            cacTen.add(kq.getString("ho_ten"));
                        }
                    }
                }
                try (PreparedStatement ps = ketNoi.prepareStatement(
                        SQL_NK_CHUYEN_DI)) {
                    ps.setInt(1, hoId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = ketNoi.prepareStatement(
                        SQL_HO_CHUYEN_DI)) {
                    ps.setInt(1, hoId);
                    ps.executeUpdate();
                }
                List<String> cacBienSo = new ArrayList<>();
                try (PreparedStatement ps = ketNoi.prepareStatement(
                        SQL_KHOA_XE_DANG_GUI)) {
                    ps.setInt(1, hoId);
                    try (ResultSet kq = ps.executeQuery()) {
                        while (kq.next()) {
                            cacBienSo.add(kq.getString("bien_so"));
                        }
                    }
                }
                LocalDate homNay = LocalDate.now();
                if (!cacBienSo.isEmpty()) {
                    try (PreparedStatement ps = ketNoi.prepareStatement(
                            SQL_NGUNG_XE_THEO_HO)) {
                        ps.setDate(1, Date.valueOf(homNay));
                        ps.setInt(2, hoId);
                        ps.executeUpdate();
                    }
                }
                for (int id : cacId) {
                    bienDongDao.ghi(ketNoi, hoId, id, LoaiBienDong.CHUYEN_DI,
                            homNay, "Cả hộ chuyển đi", nguoiDung.id());
                }
                nhatKyDao.ghi(ketNoi, nguoiDung, ThaoTac.HO_CHUYEN_DI,
                        "Hộ " + maCanHo, noiDungChuyenDi(cacTen,
                                tongNo(ketNoi, hoId), cacBienSo));
                ketNoi.commit();
                return cacId.size();
            } catch (SQLException | RuntimeException loi) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiHoanTac) {
                    loi.addSuppressed(loiHoanTac);
                }
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
    
    @Override
    public boolean suaHo(YeuCauSuaHo yeuCau, NguoiDung nguoiDung) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                String maCanHo = khoaHoDangO(ketNoi, yeuCau.hoId());
                YeuCauSuaHo cu = docHo(ketNoi, yeuCau.hoId());
                String thayDoi = noiDungSua(cu, yeuCau);
                if (thayDoi.isEmpty()) {
                    ketNoi.rollback();
                    return false;
                }
                try (PreparedStatement ps =
                        ketNoi.prepareStatement(SQL_SUA_HO)) {
                    ps.setString(1, yeuCau.loaiCanHo().name());
                    ps.setInt(2, yeuCau.tang());
                    ps.setBigDecimal(3, yeuCau.dienTich());
                    ps.setString(4, yeuCau.soDienThoai());
                    ps.setDate(5, Date.valueOf(yeuCau.ngayChuyenDen()));
                    ps.setInt(6, yeuCau.hoId());
                    ps.executeUpdate();
                }
                if (!cu.ngayChuyenDen().equals(yeuCau.ngayChuyenDen())) {
                    bienDongDao.suaNgayChuyenDen(ketNoi, yeuCau.hoId(),
                            cu.ngayChuyenDen(), yeuCau.ngayChuyenDen());
                }
                nhatKyDao.ghi(ketNoi, nguoiDung, ThaoTac.SUA_HO,
                        "Hộ " + maCanHo, thayDoi);
                ketNoi.commit();
                return true;
            } catch (SQLException | RuntimeException loi) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiHoanTac) {
                    loi.addSuppressed(loiHoanTac);
                }
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public boolean doiNgayDenTruocNgaySinhChuHo(int hoId,
            LocalDate ngayMoi) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps = ketNoi.prepareStatement(
                        SQL_DOI_NGAY_TRUOC_NGAY_SINH)) {
            ps.setInt(1, hoId);
            ps.setDate(2, Date.valueOf(ngayMoi));
            ps.setDate(3, Date.valueOf(ngayMoi));
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    /** Thông tin đang lưu của hộ, đọc sau khi đã khóa dòng. */
    private static YeuCauSuaHo docHo(Connection ketNoi, int hoId)
            throws SQLException {
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_DOC_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                kq.next();
                return new YeuCauSuaHo(hoId,
                        LoaiCanHo.valueOf(kq.getString("loai_can_ho")),
                        kq.getInt("tang"), kq.getBigDecimal("dien_tich"),
                        kq.getString("so_dien_thoai"),
                        kq.getDate("ngay_chuyen_den").toLocalDate());
            }
        }
    }

    /**
     * Vd "Diện tích: 75,50 m² → 80,50 m²; Số điện thoại: (trống) →
     * 0912345678"; chuỗi rỗng khi không có trường nào đổi.
     */
    static String noiDungSua(YeuCauSuaHo cu, YeuCauSuaHo moi) {
        List<String> thayDoi = new ArrayList<>();
        themThayDoi(thayDoi, "Loại căn hộ", cu.loaiCanHo().getNhan(),
                moi.loaiCanHo().getNhan());
        themThayDoi(thayDoi, "Tầng", String.valueOf(cu.tang()),
                String.valueOf(moi.tang()));
        themThayDoi(thayDoi, "Diện tích", DienTich.dinhDang(cu.dienTich()),
                DienTich.dinhDang(moi.dienTich()));
        themThayDoi(thayDoi, "Số điện thoại", cu.soDienThoai(),
                moi.soDienThoai());
        themThayDoi(thayDoi, "Ngày chuyển đến",
                Ngay.dinhDang(cu.ngayChuyenDen()),
                Ngay.dinhDang(moi.ngayChuyenDen()));
        return String.join("; ", thayDoi);
    }

    private static void themThayDoi(List<String> thayDoi, String truong,
            String cu, String moi) {
        if (!Objects.equals(cu, moi)) {
            thayDoi.add(truong + ": " + (cu == null ? "(trống)" : cu)
                    + " → " + (moi == null ? "(trống)" : moi));
        }
    }

    @Override
    public Optional<YearMonth> thangChotGanNhat(int hoId) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps =
                        ketNoi.prepareStatement(SQL_THANG_CHOT_GAN_NHAT)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                kq.next();
                return Optional.ofNullable(kq.getDate(1))
                        .map(ngay -> YearMonth.from(ngay.toLocalDate()));
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static String khoaHoDangO(Connection ketNoi, int hoId)
            throws SQLException {
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_KHOA_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy hộ gia đình.");
                }
                if (!"DANG_O".equals(kq.getString("trang_thai"))) {
                    throw new IllegalArgumentException("Hộ "
                            + kq.getString("ma_can_ho")
                            + " đã chuyển đi trước đó.");
                }
                return kq.getString("ma_can_ho");
            }
        }
    }

    /**
     * Vd "Hộ chuyển đi cùng 2 nhân khẩu: Nguyễn Văn A, Trần Thị B; còn nợ
     * 1.250.000 đ, khoản nợ giữ nguyên".
     */
    static String noiDungChuyenDi(List<String> cacTen, BigDecimal no) {
        return noiDungChuyenDi(cacTen, no, List.of());
    }

    /**
     * Nội dung nhật ký chuyển đi, gồm cả biển số xe bị ngừng gửi (nếu có).
     */
    static String noiDungChuyenDi(List<String> cacTen, BigDecimal no,
            List<String> cacBienSo) {
        String nd = "Hộ chuyển đi cùng " + cacTen.size() + " nhân khẩu"
                + (cacTen.isEmpty() ? "" : ": " + String.join(", ", cacTen));
        if (cacBienSo != null && !cacBienSo.isEmpty()) {
            nd += "; ngừng gửi " + cacBienSo.size() + " phương tiện: "
                    + String.join(", ", cacBienSo);
        }
        if (no != null && no.signum() > 0) {
            nd += String.format(Locale.forLanguageTag("vi-VN"),
                    "; còn nợ %,.0f đ, khoản nợ giữ nguyên", no);
        }
        return nd.length() <= NOI_DUNG_TOI_DA ? nd
                : nd.substring(0, NOI_DUNG_TOI_DA - 1) + "…";
    }

    @Override
    public boolean tonTaiMaCanHoDangO(String maCanHo) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps = ketNoi.prepareStatement(SQL_CO_MA_HO)) {
            ps.setString(1, maCanHo);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public boolean tonTaiCccdDangO(String soCccd) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps = ketNoi.prepareStatement(SQL_CO_CCCD)) {
            ps.setString(1, soCccd);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public int themHoGiaDinh(YeuCauThemHo yeuCau, NguoiDung nguoiDung) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                int hoId = chenHo(ketNoi, yeuCau);
                int chuHoId = chenChuHo(ketNoi, hoId, yeuCau);
                bienDongDao.ghi(ketNoi, hoId, chuHoId,
                        LoaiBienDong.CHUYEN_DEN, yeuCau.ngayChuyenDen(),
                        "Chủ hộ chuyển đến", nguoiDung.id());
                if (yeuCau.loaiCuTruChuHo() == LoaiCuTru.TAM_TRU) {
                    chenDotTamTru(ketNoi, chuHoId, yeuCau);
                    String ghiChu = "Từ " + Ngay.dinhDang(yeuCau.tamTruTu())
                            + " đến " + Ngay.dinhDang(yeuCau.tamTruDen());
                    bienDongDao.ghi(ketNoi, hoId, chuHoId,
                            LoaiBienDong.TAM_TRU, yeuCau.tamTruTu(),
                            ghiChu, nguoiDung.id());
                }
                nhatKyDao.ghi(ketNoi, nguoiDung, ThaoTac.THEM_HO,
                        "Hộ " + yeuCau.maCanHo(), noiDungNhatKy(yeuCau));
                ketNoi.commit();
                return hoId;
            } catch (SQLException | RuntimeException e) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiRollback) {
                    e.addSuppressed(loiRollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private int chenHo(Connection ketNoi, YeuCauThemHo yc)
            throws SQLException {
        int co = Statement.RETURN_GENERATED_KEYS;
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_THEM_HO, co)) {
            ps.setString(1, yc.maCanHo());
            ps.setString(2, yc.loaiCanHo().name());
            ps.setInt(3, yc.tang());
            ps.setBigDecimal(4, yc.dienTich());
            ps.setString(5, yc.soDienThoai());
            ps.setDate(6, Date.valueOf(yc.ngayChuyenDen()));
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                khoa.next();
                return khoa.getInt(1);
            }
        }
    }

    private int chenChuHo(Connection ketNoi, int hoId, YeuCauThemHo yc)
            throws SQLException {
        int co = Statement.RETURN_GENERATED_KEYS;
        try (PreparedStatement ps =
                ketNoi.prepareStatement(SQL_THEM_CHU_HO, co)) {
            ps.setInt(1, hoId);
            ps.setString(2, yc.tenChuHo());
            ps.setDate(3, Date.valueOf(yc.ngaySinhChuHo()));
            ps.setString(4, yc.gioiTinhChuHo());
            ps.setString(5, yc.cccdChuHo());
            ps.setString(6, yc.loaiCuTruChuHo().name());
            ps.setString(7, yc.noiThuongTruChuHo());
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                if (!khoa.next()) {
                    throw LoiCsdl.chuaLuu();
                }
                return khoa.getInt(1);
            }
        }
    }

    /** Đợt tạm trú đầu của chủ hộ tạm trú (giả định 10). */
    private void chenDotTamTru(Connection ketNoi, int chuHoId,
            YeuCauThemHo yc) throws SQLException {
        try (PreparedStatement ps =
                ketNoi.prepareStatement(SQL_THEM_DOT_TAM_TRU)) {
            ps.setInt(1, chuHoId);
            ps.setDate(2, Date.valueOf(yc.tamTruTu()));
            ps.setDate(3, Date.valueOf(yc.tamTruDen()));
            ps.executeUpdate();
        }
    }

    /**
     * Vd "Thêm hộ gia đình và chủ hộ Nguyễn Văn A, tạm trú từ 01/11/2026
     * đến 30/04/2027" (phần tạm trú chỉ có khi chủ hộ tạm trú).
     */
    private static String noiDungNhatKy(YeuCauThemHo yc) {
        String noiDung = "Thêm hộ gia đình và chủ hộ " + yc.tenChuHo();
        if (yc.loaiCuTruChuHo() == LoaiCuTru.TAM_TRU) {
            noiDung += ", tạm trú từ " + Ngay.dinhDang(yc.tamTruTu())
                    + " đến " + Ngay.dinhDang(yc.tamTruDen());
        }
        return noiDung;
    }
}