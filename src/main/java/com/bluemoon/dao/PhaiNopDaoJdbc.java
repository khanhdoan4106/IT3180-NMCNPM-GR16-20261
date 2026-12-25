package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.ThaoTac;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/** Bản cài đặt JDBC của {@link PhaiNopDao}. */
public class PhaiNopDaoJdbc implements PhaiNopDao {

    private static final String SQL_KHOA_DOT = "SELECT id FROM dot_thu "
            + "WHERE thang = ? FOR UPDATE";

    private static final String SQL_THEM_DOT = "INSERT INTO dot_thu "
            + "(thang, nguoi_chot) VALUES (?, ?)";

    private static final String SQL_DA_CO = "SELECT ho_id, khoan_phi_id "
            + "FROM phai_nop WHERE dot_thu_id = ?";

    private static final String SQL_THEM_KHOAN = "INSERT INTO phai_nop "
            + "(dot_thu_id, ho_id, khoan_phi_id, dien_tich, don_gia, so_luong, "
            + "so_tien_goc, so_tien) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_TONG_DOT = "SELECT COALESCE(SUM(so_tien), "
            + "0) FROM phai_nop WHERE dot_thu_id = ?";

    private static final String SQL_CHON_PHAI_NOP = "SELECT pn.id, "
            + "pn.dot_thu_id, pn.ho_id, h.ma_can_ho, "
            + "COALESCE(ch.ho_ten, '') AS ten_chu_ho, pn.khoan_phi_id, "
            + "kp.ten AS ten_khoan, kp.cach_tinh, pn.dien_tich, pn.don_gia, "
            + "pn.so_luong, "
            + "pn.so_tien_goc, pn.so_tien, pn.nguoi_sua, pn.ngay_sua, "
            + "pn.ghi_chu, ts.ho_ten AS ten_nguoi_sua, dt.thang "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN ho_gia_dinh h ON h.id = pn.ho_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "LEFT JOIN nhan_khau ch ON ch.ho_id = h.id "
            + " AND ch.quan_he = 'CHU_HO' AND ch.trang_thai = 'DANG_O' "
            + "LEFT JOIN tai_khoan ts ON ts.id = pn.nguoi_sua ";

    private static final String SQL_THEO_THANG = SQL_CHON_PHAI_NOP
            + "WHERE dt.thang = ? "
            + "ORDER BY h.ma_can_ho, kp.ten, pn.id";

    private static final String SQL_THEO_ID = SQL_CHON_PHAI_NOP
            + "WHERE pn.id = ?";

    private static final String SQL_KHOA_PHAI_NOP = "SELECT id FROM phai_nop "
            + "WHERE id = ? FOR UPDATE";

    private static final String SQL_DA_THU = "SELECT pt.nam, pt.so "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu pt ON pt.id = ct.phieu_thu_id "
            + "WHERE ct.phai_nop_da_thu = ?";

    private static final String SQL_DA_THU_KHOA = SQL_DA_THU + " FOR UPDATE";

    private static final String SQL_CAP_NHAT_SO_TIEN = "UPDATE phai_nop "
            + "SET so_tien = ?, nguoi_sua = ?, ngay_sua = CURRENT_TIMESTAMP, "
            + "ghi_chu = ? WHERE id = ?";

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;

    /** Dùng cấu hình mặc định trong {@code config/db.properties}. */
    public PhaiNopDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public PhaiNopDaoJdbc(NguonKetNoi nguonKetNoi) {
        this(nguonKetNoi, new NhatKyDaoJdbc(nguonKetNoi));
    }

    /**
     * Dùng nguồn kết nối và DAO nhật ký chỉ định (test rollback).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     * @param nhatKyDao DAO ghi nhật ký trên cùng kết nối
     */
    public PhaiNopDaoJdbc(NguonKetNoi nguonKetNoi, NhatKyDao nhatKyDao) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = nhatKyDao;
    }

    @Override
    public KetQuaGhi ghiChot(LocalDate thang, List<PhaiNop> canTao,
            NguoiDung nguoiChot, String doiTuongNhatKy,
            Function<KetQuaGhi, String> noiDungNhatKy) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                int dotThuId = layHoacTaoDot(ketNoi, thang, nguoiChot.id());
                Set<String> daCo = cacCapDaCo(ketNoi, dotThuId);

                int soMoi = 0;
                int soDaCo = 0;
                Set<Integer> hoCoKhoanMoi = new HashSet<>();
                BigDecimal tienMoi = BigDecimal.ZERO;
                try (PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_THEM_KHOAN)) {
                    for (PhaiNop pn : canTao) {
                        if (!daCo.add(cap(pn.hoId(), pn.khoanPhiId()))) {
                            soDaCo++;
                            continue;
                        }
                        lenh.setInt(1, dotThuId);
                        lenh.setInt(2, pn.hoId());
                        lenh.setInt(3, pn.khoanPhiId());
                        lenh.setBigDecimal(4, pn.dienTich());
                        lenh.setBigDecimal(5, pn.donGia());
                        lenh.setInt(6, pn.soLuong());
                        lenh.setBigDecimal(7, pn.soTienGoc());
                        lenh.setBigDecimal(8, pn.soTien());
                        lenh.addBatch();
                        soMoi++;
                        hoCoKhoanMoi.add(pn.hoId());
                        tienMoi = tienMoi.add(pn.soTien());
                    }
                    if (soMoi > 0) {
                        lenh.executeBatch();
                    }
                }

                KetQuaGhi ketQua = new KetQuaGhi(dotThuId, soMoi, soDaCo,
                        hoCoKhoanMoi.size(), tienMoi,
                        tongTienDot(ketNoi, dotThuId));
                // UC014 8a: không có khoản mới thì không ghi nhật ký.
                if (soMoi > 0) {
                    nhatKyDao.ghi(ketNoi, nguoiChot,
                            ThaoTac.CHOT_CONG_NO, doiTuongNhatKy,
                            noiDungNhatKy.apply(ketQua));
                } else {
                    // Vẫn có thể vừa tạo đợt thu của tháng (giả định 17).
                    nhatKyDao.kiemTraNguoiGhi(ketNoi, nguoiChot);
                }
                ketNoi.commit();
                return ketQua;
            } catch (SQLException | RuntimeException e) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiHuy) {
                    e.addSuppressed(loiHuy);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static int layHoacTaoDot(Connection ketNoi, LocalDate thang,
            int nguoiChotId) throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(SQL_KHOA_DOT)) {
            lenh.setDate(1, Date.valueOf(thang));
            try (ResultSet kq = lenh.executeQuery()) {
                if (kq.next()) {
                    return kq.getInt(1);
                }
            }
        }
        // Hai máy cùng tạo đợt của một tháng: uq_dt_thang chặn máy sau.
        try (PreparedStatement lenh = ketNoi.prepareStatement(SQL_THEM_DOT,
                Statement.RETURN_GENERATED_KEYS)) {
            lenh.setDate(1, Date.valueOf(thang));
            lenh.setInt(2, nguoiChotId);
            lenh.executeUpdate();
            try (ResultSet khoa = lenh.getGeneratedKeys()) {
                if (!khoa.next()) {
                    throw new SQLException("Không lấy được mã đợt thu.");
                }
                return khoa.getInt(1);
            }
        }
    }

    private static Set<String> cacCapDaCo(Connection ketNoi, int dotThuId)
            throws SQLException {
        Set<String> daCo = new HashSet<>();
        try (PreparedStatement lenh = ketNoi.prepareStatement(SQL_DA_CO)) {
            lenh.setInt(1, dotThuId);
            try (ResultSet kq = lenh.executeQuery()) {
                while (kq.next()) {
                    daCo.add(cap(kq.getInt(1), kq.getInt(2)));
                }
            }
        }
        return daCo;
    }

    private static BigDecimal tongTienDot(Connection ketNoi, int dotThuId)
            throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(SQL_TONG_DOT)) {
            lenh.setInt(1, dotThuId);
            try (ResultSet kq = lenh.executeQuery()) {
                kq.next();
                return kq.getBigDecimal(1);
            }
        }
    }

    private static String cap(int hoId, int khoanPhiId) {
        return hoId + ":" + khoanPhiId;
    }

    @Override
    public List<PhaiNop> danhSachTheoThang(LocalDate thang) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_THEO_THANG)) {
            lenh.setDate(1, Date.valueOf(thang));
            try (ResultSet kq = lenh.executeQuery()) {
                List<PhaiNop> ds = new ArrayList<>();
                while (kq.next()) {
                    ds.add(docDong(kq));
                }
                return ds;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<PhaiNop> timTheoId(int id) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            return docTheoId(ketNoi, id).map(DongVaThang::phaiNop);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<String> soBienLaiDaThu(int phaiNopId) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            return docSoBienLaiDaThu(ketNoi, phaiNopId, SQL_DA_THU);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public PhaiNop capNhatSoTien(int phaiNopId, BigDecimal soTienMoi,
            String ghiChu, NguoiDung nguoiSua, TaoNhatKySua taoNhatKy) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi()) {
            ketNoi.setAutoCommit(false);
            try {
                khoaDongPhaiNop(ketNoi, phaiNopId);
                Optional<String> soBienLai = docSoBienLaiDaThu(
                        ketNoi, phaiNopId, SQL_DA_THU_KHOA);
                if (soBienLai.isPresent()) {
                    throw new IllegalStateException(
                            "Khoản này đã thu ở phiếu " + soBienLai.get() + " "
                            + "nên không thể sửa. Vui lòng hủy phiếu thu "
                            + "trước.");
                }
                DongVaThang truocVaThang = docTheoId(ketNoi, phaiNopId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Không tìm thấy khoản phải nộp cần sửa."));
                PhaiNop truoc = truocVaThang.phaiNop();
                if (truoc.soTien().compareTo(soTienMoi) == 0
                        && Objects.equals(truoc.ghiChu(), ghiChu)) {
                    ketNoi.commit();
                    return truoc;
                }

                // Lập nhật ký trước: Service từ chối ở bước này thì chưa
                // có gì được ghi.
                NhatKySua nk = taoNhatKy.lap(truoc, truocVaThang.thang());
                try (PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_CAP_NHAT_SO_TIEN)) {
                    lenh.setBigDecimal(1, soTienMoi);
                    lenh.setInt(2, nguoiSua.id());
                    if (ghiChu == null) {
                        lenh.setNull(3, Types.VARCHAR);
                    } else {
                        lenh.setString(3, ghiChu);
                    }
                    lenh.setInt(4, phaiNopId);
                    lenh.executeUpdate();
                }

                nhatKyDao.ghi(ketNoi, nguoiSua,
                        ThaoTac.SUA_SO_TIEN_PHAI_NOP,
                        nk.doiTuong(), nk.noiDung());

                PhaiNop sau = docTheoId(ketNoi, phaiNopId)
                        .map(DongVaThang::phaiNop)
                        .orElseThrow(() -> new SQLException(
                                "Không đọc lại được khoản phải nộp vừa sửa."));
                ketNoi.commit();
                return sau;
            } catch (SQLException | RuntimeException e) {
                try {
                    ketNoi.rollback();
                } catch (SQLException loiHuy) {
                    e.addSuppressed(loiHuy);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static void khoaDongPhaiNop(Connection ketNoi, int phaiNopId)
            throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(
                SQL_KHOA_PHAI_NOP)) {
            lenh.setInt(1, phaiNopId);
            try (ResultSet kq = lenh.executeQuery()) {
                if (!kq.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy khoản phải nộp cần sửa.");
                }
            }
        }
    }

    private static Optional<String> docSoBienLaiDaThu(Connection ketNoi,
            int phaiNopId, String sql) throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            lenh.setInt(1, phaiNopId);
            try (ResultSet kq = lenh.executeQuery()) {
                if (!kq.next()) {
                    return Optional.empty();
                }
                return Optional.of(PhieuThu.soBienLai(
                        kq.getInt("nam"), kq.getInt("so")));
            }
        }
    }

    private static Optional<DongVaThang> docTheoId(Connection ketNoi, int id)
            throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(SQL_THEO_ID)) {
            lenh.setInt(1, id);
            try (ResultSet kq = lenh.executeQuery()) {
                if (!kq.next()) {
                    return Optional.empty();
                }
                return Optional.of(new DongVaThang(docDong(kq),
                        kq.getDate("thang").toLocalDate()));
            }
        }
    }

    private static PhaiNop docDong(ResultSet kq) throws SQLException {
        int nguoiSua = kq.getInt("nguoi_sua");
        Integer nguoiSuaHoacNull = kq.wasNull() ? null : nguoiSua;
        Timestamp ngaySua = kq.getTimestamp("ngay_sua");
        return new PhaiNop(kq.getInt("id"), kq.getInt("dot_thu_id"),
                kq.getInt("ho_id"), kq.getString("ma_can_ho"),
                kq.getString("ten_chu_ho"), kq.getInt("khoan_phi_id"),
                kq.getString("ten_khoan"),
                CachTinhPhi.valueOf(kq.getString("cach_tinh")),
                kq.getBigDecimal("dien_tich"),
                kq.getBigDecimal("don_gia"), kq.getInt("so_luong"),
                kq.getBigDecimal("so_tien_goc"), kq.getBigDecimal("so_tien"),
                nguoiSuaHoacNull,
                ngaySua == null ? null : ngaySua.toLocalDateTime(),
                kq.getString("ghi_chu"),
                kq.getString("ten_nguoi_sua"));
    }

    private record DongVaThang(PhaiNop phaiNop, LocalDate thang) {
    }
}
