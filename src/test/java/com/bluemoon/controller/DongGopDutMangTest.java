package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.dao.LoiPhieuChuaRo;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.util.GiaoDienThu;
import java.math.BigDecimal;
import java.util.Map;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Tab Đóng góp sau khi một phiếu đứt mạng đã lưu lại được. */
class DongGopDutMangTest {

    private final DaoThuPhiGia dao = new DaoThuPhiGia();

    /**
     * Phiếu đứt mạng của form này đã lưu lại xong. Sau đó tab kia thu cùng
     * hộ, đứt mạng nhưng đã kịp lưu: số tiền đang gõ ở đây là phiếu khác,
     * phải còn nguyên.
     */
    @Test
    @SuppressWarnings("unchecked")
    void luuXongThiQuenPhieuCu() throws Exception {
        PhienKiemThu.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        PhienKiemThu.quenPhieuChuaRo();
        String conLai = GiaoDienThu.chay(() -> {
            DongGopController man = new DongGopController(dao.dongGop());
            Map<String, Object> o =
                    GiaoDienThu.moMan("dong-gop.fxml", man);
            ComboBox<HoGiaDinh> oHo = (ComboBox<HoGiaDinh>) o.get("oHo");
            ComboBox<HinhThucThanhToan> oHinhThuc =
                    (ComboBox<HinhThucThanhToan>) o.get("oHinhThuc");
            oHo.setValue(oHo.getItems().get(0));
            TextField oTien = oTien(o);
            dao.dutMang = true;
            for (int lan = 0; lan < 2; lan++) {
                oTien.setText("50.000");
                oHinhThuc.setValue(HinhThucThanhToan.TIEN_MAT);
                man.luu();
            }
            assertEquals(1, dao.daLuu.size());

            dao.dutMang = true;
            dao.kipLuu = true;
            assertThrows(LoiPhieuChuaRo.class, () -> dao.dongGop()
                    .ghiDongGop(1, Map.of(DaoThuPhiGia.QUY,
                            new BigDecimal("20000")),
                            HinhThucThanhToan.TIEN_MAT, null, null));
            oTien.setText("70.000");
            oHinhThuc.setValue(HinhThucThanhToan.TIEN_MAT);
            man.luu();
            return oTien.getText();
        });
        assertEquals("70.000", conLai);
        assertEquals(2, dao.daLuu.size());
    }

    private static TextField oTien(Map<String, Object> o) {
        return (TextField) ((Pane) o.get("luoiQuy"))
                .lookup(".text-field");
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
        PhienKiemThu.quenPhieuChuaRo();
    }
}
