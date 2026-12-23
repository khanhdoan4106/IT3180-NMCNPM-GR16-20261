package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Ô chọn hộ gõ tìm: lọc đúng và không bao giờ giữ ngầm hộ cũ. */
class OChonHoTest {

    private record Ho(int id, String ma, String ten) { }

    private static final Ho LAN = new Ho(1, "A0601", "Nguyễn Thị Lan");
    private static final Ho QUAN = new Ho(2, "A1205", "Lê Minh Quân");
    private static final Ho DUC = new Ho(3, "A1206", "Vương Đức Long");
    private static final List<Ho> CAC_HO = List.of(LAN, QUAN, DUC);

    @Test
    void locTheoMaHoacTenKhongKeHoaThuongVaDau() {
        assertEquals(List.of(QUAN, DUC), loc("a12"));
        assertEquals(List.of(QUAN), loc("le minh"));
        assertEquals(List.of(DUC), loc("DUC"));
        assertEquals(List.of(LAN), loc("A0601 – Nguyễn Thị Lan"));
        assertEquals(CAC_HO, loc("  "));
        assertEquals(List.of(), loc("khong co"));
    }

    /**
     * Hộ của ô sau khi chữ đổi khi đang chọn A1205: ô đặt giá trị đúng
     * bằng kết quả của hàm này sau mỗi lần chữ đổi.
     */
    private static Ho sauKhiGo(String chu) {
        return OChonHo.hoDungChu(chu, QUAN, CAC_HO, Ho::ma, Ho::ten);
    }

    @Test
    void chuConNguyenThiGiuHoDangChon() {
        assertSame(QUAN, sauKhiGo("A1205 – Lê Minh Quân"));
    }

    @Test
    void chuKhongDungHanHoNaoThiChuaChonHo() {
        for (String chu : new String[] {null, "", " ", "A1205", "a",
            "khong co", "A1205 – Lê Minh Quâ", "A1205 – Lê Minh Quân ",
            "A0601 – Lê Minh Quân", "A0601"}) {
            assertNull(sauKhiGo(chu), "“" + chu + "”");
        }
    }

    @Test
    void doiThangSangHoKhacThiLaHoMoi() {
        assertSame(LAN, sauKhiGo("A0601 – Nguyễn Thị Lan"));
    }

    @Test
    void haiHoCungChuHienThiPhaiChonTrongDanhSach() {
        Ho cu = new Ho(9, "A0601", "Nguyễn Thị Lan");
        List<Ho> hai = List.of(LAN, cu);
        String chu = "A0601 – Nguyễn Thị Lan";
        assertNull(OChonHo.hoDungChu(chu, null, hai, Ho::ma, Ho::ten));
        assertSame(cu, OChonHo.hoDungChu(chu, cu, hai, Ho::ma, Ho::ten));
        assertNull(OChonHo.hoDungMa("A0601", hai, Ho::ma));
    }

    @Test
    void goDungMaRoiRoiOThiChonHoDo() {
        assertSame(LAN, OChonHo.hoDungMa(" a0601 ", CAC_HO, Ho::ma));
        assertNull(OChonHo.hoDungMa("A06", CAC_HO, Ho::ma));
        assertNull(OChonHo.hoDungMa("Lan", CAC_HO, Ho::ma));
    }

    private static List<Ho> loc(String chu) {
        return OChonHo.loc(CAC_HO, chu, Ho::ma, Ho::ten);
    }
}
