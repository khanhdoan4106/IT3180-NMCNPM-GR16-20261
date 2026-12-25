package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.TaiKhoanDaoJdbc;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TaiKhoan;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.TaiKhoanService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.LuoiThongTin;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.ThanhCongNoi;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Tab "Quản lý tài khoản" ({@code quan-ly-tai-khoan.fxml}, US-022, giả
 * định 18): Quản trị viên xem mọi tài khoản, đổi vai trò, khóa/mở khóa và
 * đặt lại mật khẩu tạm cho tài khoản khác. Việc đổi vai trò, khóa và đặt
 * lại mật khẩu đều hỏi xác nhận trước.
 */
public class QuanLyTaiKhoanController {

    /** Danh sách hẹp hơn mức này thì bớt cột số điện thoại. */
    private static final double BANG_HEP = 760;

    /** Cửa sổ nhỏ nhất: "Đã khóa" ghi dưới họ tên. */
    private static final double BANG_NHO = 500;

    private static final String KIEU_LOI = "thong-bao-loi";
    private static final String KIEU_THANH_CONG = "thong-bao-thanh-cong";

    private final TaiKhoanService taiKhoanService =
            new TaiKhoanService(new TaiKhoanDaoJdbc());

    @FXML
    private TableView<TaiKhoan> bangTaiKhoan;
    @FXML
    private TableColumn<TaiKhoan, String> cotTenDangNhap;
    @FXML
    private TableColumn<TaiKhoan, String> cotHoTen;
    @FXML
    private TableColumn<TaiKhoan, String> cotSoDienThoai;
    @FXML
    private TableColumn<TaiKhoan, String> cotVaiTro;
    @FXML
    private TableColumn<TaiKhoan, String> cotTrangThai;
    @FXML
    private Label moTaBang;
    @FXML
    private ScrollPane cuonTrang;
    @FXML
    private VBox khungChiTiet;
    @FXML
    private Label tenChiTiet;
    @FXML
    private GridPane luoiChiTiet;
    @FXML
    private ComboBox<VaiTro> vaiTroMoi;
    @FXML
    private Button nutDoiVaiTro;
    @FXML
    private Button nutKhoa;
    @FXML
    private Button nutDatLaiMatKhau;
    @FXML
    private KhungNut khungDoiVaiTro;
    @FXML
    private KhungNut khungDatLai;
    @FXML
    private KhungNut khungKhoa;
    @FXML
    private Label thongBao;

    @FXML
    private void initialize() {
        cot(cotTenDangNhap, TaiKhoan::tenDangNhap);
        cot(cotHoTen, TaiKhoan::hoTen);
        cot(cotSoDienThoai, TaiKhoan::soDienThoai);
        cot(cotVaiTro, tk -> tk.vaiTro().getTen());
        cot(cotTrangThai, QuanLyTaiKhoanController::trangThai);
        NhanTrangThai.gan(cotTrangThai);
        moTaBang.textProperty().bind(Bindings.createStringBinding(
                () -> bangTaiKhoan.getItems().size() + " tài khoản",
                bangTaiKhoan.getItems()));
        bangTaiKhoan.widthProperty().addListener((o, cu, moi) -> {
            cotSoDienThoai.setVisible(moi.doubleValue() >= BANG_HEP);
            boolean nho = moi.doubleValue() < BANG_NHO;
            if (nho == cotTrangThai.isVisible()) {
                cotTrangThai.setVisible(!nho);
                bangTaiKhoan.refresh();
            }
        });
        CotBang.hienDuNoiDung(cotHoTen, tk -> cotTrangThai.isVisible()
                || tk.hoatDong() ? null : trangThai(tk),
                tk -> CotBang.NHAN_XAM);
        khungChiTiet.managedProperty().bind(
                khungChiTiet.visibleProperty());
        bangTaiKhoan.setPlaceholder(new Label("Chưa có tài khoản nào."));
        vaiTroMoi.getItems().setAll(VaiTro.values());
        thongBao.managedProperty().bind(thongBao.visibleProperty());
        bangTaiKhoan.getSelectionModel().selectedItemProperty()
                .addListener((o, cu, moi) -> {
                    capNhatThaoTac(moi);
                    if (moi != null && bangTaiKhoan.isFocused()) {
                        Platform.runLater(() -> GiaoDienChung.cuonToi(
                                cuonTrang, khungChiTiet));
                    }
                });
        // Chỉ bật "Đổi vai trò" khi đã chọn vai trò khác vai trò hiện tại.
        vaiTroMoi.valueProperty().addListener((o, cu, moi) -> {
            TaiKhoan tk = chon();
            nutDoiVaiTro.setDisable(vaiTroMoi.isDisabled() || tk == null
                    || moi == null || moi == tk.vaiTro());
        });
        capNhatThaoTac(null);
    }

    /** Đọc lại danh sách từ CSDL, giữ dòng đang chọn nếu còn. */
    void napDanhSach() {
        Integer idDangChon = Optional.ofNullable(chon())
                .map(TaiKhoan::id).orElse(null);
        try {
            bangTaiKhoan.getItems().setAll(
                    taiKhoanService.danhSachTaiKhoan());
            CotBang.daTai(bangTaiKhoan);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bangTaiKhoan.getItems().clear();
            CotBang.chuaTaiDuoc(bangTaiKhoan, CotBang.CHUA_TAI_MO_LAI);
            hienThongBao(loi.getMessage(), KIEU_LOI);
            return;
        }
        if (idDangChon != null) {
            chonTheoId(idDangChon);
        }
        CotBang.chonDongDau(bangTaiKhoan);
    }

    @FXML
    private void doiVaiTro() {
        TaiKhoan tk = chon();
        VaiTro moi = vaiTroMoi.getValue();
        if (tk == null || moi == null || moi == tk.vaiTro()) {
            return;
        }
        if (!HopThoai.hoiLai("Đổi vai trò của “" + tk.tenDangNhap() + "”?",
                tk.hoTen() + " sẽ chuyển từ " + tk.vaiTro().getTen() + " sang "
                        + moi.getTen() + ". Danh mục chức năng của người này "
                        + "thay đổi khi chuyển sang màn hình "
                        + "khác.", "Đổi vai trò", "Hủy")) {
            return;
        }
        lam(() -> {
            TaiKhoan sau = taiKhoanService.doiVaiTro(tk.id(), moi);
            return "Đã đổi vai trò của “" + sau.tenDangNhap() + "” thành "
                    + sau.vaiTro().getTen() + ".";
        }, tk.id());
    }

    @FXML
    private void khoaHoacMoKhoa() {
        TaiKhoan tk = chon();
        if (tk == null) {
            return;
        }
        boolean khoa = tk.hoatDong();
        if (khoa && !HopThoai.xacNhan(
                "Khóa tài khoản “" + tk.tenDangNhap() + "”?",
                tk.hoTen() + " sẽ không thể đăng nhập cho đến khi tài khoản "
                        + "được mở khóa. Nếu đang sử dụng, người này sẽ bị "
                        + "đăng xuất khi chuyển sang màn hình "
                        + "khác.", "Khóa tài khoản")) {
            return;
        }
        lam(() -> {
            TaiKhoan sau = taiKhoanService.khoaTaiKhoan(tk.id(), khoa);
            return (khoa ? "Đã khóa" : "Đã mở khóa") + " tài khoản “"
                    + sau.tenDangNhap() + "”.";
        }, tk.id());
    }

    @FXML
    private void datLaiMatKhau() {
        TaiKhoan tk = chon();
        if (tk == null) {
            return;
        }
        if (!HopThoai.xacNhan(
                "Đặt lại mật khẩu của “" + tk.tenDangNhap() + "”?",
                "Mật khẩu hiện tại của " + tk.hoTen() + " sẽ không còn hiệu "
                + "lực. Hệ thống tạo một mật khẩu tạm và chỉ hiển thị một "
                + "lần.", "Đặt lại mật khẩu")) {
            return;
        }
        String[] matKhauTam = new String[1];
        lam(() -> {
            matKhauTam[0] = taiKhoanService.datLaiMatKhau(tk.id());
            return "Đã đặt lại mật khẩu của “" + tk.tenDangNhap() + "”.";
        }, tk.id());
        if (matKhauTam[0] != null) {
            hienMatKhauTam(tk, matKhauTam[0]);
        }
    }

    /** Một thao tác trả về câu báo thành công. */
    @FunctionalInterface
    private interface ThaoTac {
        String lam();
    }

    private void lam(ThaoTac thaoTac, int idChon) {
        thongBao.setVisible(false);
        try {
            String cau = thaoTac.lam();
            napDanhSach();
            chonTheoId(idChon);
            hienThongBao(cau, KIEU_THANH_CONG);
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl loi) {
            napDanhSach();
            chonTheoId(idChon);
            hienThongBao(loi.getMessage(), KIEU_LOI);
        }
    }

    /** Bật, tắt và đổi chữ các nút theo tài khoản đang chọn. */
    private void capNhatThaoTac(TaiKhoan tk) {
        int toi = PhienDangNhap.nguoiDung().map(NguoiDung::id).orElse(-1);
        boolean khongChon = tk == null;
        boolean laToi = !khongChon && tk.id() == toi;
        String nhac = khongChon ? "Chọn một tài khoản trong bảng để tiếp tục."
                : "";
        khungDoiVaiTro.setNhac(laToi ? "Không thể tự đổi vai trò của tài "
                + "khoản đang sử dụng."
                : khongChon ? nhac : "Chọn vai trò khác vai trò hiện tại để "
                + "tiếp tục.");
        khungKhoa.setNhac(laToi
                ? "Không thể tự khóa tài khoản đang sử dụng." : nhac);
        khungDatLai.setNhac(laToi ? "Đổi mật khẩu của mình ở tab “Tài khoản "
                + "của tôi”." : nhac);
        khungChiTiet.setVisible(!khongChon);
        if (!khongChon) {
            tenChiTiet.setText(tk.hoTen());
            Map<String, String> cacO = new LinkedHashMap<>();
            cacO.put("Tên đăng nhập", tk.tenDangNhap());
            cacO.put("Trạng thái", trangThai(tk));
            cacO.put("Số điện thoại", tk.soDienThoai());
            LuoiThongTin.hien(luoiChiTiet, cacO);
        }
        boolean tat = khongChon || laToi;
        vaiTroMoi.setDisable(tat);
        nutKhoa.setDisable(tat);
        nutDatLaiMatKhau.setDisable(tat);
        vaiTroMoi.setValue(khongChon ? null : tk.vaiTro());
        nutDoiVaiTro.setDisable(true);
        boolean daKhoa = !khongChon && !tk.hoatDong();
        nutKhoa.setText(daKhoa ? "Mở khóa tài khoản" : "Khóa tài khoản");
        nutKhoa.getStyleClass().remove("nut-nguy-hiem");
        if (!daKhoa) {
            nutKhoa.getStyleClass().add("nut-nguy-hiem");
        }
    }

    /**
     * Hiện mật khẩu tạm một lần (giả định 18). Ô chỉ đọc để chọn, chép
     * được; đóng hộp thoại là không xem lại được nữa.
     */
    private static void hienMatKhauTam(TaiKhoan tk, String matKhauTam) {
        TextField o = new TextField(matKhauTam);
        o.setEditable(false);
        o.setId("matKhauTam");
        Label huongDan = new Label("Báo mật khẩu này cho " + tk.hoTen() + " và "
                + "nhắc đổi mật khẩu ngay sau khi đăng nhập, ở tab “Tài khoản "
                + "của tôi”. Mật khẩu chỉ hiển thị một lần; sau khi đóng hộp "
                + "thoại, không thể xem lại.");
        huongDan.setWrapText(true);
        huongDan.setMinHeight(Region.USE_PREF_SIZE);
        Platform.runLater(() -> {
            o.requestFocus();
            o.selectAll();
        });
        HopThoai.baoThanhCong("Mật khẩu tạm của “" + tk.tenDangNhap() + "”",
                new VBox(12, o, huongDan));
    }

    private TaiKhoan chon() {
        return bangTaiKhoan.getSelectionModel().getSelectedItem();
    }

    private void chonTheoId(int id) {
        for (TaiKhoan tk : bangTaiKhoan.getItems()) {
            if (tk.id() == id) {
                bangTaiKhoan.getSelectionModel().select(tk);
                capNhatThaoTac(tk);
                return;
            }
        }
    }

    private static String trangThai(TaiKhoan tk) {
        return tk.hoatDong() ? "Đang hoạt động" : "Đã khóa";
    }

    private static void cot(TableColumn<TaiKhoan, String> cot,
            Function<TaiKhoan, String> giaTri) {
        cot.setCellValueFactory(o -> new ReadOnlyStringWrapper(
                giaTri.apply(o.getValue())));
    }

    private void hienThongBao(String cau, String kieu) {
        if (KIEU_THANH_CONG.equals(kieu)) {
            thongBao.setVisible(false);
            ThanhCongNoi.bao(thongBao, cau);
            return;
        }
        thongBao.getStyleClass().remove(kieu);
        thongBao.getStyleClass().add(kieu);
        thongBao.setText(cau);
        thongBao.setVisible(true);
    }
}
