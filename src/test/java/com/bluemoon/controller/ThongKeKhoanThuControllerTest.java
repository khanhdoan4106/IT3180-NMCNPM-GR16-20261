package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.YearMonth;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import org.junit.jupiter.api.Test;

/** Màn Thống kê theo khoản thu: số đang hiện phải đúng tháng đang chọn. */
class ThongKeKhoanThuControllerTest {

    @Test
    void doiThangThiXoaKetQuaCuaThangCu() {
        var thang = new SimpleObjectProperty<>(YearMonth.of(2026, 12));
        var dot = new SimpleStringProperty("Đợt: 12/2026");
        var tong = new SimpleStringProperty("1.081.500 đ");
        ThongKeKhoanThuController.xoaKetQuaKhiDoi(thang, dot, tong);

        assertEquals("1.081.500 đ", tong.get());
        thang.set(YearMonth.of(2026, 11));

        assertEquals("", dot.get());
        assertEquals("–", tong.get());
    }
}
