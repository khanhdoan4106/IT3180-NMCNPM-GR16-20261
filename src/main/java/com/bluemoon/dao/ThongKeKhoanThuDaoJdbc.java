package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.HoThuKhoan;
import com.bluemoon.model.TongQuanKhoanThu;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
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

    /** Phiếu chưa hủy đã thu một khoản phải nộp, nếu có. */
    private static final String PHIEU_DA_THU =
            "LEFT JOIN (phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu pt ON pt.id = ct.phieu_thu_id "
            + "AND pt.da_huy = FALSE) ON ct.phai_nop_id = pn.id ";

    private static final String CHU_HO =
            "LEFT JOIN nhan_khau ch ON ch.ho_id = h.id "
            + "AND ch.quan_he = 'CHU_HO' ";

    private static final String SQL_TONG_QUAN =
            "SELECT kp.id, kp.ten, SUM(pn.so_tien) AS phai_thu, "
            + "COALESCE(SUM(ct.so_tien), 0) AS da_thu "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + PHIEU_DA_THU
            + "WHERE dt.thang = ? AND kp.loai = 'BAT_BUOC' "
            + "AND kp.cach_tinh <> 'THU_HO' "
            + "GROUP BY kp.id, kp.ten ORDER BY kp.ten, kp.id";

    private static final String SQL_HO_PHAI_NOP =
            "SELECT h.ma_can_ho, COALESCE(ch.ho_ten, '') AS chu_ho, "
            + "pn.so_tien AS phai_nop, "
            + "COALESCE(ct.so_tien, 0) AS da_nop, "
            + "pt.thoi_diem AS ngay_nop "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "JOIN ho_gia_dinh h ON h.id = pn.ho_id "
            + CHU_HO + PHIEU_DA_THU
            + "WHERE pn.khoan_phi_id = ? AND dt.thang = ? "
            + "AND kp.cach_tinh <> 'THU_HO' AND pn.so_tien > 0 "
            + "ORDER BY h.ma_can_ho, h.id";

    private static final String SQL_HO_DONG_GOP =
            "SELECT h.ma_can_ho, COALESCE(ch.ho_ten, '') AS chu_ho, "
            + "NULL AS phai_nop, SUM(ct.so_tien) AS da_nop, "
            + "MAX(pt.thoi_diem) AS ngay_nop "
            + "FROM khoan_phi kp "
            + "JOIN phieu_thu_chi_tiet ct ON ct.khoan_phi_id = kp.id "
            + "AND ct.phai_nop_id IS NULL "
            + "JOIN phieu_thu pt ON pt.id = ct.phieu_thu_id "
            + "AND pt.da_huy = FALSE "
            + "JOIN ho_gia_dinh h ON h.id = pt.ho_id "
            + CHU_HO
            + "WHERE kp.id = ? AND kp.loai = 'TU_NGUYEN' "
            + "AND pt.thoi_diem >= kp.tu_ngay "
            + "AND pt.thoi_diem < DATE_ADD(kp.den_ngay, INTERVAL 1 DAY) "
            + "GROUP BY h.id, h.ma_can_ho, ch.ho_ten "
            + "HAVING SUM(ct.so_tien) > 0 "
            + "ORDER BY h.ma_can_ho, h.id";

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

    @Override
    public List<YearMonth> cacThangDaChot() {
        return doc("SELECT thang FROM dot_thu ORDER BY thang", ps -> { },
                rs -> YearMonth.from(rs.getDate("thang").toLocalDate()));
    }

    @Override
    public List<TongQuanKhoanThu> tongQuan(YearMonth thang) {
        return doc(SQL_TONG_QUAN,
                ps -> ps.setDate(1, Date.valueOf(thang.atDay(1))),
                rs -> new TongQuanKhoanThu(rs.getInt("id"),
                        rs.getString("ten"), rs.getBigDecimal("phai_thu"),
                        rs.getBigDecimal("da_thu")));
    }

    @Override
    public List<HoThuKhoan> cacHoPhaiNop(int khoanPhiId, YearMonth thang) {
        return doc(SQL_HO_PHAI_NOP, ps -> {
            ps.setInt(1, khoanPhiId);
            ps.setDate(2, Date.valueOf(thang.atDay(1)));
        }, ThongKeKhoanThuDaoJdbc::motHo);
    }

    @Override
    public List<HoThuKhoan> cacHoDongGop(int khoanPhiId) {
        return doc(SQL_HO_DONG_GOP, ps -> ps.setInt(1, khoanPhiId),
                ThongKeKhoanThuDaoJdbc::motHo);
    }

    private static HoThuKhoan motHo(ResultSet rs) throws SQLException {
        return new HoThuKhoan(rs.getString("ma_can_ho"),
                rs.getString("chu_ho"), rs.getBigDecimal("phai_nop"),
                rs.getBigDecimal("da_nop"),
                rs.getObject("ngay_nop", LocalDateTime.class));
    }

    /** Điền tham số cho câu lệnh. */
    private interface ThamSo {
        void dat(PreparedStatement ps) throws SQLException;
    }

    /** Đọc một dòng kết quả. */
    private interface MotDong<T> {
        T doc(ResultSet rs) throws SQLException;
    }

    private <T> List<T> doc(String sql, ThamSo thamSo, MotDong<T> dong) {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            thamSo.dat(ps);
            List<T> ketQua = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(dong.doc(rs));
                }
            }
            return List.copyOf(ketQua);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}
