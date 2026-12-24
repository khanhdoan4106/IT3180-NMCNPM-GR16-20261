package com.bluemoon.controller;

import com.bluemoon.dao.BienLaiDaoJdbc;
import com.bluemoon.dao.CuDanDaoJdbc;
import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDaoJdbc;
import com.bluemoon.dao.PhuongTienDaoJdbc;
import com.bluemoon.dao.TamTruTamVangDaoJdbc;
import com.bluemoon.dao.ThongKeDaoJdbc;
import com.bluemoon.dao.TraCuuPhiDaoJdbc;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.DotCuTru;
import com.bluemoon.model.HoChuaDongDu;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.LocDotCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.SoLieuCuDan;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.CuDanService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NoDongService;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.TamTruTamVangService;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.util.BeRongCot;
import com.bluemoon.util.BieuDoCotCoNhan;
import com.bluemoon.util.BieuTuong;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Trang chính ({@code trang-chinh.fxml}). Quản trị viên xem số cư dân, tiền
 * thu và công nợ; Thủ quỹ có bảng công việc: tiền mình thu hôm nay, hộ cần
 * thu, phiếu vừa lập. Biểu đồ thu phí sáu tháng dùng chung.
 */
public class TrangChinhController {

    private static final String KIEU_GON = "gon";
    /** Màn hình ở khung Tác vụ nhanh của từng vai trò, theo thứ tự hiện. */
    private static final Map<VaiTro, List<ManHinh>> TAC_VU_NHANH = Map.of(
            VaiTro.QUAN_TRI, List.of(ManHinh.THU_PHI, ManHinh.HO_GIA_DINH,
                    ManHinh.NHAN_KHAU, ManHinh.NO_DONG,
                    ManHinh.BAO_CAO_THU),
            VaiTro.THU_QUY, List.of(ManHinh.THU_PHI, ManHinh.PHIEU_THU,
                    ManHinh.NO_DONG, ManHinh.CHOT_CONG_NO,
                    ManHinh.BAO_CAO_THU));

    /** Số dòng nhiều nhất của bảng "Hộ cần thu". */
    static final int SO_HO_CAN_THU = 8;

    /** Số phiếu ở bảng "Phiếu tôi vừa lập". */
    static final int SO_PHIEU_VUA_LAP = 5;

    /** Bảng phiếu hẹp hơn mức này thì ẩn cột ngày giờ. */
    private static final double BANG_PHIEU_HEP = 640;

    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Cạnh biểu tượng trên nút tác vụ nhanh (điểm ảnh). */
    private static final double CANH_BIEU_TUONG_TAC_VU = 20;

    /** Hẹp hơn mức này thì thẻ bớt lề để vẫn vừa một hàng. */
    private static final double THE_GON = 1160;

    /** Hẹp hơn mức này thì bốn thẻ xếp hai hàng. */
    private static final double THE_HAI_HANG = 900;

    /** Chiều cao đầu bảng và một dòng của hai bảng công việc. */
    private static final double CAO_DAU_BANG = 37;
    private static final double CAO_DONG = 33.5;

    /** Phần trăm bề rộng của bảng "Hộ cần thu" khi hai bảng cạnh nhau. */
    private static final double RONG_BANG_CAN_THU = 48;

    /** Phần trăm bề rộng của thẻ có dòng tiền mặt, chuyển khoản. */
    private static final double RONG_THE_TOI_THU = 28;

    /** Rê chuột vào cột bao lâu thì hiện số tiền. */
    private static final Duration CHO_HIEN_SO = Duration.millis(200);

    /** Thay chữ số khi chưa đọc được dữ liệu. */
    private static final String CHUA_CO_SO = "–";

    /** Chữ trên đầu cột của tháng đã chốt mà không ai phải nộp gì. */
    static final String KHONG_PHAI_NOP = "Không có\nkhoản\nphải nộp";

    private final CuDanService cuDanService;
    private final ThongKeService thongKeService;
    private final ChotCongNoService chotCongNoService;
    private final TraCuuPhiService traCuuPhiService;
    private final BienLaiService bienLaiService;
    private final TamTruTamVangService cuTruService;
    private final VaiTro vaiTro = PhienDangNhap.nguoiDung()
            .map(NguoiDung::vaiTro).orElse(null);
    private final NumberFormat dinhDangSo =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));

    @FXML
    private Label soHo;
    @FXML
    private Label soNhanKhau;
    @FXML
    private Label tongThuThang;
    @FXML
    private Label thuHoThang;
    @FXML
    private Label tongConNo;
    @FXML
    private Label soHoNoLau;
    @FXML
    private Label congNoThangNay;
    @FXML
    private GridPane luoiThe;
    @FXML
    private VBox theHo;
    @FXML
    private VBox theNhanKhau;
    @FXML
    private VBox theDaThu;
    @FXML
    private VBox theConNo;
    @FXML
    private FlowPane hangCuTru;
    @FXML
    private Hyperlink soTamVang;
    @FXML
    private Hyperlink soTamTru;
    @FXML
    private VBox theToiThu;
    @FXML
    private Label toiThuHomNay;
    @FXML
    private Label toiThuTheoHinhThuc;
    @FXML
    private VBox theHoChuaDu;
    @FXML
    private Label soHoChuaDu;
    @FXML
    private Label thangHoChuaDu;
    @FXML
    private GridPane khungCongViec;
    @FXML
    private TableView<HoTraCuuPhi> bangCanThu;
    @FXML
    private VBox khungPhieu;
    @FXML
    private Label soHoCanThu;
    @FXML
    private TableColumn<HoTraCuuPhi, String> cotCanHo;
    @FXML
    private TableColumn<HoTraCuuPhi, String> cotChuHo;
    @FXML
    private TableColumn<HoTraCuuPhi, String> cotSoThangNo;
    @FXML
    private TableColumn<HoTraCuuPhi, String> cotTongNo;
    @FXML
    private TableView<BienLai> bangPhieu;
    @FXML
    private TableColumn<BienLai, String> cotSoPhieu;
    @FXML
    private TableColumn<BienLai, String> cotPhieuCanHo;
    @FXML
    private TableColumn<BienLai, String> cotPhieuLuc;
    @FXML
    private TableColumn<BienLai, String> cotPhieuTien;
    @FXML
    private TableColumn<BienLai, String> cotPhieuTrangThai;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private HBox hangNhacChot;
    @FXML
    private Label cauNhacChot;
    @FXML
    private Label ghiChuNhacChot;
    @FXML
    private Button nutChot;
    @FXML
    private BieuDoCotCoNhan bieuDoCongNo;
    @FXML
    private HBox khungTacVuNhanh;
    @FXML
    private FlowPane hangTacVuNhanh;

    /** Các tháng đang được nhắc chốt, cũ nhất trước. */
    private List<YearMonth> thangChuaChot = List.of();

    /** Sang ngày mới thì đọc lại số; giữ ở đây để không bị thu hồi sớm. */
    private final ChangeListener<LocalDate> khiSangNgay =
            (o, cu, moi) -> taiLai();

    /** Dùng các DAO JDBC mặc định. */
    public TrangChinhController() {
        this(new CuDanService(new CuDanDaoJdbc()),
                new ThongKeService(new ThongKeDaoJdbc()),
                new ChotCongNoService(new HoGiaDinhDaoJdbc(),
                        new KhoanPhiDaoJdbc(), new PhuongTienDaoJdbc(),
                        new DotThuDaoJdbc(), new PhaiNopDaoJdbc()),
                new TraCuuPhiService(new TraCuuPhiDaoJdbc()),
                new BienLaiService(new BienLaiDaoJdbc()),
                new TamTruTamVangService(new TamTruTamVangDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param cuDan số hộ, số nhân khẩu
     * @param thongKe tiền thu, công nợ
     * @param chot các tháng chưa chốt
     * @param traCuuPhi hộ còn nợ
     * @param bienLai phiếu vừa lập
     * @param cuTru đợt tạm trú, tạm vắng
     */
    TrangChinhController(CuDanService cuDan, ThongKeService thongKe,
            ChotCongNoService chot, TraCuuPhiService traCuuPhi,
            BienLaiService bienLai, TamTruTamVangService cuTru) {
        this.cuDanService = cuDan;
        this.thongKeService = thongKe;
        this.chotCongNoService = chot;
        this.traCuuPhiService = traCuuPhi;
        this.bienLaiService = bienLai;
        this.cuTruService = cuTru;
    }

    @FXML
    private void initialize() {
        for (Node nut : List.of(theHo, theNhanKhau, theToiThu, theHoChuaDu,
                khungCongViec, hangCuTru)) {
            nut.managedProperty().bind(nut.visibleProperty());
        }
        for (Node nut : List.of(theToiThu, theHoChuaDu, khungCongViec)) {
            nut.setVisible(laThuQuy());
        }
        theHo.setVisible(!laThuQuy());
        theNhanKhau.setVisible(!laThuQuy());
        hangCuTru.setVisible(ManHinh.TAM_TRU_TAM_VANG.duocMo(vaiTro));
        if (laThuQuy()) {
            // Nhường chỗ cho hai bảng: băng nhắc còn một dòng.
            hangNhacChot.getStyleClass().add(KIEU_GON);
            ghiChuNhacChot.setVisible(false);
            ghiChuNhacChot.setManaged(false);
        }
        cauHinhBang();
        luoiThe.widthProperty().addListener((o, cu, moi) -> xepThe(
                moi.doubleValue()));
        ganCacThe();
        HomNay.ngay().addListener(new WeakChangeListener<>(khiSangNgay));
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        hangNhacChot.managedProperty().bind(hangNhacChot.visibleProperty());
        khungTacVuNhanh.managedProperty().bind(
                khungTacVuNhanh.visibleProperty());
        // ui.md "Quy tắc biểu đồ": tính lại bề rộng cột khi trục X đổi
        // cỡ (cửa sổ đổi cỡ, chú giải xuống dòng...).
        bieuDoCongNo.getXAxis().widthProperty().addListener(
                o -> chinhBeRongCot());
        taoTacVuNhanh();
        taiLai();
    }

    private boolean laThuQuy() {
        return vaiTro == VaiTro.THU_QUY;
    }

    /** Bảng công việc của Thủ quỹ: bấm một dòng là mở đúng hộ, phiếu. */
    private void cauHinhBang() {
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo()));
        cotSoThangNo.setCellValueFactory(d -> new SimpleStringProperty(
                Integer.toString(d.getValue().soThangNo())));
        cotTongNo.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tongNo())));
        GiaoDienChung.khiChonDong(bangCanThu,
                ho -> DieuHuong.yeuCauMo(ManHinh.THU_PHI, ho));
        cotSoPhieu.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().soBienLai()));
        cotPhieuCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotPhieuLuc.setCellValueFactory(d -> new SimpleStringProperty(
                NGAY_GIO.format(d.getValue().thoiDiem())));
        cotPhieuTien.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tongTien())));
        cotPhieuTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().daHuy() ? BienLaiController.DA_HUY
                        : BienLaiController.CON_HIEU_LUC));
        NhanTrangThai.gan(cotPhieuTrangThai);
        for (TableView<?> bang : List.of(bangCanThu, bangPhieu)) {
            // Đủ chỗ cho mọi dòng ngay từ đầu: không có thanh cuộn thì tên
            // chủ hộ không bị ép xuống dòng.
            bang.minHeightProperty().bind(Bindings.createDoubleBinding(
                    () -> Math.max(bang.getPrefHeight(), CAO_DAU_BANG
                            + CAO_DONG * bang.getItems().size()),
                    bang.prefHeightProperty(), bang.getItems()));
        }
        GiaoDienChung.khiChonDong(bangPhieu,
                phieu -> DieuHuong.yeuCauMo(ManHinh.PHIEU_THU, phieu));
        bangPhieu.widthProperty().addListener((o, cu, moi) ->
                cotPhieuLuc.setVisible(moi.doubleValue()
                        >= BANG_PHIEU_HEP));
    }

    /**
     * Các màn ở khung Tác vụ nhanh của vai trò, theo thứ tự hiện.
     *
     * @param vaiTro vai trò người đăng nhập
     * @return danh sách màn hình
     */
    static List<ManHinh> tacVuNhanh(VaiTro vaiTro) {
        return TAC_VU_NHANH.get(vaiTro);
    }

    private void taoTacVuNhanh() {
        List<ManHinh> cacMan = vaiTro == null ? List.of()
                : tacVuNhanh(vaiTro);
        for (ManHinh manHinh : cacMan) {
            Button nut = new Button(manHinh.getTen());
            nut.getStyleClass().add("nut-tac-vu");
            String duongVe = BieuTuong.cua(manHinh);
            if (duongVe != null) {
                nut.setGraphic(BieuTuong.tao(duongVe, CANH_BIEU_TUONG_TAC_VU));
            }
            nut.setMinWidth(Button.USE_PREF_SIZE);
            nut.setOnAction(e -> DieuHuong.yeuCauMo(manHinh));
            hangTacVuNhanh.getChildren().add(nut);
        }
        khungTacVuNhanh.setVisible(!cacMan.isEmpty());
    }

    /**
     * Bốn thẻ một hàng, đủ chỗ cho "999.999.999 đ"; cửa sổ nhỏ nhất thì hai
     * hàng hai thẻ.
     */
    private void xepThe(double rong) {
        boolean haiHang = rong < THE_HAI_HANG;
        List<VBox> cacThe = laThuQuy()
                ? List.of(theToiThu, theDaThu, theConNo, theHoChuaDu)
                : List.of(theHo, theNhanKhau, theDaThu, theConNo);
        int moiHang = haiHang ? 2 : cacThe.size();
        for (int i = 0; i < cacThe.size(); i++) {
            GridPane.setConstraints(cacThe.get(i), i % moiHang, i / moiHang);
        }
        luoiThe.getColumnConstraints().clear();
        for (int i = 0; i < moiHang; i++) {
            ColumnConstraints cot = new ColumnConstraints();
            cot.setPercentWidth(!laThuQuy() || haiHang ? 100.0 / moiHang
                    : i == 0 ? RONG_THE_TOI_THU
                    : (100 - RONG_THE_TOI_THU) / (moiHang - 1));
            luoiThe.getColumnConstraints().add(cot);
        }
        khungCongViec.getColumnConstraints().clear();
        for (int i = 0; i < (haiHang ? 1 : 2); i++) {
            ColumnConstraints cot = new ColumnConstraints();
            cot.setPercentWidth(haiHang ? 100
                    : i == 0 ? RONG_BANG_CAN_THU : 100 - RONG_BANG_CAN_THU);
            khungCongViec.getColumnConstraints().add(cot);
        }
        GridPane.setConstraints(khungPhieu, haiHang ? 0 : 1, haiHang ? 1 : 0);
        luoiThe.getStyleClass().remove(KIEU_GON);
        if (rong < THE_GON) {
            luoiThe.getStyleClass().add(KIEU_GON);
        }
    }

    private void ganCacThe() {
        ganThe(theHo, ManHinh.HO_GIA_DINH, null, vaiTro);
        ganThe(theNhanKhau, ManHinh.NHAN_KHAU, null, vaiTro);
        ganThe(theDaThu, ManHinh.BAO_CAO_THU, null, vaiTro);
        // Mở Hộ nợ đọng ở mức từ 1 tháng để Tổng nợ khớp số trên thẻ.
        ganThe(theConNo, ManHinh.NO_DONG, 1, vaiTro);
        ganThe(theToiThu, ManHinh.PHIEU_THU, null, vaiTro);
        for (Hyperlink so : List.of(soTamVang, soTamTru)) {
            // Bấm số này thì không mở màn Nhân khẩu của cả thẻ.
            so.setOnMouseClicked(MouseEvent::consume);
        }
        soTamVang.setOnAction(e -> DieuHuong.yeuCauMo(
                ManHinh.TAM_TRU_TAM_VANG, LocDotCuTru.DANG_TAM_VANG));
        soTamTru.setOnAction(e -> DieuHuong.yeuCauMo(
                ManHinh.TAM_TRU_TAM_VANG, LocDotCuTru.DANG_TAM_TRU));
    }

    /**
     * Cho thẻ mở được màn liên quan bằng chuột, Enter hoặc phím cách. Vai
     * trò không được mở màn đó thì thẻ chỉ để đọc.
     */
    private static void ganThe(VBox the, ManHinh manHinh, Object moSan,
            VaiTro vaiTro) {
        if (!manHinh.duocMo(vaiTro)) {
            return;
        }
        the.getStyleClass().add("bam-duoc");
        the.setFocusTraversable(true);
        the.setAccessibleRole(AccessibleRole.BUTTON);
        the.setAccessibleText("Mở " + manHinh.getTen());
        Tooltip.install(the, new Tooltip("Mở " + manHinh.getTen()));
        the.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY
                    && !trongNut(e.getTarget(), the)) {
                DieuHuong.yeuCauMo(manHinh, moSan);
            }
        });
        the.setOnKeyPressed(e -> {
            if (e.getTarget() == the && (e.getCode() == KeyCode.ENTER
                    || e.getCode() == KeyCode.SPACE)) {
                e.consume();
                DieuHuong.yeuCauMo(manHinh, moSan);
            }
        });
    }

    /** Bấm vào nút (?) trong thẻ thì chỉ mở hộp giải thích. */
    private static boolean trongNut(Object dich, VBox the) {
        for (Node nut = dich instanceof Node n ? n : null;
                nut != null && nut != the; nut = nut.getParent()) {
            if (nut instanceof ButtonBase) {
                return true;
            }
        }
        return false;
    }

    /**
     * Nạp lại số liệu. Số hộ, số nhân khẩu, bảng công việc và phần thống kê
     * thu (tổng thu, tỷ lệ thu, biểu đồ) đọc riêng: phần này lỗi thì phần
     * kia vẫn hiện.
     */
    @FXML
    private void taiLai() {
        hienNhacChot();
        String loiCuDan = laThuQuy() ? taiCongViec() : taiSoLieuCuDan();
        String loiThongKe = taiThongKeThu();
        String loi = loiCuDan != null ? loiCuDan : loiThongKe;
        thongBaoLoi.setText(loi == null ? "" : loi);
        thongBaoLoi.setVisible(loi != null);
    }

    /** Trả về câu báo lỗi, hoặc {@code null} khi đọc được. */
    private String taiSoLieuCuDan() {
        try {
            SoLieuCuDan soLieu = cuDanService.laySoLieu();
            soHo.setText(dinhDangSo.format(soLieu.soHo()));
            soNhanKhau.setText(dinhDangSo.format(soLieu.soNhanKhau()));
            hienSoCuTru();
            return null;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            soHo.setText(CHUA_CO_SO);
            soNhanKhau.setText(CHUA_CO_SO);
            hangCuTru.setVisible(false);
            return loi.getMessage();
        }
    }

    /** Cùng cách đếm với dải số ở màn Tạm trú, tạm vắng (giả định 90). */
    private void hienSoCuTru() {
        boolean duocXem = ManHinh.TAM_TRU_TAM_VANG.duocMo(vaiTro);
        if (duocXem) {
            LocalDate homNay = HomNay.ngay().get();
            List<DotCuTru> cacDot = cuTruService.layTatCa(homNay);
            soTamVang.setText("Đang tạm vắng " + cacDot.stream().filter(
                    d -> LocDotCuTru.DANG_TAM_VANG.khop(d, homNay)).count()
                    + ",");
            soTamTru.setText("tạm trú " + cacDot.stream().filter(
                    d -> LocDotCuTru.DANG_TAM_TRU.khop(d, homNay)).count());
        }
        hangCuTru.setVisible(duocXem);
    }

    /**
     * Bảng công việc của Thủ quỹ. Trả về câu báo lỗi, hoặc {@code null}
     * khi đọc được.
     */
    private String taiCongViec() {
        try {
            ThuTrongNgay thu = thongKeService.toiThuHomNay();
            toiThuHomNay.setText(SoTien.dinhDangDong(thu.tong()));
            toiThuTheoHinhThuc.setText(cauToiThu(thu));
            Optional<HoChuaDongDu> chuaDu = thongKeService.hoChuaDongDu();
            soHoChuaDu.setText(chuaDu.map(h -> h.chuaDu() + "/" + h.tongHo()
                    + " hộ").orElse(CHUA_CO_SO));
            thangHoChuaDu.setText(chuaDu.map(h -> "Tháng "
                    + ChotCongNoService.DINH_DANG_THANG.format(h.thang()))
                    .orElse("Chưa chốt tháng nào"));
            if (chuaDu.isPresent()
                    && !theHoChuaDu.getStyleClass().contains("bam-duoc")) {
                ganThe(theHoChuaDu, ManHinh.THONG_KE_KHOAN_THU,
                        chuaDu.get().thang(), vaiTro);
            }
            List<HoTraCuuPhi> conNo = traCuuPhiService.timHo("").stream()
                    .filter(HoTraCuuPhi::conNo)
                    .sorted(HoTraCuuPhi.NO_LAU_TRUOC).toList();
            soHoCanThu.setText(GiaoDienChung.soDong(
                    Math.min(SO_HO_CAN_THU, conNo.size()), conNo.size(),
                    "hộ"));
            CotBang.daTai(bangCanThu);
            bangCanThu.getItems().setAll(conNo.stream()
                    .limit(SO_HO_CAN_THU).toList());
            CotBang.daTai(bangPhieu);
            bangPhieu.getItems().setAll(
                    bienLaiService.phieuToiVuaLap(SO_PHIEU_VUA_LAP));
            return null;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            toiThuHomNay.setText(CHUA_CO_SO);
            toiThuTheoHinhThuc.setText("");
            soHoChuaDu.setText(CHUA_CO_SO);
            thangHoChuaDu.setText("");
            soHoCanThu.setText("");
            for (TableView<?> bang : List.of(bangCanThu, bangPhieu)) {
                bang.getItems().clear();
                CotBang.chuaTaiDuoc(bang);
            }
            return loi.getMessage();
        }
    }

    /**
     * Dòng phụ ở thẻ "Tôi thu hôm nay".
     *
     * @param thu tiền đã thu trong ngày
     * @return vd "4 phiếu: tiền mặt 1.000 đ, chuyển khoản 2.000 đ",
     *         chuyển khoản ở dòng thứ hai
     */
    static String cauToiThu(ThuTrongNgay thu) {
        return thu.soPhieu() == 0 ? "Chưa lập phiếu nào"
                : thu.soPhieu() + " phiếu: tiền mặt "
                + SoTien.dinhDangDong(thu.tienMat()) + ",\nchuyển khoản "
                + SoTien.dinhDangDong(thu.chuyenKhoan());
    }

    /** Trả về câu báo lỗi, hoặc {@code null} khi đọc được. */
    private String taiThongKeThu() {
        try {
            tongThuThang.setText(dinhDangSo.format(
                    thongKeService.tongThuThangHienTai()) + " đ");
            thuHoThang.setText("Theo ngày thu, chưa gồm thu hộ "
                    + dinhDangSo.format(thongKeService.thuHoThangHienTai())
                    + " đ");
            CongNoConLai conNo = thongKeService.congNoConLai();
            tongConNo.setText(dinhDangSo.format(conNo.tongNo()) + " đ");
            soHoNoLau.setText(dinhDangSo.format(conNo.soHoNoLau())
                    + " hộ nợ từ " + NoDongService.SO_THANG_NO_TOI_THIEU
                    + " tháng");
            hienBieuDoCongNo(thongKeService.congNoSauThangGanNhat());
            return null;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            tongThuThang.setText(CHUA_CO_SO);
            tongConNo.setText(CHUA_CO_SO);
            thuHoThang.setText("");
            soHoNoLau.setText("");
            congNoThangNay.setText("");
            bieuDoCongNo.setData(FXCollections.observableArrayList());
            bieuDoCongNo.datChuDauCot(Map.of());
            return loi.getMessage();
        }
    }

    private void hienBieuDoCongNo(List<ThongKeCongNoThang> cacThang) {
        XYChart.Series<String, Number> dungHan = new XYChart.Series<>();
        dungHan.setName("Thu đúng hạn");
        XYChart.Series<String, Number> treHan = new XYChart.Series<>();
        treHan.setName("Thu trễ hạn");
        XYChart.Series<String, Number> conNo = new XYChart.Series<>();
        conNo.setName("Còn nợ");

        for (ThongKeCongNoThang thang : cacThang) {
            String nhan = nhanMoc(thang);
            themDuLieu(dungHan, nhan, thang.thuDungHan(),
                    "Thu đúng hạn");
            themDuLieu(treHan, nhan, thang.thuTreHan(),
                    "Thu trễ hạn");
            themDuLieu(conNo, nhan, thang.conNo(), "Còn nợ");
        }
        bieuDoCongNo.setData(FXCollections.observableArrayList(
                dungHan, treHan, conNo));
        bieuDoCongNo.datChuDauCot(tyLeTrenDauCot(cacThang));
        chinhBeRongCot();

        congNoThangNay.setText(cauCongNoThang(
                cacThang.get(cacThang.size() - 1)));
    }

    /**
     * Dòng công nợ của tháng này ở khung biểu đồ; tính theo tháng của
     * khoản nên khác số "Đã thu tháng này" tính theo ngày thu.
     *
     * @param thang số liệu của tháng
     * @return vd "Công nợ tháng 12/2026: đã thu 1.000 / 2.000 đ (50%)"
     */
    static String cauCongNoThang(ThongKeCongNoThang thang) {
        String dau = "Công nợ tháng " + ChotCongNoService.DINH_DANG_THANG
                .format(thang.thang()) + ": ";
        if (!thang.daChot()) {
            return dau + "chưa chốt";
        }
        if (thang.tongPhaiNop().signum() == 0) {
            return dau + "không có khoản phải nộp";
        }
        return dau + "đã thu " + SoTien.dinhDangDong(thang.thuDungHan()
                .add(thang.thuTreHan())).replace(" đ", "") + " / "
                + SoTien.dinhDangDong(thang.tongPhaiNop()) + " ("
                + thang.tyLeThu() + "%)";
    }

    /**
     * Nhãn mốc trên trục X: "MM/yyyy", tháng chưa chốt thêm dòng
     * "Chưa chốt".
     *
     * @param thang số liệu của tháng
     * @return nhãn mốc
     */
    static String nhanMoc(ThongKeCongNoThang thang) {
        String nhan = String.format(Locale.ROOT, "%02d/%d",
                thang.thang().getMonthValue(), thang.thang().getYear());
        return thang.daChot() ? nhan : nhan + "\nChưa chốt";
    }

    /**
     * Chữ trên đầu cột: tỷ lệ thu của mỗi tháng đã chốt, lấy từ
     * {@link ThongKeCongNoThang#tyLeThu()} (giả định 46). Tháng chưa chốt
     * không ghi.
     *
     * @param cacThang số liệu sáu tháng, theo thứ tự trên trục X
     * @return chữ theo nhãn mốc
     */
    static Map<String, String> tyLeTrenDauCot(
            List<ThongKeCongNoThang> cacThang) {
        Map<String, String> ketQua = new LinkedHashMap<>();
        for (ThongKeCongNoThang thang : cacThang) {
            if (thang.daChot()) {
                ketQua.put(nhanMoc(thang), thang.tongPhaiNop().signum() == 0
                        ? KHONG_PHAI_NOP : thang.tyLeThu() + "%");
            }
        }
        return ketQua;
    }

    /**
     * Đặt khoảng trống giữa hai cột để cột rộng 45% khoảng mốc, tối đa
     * 72 px ({@link BeRongCot}). Cột chồng nên không có khoảng giữa các
     * chuỗi trong một mốc.
     */
    private void chinhBeRongCot() {
        int soMoc = bieuDoCongNo.getData().isEmpty() ? 0
                : bieuDoCongNo.getData().get(0).getData().size();
        bieuDoCongNo.setCategoryGap(BeRongCot.khoangGiuaCot(
                bieuDoCongNo.getXAxis().getWidth(), soMoc));
    }

    private void themDuLieu(XYChart.Series<String, Number> chuoi,
            String nhan, BigDecimal soTien, String tenChuoi) {
        XYChart.Data<String, Number> duLieu = new XYChart.Data<>(
                nhan, soTien.doubleValue() / 1_000_000d);
        duLieu.nodeProperty().addListener((observable, cu, moi) -> {
            if (moi != null) {
                Tooltip chuThich = new Tooltip(chuThichCot(nhan, tenChuoi,
                        soTien));
                chuThich.setShowDelay(CHO_HIEN_SO);
                Tooltip.install(moi, chuThich);
            }
        });
        chuoi.getData().add(duLieu);
    }

    /**
     * Chữ hiện khi rê chuột vào một phần của cột.
     *
     * @param thang nhãn tháng, vd "12/2026"
     * @param tenPhan tên phần trong chú giải
     * @param soTien số tiền đủ, không làm tròn
     * @return vd "Tháng 12/2026, Còn nợ: 67.214.000 đ"
     */
    static String chuThichCot(String thang, String tenPhan,
            BigDecimal soTien) {
        return "Tháng " + thang + ", " + tenPhan + ": "
                + SoTien.dinhDangDong(soTien);
    }

    /** Giả định 15, 84: nhắc tháng này và các tháng bị bỏ quên. */
    private void hienNhacChot() {
        thangChuaChot = chotCongNoService.cacThangChuaChot();
        hangNhacChot.setVisible(!thangChuaChot.isEmpty());
        if (!thangChuaChot.isEmpty()) {
            cauNhacChot.setText(ChotCongNoService.cauNhacChot(thangChuaChot));
            nutChot.setText("Mở chốt tháng " + ChotCongNoService
                    .DINH_DANG_THANG.format(thangChuaChot.get(0)));
        }
    }

    @FXML
    private void moChotCongNo() {
        DieuHuong.yeuCauMo(ManHinh.CHOT_CONG_NO, thangChuaChot.get(0));
    }
}
