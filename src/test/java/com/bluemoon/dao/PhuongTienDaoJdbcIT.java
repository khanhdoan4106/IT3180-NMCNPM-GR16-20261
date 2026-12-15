package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.model.VaiTro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử tích hợp MySQL cho quản lý phương tiện (US-024 phần 1). */
class PhuongTienDaoJdbcIT {

    private static final LocalDate NGAY_DAU = LocalDate.of(2026, 12, 1);

    private NguonKetNoi nguon;
    private PhuongTienDaoJdbc ptDao;
    private HoGiaDinhDaoJdbc hoDao;
    private NguoiDung quanTri;
    private int hoAId;
    private int hoBId;

    @BeforeEach
    void dungCsdl() throws Exception {
        CsdlKiemThu.dungLaiBang();
        nguon = CsdlKiemThu.nguonUngDung();
        ptDao = new PhuongTienDaoJdbc(nguon);
        hoDao = new HoGiaDinhDaoJdbc(nguon);
        int tkId = chenTaiKhoan();
        quanTri = new NguoiDung(tkId, "admin", "Quản trị", VaiTro.QUAN_TRI);
        hoAId = chenHo("A0601");
        hoBId = chenHo("A0602");
        chenChuHo(hoAId, "Nguyễn Văn An");
        chenChuHo(hoBId, "Trần Thị Bình");
    }

    @Test
    void themTimKiemVaChanTrungBienSoDangGui() {
        ptDao.them(new PhuongTien(0, hoAId, null, LoaiPhuongTien.XE_MAY,
                "29B112345", NGAY_DAU, null), quanTri);
        ptDao.them(new PhuongTien(0, hoBId, null, LoaiPhuongTien.O_TO,
                "30A88888", NGAY_DAU, null), quanTri);

        List<PhuongTien> tatCa = ptDao.timKiem("");
        assertEquals(2, tatCa.size());
        assertEquals("A0601", tatCa.get(0).maCanHo());
        assertTrue(tatCa.get(0).dangGui());

        assertEquals(1, ptDao.timKiem("29b1-123.45").size());
        assertEquals(1, ptDao.timKiem("a0602").size());

        var trung = ptDao.timDangGuiTheoBienSo("29B112345");
        assertTrue(trung.isPresent());
        assertEquals("A0601", trung.get().maCanHo());

        assertThrows(LoiCsdl.class, () -> ptDao.them(
                new PhuongTien(0, hoBId, null, LoaiPhuongTien.XE_MAY,
                        "29B112345", NGAY_DAU, null),
                quanTri));
    }

    @Test
    void capNhatNgungGuiKhongXoaVaDangKyLaiBienSo() {
        int id = ptDao.them(new PhuongTien(0, hoAId, null,
                LoaiPhuongTien.XE_MAY, "29B112345", NGAY_DAU, null), quanTri);

        ptDao.capNhat(new PhuongTien(id, hoAId, null,
                LoaiPhuongTien.O_TO, "30A55555",
                NGAY_DAU.plusDays(2), null), quanTri);
        assertEquals("30A55555", ptDao.timKiem("A0601").get(0).bienSo());

        assertThrows(IllegalArgumentException.class,
                () -> ptDao.ngungGui(id, NGAY_DAU, quanTri));

        ptDao.ngungGui(id, NGAY_DAU.plusDays(10), quanTri);
        PhuongTien daNgung = ptDao.timKiem("30A55555").get(0);
        assertFalse(daNgung.dangGui());
        assertNotNull(daNgung.ngayNgung());

        assertThrows(IllegalArgumentException.class, () -> ptDao.capNhat(
                new PhuongTien(id, hoAId, null, LoaiPhuongTien.O_TO,
                        "30A66666", NGAY_DAU.plusDays(2), null),
                quanTri));

        int idMoi = ptDao.them(new PhuongTien(0, hoBId, null,
                LoaiPhuongTien.O_TO, "30A55555",
                NGAY_DAU.plusDays(12), null), quanTri);
        assertTrue(idMoi > id);
    }

    @Test
    void hoChuyenDi_TuDongNgungTatCaXeDangGuiVaGhiNhatKy()
            throws SQLException {
        ptDao.them(new PhuongTien(0, hoAId, null, LoaiPhuongTien.XE_MAY,
                "29B111111", NGAY_DAU, null), quanTri);
        ptDao.them(new PhuongTien(0, hoAId, null, LoaiPhuongTien.O_TO,
                "30A22222", NGAY_DAU, null), quanTri);

        hoDao.chuyenDi(hoAId, quanTri);

        List<PhuongTien> xeHoA = ptDao.timKiem("A0601");
        assertEquals(2, xeHoA.size());
        assertTrue(xeHoA.stream().noneMatch(PhuongTien::dangGui));
        assertTrue(ptDao.timDangGuiTheoBienSo("29B111111").isEmpty());

        String noiDungNk = docNhatKyChuyenDi();
        assertTrue(noiDungNk.contains("29B111111"));
        assertTrue(noiDungNk.contains("30A22222"));
    }

    private int chenTaiKhoan() throws SQLException {
        String sql = "INSERT INTO tai_khoan "
                + "(ten_dang_nhap, mat_khau_bam, ho_ten, vai_tro) "
                + "VALUES ('admin', 'hash', 'Quản trị', 'QUAN_TRI')";
        return chenLayId(sql);
    }

    private int chenHo(String maCanHo) throws SQLException {
        String sql = "INSERT INTO ho_gia_dinh "
                + "(ma_can_ho, loai_can_ho, tang, dien_tich, ngay_chuyen_den) "
                + "VALUES (?, 'CAN_HO', 6, 75.00, '2026-01-01')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, maCanHo);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void chenChuHo(int hoId, String hoTen) throws SQLException {
        String sql = "INSERT INTO nhan_khau "
                + "(ho_id, ho_ten, ngay_sinh, gioi_tinh, quan_he) "
                + "VALUES (?, ?, '1990-01-01', 'NAM', 'CHU_HO')";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setInt(1, hoId);
            ps.setString(2, hoTen);
            ps.executeUpdate();
        }
    }

    private int chenLayId(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private String docNhatKyChuyenDi() throws SQLException {
        String sql = "SELECT noi_dung FROM nhat_ky "
                + "WHERE thao_tac = 'HO_CHUYEN_DI' ORDER BY id DESC LIMIT 1";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            assertTrue(rs.next());
            return rs.getString(1);
        }
    }
}