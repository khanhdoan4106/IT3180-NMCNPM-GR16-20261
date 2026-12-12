package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TaiKhoanMoi;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Giả định 17 trên MySQL thật: tài khoản bị khóa hoặc bị đổi vai trò khi
 * đang mở màn hình thì không ghi được gì.
 */
class KhoaTaiKhoanChanGhiIT {

    private static final LocalDate HOM_NAY = LocalDate.now();

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final PhieuThuDaoJdbc phieuThuDao = new PhieuThuDaoJdbc(nguon);
    private NguoiDung nguoiDung;
    private int hoId;
    private int quyId;

    @BeforeEach
    void datLai() throws SQLException, IOException {
        CsdlKiemThu.dungLaiBang();
        nguoiDung = CsdlKiemThu.taoQuanTriVien(nguon);
        hoId = new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(
                yeuCauThemHo("A-101", "001090000001"), nguoiDung);
        chay("INSERT INTO khoan_phi (ten, loai, cach_tinh, tu_ngay, den_ngay)"
                + " VALUES ('Quỹ khuyến học', 'TU_NGUYEN', 'KHONG_CO_DINH', '"
                + HOM_NAY + "', '" + HOM_NAY.plusDays(30) + "')");
        quyId = dem("SELECT id FROM khoan_phi");
    }

    @Test
    void biKhoaGiuaChungThiKhongLuuDuocDongGop() throws SQLException {
        int nhatKyTruoc = dem("SELECT COUNT(*) FROM nhat_ky");
        chay("UPDATE tai_khoan SET hoat_dong = FALSE");

        LoiTaiKhoanHetQuyen loi = assertThrows(LoiTaiKhoanHetQuyen.class,
                this::lapPhieu);

        assertEquals(LoiTaiKhoanHetQuyen.CAU_BAO, loi.getMessage());
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu"));
        assertEquals(0, dem("SELECT COUNT(*) FROM phieu_thu_chi_tiet"));
        assertEquals(0, dem("SELECT COUNT(*) FROM bo_dem_bien_lai"));
        assertEquals(nhatKyTruoc, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    @Test
    void moKhoaLaiThiLuuDuoc() throws SQLException {
        chay("UPDATE tai_khoan SET hoat_dong = FALSE");
        assertThrows(LoiTaiKhoanHetQuyen.class, this::lapPhieu);
        chay("UPDATE tai_khoan SET hoat_dong = TRUE");

        lapPhieu();

        assertEquals(1, dem("SELECT COUNT(*) FROM phieu_thu"));
        assertEquals(1, dem("SELECT so FROM phieu_thu"));
    }

    @Test
    void biDoiVaiTroThiKhongThemDuocHo() throws SQLException {
        chay("UPDATE tai_khoan SET vai_tro = 'THU_QUY'");

        assertThrows(LoiTaiKhoanHetQuyen.class,
                () -> new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(
                        yeuCauThemHo("A-102", "001090000002"), nguoiDung));

        assertEquals(1, dem("SELECT COUNT(*) FROM ho_gia_dinh"));
        assertEquals(1, dem("SELECT COUNT(*) FROM nhan_khau"));
    }

    @Test
    void biDoiVaiTroThiKhongSuaDuocHo() throws SQLException {
        chay("UPDATE tai_khoan SET vai_tro = 'THU_QUY'");

        assertThrows(LoiTaiKhoanHetQuyen.class,
                () -> new HoGiaDinhDaoJdbc(nguon).suaHo(new YeuCauSuaHo(
                        hoId, LoaiCanHo.CAN_HO, 9, BigDecimal.TEN, null,
                        HOM_NAY), nguoiDung));

        assertEquals(1, dem("SELECT tang FROM ho_gia_dinh"));
    }

    @Test
    void biKhoaThiKhongTaoDuocTaiKhoan() throws SQLException {
        chay("UPDATE tai_khoan SET hoat_dong = FALSE");

        assertThrows(LoiTaiKhoanHetQuyen.class,
                () -> new TaiKhoanDaoJdbc(nguon).them(
                        new TaiKhoanMoi("moi", "Người mới",
                                VaiTro.THU_QUY, "bam"), nguoiDung));

        assertEquals(1, dem("SELECT COUNT(*) FROM tai_khoan"));
    }

    /** Chốt không có khoản mới thì không ghi nhật ký, vẫn phải chặn. */
    @Test
    void biKhoaThiKhongTaoDuocDotThuTrong() throws SQLException {
        chay("UPDATE tai_khoan SET hoat_dong = FALSE");

        assertThrows(LoiTaiKhoanHetQuyen.class,
                () -> new PhaiNopDaoJdbc(nguon).ghiChot(
                        HOM_NAY.withDayOfMonth(1), List.of(), nguoiDung,
                        "Công nợ", ketQua -> ""));

        assertEquals(0, dem("SELECT COUNT(*) FROM dot_thu"));
    }

    @Test
    void ghiBangMaTaiKhoanCungChanTaiKhoanBiKhoa() throws SQLException {
        int nhatKyTruoc = dem("SELECT COUNT(*) FROM nhat_ky");
        chay("UPDATE tai_khoan SET hoat_dong = FALSE");
        try (Connection kn = nguon.moKetNoi()) {
            assertThrows(LoiTaiKhoanHetQuyen.class,
                    () -> new NhatKyDaoJdbc(nguon).ghi(kn, nguoiDung.id(),
                            ThaoTac.THEM_HO, "Hộ A-103", null));
        }
        assertEquals(nhatKyTruoc, dem("SELECT COUNT(*) FROM nhat_ky"));
    }

    private void lapPhieu() {
        phieuThuDao.lapPhieu(new YeuCauLapPhieu(hoId, List.of(
                DongPhieuThu.dongGop(quyId, new BigDecimal("50000"))),
                HinhThucThanhToan.TIEN_MAT, null, null), nguoiDung);
    }

    private static YeuCauThemHo yeuCauThemHo(String ma, String cccd) {
        return new YeuCauThemHo(ma, LoaiCanHo.CAN_HO, 1,
                new BigDecimal("70.00"), null, HOM_NAY, "Nguyễn Văn A",
                HOM_NAY.minusYears(40), "NAM", cccd);
    }

    private void chay(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate(sql);
        }
    }

    private int dem(String sql) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement();
                ResultSet kq = lenh.executeQuery(sql)) {
            kq.next();
            return kq.getInt(1);
        }
    }
}
