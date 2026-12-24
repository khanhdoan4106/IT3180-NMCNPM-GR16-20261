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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bản cài đặt JDBC của {@link DotThuDao}. */
public class DotThuDaoJdbc implements DotThuDao {

    private static final String SQL_TIM_THEO_THANG = "SELECT d.id, "
            + "d.thang, d.nguoi_chot, t.ho_ten, d.ngay_chot FROM dot_thu d "
            + "JOIN tai_khoan t ON t.id = d.nguoi_chot WHERE d.thang = ?";

    private static final String SQL_CAC_THANG =
            "SELECT thang FROM dot_thu ORDER BY thang DESC";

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
                        kq.getString("ho_ten"),
                        kq.getTimestamp("ngay_chot").toLocalDateTime()));
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<YearMonth> danhSachThangDaChot() {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_CAC_THANG);
                ResultSet kq = lenh.executeQuery()) {
            List<YearMonth> cacThang = new ArrayList<>();
            while (kq.next()) {
                cacThang.add(YearMonth.from(
                        kq.getDate("thang").toLocalDate()));
            }
            return cacThang;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}
