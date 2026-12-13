package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Danh sách tạm vắng chỉ gồm người đang ở thuộc hộ đang ở (giả định 36). */
class BaoCaoNhanKhauDaoJdbcIT {

    private static final LocalDate HOM_NAY = LocalDate.now();

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final BaoCaoNhanKhauDaoJdbc dao =
            new BaoCaoNhanKhauDaoJdbc(nguon);
    private final HoGiaDinhDaoJdbc hoDao = new HoGiaDinhDaoJdbc(nguon);
    private final NhanKhauDaoJdbc nkDao = new NhanKhauDaoJdbc(nguon);
    private final TamTruTamVangDaoJdbc khaiBaoDao =
            new TamTruTamVangDaoJdbc(nguon);
    private NguoiDung quanTri;

    @BeforeEach
    void datLaiCsdl() throws Exception {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
    }

    @Test
    void nguoiDangOCoDotTamVangThiCoTrongDanhSach() {
        int hoId = themHo("A-101", "001090000001");
        int nkId = themThanhVien(hoId, "Trần Thị B", "001092000002");
        ghiTamVang(nkId);

        List<DongBaoCaoNhanKhau> ds = dao.layDanhSachTamVang(HOM_NAY);

        assertEquals(1, ds.size());
        assertEquals("Trần Thị B", ds.get(0).hoTen());
        assertEquals("A-101", ds.get(0).maCanHo());
    }

    @Test
    void nguoiDaChuyenDiKhongCoTrongDanhSach() {
        int hoId = themHo("A-102", "001090000003");
        int nkId = themThanhVien(hoId, "Lê Văn C", "001092000004");
        ghiTamVang(nkId);

        nkDao.chuyenDi(nkId, quanTri);

        assertTrue(dao.layDanhSachTamVang(HOM_NAY).isEmpty());
    }

    @Test
    void hoDaChuyenDiKhongCoTrongDanhSach() {
        int hoId = themHo("A-103", "001090000005");
        int nkId = themThanhVien(hoId, "Phạm Văn D", "001092000006");
        ghiTamVang(nkId);

        hoDao.chuyenDi(hoId, quanTri);

        assertTrue(dao.layDanhSachTamVang(HOM_NAY).isEmpty());
    }

    @Test
    void ac098_tamTruCoNoiThuongTruSoGiayVaDungThoiHan()
            throws Exception {
        int hoId = themHo("A-104", "001090000007");
        int nkId = themTamTru(hoId, "Đỗ Thị E", "001092000008");
        ghiSoGiay(nkId);

        List<DongBaoCaoNhanKhau> ds = dao.layDanhSachTamTru(HOM_NAY);

        assertEquals(1, ds.size());
        assertEquals("Nam Định", ds.get(0).noiThuongTru());
        assertEquals("TT-7", ds.get(0).soGiay());
        assertEquals("A-104", ds.get(0).maCanHo());
        assertEquals(1, dao.layDanhSachTamTru(HOM_NAY.minusDays(2)).size());
        assertEquals(1, dao.layDanhSachTamTru(HOM_NAY.plusDays(5)).size());
        assertTrue(dao.layDanhSachTamTru(HOM_NAY.minusDays(3)).isEmpty());
        assertTrue(dao.layDanhSachTamTru(HOM_NAY.plusDays(6)).isEmpty());
        assertTrue(dao.layDanhSachTamVang(HOM_NAY).isEmpty());
    }

    @Test
    void ac098_tamTruCuaNguoiHoDaChuyenDiKhongCoTrongDanhSach() {
        int hoId = themHo("A-105", "001090000009");
        int nkId = themTamTru(hoId, "Vũ Văn G", "001092000010");
        nkDao.chuyenDi(nkId, quanTri);

        assertTrue(dao.layDanhSachTamTru(HOM_NAY).isEmpty());
    }

    /** Thêm người tạm trú; hệ thống tự ghi đợt tạm trú kèm theo. */
    private int themTamTru(int hoId, String ten, String cccd) {
        return nkDao.themNhanKhau(new YeuCauThemNhanKhau(hoId, ten,
                HOM_NAY.minusYears(25), "NU", "KHAC", cccd, null, null,
                null, LoaiCuTru.TAM_TRU, "Nam Định", HOM_NAY.minusDays(2),
                HOM_NAY.plusDays(5)), quanTri);
    }

    private void ghiSoGiay(int nhanKhauId) throws Exception {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            lenh.executeUpdate("UPDATE tam_tru_tam_vang SET so_giay = 'TT-7' "
                    + "WHERE nhan_khau_id = " + nhanKhauId);
        }
    }

    private int themHo(String maCanHo, String cccd) {
        return hoDao.themHoGiaDinh(new YeuCauThemHo(maCanHo,
                LoaiCanHo.CAN_HO, 2, new BigDecimal("70.00"), "0912345678",
                HOM_NAY.minusDays(30), "Nguyễn Văn A",
                HOM_NAY.minusYears(40), "NAM", cccd), quanTri);
    }

    private int themThanhVien(int hoId, String ten, String cccd) {
        return nkDao.themNhanKhau(new YeuCauThemNhanKhau(hoId, ten,
                HOM_NAY.minusYears(35), "NU", "VO_CHONG", cccd,
                null, null, null), quanTri);
    }

    private void ghiTamVang(int nhanKhauId) {
        khaiBaoDao.themKhaiBao(new YeuCauKhaiBao(nhanKhauId, "TAM_VANG",
                null, HOM_NAY.minusDays(2), HOM_NAY.plusDays(5),
                "Công tác", "Đà Nẵng"), quanTri);
    }
}
