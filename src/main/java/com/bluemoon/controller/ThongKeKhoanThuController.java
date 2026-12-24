package com.bluemoon.controller;

import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.ThongKeKhoanThuDaoJdbc;
import com.bluemoon.model.HoThuKhoan;
import com.bluemoon.model.KetQuaThongKeKhoanThu;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.TongQuanKhoanThu;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.ThongKeKhoanThuService;
import com.bluemoon.util.BieuDoThanhNgang;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DaiSo;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.KhungBieuDo;
import com.bluemoon.util.KhungBieuDo.MucChuGiai;
import com.bluemoon.util.MucDo;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.NhanTrangThai.Kieu;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.ThanhTyLe;
import com.bluemoon.util.TimKiem;
import com.bluemoon.util.VungMoc;
import com.bluemoon.util.XuatExcel;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Điều khiển màn hình thống kê theo khoản thu (US-019). Chưa chọn khoản thì
 * hiện các khoản bắt buộc của tháng, chọn dòng nào thì phần chi tiết hiện
 * từng hộ của khoản đó; chọn khoản ở đầu khung thì chỉ xem khoản đó.
 */
public class ThongKeKhoanThuController {

    /** Bảng hẹp hơn mức này thì bớt cột. */
    private static final double BANG_HEP = 680;

    /** Bảng hộ hẹp hơn mức này thì ngày nộp ghi dưới tên chủ hộ. */
    private static final double BANG_HO_HEP = 760;

    /** Cửa sổ nhỏ nhất: bớt tỷ lệ (bảng khoản), trạng thái (bảng hộ). */
    private static final double BANG_NHO = 450;

    /** Mục đầu danh sách khoản: xem mọi khoản bắt buộc của tháng. */
    static final KhoanPhi MOI_KHOAN = new KhoanPhi(
            TongQuanKhoanThu.DONG_TONG, "Tất cả khoản bắt buộc",
            LoaiKhoanPhi.BAT_BUOC, null, null, null, null, null, null);

    static final String TAT_CA = "Tất cả";
    static final String CHUA_DONG = "Chưa đóng";
    static final String DA_DONG = "Đã đóng";

    static final String CHUA_CHOT_KHOAN =
            "Khoản này chưa có tháng nào được chốt công nợ.";
    private static final String CHUA_CHOT =
            "Chưa có tháng nào được chốt công nợ.";
    private static final String CHUA_GOP =
            "Chưa có hộ nào đóng góp khoản này.";
    private static final String CACH_TINH = "Tính theo tháng của khoản, "
            + "không theo tháng thu tiền, nên có thể khác Báo cáo thu.";

    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final double MOT_TRIEU = 1_000_000d;
    /** Tên khoản dài hơn chừng này thì rút gọn trên trục biểu đồ. */
    private static final int TEN_DAI = 26;
    /** Lề hai bên chữ trong ô của bảng. */
    private static final double LE_O = 6;

    private final ThongKeKhoanThuService service;

    @FXML private Label thongBaoLoi;
    @FXML private Button nutXuat;
    @FXML private ComboBox<KhoanPhi> chonKhoan;
    @FXML private ComboBox<YearMonth> chonThang;
    /** Cách tính của khoản đang xem, ghi ở đầu tệp Excel. */
    private String cachTinh = CACH_TINH;
    @FXML private Label nhanXuat;
    @FXML private ScrollPane cuonTrang;
    @FXML private VBox khungKhoan;
    @FXML private VBox khungHo;
    @FXML private VBox khoiConThieu;
    @FXML private Label nhanConThieu;
    @FXML private DaiSo hangThe;
    @FXML private ThanhTyLe thanhTyLe;
    @FXML private KhungBieuDo khungBieuDo;
    @FXML private BieuDoThanhNgang bieuDo;
    @FXML private Label tieuDeBang;
    @FXML private Label moTaBang;
    @FXML private Button nutTongQuan;
    @FXML private HBox hangLoc;
    @FXML private TextField oTimKiem;
    @FXML private ComboBox<String> locTrangThai;
    @FXML private Label nhanSoDong;

    @FXML private TableView<TongQuanKhoanThu> bangKhoan;
    /** Dòng "Tổng cộng" đứng yên dưới bảng, không cuộn theo các khoản. */
    @FXML private VBox khoiTong;
    @FXML private HBox dongTong;
    @FXML private Label nhanTongPhu;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotKhoan;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotPhaiThu;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotDaThu;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotConThieu;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotTyLe;

    @FXML private TableView<HoThuKhoan> bangHo;
    @FXML private TableColumn<HoThuKhoan, String> cotCanHo;
    @FXML private TableColumn<HoThuKhoan, String> cotChuHo;
    @FXML private TableColumn<HoThuKhoan, String> cotPhaiNop;
    @FXML private TableColumn<HoThuKhoan, String> cotDaNop;
    @FXML private TableColumn<HoThuKhoan, String> cotNgayNop;
    @FXML private TableColumn<HoThuKhoan, String> cotTrangThai;

    /** Các khoản đang có, để bấm dòng tổng quan thì mở đúng khoản. */
    private List<KhoanPhi> cacKhoan = List.of();
    /** Các thanh đang vẽ, theo tên trên trục. */
    private final Map<String, TongQuanKhoanThu> cacThanh =
            new LinkedHashMap<>();
    private KetQuaThongKeKhoanThu ketQua;
    /** Số cộng của các khoản đang hiện ở màn tổng quan. */
    private TongQuanKhoanThu tong;
    /** Tháng đang xem, giữ lại khi đi qua khoản tự nguyện. */
    private YearMonth thangDangXem;
    private boolean dangNap;

    /** Dùng DAO JDBC mặc định. */
    public ThongKeKhoanThuController() {
        this(new ThongKeKhoanThuService(new KhoanPhiDaoJdbc(),
                new ThongKeKhoanThuDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định.
     *
     * @param service nghiệp vụ thống kê
     */
    public ThongKeKhoanThuController(ThongKeKhoanThuService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        for (Node n : List.of(thongBaoLoi, nutTongQuan, khungKhoan, khungHo,
                khoiConThieu, moTaBang, khoiTong,
                nhanTongPhu, hangThe)) {
            n.managedProperty().bind(n.visibleProperty());
        }
        hangThe.getChildren().forEach(
                n -> n.managedProperty().bind(n.visibleProperty()));
        thanhTyLe.managedProperty().bind(thanhTyLe.visibleProperty());
        GiaoDienChung.gonKhiHep(hangThe);
        chonKhoan.setConverter(chiDoc(KhoanPhi::ten));
        chonThang.setConverter(chiDoc(t -> "Tháng " + THANG.format(t)));
        locTrangThai.getItems().setAll(TAT_CA, CHUA_DONG, DA_DONG);
        locTrangThai.setValue(TAT_CA);
        cauHinhBangKhoan();
        cauHinhBangHo();
        chonKhoan.valueProperty().addListener((o, cu, moi) -> doiKhoan());
        chonThang.valueProperty().addListener((o, cu, moi) -> {
            if (!dangNap) {
                thangDangXem = moi;
                nap();
            }
        });
        oTimKiem.textProperty().addListener((o, cu, moi) -> hienCacHo());
        locTrangThai.valueProperty().addListener(
                (o, cu, moi) -> hienCacHo());
        thangDangXem = DieuHuong.moSan(YearMonth.class).orElse(null);
        try {
            cacKhoan = service.danhSachKhoan();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi);
        }
        List<KhoanPhi> mucChon = new ArrayList<>(cacKhoan);
        mucChon.add(0, MOI_KHOAN);
        chonKhoan.setItems(FXCollections.observableArrayList(mucChon));
        chonKhoan.setValue(MOI_KHOAN);
    }

    private static <T> StringConverter<T> chiDoc(
            Function<T, String> chu) {
        return new StringConverter<>() {
            @Override
            public String toString(T giaTri) {
                return giaTri == null ? "" : chu.apply(giaTri);
            }

            @Override
            public T fromString(String giaTri) {
                return null;
            }
        };
    }

    private void cauHinhBangKhoan() {
        cotKhoan.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenKhoan()));
        cotPhaiThu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().phaiThu())));
        cotDaThu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().daThu())));
        cotConThieu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().conThieu())));
        cotTyLe.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tyLe() + "%"));
        ThanhTyLe.gan(cotTyLe, TongQuanKhoanThu::tyLe,
                d -> MucDo.tyLe(d.tyLe(), quaHan()));
        for (TableColumn<TongQuanKhoanThu, ?> cot : bangKhoan.getColumns()) {
            Label so = new Label();
            so.visibleProperty().bind(cot.visibleProperty());
            so.managedProperty().bind(cot.visibleProperty());
            so.minWidthProperty().bind(cot.widthProperty());
            so.maxWidthProperty().bind(cot.widthProperty());
            so.setAlignment(cot == cotKhoan
                    ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
            dongTong.getChildren().add(so);
        }
        GiaoDienChung.khiNhapDupDong(bangKhoan, () -> xemKhoan(
                bangKhoan.getSelectionModel().getSelectedItem()));
        bangKhoan.getSelectionModel().selectedItemProperty().addListener(
                (o, cu, moi) -> {
                    if (chonKhoan.getValue() != MOI_KHOAN) {
                        return;
                    }
                    xemCacHo(moi);
                    datVung();
                    if (moi != null && bangKhoan.isFocused()) {
                        Platform.runLater(() -> GiaoDienChung.cuonToi(
                                cuonTrang, khungHo));
                    }
                });
        // Danh sách cạnh chi tiết: chỉ giữ số còn thiếu và tỷ lệ; các số
        // kia ghi ở đầu phần chi tiết.
        bangKhoan.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            cotPhaiThu.setVisible(rong);
            cotDaThu.setVisible(rong);
            cotTyLe.setVisible(moi.doubleValue() >= BANG_NHO);
            hienDongTong();
        });
    }

    /** Ghi số cộng dưới bảng, mỗi số thẳng cột của nó. */
    private void hienDongTong() {
        khoiTong.setVisible(tong != null);
        // Cửa sổ nhỏ nhất: dòng tổng ghi đủ bốn số thay cho dải số ở trên,
        // nhường chiều cao cho danh sách hộ.
        boolean nho = tong != null && !cotTyLe.isVisible();
        hangThe.setVisible(!nho);
        nhanTongPhu.setVisible(nho);
        if (tong == null) {
            return;
        }
        nhanTongPhu.setText("Phải thu " + SoTien.dinhDangDong(tong.phaiThu())
                + ", đã thu " + SoTien.dinhDangDong(tong.daThu()) + " ("
                + tong.tyLe() + "%)");
        List<TableColumn<TongQuanKhoanThu, ?>> hien =
                bangKhoan.getVisibleLeafColumns();
        for (int i = 0; i < bangKhoan.getColumns().size(); i++) {
            TableColumn<TongQuanKhoanThu, ?> cot =
                    bangKhoan.getColumns().get(i);
            Label so = (Label) dongTong.getChildren().get(i);
            so.setText(String.valueOf(
                    cot.getCellObservableValue(tong).getValue()));
            so.setPadding(new Insets(0,
                    LE_O + (hien.indexOf(cot) == hien.size() - 1
                            ? CotBang.LE_MEP : 0), 0,
                    LE_O + (i == 0 ? CotBang.LE_MEP : 0)));
        }
    }

    /**
     * Phần chi tiết ở màn tổng quan: từng hộ của khoản đang chọn.
     *
     * @param dong dòng đang chọn; {@code null} thì ẩn
     */
    private void xemCacHo(TongQuanKhoanThu dong) {
        boolean co = dong != null;
        khungHo.setVisible(co);
        ketQua = null;
        if (!co) {
            return;
        }
        thongBaoLoi.setVisible(false);
        tieuDeBang.setText(dong.tenKhoan());
        nhanConThieu.setText(SoTien.dinhDangDong(dong.conThieu()));
        bangHo.getItems().clear();
        try {
            ketQua = service.thongKe(dong.khoanPhiId(),
                    chonThang.getValue());
            CotBang.daTai(bangHo);
            moTaBang.setText(ketQua.soHoDaDong() + "/"
                    + ketQua.cacHo().size() + " hộ đã đóng, thu "
                    + SoTien.dinhDang(dong.daThu()) + "/"
                    + SoTien.dinhDangDong(dong.phaiThu()));
            hienCacHo();
        } catch (LoiKhongCoQuyen | LoiCsdl | IllegalArgumentException loi) {
            thongBaoLoi.setText(loi.getMessage());
            thongBaoLoi.setVisible(true);
            moTaBang.setText("");
            nhanSoDong.setText("");
            CotBang.chuaTaiDuoc(bangHo, CotBang.CHUA_TAI_MO_LAI);
        }
    }

    /** Cột của bảng hộ theo loại khoản và bề rộng bảng. */
    private void hienCot() {
        boolean batBuoc =
                chonKhoan.getValue().loai() == LoaiKhoanPhi.BAT_BUOC;
        boolean rong = bangHo.getWidth() >= BANG_HO_HEP;
        cotPhaiNop.setVisible(batBuoc);
        cotTrangThai.setVisible(batBuoc && rong);
        cotDaNop.setVisible(!batBuoc || rong);
        cotNgayNop.setVisible(!batBuoc || bangHo.getWidth() >= BANG_NHO);
        bangHo.refresh();
        locTrangThai.setVisible(batBuoc);
    }

    private boolean gopTrangThai() {
        return cotPhaiNop.isVisible() && !cotTrangThai.isVisible();
    }

    private void cauHinhBangHo() {
        locTrangThai.managedProperty().bind(locTrangThai.visibleProperty());
        bangHo.widthProperty().addListener((o, cu, moi) -> hienCot());
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        // Ngày nộp, "Chưa đóng" ghi dưới tên khi cột của nó đang ẩn.
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo() + (cotNgayNop.isVisible()
                        || !d.getValue().daDong() ? ""
                        : "\nNộp " + ngay(d.getValue()))));
        CotBang.hienDuNoiDung(cotChuHo, ho -> cotNgayNop.isVisible()
                || ho.daDong() ? null : CHUA_DONG);
        cotPhaiNop.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().phaiNop() == null ? ""
                        : SoTien.dinhDangDong(d.getValue().phaiNop())));
        cotDaNop.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().daNop())));
        // Bảng vừa: cột Ngày nộp ghi luôn "Chưa đóng", mỗi hộ một dòng.
        cotNgayNop.setCellValueFactory(d -> new SimpleStringProperty(
                gopTrangThai() && !d.getValue().daDong() ? CHUA_DONG
                        : ngay(d.getValue())));
        NhanTrangThai.gan(cotNgayNop, chu -> !gopTrangThai() ? null
                : CHUA_DONG.equals(chu) ? Kieu.CANH_BAO : Kieu.TOT);
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                trangThai(d.getValue())));
        // "Đã đóng" ở Danh mục khoản thu là khoản đã ngừng thu, ở đây là
        // hộ đã nộp tiền.
        NhanTrangThai.gan(cotTrangThai, chu -> DA_DONG.equals(chu)
                ? NhanTrangThai.Kieu.TOT : NhanTrangThai.Kieu.CANH_BAO);
    }

    private static String ngay(HoThuKhoan ho) {
        return ho.daDong() ? NGAY.format(ho.ngayNop()) : "";
    }

    private static String trangThai(HoThuKhoan ho) {
        return ho.daDong() ? DA_DONG : CHUA_DONG;
    }

    private void xemKhoan(TongQuanKhoanThu dong) {
        if (dong != null) {
            cacKhoan.stream().filter(k -> k.id() == dong.khoanPhiId())
                    .findFirst().ifPresent(chonKhoan::setValue);
        }
    }

    @FXML
    private void veTongQuan() {
        chonKhoan.setValue(MOI_KHOAN);
    }

    /** Đổi khoản: nạp lại các tháng, giữ tháng đang xem nếu khoản có. */
    private void doiKhoan() {
        KhoanPhi khoan = chonKhoan.getValue();
        boolean theoThang = khoan.loai() == LoaiKhoanPhi.BAT_BUOC;
        dangNap = true;
        try {
            oTimKiem.clear();
            locTrangThai.setValue(TAT_CA);
            chonThang.setDisable(!theoThang);
            chonThang.setPromptText(theoThang ? "Chọn tháng" : "Cả đợt");
            List<YearMonth> cacThang = !theoThang ? List.of()
                    : new ArrayList<>(khoan == MOI_KHOAN
                            ? service.cacThangDaChot()
                            : service.cacThangDaChot(khoan.id()));
            if (theoThang) {
                Collections.reverse(cacThang);
            }
            chonThang.getItems().setAll(cacThang);
            chonThang.setValue(thangMacDinh(cacThang, thangDangXem));
            if (chonThang.getValue() != null) {
                thangDangXem = chonThang.getValue();
            }
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            chonThang.getItems().clear();
            cacThe(khoan == MOI_KHOAN, theoThang);
            hienLoi(loi);
            return;
        } finally {
            dangNap = false;
        }
        nap();
    }

    /**
     * Tháng hiện khi đổi khoản.
     *
     * @param cacThang các tháng đã chốt của khoản, mới nhất trước
     * @param dangXem tháng đang xem, có thể {@code null}
     * @return tháng đang xem nếu khoản có, không thì tháng mới nhất
     */
    static YearMonth thangMacDinh(List<YearMonth> cacThang,
            YearMonth dangXem) {
        return dangXem != null && cacThang.contains(dangXem) ? dangXem
                : cacThang.isEmpty() ? null : cacThang.get(0);
    }

    /** Đọc số liệu theo khoản và tháng đang chọn. */
    private void nap() {
        KhoanPhi khoan = chonKhoan.getValue();
        YearMonth thang = chonThang.getValue();
        boolean tongQuan = khoan == MOI_KHOAN;
        boolean batBuoc = khoan.loai() == LoaiKhoanPhi.BAT_BUOC;
        thongBaoLoi.setVisible(false);
        ketQua = null;
        khungKhoan.setVisible(tongQuan);
        khungHo.setVisible(!tongQuan);
        khoiConThieu.setVisible(tongQuan);
        nutTongQuan.setVisible(!tongQuan);
        hienCot();
        cotDaNop.setText(batBuoc ? "Đã nộp" : "Tổng đã\nđóng");
        cotNgayNop.setText(batBuoc ? "Ngày nộp" : "Ngày nộp\ngần nhất");
        cachTinh = batBuoc ? CACH_TINH : "Tính cả đợt, từ "
                + NGAY.format(khoan.tuNgay()) + " đến "
                + NGAY.format(khoan.denNgay())
                + ". Không tính phiếu đã hủy.";
        tieuDeBang.setText(khoan.ten());
        moTaBang.setText(batBuoc ? "" : "Đợt thu "
                + NGAY.format(khoan.tuNgay()) + " – "
                + NGAY.format(khoan.denNgay()));
        moTaBang.setVisible(tongQuan || !batBuoc);
        nhanXuat.setText("Tệp Excel gồm: " + (tongQuan
                ? "bảng các khoản bắt buộc" : "các hộ đang hiện của "
                        + khoan.ten())
                + (thang == null ? "" : ", tháng " + THANG.format(thang))
                + ".");
        tong = null;
        hienDongTong();
        bangKhoan.getItems().clear();
        bangHo.getItems().clear();
        nutXuat.setDisable(true);
        cacThe(tongQuan, batBuoc);
        try {
            if (batBuoc && thang == null) {
                Label cau = new Label(tongQuan ? CHUA_CHOT : CHUA_CHOT_KHOAN);
                bangKhoan.setPlaceholder(cau);
                bangHo.setPlaceholder(new Label(cau.getText()));
                nhanSoDong.setText("");
            } else if (tongQuan) {
                CotBang.daTai(bangKhoan);
                hienTongQuan(service.tongQuan(thang));
            } else {
                ketQua = service.thongKe(khoan.id(), thang);
                CotBang.daTai(bangHo);
                hienCacThe(batBuoc);
                hienCacHo();
            }
        } catch (LoiKhongCoQuyen | LoiCsdl | IllegalArgumentException loi) {
            hienLoi(loi);
        }
    }

    private void hienLoi(RuntimeException loi) {
        thongBaoLoi.setText(loi.getMessage());
        thongBaoLoi.setVisible(true);
        nhanSoDong.setText("");
        nutXuat.setDisable(true);
        CotBang.chuaTaiDuoc(bangKhoan, CotBang.CHUA_TAI_MO_LAI);
        CotBang.chuaTaiDuoc(bangHo, CotBang.CHUA_TAI_MO_LAI);
    }

    /** Đặt tên các thẻ theo kiểu đang xem, số để "–" tới khi đọc xong. */
    private void cacThe(boolean tongQuan, boolean batBuoc) {
        if (batBuoc) {
            the(0, "Phải thu", "–", "");
            the(1, "Đã thu", "–", "");
            the(2, "Còn thiếu", "–", "");
            the(3, tongQuan ? "Tỷ lệ đã thu" : "Số hộ đã đóng", "–", "");
        } else {
            the(0, "Đã thu", "–", "");
            the(1, "Số hộ đã đóng góp", "–", "");
            the(2, "Trung bình mỗi hộ đã đóng", "–", "");
        }
        hangThe.getChildren().get(3).setVisible(batBuoc);
        for (Node o : hangThe.getChildren()) {
            MucDo.dat(o, Kieu.THONG_TIN);
        }
        thanhTyLe.setVisible(false);
        khungBieuDo.khongCoSoLieu("");
    }

    /** Tháng đang xem đã qua hạn nộp; khoản tự nguyện không có hạn. */
    private boolean quaHan() {
        YearMonth thang = chonThang.getValue();
        return thang != null && MucDo.quaHan(thang, HomNay.ngay().get());
    }

    /** Tô dải số của khoản bắt buộc: đã thu, còn thiếu, tỷ lệ. */
    private void toMau(BigDecimal conThieu, int tyLe) {
        List<Node> cacO = hangThe.getChildren();
        MucDo.dat(cacO.get(1), Kieu.TOT);
        MucDo.dat(cacO.get(2), conThieu.signum() == 0 ? Kieu.TOT
                : quaHan() ? Kieu.XAU : Kieu.THONG_TIN);
        Kieu kieu = MucDo.tyLe(tyLe, quaHan());
        MucDo.dat(cacO.get(3), kieu);
        thanhTyLe.dat(tyLe, kieu);
        thanhTyLe.setVisible(true);
    }

    /**
     * Mỗi khoản một thanh: đã thu và còn thiếu. Còn thiếu của tháng quá
     * hạn và của tháng chưa tới hạn là hai màu khác nhau.
     */
    private void veBieuDo(List<TongQuanKhoanThu> cacDong) {
        cacThanh.clear();
        for (TongQuanKhoanThu d : cacDong) {
            String ten = d.tenKhoan().length() <= TEN_DAI ? d.tenKhoan()
                    : d.tenKhoan().substring(0, TEN_DAI - 1).strip() + "…";
            while (cacThanh.containsKey(ten)) {
                ten += "\u200B";
            }
            cacThanh.put(ten, d);
        }
        if (cacDong.stream().allMatch(d -> d.phaiThu().signum() == 0)) {
            khungBieuDo.khongCoSoLieu("Không có khoản phải thu.");
            return;
        }
        boolean qua = quaHan();
        List<XYChart.Series<Number, String>> chuoi = List.of(
                chuoi(TongQuanKhoanThu::daThu),
                chuoi(d -> qua ? d.conThieu() : BigDecimal.ZERO),
                chuoi(d -> qua ? BigDecimal.ZERO : d.conThieu()));
        Map<String, String> chu = new LinkedHashMap<>();
        cacThanh.forEach((ten, d) -> chu.put(ten, d.tyLe() + "%"));
        bieuDo.hien(List.copyOf(cacThanh.keySet()), chuoi, chu);
        khungBieuDo.datChuGiai(new MucChuGiai("Đã thu", "phan-da-thu"),
                qua ? new MucChuGiai("Còn thiếu, quá hạn", "phan-qua-han")
                        : new MucChuGiai("Còn thiếu, chưa tới hạn",
                                "phan-chua-toi-han"));
        datVung();
        khungBieuDo.coSoLieu();
    }

    private XYChart.Series<Number, String> chuoi(
            Function<TongQuanKhoanThu, BigDecimal> tien) {
        XYChart.Series<Number, String> chuoi = new XYChart.Series<>();
        cacThanh.forEach((ten, d) -> chuoi.getData().add(new XYChart.Data<>(
                tien.apply(d).doubleValue() / MOT_TRIEU, ten)));
        return chuoi;
    }

    /** Thanh của khoản đang chọn nổi lên; bấm thanh thì chọn khoản đó. */
    private void datVung() {
        TongQuanKhoanThu dangChon =
                bangKhoan.getSelectionModel().getSelectedItem();
        Map<String, VungMoc> vung = new LinkedHashMap<>();
        cacThanh.forEach((ten, d) -> vung.put(ten, new VungMoc(
                cauReChuot(d), () -> CotBang.chonDong(bangKhoan,
                        k -> k.khoanPhiId() == d.khoanPhiId()),
                d.equals(dangChon) ? VungMoc.NOI_BAT : "")));
        bieuDo.datVung(vung);
    }

    /**
     * Chữ hiện khi rê chuột vào thanh của một khoản.
     *
     * @param d số của khoản
     * @return đủ phải thu, đã thu, còn thiếu, tỷ lệ
     */
    static String cauReChuot(TongQuanKhoanThu d) {
        return d.tenKhoan() + "\nPhải thu: "
                + SoTien.dinhDangDong(d.phaiThu()) + "\nĐã thu: "
                + SoTien.dinhDangDong(d.daThu()) + "\nCòn thiếu: "
                + SoTien.dinhDangDong(d.conThieu()) + "\nTỷ lệ đã thu: "
                + d.tyLe() + "%";
    }

    private void the(int viTri, String ten, String so, String kem) {
        VBox the = (VBox) hangThe.getChildren().get(viTri);
        ((Label) the.getChildren().get(0)).setText(ten);
        HBox dong = (HBox) the.getChildren().get(1);
        ((Label) dong.getChildren().get(0)).setText(so);
        ((Label) dong.getChildren().get(1)).setText(kem);
    }

    private void hienTongQuan(List<TongQuanKhoanThu> cacDong) {
        bangKhoan.setPlaceholder(new Label(
                "Tháng này không có khoản bắt buộc nào."));
        if (cacDong.isEmpty()) {
            return;
        }
        tong = TongQuanKhoanThu.tong(cacDong);
        hienDongTong();
        bangKhoan.getItems().setAll(cacDong);
        bangKhoan.sort();
        CotBang.chonDongDau(bangKhoan);
        the(0, "Phải thu", SoTien.dinhDangDong(tong.phaiThu()), "");
        the(1, "Đã thu", SoTien.dinhDangDong(tong.daThu()), "");
        the(2, "Còn thiếu", SoTien.dinhDangDong(tong.conThieu()), "");
        the(3, "Tỷ lệ đã thu", tong.tyLe() + "%", "");
        toMau(tong.conThieu(), tong.tyLe());
        veBieuDo(cacDong);
        nutXuat.setDisable(false);
    }

    private void hienCacThe(boolean batBuoc) {
        String daThu = SoTien.dinhDangDong(ketQua.tongThu());
        if (batBuoc) {
            the(0, "Phải thu", SoTien.dinhDangDong(ketQua.phaiThu()), "");
            the(1, "Đã thu", daThu, "");
            the(2, "Còn thiếu", SoTien.dinhDangDong(ketQua.conThieu()), "");
            the(3, "Số hộ đã đóng", ketQua.soHoDaDong() + "/"
                    + ketQua.cacHo().size() + " hộ",
                    ketQua.tyLeHo() + "%");
            toMau(ketQua.conThieu(), ketQua.tyLeHo());
        } else {
            MucDo.dat(hangThe.getChildren().get(0), Kieu.TOT);
            the(0, "Đã thu", daThu, "");
            the(1, "Số hộ đã đóng góp", ketQua.soHoDaDong() + " hộ", "");
            the(2, "Trung bình mỗi hộ đã đóng",
                    SoTien.dinhDangDong(ketQua.trungBinhMoiHo()), "");
        }
    }

    /** Lọc các hộ theo ô tìm và trạng thái, không đọc lại CSDL. */
    private void hienCacHo() {
        if (dangNap || ketQua == null) {
            return;
        }
        boolean batBuoc =
                ketQua.khoanPhi().loai() == LoaiKhoanPhi.BAT_BUOC;
        String tuKhoa = oTimKiem.getText();
        String loc = locTrangThai.getValue();
        List<HoThuKhoan> khop = loc(ketQua.cacHo(), loc, tuKhoa);
        boolean dangLoc = !tuKhoa.isBlank() || !TAT_CA.equals(loc);
        String cau = ketQua.cacHo().isEmpty() || !dangLoc
                ? batBuoc ? "Không có hộ nào phải nộp khoản này." : CHUA_GOP
                : tuKhoa.isBlank() ? CHUA_DONG.equals(loc)
                        ? "Mọi hộ đã đóng khoản này."
                        : "Chưa có hộ nào đóng khoản này."
                : GiaoDienChung.cauBangTrong(tuKhoa, "", "hộ");
        bangHo.setPlaceholder(new Label(cau));
        CotBang.napGiuCho(bangHo, khop, h -> h);
        bangHo.sort();
        nhanSoDong.setText(GiaoDienChung.soDong(khop.size(),
                ketQua.cacHo().size(), "hộ"));
        if (chonKhoan.getValue() != MOI_KHOAN) {
            nutXuat.setDisable(khop.isEmpty());
        }
    }

    /**
     * Lọc danh sách hộ của một khoản.
     *
     * @param cacHo mọi hộ của khoản
     * @param trangThai {@link #TAT_CA}, {@link #CHUA_DONG} hoặc
     *         {@link #DA_DONG}
     * @param tuKhoa mã căn hộ hoặc tên chủ hộ, không cần dấu
     * @return các hộ khớp cả hai điều kiện
     */
    static List<HoThuKhoan> loc(List<HoThuKhoan> cacHo, String trangThai,
            String tuKhoa) {
        return cacHo.stream()
                .filter(h -> TAT_CA.equals(trangThai)
                        || trangThai(h).equals(trangThai))
                .filter(h -> TimKiem.khop(h.maCanHo(), tuKhoa)
                        || TimKiem.khop(h.tenChuHo(), tuKhoa))
                .toList();
    }

    @FXML
    private void xuatExcel() {
        KhoanPhi khoan = chonKhoan.getValue();
        boolean tongQuan = khoan == MOI_KHOAN;
        YearMonth thang = chonThang.getValue();
        List<TongQuanKhoanThu> cacDong =
                new ArrayList<>(bangKhoan.getItems());
        if (tongQuan && tong != null) {
            cacDong.add(tong);
        }
        List<HoThuKhoan> cacHo = List.copyOf(bangHo.getItems());
        List<String> thongTin = new ArrayList<>(List.of(
                "Thống kê theo khoản thu: " + khoan.ten(),
                (thang == null ? "" : "Tháng " + THANG.format(thang) + ". ")
                        + cachTinh));
        if (!tongQuan && cacHo.size() < ketQua.cacHo().size()) {
            thongTin.add("Đang lọc: " + nhanSoDong.getText());
        }
        String ten = "thong-ke-" + (tongQuan ? "khoan-thu"
                : LuuExcel.tenTep(khoan.ten()))
                + (thang == null ? "" : "-" + thang);
        LuuExcel.luu(nutXuat, ten, "Đã xuất thống kê", tep -> {
            if (tongQuan) {
                XuatExcel.xuatBang(tep, "Tong quan",
                        List.of("Khoản thu", "Phải thu", "Đã thu",
                                "Còn thiếu", "Tỷ lệ đã thu"),
                        thongTin, dongTongQuan(cacDong));
            } else {
                boolean batBuoc = khoan.loai() == LoaiKhoanPhi.BAT_BUOC;
                XuatExcel.xuatBang(tep, "Tung ho", batBuoc
                        ? List.of("STT", "Mã căn hộ", "Chủ hộ", "Phải nộp",
                                "Đã nộp", "Ngày nộp", "Trạng thái")
                        : List.of("STT", "Mã căn hộ", "Chủ hộ",
                                "Tổng đã đóng", "Ngày nộp gần nhất"),
                        thongTin, dongCacHo(cacHo, batBuoc));
            }
        });
    }

    /**
     * Các dòng của bảng tổng quan trong tệp Excel.
     *
     * @param cacDong các dòng đang xem, đã có dòng tổng
     * @return ô tiền là số
     */
    static List<List<Object>> dongTongQuan(List<TongQuanKhoanThu> cacDong) {
        List<List<Object>> ketQua = new ArrayList<>();
        for (TongQuanKhoanThu d : cacDong) {
            ketQua.add(List.of(d.tenKhoan(), d.phaiThu(), d.daThu(),
                    d.conThieu(), d.tyLe() + "%"));
        }
        return ketQua;
    }

    /**
     * Các dòng của bảng từng hộ trong tệp Excel, cuối cùng là dòng cộng.
     *
     * @param cacHo các hộ đang xem
     * @param batBuoc khoản bắt buộc thì có Phải nộp, Trạng thái
     * @return ô tiền là số
     */
    static List<List<Object>> dongCacHo(List<HoThuKhoan> cacHo,
            boolean batBuoc) {
        List<List<Object>> ketQua = new ArrayList<>();
        BigDecimal phaiNop = BigDecimal.ZERO;
        BigDecimal daNop = BigDecimal.ZERO;
        for (HoThuKhoan h : cacHo) {
            daNop = daNop.add(h.daNop());
            if (batBuoc) {
                phaiNop = phaiNop.add(h.phaiNop());
                ketQua.add(List.of(ketQua.size() + 1, h.maCanHo(),
                        h.tenChuHo(), h.phaiNop(), h.daNop(), ngay(h),
                        trangThai(h)));
            } else {
                ketQua.add(List.of(ketQua.size() + 1, h.maCanHo(),
                        h.tenChuHo(), h.daNop(), ngay(h)));
            }
        }
        ketQua.add(batBuoc
                ? List.of("", "", "Tổng cộng", phaiNop, daNop, "", "")
                : List.of("", "", "Tổng cộng", daNop, ""));
        return ketQua;
    }
}
