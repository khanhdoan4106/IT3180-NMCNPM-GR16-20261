package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.VaiTro;
import com.bluemoon.service.PhienDangNhap;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.Test;

/** AC-059: chưa đăng nhập thì không mở được màn hình chức năng nào. */
class DieuHuongTest {

    @Test
    void ac059ChuaDangNhapThiVeManDangNhap() {
        PhienDangNhap.ketThuc();
        Pane vungThan = new Pane();
        AtomicInteger soLanVeDangNhap = new AtomicInteger();
        DieuHuong dieuHuong =
                new DieuHuong(vungThan, soLanVeDangNhap::incrementAndGet);
        for (ManHinh manHinh : ManHinh.values()) {
            dieuHuong.mo(manHinh);
        }
        assertEquals(ManHinh.values().length, soLanVeDangNhap.get());
        assertTrue(vungThan.getChildren().isEmpty());
    }

    /** US-022: câu báo khi vai trò không được mở màn hình. */
    @Test
    void cauBaoKhiKhongCoQuyenMoMan() {
        assertEquals("Tài khoản Thủ quỹ không có quyền mở “Hộ gia đình”. Đã về "
                + "“Trang chính”.", DieuHuong.cauKhongCoQuyen(
                        ManHinh.HO_GIA_DINH, VaiTro.THU_QUY));
    }

    /** Nút trên một màn mở màn khác qua cửa sổ chính (giả định 15). */
    @Test
    void yeuCauMoDiQuaCachMoCuaCuaSoChinh() {
        List<ManHinh> daMo = new ArrayList<>();
        DieuHuong.datCachMo(daMo::add);
        try {
            DieuHuong.yeuCauMo(ManHinh.CHOT_CONG_NO);
        } finally {
            DieuHuong.datCachMo(manHinh -> { });
        }
        assertEquals(List.of(ManHinh.CHOT_CONG_NO), daMo);
    }

    @Test
    void moSanChiCoTrongLucMoMan() {
        List<Object> nhan = new ArrayList<>();
        DieuHuong.datCachMo(man -> nhan.add(
                DieuHuong.moSan(Integer.class).orElse(-1)));
        try {
            DieuHuong.yeuCauMo(ManHinh.NO_DONG, 1);
            DieuHuong.yeuCauMo(ManHinh.NO_DONG);
            DieuHuong.yeuCauMo(ManHinh.NO_DONG, "khác kiểu");
        } finally {
            DieuHuong.datCachMo(man -> { });
        }

        assertEquals(List.of(1, -1, -1), nhan);
        assertTrue(DieuHuong.moSan(Integer.class).isEmpty());
    }
}
