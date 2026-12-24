package com.bluemoon.controller;

import com.bluemoon.dao.BienDongNhanKhauDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.NhanKhauDao;
import com.bluemoon.dao.NhanKhauDaoJdbc;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.LyLichBoSung;
import com.bluemoon.model.NguoiTimThay;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.service.BienDongNhanKhauService;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.NhanKhauService.O;
import com.bluemoon.service.NhanKhauService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.FormThuGon;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.OChonHo;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Điều khiển màn hình quản lý nhân khẩu ({@code nhan-khau.fxml}).
 */
public class NhanKhauController {

    private static final String NAM = "Nam";
    private static final String NU = "Nữ";
    private static final String TIEU_DE_THEM = "Thêm thành viên";
    private static final String MO_TA_THEM = "Đang thêm thành viên vào hộ "
            + "đang chọn ở trên.";
    private static final String MO_TA_SUA =
            "Đợt tạm trú, tạm vắng không sửa ở đây.";

    /** Bảng hẹp hơn mức này thì bớt cột cư trú (có ở "Xem chi tiết"). */
    private static final double BANG_HEP = 1000;
    /** Bảng hẹp hơn mức này (đang mở form) thì ẩn cả cột Giới tính. */
    private static final double BANG_VUA = 760;
    /** Hộp chi tiết: số cột và bề rộng, vừa cửa sổ 1120×645. */
    private static final int SO_COT_CHI_TIET = 3;
    private static final double RONG_CHI_TIET = 720;
    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final HoGiaDinhService hoService;
    private final NhanKhauService nkService;
    private final BienDongNhanKhauService bienDongService;

    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private ComboBox<HoGiaDinh> oHoGiaDinh;

    @FXML private TextField oTimNguoi;
    @FXML private Label moTaTimNguoi;
    @FXML private TableView<NguoiTimThay> bangTimNguoi;
    @FXML private TableColumn<NguoiTimThay, String> cotTimHoTen;
    @FXML private TableColumn<NguoiTimThay, String> cotTimNgaySinh;
    @FXML private TableColumn<NguoiTimThay, String> cotTimCanHo;
    @FXML private TableColumn<NguoiTimThay, String> cotTimTrangThai;

    @FXML private TextField oHoTen;
    @FXML private DatePicker oNgaySinh;
    @FXML private ComboBox<String> oGioiTinh;
    @FXML private ComboBox<QuanHe> oQuanHe;
    @FXML private TextField oCccd;
    @FXML private TextField oDanToc;
    @FXML private TextField oTonGiao;
    @FXML private TextField oNgheNghiep;
    @FXML private ComboBox<LoaiCuTru> oLoaiCuTru;
    @FXML private TextField oNoiThuongTru;
    @FXML private DatePicker oTamTruTu;
    @FXML private DatePicker oTamTruDen;
    @FXML private TextField oBiDanh;
    @FXML private TextField oNoiSinh;
    @FXML private TextField oQueQuan;
    @FXML private TextField oNoiLamViec;
    @FXML private DatePicker oNgayCapCccd;
    @FXML private TextField oNoiCapCccd;
    @FXML private TextField oGhiChu;

    @FXML private ScrollPane cuonTrang;
    @FXML private Label tieuDeForm;
    @FXML private Label moTaForm;
    @FXML private Label goiYQuanHe;
    @FXML private VBox khungForm;
    @FXML private HBox ketForm;
    @FXML private HBox ketDanhSach;
    @FXML private Button nutLuu;
    @FXML private Button nutNhapLai;
    @FXML private Button nutXem;
    @FXML private Button nutSua;
    @FXML
    private Button nutChuyenDi;

    private FormThuGon form;

    /** Ô nhập theo tên ô ở Service, đúng thứ tự trên màn. */
    private final Map<O, Control> cacO = new LinkedHashMap<>();

    /** Người đang sửa trên form; {@code null} khi form dùng để thêm. */
    private NhanKhau nkDangSua;

    @FXML
    private Label goiYChon;
    @FXML
    private Label moTaBang;
    @FXML private TableView<NhanKhau> bang;
    @FXML private TableColumn<NhanKhau, String> cotHoTen;
    @FXML private TableColumn<NhanKhau, String> cotNgaySinh;
    @FXML private TableColumn<NhanKhau, String> cotGioiTinh;
    @FXML private TableColumn<NhanKhau, String> cotQuanHe;
    @FXML private TableColumn<NhanKhau, String> cotCccd;
    @FXML private TableColumn<NhanKhau, String> cotLoaiCuTru;
    @FXML private TableColumn<NhanKhau, String> cotNoiThuongTru;
    @FXML private TableColumn<NhanKhau, String> cotTrangThai;
    @FXML private CheckBox oHienDaChuyenDi;

    /** Mã các nhân khẩu đã chuyển đi trong bảng đang hiện. */
    private Set<Integer> nkDaChuyenDi = new HashSet<>();

    /** Khởi tạo controller. */
    public NhanKhauController() {
        this.hoService = new HoGiaDinhService(new HoGiaDinhDaoJdbc());
        this.nkService = new NhanKhauService(new NhanKhauDaoJdbc());
        this.bienDongService = new BienDongNhanKhauService(
                new BienDongNhanKhauDaoJdbc());
    }

    /** Dữ liệu chưa lưu trên form, để nhắc khi rời màn hình. */
    private FormNhapDo nhapDo;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(
                thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());

        oGioiTinh.setItems(FXCollections.observableArrayList(NAM, NU));
        oGioiTinh.setValue(NAM);

        chonQuanHe(null);

        oLoaiCuTru.setItems(
                FXCollections.observableArrayList(LoaiCuTru.values()));
        oLoaiCuTru.setValue(LoaiCuTru.THUONG_TRU);
        BooleanBinding khongTamTru = oLoaiCuTru.valueProperty()
                .isNotEqualTo(LoaiCuTru.TAM_TRU);
        oNoiThuongTru.disableProperty().bind(khongTamTru);
        oTamTruTu.disableProperty().bind(khongTamTru);
        oTamTruDen.disableProperty().bind(khongTamTru);
        Ngay.ganDinhDang(oNgaySinh);
        Ngay.ganDinhDang(oTamTruTu);
        Ngay.ganDinhDang(oTamTruDen);
        Ngay.ganDinhDang(oNgayCapCccd);
        goiYQuanHe.managedProperty().bind(goiYQuanHe.visibleProperty());

        ghepCacO();
        form = new FormThuGon(khungForm, ketForm, ketDanhSach,
                cuonTrang);
        cauHinhBang();
        cauHinhChonHo();
        cauHinhTimNguoi();
        BooleanBinding khongThaoTacDuoc = Bindings.createBooleanBinding(
                () -> !suaDuoc(bang.getSelectionModel().getSelectedItem()),
                bang.getSelectionModel().selectedItemProperty());
        nutXem.disableProperty().bind(bang.getSelectionModel()
                .selectedItemProperty().isNull());
        nutSua.disableProperty().bind(khongThaoTacDuoc);
        nutChuyenDi.disableProperty().bind(khongThaoTacDuoc);
        GiaoDienChung.goiYChon(goiYChon, bang, nk -> nk == null
                ? "Chọn một người."
                : suaDuoc(nk) ? "Nhấp đúp để sửa."
                : "Đã chuyển đi, chỉ xem được.");
        GiaoDienChung.khiNhapDupDong(bang, () -> {
            if (suaDuoc(bang.getSelectionModel().getSelectedItem())) {
                suaNhanKhau();
            } else {
                xemChiTiet();
            }
        });
        moTaBang.textProperty().bind(Bindings.createStringBinding(
                () -> bang.getItems().size() + " người", bang.getItems()));
        bang.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            cotLoaiCuTru.setVisible(rong);
            cotNoiThuongTru.setVisible(rong);
            cotGioiTinh.setVisible(moi.doubleValue() >= BANG_VUA);
        });
        // Ô chọn hộ dùng để xem danh sách, không phải dữ liệu nhập.
        nhapDo = FormNhapDo.theoDoi(cacO.values().stream()
                .filter(o -> o != oHoGiaDinh).toArray(Control[]::new));
        taiLai();
    }

    private void ghepCacO() {
        cacO.put(O.HO, oHoGiaDinh);
        cacO.put(O.HO_TEN, oHoTen);
        cacO.put(O.NGAY_SINH, oNgaySinh);
        cacO.put(O.GIOI_TINH, oGioiTinh);
        cacO.put(O.QUAN_HE, oQuanHe);
        cacO.put(O.BI_DANH, oBiDanh);
        cacO.put(O.CCCD, oCccd);
        cacO.put(O.NGAY_CAP, oNgayCapCccd);
        cacO.put(O.NOI_CAP, oNoiCapCccd);
        cacO.put(O.NOI_SINH, oNoiSinh);
        cacO.put(O.QUE_QUAN, oQueQuan);
        cacO.put(O.DAN_TOC, oDanToc);
        cacO.put(O.TON_GIAO, oTonGiao);
        cacO.put(O.NGHE_NGHIEP, oNgheNghiep);
        cacO.put(O.NOI_LAM_VIEC, oNoiLamViec);
        cacO.put(O.LOAI_CU_TRU, oLoaiCuTru);
        cacO.put(O.NOI_THUONG_TRU, oNoiThuongTru);
        cacO.put(O.TAM_TRU_TU, oTamTruTu);
        cacO.put(O.TAM_TRU_DEN, oTamTruDen);
        cacO.put(O.GHI_CHU, oGhiChu);
    }

    /** Mở form trống để thêm thành viên. */
    @FXML
    private void moFormThem() {
        anThongBao();
        form.mo(oHoGiaDinh.getValue() == null ? oHoGiaDinh : oHoTen);
    }

    /** Chỉ sửa được người đang ở (giả định 53). */
    private boolean suaDuoc(NhanKhau nk) {
        return nk != null && !nkDaChuyenDi.contains(nk.id());
    }

    /**
     * Danh sách quan hệ chọn được: chủ hộ thì khóa ở "Chủ hộ", người khác
     * không chọn được "Chủ hộ" (AC-086).
     *
     * @param nk người đang sửa, {@code null} khi thêm
     */
    private void chonQuanHe(NhanKhau nk) {
        boolean laChuHo = nk != null && "CHU_HO".equals(nk.quanHe());
        oQuanHe.setItems(laChuHo
                ? FXCollections.observableArrayList(QuanHe.CHU_HO)
                : FXCollections.observableArrayList(QuanHe.VO_CHONG,
                        QuanHe.CON, QuanHe.BO_ME, QuanHe.KHAC));
        oQuanHe.setValue(nk == null ? QuanHe.CON : QuanHe.tuMa(nk.quanHe()));
        oQuanHe.setDisable(laChuHo);
    }

    private void cauHinhBang() {
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                nkDaChuyenDi.contains(d.getValue().id())
                        ? "Đã chuyển đi" : "Đang ở"));
        NhanTrangThai.gan(cotTrangThai);
        cotHoTen.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().hoTen()));
        cotNgaySinh.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().ngaySinh().format(NGAY)));
        cotGioiTinh.setCellValueFactory(
                d -> new SimpleStringProperty(
                        "NAM".equals(d.getValue().gioiTinh())
                                ? NAM : NU));
        cotQuanHe.setCellValueFactory(
                d -> new SimpleStringProperty(
                        QuanHe.tuMa(d.getValue().quanHe()).getNhan()));
        cotCccd.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().soCccd() != null
                                ? d.getValue().soCccd() : ""));
        cotLoaiCuTru.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().loaiCuTru().getNhan()));
        cotNoiThuongTru.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().noiThuongTru() != null
                                ? d.getValue().noiThuongTru() : ""));
    }

    private void cauHinhTimNguoi() {
        cotTimHoTen.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().hoTen()));
        cotTimNgaySinh.setCellValueFactory(d -> new SimpleStringProperty(
                Ngay.dinhDang(d.getValue().ngaySinh())));
        cotTimCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotTimTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().dangO() ? "Đang ở" : "Đã chuyển đi"));
        NhanTrangThai.gan(cotTimTrangThai);
        for (Node nut : List.of(moTaTimNguoi, bangTimNguoi)) {
            nut.managedProperty().bind(nut.visibleProperty());
            nut.setVisible(false);
        }
        GiaoDienChung.khiNgungGo(oTimNguoi, this::timNguoi);
        GiaoDienChung.khiChonDong(bangTimNguoi, this::moNguoi);
    }

    /** Tìm trong cả tòa nhà; gõ chưa đủ 2 ký tự thì ẩn kết quả. */
    private void timNguoi() {
        String tuKhoa = oTimNguoi.getText().strip();
        boolean du = tuKhoa.length() >= NhanKhauService.SO_KY_TU_TOI_THIEU;
        moTaTimNguoi.setVisible(!tuKhoa.isEmpty());
        if (!du) {
            bangTimNguoi.setVisible(false);
            moTaTimNguoi.setText("Gõ ít nhất "
                    + NhanKhauService.SO_KY_TU_TOI_THIEU + " ký tự.");
            return;
        }
        try {
            List<NguoiTimThay> ketQua = nkService.timTrongToaNha(tuKhoa);
            bangTimNguoi.getItems().setAll(ketQua);
            bangTimNguoi.setVisible(!ketQua.isEmpty());
            moTaTimNguoi.setText(cauTimNguoi(ketQua.size()));
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bangTimNguoi.setVisible(false);
            moTaTimNguoi.setVisible(false);
            hienLoi(loi.getMessage());
        }
    }

    /**
     * Câu ghi trên bảng kết quả tìm người.
     *
     * @param so số người tìm thấy
     * @return câu hiện cho người dùng
     */
    static String cauTimNguoi(int so) {
        if (so == 0) {
            return "Không tìm thấy ai có họ tên hoặc số CCCD như vậy.";
        }
        return (so < NhanKhauService.SO_NGUOI_TIM_TOI_DA
                ? "Tìm thấy " + so + " người. "
                : "Hiện " + so + " người đầu tiên, gõ thêm để thu hẹp. ")
                + "Bấm một người để mở hộ của người đó.";
    }

    /** Mở hộ và chọn đúng dòng của người vừa tìm thấy. */
    private void moNguoi(NguoiTimThay nguoi) {
        if (!FormNhapDo.dongYBo()) {
            return;
        }
        anThongBao();
        try {
            HoGiaDinh ho = timHo(nguoi.hoId());
            if (ho == null) {
                hienLoi("Không tìm thấy hộ " + nguoi.maCanHo()
                        + ". Hãy bấm “Tải lại” rồi tìm lại.");
                return;
            }
            xoaTrangForm();
            if (!nguoi.dangO()) {
                oHienDaChuyenDi.setSelected(true);
            }
            if (ho.equals(oHoGiaDinh.getValue())) {
                napBangNhanKhau(ho);
            } else {
                oHoGiaDinh.setValue(ho);
            }
            oTimNguoi.clear();
            timNguoi();
            CotBang.chonDong(bang, nk -> nk.id() == nguoi.id());
            bang.requestFocus();
            Platform.runLater(() -> GiaoDienChung.cuonToi(cuonTrang, bang));
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /** Hộ trong ô chọn; hộ đã chuyển đi thì thêm vào để xem được. */
    private HoGiaDinh timHo(int hoId) {
        for (HoGiaDinh ho : oHoGiaDinh.getItems()) {
            if (ho.id() == hoId) {
                return ho;
            }
        }
        HoGiaDinh ho = hoService.timKiem("", true).stream()
                .filter(h -> h.id() == hoId).findFirst().orElse(null);
        if (ho != null) {
            oHoGiaDinh.getItems().add(ho);
        }
        return ho;
    }

    private void cauHinhChonHo() {
        OChonHo.gan(oHoGiaDinh, HoGiaDinh::maCanHo, HoGiaDinh::tenChuHo);

        oHoGiaDinh.getSelectionModel().selectedItemProperty()
                .addListener((ob, cu, moi) -> {
                    // Đổi hộ thì bỏ dở việc sửa người của hộ cũ.
                    if (nkDangSua != null
                            && (moi == null || moi.id() != nkDangSua.hoId())) {
                        xoaTrangForm();
                    }
                    napBangNhanKhau(moi);
                });
    }

    @FXML
    private void taiLai() {
        anThongBao();
        try {
            HoGiaDinh dangChon = oHoGiaDinh.getValue();
            napLaiHo(dangChon == null ? 0 : dangChon.id());
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi.getMessage());
        }
    }

    private void napBangNhanKhau(HoGiaDinh ho) {
        if (ho == null) {
            CotBang.daTai(bang);
            bang.getItems().clear();
            return;
        }
        try {
            List<NhanKhau> ds = new ArrayList<>(
                    nkService.layDanhSachTheoHo(ho.id()));
            nkDaChuyenDi = new HashSet<>();
            if (oHienDaChuyenDi.isSelected()) {
                for (NhanKhau nk
                        : nkService.layDanhSachDaChuyenDiTheoHo(ho.id())) {
                    nkDaChuyenDi.add(nk.id());
                    ds.add(nk);
                }
            }
            CotBang.daTai(bang);
            CotBang.napGiuCho(bang, ds, NhanKhau::id);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi.getMessage());
        }
    }

    /** Lưu form: thêm thành viên, hoặc lưu thay đổi của người đang sửa. */
    @FXML
    private void luu() {
        anThongBao();
        cacO.values().forEach(LoiDuoiO::an);
        if (!Ngay.hopLe(oNgaySinh, oTamTruTu, oTamTruDen, oNgayCapCccd)) {
            return;
        }
        if (nkDangSua == null) {
            themNhanKhau();
        } else {
            luuSuaNhanKhau();
        }
    }

    /** Đưa thành viên đang chọn lên form để sửa (US-029). */
    @FXML
    private void suaNhanKhau() {
        NhanKhau nk = bang.getSelectionModel().getSelectedItem();
        if (!suaDuoc(nk)) {
            return;
        }
        anThongBao();
        try {
            YeuCauThemNhanKhau tt = nkService.layThongTin(nk.id());
            xoaTrangForm();
            cheDoSua(nk);
            dienForm(tt);
            nhapDo.datMoc();
            form.mo(oHoTen);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /** Xem đủ lý lịch của người đang chọn, kể cả người đã chuyển đi. */
    @FXML
    private void xemChiTiet() {
        NhanKhau nk = bang.getSelectionModel().getSelectedItem();
        if (nk == null) {
            return;
        }
        anThongBao();
        try {
            hienChiTiet(nk, nkService.layThongTin(nk.id()));
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void hienChiTiet(NhanKhau nk, YeuCauThemNhanKhau tt) {
        Dialog<Void> hopThoai = new Dialog<>();
        hopThoai.setTitle("Chi tiết nhân khẩu");
        hopThoai.getDialogPane().getButtonTypes().add(
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));
        HopThoai.ganKieu(hopThoai);
        GridPane luoi = new GridPane();
        luoi.getStyleClass().add("luoi-form");
        for (int i = 0; i < SO_COT_CHI_TIET; i++) {
            ColumnConstraints cot = new ColumnConstraints();
            cot.setPercentWidth(100.0 / SO_COT_CHI_TIET);
            luoi.getColumnConstraints().add(cot);
        }
        int o = 0;
        for (Map.Entry<String, String> muc : chiTiet(tt).entrySet()) {
            Label giaTri = new Label(muc.getValue());
            giaTri.getStyleClass().add("gia-tri-chi-xem");
            giaTri.setWrapText(true);
            giaTri.setMinHeight(Region.USE_PREF_SIZE);
            luoi.add(oForm(muc.getKey(), giaTri), o % SO_COT_CHI_TIET,
                    o / SO_COT_CHI_TIET);
            o++;
        }
        VBox noiDung = new VBox(HopThoai.phanDau(nk.hoTen(),
                suaDuoc(nk) ? "Đang ở, chỉ xem."
                        : "Đã chuyển đi, chỉ xem."), luoi);
        noiDung.getStyleClass().add("noi-dung");
        noiDung.setPrefWidth(RONG_CHI_TIET);
        hopThoai.getDialogPane().setContent(noiDung);
        hopThoai.showAndWait();
    }

    /**
     * Mọi trường đã nhập của một người theo thứ tự trên form; trường trống
     * ghi "–".
     *
     * @param tt thông tin đang lưu
     * @return tên trường và giá trị
     */
    static Map<String, String> chiTiet(YeuCauThemNhanKhau tt) {
        LyLichBoSung lyLich = tt.lyLich();
        Map<String, String> muc = new LinkedHashMap<>();
        muc.put("Ngày sinh", Ngay.dinhDang(tt.ngaySinh()));
        muc.put("Giới tính", "NAM".equals(tt.gioiTinh()) ? NAM : NU);
        muc.put("Quan hệ với chủ hộ",
                QuanHe.valueOf(tt.quanHe()).toString());
        muc.put("Bí danh", lyLich.biDanh());
        muc.put("Số CCCD", tt.soCccd());
        muc.put("Ngày cấp CCCD", lyLich.ngayCapCccd() == null ? null
                : Ngay.dinhDang(lyLich.ngayCapCccd()));
        muc.put("Nơi cấp CCCD", lyLich.noiCapCccd());
        muc.put("Nơi sinh", lyLich.noiSinh());
        muc.put("Quê quán", lyLich.queQuan());
        muc.put("Dân tộc", tt.danToc());
        muc.put("Tôn giáo", tt.tonGiao());
        muc.put("Nghề nghiệp", tt.ngheNghiep());
        muc.put("Nơi làm việc", lyLich.noiLamViec());
        muc.put("Loại cư trú", tt.loaiCuTru().toString());
        muc.put("Nơi thường trú", tt.noiThuongTru());
        muc.put("Ghi chú", lyLich.ghiChu());
        muc.replaceAll((ten, giaTri) -> giaTri == null || giaTri.isBlank()
                ? "–" : giaTri);
        return muc;
    }

    private void dienForm(YeuCauThemNhanKhau tt) {
        oHoTen.setText(tt.hoTen());
        Ngay.dat(oNgaySinh, tt.ngaySinh());
        oGioiTinh.setValue("NAM".equals(tt.gioiTinh()) ? NAM : NU);
        oCccd.setText(tt.soCccd());
        oDanToc.setText(tt.danToc());
        oTonGiao.setText(tt.tonGiao());
        oNgheNghiep.setText(tt.ngheNghiep());
        oLoaiCuTru.setValue(tt.loaiCuTru());
        oNoiThuongTru.setText(tt.noiThuongTru());
        LyLichBoSung lyLich = tt.lyLich();
        oBiDanh.setText(lyLich.biDanh());
        oNoiSinh.setText(lyLich.noiSinh());
        oQueQuan.setText(lyLich.queQuan());
        oNoiLamViec.setText(lyLich.noiLamViec());
        Ngay.dat(oNgayCapCccd, lyLich.ngayCapCccd());
        oNoiCapCccd.setText(lyLich.noiCapCccd());
        oGhiChu.setText(lyLich.ghiChu());
    }

    /**
     * Đổi form giữa thêm và sửa thành viên. Khi sửa, hai ô thời hạn của đợt
     * tạm trú đầu tiên ẩn đi.
     *
     * @param nk người cần sửa, {@code null} để về chế độ thêm
     */
    private void cheDoSua(NhanKhau nk) {
        nkDangSua = nk;
        boolean sua = nk != null;
        tieuDeForm.setText(sua ? "Sửa thông tin " + nk.hoTen()
                : TIEU_DE_THEM);
        moTaForm.setText(sua ? MO_TA_SUA : MO_TA_THEM);
        nutLuu.setText(sua ? "Lưu thay đổi" : "Lưu thành viên");
        nutNhapLai.setText(sua ? "Hủy sửa" : "Hủy thêm");
        chonQuanHe(nk);
        goiYQuanHe.setVisible(sua);
        for (Node o : List.of(oTamTruTu, oTamTruDen)) {
            o.getParent().setVisible(!sua);
            o.getParent().setManaged(!sua);
        }
    }

    /** Dữ liệu đang có trên form. */
    private YeuCauThemNhanKhau docForm(int hoId) {
        return new YeuCauThemNhanKhau(
                hoId,
                oHoTen.getText(),
                oNgaySinh.getValue(),
                NAM.equals(oGioiTinh.getValue()) ? "NAM" : "NU",
                oQuanHe.getValue().name(),
                oCccd.getText(),
                oDanToc.getText(),
                oTonGiao.getText(),
                oNgheNghiep.getText(),
                oLoaiCuTru.getValue(),
                oNoiThuongTru.getText(),
                oTamTruTu.getValue(),
                oTamTruDen.getValue(),
                new LyLichBoSung(oBiDanh.getText(), oNoiSinh.getText(),
                        oQueQuan.getText(), oNoiLamViec.getText(),
                        oNgayCapCccd.getValue(), oNoiCapCccd.getText(),
                        oGhiChu.getText()));
    }

    private void luuSuaNhanKhau() {
        anThongBao();
        NhanKhau nk = nkDangSua;
        try {
            if (!nkService.suaNhanKhau(nk.id(), docForm(nk.hoId()))) {
                hienLoi("Chưa có thay đổi nào để lưu.");
                return;
            }
            String ten = oHoTen.getText().strip();
            xoaTrangForm();
            napLaiHo(nk.hoId());
            CotBang.chonDong(bang, n -> n.id() == nk.id());
            hienThanhCong("Đã lưu thay đổi của " + ten + ".");
        } catch (LoiNhapLieu loi) {
            hienLoiTheoO(loi);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /** Đọc lại danh sách hộ (tên chủ hộ có thể vừa đổi) và giữ hộ đó. */
    private void napLaiHo(int hoId) {
        List<HoGiaDinh> dsHo = hoService.layDanhSachDangO();
        oHoGiaDinh.getItems().setAll(dsHo);
        oHoGiaDinh.setValue(dsHo.stream().filter(h -> h.id() == hoId)
                .findFirst().orElse(null));
        napBangNhanKhau(oHoGiaDinh.getValue());
    }

    private void themNhanKhau() {
        HoGiaDinh ho = oHoGiaDinh.getValue();
        try {
            var yc = docForm(ho == null ? 0 : ho.id());
            nkService.themNhanKhau(yc);
            xoaTrangForm();
            napBangNhanKhau(ho);
            hienThanhCong("Đã thêm " + yc.hoTen().strip() + " vào hộ "
                    + ho.maCanHo() + ".");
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

    @FXML
    private void nhapLai() {
        xoaTrangForm();
        anThongBao();
    }

    @FXML
    private void moHopThoaiDoiChuHo() {
        anThongBao();
        HoGiaDinh ho = oHoGiaDinh.getValue();
        if (ho == null) {
            hienLoi("Vui lòng chọn một hộ gia đình.");
            return;
        }
        // Chỉ người đang ở: bảng có thể đang hiện cả người đã chuyển đi.
        List<NhanKhau> tatCa = bang.getItems().stream()
                .filter(nk -> !nkDaChuyenDi.contains(nk.id())).toList();
        NhanKhau chuHoCu = tatCa.stream()
                .filter(nk -> "CHU_HO".equals(nk.quanHe()))
                .findFirst().orElse(null);
        List<NhanKhau> ungVien = tatCa.stream()
                .filter(nk -> !"CHU_HO".equals(nk.quanHe()))
                .toList();
        if (ungVien.isEmpty()) {
            hienLoi(NhanKhauDao.LOI_KHONG_CON_THANH_VIEN);
            return;
        }

        Optional<YeuCauDoiChuHo> ketQua =
                hienHopThoaiDoiChuHo(ho, chuHoCu, ungVien);
        if (ketQua.isEmpty()) {
            return;
        }
        try {
            nkService.doiChuHo(ketQua.get());
            taiLai();
            String chuHoMoi = ungVien.stream()
                    .filter(nk -> nk.id() == ketQua.get().chuHoMoiId())
                    .map(NhanKhau::hoTen).findFirst().orElse("");
            hienThanhCong(cauDaDoiChuHo(ho.maCanHo(), chuHoMoi,
                    chuHoCu == null ? null : chuHoCu.hoTen(),
                    ungVien.size() - 1));
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private Optional<YeuCauDoiChuHo> hienHopThoaiDoiChuHo(
            HoGiaDinh ho, NhanKhau chuHoCu, List<NhanKhau> ungVien) {
        Dialog<YeuCauDoiChuHo> hopThoai = new Dialog<>();
        hopThoai.setTitle("Đổi chủ hộ – Hộ " + ho.maCanHo());
        ButtonType nutLuu = new ButtonType(
                "Lưu chủ hộ mới", ButtonBar.ButtonData.OK_DONE);
        hopThoai.getDialogPane().getButtonTypes().addAll(nutLuu,
                new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE));

        ComboBox<NhanKhau> chonMoi = new ComboBox<>(
                FXCollections.observableArrayList(ungVien));
        chonMoi.setPrefWidth(260);
        chonMoi.setConverter(new StringConverter<NhanKhau>() {
            @Override
            public String toString(NhanKhau nk) {
                return nk == null ? "" : nk.hoTen() + " ("
                        + QuanHe.tuMa(nk.quanHe()).getNhan() + ")";
            }

            @Override
            public NhanKhau fromString(String s) {
                return null;
            }
        });
        chonMoi.getSelectionModel().selectFirst();

        CheckBox oRoiHo = new CheckBox("Chủ hộ cũ rời hộ (chuyển đi)");
        ComboBox<QuanHe> chonQuanHeCu = new ComboBox<>(
                FXCollections.observableArrayList(
                        QuanHe.VO_CHONG, QuanHe.CON,
                        QuanHe.BO_ME, QuanHe.KHAC));
        chonQuanHeCu.setPrefWidth(260);
        // Không điền sẵn: đoán sai thì sổ hộ ghi sai quan hệ.
        chonQuanHeCu.setPromptText("Chọn quan hệ...");
        chonQuanHeCu.disableProperty().bind(oRoiHo.selectedProperty());

        Label chuHoHienTai = new Label(
                chuHoCu != null ? chuHoCu.hoTen() : "");
        chuHoHienTai.getStyleClass().add("gia-tri-chi-xem");
        chonMoi.setMaxWidth(Double.MAX_VALUE);
        chonQuanHeCu.setMaxWidth(Double.MAX_VALUE);
        VBox khoiQuanHeCu = oForm("Quan hệ mới của chủ hộ cũ *",
                chonQuanHeCu);
        Label nhanQuanHeCu = (Label) khoiQuanHeCu.getChildren().get(0);
        // Chủ hộ cũ rời hộ thì không cần quan hệ mới.
        oRoiHo.selectedProperty().addListener((o, cu, moi) -> {
            nhanQuanHeCu.setText("Quan hệ mới của chủ hộ cũ"
                    + (moi ? "" : " *"));
            LoiDuoiO.an(chonQuanHeCu);
        });
        VBox noiDung = new VBox(
                HopThoai.phanDau("Đổi chủ hộ", "Hộ " + ho.maCanHo()
                        + ": chọn thành viên đang ở làm chủ hộ mới."),
                oForm("Chủ hộ hiện tại", chuHoHienTai),
                oForm("Chủ hộ mới *", chonMoi),
                oRoiHo,
                khoiQuanHeCu);
        noiDung.getStyleClass().add("noi-dung");
        noiDung.setPrefWidth(500);

        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(noiDung);
        Node luu = hopThoai.getDialogPane().lookupButton(nutLuu);
        luu.getStyleClass().add("nut-chinh");
        luu.addEventFilter(ActionEvent.ACTION, suKien -> {
            if (!oRoiHo.isSelected() && chonQuanHeCu.getValue() == null) {
                LoiDuoiO.hien(chonQuanHeCu, "Vui lòng chọn quan hệ của chủ "
                        + "hộ cũ với chủ hộ mới.");
                chonQuanHeCu.requestFocus();
                hopThoai.getDialogPane().getScene().getWindow().sizeToScene();
                suKien.consume();
                return;
            }
            NhanKhau moi = chonMoi.getValue();
            if (moi != null && chuaDu18(moi.ngaySinh(), LocalDate.now())
                    && !HopThoai.xacNhan("Chủ hộ mới chưa đủ 18 tuổi?",
                            moi.hoTen() + " sinh ngày "
                            + Ngay.dinhDang(moi.ngaySinh()) + ", chưa đủ 18 "
                            + "tuổi. Kiểm tra lại người được chọn; vẫn đúng "
                            + "thì lưu.", "Vẫn lưu", "Chọn lại")) {
                suKien.consume();
            }
        });
        hopThoai.setResultConverter(nut -> {
            if (nut != nutLuu || chonMoi.getValue() == null) {
                return null;
            }
            boolean roiHo = oRoiHo.isSelected();
            return new YeuCauDoiChuHo(ho.id(), chonMoi.getValue().id(),
                    roiHo, roiHo ? null : chonQuanHeCu.getValue());
        });
        return hopThoai.showAndWait();
    }

    /**
     * Người này còn thiếu tuổi thành niên hay không.
     *
     * @param ngaySinh ngày sinh, có thể {@code null}
     * @param homNay ngày tính tuổi
     * @return {@code true} khi chưa đủ 18 tuổi
     */
    static boolean chuaDu18(LocalDate ngaySinh, LocalDate homNay) {
        return ngaySinh != null && ngaySinh.plusYears(18).isAfter(homNay);
    }

    /**
     * Câu báo sau khi đổi chủ hộ. Còn thành viên khác thì nhắc xem lại quan
     * hệ của họ, vì phần mềm không tự suy ra được.
     *
     * @param maCanHo mã căn hộ
     * @param chuHoMoi tên chủ hộ mới
     * @param chuHoCu tên chủ hộ cũ, có thể {@code null}
     * @param soNguoiKhac số thành viên ngoài chủ hộ cũ và chủ hộ mới
     * @return câu báo
     */
    static String cauDaDoiChuHo(String maCanHo, String chuHoMoi,
            String chuHoCu, int soNguoiKhac) {
        return "Đã đổi chủ hộ " + maCanHo + " thành " + chuHoMoi + "."
                + (soNguoiKhac <= 0 ? "" : " Quan hệ của " + soNguoiKhac
                        + " thành viên khác vẫn ghi theo chủ hộ cũ"
                        + (chuHoCu == null ? "" : " (" + chuHoCu + ")")
                        + "; hãy xem lại và sửa cho đúng.");
    }

    @FXML
    private void taiLaiThanhVien() {
        anThongBao();
        napBangNhanKhau(oHoGiaDinh.getValue());
    }

    /**
     * Đánh dấu thành viên đang chọn chuyển đi, sau khi hỏi xác nhận. Chủ hộ
     * phải đổi chủ hộ trước (Service từ chối và hướng dẫn).
     */
    @FXML
    private void chuyenDiNhanKhau() {
        anThongBao();
        HoGiaDinh ho = oHoGiaDinh.getValue();
        NhanKhau nk = bang.getSelectionModel().getSelectedItem();
        if (ho == null || nk == null) {
            hienLoi("Chọn một thành viên trong danh sách để đánh dấu "
                    + "chuyển đi.");
            return;
        }
        if (nkDaChuyenDi.contains(nk.id())) {
            hienLoi(nk.hoTen() + " đã chuyển đi trước đó.");
            return;
        }
        if ("CHU_HO".equals(nk.quanHe())) {
            // Không làm được thì nói ngay, không hỏi xác nhận trước.
            boolean conNguoiKhac = bang.getItems().stream()
                    .anyMatch(n -> n.id() != nk.id()
                            && !nkDaChuyenDi.contains(n.id()));
            hienLoi(conNguoiKhac ? NhanKhauDao.LOI_CHU_HO_CON_THANH_VIEN
                    : NhanKhauDao.LOI_CHU_HO_MOT_MINH);
            return;
        }
        if (!HopThoai.xacNhan("Đánh dấu " + nk.hoTen() + " chuyển đi?",
                nk.hoTen() + " sẽ chuyển sang Đã chuyển đi khỏi hộ "
                + ho.maCanHo() + ". Thao tác này không hoàn tác được.",
                "Đánh dấu chuyển đi")) {
            return;
        }
        try {
            nkService.chuyenDi(nk.id());
            if (nkDangSua != null && nkDangSua.id() == nk.id()) {
                xoaTrangForm();
            }
            napBangNhanKhau(ho);
            hienThanhCong("Đã đánh dấu " + nk.hoTen() + " chuyển đi.");
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    @FXML
    private void moLichSuBienDong() {
        anThongBao();
        HoGiaDinh ho = oHoGiaDinh.getValue();
        if (ho == null) {
            hienLoi("Vui lòng chọn một hộ gia đình.");
            return;
        }
        try {
            List<BienDongNhanKhau> ds = bienDongService.layTheoHo(ho.id());
            hienHopThoaiLichSu(ho, ds);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void hienHopThoaiLichSu(HoGiaDinh ho,
            List<BienDongNhanKhau> ds) {
        Dialog<Void> hopThoai = new Dialog<>();
        hopThoai.setTitle("Lịch sử biến động – Hộ " + ho.maCanHo());
        hopThoai.getDialogPane().getButtonTypes().add(
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));
        HopThoai.ganKieu(hopThoai);

        TableView<BienDongNhanKhau> bangLs = new TableView<>();
        // Vừa cửa sổ nhỏ nhất 1120×645; hộp thoại kéo rộng được.
        bangLs.setPrefSize(840, 320);
        bangLs.setPlaceholder(new Label("Chưa có lịch sử biến động."));

        TableColumn<BienDongNhanKhau, String> cotNgay =
                new TableColumn<>("Ngày");
        cotNgay.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().ngay().format(NGAY)));
        cotNgay.setPrefWidth(120);

        TableColumn<BienDongNhanKhau, String> cotLoai =
                new TableColumn<>("Loại biến động");
        cotLoai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().loai().getNhan()));
        cotLoai.setPrefWidth(150);
        NhanTrangThai.gan(cotLoai);

        TableColumn<BienDongNhanKhau, String> cotTen =
                new TableColumn<>("Nhân khẩu");
        cotTen.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().hoTen()));
        cotTen.setPrefWidth(160);

        TableColumn<BienDongNhanKhau, String> cotGhiChu =
                new TableColumn<>("Ghi chú");
        cotGhiChu.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().ghiChu() != null ? d.getValue().ghiChu() : ""));
        cotGhiChu.setPrefWidth(260);

        TableColumn<BienDongNhanKhau, String> cotNguoi =
                new TableColumn<>("Người ghi");
        cotNguoi.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().nguoiGhi()));
        cotNguoi.setPrefWidth(110);

        bangLs.getColumns().addAll(
                List.of(cotNgay, cotLoai, cotTen, cotGhiChu, cotNguoi));
        CotBang.xepTheoGiaTri(bangLs);
        CotBang.gachOTrong(bangLs);
        bangLs.getItems().setAll(ds);

        VBox noiDung = new VBox(HopThoai.phanDau("Lịch sử biến động",
                "Hộ " + ho.maCanHo() + ", mới nhất ở trên; chỉ xem."),
                bangLs);
        noiDung.getStyleClass().add("noi-dung");
        hopThoai.getDialogPane().setContent(noiDung);
        hopThoai.showAndWait();
    }

    /** Nhãn đứng trên ô nhập (o-form trong ui.md). */
    private static VBox oForm(String nhan, Node o) {
        Label tenO = new Label(nhan);
        tenO.getStyleClass().add("nhan-truong");
        VBox khoi = new VBox(tenO, o);
        khoi.getStyleClass().add("o-form");
        return khoi;
    }

    /** Xóa các ô, đưa form về chế độ thêm thành viên và thu form lại. */
    private void xoaTrangForm() {
        form.thu();
        cheDoSua(null);
        oBiDanh.clear();
        oNoiSinh.clear();
        oQueQuan.clear();
        oNoiLamViec.clear();
        Ngay.dat(oNgayCapCccd, null);
        oNoiCapCccd.clear();
        oGhiChu.clear();
        oHoTen.clear();
        Ngay.dat(oNgaySinh, null);
        oGioiTinh.setValue(NAM);
        oCccd.clear();
        oDanToc.clear();
        oTonGiao.clear();
        oNgheNghiep.clear();
        oLoaiCuTru.setValue(LoaiCuTru.THUONG_TRU);
        oNoiThuongTru.clear();
        Ngay.dat(oTamTruTu, null);
        Ngay.dat(oTamTruDen, null);
        cacO.values().forEach(LoiDuoiO::an);
        nhapDo.datMoc();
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