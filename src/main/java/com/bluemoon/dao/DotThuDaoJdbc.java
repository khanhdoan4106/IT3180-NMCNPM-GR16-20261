package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DotThu;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

/** Bản cài đặt JDBC của {@link DotThuDao}. */
public class DotThuDaoJdbc implements DotThuDao {

    private static final String SQL_TIM_THEO_THANG = "SELECT id, thang, "
            + "nguoi_chot, ngay_chot FROM dot_thu WHERE thang = ?";

    private final NguonKetNoi nguonKetNoi;

    /** Dùng cấu hình mặc định trong {@code config/db.properties}. */
    public DotThuDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public DotThuDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
    }

    @Override
    public Optional<DotThu> timTheoThang(LocalDate thang) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_TIM_THEO_THANG)) {
            lenh.setDate(1, Date.valueOf(thang));
            try (ResultSet kq = lenh.executeQuery()) {
                if (!kq.next()) {
                    return Optional.empty();
                }
                return Optional.of(new DotThu(kq.getInt("id"),
                        kq.getDate("thang").toLocalDate(),
                        kq.getInt("nguoi_chot"),
                        kq.getTimestamp("ngay_chot").toLocalDateTime()));
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}
