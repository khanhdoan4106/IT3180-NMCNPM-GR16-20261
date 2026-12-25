package com.bluemoon.controller;

import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhuongTienDaoJdbc;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiPhuongTien;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.service.CanHoi;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.PhuongTienService;
import com.bluemoon.service.PhuongTienService.O;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.FormThuGon;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanHinh;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.OChonHo;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Điều khiển màn hình quản lý phương tiện ({@code phuong-tien.fxml}).
 */
public class PhuongTienController {

    private static final String TIEU_DE_THEM = "Đăng ký phương tiện";
    private static final String MO_TA_THEM = "Đang đăng ký xe mới.";
    private static final String MO_TA_SUA =
            "Các tháng đã chốt giữ nguyên số tiền.";

    private final HoGiaDinhService hoService;
    private final PhuongTienService ptService;

    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private ScrollPane cuonTrang;
    @FXML private Label tieuDeForm;
    @FXML private Label moTaForm;
    @FXML private HBox ketForm;
    @FXML private HBox ketDanhSach;
    @FXML private VBox khungForm;
    @FXML private Button nutLuu;
    @FXML private Button nutSua;
    @FXML private KhungNut khungSua;
    @FXML private Button nutNgungGui;
    @FXML private KhungNut khungNgungGui;

    @FXML private ComboBox<HoGiaDinh> oHoGiaDinh;
    @FXML private ComboBox<LoaiPhuongTien> oLoaiXe;
    @FXML private TextField oBienSo;
    @FXML private DatePicker oNgayBatDau;
    @FXML private TextField oTimKiem;

    @FXML
    private Label nhanSoDong;
    @FXML private TableView<PhuongTien> bang;
    @FXML private Label bangTrong;
    @FXML private TableColumn<PhuongTien, String> cotMaCanHo;
    @FXML private TableColumn<PhuongTien, String> cotLoaiXe;
    @FXML private TableColumn<PhuongTien, String> cotBienSo;
    @FXML private TableColumn<PhuongTien, String> cotNgayBatDau;
    @FXML private TableColumn<PhuongTien, String> cotNgayNgung;
    @FXML private TableColumn<PhuongTien, String> cotTrangThai;

    /** Ô nhập theo tên ô ở Service, đúng thứ tự trên form. */
    private final Map<O, Control> cacO = new LinkedHashMap<>();

    private FormThuGon form;

    /** Phương tiện đang sửa trên form; {@code null} khi đang ở chế độ thêm. */
    private PhuongTien xeDangSua;

    /** Khởi tạo controller với các dịch vụ mặc định. */
    public PhuongTienController() {
        this(new HoGiaDinhService(new HoGiaDinhDaoJdbc()),
                new PhuongTienService(new PhuongTienDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param hoService nghiệp vụ hộ gia đình
     * @param ptService nghiệp vụ phương tiện
     */
    PhuongTienController(HoGiaDinhService hoService,
            PhuongTienService ptService) {
        this.hoService = hoService;
        this.ptService = ptService;
    }

    /** Dữ liệu chưa lưu trên form, để nhắc khi rời màn hình. */
    private FormNhapDo nhapDo;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
        oTimKiem.textProperty().addListener((o, cu, moi) -> napBang(moi));

        oLoaiXe.setItems(FXCollections.observableArrayList(
                LoaiPhuongTien.values()));
        oLoaiXe.setValue(LoaiPhuongTien.XE_MAY);
        Ngay.ganDinhDang(oNgayBatDau);
        Ngay.dat(oNgayBatDau, LocalDate.now());

        cacO.put(O.HO, oHoGiaDinh);
        cacO.put(O.LOAI_XE, oLoaiXe);
        cacO.put(O.BIEN_SO, oBienSo);
        cacO.put(O.NGAY_BAT_DAU, oNgayBatDau);
        form = new FormThuGon(khungForm, ketForm, ketDanhSach, cuonTrang);
        cauHinhChonHo();
        cauHinhBang();

        var khongThaoTacDuoc = Bindings.createBooleanBinding(
                () -> !dangGuiDuocChon(
                        bang.getSelectionModel().getSelectedItem()),
                bang.getSelectionModel().selectedItemProperty());
        nutSua.disableProperty().bind(khongThaoTacDuoc);
        nutNgungGui.disableProperty().bind(khongThaoTacDuoc);
        khungSua.nhacTheo(bang, PhuongTienController::nhacChon);
        khungNgungGui.nhacTheo(bang, PhuongTienController::nhacChon);
        GiaoDienChung.khiNhapDupDong(bang, this::suaPhuongTien);
        nhapDo = FormNhapDo.theoDoi(
                cacO.values().toArray(Control[]::new));

        taiLai();
    }

    /** Vì sao nút Sửa, Ngừng gửi đang tắt. */
    static String nhacChon(PhuongTien xe) {
        return xe == null ? "Chọn một xe trong bảng để tiếp tục."
                : "Xe " + xe.bienSo() + " đã ngừng gửi, chỉ có thể xem.";
    }

    private static boolean dangGuiDuocChon(PhuongTien xe) {
        return xe != null && xe.dangGui();
    }

    private void cauHinhChonHo() {
        OChonHo.gan(oHoGiaDinh, HoGiaDinh::maCanHo, HoGiaDinh::tenChuHo);
    }

    private void cauHinhBang() {
        cotMaCanHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().maCanHo()));
        cotLoaiXe.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().loai().getTen()));
        cotBienSo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().bienSo()));
        cotNgayBatDau.setCellValueFactory(
                d -> new SimpleStringProperty(
                        Ngay.dinhDang(d.getValue().ngayBatDau())));
        cotNgayNgung.setCellValueFactory(d -> {
            LocalDate ngay = d.getValue().ngayNgung();
            return new SimpleStringProperty(
                    ngay == null ? "" : Ngay.dinhDang(ngay));
        });
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().dangGui() ? "Đang gửi" : "Đã ngừng"));
        NhanTrangThai.gan(cotTrangThai);
        NhanHinh.gan(cotLoaiXe);
    }

    @FXML
    private void taiLai() {
        anThongBao();
        try {
            List<HoGiaDinh> dsHo = hoService.layDanhSachDangO();
            HoGiaDinh dangChon = oHoGiaDinh.getValue();
            oHoGiaDinh.getItems().setAll(dsHo);
            if (dangChon != null) {
                dsHo.stream()
                        .filter(h -> h.id() == dangChon.id())
                        .findFirst()
                        .ifPresent(oHoGiaDinh::setValue);
            }
            napBang(oTimKiem.getText());
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            nhanSoDong.setText("");
            hienLoi(loi.getMessage());
        }
    }

    private void napBang(String tuKhoa) {
        try {
            bangTrong.setText(GiaoDienChung.cauBangTrong(tuKhoa,
                    "Chưa có phương tiện nào. Bấm “Đăng ký phương "
                    + "tiện” để nhập.", "phương tiện"));
            List<PhuongTien> ds = ptService.timKiem(tuKhoa);
            CotBang.daTai(bang);
            CotBang.napGiuCho(bang, ds, PhuongTien::id);
            nhanSoDong.setText(GiaoDienChung.soDong(ds.size(),
                    tuKhoa.isBlank() ? ds.size()
                            : ptService.timKiem("").size(), "xe"));
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            nhanSoDong.setText("");
            hienLoi(loi.getMessage());
        }
    }

    /** Mở form trống để đăng ký xe. */
    @FXML
    private void moFormThem() {
        anThongBao();
        form.mo(oHoGiaDinh);
    }

    @FXML
    private void luu() {
        anThongBao();
        cacO.values().forEach(LoiDuoiO::an);
        if (!Ngay.hopLe(oNgayBatDau)) {
            return;
        }
        if (xeDangSua == null) {
            dangKyMoi();
        } else {
            luuSua();
        }
    }

    private void dangKyMoi() {
        anThongBao();
        HoGiaDinh ho = oHoGiaDinh.getValue();
        int hoId = ho == null ? 0 : ho.id();
        try {
            if (!dongYNgayBatDau(0, hoId, null)) {
                return;
            }
            int idMoi = ptService.dangKy(
                    hoId,
                    oLoaiXe.getValue(),
                    oBienSo.getText(),
                    oNgayBatDau.getValue());
            String bienChuan = PhuongTienService.chuanHoaBienSo(
                    oBienSo.getText());
            xoaTrangForm();
            napVaChon(idMoi);
            hienThanhCong("Đã đăng ký phương tiện " + bienChuan
                    + " cho hộ " + ho.maCanHo() + ".");
        } catch (LoiNhapLieu loi) {
            hienLoiTheoO(loi);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void luuSua() {
        anThongBao();
        PhuongTien xe = xeDangSua;
        try {
            if (!dongYNgayBatDau(xe.id(), xe.hoId(),
                    xe.ngayBatDau())) {
                return;
            }
            if (!ptService.capNhat(
                    xe.id(),
                    xe.hoId(),
                    oLoaiXe.getValue(),
                    oBienSo.getText(),
                    oNgayBatDau.getValue())) {
                hienLoi("Chưa có thay đổi nào để lưu.");
                return;
            }
            String bienChuan = PhuongTienService.chuanHoaBienSo(
                    oBienSo.getText());
            xoaTrangForm();
            napVaChon(xe.id());
            hienThanhCong("Đã lưu thay đổi của phương tiện " + bienChuan
                    + ".");
        } catch (LoiNhapLieu loi) {
            hienLoiTheoO(loi);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /** Hiện câu báo dưới các ô sai và đưa con trỏ về ô sai đầu tiên. */
    private void hienLoiTheoO(LoiNhapLieu loi) {
        if (!LoiDuoiO.hienCacO(cacO, loi::loiCua, cuonTrang)) {
            hienLoi(loi.getMessage());
        }
    }

    /**
     * Ngày bắt đầu gửi sau hôm nay, hoặc trước ngày hộ chuyển đến, thì hỏi
     * lại phòng khi gõ nhầm năm; đang sửa mà giữ nguyên ngày cũ thì không
     * hỏi.
     *
     * @param id mã xe đang sửa, 0 khi đăng ký mới
     * @param hoId hộ của xe, 0 khi chưa chọn
     * @param ngayCu ngày bắt đầu đang lưu, {@code null} khi đăng ký mới
     * @return {@code true} khi được lưu tiếp
     */
    private boolean dongYNgayBatDau(int id, int hoId, LocalDate ngayCu) {
        LocalDate ngay = oNgayBatDau.getValue();
        // Dữ liệu sai thì báo luôn, không hỏi rồi mới báo.
        ptService.kiemTra(id, hoId, oLoaiXe.getValue(), oBienSo.getText(),
                ngay);
        if (ngay.equals(ngayCu)) {
            return true;
        }
        if (!ngay.isAfter(LocalDate.now())) {
            HoGiaDinh ho = oHoGiaDinh.getValue();
            return HopThoai.hoiLai(CanHoi.guiTruocKhiDen(ngay,
                    ho == null ? null : ho.ngayChuyenDen()));
        }
        return HopThoai.hoiLai("Ngày bắt đầu gửi là "
                + Ngay.dinhDang(ngay) + "?", noiDungHoiNgay(ngay),
                "Lưu ngày này", "Hủy");
    }

    /** Hệ quả của ngày bắt đầu gửi ở tương lai (giả định 62). */
    static String noiDungHoiNgay(LocalDate ngay) {
        return "Ngày bắt đầu gửi sau ngày hôm nay. Xe chưa được tính phí gửi "
                + "trước tháng "
                + ngay.format(DateTimeFormatter.ofPattern("MM/yyyy")) + ". Vui "
                + "lòng kiểm tra lại ngày đã nhập.";
    }

    @FXML
    private void suaPhuongTien() {
        PhuongTien xe = bang.getSelectionModel().getSelectedItem();
        if (!dangGuiDuocChon(xe)) {
            return;
        }
        anThongBao();
        cheDoSua(xe);
        oHoGiaDinh.getItems().stream()
                .filter(h -> h.id() == xe.hoId())
                .findFirst()
                .ifPresent(oHoGiaDinh::setValue);
        oLoaiXe.setValue(xe.loai());
        oBienSo.setText(xe.bienSo());
        Ngay.dat(oNgayBatDau, xe.ngayBatDau());
        nhapDo.datMoc();
        form.mo(oBienSo);
    }

    @FXML
    private void ngungGuiPhuongTien() {
        anThongBao();
        PhuongTien xe = bang.getSelectionModel().getSelectedItem();
        if (!dangGuiDuocChon(xe)) {
            hienLoi("Vui lòng chọn một phương tiện đang gửi để ngừng gửi.");
            return;
        }
        Optional<LocalDate> ngayNgung = hienHopThoaiNgungGui(xe);
        if (ngayNgung.isEmpty()) {
            return;
        }
        if (xeDangSua != null && xeDangSua.id() == xe.id()) {
            xoaTrangForm();
        }
        napVaChon(xe.id());
        hienThanhCong("Đã ngừng gửi phương tiện " + xe.bienSo() + " từ ngày "
                + Ngay.dinhDang(ngayNgung.get()) + ".");
    }

    @FXML
    private void nhapLai() {
        xoaTrangForm();
        anThongBao();
    }

    /** Hỏi ngày rồi ngừng gửi; lỗi hiện ngay trong hộp thoại. */
    private Optional<LocalDate> hienHopThoaiNgungGui(PhuongTien xe) {
        Dialog<LocalDate> hopThoai = new Dialog<>();
        hopThoai.setTitle("Ngừng gửi phương tiện – " + xe.bienSo());
        ButtonType nutXacNhan = new ButtonType(
                "Ngừng gửi", ButtonBar.ButtonData.OK_DONE);
        ButtonType nutHuy = new ButtonType(
                "Hủy", ButtonBar.ButtonData.CANCEL_CLOSE);
        hopThoai.getDialogPane().getButtonTypes().addAll(
                nutXacNhan, nutHuy);

        Label thongTin = new Label(xe.loai().getTen() + " " + xe.bienSo()
                + ", gửi từ " + Ngay.dinhDang(xe.ngayBatDau()));
        thongTin.getStyleClass().add("gia-tri-chi-xem");

        DatePicker oNgayNgung = new DatePicker(LocalDate.now());
        oNgayNgung.setMaxWidth(Double.MAX_VALUE);
        Ngay.ganDinhDang(oNgayNgung);

        Label loiNgay = new Label();
        loiNgay.getStyleClass().add("thong-bao-loi");
        loiNgay.setWrapText(true);
        loiNgay.setMinHeight(Region.USE_PREF_SIZE);
        loiNgay.setVisible(false);
        loiNgay.managedProperty().bind(loiNgay.visibleProperty());

        VBox noiDung = new VBox(
                HopThoai.phanDau("Ngừng gửi phương tiện",
                        "Hộ " + xe.maCanHo() + ". Xe không bị tính phí gửi kể "
                        + "từ tháng sau tháng ngừng gửi. Thông tin xe vẫn được "
                        + "lưu và biển số có thể đăng ký lại."),
                oForm("Phương tiện", thongTin),
                oForm("Ngày ngừng gửi *", oNgayNgung, loiNgay));
        noiDung.getStyleClass().add("noi-dung");
        noiDung.setPrefWidth(500);

        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(noiDung);
        HopThoai.chonSanNutAnToan(hopThoai, nutXacNhan, nutHuy);
        Node nutNgung = hopThoai.getDialogPane().lookupButton(nutXacNhan);
        nutNgung.addEventFilter(ActionEvent.ACTION, suKien -> {
            if (!Ngay.hopLe(oNgayNgung)) {
                loiNgay.setVisible(false);
                hopThoai.getDialogPane().getScene().getWindow()
                        .sizeToScene();
                suKien.consume();
                return;
            }
            try {
                ptService.ngungGui(xe.id(), oNgayNgung.getValue());
            } catch (IllegalArgumentException | LoiKhongCoQuyen
                    | LoiCsdl loi) {
                loiNgay.setText(loi.getMessage());
                loiNgay.setVisible(true);
                hopThoai.getDialogPane().getScene().getWindow()
                        .sizeToScene();
                suKien.consume();
            }
        });
        hopThoai.setResultConverter(
                nut -> nut == nutXacNhan ? oNgayNgung.getValue() : null);
        return hopThoai.showAndWait();
    }

    private void cheDoSua(PhuongTien xe) {
        xeDangSua = xe;
        boolean sua = xe != null;
        tieuDeForm.setText(sua
                ? "Sửa phương tiện của hộ " + xe.maCanHo()
                : TIEU_DE_THEM);
        moTaForm.setText(sua ? MO_TA_SUA : MO_TA_THEM);
        nutLuu.setText(sua ? "Lưu thay đổi" : "Lưu phương tiện");
        oHoGiaDinh.setDisable(sua);
    }

    private void xoaTrangForm() {
        form.thu();
        cheDoSua(null);
        oBienSo.clear();
        oLoaiXe.setValue(LoaiPhuongTien.XE_MAY);
        Ngay.dat(oNgayBatDau, LocalDate.now());
        cacO.values().forEach(LoiDuoiO::an);
        nhapDo.datMoc();
    }

    /**
     * Nạp lại bảng và chọn xe vừa lưu; xe không khớp từ khóa đang lọc thì
     * xóa từ khóa để vẫn thấy xe đó.
     */
    private void napVaChon(int id) {
        napBang(oTimKiem.getText());
        if (!CotBang.chonDong(bang, xe -> xe.id() == id)
                && !oTimKiem.getText().isBlank()) {
            // Xóa chữ trong ô tìm là bảng tự nạp lại.
            oTimKiem.clear();
            CotBang.chonDong(bang, xe -> xe.id() == id);
        }
    }

    private static VBox oForm(String nhan, Node... o) {
        Label tenO = new Label(nhan);
        tenO.getStyleClass().add("nhan-truong");
        VBox khoi = new VBox(tenO);
        khoi.getChildren().addAll(o);
        khoi.getStyleClass().add("o-form");
        return khoi;
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
    }

    private void hienLoi(String tb) {
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(tb);
        thongBaoLoi.setVisible(true);
    }

    private void hienThanhCong(String tb) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(tb);
        thongBaoThanhCong.setVisible(true);
    }
}