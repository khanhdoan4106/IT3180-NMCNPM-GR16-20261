package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CuDan;
import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.LyLichBoSung;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.util.Ngay;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bản JDBC của {@link NhanKhauDao}. */
public class NhanKhauDaoJdbc implements NhanKhauDao {

    private static final String SQL_LAY_TAT_CA =
            "SELECT nk.id, nk.ho_id, nk.ho_ten, nk.ngay_sinh, nk.gioi_tinh, "
            + "nk.so_cccd, nk.quan_he, nk.loai_cu_tru, nk.noi_thuong_tru, "
            + "h.ma_can_ho, nk.trang_thai = 'DANG_O' AS dang_o, "
            + "h.trang_thai = 'DANG_O' AND EXISTS (SELECT 1 "
            + "FROM tam_tru_tam_vang t WHERE t.nhan_khau_id = nk.id "
            + "AND t.loai = 'TAM_VANG' AND t.tu_ngay <= ? "
            + "AND t.den_ngay >= ?) AS tam_vang, "
            + "h.trang_thai = 'DANG_O' AND EXISTS (SELECT 1 "
            + "FROM tam_tru_tam_vang t WHERE t.nhan_khau_id = nk.id "
            + "AND t.loai = 'TAM_TRU' AND t.tu_ngay <= ? "
            + "AND t.den_ngay >= ?) AS tam_tru, "
            + "(SELECT MAX(t.den_ngay) FROM tam_tru_tam_vang t "
            + "WHERE t.nhan_khau_id = nk.id AND t.loai = 'TAM_TRU' "
            + "AND t.den_ngay < ?) AS het_han, "
            + "(SELECT MIN(t.tu_ngay) FROM tam_tru_tam_vang t "
            + "WHERE t.nhan_khau_id = nk.id AND t.loai = 'TAM_TRU' "
            + "AND t.tu_ngay > ?) AS sap_toi FROM nhan_khau nk "
            + "JOIN ho_gia_dinh h ON h.id = nk.ho_id "
            + "ORDER BY h.ma_can_ho, h.id, dang_o DESC, "
            + "nk.quan_he = 'CHU_HO' DESC, nk.ngay_sinh, nk.id";

    private static final String SQL_LAY_THEO_HO =
            "SELECT id, ho_id, ho_ten, ngay_sinh, gioi_tinh, so_cccd, "
            + "quan_he, loai_cu_tru, noi_thuong_tru FROM nhan_khau "
            + "WHERE ho_id = ? AND trang_thai = 'DANG_O' "
            + "ORDER BY ngay_sinh ASC";

    private static final String SQL_DA_CHUYEN_DI_THEO_HO =
            "SELECT id, ho_id, ho_ten, ngay_sinh, gioi_tinh, so_cccd, "
            + "quan_he, loai_cu_tru, noi_thuong_tru FROM nhan_khau "
            + "WHERE ho_id = ? AND trang_thai = 'DA_CHUYEN_DI' "
            + "ORDER BY ngay_sinh ASC";

    private static final String SQL_HO_CUA_NK =
            "SELECT ho_id FROM nhan_khau WHERE id = ?";

    private static final String SQL_NK_CHUYEN_DI =
            "UPDATE nhan_khau SET trang_thai = 'DA_CHUYEN_DI' WHERE id = ?";

    private static final String SQL_CO_CCCD =
            "SELECT 1 FROM nhan_khau "
            + "WHERE so_cccd = ? AND trang_thai = 'DANG_O' LIMIT 1";

    private static final String SQL_THEM =
            "INSERT INTO nhan_khau (ho_id, ho_ten, ngay_sinh, gioi_tinh, "
            + "quan_he, so_cccd, dan_toc, ton_giao, nghe_nghiep, "
            + "loai_cu_tru, noi_thuong_tru, bi_danh, noi_sinh, que_quan, "
            + "noi_lam_viec, ngay_cap_cccd, noi_cap_cccd, ghi_chu) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_SUA =
            "UPDATE nhan_khau SET ho_ten = ?, ngay_sinh = ?, gioi_tinh = ?, "
            + "quan_he = ?, so_cccd = ?, dan_toc = ?, ton_giao = ?, "
            + "nghe_nghiep = ?, loai_cu_tru = ?, noi_thuong_tru = ?, "
            + "bi_danh = ?, noi_sinh = ?, que_quan = ?, noi_lam_viec = ?, "
            + "ngay_cap_cccd = ?, noi_cap_cccd = ?, ghi_chu = ? "
            + "WHERE id = ?";

    private static final String SQL_THONG_TIN =
            "SELECT ho_id, ho_ten, ngay_sinh, gioi_tinh, quan_he, so_cccd, "
            + "dan_toc, ton_giao, nghe_nghiep, loai_cu_tru, noi_thuong_tru, "
            + "bi_danh, noi_sinh, que_quan, noi_lam_viec, ngay_cap_cccd, "
            + "noi_cap_cccd, ghi_chu, trang_thai FROM nhan_khau "
            + "WHERE id = ?";

    private static final String SQL_CCCD_NGUOI_KHAC =
            "SELECT 1 FROM nhan_khau WHERE so_cccd = ? "
            + "AND trang_thai = 'DANG_O' AND id <> ? LIMIT 1";

    private static final String SQL_THEM_DOT_TAM_TRU =
            "INSERT INTO tam_tru_tam_vang (nhan_khau_id, loai, tu_ngay, "
            + "den_ngay) VALUES (?, 'TAM_TRU', ?, ?)";

    private static final String SQL_KHOA_HO =
            "SELECT ma_can_ho, trang_thai FROM ho_gia_dinh "
            + "WHERE id = ? FOR UPDATE";

    private static final String SQL_KHOA_NK_TRONG_HO =
            "SELECT id, ho_ten, quan_he, trang_thai FROM nhan_khau "
            + "WHERE ho_id = ? FOR UPDATE";

    private static final String SQL_CHU_HO_CU_O_LAI =
            "UPDATE nhan_khau SET quan_he = ? WHERE id = ?";

    private static final String SQL_CHU_HO_CU_ROI_HO =
            "UPDATE nhan_khau SET quan_he = 'KHAC' WHERE id = ?";

    private static final String SQL_DAT_CHU_HO_MOI =
            "UPDATE nhan_khau SET quan_he = 'CHU_HO' WHERE id = ?";

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;
    private final BienDongNhanKhauDao bienDongDao;

    /** Khởi tạo DAO với nguồn CSDL mặc định. */
    public NhanKhauDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /** Khởi tạo DAO với nguồn kết nối tùy chỉnh (ví dụ: DB test). */
    public NhanKhauDaoJdbc(NguonKetNoi nguonKetNoi) {
        this(nguonKetNoi, new NhatKyDaoJdbc(nguonKetNoi));
    }

    /** Cho phép thay DAO nhật ký để kiểm thử tình huống ghi nhật ký lỗi. */
    public NhanKhauDaoJdbc(NguonKetNoi nguonKetNoi, NhatKyDao nhatKyDao) {
        this(nguonKetNoi, nhatKyDao,
                new BienDongNhanKhauDaoJdbc(nguonKetNoi));
    }

    /** Cho phép thay cả DAO nhật ký và DAO biến động khi kiểm thử rollback. */
    public NhanKhauDaoJdbc(NguonKetNoi nguonKetNoi, NhatKyDao nhatKyDao,
            BienDongNhanKhauDao bienDongDao) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = nhatKyDao;
        this.bienDongDao = bienDongDao;
    }

    @Override
    public List<CuDan> layTatCa(LocalDate homNay) {
        List<CuDan> ketQua = new ArrayList<>();
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps =
                        kn.prepareStatement(SQL_LAY_TAT_CA)) {
            for (int i = 1; i <= ps.getParameterMetaData()
                    .getParameterCount(); i++) {
                ps.setObject(i, homNay);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(new CuDan(docDong(rs),
                            rs.getString("ma_can_ho"),
                            rs.getBoolean("dang_o"),
                            rs.getBoolean("tam_vang"),
                            rs.getBoolean("tam_tru"),
                            rs.getObject("het_han", LocalDate.class),
                            rs.getObject("sap_toi", LocalDate.class)));
                }
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static NhanKhau docDong(ResultSet kq) throws SQLException {
        return new NhanKhau(kq.getInt("id"), kq.getInt("ho_id"),
                kq.getString("ho_ten"),
                kq.getDate("ngay_sinh").toLocalDate(),
                kq.getString("gioi_tinh"), kq.getString("so_cccd"),
                kq.getString("quan_he"),
                LoaiCuTru.valueOf(kq.getString("loai_cu_tru")),
                kq.getString("noi_thuong_tru"));
    }

    @Override
    public List<NhanKhau> layDanhSachTheoHo(int hoId) {
        return layTheoHo(SQL_LAY_THEO_HO, hoId);
    }

    @Override
    public List<NhanKhau> layDanhSachDaChuyenDiTheoHo(int hoId) {
        return layTheoHo(SQL_DA_CHUYEN_DI_THEO_HO, hoId);
    }

    private List<NhanKhau> layTheoHo(String sql, int hoId) {
        List<NhanKhau> danhSach = new ArrayList<>();
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps = ketNoi.prepareStatement(sql)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                while (kq.next()) {
                    danhSach.add(docDong(kq));
                }
            }
            return danhSach;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public boolean tonTaiCccdDangO(String soCccd) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps = ketNoi.prepareStatement(
                        SQL_CO_CCCD)) {
            ps.setString(1, soCccd);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    /** Người tạm trú và đợt đầu tiên lưu trong một giao dịch (giả định 9). */
    @Override
    public int themNhanKhau(YeuCauThemNhanKhau yc, NguoiDung nguoiDung) {
        int daLuu = 0;
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                String maCanHo = khoaHoNhanNguoi(ketNoi, yc.hoId());
                int id = chenNhanKhau(ketNoi, yc);
                bienDongDao.ghi(ketNoi, yc.hoId(), id, LoaiBienDong.CHUYEN_DEN,
                        LocalDate.now(), "Thêm nhân khẩu vào hộ",
                        nguoiDung.id());
                if (yc.loaiCuTru() == LoaiCuTru.TAM_TRU) {
                    chenDotTamTru(ketNoi, id, yc);
                    String ghiChu = "Từ " + Ngay.dinhDang(yc.tamTruTu())
                            + " đến " + Ngay.dinhDang(yc.tamTruDen());
                    bienDongDao.ghi(ketNoi, yc.hoId(), id,
                            LoaiBienDong.TAM_TRU, yc.tamTruTu(),
                            ghiChu, nguoiDung.id());
                }
                nhatKyDao.ghi(ketNoi, nguoiDung, ThaoTac.THEM_NHAN_KHAU,
                        "Nhân khẩu " + yc.hoTen() + " (hộ " + maCanHo + ")",
                        noiDungNhatKy(yc, maCanHo));
                luuNhanKhau(ketNoi);
                daLuu = id;
            } catch (SQLException | RuntimeException loi) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiRollback) {
                    loi.addSuppressed(loiRollback);
                }
                throw loi;
            }
        } catch (SQLException e) {
            // Đã commit mà lỗi lúc đóng kết nối thì người vẫn lưu xong.
            if (daLuu == 0) {
                throw doiLoi(e, yc);
            }
        }
        return daLuu;
    }

    /**
     * Từ lúc gửi commit, lỗi thì chưa biết máy chủ đã lưu hay chưa. Người
     * chưa có số CCCD không có ràng buộc nào chặn trùng, nên phải nhắc kiểm
     * tra danh sách trước khi lưu lại.
     */
    private static void luuNhanKhau(Connection ketNoi) {
        try {
            ketNoi.commit();
        } catch (SQLException e) {
            throw new LoiCsdl(LoaiLoiCsdl.CHUA_RO_NHAN_KHAU, e);
        }
    }

    /**
     * Khóa hộ trước khi thêm người: máy khác vừa cho hộ chuyển đi thì
     * không thêm người vào hộ đó nữa.
     */
    private static String khoaHoNhanNguoi(Connection kn, int hoId)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy hộ gia đình.");
                }
                String maCanHo = kq.getString("ma_can_ho");
                if (!"DANG_O".equals(kq.getString("trang_thai"))) {
                    throw new IllegalArgumentException("Hộ " + maCanHo
                            + " đã chuyển đi nên không thể thêm nhân khẩu. "
                            + "Vui lòng bấm “Tải lại”.");
                }
                return maCanHo;
            }
        }
    }

    /**
     * Hai máy cùng lưu một số CCCD thì ràng buộc của CSDL chặn máy sau; đổi
     * thành câu báo cho người dùng.
     */
    private static RuntimeException doiLoi(SQLException loi,
            YeuCauThemNhanKhau yc) {
        String chu = String.valueOf(loi.getMessage());
        if (chu.contains("uq_nk_cccd_dang_o")) {
            return new IllegalArgumentException(
                    String.format(LOI_TRUNG_CCCD, yc.soCccd()), loi);
        }
        if (chu.contains("chk_nk_cap_cccd")) {
            return new IllegalArgumentException("Chưa có số CCCD thì để "
                    + "trống ngày cấp và nơi cấp CCCD.", loi);
        }
        return LoiCsdl.tu(loi);
    }

    @Override
    public boolean cccdCuaNguoiKhac(String soCccd, int nhanKhauId) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps =
                        ketNoi.prepareStatement(SQL_CCCD_NGUOI_KHAC)) {
            ps.setString(1, soCccd);
            ps.setInt(2, nhanKhauId);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<YeuCauThemNhanKhau> layThongTin(int nhanKhauId) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement ps =
                        ketNoi.prepareStatement(SQL_THONG_TIN)) {
            ps.setInt(1, nhanKhauId);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next() ? Optional.of(docThongTin(kq))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static YeuCauThemNhanKhau docThongTin(ResultSet kq)
            throws SQLException {
        Date ngayCap = kq.getDate("ngay_cap_cccd");
        return new YeuCauThemNhanKhau(kq.getInt("ho_id"),
                kq.getString("ho_ten"),
                kq.getDate("ngay_sinh").toLocalDate(),
                kq.getString("gioi_tinh"), kq.getString("quan_he"),
                kq.getString("so_cccd"), kq.getString("dan_toc"),
                kq.getString("ton_giao"), kq.getString("nghe_nghiep"),
                LoaiCuTru.valueOf(kq.getString("loai_cu_tru")),
                kq.getString("noi_thuong_tru"), null, null,
                new LyLichBoSung(kq.getString("bi_danh"),
                        kq.getString("noi_sinh"), kq.getString("que_quan"),
                        kq.getString("noi_lam_viec"),
                        ngayCap == null ? null : ngayCap.toLocalDate(),
                        kq.getString("noi_cap_cccd"),
                        kq.getString("ghi_chu")));
    }

    @Override
    public boolean suaNhanKhau(int nhanKhauId, YeuCauThemNhanKhau yc,
            NguoiDung nguoiDung) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                // Khóa hộ rồi nhân khẩu, cùng thứ tự với đổi chủ hộ.
                int hoId = docHoId(kn, nhanKhauId);
                String maCanHo = khoaVaKiemTraHoDangO(kn, hoId);
                YeuCauThemNhanKhau cu = khoaNhanKhauDangO(kn, nhanKhauId);
                boolean laChuHo = "CHU_HO".equals(cu.quanHe());
                if (laChuHo != "CHU_HO".equals(yc.quanHe())) {
                    throw new IllegalArgumentException(LOI_SUA_CHU_HO);
                }
                String thayDoi = noiDungSua(cu, yc);
                if (thayDoi.isEmpty()) {
                    kn.rollback();
                    return false;
                }
                try (PreparedStatement ps = kn.prepareStatement(SQL_SUA)) {
                    datThongTin(ps, 1, yc);
                    ps.setInt(18, nhanKhauId);
                    ps.executeUpdate();
                }
                nhatKyDao.ghi(kn, nguoiDung, ThaoTac.SUA_NHAN_KHAU,
                        "Nhân khẩu " + cu.hoTen() + " (hộ " + maCanHo + ")",
                        thayDoi);
                kn.commit();
                return true;
            } catch (SQLException | RuntimeException loi) {
                try {
                    kn.rollback();
                } catch (SQLException loiHoanTac) {
                    loi.addSuppressed(loiHoanTac);
                }
                throw loi;
            }
        } catch (SQLException e) {
            throw doiLoi(e, yc);
        }
    }

    private static YeuCauThemNhanKhau khoaNhanKhauDangO(Connection kn,
            int nhanKhauId) throws SQLException {
        try (PreparedStatement ps =
                kn.prepareStatement(SQL_THONG_TIN + " FOR UPDATE")) {
            ps.setInt(1, nhanKhauId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()
                        || !"DANG_O".equals(kq.getString("trang_thai"))) {
                    throw new IllegalArgumentException(
                            "Nhân khẩu này đã chuyển đi nên không thể sửa.");
                }
                return docThongTin(kq);
            }
        }
    }

    /** Vd "Họ tên: Nguyễn Văn A → Nguyễn Văn An; Số CCCD: (trống) → …". */
    static String noiDungSua(YeuCauThemNhanKhau cu, YeuCauThemNhanKhau moi) {
        LyLichBoSung lc = cu.lyLich();
        LyLichBoSung lm = moi.lyLich();
        return new NoiDungThayDoi()
                .them("Họ và tên", cu.hoTen(), moi.hoTen())
                .them("Ngày sinh", Ngay.dinhDang(cu.ngaySinh()),
                        Ngay.dinhDang(moi.ngaySinh()))
                .them("Giới tính", gioiTinh(cu), gioiTinh(moi))
                .them("Quan hệ", QuanHe.tuMa(cu.quanHe()).getNhan(),
                        QuanHe.tuMa(moi.quanHe()).getNhan())
                .them("Số CCCD", cu.soCccd(), moi.soCccd())
                .them("Ngày cấp CCCD", ngayCap(lc), ngayCap(lm))
                .them("Nơi cấp CCCD", lc.noiCapCccd(), lm.noiCapCccd())
                .them("Nghề nghiệp", cu.ngheNghiep(), moi.ngheNghiep())
                .them("Nơi làm việc", lc.noiLamViec(), lm.noiLamViec())
                .them("Bí danh", lc.biDanh(), lm.biDanh())
                .them("Nơi sinh", lc.noiSinh(), lm.noiSinh())
                .them("Quê quán", lc.queQuan(), lm.queQuan())
                .them("Dân tộc", cu.danToc(), moi.danToc())
                .them("Tôn giáo", cu.tonGiao(), moi.tonGiao())
                .them("Loại cư trú", cu.loaiCuTru().getNhan(),
                        moi.loaiCuTru().getNhan())
                .them("Nơi thường trú", cu.noiThuongTru(),
                        moi.noiThuongTru())
                .them("Ghi chú", lc.ghiChu(), lm.ghiChu())
                .noiDung();
    }

    private static String gioiTinh(YeuCauThemNhanKhau yc) {
        return "NAM".equals(yc.gioiTinh()) ? "Nam" : "Nữ";
    }

    private static String ngayCap(LyLichBoSung lyLich) {
        return lyLich.ngayCapCccd() == null ? null
                : Ngay.dinhDang(lyLich.ngayCapCccd());
    }

    /** Đặt 17 tham số từ họ tên đến ghi chú, dùng cho thêm và sửa. */
    private static void datThongTin(PreparedStatement ps, int dau,
            YeuCauThemNhanKhau yc) throws SQLException {
        LyLichBoSung lyLich = yc.lyLich();
        int i = dau;
        ps.setString(i++, yc.hoTen());
        ps.setDate(i++, Date.valueOf(yc.ngaySinh()));
        ps.setString(i++, yc.gioiTinh());
        ps.setString(i++, yc.quanHe());
        ps.setString(i++, yc.soCccd());
        ps.setString(i++, yc.danToc());
        ps.setString(i++, yc.tonGiao());
        ps.setString(i++, yc.ngheNghiep());
        ps.setString(i++, yc.loaiCuTru().name());
        ps.setString(i++, yc.noiThuongTru());
        ps.setString(i++, lyLich.biDanh());
        ps.setString(i++, lyLich.noiSinh());
        ps.setString(i++, lyLich.queQuan());
        ps.setString(i++, lyLich.noiLamViec());
        ps.setDate(i++, lyLich.ngayCapCccd() == null ? null
                : Date.valueOf(lyLich.ngayCapCccd()));
        ps.setString(i++, lyLich.noiCapCccd());
        ps.setString(i, lyLich.ghiChu());
    }

    private static int docHoId(Connection kn, int nhanKhauId)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_HO_CUA_NK)) {
            ps.setInt(1, nhanKhauId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy nhân khẩu.");
                }
                return kq.getInt(1);
            }
        }
    }

    private static int chenNhanKhau(Connection ketNoi, YeuCauThemNhanKhau yc)
            throws SQLException {
        int co = Statement.RETURN_GENERATED_KEYS;
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_THEM, co)) {
            ps.setInt(1, yc.hoId());
            datThongTin(ps, 2, yc);
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                if (!khoa.next()) {
                    throw LoiCsdl.chuaLuu();
                }
                return khoa.getInt(1);
            }
        }
    }

    private static void chenDotTamTru(Connection ketNoi, int nhanKhauId,
            YeuCauThemNhanKhau yc) throws SQLException {
        try (PreparedStatement ps =
                ketNoi.prepareStatement(SQL_THEM_DOT_TAM_TRU)) {
            ps.setInt(1, nhanKhauId);
            ps.setDate(2, Date.valueOf(yc.tamTruTu()));
            ps.setDate(3, Date.valueOf(yc.tamTruDen()));
            ps.executeUpdate();
        }
    }

    /** Vd "Thêm Nguyễn Văn B (Con) vào hộ A-101, tạm trú từ 01/11/2026…". */
    private static String noiDungNhatKy(YeuCauThemNhanKhau yc,
            String maCanHo) {
        String noiDung = "Thêm " + yc.hoTen() + " ("
                + QuanHe.tuMa(yc.quanHe()).getNhan() + ") vào hộ " + maCanHo;
        if (yc.loaiCuTru() == LoaiCuTru.TAM_TRU) {
            noiDung += ", tạm trú từ " + Ngay.dinhDang(yc.tamTruTu())
                    + " đến " + Ngay.dinhDang(yc.tamTruDen());
        }
        return noiDung;
    }

    @Override
    public void doiChuHo(YeuCauDoiChuHo yc, NguoiDung nguoiDung) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                String maCanHo = khoaVaKiemTraHoDangO(kn, yc.hoId());
                int chuHoCuId = -1;
                String tenChuHoCu = null;
                String tenChuHoMoi = null;
                int soThanhVienKhacDangO = 0;

                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_KHOA_NK_TRONG_HO)) {
                    ps.setInt(1, yc.hoId());
                    try (ResultSet kq = ps.executeQuery()) {
                        while (kq.next()) {
                            boolean dangO = "DANG_O"
                                    .equals(kq.getString("trang_thai"));
                            if (!dangO) {
                                continue;
                            }
                            int id = kq.getInt("id");
                            String ten = kq.getString("ho_ten");
                            String qh = kq.getString("quan_he");
                            if ("CHU_HO".equals(qh)) {
                                chuHoCuId = id;
                                tenChuHoCu = ten;
                            } else {
                                soThanhVienKhacDangO++;
                                if (id == yc.chuHoMoiId()) {
                                    tenChuHoMoi = ten;
                                }
                            }
                        }
                    }
                }

                if (soThanhVienKhacDangO == 0) {
                    throw new IllegalArgumentException(
                            LOI_KHONG_CON_THANH_VIEN);
                }
                if (chuHoCuId < 0) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy chủ hộ hiện tại.");
                }
                if (tenChuHoMoi == null) {
                    throw new IllegalArgumentException(
                            "Thành viên được chọn không còn ở trong hộ.");
                }

                capNhatChuHoCu(kn, chuHoCuId, yc);
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_DAT_CHU_HO_MOI)) {
                    ps.setInt(1, yc.chuHoMoiId());
                    ps.executeUpdate();
                }

                LocalDate homNay = LocalDate.now();
                bienDongDao.ghi(kn, yc.hoId(), yc.chuHoMoiId(),
                        LoaiBienDong.DOI_CHU_HO, homNay,
                        "Chủ hộ mới thay cho " + tenChuHoCu, nguoiDung.id());
                if (yc.chuHoCuRoiHo()) {
                    // Chủ hộ cũ rời hộ: dùng đúng phần chuyển đi của nhân
                    // khẩu (AC-073), trong cùng giao dịch đổi chủ hộ.
                    danhDauChuyenDi(kn, yc.hoId(), maCanHo, chuHoCuId,
                            tenChuHoCu, "Chủ hộ cũ rời hộ khi đổi chủ hộ",
                            "Rời hộ khi đổi chủ hộ, chủ hộ mới "
                            + tenChuHoMoi, nguoiDung);
                }

                String noiDung = "Đổi chủ hộ từ " + tenChuHoCu + " sang "
                        + tenChuHoMoi + (yc.chuHoCuRoiHo()
                        ? " (chủ hộ cũ rời hộ)"
                        : " (chủ hộ cũ thành "
                        + yc.quanHeMoiChuHoCu().getNhan() + ")");
                nhatKyDao.ghi(kn, nguoiDung, ThaoTac.DOI_CHU_HO,
                        "Hộ " + maCanHo, noiDung);

                kn.commit();
            } catch (SQLException | RuntimeException loi) {
                try {
                    kn.rollback();
                } catch (SQLException loiRollback) {
                    loi.addSuppressed(loiRollback);
                }
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public void chuyenDi(int nhanKhauId, NguoiDung nguoiDung) {
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                int hoId = docHoId(kn, nhanKhauId);
                // Khóa hộ rồi các nhân khẩu của hộ, cùng thứ tự với đổi chủ
                // hộ để hai máy thao tác cùng lúc không chờ nhau mãi.
                String maCanHo = khoaVaKiemTraHoDangO(kn, hoId);
                String ten = null;
                String quanHe = null;
                boolean dangO = false;
                int soNguoiKhacDangO = 0;
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_KHOA_NK_TRONG_HO)) {
                    ps.setInt(1, hoId);
                    try (ResultSet kq = ps.executeQuery()) {
                        while (kq.next()) {
                            boolean o = "DANG_O"
                                    .equals(kq.getString("trang_thai"));
                            if (kq.getInt("id") == nhanKhauId) {
                                ten = kq.getString("ho_ten");
                                quanHe = kq.getString("quan_he");
                                dangO = o;
                            } else if (o) {
                                soNguoiKhacDangO++;
                            }
                        }
                    }
                }
                if (!dangO) {
                    throw new IllegalArgumentException(
                            ten + " đã chuyển đi trước đó.");
                }
                if ("CHU_HO".equals(quanHe)) {
                    throw new IllegalArgumentException(soNguoiKhacDangO > 0
                            ? LOI_CHU_HO_CON_THANH_VIEN : LOI_CHU_HO_MOT_MINH);
                }
                danhDauChuyenDi(kn, hoId, maCanHo, nhanKhauId, ten,
                        "Chuyển đi khỏi hộ", "Chuyển đi khỏi hộ " + maCanHo,
                        nguoiDung);
                kn.commit();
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

    /**
     * Phần chung của nhân khẩu chuyển đi, chạy trên kết nối của giao dịch
     * đang mở: đổi trạng thái, ghi biến động và nhật ký.
     */
    private void danhDauChuyenDi(Connection kn, int hoId, String maCanHo,
            int nhanKhauId, String ten, String ghiChuBienDong,
            String noiDungNhatKy, NguoiDung nguoiDung) throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_NK_CHUYEN_DI)) {
            ps.setInt(1, nhanKhauId);
            ps.executeUpdate();
        }
        bienDongDao.ghi(kn, hoId, nhanKhauId, LoaiBienDong.CHUYEN_DI,
                LocalDate.now(), ghiChuBienDong, nguoiDung.id());
        nhatKyDao.ghi(kn, nguoiDung, ThaoTac.NHAN_KHAU_CHUYEN_DI,
                "Nhân khẩu " + ten + " (hộ " + maCanHo + ")", noiDungNhatKy);
    }

    private static String khoaVaKiemTraHoDangO(Connection kn, int hoId)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()
                        || !"DANG_O".equals(kq.getString("trang_thai"))) {
                    throw new IllegalArgumentException(
                            "Hộ gia đình không tồn tại hoặc đã chuyển đi.");
                }
                return kq.getString("ma_can_ho");
            }
        }
    }

    private static void capNhatChuHoCu(Connection kn, int chuHoCuId,
            YeuCauDoiChuHo yc) throws SQLException {
        if (yc.chuHoCuRoiHo()) {
            try (PreparedStatement ps = kn.prepareStatement(
                    SQL_CHU_HO_CU_ROI_HO)) {
                ps.setInt(1, chuHoCuId);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = kn.prepareStatement(
                    SQL_CHU_HO_CU_O_LAI)) {
                ps.setString(1, yc.quanHeMoiChuHoCu().name());
                ps.setInt(2, chuHoCuId);
                ps.executeUpdate();
            }
        }
    }
}