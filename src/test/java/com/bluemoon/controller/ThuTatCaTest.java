package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.util.GiaoDienThu;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** "Thu tất cả" trên màn thật: lần nào cũng hỏi trước khi lập phiếu. */
class ThuTatCaTest {

    private static final int HO_A = 1;
    private static final int HO_B = 2;

    private final DaoThuPhiGia dao = new DaoThuPhiGia();
    private ThuTienController man;
    private Map<String, Object> cacO;
    private ComboBox<HoTraCuuPhi> oHo;
    private ComboBox<HinhThucThanhToan> oHinhThuc;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void moMan() throws Exception {
        PhienKiemThu.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        PhienKiemThu.quenPhieuChuaRo();
        chay(() -> {
            man = new ThuTienController(dao.traCuu(), dao.dongGop());
            Map<String, Object> o =
                    GiaoDienThu.moMan("thu-khoan.fxml", man);
            cacO = o;
            oHo = (ComboBox<HoTraCuuPhi>) o.get("oHo");
            oHinhThuc = (ComboBox<HinhThucThanhToan>) o.get("oHinhThuc");
            return null;
        });
    }

    @AfterEach
    void dongMan() throws Exception {
        chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
        PhienKiemThu.quenPhieuChuaRo();
    }

    /** Mở màn: hiện hộ còn nợ, nợ lâu trước, không tự chọn hộ nào. */
    @Test
    @SuppressWarnings("unchecked")
    void chuaChonHoThiHienCacHoConNo() throws Exception {
        chay(() -> {
            TableView<HoTraCuuPhi> bang =
                    (TableView<HoTraCuuPhi>) cacO.get("bangHoNo");
            assertNull(oHo.getValue());
            assertTrue(bang.isVisible());
            assertEquals(List.of("B0202", "A0101"), bang.getItems()
                    .stream().map(HoTraCuuPhi::maCanHo).toList());
            assertEquals("700.000 đ",
                    ((Label) cacO.get("nhanTongNo")).getText());

            bang.getSelectionModel().select(1);
            bang.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "",
                    KeyCode.ENTER, false, false, false, false));
            assertEquals("A0101", oHo.getValue().maCanHo());
            assertFalse(bang.isVisible());
            assertTrue(((TableView<?>) cacO.get("bangNo")).isVisible());
            return null;
        });
    }

    /** (a) Đứt mạng, lưu lại thành công, rồi thu hộ khác. */
    @Test
    void dutMangLuuLaiDuocThiHoSauVanHoi() throws Exception {
        dao.dutMang = true;
        thuTatCa(HO_A, true);
        assertTrue(PhieuThuService.phieuChuaRo().isPresent());
        List<String> luuLai = thuTatCa(HO_A, true);
        assertEquals(List.of(HO_A), cacHoDaLuu());

        List<String> cauHoi = thuTatCa(HO_B, false);

        assertEquals(List.of(HO_A), cacHoDaLuu(),
                "chưa đồng ý mà đã lập phiếu cho hộ B0202");
        assertEquals(List.of("Thu tất cả khoản còn nợ của hộ B0202?"), cauHoi);
        assertEquals(List.of("Thu tất cả khoản còn nợ của hộ A0101?"), luuLai,
                "lưu lại cũng phải hỏi");
    }

    /** (b) Đứt mạng ở hộ A, chuyển sang hộ B rồi Thu tất cả. */
    @Test
    void phieuHoTruocChuaRoThiHoSauVanHoi() throws Exception {
        dao.dutMang = true;
        thuTatCa(HO_A, true);

        List<String> cauHoi = thuTatCa(HO_B, false);

        assertEquals(List.of(), cacHoDaLuu(),
                "chưa đồng ý mà đã lập phiếu cho hộ B0202");
        assertEquals(List.of("Thu tất cả khoản còn nợ của hộ B0202?"), cauHoi);
    }

    /** Lưu lại bằng "Xác nhận thu" cũng không làm lần sau bỏ hỏi. */
    @Test
    void luuLaiBangXacNhanThuThiHoSauVanHoi() throws Exception {
        dao.dutMang = true;
        thuTatCa(HO_A, true);
        chay(() -> {
            man.xacNhanThu();
            return null;
        });
        assertEquals(List.of(HO_A), cacHoDaLuu());

        assertEquals(List.of("Thu tất cả khoản còn nợ của hộ B0202?"),
                thuTatCa(HO_B, false));
        assertEquals(List.of(HO_A), cacHoDaLuu());
    }

    /** Phiếu đứt mạng thật ra đã lưu: hỏi xong vẫn không lập phiếu hai. */
    @Test
    void phieuDaKipLuuThiKhongLapThem() throws Exception {
        dao.dutMang = true;
        dao.kipLuu = true;
        thuTatCa(HO_A, true);

        thuTatCa(HO_A, true);

        assertEquals(List.of(HO_A), cacHoDaLuu());
        assertTrue(PhieuThuService.phieuChuaRo().isEmpty());
    }

    private List<Integer> cacHoDaLuu() {
        return dao.daLuu.stream().map(PhieuThu::hoId).toList();
    }

    private List<String> thuTatCa(int hoId, boolean dongY)
            throws Exception {
        return chay(() -> {
            oHo.setValue(oHo.getItems().stream()
                    .filter(h -> h.hoId() == hoId).findFirst()
                    .orElseThrow());
            oHinhThuc.setValue(HinhThucThanhToan.TIEN_MAT);
            return GiaoDienThu.traLoi(dongY, man::thuTatCa);
        });
    }

    private static <T> T chay(Callable<T> viec) throws Exception {
        return GiaoDienThu.chay(viec);
    }
}
