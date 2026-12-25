package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Hộp báo cho lỗi không nơi nào bắt. */
class LoiNgoaiDuKienTest {

    @Test
    void nhieuLoiLienTiepChiHienMotHopVaLanSauVanHienDuoc() {
        List<Runnable> luotSau = new ArrayList<>();
        int[] soHop = {0};
        Runnable hop = () -> {
            soHop[0]++;
            // Lỗi mới trong lúc hộp đang mở thì không chồng thêm hộp.
            LoiNgoaiDuKien.bao(new IllegalStateException(), luotSau::add,
                    () -> soHop[0]++);
        };
        LoiNgoaiDuKien.bao(new IllegalStateException(), luotSau::add, hop);
        LoiNgoaiDuKien.bao(new NullPointerException(), luotSau::add, hop);
        assertEquals(1, luotSau.size());
        luotSau.remove(0).run();
        assertEquals(1, soHop[0]);
        assertTrue(luotSau.isEmpty());

        LoiNgoaiDuKien.bao(new NullPointerException(), Runnable::run,
                () -> soHop[0]++);
        assertEquals(2, soHop[0]);
    }

    @Test
    void chiTietChiCoLoaiLoiVaChoXayRa() {
        Exception goc = new IllegalStateException(
                "password=bimat Nguyễn Văn A 001090000001");
        LoiNgoaiDuKien.bao(new RuntimeException(goc), Runnable::run,
                () -> { });
        String chiTiet = LoiNgoaiDuKien.chiTietCua(LoiNgoaiDuKien.CAU)
                .orElseThrow();
        assertTrue(chiTiet.startsWith("IllegalStateException tại "
                + "util.LoiNgoaiDuKienTest."), chiTiet);
        for (String kin : List.of("bimat", "Nguyễn", "001090000001")) {
            assertFalse(chiTiet.contains(kin), chiTiet);
        }
    }
}
