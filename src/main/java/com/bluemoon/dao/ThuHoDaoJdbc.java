package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.model.KhoanThuHo;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** {@link ThuHoDao} trên MySQL (US-025: AC-112, AC-113). */
public class ThuHoDaoJdbc implements ThuHoDao {

    private static final int MA_TRUNG_KHOA = 1062;
    private static final int DOI_TUONG_TOI_DA = 150;
    private static final int NOI_DUNG_TOI_DA = 1000;
    private static final DateTimeFormatter DINH_DANG_KY =
            DateTimeFormatter.ofPattern("MM/yyyy");

    private static final String SQL_DA_NHAP =
            "SELECT pn.ho_id, kp.ten "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "WHERE dt.thang = ? AND kp.cach_tinh = 'THU_HO'";

    /** Tiền đã thu chỉ tính phiếu chưa hủy, như màn Thống kê. */
    private static final String SQL_CAC_KY =
            "SELECT kp.ten, dt.thang, COUNT(DISTINCT pn.ho_id) AS so_ho, "
            + "SUM(pn.so_tien) AS tong, "
            + "COALESCE(SUM(thu.da_thu), 0) AS da_thu "
            + "FROM phai_nop pn "
            + "JOIN dot_thu dt ON dt.id = pn.dot_thu_id "
            + "JOIN khoan_phi kp ON kp.id = pn.khoan_phi_id "
            + "LEFT JOIN (SELECT ct.phai_nop_id, SUM(ct.so_tien) AS da_thu "
            + "FROM phieu_thu_chi_tiet ct "
            + "JOIN phieu_thu p ON p.id = ct.phieu_thu_id "
            + "WHERE p.da_huy = FALSE AND ct.phai_nop_id IS NOT NULL "
            + "GROUP BY ct.phai_nop_id) thu ON thu.phai_nop_id = pn.id "
            + "WHERE kp.cach_tinh = 'THU_HO' "
            + "GROUP BY kp.id, kp.ten, dt.thang "
            + "ORDER BY dt.thang DESC, kp.id";

    private static final String SQL_KHOAN_THU_HO =
            "SELECT id, ten FROM khoan_phi WHERE cach_tinh = 'THU_HO'";

    private static final String SQL_KHOA_DOT =
            "SELECT id FROM dot_thu WHERE thang = ? FOR UPDATE";

    private static final String SQL_KHOA_HO =
            "SELECT dien_tich, trang_thai FROM ho_gia_dinh "
            + "WHERE id = ? FOR UPDATE";

    private static final String SQL_THEM_PHAI_NOP =
            "INSERT INTO phai_nop (dot_thu_id, ho_id, khoan_phi_id, "
            + "dien_tich, don_gia, so_luong, so_tien_goc, so_tien) "
            + "VALUES (?, ?, ?, ?, ?, 1, ?, ?)";

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;

    /** Dùng cấu hình mặc định trong {@code config/db.properties}. */
    public ThuHoDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định (test).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public ThuHoDaoJdbc(NguonKetNoi nguonKetNoi) {
        this(nguonKetNoi, new NhatKyDaoJdbc(nguonKetNoi));
    }

    /**
     * Dùng nguồn kết nối và DAO nhật ký chỉ định (test rollback).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     * @param nhatKyDao DAO ghi nhật ký trên cùng kết nối
     */
    public ThuHoDaoJdbc(NguonKetNoi nguonKetNoi, NhatKyDao nhatKyDao) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = nhatKyDao;
    }

    @Override
    public Set<KhoaThuHo> daNhap(YearMonth ky) {
        if (ky == null) {
            return Set.of();
        }
        Set<KhoaThuHo> ketQua = new HashSet<>();
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_DA_NHAP)) {
            ps.setDate(1, Date.valueOf(ky.atDay(1)));
            try (ResultSet kq = ps.executeQuery()) {
                while (kq.next()) {
                    LoaiDichVuThuHo dv = dichVuTheoTen(kq.getString("ten"));
                    if (dv != null) {
                        ketQua.add(new KhoaThuHo(kq.getInt("ho_id"), dv));
                    }
                }
            }
            return ketQua;
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public List<KyThuHo> cacKyDaNhap() {
        try (Connection kn = nguonKetNoi.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_CAC_KY);
                ResultSet kq = ps.executeQuery()) {
            List<KyThuHo> ketQua = new ArrayList<>();
            while (kq.next()) {
                ketQua.add(new KyThuHo(
                        LoaiDichVuThuHo.tenHienThi(kq.getString("ten")),
                        YearMonth.from(kq.getDate("thang").toLocalDate()),
                        kq.getInt("so_ho"), kq.getBigDecimal("tong"),
                        kq.getBigDecimal("da_thu")));
            }
            return List.copyOf(ketQua);
        } catch (SQLException e) {
            throw LoiCsdl.tu(e);
        }
    }

    @Override
    public KetQuaNhapThuHo nhap(List<KhoanThuHo> khoan, String tenTep,
            NguoiDung nguoiDung) {
        if (khoan == null || khoan.isEmpty()) {
            throw new IllegalArgumentException(
                    "Danh sách khoản cần nhập không được trống.");
        }
        try (Connection kn = nguonKetNoi.moKetNoi()) {
            kn.setAutoCommit(false);
            try {
                Map<LoaiDichVuThuHo, Integer> maKhoan = docMaKhoanThuHo(kn);
                Map<YearMonth, Integer> maDot = khoaCacDot(kn, khoan);
                Map<Integer, BigDecimal> dienTichHo = khoaCacHo(kn, khoan);

                BigDecimal tongTien = chenCacKhoan(
                        kn, khoan, maKhoan, maDot, dienTichHo);

                String tepGon = chuanTenTep(tenTep);
                nhatKyDao.ghi(kn, nguoiDung, ThaoTac.NHAP_THU_HO,
                        catChuoi("Tệp " + tepGon, DOI_TUONG_TOI_DA),
                        noiDungNhatKy(khoan, tongTien, tepGon));

                kn.commit();
                return new KetQuaNhapThuHo(khoan.size(), tongTien);
            } catch (SQLException | RuntimeException loi) {
                hoanTac(kn, loi);
                throw loi;
            }
        } catch (SQLException e) {
            if (laTrungKhoa(e)) {
                throw new IllegalStateException(
                        "Một khoản trong tệp đã được nhập trước đó. Vui "
                        + "lòng kiểm tra lại tệp.", e);
            }
            throw LoiCsdl.tu(e);
        }
    }

    private static Map<LoaiDichVuThuHo, Integer> docMaKhoanThuHo(
            Connection kn) throws SQLException {
        Map<LoaiDichVuThuHo, Integer> ketQua =
                new EnumMap<>(LoaiDichVuThuHo.class);
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOAN_THU_HO);
                ResultSet kq = ps.executeQuery()) {
            while (kq.next()) {
                LoaiDichVuThuHo dv = dichVuTheoTen(kq.getString("ten"));
                if (dv != null) {
                    ketQua.put(dv, kq.getInt("id"));
                }
            }
        }
        return ketQua;
    }

    private static Map<YearMonth, Integer> khoaCacDot(
            Connection kn, List<KhoanThuHo> khoan) throws SQLException {
        Set<YearMonth> cacKy = new TreeSet<>();
        for (KhoanThuHo k : khoan) {
            cacKy.add(k.ky());
        }
        Map<YearMonth, Integer> maDot = new HashMap<>();
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_DOT)) {
            for (YearMonth ky : cacKy) {
                ps.setDate(1, Date.valueOf(ky.atDay(1)));
                try (ResultSet kq = ps.executeQuery()) {
                    if (!kq.next()) {
                        throw new IllegalStateException("Tháng "
                                + ky.format(DINH_DANG_KY) + " chưa chốt công "
                                + "nợ.");
                    }
                    maDot.put(ky, kq.getInt("id"));
                }
            }
        }
        return maDot;
    }

    private static Map<Integer, BigDecimal> khoaCacHo(
            Connection kn, List<KhoanThuHo> khoan) throws SQLException {
        Map<Integer, String> maCanHoTheoId = new HashMap<>();
        Set<Integer> cacHoId = new TreeSet<>();
        for (KhoanThuHo k : khoan) {
            cacHoId.add(k.hoId());
            maCanHoTheoId.putIfAbsent(k.hoId(), k.maCanHo());
        }
        Map<Integer, BigDecimal> dienTich = new HashMap<>();
        try (PreparedStatement ps = kn.prepareStatement(SQL_KHOA_HO)) {
            for (int hoId : cacHoId) {
                ps.setInt(1, hoId);
                try (ResultSet kq = ps.executeQuery()) {
                    String ma = maCanHoTheoId.getOrDefault(hoId, "");
                    if (!kq.next()
                            || !"DANG_O".equals(kq.getString("trang_thai"))) {
                        throw new IllegalStateException("Hộ " + ma + " không "
                                + "còn ở chung cư. Vui lòng kiểm tra lại tệp.");
                    }
                    dienTich.put(hoId, kq.getBigDecimal("dien_tich"));
                }
            }
        }
        return dienTich;
    }

    private static BigDecimal chenCacKhoan(
            Connection kn,
            List<KhoanThuHo> khoan,
            Map<LoaiDichVuThuHo, Integer> maKhoan,
            Map<YearMonth, Integer> maDot,
            Map<Integer, BigDecimal> dienTichHo) throws SQLException {
        BigDecimal tong = BigDecimal.ZERO;
        try (PreparedStatement ps = kn.prepareStatement(SQL_THEM_PHAI_NOP)) {
            for (KhoanThuHo k : khoan) {
                Integer khoanPhiId = maKhoan.get(k.dichVu());
                if (khoanPhiId == null) {
                    throw new IllegalStateException("Thiếu danh mục khoản thu: "
                            + k.dichVu().getTenHienThi() + ".");
                }
                ps.setInt(1, maDot.get(k.ky()));
                ps.setInt(2, k.hoId());
                ps.setInt(3, khoanPhiId);
                ps.setBigDecimal(4, dienTichHo.get(k.hoId()));
                ps.setBigDecimal(5, k.soTien());
                ps.setBigDecimal(6, k.soTien());
                ps.setBigDecimal(7, k.soTien());
                ps.addBatch();
                tong = tong.add(k.soTien());
            }
            ps.executeBatch();
        }
        return tong;
    }

    private static LoaiDichVuThuHo dichVuTheoTen(String ten) {
        if (ten == null) {
            return null;
        }
        for (LoaiDichVuThuHo dv : LoaiDichVuThuHo.values()) {
            if (dv.getTenKhoanThu().equals(ten)) {
                return dv;
            }
        }
        return null;
    }

    private static boolean laTrungKhoa(SQLException e) {
        SQLException hienTai = e;
        while (hienTai != null) {
            if (hienTai.getErrorCode() == MA_TRUNG_KHOA) {
                return true;
            }
            hienTai = hienTai.getNextException();
        }
        return false;
    }

    private static String chuanTenTep(String tenTep) {
        return tenTep == null || tenTep.isBlank() ? "(không rõ)"
                : tenTep.strip();
    }

    private static String noiDungNhatKy(List<KhoanThuHo> khoan,
            BigDecimal tongTien, String tenTep) {
        String dsKy = khoan.stream()
                .map(KhoanThuHo::ky)
                .distinct()
                .sorted()
                .map(ky -> ky.format(DINH_DANG_KY))
                .collect(Collectors.joining(", "));
        String nd = "Nhập " + khoan.size() + " khoản tiền điện, nước, "
                + "internet, tổng " + SoTien.dinhDangDong(tongTien)
                + " từ tệp " + tenTep + " (tháng " + dsKy + ")";
        return catChuoi(nd, NOI_DUNG_TOI_DA);
    }

    private static String catChuoi(String chuoi, int toiDa) {
        if (chuoi.length() <= toiDa) {
            return chuoi;
        }
        return chuoi.substring(0, toiDa - 1) + "…";
    }

    private static void hoanTac(Connection kn, Throwable loi) {
        try {
            kn.rollback();
        } catch (SQLException loiHoanTac) {
            loi.addSuppressed(loiHoanTac);
        }
    }
}
