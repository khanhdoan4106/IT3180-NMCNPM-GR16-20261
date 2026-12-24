package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LocNhatKy;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.util.TimKiem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC của {@link TraCuuNhatKyDao}. */
public class TraCuuNhatKyDaoJdbc implements TraCuuNhatKyDao {

    private static final String TU_BANG = "FROM nhat_ky n "
            + "JOIN tai_khoan t ON t.id = n.tai_khoan_id WHERE TRUE";

    private static final String SQL_CAC_NGUOI = "SELECT ten_dang_nhap "
            + "FROM tai_khoan t WHERE EXISTS (SELECT 1 FROM nhat_ky n "
            + "WHERE n.tai_khoan_id = t.id) ORDER BY ten_dang_nhap";

    private final NguonKetNoi nguon;

    /** Dùng cấu hình CSDL mặc định của ứng dụng. */
    public TraCuuNhatKyDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguon nguồn cấp kết nối CSDL
     */
    public TraCuuNhatKyDaoJdbc(NguonKetNoi nguon) {
        this.nguon = nguon;
    }

    @Override
    public List<NhatKy> tim(LocNhatKy loc, Integer sauId, int gioiHan) {
        List<Object> thamSo = new ArrayList<>();
        String sql = "SELECT n.id, n.thoi_diem, t.ten_dang_nhap, n.thao_tac, "
                + "n.doi_tuong, n.noi_dung " + TU_BANG
                + dieuKien(loc, thamSo);
        if (sauId != null) {
            // Dòng ghi thêm trong lúc xem không làm lặp dòng đã hiện.
            sql += " AND (n.thoi_diem, n.id) < (SELECT m.thoi_diem, m.id "
                    + "FROM nhat_ky m WHERE m.id = ?)";
            thamSo.add(sauId);
        }
        sql += " ORDER BY n.thoi_diem DESC, n.id DESC LIMIT ?";
        thamSo.add(gioiHan);
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            dat(lenh, thamSo);
            List<NhatKy> ketQua = new ArrayList<>();
            try (ResultSet kq = lenh.executeQuery()) {
                while (kq.next()) {
                    ketQua.add(new NhatKy(kq.getInt("id"),
                            kq.getTimestamp("thoi_diem").toLocalDateTime(),
                            kq.getString("ten_dang_nhap"),
                            ThaoTac.tuMa(kq.getString("thao_tac")),
                            kq.getString("doi_tuong"),
                            kq.getString("noi_dung")));
                }
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public int dem(LocNhatKy loc) {
        List<Object> thamSo = new ArrayList<>();
        String sql = "SELECT COUNT(*) " + TU_BANG + dieuKien(loc, thamSo);
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(sql)) {
            dat(lenh, thamSo);
            try (ResultSet kq = lenh.executeQuery()) {
                kq.next();
                return kq.getInt(1);
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<String> cacNguoiThucHien() {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh =
                        ketNoi.prepareStatement(SQL_CAC_NGUOI);
                ResultSet kq = lenh.executeQuery()) {
            List<String> ketQua = new ArrayList<>();
            while (kq.next()) {
                ketQua.add(kq.getString(1));
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static String dieuKien(LocNhatKy loc, List<Object> thamSo) {
        StringBuilder sql = new StringBuilder();
        if (loc.tuNgay() != null) {
            sql.append(" AND n.thoi_diem >= ?");
            thamSo.add(loc.tuNgay().atStartOfDay());
        }
        if (loc.denNgay() != null) {
            sql.append(" AND n.thoi_diem < ?");
            thamSo.add(loc.denNgay().plusDays(1).atStartOfDay());
        }
        if (loc.tenDangNhap() != null) {
            sql.append(" AND t.ten_dang_nhap = ?");
            thamSo.add(loc.tenDangNhap());
        }
        if (loc.thaoTac() != null) {
            sql.append(" AND n.thao_tac = ?");
            thamSo.add(loc.thaoTac().name());
        }
        String mau = TimKiem.mauLike(loc.tuKhoa());
        if (mau != null) {
            sql.append(" AND (n.doi_tuong" + TimKiem.LIKE_KHONG_DAU
                    + " OR n.noi_dung" + TimKiem.LIKE_KHONG_DAU + ")");
            thamSo.add(mau);
            thamSo.add(mau);
        }
        return sql.toString();
    }

    /** Đặt lần lượt các tham số của câu lệnh. */
    static void dat(PreparedStatement lenh, List<Object> thamSo)
            throws SQLException {
        for (int i = 0; i < thamSo.size(); i++) {
            lenh.setObject(i + 1, thamSo.get(i));
        }
    }
}
