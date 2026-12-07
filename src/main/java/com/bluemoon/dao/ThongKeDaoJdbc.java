package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.ThongKeCongNoThang;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Bản JDBC của {@link ThongKeDao}. */
public class ThongKeDaoJdbc implements ThongKeDao {

    private static final String SQL_TONG_THU =
            "SELECT COALESCE(SUM(tong_tien), 0) "
            + "FROM phieu_thu WHERE da_huy = FALSE "
            + "AND thoi_diem >= ? AND thoi_diem < ?";

    private static final String SQL_CONG_NO_THEO_THANG =
            "SELECT dt.thang, COALESCE(SUM(pn.so_tien), 0) "
            + "AS tong_phai_nop, "
            + "COALESCE(SUM(COALESCE(thu.thu_dung_han, 0)), 0) "
            + "AS thu_dung_han, "
            + "COALESCE(SUM(COALESCE(thu.thu_tre_han, 0)), 0) "
            + "AS thu_tre_han "
            + "FROM dot_thu dt "
            + "LEFT JOIN phai_nop pn ON pn.dot_thu_id = dt.id "
            + "AND pn.so_tien > 0 "
            + "LEFT JOIN (SELECT ct.phai_nop_id, "
            + "SUM(CASE WHEN p.thoi_diem < "
            + "DATE_ADD(dt2.thang, INTERVAL 1 MONTH) "
            + "THEN ct.so_tien ELSE 0 END) AS thu_dung_han, "
            + "SUM(CASE WHEN p.thoi_diem >= "
            + "DATE_ADD(dt2.thang, INTERVAL 1 MONTH) "
            + "THEN ct.so_tien ELSE 0 END) AS thu_tre_han "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu p ON p.id = ct.phieu_thu_id "
            + "AND p.da_huy = FALSE "
            + "JOIN phai_nop pn2 ON pn2.id = ct.phai_nop_id "
            + "JOIN dot_thu dt2 ON dt2.id = pn2.dot_thu_id "
            + "WHERE dt2.thang >= ? AND dt2.thang < ? "
            + "GROUP BY ct.phai_nop_id) thu "
            + "ON thu.phai_nop_id = pn.id "
            + "WHERE dt.thang >= ? AND dt.thang < ? "
            + "GROUP BY dt.thang ORDER BY dt.thang";

    private final NguonKetNoi nguonKetNoi;

    /** Dùng cấu hình CSDL mặc định của ứng dụng. */
    public ThongKeDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public ThongKeDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
    }

    @Override
    public BigDecimal tongThu(LocalDateTime tu, LocalDateTime den) {
        if (tu == null || den == null || !tu.isBefore(den)) {
            throw new IllegalArgumentException(
                    "Khoảng thời gian thống kê không hợp lệ.");
        }
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_TONG_THU)) {
            lenh.setTimestamp(1, Timestamp.valueOf(tu));
            lenh.setTimestamp(2, Timestamp.valueOf(den));
            try (ResultSet kq = lenh.executeQuery()) {
                kq.next();
                BigDecimal tong = kq.getBigDecimal(1);
                return tong == null ? BigDecimal.ZERO : tong;
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<ThongKeCongNoThang> congNoTheoThang(
            YearMonth tu, YearMonth den) {
        if (tu == null || den == null || !tu.isBefore(den)) {
            throw new IllegalArgumentException(
                    "Khoảng tháng thống kê không hợp lệ.");
        }
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_CONG_NO_THEO_THANG)) {
            Date ngayTu = Date.valueOf(tu.atDay(1));
            Date ngayDen = Date.valueOf(den.atDay(1));
            lenh.setDate(1, ngayTu);
            lenh.setDate(2, ngayDen);
            lenh.setDate(3, ngayTu);
            lenh.setDate(4, ngayDen);
            List<ThongKeCongNoThang> ketQua = new ArrayList<>();
            try (ResultSet kq = lenh.executeQuery()) {
                while (kq.next()) {
                    BigDecimal phaiNop = giaTri(kq, "tong_phai_nop");
                    BigDecimal dungHan = giaTri(kq, "thu_dung_han");
                    BigDecimal treHan = giaTri(kq, "thu_tre_han");
                    BigDecimal conNo = phaiNop.subtract(dungHan)
                            .subtract(treHan).max(BigDecimal.ZERO);
                    YearMonth thang = YearMonth.from(
                            kq.getDate("thang").toLocalDate());
                    ketQua.add(new ThongKeCongNoThang(thang, phaiNop,
                            dungHan, treHan, conNo, true));
                }
            }
            return List.copyOf(ketQua);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static BigDecimal giaTri(ResultSet kq, String cot)
            throws SQLException {
        BigDecimal giaTri = kq.getBigDecimal(cot);
        return giaTri == null ? BigDecimal.ZERO : giaTri;
    }
}
