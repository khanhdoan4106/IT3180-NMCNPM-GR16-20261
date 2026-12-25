package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.model.LoaiDichVuThuHo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC của {@link TraCuuPhiDao}. */
public class TraCuuPhiDaoJdbc implements TraCuuPhiDao {

    private static final String SQL_DANH_SACH_HO =
            "SELECT h.id, h.ma_can_ho, "
            + "COALESCE(nk.ho_ten, '') AS ten_chu_ho, "
            + "h.trang_thai, "
            + "COUNT(DISTINCT pn.dot_thu_id) AS so_thang_no, "
            + "COUNT(pn.id) AS so_khoan_no, "
            + "COALESCE(SUM(pn.so_tien), 0) AS tong_no "
            + "FROM ho_gia_dinh h "
            + "LEFT JOIN nhan_khau nk "
            + "ON nk.ho_id = h.id AND nk.quan_he = 'CHU_HO' "
            + "LEFT JOIN ("
            + "  SELECT p.id, p.ho_id, p.dot_thu_id, p.so_tien "
            + "  FROM phai_nop p "
            + "  LEFT JOIN phieu_thu_chi_tiet ct "
            + "    ON ct.phai_nop_da_thu = p.id "
            + "  WHERE p.so_tien > 0 AND ct.id IS NULL"
            + ") pn ON pn.ho_id = h.id "
            + "GROUP BY h.id, h.ma_can_ho, nk.ho_ten, h.trang_thai "
            + "HAVING h.trang_thai = 'DANG_O' OR COUNT(pn.id) > 0 "
            + "ORDER BY CASE WHEN h.trang_thai = 'DANG_O' THEN 0 "
            + "ELSE 1 END, h.ma_can_ho ASC";

    private static final String SQL_KHOAN_NO_THEO_HO =
            "SELECT pn.id, pn.ho_id, dt.thang, pn.khoan_phi_id, "
            + "kp.ten AS ten_khoan_phi, pn.so_luong, kp.cach_tinh, "
            + "pn.so_tien "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "LEFT JOIN phieu_thu_chi_tiet ct "
            + "ON ct.phai_nop_da_thu = pn.id "
            + "WHERE pn.ho_id = ? "
            + "AND pn.so_tien > 0 "
            + "AND ct.id IS NULL "
            + "ORDER BY dt.thang ASC, kp.ten ASC, pn.id ASC";

    private final NguonKetNoi nguonKetNoi;

    /** Dùng CSDL theo {@code config/db.properties}. */
    public TraCuuPhiDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối khác, ví dụ CSDL kiểm thử.
     *
     * @param nguonKetNoi nơi mở kết nối
     */
    public TraCuuPhiDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
    }

    @Override
    public List<HoTraCuuPhi> layDanhSachHoTraCuu() {
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement lenh =
                        kn.prepareStatement(SQL_DANH_SACH_HO);
                ResultSet kq = lenh.executeQuery()) {
            List<HoTraCuuPhi> ds = new ArrayList<>();
            while (kq.next()) {
                boolean dangO = "DANG_O".equals(kq.getString("trang_thai"));
                ds.add(new HoTraCuuPhi(
                        kq.getInt("id"),
                        kq.getString("ma_can_ho"),
                        kq.getString("ten_chu_ho"),
                        dangO,
                        kq.getInt("so_thang_no"),
                        kq.getInt("so_khoan_no"),
                        kq.getBigDecimal("tong_no")));
            }
            return ds;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<KhoanNo> layKhoanNoTheoHo(int hoId) {
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement lenh =
                        kn.prepareStatement(SQL_KHOAN_NO_THEO_HO)) {
            lenh.setInt(1, hoId);
            try (ResultSet kq = lenh.executeQuery()) {
                List<KhoanNo> ds = new ArrayList<>();
                while (kq.next()) {
                    LocalDate thangDot = kq.getDate("thang").toLocalDate();
                    ds.add(new KhoanNo(
                            kq.getInt("id"),
                            kq.getInt("ho_id"),
                            thangDot.getYear(),
                            thangDot.getMonthValue(),
                            kq.getInt("khoan_phi_id"),
                            LoaiDichVuThuHo.tenHienThi(
                            kq.getString("ten_khoan_phi")),
                            kq.getInt("so_luong"),
                            com.bluemoon.model.CachTinhPhi.valueOf(
                                    kq.getString("cach_tinh")),
                            kq.getBigDecimal("so_tien")));
                }
                return ds;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}
