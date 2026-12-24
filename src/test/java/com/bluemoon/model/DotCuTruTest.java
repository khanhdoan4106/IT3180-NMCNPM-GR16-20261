package com.bluemoon.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Tình trạng, thời gian còn lại và thứ tự của đợt tạm trú, tạm vắng. */
class DotCuTruTest {

    private static final LocalDate NAY = LocalDate.of(2026, 12, 24);

    private static DotCuTru dot(int id, String loai, int tu, int den,
            boolean conO) {
        return new DotCuTru(new TamTruTamVang(id, id, "Người " + id, null,
                loai, null, NAY.plusDays(tu), NAY.plusDays(den), null, null),
                1, "A0101", conO);
    }

    @Test
    void sapHetHanLaConTuKhongDenBayNgay() {
        assertEquals(TinhTrangDot.SAP_HET_HAN,
                dot(1, "TAM_VANG", -3, 0, true).tinhTrang(NAY));
        assertEquals(TinhTrangDot.SAP_HET_HAN,
                dot(1, "TAM_VANG", 0, 7, true).tinhTrang(NAY));
        assertEquals(TinhTrangDot.DANG_HIEU_LUC,
                dot(1, "TAM_VANG", 0, 8, true).tinhTrang(NAY));
        assertEquals(TinhTrangDot.HET_HAN,
                dot(1, "TAM_VANG", -3, -1, true).tinhTrang(NAY));
        assertEquals(TinhTrangDot.SAP_TOI,
                dot(1, "TAM_VANG", 1, 3, true).tinhTrang(NAY));
        assertEquals(TinhTrangDot.DA_CHUYEN_DI,
                dot(1, "TAM_VANG", -3, 3, false).tinhTrang(NAY));
    }

    @Test
    void chuConLai() {
        assertEquals("Còn 5 ngày",
                dot(1, "TAM_VANG", -3, 5, true).conLai(NAY));
        assertEquals("Hết hạn hôm nay",
                dot(1, "TAM_VANG", -3, 0, true).conLai(NAY));
        assertEquals("Hết hạn 3 ngày",
                dot(1, "TAM_VANG", -9, -3, true).conLai(NAY));
        assertEquals("6 ngày nữa",
                dot(1, "TAM_VANG", 6, 9, true).conLai(NAY));
        assertNull(dot(1, "TAM_VANG", -3, 5, false).conLai(NAY));
    }

    @Test
    void dangHieuLucTruocRoiSapToiRoiHetHanMoiNhat() {
        List<Integer> thuTu = Stream.of(
                dot(1, "TAM_TRU", -90, -30, true),
                dot(2, "TAM_TRU", -3, 5, false),
                dot(3, "TAM_VANG", 9, 12, true),
                dot(4, "TAM_VANG", -3, 40, true),
                dot(5, "TAM_TRU", -60, -2, true),
                dot(6, "TAM_VANG", -3, 6, true),
                dot(7, "TAM_VANG", 2, 30, true),
                dot(8, "TAM_TRU", -3, 1, true))
                .sorted(DotCuTru.thuTu(NAY)).map(d -> d.dot().id()).toList();
        assertEquals(List.of(8, 6, 4, 7, 3, 5, 1, 2), thuTu);
    }

    /** Người đã chuyển đi chỉ có ở "Tất cả". */
    @Test
    void mucLoc() {
        List<DotCuTru> cac = List.of(dot(1, "TAM_VANG", -3, 5, true),
                dot(2, "TAM_TRU", -3, 50, true),
                dot(3, "TAM_VANG", -9, -5, true),
                dot(4, "TAM_VANG", -3, 5, false),
                dot(5, "TAM_TRU", -9, -5, false));
        assertEquals(List.of(1L, 1L, 1L, 1L, 5L),
                Stream.of(LocDotCuTru.values()).map(muc -> cac.stream()
                        .filter(d -> muc.khop(d, NAY)).count()).toList());
    }
}
