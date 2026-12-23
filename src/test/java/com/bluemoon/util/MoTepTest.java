package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Không mở được tệp thì trả về false, không văng lỗi. */
class MoTepTest {

    @Test
    void tepDaBiXoaThiBaoKhongMoDuoc(@TempDir Path thuMuc) {
        assertFalse(MoTep.moDuoc(thuMuc.resolve("khong-co.xlsx")));
        assertFalse(MoTep.moDuoc(thuMuc.resolve("mat").resolve("a.xlsx")));
    }
}
