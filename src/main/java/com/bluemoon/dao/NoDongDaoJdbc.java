package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.KhoanNo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC của {@link NoDongDao} (US-017, AC-119). */
public class NoDongDaoJdbc implements NoDongDao {

    private static final String SQL_DANH_SACH =
            "SELECT h.id AS ho_id, h.ma_can_ho, h.trang_thai, "
            + "h.so_dien_thoai, MIN(dt.thang) AS no_tu, "
            + "COALESCE(ch.ho_ten, '') AS ten_chu_ho, "
            + "COUNT(DISTINCT dt.thang) AS so_thang_no, "
            + "SUM(pn.so_tien) AS tong_tien_no, "
            + "SUM(CASE WHEN kp.cach_tinh = 'THU_HO' "
            + "THEN pn.so_tien ELSE 0 END) AS tien_thu_ho "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN ho_gia_dinh h ON h.id = pn.ho_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "LEFT JOIN nhan_khau ch ON ch.ho_id = h.id "
            + "AND ch.quan_he = 'CHU_HO' "
            + "WHERE kp.loai = 'BAT_BUOC' AND pn.so_tien > 0 "
            + "AND NOT EXISTS (SELECT 1 FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu pt ON pt.id = ct.phieu_thu_id "
            + "WHERE ct.phai_nop_id = pn.id AND pt.da_huy = FALSE) "
            + "GROUP BY h.id, h.ma_can_ho, ch.ho_ten, h.trang_thai, "
            + "h.so_dien_thoai "
            + "HAVING COUNT(DISTINCT dt.thang) >= ? "
            + "ORDER BY so_thang_no DESC, h.ma_can_ho";

    private final NguonKetNoi nguon;

    /** Dùng cấu hình CSDL mặc định của ứng dụng. */
    public NoDongDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguon nguồn cấp kết nối CSDL
     */
    public NoDongDaoJdbc(NguonKetNoi nguon) {
        this.nguon = nguon;
    }

    /** Cùng câu lệnh với Tra cứu phí nên hai màn luôn khớp nhau. */
    @Override
    public List<KhoanNo> cacKhoanNo(int hoId) {
        return new TraCuuPhiDaoJdbc(nguon).layKhoanNoTheoHo(hoId);
    }

    @Override
    public List<HoNoDong> danhSachNoTu(int soThangToiThieu) {
        if (soThangToiThieu < 1) {
            throw new IllegalArgumentException(
                    "Số tháng nợ tối thiểu phải lớn hơn 0.");
        }
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_DANH_SACH)) {
            lenh.setInt(1, soThangToiThieu);
            List<HoNoDong> ketQua = new ArrayList<>();
            try (ResultSet rs = lenh.executeQuery()) {
                while (rs.next()) {
                    BigDecimal tong = rs.getBigDecimal("tong_tien_no");
                    BigDecimal thuHo = rs.getBigDecimal("tien_thu_ho");
                    ketQua.add(new HoNoDong(
                            rs.getInt("ho_id"),
                            rs.getString("ma_can_ho"),
                            rs.getString("ten_chu_ho"),
                            rs.getString("so_dien_thoai"),
                            YearMonth.from(rs.getDate("no_tu")
                                    .toLocalDate()),
                            rs.getInt("so_thang_no"),
                            tong == null ? BigDecimal.ZERO : tong,
                            thuHo == null ? BigDecimal.ZERO : thuHo,
                            "DANG_O".equals(rs.getString("trang_thai"))));
                }
            }
            return List.copyOf(ketQua);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}