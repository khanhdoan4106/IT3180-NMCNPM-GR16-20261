package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.math.BigDecimal;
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
