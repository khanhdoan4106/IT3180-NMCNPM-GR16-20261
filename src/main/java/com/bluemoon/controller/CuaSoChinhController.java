package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.TaiKhoanDaoJdbc;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.DangNhapService;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.util.BieuTuong;
import com.bluemoon.util.CuaSoUngDung;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.NhomMenu;
import com.bluemoon.util.VietTat;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/**
 * Cửa sổ chính ({@code cua-so-chinh.fxml}): dựng menu trái từ
 * {@link ManHinh}, mở màn hình được chọn vào vùng thân và tô đậm mục
 * đang mở. Thanh đầu hiện người đang đăng nhập và nút Đăng xuất (US-021).
 * Menu chỉ hiện màn vai trò được mở; trước mỗi lần mở màn hình đọc lại
 * tài khoản từ CSDL (US-022, giả định 17).
 */
public class CuaSoChinhController {

    /** Cạnh biểu tượng trước tên mục menu (điểm ảnh). */
    private static final double CANH_BIEU_TUONG_MENU = 20;

    /** Chừa trên, dưới mục đang mở khi cuộn menu tới mục đó. */
    private static final double LE_CUON_MENU = 8;

    /** Ngày hôm nay ở thanh đầu, vd "Thứ Sáu, 11/12/2026". */
    private static final DateTimeFormatter NGAY_HIEN_THI = DateTimeFormatter
            .ofPattern("EEEE, dd/MM/yyyy", Locale.forLanguageTag("vi"));

    @FXML
    private ScrollPane cuonMenu;
    @FXML
    private VBox menuTrai;
    @FXML
    private StackPane vungThan;
    @FXML
    private Label duongDan;
    @FXML
    private Label ngayHomNay;
    @FXML
    private Label tenTatMenu;
    @FXML
    private Label nguoiDangNhapMenu;
    @FXML
    private Label vaiTroMenu;

    private final DangNhapService dangNhapService =
            new DangNhapService(new TaiKhoanDaoJdbc());

    private DieuHuong dieuHuong;
    private final Map<ManHinh, Button> nutMenu =
            new EnumMap<>(ManHinh.class);

    @FXML
    private void initialize() {
        dieuHuong = new DieuHuong(vungThan, CuaSoUngDung::hienDangNhap);
        DieuHuong.datCachMo(this::mo);
        CuaSoUngDung.datHoiKhiDong(this::dongYRoi);
        PhienDangNhap.nguoiDung().ifPresent(this::hienNguoiDung);
        // US-023: sửa họ tên thì thanh đầu đổi theo ngay; US-022: đổi vai
        // trò thì menu đổi theo ngay.
        PhienDangNhap.khiDoiNguoiDung(nguoiDung -> {
            hienNguoiDung(nguoiDung);
            taoMenu();
        });
        taoMenu();
        HomNay.batDau();
        ngayHomNay.textProperty().bind(Bindings.createStringBinding(
                () -> NGAY_HIEN_THI.format(HomNay.ngay().get()),
                HomNay.ngay()));
        mo(ManHinh.TRANG_CHINH);
        // Tiêu điểm đầu tiên ở menu, không rơi vào nút Đăng xuất.
        Platform.runLater(nutMenu.get(ManHinh.TRANG_CHINH)::requestFocus);
    }

    @FXML
    private void moTrangChinh() {
        mo(ManHinh.TRANG_CHINH);
    }

    private void hienNguoiDung(NguoiDung nguoiDung) {
        String hoTen = nguoiDung.hoTen();
        String vaiTro = nguoiDung.vaiTro().getTen();
        nguoiDangNhapMenu.setText(hoTen);
        vaiTroMenu.setText(vaiTro);
        tenTatMenu.setText(VietTat.tenNguoi(hoTen));
    }

    @FXML
    private void dangXuat() {
        if (!dongYRoi()) {
            return;
        }
        dangNhapService.dangXuat();
        CuaSoUngDung.hienDangNhap();
    }

    /**
     * Hỏi "Bỏ thay đổi?" khi form của màn đang mở nhập dở. Tài khoản vừa
     * bị khóa hoặc đổi vai trò thì không lưu được nữa nên không hỏi.
     *
     * @return {@code true} khi được rời màn hình
     */
    private boolean dongYRoi() {
        if (!FormNhapDo.dangDo()) {
            return true;
        }
        VaiTro truoc = vaiTroHienTai();
        try {
            dangNhapService.lamMoiPhien();
        } catch (LoiCsdl loi) {
            // Không đọc được CSDL thì vẫn hỏi, không tự bỏ dữ liệu.
        }
        return vaiTroHienTai() != truoc || FormNhapDo.dongYBo();
    }

    private static VaiTro vaiTroHienTai() {
        return PhienDangNhap.nguoiDung().map(NguoiDung::vaiTro)
                .orElse(null);
    }

    /** Dựng menu trái: chỉ các màn vai trò hiện tại được mở (US-022). */
    private void taoMenu() {
        menuTrai.getChildren().clear();
        nutMenu.clear();
        VaiTro vaiTro = vaiTroHienTai();
        NhomMenu nhomTruoc = null;
        for (ManHinh manHinh : ManHinh.values()) {
            if (!manHinh.duocMo(vaiTro)) {
                continue;
            }
            NhomMenu nhom = manHinh.getNhom();
            if (nhom != null && nhom != nhomTruoc) {
                Label tenNhom = new Label(nhom.getTen());
                tenNhom.getStyleClass().add("nhom-menu");
                menuTrai.getChildren().add(tenNhom);
                nhomTruoc = nhom;
            }
            Button nut = new Button(manHinh.getTen());
            nut.getStyleClass().add("nut-menu");
            nut.setGraphic(hinhMuc(manHinh));
            // Tên dài xuống dòng, không bị cắt ở mép menu.
            nut.setWrapText(true);
            nut.setTextAlignment(TextAlignment.LEFT);
            if (nhom != null) {
                nut.getStyleClass().add(nhom.getLopKieu());
            }
            nut.setMaxWidth(Double.MAX_VALUE);
            nut.setOnAction(e -> mo(manHinh));
            menuTrai.getChildren().add(nut);
            nutMenu.put(manHinh, nut);
        }
    }

    /**
     * Biểu tượng đứng trước tên mục menu; màn chưa có biểu tượng thì dùng
     * ô viết tắt hai chữ.
     */
    private static Node hinhMuc(ManHinh manHinh) {
        String duongVe = BieuTuong.cua(manHinh);
        if (duongVe != null) {
            Node hinh = BieuTuong.tao(duongVe, CANH_BIEU_TUONG_MENU);
            hinh.getStyleClass().add("o-bieu-tuong-menu");
            return hinh;
        }
        Label vietTat = new Label(VietTat.cua(manHinh));
        vietTat.getStyleClass().add("o-viet-tat");
        return vietTat;
    }

    private void mo(ManHinh manHinh) {
        if (!dongYRoi()) {
            return;
        }
        // Giả định 17: đọc lại tài khoản trước khi mở. Bị khóa thì đăng
        // xuất; đổi vai trò thì menu, thanh đầu đã đổi qua khiDoiNguoiDung.
        try {
            if (dangNhapService.lamMoiPhien()
                    == DangNhapService.KetQuaPhien.DA_KET_THUC) {
                CuaSoUngDung.hienDangNhap(
                        DangNhapService.BI_KHOA_KHI_DANG_DUNG);
                return;
            }
        } catch (LoiCsdl loi) {
            // Không đọc được CSDL: giữ phiên, màn hình tự báo lỗi CSDL;
            // Service vẫn kiểm quyền theo phiên hiện tại.
        }
        ManHinh daMo = dieuHuong.mo(manHinh);
        if (daMo == null) {
            return;
        }
        duongDan.setText(VietTat.duongDan(daMo));
        nutMenu.values().forEach(n -> n.getStyleClass().remove("dang-mo"));
        Button nut = nutMenu.get(daMo);
        if (nut != null) {
            nut.getStyleClass().add("dang-mo");
            // Chờ dàn xong mới biết vị trí của mục trong menu.
            Platform.runLater(() -> {
                roiMucCu(nut);
                cuonToiMuc(nut);
            });
        }
    }

    /**
     * Mở màn từ thẻ, tác vụ nhanh hay nút ở màn khác: nút vừa bấm không còn
     * nên JavaFX trả tiêu điểm về mục đầu menu; đưa sang mục của màn mới.
     * Màn mới đã tự đặt tiêu điểm vào ô của nó thì giữ nguyên.
     */
    private void roiMucCu(Button nut) {
        Node dangO = nut.getScene() == null ? nut
                : nut.getScene().getFocusOwner();
        Node cha = dangO;
        while (cha != null && cha != vungThan) {
            cha = cha.getParent();
        }
        if (cha == null && dangO != nut) {
            nut.requestFocus();
        }
    }

    /** Cuộn menu để thấy mục đang mở, kể cả khi mở từ Tác vụ nhanh. */
    private void cuonToiMuc(Button nut) {
        cuonMenu.applyCss();
        cuonMenu.layout();
        Bounds viTri = nut.getBoundsInParent();
        cuonMenu.setVvalue(viTriCuon(cuonMenu.getVvalue(),
                menuTrai.getHeight(),
                cuonMenu.getViewportBounds().getHeight(),
                viTri.getMinY() - LE_CUON_MENU,
                viTri.getMaxY() + LE_CUON_MENU));
    }

    /**
     * Vị trí thanh cuộn (0 – 1) để thấy trọn đoạn từ {@code dinh} đến
     * {@code day}, cuộn ít nhất có thể.
     *
     * @param hienTai vị trí thanh cuộn hiện tại
     * @param caoNoiDung chiều cao nội dung
     * @param caoKhung chiều cao vùng nhìn thấy
     * @param dinh mép trên của đoạn cần thấy
     * @param day mép dưới của đoạn cần thấy
     * @return vị trí thanh cuộn mới
     */
    static double viTriCuon(double hienTai, double caoNoiDung,
            double caoKhung, double dinh, double day) {
        double cuonDuoc = caoNoiDung - caoKhung;
        if (cuonDuoc <= 0) {
            return 0;
        }
        double tren = hienTai * cuonDuoc;
        if (dinh < tren) {
            tren = dinh;
        } else if (day > tren + caoKhung) {
            tren = day - caoKhung;
        }
        return Math.max(0, Math.min(1, tren / cuonDuoc));
    }
}
