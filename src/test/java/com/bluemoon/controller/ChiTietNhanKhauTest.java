package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.LyLichBoSung;
import com.bluemoon.model.YeuCauThemNhanKhau;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Mọi trường nhập ở form nhân khẩu đều đọc lại được ở "Xem chi tiết". */
class ChiTietNhanKhauTest {

    @Test
    void hienDuMoiTruongDaNhap() {
        Map<String, String> muc = NhanKhauController.chiTiet(
                new YeuCauThemNhanKhau(1, "Trần Văn Bách",
                        LocalDate.of(1990, 2, 1), "NAM", "CHU_HO",
                        "001090000001", "Kinh", "Không", "Kỹ sư",
                        LoaiCuTru.THUONG_TRU, "Hà Nội", null, null,
                        new LyLichBoSung("Ba", "Nam Định", "Thái Bình",
                                "Viện X", LocalDate.of(2021, 5, 9),
                                "Cục CSQLHC", "Đi công tác xa")));

        assertEquals(List.of("01/02/1990", "Nam", "Chủ hộ", "Ba",
                "001090000001", "09/05/2021", "Cục CSQLHC", "Nam Định",
                "Thái Bình", "Kinh", "Không", "Kỹ sư", "Viện X",
                "Thường trú", "Hà Nội", "Đi công tác xa"),
                List.copyOf(muc.values()));
    }

    @Test
    void truongTrongGhiGach() {
        Map<String, String> muc = NhanKhauController.chiTiet(
                new YeuCauThemNhanKhau(1, "Trần Thị Bình",
                        LocalDate.of(2020, 2, 1), "NU", "CON", null, "",
                        null, null));

        assertEquals("–", muc.get("Số CCCD"));
        assertEquals("–", muc.get("Dân tộc"));
        assertEquals("–", muc.get("Ngày cấp CCCD"));
        assertEquals("Nữ", muc.get("Giới tính"));
    }
}
