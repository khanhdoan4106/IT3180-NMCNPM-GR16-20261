package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.VaiTro;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Trang chính: khung Tác vụ nhanh lọc theo vai trò như menu (US-022), tỷ lệ
 * thu trên đầu cột biểu đồ thu phí sáu tháng.
 */
class TrangChinhControllerTest {

    private static final LocalDate GIUA_THANG_12 =
            LocalDate.of(2026, 12, 15);

    @Test
    void tacVuNhanhChiGomManVaiTroDuocMo() {
        for (VaiTro vaiTro : VaiTro.values()) {
            List<ManHinh> cacMan = TrangChinhController.tacVuNhanh(vaiTro);
            assertFalse(cacMan.isEmpty(), vaiTro.name());
            for (ManHinh manHinh : cacMan) {
                assertTrue(manHinh.duocMo(vaiTro),
                        vaiTro + " không được mở " + manHinh);
                assertTrue(manHinh.getTepFxml() != null, manHinh.name());
            }
        }
    }

    @Test
    void thuQuyKhongThayManHoGiaDinh() {
        List<ManHinh> cacMan = TrangChinhController.tacVuNhanh(VaiTro.THU_QUY);
        assertTrue(cacMan.contains(ManHinh.THU_PHI));
        assertFalse(cacMan.contains(ManHinh.HO_GIA_DINH));
    }

    @Test
    void tyLeTrenDauCot_ChiThangDaChot_LayTyLeDaTinh() {
        ThongKeCongNoThang thang10 = thang(10, "1000000", "600000",
                "100000", "300000", true);
        ThongKeCongNoThang thang11 = thang(11, "3000000", "1999999",
                "0", "1000001", true);
        ThongKeCongNoThang thang12 = thang(12, "1000000", "500000",
                "0", "500000", false);

        Map<String, String> chu = TrangChinhController.tyLeTrenDauCot(
                List.of(thang10, thang11, thang12), GIUA_THANG_12);

        // Tháng chưa chốt không có cột, chỉ ghi dưới nhãn tháng.
        assertEquals(List.of("10/2026", "11/2026"),
                List.copyOf(chu.keySet()));
        assertEquals("12/2026\nChưa chốt", TrangChinhController.nhanMoc(
                thang12, GIUA_THANG_12));
        assertEquals("12/2026\nTháng này", TrangChinhController.nhanMoc(
                thang(12, "1", "1", "0", "0", true), GIUA_THANG_12));
        assertEquals(thang10.tyLeThu() + "%", chu.get("10/2026"));
        assertEquals("70%", chu.get("10/2026"));
        // Giả định 46: làm tròn xuống (66,66...% thành 66%).
        assertEquals("66%", chu.get("11/2026"));
    }

    @Test
    void tyLeTrenDauCot_ThangChotKhongCoKhoanNaoThiGhiRoBangChu() {
        Map<String, String> chu = TrangChinhController.tyLeTrenDauCot(
                List.of(thang(9, "0", "0", "0", "0", true)), GIUA_THANG_12);

        assertEquals(Map.of("09/2026",
                TrangChinhController.KHONG_PHAI_NOP), chu);
    }

    @Test
    void dongCongNoGhiTenThangVaTyLe() {
        assertEquals("Công nợ tháng 12/2026: đã thu 3.376.000 / "
                + "70.590.000 đ (4%)", TrangChinhController.cauCongNoThang(
                thang(12, "70590000", "3000000", "376000", "67214000",
                        true)));
        assertEquals("Công nợ tháng 09/2026: không có khoản phải nộp",
                TrangChinhController.cauCongNoThang(
                        thang(9, "0", "0", "0", "0", true)));
        assertEquals("Công nợ tháng 09/2026: chưa chốt",
                TrangChinhController.cauCongNoThang(
                        thang(9, "0", "0", "0", "0", false)));
    }

    @Test
    void reChuotVaoCotDuBonSo() {
        assertEquals("Tháng 11/2026\nPhải thu: 1.000.000 đ\n"
                + "Đã thu: 700.000 đ (trễ hạn 100.000 đ)\n"
                + "Còn nợ: 300.000 đ\nTỷ lệ đã thu: 70%",
                TrangChinhController.cauReChuot(thang(11, "1000000",
                        "600000", "100000", "300000", true)));
        assertEquals("Tháng 12/2026\nChưa chốt công nợ",
                TrangChinhController.cauReChuot(
                        thang(12, "0", "0", "0", "0", false)));
    }

    @Test
    void theConNoGhiHoNoLauHoacDaThuDu() {
        assertEquals("2 hộ nợ từ 3 tháng", TrangChinhController.cauNoLau(
                new CongNoConLai(new BigDecimal("5000"), 2), true));
        assertEquals("Đã thu đủ", TrangChinhController.cauNoLau(
                new CongNoConLai(BigDecimal.ZERO, 0), true));
        assertEquals("Chưa chốt tháng nào", TrangChinhController.cauNoLau(
                new CongNoConLai(BigDecimal.ZERO, 0), false));
    }

    @Test
    void cungSoThangNoThiHoNoNhieuTienDungTruoc() {
        HoTraCuuPhi it = ho("A0101", 2, "100");
        HoTraCuuPhi nhieu = ho("B0101", 2, "900");
        HoTraCuuPhi bang = ho("C0101", 2, "900");
        HoTraCuuPhi lau = ho("D0101", 3, "50");

        assertEquals(List.of(lau, nhieu, bang, it),
                Stream.of(it, bang, nhieu, lau)
                        .sorted(HoTraCuuPhi.NO_LAU_TRUOC).toList());
    }

    private static HoTraCuuPhi ho(String ma, int soThang, String no) {
        return new HoTraCuuPhi(1, ma, "Chủ hộ", true, soThang, 1,
                new BigDecimal(no));
    }

    @Test
    void tacVuNhanhTheoViecCuaTungVaiTro() {
        assertEquals(List.of(ManHinh.THU_PHI, ManHinh.HO_GIA_DINH,
                ManHinh.NHAN_KHAU, ManHinh.NO_DONG, ManHinh.BAO_CAO_THU),
                TrangChinhController.tacVuNhanh(VaiTro.QUAN_TRI));
        assertEquals(List.of(ManHinh.THU_PHI, ManHinh.PHIEU_THU,
                ManHinh.NO_DONG, ManHinh.CHOT_CONG_NO,
                ManHinh.BAO_CAO_THU),
                TrangChinhController.tacVuNhanh(VaiTro.THU_QUY));
    }

    @Test
    void cauToiThuTachTienMatVaChuyenKhoan() {
        assertEquals("Chưa lập phiếu nào", TrangChinhController.cauToiThu(
                new ThuTrongNgay(0, BigDecimal.ZERO, BigDecimal.ZERO)));
        assertEquals("2 phiếu: tiền mặt 450.000 đ,\nchuyển khoản 0 đ",
                TrangChinhController.cauToiThu(new ThuTrongNgay(2,
                        new BigDecimal("450000"), BigDecimal.ZERO)));
    }

    private static ThongKeCongNoThang thang(int thang, String phaiNop,
            String dungHan, String treHan, String conNo, boolean daChot) {
        return new ThongKeCongNoThang(YearMonth.of(2026, thang),
                new BigDecimal(phaiNop), new BigDecimal(dungHan),
                new BigDecimal(treHan), new BigDecimal(conNo), daChot);
    }
}
