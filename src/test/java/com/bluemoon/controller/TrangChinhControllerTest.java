package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.VaiTro;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Trang chính: khung Tác vụ nhanh lọc theo vai trò như menu (US-022), tỷ lệ
 * thu trên đầu cột biểu đồ thu phí sáu tháng.
 */
class TrangChinhControllerTest {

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
                List.of(thang10, thang11, thang12));

        assertEquals(List.of("10/2026", "11/2026"),
                List.copyOf(chu.keySet()));
        assertEquals(thang10.tyLeThu() + "%", chu.get("10/2026"));
        assertEquals("70%", chu.get("10/2026"));
        // Giả định 46: làm tròn xuống (66,66...% thành 66%).
        assertEquals("66%", chu.get("11/2026"));
        assertEquals("12/2026\nChưa chốt",
                TrangChinhController.nhanMoc(thang12));
        assertFalse(chu.containsKey(TrangChinhController.nhanMoc(thang12)));
    }

    @Test
    void tyLeTrenDauCot_ThangChotKhongCoKhoanNaoThiGhiRoBangChu() {
        Map<String, String> chu = TrangChinhController.tyLeTrenDauCot(
                List.of(thang(9, "0", "0", "0", "0", true)));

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
    void reChuotVaoCotThayThangTenPhanVaSoTienDu() {
        assertEquals("Tháng 12/2026, Còn nợ: 1.234.567.891 đ",
                TrangChinhController.chuThichCot("12/2026", "Còn nợ",
                        new BigDecimal("1234567891")));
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
