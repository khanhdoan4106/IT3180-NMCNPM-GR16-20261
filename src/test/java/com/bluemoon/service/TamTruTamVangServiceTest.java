package com.bluemoon.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.TamTruTamVangDao;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauKhaiBao;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TamTruTamVangServiceTest {

    private static final NguoiDung QUAN_TRI = new NguoiDung(
            1, "admin", "Quản trị viên", VaiTro.QUAN_TRI);

    private static final LocalDate NGAY_SINH = LocalDate.of(1990, 5, 10);

    private LoaiCuTru loaiCuTru = LoaiCuTru.TAM_TRU;
    private boolean chongNgay;
    private YeuCauKhaiBao daLuu;
    private YeuCauKhaiBao daSua;

    private final TamTruTamVangDao dao = new TamTruTamVangDao() {
        @Override
        public List<NguoiTrongHo> layNguoiTrongHo(int hoId) {
            return List.of();
        }

        @Override
        public List<TamTruTamVang> layDanhSachTheoHo(int id) {
            return List.of();
        }

        @Override
        public List<com.bluemoon.model.DotCuTru> layTatCa() {
            return List.of();
        }

        @Override
        public LoaiCuTru layLoaiCuTru(int nhanKhauId) {
            return loaiCuTru;
        }

        @Override
        public LocalDate layNgaySinh(int nhanKhauId) {
            return NGAY_SINH;
        }

        @Override
        public boolean coDotChongNgay(int nhanKhauId, LocalDate tuNgay,
                LocalDate denNgay) {
            return chongNgay;
        }

        @Override
        public boolean suaKhaiBao(int dotId, YeuCauKhaiBao yc,
                NguoiDung nguoiDung) {
            daSua = yc;
            return true;
        }

        @Override
        public int themKhaiBao(YeuCauKhaiBao yc, NguoiDung nguoiDung) {
            daLuu = yc;
            return 1;
        }
    };

    private final TamTruTamVangService service =
            new TamTruTamVangService(dao);

    @BeforeEach
    void dangNhapQuanTriVien() {
        PhienDangNhap.batDau(QUAN_TRI);
    }

    @AfterEach
    void dangXuat() {
        PhienDangNhap.ketThuc();
    }

    // US-031: sửa đợt tạm trú, tạm vắng

    private static YeuCauKhaiBao dot(String loai, String soGiay, LocalDate tu,
            LocalDate den, String noiDen) {
        return new YeuCauKhaiBao(1, loai, soGiay, tu, den, "  ", noiDen);
    }

    private String loiKhiSua(YeuCauKhaiBao yc) {
        String loi = org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> service.suaKhaiBao(3, yc)).getMessage();
        org.junit.jupiter.api.Assertions.assertNull(daSua);
        return loi;
    }

    @Test
    void ac094_suaDotChuanHoaRoiGoiDao() {
        service.suaKhaiBao(3, dot("TAM_VANG", " G1 ",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 9),
                " Huế "));

        org.junit.jupiter.api.Assertions.assertEquals("G1", daSua.soGiay());
        org.junit.jupiter.api.Assertions.assertEquals("Huế",
                daSua.diaChiTamVang());
        org.junit.jupiter.api.Assertions.assertNull(daSua.lyDo());
    }

    @Test
    void ac095_thieuNgaySaiThuTuHoacGhiNoiDenChoTamTru() {
        LocalDate ngay = LocalDate.of(2026, 12, 1);
        org.junit.jupiter.api.Assertions.assertEquals(
                "Vui lòng chọn ngày bắt đầu.",
                loiKhiSua(dot("TAM_TRU", null, null, ngay, null)));
        org.junit.jupiter.api.Assertions.assertEquals(
                "Ngày kết thúc không được trước ngày bắt đầu.",
                loiKhiSua(dot("TAM_TRU", null, ngay, ngay.minusDays(1),
                        null)));
        org.junit.jupiter.api.Assertions.assertEquals(
                "Chỉ ghi nơi đến khi khai báo tạm vắng.",
                loiKhiSua(dot("TAM_TRU", null, ngay, ngay, "Huế")));
        org.junit.jupiter.api.Assertions.assertEquals(
                "Số giấy tối đa 30 ký tự.", loiKhiSua(dot("TAM_TRU",
                        "a".repeat(31), ngay, ngay, null)));
        // Đến ngày bằng từ ngày thì lưu được.
        org.junit.jupiter.api.Assertions.assertTrue(
                service.suaKhaiBao(3, dot("TAM_VANG", null, ngay, ngay,
                        null)));
    }

    @Test
    void themKhaiBao_NgayBatDauLonHonNgayKetThuc_BaoLoi() {
        YeuCauKhaiBao yc = new YeuCauKhaiBao(
                1, "TAM_TRU", null,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2),
                null, null);
        Exception loi = assertThrows(
                IllegalArgumentException.class,
                () -> service.themKhaiBao(yc));
        assertEquals(
                "Ngày kết thúc không được trước ngày bắt đầu.",
                loi.getMessage());
    }

    @Test
    void thuQuyKhongDuocThemKhaiBao() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.themKhaiBao(taoYeuCauHopLe()));
    }

    @Test
    void chuaDangNhapKhongDuocThemKhaiBao() {
        PhienDangNhap.ketThuc();
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.themKhaiBao(taoYeuCauHopLe()));
    }

    private YeuCauKhaiBao taoYeuCauHopLe() {
        return new YeuCauKhaiBao(1, "TAM_TRU", null,
                LocalDate.now(), LocalDate.now().plusDays(5),
                "Test", null);
    }

    private void baoLoi(YeuCauKhaiBao yc, String cauBao) {
        Exception loi = assertThrows(IllegalArgumentException.class,
                () -> service.themKhaiBao(yc));
        assertEquals(cauBao, loi.getMessage());
        assertNull(daLuu);
    }

    private static YeuCauKhaiBao tamVang(LocalDate tu, LocalDate den) {
        return new YeuCauKhaiBao(1, "TAM_VANG", null, tu, den,
                "Công tác", "Đà Nẵng");
    }

    @Test
    void thieuNgayBatDau_BaoLoi() {
        baoLoi(new YeuCauKhaiBao(1, "TAM_TRU", null, null,
                LocalDate.now(), null, null), "Vui lòng chọn ngày bắt đầu.");
    }

    @Test
    void thieuNgayKetThuc_BaoLoi() {
        baoLoi(new YeuCauKhaiBao(1, "TAM_TRU", null, LocalDate.now(),
                null, null, null), "Vui lòng chọn ngày kết thúc.");
    }

    @Test
    void tamTruChoNguoiThuongTru_BaoLoi() {
        loaiCuTru = LoaiCuTru.THUONG_TRU;
        baoLoi(taoYeuCauHopLe(),
                "Người thường trú chỉ được khai báo tạm vắng.");
    }

    @Test
    void tamVangChoNguoiTamTru_BaoLoi() {
        baoLoi(tamVang(LocalDate.now(), LocalDate.now().plusDays(3)),
                "Người tạm trú chỉ được khai báo tạm trú.");
    }

    @Test
    void tamVangChoNguoiThuongTru_DuocLuu() {
        loaiCuTru = LoaiCuTru.THUONG_TRU;
        service.themKhaiBao(
                tamVang(LocalDate.now(), LocalDate.now().plusDays(3)));
        assertEquals("TAM_VANG", daLuu.loai());
        assertEquals("Đà Nẵng", daLuu.diaChiTamVang());
    }

    @Test
    void nhanKhauKhongConO_BaoLoi() {
        loaiCuTru = null;
        baoLoi(taoYeuCauHopLe(),
                "Không tìm thấy nhân khẩu đang ở trong hộ.");
    }

    @Test
    void dotChongNgay_BaoLoi() {
        chongNgay = true;
        baoLoi(taoYeuCauHopLe(), TamTruTamVangDao.LOI_CHONG_NGAY);
    }

    @Test
    void thuQuyKhongDuocXemTamTruTamVang() {
        PhienDangNhap.batDau(new NguoiDung(
                2, "thuquy", "Thủ quỹ", VaiTro.THU_QUY));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layNguoiTrongHo(1));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layDanhSachTheoHo(1));
        assertThrows(LoiKhongCoQuyen.class,
                () -> service.layTatCa(LocalDate.now()));
    }

    @Test
    void thieuNgayThiBaoDuoiTungO() {
        LoiNhapLieu loi = assertThrows(LoiNhapLieu.class,
                () -> service.themKhaiBao(new YeuCauKhaiBao(1, "TAM_TRU",
                        null, null, null, null, null)));
        assertEquals("Vui lòng chọn ngày bắt đầu.",
                loi.loiCua(TamTruTamVangService.O.TU_NGAY));
        assertEquals("Vui lòng chọn ngày kết thúc.",
                loi.loiCua(TamTruTamVangService.O.DEN_NGAY));
        assertNull(daLuu);
    }

    @Test
    void dotBatDauTruocNgaySinhBiTuChoiCaKhiThemVaSua() {
        loaiCuTru = LoaiCuTru.THUONG_TRU;
        String cau = "Ngày bắt đầu không được trước ngày sinh của người này.";
        baoLoi(tamVang(NGAY_SINH.minusDays(1), NGAY_SINH.plusDays(9)), cau);
        assertEquals(cau, loiKhiSua(tamVang(NGAY_SINH.minusDays(1),
                NGAY_SINH.plusDays(9))));
        service.themKhaiBao(tamVang(NGAY_SINH, NGAY_SINH.plusDays(9)));
    }

    @Test
    void dotDaiHonNamNamThiHoiLaiChuKhongChan() {
        loaiCuTru = LoaiCuTru.THUONG_TRU;
        LocalDate tu = LocalDate.of(2026, 1, 1);
        assertEquals(List.of(), service.kiemTra(null,
                tamVang(tu, tu.plusYears(5))));
        assertEquals("Đợt từ ngày 01/01/2026 đến ngày 02/01/2031 dài hơn 5 "
                + "năm.", service.kiemTra(null, tamVang(tu,
                        tu.plusYears(5).plusDays(1))).get(0).lyDo());
        // Đang sửa mà giữ nguyên hai ngày thì không hỏi lại.
        TamTruTamVang cu = new TamTruTamVang(3, 1, "A", null, "TAM_VANG",
                null, tu, tu.plusYears(9), null, null);
        assertEquals(List.of(), service.kiemTra(cu,
                tamVang(tu, tu.plusYears(9))));
        assertEquals(1, service.kiemTra(cu,
                tamVang(tu, tu.plusYears(10))).size());
        assertNull(daLuu);
    }

    @Test
    void ghiChuLuuDangUnicodeDungSan() {
        loaiCuTru = LoaiCuTru.THUONG_TRU;
        service.themKhaiBao(new YeuCauKhaiBao(1, "TAM_VANG", null,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 9),
                "Tha\u0306m nha\u0300", " Hue\u0302\u0301 "));
        assertEquals("Thăm nhà", daLuu.lyDo());
        assertEquals("Huế", daLuu.diaChiTamVang());
    }
}
