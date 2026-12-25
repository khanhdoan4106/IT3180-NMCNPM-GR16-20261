package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.VaiTro;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.MocBieuDo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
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

    /** Giả định 46: tỷ lệ làm tròn xuống (66,66...% thành 66%). */
    @Test
    void haiBieuDoCungLayTuMotThang() {
        ThongKeCongNoThang thang10 = thang(10, "1000000", "600000",
                "100000", "300000", true);
        MocBieuDo thuNo = TrangChinhController.mocThuNo(thang10, true);
        assertEquals("10/2026", thuNo.nhan());
        assertEquals(List.of(0.7, 0.3), thuNo.cacSo());
        assertEquals(List.of(70.0), TrangChinhController
                .mocTyLe(thang10, true).cacSo());
        assertEquals(List.of(66.0), TrangChinhController.mocTyLe(
                thang(11, "3000000", "1999999", "0", "1000001", true),
                true).cacSo());
        assertTrue(thuNo.vung().khiBam() != null);
        assertNull(TrangChinhController.mocThuNo(thang10, false)
                .vung().khiBam());
    }

    @Test
    void thangChuaChotKhongThanhKhongPhanTram() {
        ThongKeCongNoThang chuaChot = thang(12, "1000000", "500000",
                "0", "500000", false);
        for (MocBieuDo moc : List.of(
                TrangChinhController.mocThuNo(chuaChot, true),
                TrangChinhController.mocTyLe(chuaChot, true))) {
            assertEquals(List.of(), moc.cacSo());
            assertEquals("Chưa chốt", moc.thayCot());
            assertNull(moc.vung().khiBam());
        }
        assertEquals(TrangChinhController.KHONG_PHAI_NOP,
                TrangChinhController.mocTyLe(
                        thang(9, "0", "0", "0", "0", true), true)
                        .thayCot());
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
                new CongNoConLai(new BigDecimal("5000"),
                        BigDecimal.ZERO, 2), true));
        assertEquals("Đã thu đủ", TrangChinhController.cauNoLau(
                new CongNoConLai(BigDecimal.ZERO, BigDecimal.ZERO, 0), true));
        assertEquals("Chưa chốt tháng nào", TrangChinhController.cauNoLau(
                new CongNoConLai(BigDecimal.ZERO, BigDecimal.ZERO, 0), false));
    }

    /** Thẻ "Còn nợ" gồm thu hộ, biểu đồ thì không: phải nói rõ. */
    @Test
    void theConNoVaBieuDoGhiRoPhanThuHo() {
        CongNoConLai co = new CongNoConLai(new BigDecimal("10522000"),
                new BigDecimal("724000"), 3);
        CongNoConLai khong = new CongNoConLai(new BigDecimal("5000"),
                BigDecimal.ZERO, 0);

        assertEquals("Gồm thu hộ 724.000 đ",
                TrangChinhController.cauNoThuHo(co));
        assertEquals("", TrangChinhController.cauNoThuHo(khong));
        assertTrue(TrangChinhController.giaiThichBieuDo(co)
                .contains("gồm cả thu hộ còn nợ 724.000 đ."));
        assertTrue(TrangChinhController.giaiThichBieuDo(khong)
                .contains("gồm cả thu hộ.\n"));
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
