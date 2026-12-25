package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DongThongBaoPhi;
import com.bluemoon.model.LoaiDichVuThuHo;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC của {@link ThongBaoPhiDao}. */
public class ThongBaoPhiDaoJdbc implements ThongBaoPhiDao {

    private static final String SQL_THANG_DA_CHOT =
            "SELECT thang FROM dot_thu ORDER BY thang DESC";

    private static final String SQL_CHON_KHOAN = "SELECT pn.id, pn.ho_id, "
    + "dt.thang, kp.ten AS ten_khoan, pn.dien_tich, pn.don_gia, "
    + "pn.so_tien, pn.so_tien_goc, pn.so_luong, kp.cach_tinh "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "LEFT JOIN phieu_thu_chi_tiet ct "
            + " ON ct.phai_nop_da_thu = pn.id "
            + "WHERE dt.thang <= ? AND pn.so_tien > 0 AND ct.id IS NULL ";

    private static final String SQL_TAT_CA_CHUA_DONG = SQL_CHON_KHOAN
            + "ORDER BY pn.ho_id ASC, dt.thang ASC, kp.ten ASC, pn.id ASC";

    private static final String SQL_CUA_HO_CHUA_DONG = SQL_CHON_KHOAN
            + "AND pn.ho_id = ? "
            + "ORDER BY dt.thang ASC, kp.ten ASC, pn.id ASC";

    private final NguonKetNoi nguonKetNoi;

    /** Dùng cấu hình mặc định trong {@code config/db.properties}. */
    public ThongBaoPhiDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định (kiểm thử).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public ThongBaoPhiDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
    }

    @Override
    public List<YearMonth> danhSachThangDaChot() {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_THANG_DA_CHOT);
                ResultSet kq = lenh.executeQuery()) {
            List<YearMonth> ds = new ArrayList<>();
            while (kq.next()) {
                ds.add(YearMonth.from(kq.getDate("thang").toLocalDate()));
            }
            return ds;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<KhoanChuaDongHo> layKhoanChuaDongDenThang(
            LocalDate thangChot) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_TAT_CA_CHUA_DONG)) {
            lenh.setDate(1, Date.valueOf(thangChot));
            try (ResultSet kq = lenh.executeQuery()) {
                List<KhoanChuaDongHo> ds = new ArrayList<>();
                while (kq.next()) {
                    ds.add(new KhoanChuaDongHo(
                            kq.getInt("ho_id"), docDong(kq)));
                }
                return ds;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<DongThongBaoPhi> layKhoanChuaDongCuaHoDenThang(
            int hoId, LocalDate thangChot) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_CUA_HO_CHUA_DONG)) {
            lenh.setDate(1, Date.valueOf(thangChot));
            lenh.setInt(2, hoId);
            try (ResultSet kq = lenh.executeQuery()) {
                List<DongThongBaoPhi> ds = new ArrayList<>();
                while (kq.next()) {
                    ds.add(docDong(kq));
                }
                return ds;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static DongThongBaoPhi docDong(ResultSet kq) throws SQLException {
        LocalDate thang = kq.getDate("thang").toLocalDate();
        return new DongThongBaoPhi(
                kq.getInt("id"),
                YearMonth.from(thang),
                LoaiDichVuThuHo.tenHienThi(
                            kq.getString("ten_khoan")),
                kq.getBigDecimal("dien_tich"),
                kq.getBigDecimal("don_gia"),
                kq.getBigDecimal("so_tien"),
                kq.getBigDecimal("so_tien_goc"),
                kq.getInt("so_luong"),
                CachTinhPhi.valueOf(kq.getString("cach_tinh")));
    }
}
