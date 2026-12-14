package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.LoaiBienDong;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC của {@link BienDongNhanKhauDao}. */
public class BienDongNhanKhauDaoJdbc implements BienDongNhanKhauDao {

    private static final String SQL_GHI =
            "INSERT INTO bien_dong_nhan_khau "
            + "(ho_id, nhan_khau_id, loai, ngay, ghi_chu, nguoi_ghi) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_SUA_NGAY_CHUYEN_DEN =
            "UPDATE bien_dong_nhan_khau SET ngay = ? "
            + "WHERE ho_id = ? AND loai = 'CHUYEN_DEN' AND ngay = ?";

    private static final String SQL_SUA_DOT =
            "UPDATE bien_dong_nhan_khau SET loai = ?, ngay = ?, ghi_chu = ? "
            + "WHERE nhan_khau_id = ? AND loai = ? AND ngay = ?";

    private static final String SQL_LAY_THEO_HO =
            "SELECT b.id, b.ho_id, b.nhan_khau_id, n.ho_ten, b.loai, "
            + "b.ngay, b.ghi_chu, t.ten_dang_nhap, b.thoi_diem "
            + "FROM bien_dong_nhan_khau b "
            + "JOIN nhan_khau n ON n.id = b.nhan_khau_id "
            + "JOIN tai_khoan t ON t.id = b.nguoi_ghi "
            + "WHERE b.ho_id = ? "
            + "ORDER BY b.ngay DESC, b.thoi_diem DESC, b.id DESC";

    private final NguonKetNoi nguonKetNoi;

    /** Dùng CSDL theo config/db.properties. */
    public BienDongNhanKhauDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /** Dùng nguồn kết nối tùy chỉnh (vd CSDL kiểm thử). */
    public BienDongNhanKhauDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
    }

    @Override
    public void ghi(Connection ketNoi, int hoId, int nhanKhauId,
            LoaiBienDong loai, LocalDate ngay, String ghiChu,
            int nguoiGhiId) throws SQLException {
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_GHI)) {
            ps.setInt(1, hoId);
            ps.setInt(2, nhanKhauId);
            ps.setString(3, loai.name());
            ps.setDate(4, Date.valueOf(ngay));
            ps.setString(5, ghiChu);
            ps.setInt(6, nguoiGhiId);
            ps.executeUpdate();
        }
    }

    @Override
    public void suaNgayChuyenDen(Connection ketNoi, int hoId,
            LocalDate ngayCu, LocalDate ngayMoi) throws SQLException {
        try (PreparedStatement ps =
                ketNoi.prepareStatement(SQL_SUA_NGAY_CHUYEN_DEN)) {
            ps.setDate(1, Date.valueOf(ngayMoi));
            ps.setInt(2, hoId);
            ps.setDate(3, Date.valueOf(ngayCu));
            ps.executeUpdate();
        }
    }

    @Override
    public void suaDotTamTru(Connection ketNoi, int nhanKhauId,
            LoaiBienDong loaiCu, LocalDate ngayCu, LoaiBienDong loaiMoi,
            LocalDate ngayMoi, String ghiChu) throws SQLException {
        try (PreparedStatement ps = ketNoi.prepareStatement(SQL_SUA_DOT)) {
            ps.setString(1, loaiMoi.name());
            ps.setDate(2, java.sql.Date.valueOf(ngayMoi));
            ps.setString(3, ghiChu);
            ps.setInt(4, nhanKhauId);
            ps.setString(5, loaiCu.name());
            ps.setDate(6, java.sql.Date.valueOf(ngayCu));
            ps.executeUpdate();
        }
    }

    @Override
    public List<BienDongNhanKhau> layTheoHo(int hoId) {
        List<BienDongNhanKhau> ds = new ArrayList<>();
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_LAY_THEO_HO)) {
            ps.setInt(1, hoId);
            try (ResultSet kq = ps.executeQuery()) {
                while (kq.next()) {
                    ds.add(new BienDongNhanKhau(
                            kq.getInt("id"),
                            kq.getInt("ho_id"),
                            kq.getInt("nhan_khau_id"),
                            kq.getString("ho_ten"),
                            LoaiBienDong.tuMa(kq.getString("loai")),
                            kq.getDate("ngay").toLocalDate(),
                            kq.getString("ghi_chu"),
                            kq.getString("ten_dang_nhap"),
                            kq.getTimestamp("thoi_diem").toLocalDateTime()));
                }
            }
            return ds;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}