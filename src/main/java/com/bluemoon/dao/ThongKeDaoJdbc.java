package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoChuaDongDu;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Bản JDBC của {@link ThongKeDao}. */
public class ThongKeDaoJdbc implements ThongKeDao {

    /** Thêm "<>" (tiền chung cư) hoặc "=" (thu hộ) vào chỗ %s. */
    private static final String SQL_TONG_THU =
            "SELECT COALESCE(SUM(ct.so_tien), 0) "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu p ON p.id = ct.phieu_thu_id "
            + "JOIN khoan_phi kp ON kp.id = ct.khoan_phi_id "
            + "WHERE p.da_huy = FALSE "
            + "AND kp.cach_tinh %s 'THU_HO' "
            + "AND p.thoi_diem >= ? AND p.thoi_diem < ?";

    /** Điều kiện giống NoDongDaoJdbc nên hai màn luôn khớp nhau. */
    private static final String SQL_CON_NO =
            "SELECT COALESCE(SUM(t.no), 0), COALESCE(SUM(t.thu_ho), 0), "
            + "COALESCE(SUM(t.so_thang >= ?), 0) "
            + "FROM (SELECT SUM(pn.so_tien) AS no, "
            + "SUM(CASE WHEN kp.cach_tinh = 'THU_HO' THEN pn.so_tien "
            + "ELSE 0 END) AS thu_ho, "
            + "COUNT(DISTINCT pn.dot_thu_id) AS so_thang "
            + "FROM phai_nop pn "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "WHERE kp.loai = 'BAT_BUOC' AND pn.so_tien > 0 "
            + "AND NOT EXISTS (SELECT 1 FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu pt ON pt.id = ct.phieu_thu_id "
            + "WHERE ct.phai_nop_id = pn.id AND pt.da_huy = FALSE) "
            + "GROUP BY pn.ho_id) t";

    /** Tổng tiền phiếu gồm cả thu hộ; phiếu 0 đ không có hình thức. */
    private static final String SQL_THU_CUA_NGUOI =
            "SELECT COUNT(*), "
            + "COALESCE(SUM(IF(hinh_thuc = 'TIEN_MAT', tong_tien, 0)), 0), "
            + "COALESCE(SUM(IF(hinh_thuc = 'CHUYEN_KHOAN', tong_tien, 0)), "
            + "0) FROM phieu_thu WHERE nguoi_thu = ? AND da_huy = FALSE "
            + "AND thoi_diem >= ? AND thoi_diem < ?";

    /** Khoản chưa thu tính như {@link #SQL_CON_NO}. */
    private static final String SQL_HO_CHUA_DONG_DU =
            "SELECT dt.thang, COUNT(DISTINCT pn.ho_id), "
            + "COUNT(DISTINCT IF(EXISTS (SELECT 1 "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu pt ON pt.id = ct.phieu_thu_id "
            + "WHERE ct.phai_nop_id = pn.id AND pt.da_huy = FALSE), "
            + "NULL, pn.ho_id)) "
            + "FROM dot_thu dt "
            + "LEFT JOIN phai_nop pn ON pn.dot_thu_id = dt.id "
            + "AND pn.so_tien > 0 "
            + "WHERE dt.thang = (SELECT MAX(thang) FROM dot_thu) "
            + "GROUP BY dt.thang";

    private static final String SQL_CONG_NO_THEO_THANG =
            "SELECT dt.thang, COALESCE(SUM(pn.so_tien), 0) "
            + "AS tong_phai_nop, "
            + "COALESCE(SUM(COALESCE(thu.thu_dung_han, 0)), 0) "
            + "AS thu_dung_han, "
            + "COALESCE(SUM(COALESCE(thu.thu_tre_han, 0)), 0) "
            + "AS thu_tre_han "
            + "FROM dot_thu dt "
            + "LEFT JOIN (SELECT pn0.id, pn0.dot_thu_id, pn0.so_tien "
            + "FROM phai_nop pn0 "
            + "JOIN khoan_phi kp0 ON kp0.id = pn0.khoan_phi_id "
            + "WHERE pn0.so_tien > 0 AND kp0.cach_tinh <> 'THU_HO') pn "
            + "ON pn.dot_thu_id = dt.id "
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
            + "JOIN khoan_phi kp2 ON kp2.id = pn2.khoan_phi_id "
            + "AND kp2.cach_tinh <> 'THU_HO' "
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
        return tongTien("<>", tu, den);
    }

    @Override
    public BigDecimal tongThuHo(LocalDateTime tu, LocalDateTime den) {
        return tongTien("=", tu, den);
    }

    @Override
    public CongNoConLai congNoConLai(int soThang) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_CON_NO)) {
            lenh.setInt(1, soThang);
            try (ResultSet kq = lenh.executeQuery()) {
                kq.next();
                return new CongNoConLai(kq.getBigDecimal(1),
                        kq.getBigDecimal(2), kq.getInt(3));
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public ThuTrongNgay thuCuaNguoi(int nguoiThuId, LocalDateTime tu,
            LocalDateTime den) {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_THU_CUA_NGUOI)) {
            lenh.setInt(1, nguoiThuId);
            lenh.setObject(2, tu);
            lenh.setObject(3, den);
            try (ResultSet kq = lenh.executeQuery()) {
                kq.next();
                return new ThuTrongNgay(kq.getInt(1), kq.getBigDecimal(2),
                        kq.getBigDecimal(3));
            }
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public Optional<HoChuaDongDu> hoChuaDongDu() {
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_HO_CHUA_DONG_DU);
                ResultSet kq = lenh.executeQuery()) {
            return kq.next() ? Optional.of(new HoChuaDongDu(YearMonth.from(
                    kq.getDate(1).toLocalDate()), kq.getInt(3),
                    kq.getInt(2))) : Optional.empty();
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    private BigDecimal tongTien(String soSanh, LocalDateTime tu,
            LocalDateTime den) {
        if (tu == null || den == null || !tu.isBefore(den)) {
            throw new IllegalArgumentException(
                    "Khoảng thời gian thống kê không hợp lệ.");
        }
        try (Connection ketNoi = nguonKetNoi.moKetNoi();
                PreparedStatement lenh = ketNoi.prepareStatement(
                        SQL_TONG_THU.formatted(soSanh))) {
            // Không qua Timestamp: máy đặt múi giờ khác sẽ lệch mốc tháng.
            lenh.setObject(1, tu);
            lenh.setObject(2, den);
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