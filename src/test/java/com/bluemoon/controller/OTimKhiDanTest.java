package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.KhoanPhiService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhuongTienService;
import com.bluemoon.util.GiaoDienThu;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Ô tìm lọc ngay khi chữ đổi, kể cả dán bằng chuột, đọc CSDL một lượt. */
class OTimKhiDanTest {

    private static final LocalDate TU = LocalDate.of(2026, 1, 1);
    private static final List<HoGiaDinh> HO = List.of(ho(1, "A0101"),
            ho(2, "B0202"));
    private static final List<PhuongTien> XE = List.of(xe(1, "29A11111"),
            xe(2, "30B22222"));
    private static final List<KhoanPhi> KHOAN = List.of(
            khoan(1, "Phí dịch vụ", "5000"), khoan(2, "Phí quản lý", "7000"));

    /** Tên các hàm DAO đã được gọi. */
    private final List<String> daGoi = new ArrayList<>();

    @BeforeEach
    void dangNhap() {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }

    @Test
    void hoGiaDinh() throws Exception {
        kiemOTim("ho-gia-dinh.fxml", () -> new HoGiaDinhController(
                hoService()), "bangHo", "b0202", 2,
                x -> ((HoGiaDinh) x).id());
    }

    @Test
    void phuongTien() throws Exception {
        kiemOTim("phuong-tien.fxml", () -> new PhuongTienController(
                hoService(), new PhuongTienService(dao(PhuongTienDao.class,
                        chu -> XE.stream().filter(x -> x.bienSo()
                                .contains(chu)).toList()))),
                "bang", "30B", 2, x -> ((PhuongTien) x).id());
    }

    @Test
    void danhMucKhoanThu() throws Exception {
        kiemOTim("danh-muc-khoan-thu.fxml", this::manDanhMuc,
                "bangKhoanThu", "quan ly", 2, x -> ((KhoanPhi) x).id());
    }

    @Test
    void danDienTichThiTinhThuNgay() throws Exception {
        GiaoDienThu.chay(() -> {
            Map<String, Object> o = GiaoDienThu.moMan(
                    "danh-muc-khoan-thu.fxml", manDanhMuc());
            Label ketQua = (Label) o.get("lblKetQuaPhiDichVu");

            dan((TextField) o.get("oDienTichTinhThu"), "100");
            assertEquals("500.000 đ", ketQua.getText());

            ((TextField) o.get("oDienTichTinhThu")).setText("");
            assertEquals("–", ketQua.getText());
            return null;
        });
    }

    private interface TaoMan {
        Object tao();
    }

    private void kiemOTim(String tep, TaoMan man, String tenBang,
            String tuKhoa, int ma, Function<Object, Integer> layMa)
            throws Exception {
        GiaoDienThu.chay(() -> {
            Map<String, Object> o = GiaoDienThu.moMan(tep, man.tao());
            TableView<?> bang = (TableView<?>) o.get(tenBang);
            TextField oTim = (TextField) o.get("oTimKiem");
            assertEquals(List.of(1, 2), cacMa(bang, layMa));

            daGoi.clear();
            oTim.setText(tuKhoa);
            assertEquals(List.of(ma), cacMa(bang, layMa));
            // Một lượt tìm và một lượt đếm "1 trong 2".
            assertEquals(2, daGoi.size(), daGoi.toString());

            oTim.clear();
            assertEquals(List.of(1, 2), cacMa(bang, layMa));

            dan(oTim, tuKhoa);
            assertEquals(List.of(ma), cacMa(bang, layMa));
            return null;
        });
    }

    /** Dán như mục "Dán" trong menu chuột phải: không có phím nào. */
    private static void dan(TextField o, String chu) {
        ClipboardContent noiDung = new ClipboardContent();
        noiDung.putString(chu);
        Clipboard.getSystemClipboard().setContent(noiDung);
        o.paste();
    }

    private static List<Integer> cacMa(TableView<?> bang,
            Function<Object, Integer> layMa) {
        return bang.getItems().stream().map(x -> layMa.apply(x)).toList();
    }

    private DanhMucKhoanThuController manDanhMuc() {
        return new DanhMucKhoanThuController(new KhoanPhiService(
                dao(KhoanPhiDao.class, chu -> KHOAN)));
    }

    private HoGiaDinhService hoService() {
        return new HoGiaDinhService(dao(HoGiaDinhDao.class, chu -> HO));
    }

    /** DAO chỉ đọc: hàm nào cũng trả danh sách theo từ khóa. */
    private <T> T dao(Class<T> lop, Function<String, List<?>> tim) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop}, (o, ham, thamSo) -> {
                    daGoi.add(ham.getName());
                    return tim.apply(thamSo == null ? ""
                            : String.valueOf(thamSo[0]));
                }));
    }

    private static HoGiaDinh ho(int id, String maCanHo) {
        return new HoGiaDinh(id, maCanHo, LoaiCanHo.CAN_HO, 1,
                new BigDecimal("50"), "Chủ hộ " + maCanHo, null, 1, TU);
    }

    private static PhuongTien xe(int id, String bienSo) {
        return new PhuongTien(id, 1, "A0101", LoaiPhuongTien.XE_MAY,
                bienSo, TU, null);
    }

    private static KhoanPhi khoan(int id, String ten, String donGia) {
        return new KhoanPhi(id, ten, LoaiKhoanPhi.BAT_BUOC,
                CachTinhPhi.THEO_DIEN_TICH, new BigDecimal(donGia), TU, null,
                TrangThaiKhoanPhi.DANG_THU, null);
    }
}
