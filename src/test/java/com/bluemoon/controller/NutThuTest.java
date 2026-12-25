package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.util.GiaoDienThu;
import com.bluemoon.util.KhungNut;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.Callable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Nút thu chỉ sáng khi có gì để thu; nút tắt thì chân khung nói lý do. */
class NutThuTest {

    private final DaoThuPhiGia dao = new DaoThuPhiGia();
    private Map<String, Object> o;

    @BeforeEach
    void dangNhap() {
        PhienKiemThu.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        PhienKiemThu.quenPhieuChuaRo();
    }

    @AfterEach
    void dong() throws Exception {
        chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
        PhienKiemThu.quenPhieuChuaRo();
    }

    @Test
    void hoHetNo() throws Exception {
        dao.hetNo = true;
        chay(() -> {
            ThuTienController man = moThuKhoan();
            kiem(true, true, "Chọn hộ cần thu.");
            assertFalse(hienHaiNut(), "chưa có hộ thì không có gì để thu");

            chonHo();
            assertTrue(hienHaiNut());
            kiem(true, true, "Nhập tiền quỹ nếu hộ đóng góp.");
            assertEquals("Hộ không còn khoản bắt buộc nào chưa nộp.",
                    ((Label) ((TableView<?>) o.get("bangNo"))
                            .getPlaceholder()).getText());

            man.thuTatCa();
            assertFalse(((Label) o.get("loi")).isVisible(),
                    "đóng đủ không phải là lỗi");
            return null;
        });
    }

    /** Nhập 0 là đã nhập: lưu được phiếu 0 đ, không cần hình thức. */
    @Test
    void phieuKhongDong() throws Exception {
        dao.hetNo = true;
        chay(() -> {
            ThuTienController man = moThuKhoan();
            chonHo();
            TextField oQuy = (TextField) ((Pane) o.get("danhSachQuy"))
                    .lookup(".text-field");
            oQuy.setText("0");
            kiem(true, false, "");

            man.xacNhanThu();
            assertEquals(1, dao.daLuu.size());
            assertEquals(0, BigDecimal.ZERO.compareTo(
                    dao.daLuu.get(0).tongTien()));
            kiem(true, true, "Nhập tiền quỹ nếu hộ đóng góp.");
            return null;
        });
    }

    @Test
    void hoConNo() throws Exception {
        chay(() -> {
            ThuTienController man = moThuKhoan();
            chonHo();
            kiem(false, true, "Chọn khoản hoặc nhập tiền quỹ.");

            // Chưa chọn hình thức nên chỉ chọn sẵn các khoản.
            man.thuTatCa();
            kiem(false, false, "");

            man.boChon();
            kiem(false, true, "Chọn khoản hoặc nhập tiền quỹ.");
            return null;
        });
    }

    @Test
    void tabDongGop() throws Exception {
        chay(() -> {
            o = GiaoDienThu.moMan("dong-gop.fxml",
                    new DongGopController(dao.dongGop()));
            Button nut = (Button) o.get("nutLuu");
            assertTrue(nut.isDisabled());
            assertEquals("Chọn hộ đóng góp.", canLam());

            chonHo();
            assertTrue(nut.isDisabled());
            assertEquals("Nhập số tiền cho ít nhất một quỹ. Ghi 0 nếu hộ không "
                    + "đóng góp.", canLam());

            ((TextField) ((Pane) o.get("luoiQuy")).lookup(".text-field"))
                    .setText("0");
            assertFalse(nut.isDisabled());
            assertEquals("", canLam());
            nut.fire();
            assertEquals(1, dao.daLuu.size());
            assertTrue(nut.isDisabled());
            return null;
        });
    }

    private ThuTienController moThuKhoan() {
        ThuTienController man =
                new ThuTienController(dao.traCuu(), dao.dongGop());
        o = GiaoDienThu.moMan("thu-khoan.fxml", man);
        return man;
    }

    private void chonHo() {
        ((ComboBox<?>) o.get("oHo")).getSelectionModel().select(0);
    }

    private void kiem(boolean tatThuTatCa, boolean tatXacNhan, String cau) {
        assertEquals(tatThuTatCa,
                ((Button) o.get("nutThuTatCa")).isDisabled());
        assertEquals(tatXacNhan,
                ((Button) o.get("nutXacNhan")).isDisabled());
        assertEquals(cau, canLam());
    }

    private boolean hienHaiNut() {
        Button boChon = (Button) o.get("nutBoChon");
        assertEquals(boChon.isVisible(), boChon.isManaged());
        assertEquals(boChon.isVisible(),
                ((Button) o.get("nutThuTatCa")).isVisible());
        assertEquals(boChon.isDisabled() ? "Chưa chọn khoản nào để thu." : "",
                ((KhungNut) boChon.getParent()).cauDangNhac());
        return boChon.isVisible();
    }

    private String canLam() {
        KhungNut khung = (KhungNut) (o.containsKey("khungLuu")
                ? o.get("khungLuu") : o.get("khungXacNhan"));
        return khung.cauDangNhac();
    }

    private static <T> T chay(Callable<T> viec) throws Exception {
        return GiaoDienThu.chay(viec);
    }
}
