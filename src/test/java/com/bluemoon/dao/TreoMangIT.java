package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.dao.CauNoiTreo.Treo;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Mạng treo lúc lưu trên MySQL thật: thao tác kết thúc sau thời gian chờ,
 * không ghi nửa chừng, làm lại không ghi trùng.
 */
@Timeout(60)
class TreoMangIT {

    private static final YearMonth THANG = YearMonth.now();

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private CauNoiTreo cau;
    private NguoiDung quanTri;
    private int hoId;

    @BeforeEach
    void datLai() throws Exception {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        PhienKiemThu.batDau(quanTri);
        PhienKiemThu.quenPhieuChuaRo();
        hoId = new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo(
                "A-101", LoaiCanHo.CAN_HO, 1, new BigDecimal("70.00"), null,
                THANG.atDay(1), "Nguyễn Văn A", LocalDate.of(1980, 1, 1),
                "NAM", "001090000001"), quanTri);
        chay("INSERT INTO khoan_phi (ten, loai, cach_tinh, don_gia, tu_ngay) "
                + "VALUES ('Phí dịch vụ', 'BAT_BUOC', 'THEO_DIEN_TICH', "
                + "5000, '2026-01-01')");
        cau = new CauNoiTreo();
    }

    @AfterEach
    void dong() throws Exception {
        cau.close();
        PhienKiemThu.quenPhieuChuaRo();
    }

    @Test
    void chotTreoTruocCommitThiKhongGhiGiVaChotLaiDuoc() throws Exception {
        ChotCongNoService chot = chotCongNo(cau.nguon());
        cau.treo(Treo.TRUOC_COMMIT);

        assertThrows(LoiCsdl.class, () -> chot.chot(THANG));

        choMayChuHoanTac();
        assertEquals(0, dem("SELECT COUNT(*) FROM dot_thu"));
        assertEquals(0, dem("SELECT COUNT(*) FROM phai_nop"));
        assertEquals(1, chot.chot(THANG).soKhoanTaoMoi());
    }

    @Test
    void chotTreoSauCommitThiChotLaiKhongTaoTrung() throws SQLException {
        ChotCongNoService chot = chotCongNo(cau.nguon());
        cau.treo(Treo.SAU_COMMIT);

        assertThrows(LoiCsdl.class, () -> chot.chot(THANG));

        assertEquals(0, chot.chot(THANG).soKhoanTaoMoi());
        assertEquals(1, dem("SELECT COUNT(*) FROM dot_thu"));
        assertEquals(1, dem("SELECT COUNT(*) FROM phai_nop"));
        assertEquals(1, nhatKy("CHOT_CONG_NO"));
    }

    @Test
    void suaTienTreoTruocCommitThiGiuSoCuVaSuaLaiDuoc() throws Exception {
        PhaiNop muc = daChot();
        ChotCongNoService chot = chotCongNo(cau.nguon());
        cau.treo(Treo.TRUOC_COMMIT);

        assertThrows(LoiCsdl.class, () -> chot.suaSoTien(muc.id(),
                new BigDecimal("100000"), "Miễn giảm"));

        choMayChuHoanTac();
        assertEquals(350000, dem("SELECT so_tien FROM phai_nop"));
        assertEquals(0, nhatKy("SUA_SO_TIEN_PHAI_NOP"));
        chot.suaSoTien(muc.id(), new BigDecimal("100000"), "Miễn giảm");
        assertEquals(100000, dem("SELECT so_tien FROM phai_nop"));
    }

    @Test
    void suaTienTreoSauCommitThiLamLaiKhongGhiThem() throws SQLException {
        PhaiNop muc = daChot();
        ChotCongNoService chot = chotCongNo(cau.nguon());
        cau.treo(Treo.SAU_COMMIT);

        assertThrows(LoiCsdl.class, () -> chot.suaSoTien(muc.id(),
                new BigDecimal("100000"), "Miễn giảm"));
        chot.suaSoTien(muc.id(), new BigDecimal("100000"), "Miễn giảm");

        assertEquals(100000, dem("SELECT so_tien FROM phai_nop"));
        assertEquals(1, nhatKy("SUA_SO_TIEN_PHAI_NOP"));
    }

    @Test
    void huyPhieuTreoTruocCommitThiPhieuConVaHuyLaiDuoc() throws Exception {
        PhieuThu phieu = lapPhieu(new PhieuThuDaoJdbc(nguon), daChot());
        PhieuThuService service =
                new PhieuThuService(new PhieuThuDaoJdbc(cau.nguon()));
        cau.treo(Treo.TRUOC_COMMIT);

        assertThrows(LoiCsdl.class,
                () -> service.huyPhieu(phieu.id(), "Thu nhầm"));

        choMayChuHoanTac();
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu WHERE da_huy"));
        assertEquals(0, nhatKy("HUY_PHIEU_THU"));
        assertEquals(phieu.soBienLai(),
                service.huyPhieu(phieu.id(), "Thu nhầm"));
    }

    @Test
    void huyPhieuTreoSauCommitThiHuyMotLan() throws SQLException {
        PhieuThu phieu = lapPhieu(new PhieuThuDaoJdbc(nguon), daChot());
        PhieuThuService service =
                new PhieuThuService(new PhieuThuDaoJdbc(cau.nguon()));
        cau.treo(Treo.SAU_COMMIT);

        assertThrows(LoiCsdl.class,
                () -> service.huyPhieu(phieu.id(), "Thu nhầm"));
        assertThrows(RuntimeException.class,
                () -> service.huyPhieu(phieu.id(), "Thu nhầm"));

        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu WHERE da_huy"));
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet "
                + "WHERE con_hieu_luc"));
        assertEquals(1, nhatKy("HUY_PHIEU_THU"));
    }

    /** Hết giờ lúc commit phiếu thu: kiểm lại thấy đã lưu, không ghi trùng. */
    @Test
    void lapPhieuTreoSauCommitThiNhanRaPhieuDaLuu() throws SQLException {
        PhaiNop muc = daChot();
        cau.treo(Treo.SAU_COMMIT);

        PhieuThu phieu = lapPhieu(new PhieuThuDaoJdbc(cau.nguon()), muc);

        assertEquals(1, phieu.so());
        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu"));
    }

    /** Máy khác giữ khóa: báo sau 10 giây, không chờ 50 giây mặc định. */
    @Test
    void mayKhacGiuKhoaThiBaoDangXuLy() throws SQLException {
        PhaiNop muc = daChot();
        try (Connection khac = nguon.moKetNoi();
                Statement st = khac.createStatement()) {
            khac.setAutoCommit(false);
            st.executeQuery("SELECT id FROM ho_gia_dinh FOR UPDATE").close();
            long luc = System.nanoTime();

            assertEquals(LoaiLoiCsdl.DANG_BAN.thongDiep(), assertThrows(
                    LoiCsdl.class, () -> lapPhieu(
                            new PhieuThuDaoJdbc(nguon), muc)).getMessage());

            assertTrue(System.nanoTime() - luc < 15_000_000_000L);
            khac.rollback();
        }
        assertEquals(1, lapPhieu(new PhieuThuDaoJdbc(nguon), muc).so());
    }

    /** Kết nối treo đã đóng ở máy trạm; chờ máy chủ bỏ giao dịch dở. */
    private void choMayChuHoanTac() throws Exception {
        try (Connection kn = nguon.moKetNoi();
                Statement st = kn.createStatement()) {
            kn.setAutoCommit(false);
            st.executeQuery("SELECT id FROM ho_gia_dinh FOR UPDATE").close();
            st.executeQuery("SELECT id FROM phai_nop FOR UPDATE").close();
            st.executeQuery("SELECT id FROM dot_thu FOR UPDATE").close();
            kn.rollback();
        }
    }

    private PhaiNop daChot() {
        ChotCongNoService chot = chotCongNo(nguon);
        chot.chot(THANG);
        return chot.danhSachPhaiNop(THANG).get(0);
    }

    private static ChotCongNoService chotCongNo(NguonKetNoi qua) {
        return new ChotCongNoService(new HoGiaDinhDaoJdbc(qua),
                new KhoanPhiDaoJdbc(qua), new PhuongTienDaoJdbc(qua),
                new DotThuDaoJdbc(qua), new PhaiNopDaoJdbc(qua));
    }

    private PhieuThu lapPhieu(PhieuThuDaoJdbc dao, PhaiNop muc) {
        return dao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.khoanPhaiNop(muc.khoanPhiId(), muc.id(),
                        muc.soTien())), HinhThucThanhToan.TIEN_MAT, null,
                null), quanTri);
    }

    private int nhatKy(String thaoTac) throws SQLException {
        return dem("SELECT COUNT(*) FROM nhat_ky WHERE thao_tac = '"
                + thaoTac + "'");
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement st = kn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void chay(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement st = kn.createStatement()) {
            st.executeUpdate(sql);
        }
    }
}
