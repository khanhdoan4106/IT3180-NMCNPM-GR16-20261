package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauKhaiBao;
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

/** Triển khai JDBC cho bảng tam_tru_tam_vang. */
public class TamTruTamVangDaoJdbc implements TamTruTamVangDao {

    private static final String SQL_NGUOI =
            "SELECT id, ho_ten, so_cccd FROM nhan_khau "
            + "WHERE ho_id = ? AND trang_thai = 'DANG_O' ORDER BY id";

    private static final String SQL_LAY =
            "SELECT t.id, t.nhan_khau_id, n.ho_ten, n.so_cccd, t.loai, "
            + "t.so_giay, t.tu_ngay, t.den_ngay, t.ly_do, t.dia_chi_tam_vang "
            + "FROM tam_tru_tam_vang t "
            + "JOIN nhan_khau n ON t.nhan_khau_id = n.id "
            + "WHERE n.ho_id = ? ORDER BY t.tu_ngay DESC";

    private static final String SQL_THEM =
            "INSERT INTO tam_tru_tam_vang (nhan_khau_id, loai, so_giay, "
            + "tu_ngay, den_ngay, ly_do, dia_chi_tam_vang) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_LOAI_CU_TRU =
            "SELECT loai_cu_tru FROM nhan_khau "
            + "WHERE id = ? AND trang_thai = 'DANG_O'";

    private static final String SQL_KHOA_NHAN_KHAU =
            SQL_LOAI_CU_TRU + " FOR UPDATE";

    private static final String SQL_CHONG_NGAY =
            "SELECT 1 FROM tam_tru_tam_vang "
            + "WHERE nhan_khau_id = ? AND tu_ngay <= ? AND den_ngay >= ? "
            + "LIMIT 1";

    private static final String SQL_TEN_NGUOI =
            "SELECT n.ho_ten, h.ma_can_ho, n.ho_id FROM nhan_khau n "
            + "JOIN ho_gia_dinh h ON h.id = n.ho_id WHERE n.id = ?";

    private final NguonKetNoi nguon;
    private final NhatKyDao nhatKyDao;
    private final BienDongNhanKhauDao bienDongDao;

    /** Khởi tạo với nguồn kết nối mặc định. */
    public TamTruTamVangDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /** Khởi tạo với nguồn kết nối tùy chỉnh. */
    public TamTruTamVangDaoJdbc(NguonKetNoi nguon) {
        this(nguon, new NhatKyDaoJdbc(nguon));
    }

    /** Cho phép thay DAO nhật ký để kiểm thử rollback. */
    public TamTruTamVangDaoJdbc(NguonKetNoi nguon, NhatKyDao nhatKyDao) {
        this(nguon, nhatKyDao, new BienDongNhanKhauDaoJdbc(nguon));
    }

    /** Cho phép thay cả DAO nhật ký và DAO biến động khi kiểm thử rollback. */
    public TamTruTamVangDaoJdbc(NguonKetNoi nguon, NhatKyDao nhatKyDao,
            BienDongNhanKhauDao bienDongDao) {
        this.nguon = nguon;
        this.nhatKyDao = nhatKyDao;
        this.bienDongDao = bienDongDao;
    }

    @Override
    public List<NguoiTrongHo> layNguoiTrongHo(int hoId) {
        List<NguoiTrongHo> ds = new ArrayList<>();
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_NGUOI)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                while (kq.next()) {
                    ds.add(new NguoiTrongHo(
                            kq.getInt("id"),
                            kq.getString("ho_ten"),
                            kq.getString("so_cccd")));
                }
            }
            return ds;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<TamTruTamVang> layDanhSachTheoHo(int hoId) {
        List<TamTruTamVang> ds = new ArrayList<>();
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_LAY)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                while (kq.next()) {
                    ds.add(new TamTruTamVang(
                            kq.getInt("id"),
                            kq.getInt("nhan_khau_id"),
                            kq.getString("ho_ten"),
                            kq.getString("so_cccd"),
                            kq.getString("loai"),
                            kq.getString("so_giay"),
                            kq.getDate("tu_ngay").toLocalDate(),
                            kq.getDate("den_ngay").toLocalDate(),
                            kq.getString("ly_do"),
                            kq.getString("dia_chi_tam_vang")));
                }
            }
            return ds;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public LoaiCuTru layLoaiCuTru(int nhanKhauId) {
        try (Connection kn = nguon.moKetNoi()) {
            return docLoaiCuTru(kn, SQL_LOAI_CU_TRU, nhanKhauId);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public boolean coDotChongNgay(int nhanKhauId, LocalDate tuNgay,
            LocalDate denNgay) {
        try (Connection kn = nguon.moKetNoi()) {
            return coChongNgay(kn, nhanKhauId, tuNgay, denNgay);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public int themKhaiBao(YeuCauKhaiBao yc, NguoiDung nguoiDung) {
        int co = Statement.RETURN_GENERATED_KEYS;
        try (Connection kn = nguon.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                docLoaiCuTru(kn, SQL_KHOA_NHAN_KHAU, yc.nhanKhauId());
                if (coChongNgay(kn, yc.nhanKhauId(), yc.tuNgay(),
                        yc.denNgay())) {
                    throw new IllegalArgumentException(LOI_CHONG_NGAY);
                }
                int khaiBaoId;
                try (PreparedStatement ps = kn.prepareStatement(SQL_THEM, co)) {
                    ps.setInt(1, yc.nhanKhauId());
                    ps.setString(2, yc.loai());
                    ps.setString(3, yc.soGiay());
                    ps.setDate(4, Date.valueOf(yc.tuNgay()));
                    ps.setDate(5, Date.valueOf(yc.denNgay()));
                    ps.setString(6, yc.lyDo());
                    ps.setString(7, yc.diaChiTamVang());
                    ps.executeUpdate();
                    try (ResultSet khoa = ps.getGeneratedKeys()) {
                        if (!khoa.next()) {
                            throw new SQLException(
                                    "Không nhận được ID khai báo vừa thêm.");
                        }
                        khaiBaoId = khoa.getInt(1);
                    }
                }

                String[] nguoi = docTenNguoi(kn, yc.nhanKhauId());
                int hoId = Integer.parseInt(nguoi[2]);
                LoaiBienDong loaiBd = "TAM_TRU".equals(yc.loai())
                        ? LoaiBienDong.TAM_TRU : LoaiBienDong.TAM_VANG;
                String ghiChuBd = "Từ " + Ngay.dinhDang(yc.tuNgay())
                        + " đến " + Ngay.dinhDang(yc.denNgay());
                bienDongDao.ghi(kn, hoId, yc.nhanKhauId(), loaiBd,
                        yc.tuNgay(), ghiChuBd, nguoiDung.id());
                nhatKyDao.ghi(kn, nguoiDung.id(), ThaoTac.GHI_TAM_TRU_TAM_VANG,
                        "Nhân khẩu " + nguoi[0] + " (hộ " + nguoi[1] + ")",
                        noiDungNhatKy(yc, nguoi[0]));
                kn.commit();
                return khaiBaoId;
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

    private static LoaiCuTru docLoaiCuTru(Connection kn, String sql,
            int nhanKhauId) throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setInt(1, nhanKhauId);
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next()
                        ? LoaiCuTru.valueOf(kq.getString(1)) : null;
            }
        }
    }

    private static boolean coChongNgay(Connection kn, int nhanKhauId,
            LocalDate tuNgay, LocalDate denNgay) throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_CHONG_NGAY)) {
            ps.setInt(1, nhanKhauId);
            ps.setDate(2, Date.valueOf(denNgay));
            ps.setDate(3, Date.valueOf(tuNgay));
            try (ResultSet kq = ps.executeQuery()) {
                return kq.next();
            }
        }
    }

    /** Vd "Tạm trú: Nguyễn Văn A, từ 01/11/2026 đến 30/04/2027". */
    private static String noiDungNhatKy(YeuCauKhaiBao yc, String hoTen) {
        boolean tamTru = "TAM_TRU".equals(yc.loai());
        String noiDung = (tamTru ? "Tạm trú: " : "Tạm vắng: ") + hoTen
                + ", từ " + Ngay.dinhDang(yc.tuNgay())
                + " đến " + Ngay.dinhDang(yc.denNgay());
        if (!tamTru && yc.diaChiTamVang() != null) {
            noiDung += ", nơi đến " + yc.diaChiTamVang();
        }
        return noiDung;
    }

    /** Họ tên, mã căn hộ và mã hộ của nhân khẩu. */
    private static String[] docTenNguoi(Connection kn, int nhanKhauId)
            throws SQLException {
        try (PreparedStatement ps = kn.prepareStatement(SQL_TEN_NGUOI)) {
            ps.setInt(1, nhanKhauId);
            try (ResultSet kq = ps.executeQuery()) {
                if (!kq.next()) {
                    throw new SQLException(
                            "Không tìm thấy nhân khẩu #" + nhanKhauId);
                }
                return new String[] {
                        kq.getString(1), kq.getString(2),
                        String.valueOf(kq.getInt(3))};
            }
        }
    }
}