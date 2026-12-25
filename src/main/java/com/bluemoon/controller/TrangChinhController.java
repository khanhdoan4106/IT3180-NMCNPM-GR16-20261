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
import com.bluemoon.util.BieuDoCotNhom;
import com.bluemoon.util.BieuDoDuong;
import com.bluemoon.util.BieuTuong;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HaiBieuDo;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.KhungBieuDo;
import com.bluemoon.util.KhungBieuDo.MucChuGiai;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.MocBieuDo;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.NutGiaiThich;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.VungMoc;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.fxml.FXML;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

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
    private static final double RONG_BANG_CAN_THU = 48.5;

    /** Bề rộng thường của cột tiền ở bảng Phiếu tôi vừa lập. */
    private static final double RONG_COT_TIEN = 124;

    /** Lề hai bên bảng và chỗ cho viền, không tính vào cột nào. */
    private static final double LE_BANG = 26;

    /** Thẻ đếm hộ, đếm người hẹp hơn để hai thẻ tiền đủ chỗ hàng tỷ. */
    private static final double RONG_THE_DEM = 22.5;

    /** Phần trăm bề rộng của thẻ có dòng tiền mặt, chuyển khoản. */
    private static final double RONG_THE_TOI_THU = 28;

    /** Cạnh biểu tượng cảnh báo trước dòng phụ của thẻ. */
    private static final double CANH_CANH_BAO = 16;

    private static final double MOT_TRIEU = 1_000_000d;

    /** Thay chữ số khi chưa đọc được dữ liệu. */
    private static final String CHUA_CO_SO = "–";

    /** Chữ dưới nhãn của tháng chưa chốt. */
    static final String CHUA_CHOT = "Chưa chốt";

    static final String CHUA_CHOT_THANG_NAO = "Chưa chốt tháng nào";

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
    private NutGiaiThich giaiThichDaThu;
    @FXML
    private Label tongConNo;
    @FXML
    private Label soHoNoLau;

    @FXML
    private NutGiaiThich giaiThichConNo;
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
    private Button nutChot;
    @FXML
    private HaiBieuDo haiBieuDo;
    @FXML
    private KhungBieuDo khungThuNo;
    @FXML
    private BieuDoCotNhom bieuDoThuNo;
    @FXML
    private BieuDoDuong bieuDoTyLe;
    @FXML
    private StackPane hinhToiThu;
    @FXML
    private StackPane hinhDaThu;
    @FXML
    private Label bieuDoTrong;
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
        cauHinhBang();
        luoiThe.widthProperty().addListener((o, cu, moi) -> xepThe(
                moi.doubleValue()));
        ganCacThe();
        HomNay.ngay().addListener(new WeakChangeListener<>(khiSangNgay));
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        hangNhacChot.managedProperty().bind(hangNhacChot.visibleProperty());
        khungTacVuNhanh.managedProperty().bind(
                khungTacVuNhanh.visibleProperty());
        (laThuQuy() ? hinhToiThu : hinhDaThu).getStyleClass().add("chinh");
        khungThuNo.datChuGiai(new MucChuGiai("Đã thu", "mau-chinh"),
                new MucChuGiai("Còn nợ", "mau-cam"));
        bieuDoTyLe.setDinhDang(so -> Math.round(so) + "%");
        bieuDoTrong.managedProperty().bind(bieuDoTrong.visibleProperty());
        soHoNoLau.managedProperty().bind(
                soHoNoLau.textProperty().isNotEmpty());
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
        CotBang.haiDong(cotChuHo, ho -> ho.dangO() ? null : "Đã chuyển đi");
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
        // Hẹp thì bỏ cột trạng thái, phiếu đã hủy ghi ngay dưới biên lai.
        CotBang.haiDong(cotSoPhieu, p -> p.daHuy()
                && !cotPhieuTrangThai.isVisible()
                        ? BienLaiController.DA_HUY : null);
        cotPhieuTrangThai.visibleProperty().addListener(
                o -> bangPhieu.refresh());
        bangPhieu.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_PHIEU_HEP;
            cotPhieuLuc.setVisible(rong);
            cotPhieuTrangThai.setVisible(rong);
            // Hẹp thì cột tiền lấy phần còn lại để số vẫn sát mép phải.
            cotPhieuTien.setPrefWidth(rong ? RONG_COT_TIEN
                    : Math.max(RONG_COT_TIEN, moi.doubleValue()
                            - cotSoPhieu.getPrefWidth()
                            - cotPhieuCanHo.getPrefWidth() - LE_BANG));
        });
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
            cot.setPercentWidth(haiHang ? 50
                    : !laThuQuy() ? (i < 2 ? RONG_THE_DEM : 50 - RONG_THE_DEM)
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
            so.setTooltip(new Tooltip(
                    "Mở " + ManHinh.TAM_TRU_TAM_VANG.getTen()));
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
            soTamVang.setText(cacDot.stream().filter(
                    d -> LocDotCuTru.DANG_TAM_VANG.khop(d, homNay)).count()
                    + " tạm vắng,");
            soTamTru.setText(cacDot.stream().filter(
                    d -> LocDotCuTru.DANG_TAM_TRU.khop(d, homNay)).count()
                    + " tạm trú");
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
                    .orElse(CHUA_CHOT_THANG_NAO));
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
     * @return tiền mặt và chuyển khoản, mỗi số một dòng
     */
    static String cauToiThu(ThuTrongNgay thu) {
        return "Tiền mặt: " + SoTien.dinhDangDong(thu.tienMat())
                + "\nChuyển khoản: " + SoTien.dinhDangDong(thu.chuyenKhoan());
    }

    /** Trả về câu báo lỗi, hoặc {@code null} khi đọc được. */
    private String taiThongKeThu() {
        try {
            tongThuThang.setText(dinhDangSo.format(
                    thongKeService.tongThuThangHienTai()) + " đ");
            BigDecimal thuHo = thongKeService.thuHoThangHienTai();
            giaiThichDaThu.setNoiDung(giaiThichDaThu(thuHo));
            CongNoConLai conNo = thongKeService.congNoConLai();
            tongConNo.setText(dinhDangSo.format(conNo.tongNo()) + " đ");
            hienConNo(conNo);
            hienBieuDoCongNo(thongKeService.congNoSauThangGanNhat());
            return null;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            tongThuThang.setText(CHUA_CO_SO);
            tongConNo.setText(CHUA_CO_SO);
            soHoNoLau.setText("");
            soHoNoLau.setGraphic(null);
            haiBieuDo.coSoLieu(false);
            bieuDoTrong.setText("Chưa đọc được số liệu.");
            bieuDoTrong.setVisible(true);
            return loi.getMessage();
        }
    }

    /** Có hộ nợ lâu thì dòng phụ đỏ, chỗ đỏ duy nhất của màn. */
    private void hienConNo(CongNoConLai conNo) {
        boolean noLau = conNo.soHoNoLau() > 0;
        boolean daChot = conNo.tongNo().signum() > 0
                || thongKeService.hoChuaDongDu().isPresent();
        soHoNoLau.setText(cauNoLau(conNo, daChot));
        soHoNoLau.getStyleClass().setAll("label",
                noLau ? "no-lau" : "chu-phu");
        soHoNoLau.setGraphic(!noLau ? null : BieuTuong.tao(
                BieuTuong.CANH_BAO, CANH_CANH_BAO));
        giaiThichConNo.setNoiDung(giaiThichConNo(conNo));
        khungThuNo.setGiaiThich(GIAI_THICH_BIEU_DO);
    }

    /**
     * Các ý ở nút (?) của thẻ "Còn nợ".
     *
     * @param conNo số còn nợ của cả tòa nhà
     * @return phần tiền điện, nước, internet và phạm vi của số còn nợ
     */
    static String giaiThichConNo(CongNoConLai conNo) {
        return "Tính tất cả các tháng, gồm cả hộ đã chuyển đi.\n"
                + "Trong đó tiền điện, nước, internet: "
                + SoTien.dinhDangDong(conNo.thuHo());
    }

    /** Các ý ở nút (?) của thẻ "Đã thu tháng này". */
    static String giaiThichDaThu(BigDecimal thuHo) {
        return "Tính theo ngày thu, không gồm phiếu đã hủy.\n"
                + "Chưa gồm tiền điện, nước, internet: "
                + SoTien.dinhDangDong(thuHo);
    }

    /** Các ý ở nút (?) của biểu đồ, có nói vì sao khác thẻ "Còn nợ". */
    static final String GIAI_THICH_BIEU_DO =
            "Số liệu tính theo tháng của khoản phải nộp, không theo ngày "
            + "thu tiền, không gồm quỹ tự nguyện và tiền điện, "
            + "nước, internet.\n"
            + "Thẻ “Còn nợ” tính tất cả các tháng và gồm cả tiền "
            + "điện, nước, internet.";

    /**
     * Dòng phụ ở thẻ "Còn nợ".
     *
     * @param conNo số còn nợ của cả tòa nhà
     * @param daChot đã có tháng nào được chốt chưa
     * @return rỗng khi đã chốt mà không hộ nào nợ lâu
     */
    static String cauNoLau(CongNoConLai conNo, boolean daChot) {
        return !daChot ? CHUA_CHOT_THANG_NAO
                : conNo.soHoNoLau() <= 0 ? ""
                : conNo.soHoNoLau() + " hộ nợ từ "
                + NoDongService.SO_THANG_NO_TOI_THIEU + " tháng";
    }

    private void hienBieuDoCongNo(List<ThongKeCongNoThang> cacThang) {
        boolean co = cacThang.stream().anyMatch(ThongKeCongNoThang::daChot);
        haiBieuDo.coSoLieu(co);
        bieuDoTrong.setText("Chưa chốt tháng nào nên chưa có biểu đồ.");
        bieuDoTrong.setVisible(!co);
        if (co) {
            boolean moDuoc = ManHinh.THONG_KE_KHOAN_THU.duocMo(vaiTro);
            bieuDoThuNo.datMoc(cacThang.stream()
                    .map(t -> mocThuNo(t, moDuoc)).toList());
            bieuDoTyLe.datMoc(cacThang.stream()
                    .map(t -> mocTyLe(t, moDuoc)).toList());
        }
    }

    /**
     * Hai cột đã thu, còn nợ của một tháng.
     *
     * @param t số liệu của tháng
     * @param moDuoc bấm vào thì mở Thống kê tháng đó
     * @return mốc của biểu đồ; tháng chưa chốt không có số
     */
    static MocBieuDo mocThuNo(ThongKeCongNoThang t, boolean moDuoc) {
        return moc(t, !coPhaiNop(t) ? List.of() : List.of(
                t.daThu().doubleValue() / MOT_TRIEU,
                t.conNo().doubleValue() / MOT_TRIEU), moDuoc);
    }

    /**
     * Tỷ lệ thu của một tháng. Tháng chưa chốt không có số, không phải 0%.
     *
     * @param t số liệu của tháng
     * @param moDuoc bấm vào thì mở Thống kê tháng đó
     * @return mốc của biểu đồ
     */
    static MocBieuDo mocTyLe(ThongKeCongNoThang t, boolean moDuoc) {
        return moc(t, !coPhaiNop(t) ? List.of()
                : List.of((double) t.tyLeThu()), moDuoc);
    }

    private static boolean coPhaiNop(ThongKeCongNoThang t) {
        return t.daChot() && t.tongPhaiNop().signum() > 0;
    }

    private static MocBieuDo moc(ThongKeCongNoThang t, List<Double> cacSo,
            boolean moDuoc) {
        String ten = ChotCongNoService.DINH_DANG_THANG.format(t.thang());
        return new MocBieuDo(ten, ten, cacSo, !t.daChot() ? CHUA_CHOT
                : coPhaiNop(t) ? "" : KHONG_PHAI_NOP,
                new VungMoc(cauReChuot(t), !t.daChot() || !moDuoc ? null
                        : () -> DieuHuong.yeuCauMo(
                                ManHinh.THONG_KE_KHOAN_THU, t.thang()),
                        ""));
    }

    /**
     * Chữ hiện khi rê chuột vào một tháng, đủ mọi số, không làm tròn.
     *
     * @param t số liệu của tháng
     * @return các dòng phải thu, đã thu, còn nợ, tỷ lệ
     */
    static String cauReChuot(ThongKeCongNoThang t) {
        String dau = "Tháng " + ChotCongNoService.DINH_DANG_THANG
                .format(t.thang());
        if (!t.daChot()) {
            return dau + "\nChưa chốt công nợ";
        }
        return dau + "\nPhải thu: " + SoTien.dinhDangDong(t.tongPhaiNop())
                + "\nĐã thu: " + SoTien.dinhDangDong(t.daThu())
                + (t.thuTreHan().signum() == 0 ? "" : " (trễ hạn "
                        + SoTien.dinhDangDong(t.thuTreHan()) + ")")
                + "\nCòn nợ: " + SoTien.dinhDangDong(t.conNo())
                + "\nTỷ lệ đã thu: " + t.tyLeThu() + "%";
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
