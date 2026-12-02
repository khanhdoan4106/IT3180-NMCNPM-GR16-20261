package com.bluemoon.dao;



import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.ThaoTac;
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

/** Bản JDBC của {@link NhanKhauDao}. */
public class NhanKhauDaoJdbc implements NhanKhauDao {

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
            + "loai_cu_tru, noi_thuong_tru) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_THEM_DOT_TAM_TRU =
            "INSERT INTO tam_tru_tam_vang (nhan_khau_id, loai, tu_ngay, "
            + "den_ngay) VALUES (?, 'TAM_TRU', ?, ?)";

    private static final String SQL_MA_CAN_HO =
            "SELECT ma_can_ho FROM ho_gia_dinh WHERE id = ?";
    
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
                    danhSach.add(new NhanKhau(
                            kq.getInt("id"),
                            kq.getInt("ho_id"),
                            kq.getString("ho_ten"),
                            kq.getDate("ngay_sinh").toLocalDate(),
                            kq.getString("gioi_tinh"),
                            kq.getString("so_cccd"),
                            kq.getString("quan_he"),
                            LoaiCuTru.valueOf(kq.getString("loai_cu_tru")),
                            kq.getString("noi_thuong_tru")));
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
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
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
                String maCanHo = docMaCanHo(ketNoi, yc.hoId());
                nhatKyDao.ghi(ketNoi, nguoiDung.id(), ThaoTac.THEM_NHAN_KHAU,
                        "Nhân khẩu " + yc.hoTen() + " (hộ " + maCanHo + ")",
                        noiDungNhatKy(yc, maCanHo));
                ketNoi.commit();
                return id;
            } catch (SQLException | RuntimeException loi) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiRollback) {
                    loi.addSuppressed(loiRollback);
                }
                throw loi;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static int chenNhanKhau(Connection ketNoi, YeuCauThemNhanKhau yc)
            throws SQLException {
        int co = Statement.RETURN_GENERATED_KEYS;
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_THEM, co)) {
            ps.setInt(1, yc.hoId());
            ps.setString(2, yc.hoTen());
            ps.setDate(3, Date.valueOf(yc.ngaySinh()));
            ps.setString(4, yc.gioiTinh());
            ps.setString(5, yc.quanHe());
            ps.setString(6, yc.soCccd());
            ps.setString(7, yc.danToc());
            ps.setString(8, yc.tonGiao());
            ps.setString(9, yc.ngheNghiep());
            ps.setString(10, yc.loaiCuTru().name());
            ps.setString(11, yc.noiThuongTru());
            ps.executeUpdate();
            try (ResultSet khoa = ps.getGeneratedKeys()) {
                if (!khoa.next()) {
                    throw new SQLException(
                            "Không nhận được ID nhân khẩu vừa thêm.");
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

    private static String docMaCanHo(Connection ketNoi, int hoId)
            throws SQLException {
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_MA_CAN_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next() ? kq.getString(1) : "#" + hoId;
            }
        }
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
                            "Thành viên được chọn không đang ở trong hộ.");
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
                nhatKyDao.ghi(kn, nguoiDung.id(), ThaoTac.DOI_CHU_HO,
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
                int hoId;
                try (PreparedStatement ps = kn.prepareStatement(
                        SQL_HO_CUA_NK)) {
                    ps.setInt(1, nhanKhauId);
                    try (ResultSet kq = ps.executeQuery()) {
                        if (!kq.next()) {
                            throw new IllegalArgumentException(
                                    "Không tìm thấy nhân khẩu.");
                        }
                        hoId = kq.getInt(1);
                    }
                }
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
        nhatKyDao.ghi(kn, nguoiDung.id(), ThaoTac.NHAN_KHAU_CHUYEN_DI,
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