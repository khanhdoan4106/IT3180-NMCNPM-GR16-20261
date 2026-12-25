package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.DongTepThuHo;
import com.bluemoon.model.KhoanThuHo;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.model.LoaiDichVuThuHo;
import com.bluemoon.service.ThuHoService.KetQuaXemTruoc;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Kiểm thử các hàm định dạng hiển thị của {@link NhapThuHoController}. */
class NhapThuHoControllerTest {

    @Test
    void dinhDangSoTien_DocDuocThiCoDauChamSaiThiGiuNguyen() {
        DongTepThuHo hopLe = new DongTepThuHo(
                2, "A0601", "DIEN", "12/2026", "452000", List.of());
        DongTepThuHo sai = new DongTepThuHo(
                7, "PH01", "NUOC", "12/2026", "1.250.000",
                List.of("Sai định dạng"));

        assertEquals("452.000 đ",
                NhapThuHoController.dinhDangSoTienHienThi(hopLe));
        assertEquals("1.250.000",
                NhapThuHoController.dinhDangSoTienHienThi(sai));
        assertEquals("180.000 đ", tienDongLoi("180000"),
                "dòng sai mã căn hộ, số tiền vẫn đọc được");
        for (String chu : List.of("12abc", "-5000", "1e6", "12,5", "")) {
            assertEquals(chu, tienDongLoi(chu));
        }
        assertEquals("", tienDongLoi(null));
    }

    private static String tienDongLoi(String soTien) {
        return NhapThuHoController.dinhDangSoTienHienThi(new DongTepThuHo(
                3, "A9999", "DIEN", "12/2026", soTien,
                List.of("Không có hộ")));
    }

    @Test
    void tomTatVaCanhBaoDongSai_LietKeDuSoDong() {
        DongTepThuHo d2 = new DongTepThuHo(
                2, "A0601", "DIEN", "12/2026", "452000", List.of());
        DongTepThuHo d3 = new DongTepThuHo(
                3, "A9999", "DIEN", "12/2026", "300000",
                List.of("Không có hộ"));
        DongTepThuHo d5 = new DongTepThuHo(
                5, "A1205", "NUOC", "2026-12", "96000",
                List.of("Sai dạng kỳ"));

        KetQuaXemTruoc coLoi = new KetQuaXemTruoc(
                "loi.csv", List.of(d2, d3, d5), List.of(),
                new BigDecimal("452000"));
        assertEquals("3 dòng, 1 hợp lệ, 2 có lỗi",
                NhapThuHoController.tomTat(coLoi));
        String canhBao = NhapThuHoController.cauCanhBaoDongSai(coLoi.cacDong());
        assertTrue(canhBao.contains("2 dòng sai"));
        assertTrue(canhBao.contains("3, 5"));

        KetQuaXemTruoc dat = new KetQuaXemTruoc(
                "ok.csv", List.of(d2),
                List.of(new KhoanThuHo(1, "A0601", LoaiDichVuThuHo.DIEN,
                        YearMonth.of(2026, 12), new BigDecimal("452000"))),
                new BigDecimal("452000"));
        assertEquals("1 dòng, tất cả hợp lệ",
                NhapThuHoController.tomTat(dat));
    }

    /** Số đếm khớp với số tháng, số dòng của bảng các tháng đã nhập. */
    @Test
    void demThangTheoDungBangDangLietKe() {
        KyThuHo dien11 = ky("Thu hộ tiền điện", 11);
        KyThuHo dien10 = ky("Thu hộ tiền điện", 10);
        KyThuHo nuoc11 = ky("Thu hộ tiền nước", 11);

        assertEquals("1 tháng", NhapThuHoController.demThang(
                List.of(dien11)));
        assertEquals("2 tháng", NhapThuHoController.demThang(
                List.of(dien11, dien10)));
        assertEquals("2 tháng, 3 khoản", NhapThuHoController.demThang(
                List.of(dien11, nuoc11, dien10)));
    }

    private static KyThuHo ky(String ten, int thang) {
        return new KyThuHo(ten, YearMonth.of(2026, thang), 6,
                new BigDecimal("3481000"), BigDecimal.ZERO);
    }

    @Test
    void dichVuVaKyGhiChungMotCot() {
        assertEquals("DIEN 12/2026",
                NhapThuHoController.dichVuVaKy("DIEN", "12/2026"));
        assertEquals("DIEN", NhapThuHoController.dichVuVaKy("DIEN", " "));
        assertEquals("", NhapThuHoController.dichVuVaKy(null, null));
    }
}
