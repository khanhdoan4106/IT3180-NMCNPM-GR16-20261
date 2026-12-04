package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/** Bản JDBC của {@link ThongKeDao}. */
public class ThongKeDaoJdbc implements ThongKeDao {

    private static final String SQL_TONG_THU =
            "SELECT COALESCE(SUM(tong_tien), 0) "
            + "FROM phieu_thu WHERE da_huy = FALSE "
            + "AND thoi_diem >= ? AND thoi_diem < ?";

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
}
