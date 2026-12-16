package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC thống kê tổng thu theo khoản (US-019, AC-117). */
public class ThongKeKhoanThuDaoJdbc implements ThongKeKhoanThuDao {

    private static final String SQL_THANG =
            "SELECT DISTINCT dt.thang FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "WHERE pn.khoan_phi_id = ? "
            + "AND kp.cach_tinh <> 'THU_HO' ORDER BY dt.thang";

    private static final String SQL_TONG_THU =
            "SELECT COALESCE(SUM(CASE WHEN pt.id IS NOT NULL "
            + "THEN ct.so_tien ELSE 0 END), 0) "
            + "FROM khoan_phi kp "
            + "LEFT JOIN phieu_thu_chi_tiet ct ON ct.khoan_phi_id = kp.id "
            + "LEFT JOIN phieu_thu pt ON pt.id = ct.phieu_thu_id "
            + "AND pt.da_huy = FALSE "
            + "LEFT JOIN phai_nop pn ON pn.id = ct.phai_nop_id "
            + "LEFT JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "WHERE kp.id = ? AND kp.cach_tinh <> 'THU_HO' "
            + "AND ((kp.loai = 'BAT_BUOC' AND dt.thang = ?) "
            + "OR (kp.loai = 'TU_NGUYEN' "
            + "AND ct.phai_nop_id IS NULL "
            + "AND pt.thoi_diem >= kp.tu_ngay "
            + "AND pt.thoi_diem < DATE_ADD(kp.den_ngay, INTERVAL 1 DAY)))";

    private final NguonKetNoi nguon;

    /** Dùng cấu hình CSDL mặc định của ứng dụng. */
    public ThongKeKhoanThuDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguon nguồn cấp kết nối CSDL
     */
    public ThongKeKhoanThuDaoJdbc(NguonKetNoi nguon) {
        this.nguon = nguon;
    }

    @Override
    public List<YearMonth> cacThangDaChot(int khoanPhiId) {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_THANG)) {
            ps.setInt(1, khoanPhiId);
            List<YearMonth> ketQua = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(YearMonth.from(
                            rs.getDate("thang").toLocalDate()));
                }
            }
            return List.copyOf(ketQua);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public BigDecimal tongThu(int khoanPhiId, YearMonth thang) {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_TONG_THU)) {
            ps.setInt(1, khoanPhiId);
            if (thang == null) {
                ps.setNull(2, Types.DATE);
            } else {
                ps.setDate(2, Date.valueOf(thang.atDay(1)));
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                BigDecimal tong = rs.getBigDecimal(1);
                return tong == null ? BigDecimal.ZERO : tong;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}