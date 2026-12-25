package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.util.GiaoDienChung;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tab Tra cứu phí (US-010): câu báo và hộ được tự chọn sau khi tìm. */
class TraCuuPhiControllerTest {

    private static HoTraCuuPhi ho(String ma) {
        return new HoTraCuuPhi(1, ma, "Nguyễn Văn A", true, 0, 0,
                java.math.BigDecimal.ZERO);
    }

    @Test
    void nutThuTienNoiViSaoKhongBamDuoc() {
        assertEquals("Chọn một hộ trong bảng để tiếp tục.",
                TraCuuPhiController.cauVaoThu(null));
        assertEquals("Hộ A0203 không còn khoản bắt buộc nào chưa nộp.",
                TraCuuPhiController.cauVaoThu(new HoTraCuuPhi(1, "A0203",
                        "Vương Đức Long", true, 0, 0, BigDecimal.ZERO)));
        assertEquals("", TraCuuPhiController.cauVaoThu(new HoTraCuuPhi(1,
                "C0901", "Lâm Văn Sơn", false, 2, 2, BigDecimal.TEN)));
    }

    @Test
    void ac031_khongCoHoKhopBaoKhongTimThayPhong() {
        String cau = GiaoDienChung.cauBangTrong(" 9999 ", "", "hộ");
        assertTrue(cau.startsWith("Không tìm thấy hộ phù hợp với “9999”"), cau);
    }

    @Test
    void ac030_motHoKhopThiTuChon() {
        assertEquals(0, TraCuuPhiController.viTriChon(
                List.of(ho("1205")), "1205"));
        assertEquals(0, TraCuuPhiController.viTriChon(
                List.of(ho("1205")), "nguyen"));
    }

    @Test
    void ac030_nhieuHoThiChonHoDungMaDaGo() {
        List<HoTraCuuPhi> ds = List.of(ho("12051"), ho("1205"), ho("A1205"));
        assertEquals(1, TraCuuPhiController.viTriChon(ds, " 1205 "));
        assertEquals(2, TraCuuPhiController.viTriChon(ds, "a1205"));
    }

    @Test
    void nhieuHoKhongDungMaThiKhongTuChon() {
        List<HoTraCuuPhi> ds = List.of(ho("1201"), ho("1202"));
        assertEquals(-1, TraCuuPhiController.viTriChon(ds, "120"));
        assertEquals(-1, TraCuuPhiController.viTriChon(ds, ""));
        assertEquals(-1, TraCuuPhiController.viTriChon(ds, null));
        assertEquals(-1, TraCuuPhiController.viTriChon(List.of(), "1205"));
    }
}
