package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC của {@link NhatKyDao}. */
public class NhatKyDaoJdbc implements NhatKyDao {

    /** Chỉ thêm được dòng khi tài khoản còn hoạt động (giả định 17). */
    private static final String SQL_GHI = "INSERT INTO nhat_ky "
            + "(tai_khoan_id, thao_tac, doi_tuong, noi_dung) "
            + "SELECT id, ?, ?, ? FROM tai_khoan "
            + "WHERE id = ? AND hoat_dong = TRUE";

    private static final String DUNG_VAI_TRO = " AND vai_tro = ?";

    /** FOR SHARE đọc bản mới nhất, không đọc theo lúc mở giao dịch. */
    private static final String SQL_KIEM_TRA = "SELECT 1 FROM tai_khoan "
            + "WHERE id = ? AND hoat_dong = TRUE AND vai_tro = ? FOR SHARE";

    private static final String SQL_DANH_SACH = "SELECT n.id, n.thoi_diem, "
            + "t.ten_dang_nhap, n.thao_tac, n.doi_tuong, n.noi_dung "
            + "FROM nhat_ky n JOIN tai_khoan t ON t.id = n.tai_khoan_id "
            + "ORDER BY n.thoi_diem DESC, n.id DESC LIMIT ?";

    private final NguonKetNoi nguonKetNoi;

    /** Dùng CSDL theo config/db.properties. */
    public NhatKyDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối khác, vd CSDL kiểm thử.
     *
     * @param nguonKetNoi nơi lấy kết nối
     */
    public NhatKyDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
    }

    @Override
    public void ghi(Connection ketNoi, int taiKhoanId, ThaoTac thaoTac,
            String doiTuong, String noiDung) throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(SQL_GHI)) {
            ghi(lenh, taiKhoanId, thaoTac, doiTuong, noiDung);
        }
    }

    @Override
    public void ghi(Connection ketNoi, NguoiDung nguoiDung,
            ThaoTac thaoTac, String doiTuong, String noiDung)
            throws SQLException {
        try (PreparedStatement lenh = ketNoi.prepareStatement(
                SQL_GHI + DUNG_VAI_TRO)) {
            lenh.setString(5, nguoiDung.vaiTro().name());
            ghi(lenh, nguoiDung.id(), thaoTac, doiTuong, noiDung);
        }
    }

    private static void ghi(PreparedStatement lenh, int taiKhoanId,
            ThaoTac thaoTac, String doiTuong, String noiDung)
            throws SQLException {
        lenh.setString(1, thaoTac.name());
        lenh.setString(2, doiTuong);
        lenh.setString(3, noiDung);
        lenh.setInt(4, taiKhoanId);
        if (lenh.executeUpdate() == 0) {
            throw new LoiTaiKhoanHetQuyen();
        }
    }

    @Override
    public void kiemTraNguoiGhi(Connection ketNoi, NguoiDung nguoiDung)
            throws SQLException {
        try (PreparedStatement lenh =
                ketNoi.prepareStatement(SQL_KIEM_TRA)) {
            lenh.setInt(1, nguoiDung.id());
            lenh.setString(2, nguoiDung.vaiTro().name());
            try (ResultSet kq = lenh.executeQuery()) {
                if (!kq.next()) {
                    throw new LoiTaiKhoanHetQuyen();
                }
            }
        }
    }

    @Override
    public List<NhatKy> danhSachMoiNhat(int gioiHan) {
        if (gioiHan < 1 || gioiHan > 1000) {
            throw new IllegalArgumentException(
                    "Số dòng nhật ký phải từ 1 đến 1000.");
        }
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh =
                        ketNoi.prepareStatement(SQL_DANH_SACH)) {
            lenh.setInt(1, gioiHan);
            try (ResultSet kq = lenh.executeQuery()) {
                List<NhatKy> danhSach = new ArrayList<>();
                while (kq.next()) {
                    Timestamp thoiDiem = kq.getTimestamp("thoi_diem");
                    danhSach.add(new NhatKy(
                            kq.getInt("id"),
                            thoiDiem.toLocalDateTime(),
                            kq.getString("ten_dang_nhap"),
                            ThaoTac.tuMa(kq.getString("thao_tac")),
                            kq.getString("doi_tuong"),
                            kq.getString("noi_dung")));
                }
                return danhSach;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}
