package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Kiểm thử tích hợp US-027 trên MySQL thật (mvn verify -Pmysql). */
class BienDongNhanKhauDaoJdbcIT {

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final BienDongNhanKhauDaoJdbc bienDongDao =
            new BienDongNhanKhauDaoJdbc(nguon);
    private final HoGiaDinhDaoJdbc hoDao = new HoGiaDinhDaoJdbc(nguon);
    private final NhanKhauDaoJdbc nkDao = new NhanKhauDaoJdbc(nguon);
    private final TamTruTamVangDaoJdbc tttvDao =
            new TamTruTamVangDaoJdbc(nguon);

    private NguoiDung admin;

    @BeforeEach
    void datLaiCsdl() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        int id = themTaiKhoanAdmin();
        admin = new NguoiDung(id, "admin", "Quản trị", VaiTro.QUAN_TRI);
    }

    @Test
    void themHoVaNhanKhauVaTamVang_GhiDuLichSuMoiNhatTruoc() {
        int hoId = hoDao.themHoGiaDinh(new YeuCauThemHo(
                "A101", LoaiCanHo.CAN_HO, 1, new BigDecimal("70.00"),
                "0901234567", LocalDate.of(2026, 1, 10),
                "Nguyễn Văn A", LocalDate.of(1990, 1, 1), "NAM",
                "001090000001"), admin);

        int nkId = nkDao.themNhanKhau(new YeuCauThemNhanKhau(
                hoId, "Trần Thị B", LocalDate.of(1992, 5, 5), "NU",
                "VO_CHONG", "001092000002", null, null, null,
                LoaiCuTru.THUONG_TRU, null, null, null), admin);

        tttvDao.themKhaiBao(new YeuCauKhaiBao(
                nkId, "TAM_VANG", "TV01",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10),
                "Công tác", "Đà Nẵng"), admin);

        List<BienDongNhanKhau> ds = bienDongDao.layTheoHo(hoId);
        assertEquals(3, ds.size());
        // AC-079: mới nhất trước (ngày 2026-12-01 lên đầu)
        assertEquals(LoaiBienDong.TAM_VANG, ds.get(0).loai());
        assertTrue(ds.get(0).ghiChu().contains("01/12/2026"));
        assertTrue(ds.get(0).ghiChu().contains("10/12/2026"));
        assertEquals("admin", ds.get(0).nguoiGhi());
    }

    @Test
    void loiGhiNhatKy_RollbackKhongDeLaiLichSuBienDong() {
        NhatKyDao nhatKyLoi = new NhatKyDao() {
            @Override
            public void ghi(Connection kn, int tkId,
                    com.bluemoon.model.ThaoTac tt, String dt, String nd)
                    throws SQLException {
                throw new SQLException("Giả lập lỗi ghi nhật ký");
            }

            @Override
            public List<com.bluemoon.model.NhatKy> danhSachMoiNhat(int gh) {
                return List.of();
            }
        };
        HoGiaDinhDaoJdbc hoDaoLoi = new HoGiaDinhDaoJdbc(nguon, nhatKyLoi);

        assertThrows(LoiCsdl.class, () -> hoDaoLoi.themHoGiaDinh(
                new YeuCauThemHo(
                        "A102", LoaiCanHo.CAN_HO, 1, new BigDecimal("65.00"),
                        "0909999999", LocalDate.of(2026, 2, 1),
                        "Lê Văn C", LocalDate.of(1988, 2, 2), "NAM",
                        "001088000003"), admin));

        assertEquals(0, bienDongDao.layTheoHo(1).size());
    }

    private int themTaiKhoanAdmin() throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(
                        "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_bam, "
                        + "ho_ten, vai_tro) VALUES "
                        + "('admin', 'hash', 'Quản trị', 'QUAN_TRI')",
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.executeUpdate();
            try (ResultSet kq = ps.getGeneratedKeys()) {
                kq.next();
                return kq.getInt(1);
            }
        }
    }
}