package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.LoaiDichVuThuHo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bản JDBC truy vấn dữ liệu báo cáo thu theo tháng (US-018, AC-118). */
public class BaoCaoThuDaoJdbc implements BaoCaoThuDao {

    private static final String SQL_BAO_CAO =
            "SELECT pt.id AS phieu_id, pt.nam, pt.so, pt.thoi_diem, "
            + "pt.hinh_thuc, pt.ghi_chu, "
            + "pt.tong_tien, h.ma_can_ho, "
            + "COALESCE(ch.ho_ten, '') AS ten_chu_ho, "
            + "kp.id AS khoan_id, kp.ten AS ten_khoan, "
            + "kp.cach_tinh, ct.so_tien "
            + "FROM phieu_thu pt "
            + "JOIN ho_gia_dinh h ON h.id = pt.ho_id "
            + "LEFT JOIN nhan_khau ch ON ch.ho_id = h.id "
            + "AND ch.quan_he = 'CHU_HO' "
            + "JOIN phieu_thu_chi_tiet ct ON ct.phieu_thu_id = pt.id "
            + "JOIN khoan_phi kp ON kp.id = ct.khoan_phi_id "
            + "WHERE pt.da_huy = FALSE AND pt.thoi_diem >= ? "
            + "AND pt.thoi_diem < ? "
            + "ORDER BY pt.thoi_diem, pt.id, kp.id";

    private static final String SQL_CAC_THANG =
            "SELECT DISTINCT YEAR(thoi_diem) AS nam, "
            + "MONTH(thoi_diem) AS thang FROM phieu_thu "
            + "ORDER BY nam DESC, thang DESC";

    private static final String SQL_THANG_GAN_NHAT =
            "SELECT MAX(thoi_diem) FROM phieu_thu "
            + "WHERE da_huy = FALSE AND thoi_diem < ?";

    private final NguonKetNoi nguon;

    /** Dùng cấu hình CSDL mặc định của ứng dụng. */
    public BaoCaoThuDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định.
     *
     * @param nguon nguồn cấp kết nối CSDL
     */
    public BaoCaoThuDaoJdbc(NguonKetNoi nguon) {
        this.nguon = nguon;
    }

    @Override
    public List<ChiTietBaoCaoThu> layDuLieuTheoThang(YearMonth thang) {
        if (thang == null) {
            throw new IllegalArgumentException("Tháng báo cáo không hợp lệ.");
        }
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_BAO_CAO)) {
            // Không qua Timestamp: máy đặt múi giờ khác sẽ lệch mốc tháng.
            lenh.setObject(1, thang.atDay(1).atStartOfDay());
            lenh.setObject(2, thang.plusMonths(1).atDay(1).atStartOfDay());
            List<ChiTietBaoCaoThu> ketQua = new ArrayList<>();
            try (ResultSet rs = lenh.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(new ChiTietBaoCaoThu(
                            rs.getInt("phieu_id"),
                            String.format("PT-%d-%05d",
                                    rs.getInt("nam"), rs.getInt("so")),
                            rs.getString("ma_can_ho"),
                            rs.getString("ten_chu_ho"),
                            rs.getObject("thoi_diem", LocalDateTime.class),
                            rs.getBigDecimal("tong_tien"),
                            rs.getInt("khoan_id"),
                            LoaiDichVuThuHo.tenHienThi(
                            rs.getString("ten_khoan")),
                            rs.getBigDecimal("so_tien"),
                            "THU_HO".equals(rs.getString("cach_tinh")),
                            hinhThuc(rs.getString("hinh_thuc")),
                            rs.getString("ghi_chu")));
                }
            }
            return List.copyOf(ketQua);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private static HinhThucThanhToan hinhThuc(String ma) {
        return ma == null ? null : HinhThucThanhToan.valueOf(ma);
    }

    @Override
    public Optional<YearMonth> thangGanNhatCoThu(YearMonth denThang) {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_THANG_GAN_NHAT)) {
            lenh.setObject(1, denThang.plusMonths(1).atDay(1)
                    .atStartOfDay());
            try (ResultSet rs = lenh.executeQuery()) {
                rs.next();
                return Optional.ofNullable(rs.getObject(1,
                        LocalDateTime.class)).map(YearMonth::from);
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<YearMonth> cacThangCoPhieuThu() {
        try (Connection ketNoi = nguon.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_CAC_THANG);
                ResultSet rs = lenh.executeQuery()) {
            List<YearMonth> cacThang = new ArrayList<>();
            while (rs.next()) {
                cacThang.add(YearMonth.of(rs.getInt("nam"),
                        rs.getInt("thang")));
            }
            return List.copyOf(cacThang);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }
}