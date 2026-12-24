package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.value.ChangeListener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Sang ngày mới thì báo đúng một lần, kể cả qua năm mới. */
class HomNayTest {

    @AfterEach
    void traLai() {
        HomNay.capNhat(LocalDate.now());
    }

    @Test
    void chiBaoKhiNgayDoi() {
        HomNay.capNhat(LocalDate.of(2026, 12, 31));
        List<LocalDate> daBao = new ArrayList<>();
        ChangeListener<LocalDate> nghe = (o, cu, moi) -> daBao.add(moi);
        HomNay.ngay().addListener(nghe);

        HomNay.capNhat(LocalDate.of(2026, 12, 31));
        HomNay.capNhat(LocalDate.of(2027, 1, 1));
        HomNay.capNhat(LocalDate.of(2027, 1, 1));
        HomNay.ngay().removeListener(nghe);

        assertEquals(List.of(LocalDate.of(2027, 1, 1)), daBao);
    }
}
