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
import com.bluemoon.util.Ngay;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử tích hợp MySQL cho quản lý phương tiện (US-024). */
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
    void themTimKiemVaChanTrungBienSoDangGui() throws SQLException {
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
        assertTrue(coDoiTuongNhatKy("THEM_PHUONG_TIEN", "29B112345"));
    }

    @Test
    void capNhatNgungGuiKhongXoaVaDangKyLaiBienSo() throws SQLException {
        int id = ptDao.them(new PhuongTien(0, hoAId, null,
                LoaiPhuongTien.XE_MAY, "29B112345", NGAY_DAU, null), quanTri);

        PhuongTien moi = new PhuongTien(id, hoAId, null,
                LoaiPhuongTien.O_TO, "30A55555",
                NGAY_DAU.plusDays(2), null);
        assertTrue(ptDao.capNhat(moi, quanTri));
        assertFalse(ptDao.capNhat(moi, quanTri));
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
        assertTrue(noiDungNhatKy("SUA_PHUONG_TIEN")
                .contains("29B112345 thành 30A55555"));
        assertTrue(noiDungNhatKy("NGUNG_PHUONG_TIEN")
                .contains("Ngừng gửi từ ngày "
                        + Ngay.dinhDang(NGAY_DAU.plusDays(10))));
        assertTrue(noiDungNhatKy("SUA_PHUONG_TIEN").contains(
                Ngay.dinhDang(NGAY_DAU) + " thành "
                        + Ngay.dinhDang(NGAY_DAU.plusDays(2))));
        assertTrue(noiDungNhatKy("THEM_PHUONG_TIEN").contains(
                Ngay.dinhDang(NGAY_DAU.plusDays(12))));
        // Đối tượng ghi mã căn hộ, không ghi số thứ tự của hộ trong CSDL.
        for (String thaoTac : List.of("THEM_PHUONG_TIEN",
                "SUA_PHUONG_TIEN", "NGUNG_PHUONG_TIEN")) {
            assertTrue(coDoiTuongNhatKy(thaoTac, "(hộ A0601)"), thaoTac);
        }
    }

    @Test
    void danhSachTinhPhiLayXeGiaoVoiThangTheoHaiMocNgay() {
        int batDauTrongThang = ptDao.them(new PhuongTien(0, hoAId, null,
                LoaiPhuongTien.XE_MAY, "29B111111",
                LocalDate.of(2026, 11, 30), null), quanTri);
        int ngungTrongThang = ptDao.them(new PhuongTien(0, hoAId, null,
                LoaiPhuongTien.O_TO, "30A11111",
                LocalDate.of(2026, 10, 1), null), quanTri);
        ptDao.ngungGui(ngungTrongThang, LocalDate.of(2026, 11, 1), quanTri);
        int ngungTruocThang = ptDao.them(new PhuongTien(0, hoBId, null,
                LoaiPhuongTien.XE_MAY, "29B222222",
                LocalDate.of(2026, 10, 1), null), quanTri);
        ptDao.ngungGui(ngungTruocThang, LocalDate.of(2026, 10, 31), quanTri);
        ptDao.them(new PhuongTien(0, hoBId, null, LoaiPhuongTien.O_TO,
                "30A22222", LocalDate.of(2026, 12, 1), null), quanTri);

        List<PhuongTien> xeTinhPhi = ptDao.danhSachTinhPhi(
                YearMonth.of(2026, 11));

        assertEquals(2, xeTinhPhi.size());
        assertTrue(xeTinhPhi.stream()
                .anyMatch(x -> x.id() == batDauTrongThang));
        assertTrue(xeTinhPhi.stream()
                .anyMatch(x -> x.id() == ngungTrongThang));
        assertFalse(xeTinhPhi.stream()
                .anyMatch(x -> x.id() == ngungTruocThang));
    }

    @Test
    void ghiNhatKyThatBaiThiGiaoDichDangKyBiHoanTac() {
        NhatKyDao loiNhatKy = new NhatKyDao() {
            @Override
            public void ghi(Connection ketNoi, int taiKhoanId,
                    com.bluemoon.model.ThaoTac thaoTac, String doiTuong,
                    String noiDung) throws SQLException {
                throw new SQLException("Lỗi ghi nhật ký kiểm thử");
            }

            @Override
            public List<com.bluemoon.model.NhatKy> danhSachMoiNhat(
                    int gioiHan) {
                return List.of();
            }
        };
        PhuongTienDaoJdbc daoLoiNhatKy =
                new PhuongTienDaoJdbc(nguon, loiNhatKy);

        assertThrows(LoiCsdl.class, () -> daoLoiNhatKy.them(
                new PhuongTien(0, hoAId, null, LoaiPhuongTien.XE_MAY,
                        "29B999999", NGAY_DAU, null),
                quanTri));
        assertTrue(ptDao.timKiem("29B999999").isEmpty());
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

    private String noiDungNhatKy(String thaoTac) throws SQLException {
        String sql = "SELECT noi_dung FROM nhat_ky WHERE thao_tac = ? "
                + "ORDER BY id DESC LIMIT 1";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setString(1, thaoTac);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getString(1);
            }
        }
    }

    private boolean coDoiTuongNhatKy(String thaoTac, String phanDoiTuong)
            throws SQLException {
        String sql = "SELECT 1 FROM nhat_ky WHERE thao_tac = ? "
                + "AND doi_tuong LIKE ? LIMIT 1";
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(sql)) {
            ps.setString(1, thaoTac);
            ps.setString(2, "%" + phanDoiTuong + "%");
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static PhuongTien xe(int hoId, String bienSo, LocalDate tu) {
        return new PhuongTien(0, hoId, null, LoaiPhuongTien.XE_MAY, bienSo,
                tu, null);
    }

    /** Kiểm lại trong giao dịch lưu, không chỉ dựa vào màn hình. */
    @Test
    void xeConGuiOHoKhacThiDaoCungTuChoi() throws SQLException {
        int id = ptDao.them(xe(hoAId, "29B112345", NGAY_DAU), quanTri);
        LocalDate ngung = NGAY_DAU.plusDays(10);
        ptDao.ngungGui(id, ngung, quanTri);
        String cau = "Biển số 29B112345 còn gửi ở căn hộ A0601 đến hết ngày "
                + "11/12/2026.";

        assertEquals(cau, assertThrows(IllegalArgumentException.class,
                () -> ptDao.them(xe(hoBId, "29B112345", ngung.minusDays(1)),
                        quanTri)).getMessage());
        int khac = ptDao.them(xe(hoBId, "30A55555", ngung.minusDays(1)),
                quanTri);
        assertEquals(cau, assertThrows(IllegalArgumentException.class,
                () -> ptDao.capNhat(new PhuongTien(khac, hoBId, null,
                        LoaiPhuongTien.XE_MAY, "29B112345",
                        ngung.minusDays(1), null), quanTri)).getMessage());
        assertEquals(1, ptDao.timKiem("29B112345").size());

        ptDao.them(xe(hoAId, "29B112345", ngung.minusDays(1)), quanTri);
        assertEquals(2, ptDao.timKiem("29B112345").size());
    }

    @Test
    void batDauDungNgayNgungOHoKhacThiDuoc() {
        int id = ptDao.them(xe(hoAId, "29B112345", NGAY_DAU), quanTri);
        ptDao.ngungGui(id, NGAY_DAU.plusDays(10), quanTri);
        assertTrue(ptDao.them(xe(hoBId, "29B112345", NGAY_DAU.plusDays(10)),
                quanTri) > 0);
    }

    /** Mất trả lời lúc commit rồi bấm lưu lại: ràng buộc chặn dòng thứ 2. */
    @Test
    void matKetNoiLucLuuRoiLuuLaiKhongGhiTrungXe() {
        NguonDutMang mang = new NguonDutMang(nguon);
        PhuongTienDaoJdbc dao = new PhuongTienDaoJdbc(mang);
        mang.dut(NguonDutMang.Luc.SAU_COMMIT, 0);

        assertThrows(LoiCsdl.class,
                () -> dao.them(xe(hoAId, "29B112345", NGAY_DAU), quanTri));
        assertThrows(LoiCsdl.class,
                () -> dao.them(xe(hoAId, "29B112345", NGAY_DAU), quanTri));
        assertEquals(1, ptDao.timKiem("29B112345").size());
    }
}
