package com.bluemoon.controller;

import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhuongTienDaoJdbc;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.HoGiaDinhService.O;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.PhuongTienService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.FormThuGon;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Điều khiển màn hình quản lý hộ gia đình ({@code ho-gia-dinh.fxml}).
 */
public class HoGiaDinhController {

    private static final String NHAN_NAM = "Nam";
    private static final String NHAN_NU = "Nữ";
    private static final String TIEU_DE_THEM = "Thêm hộ gia đình";
    private static final String MO_TA_THEM = "Đang thêm hộ mới.";

    /** Bảng hẹp hơn mức này thì bớt cột loại, tầng, ngày chuyển đến. */
    private static final double BANG_HEP = 900;

    /** Dưới mức này chưa đủ chỗ cho cột loại. */
    private static final double BANG_VUA = 1020;

   private final DateTimeFormatter dinhDangNgay;
    private final HoGiaDinhService hoGiaDinhService;
    private final PhuongTienService phuongTienService =
            new PhuongTienService(new PhuongTienDaoJdbc());

    /** Khởi tạo controller với dịch vụ hộ gia đình mặc định. */
    public HoGiaDinhController() {
        this(new HoGiaDinhService(new HoGiaDinhDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param hoGiaDinhService nghiệp vụ hộ gia đình
     */
    HoGiaDinhController(HoGiaDinhService hoGiaDinhService) {
        this.hoGiaDinhService = hoGiaDinhService;
        this.dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    }
    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;
    @FXML
    private TextField oTimKiem;
    @FXML
    private TextField oMaCanHo;
    @FXML
    private ComboBox<LoaiCanHo> oLoaiCanHo;
    @FXML
    private TextField oTang;
    @FXML
    private TextField oDienTich;
    @FXML
    private TextField oSoDienThoai;
    @FXML
    private DatePicker oNgayChuyenDen;
    @FXML
    private TextField oTenChuHo;
    @FXML
    private DatePicker oNgaySinhChuHo;
    @FXML
    private ComboBox<String> oGioiTinhChuHo;
    @FXML
    private TextField oCccdChuHo;
    @FXML
    private ComboBox<LoaiCuTru> oLoaiCuTruChuHo;
    @FXML
    private TextField oNoiThuongTruChuHo;
    @FXML
    private DatePicker oTamTruTu;
    @FXML
    private DatePicker oTamTruDen;

    @FXML
    private Label nhanSoDong;
    @FXML
    private TableView<HoGiaDinh> bangHo;
    @FXML
    private Label bangHoTrong;
    @FXML
    private TableColumn<HoGiaDinh, String> cotMaCanHo;
    @FXML
    private TableColumn<HoGiaDinh, String> cotLoaiCanHo;
    @FXML
    private TableColumn<HoGiaDinh, Integer> cotTang;
    @FXML
    private TableColumn<HoGiaDinh, String> cotDienTich;
    @FXML
    private TableColumn<HoGiaDinh, String> cotChuHo;
    @FXML
    private TableColumn<HoGiaDinh, String> cotSoDienThoai;
    @FXML
    private TableColumn<HoGiaDinh, Integer> cotSoThanhVien;
    @FXML
    private TableColumn<HoGiaDinh, String> cotNgayChuyenDen;
    @FXML
    private TableColumn<HoGiaDinh, String> cotTrangThai;
    @FXML
    private CheckBox oHienDaChuyenDi;

    @FXML
    private ScrollPane cuonTrang;
    @FXML
    private Label tieuDeForm;
    @FXML
    private Label moTaForm;
    @FXML
    private VBox khungForm;
    @FXML
    private HBox ketForm;
    @FXML
    private HBox ketDanhSach;
    @FXML
    private VBox nhomChuHo;
    @FXML
    private VBox nhomGiayTo;
    @FXML
    private VBox nhomCuTru;
    @FXML
    private Button nutLuu;
    @FXML
    private Button nutSua;
    @FXML private KhungNut khungSua;
    @FXML
    private Button nutChuyenDi;
    @FXML private KhungNut khungChuyenDi;

    private FormThuGon form;

    /** Ô nhập theo tên ô ở Service, đúng thứ tự trên form. */
    private final Map<O, Control> cacO = new LinkedHashMap<>();

    /** Hộ đang sửa trên form; {@code null} khi form dùng để thêm hộ. */
    private HoGiaDinh hoDangSua;

    /** Mã các hộ đã chuyển đi trong bảng đang hiện. */
    private Set<Integer> hoDaChuyenDi = new HashSet<>();

    /** Dữ liệu chưa lưu trên form, để nhắc khi rời màn hình. */
    private FormNhapDo nhapDo;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty()
                .bind(thongBaoThanhCong.visibleProperty());
        oTimKiem.textProperty().addListener((o, cu, moi) -> napBang());

        oLoaiCanHo.setItems(
                FXCollections.observableArrayList(LoaiCanHo.values()));
        oLoaiCanHo.setValue(LoaiCanHo.CAN_HO);

        oGioiTinhChuHo.setItems(
                FXCollections.observableArrayList(NHAN_NAM, NHAN_NU));
        oGioiTinhChuHo.setValue(NHAN_NAM);
        Ngay.dat(oNgayChuyenDen, LocalDate.now());
        Ngay.ganDinhDang(oNgaySinhChuHo);
        Ngay.ganDinhDang(oNgayChuyenDen);
        Ngay.ganDinhDang(oTamTruTu);
        Ngay.ganDinhDang(oTamTruDen);

        oLoaiCuTruChuHo.setItems(
                FXCollections.observableArrayList(LoaiCuTru.values()));
        oLoaiCuTruChuHo.setValue(LoaiCuTru.THUONG_TRU);
        BooleanBinding khongTamTru = oLoaiCuTruChuHo.valueProperty()
                .isNotEqualTo(LoaiCuTru.TAM_TRU);
        oNoiThuongTruChuHo.disableProperty().bind(khongTamTru);
        oTamTruTu.disableProperty().bind(khongTamTru);
        oTamTruDen.disableProperty().bind(khongTamTru);

        ghepCacO();
        form = new FormThuGon(khungForm, ketForm, ketDanhSach,
                cuonTrang);
        cauHinhBang();
        BooleanBinding khongThaoTacDuoc = Bindings.createBooleanBinding(
                () -> !suaDuoc(bangHo.getSelectionModel().getSelectedItem()),
                bangHo.getSelectionModel().selectedItemProperty());
        nutSua.disableProperty().bind(khongThaoTacDuoc);
        nutChuyenDi.disableProperty().bind(khongThaoTacDuoc);
        khungSua.nhacTheo(bangHo, HoGiaDinhController::nhacChon);
        khungChuyenDi.nhacTheo(bangHo, HoGiaDinhController::nhacChon);
        GiaoDienChung.khiNhapDupDong(bangHo, this::suaHo);
        nhapDo = FormNhapDo.theoDoi(
                cacO.values().toArray(Control[]::new));
        taiLai();
    }

    /** Vì sao nút Sửa, Đánh dấu chuyển đi đang tắt. */
    static String nhacChon(HoGiaDinh ho) {
        return ho == null ? "Chọn một hộ trong bảng để tiếp tục."
                : "Hộ " + ho.maCanHo() + " đã chuyển đi, chỉ có thể xem.";
    }

    private void ghepCacO() {
        cacO.put(O.MA_CAN_HO, oMaCanHo);
        cacO.put(O.LOAI_CAN_HO, oLoaiCanHo);
        cacO.put(O.TANG, oTang);
        cacO.put(O.DIEN_TICH, oDienTich);
        cacO.put(O.NGAY_CHUYEN_DEN, oNgayChuyenDen);
        cacO.put(O.SO_DIEN_THOAI, oSoDienThoai);
        cacO.put(O.TEN_CHU_HO, oTenChuHo);
        cacO.put(O.NGAY_SINH, oNgaySinhChuHo);
        cacO.put(O.GIOI_TINH, oGioiTinhChuHo);
        cacO.put(O.CCCD, oCccdChuHo);
        cacO.put(O.LOAI_CU_TRU, oLoaiCuTruChuHo);
        cacO.put(O.NOI_THUONG_TRU, oNoiThuongTruChuHo);
        cacO.put(O.TAM_TRU_TU, oTamTruTu);
        cacO.put(O.TAM_TRU_DEN, oTamTruDen);
    }

    /** Mở form trống để thêm hộ. */
    @FXML
    private void moFormThem() {
        anThongBao();
        form.mo(oMaCanHo);
    }

    /** Chỉ sửa được hộ đang ở (giả định 53). */
    private boolean suaDuoc(HoGiaDinh ho) {
        return ho != null && !hoDaChuyenDi.contains(ho.id());
    }

    private void cauHinhBang() {
        bangHo.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            cotLoaiCanHo.setVisible(
                    moi.doubleValue() >= BANG_VUA);
            cotTang.setVisible(rong);
            cotNgayChuyenDen.setVisible(rong);
        });
        cotMaCanHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().maCanHo()));
        cotLoaiCanHo.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().loaiCanHo().getNhan()));
        cotTang.setCellValueFactory(
                d -> new SimpleObjectProperty<>(d.getValue().tang()));
        cotDienTich.setCellValueFactory(
                d -> new SimpleStringProperty(
                        DienTich.dinhDang(d.getValue().dienTich())));
        cotChuHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().tenChuHo()));
        cotSoDienThoai.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().soDienThoai() != null
                                ? d.getValue().soDienThoai()
                                : ""));
        cotSoThanhVien.setCellValueFactory(
                d -> new SimpleObjectProperty<>(
                        d.getValue().soThanhVien()));
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                hoDaChuyenDi.contains(d.getValue().id())
                        ? "Đã chuyển đi" : "Đang ở"));
        NhanTrangThai.gan(cotTrangThai);
        cotNgayChuyenDen.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().ngayChuyenDen()
                                .format(dinhDangNgay)));
    }

    @FXML
    private void taiLai() {
        anThongBao();
        napBang();
    }

    /** Bật, tắt "Hiện cả hộ đã chuyển đi". */
    @FXML
    private void timKiem() {
        napBang();
    }

    private void napBang() {
        try {
            String tuKhoa = oTimKiem != null ? oTimKiem.getText() : "";
            boolean caDaChuyenDi = oHienDaChuyenDi.isSelected();
            hoDaChuyenDi = caDaChuyenDi
                    ? hoGiaDinhService.maHoDaChuyenDi() : new HashSet<>();
            List<HoGiaDinh> danhSach =
                    hoGiaDinhService.timKiem(tuKhoa, caDaChuyenDi);
            CotBang.daTai(bangHo);
            bangHoTrong.setText(GiaoDienChung.cauBangTrong(tuKhoa,
                    "Chưa có hộ nào đang ở. Bấm “Thêm hộ gia đình” "
                    + "để nhập.", "hộ"));
            CotBang.napGiuCho(bangHo, danhSach, HoGiaDinh::id);
            nhanSoDong.setText(GiaoDienChung.soDong(danhSach.size(),
                    tuKhoa.isBlank() ? danhSach.size() : hoGiaDinhService
                            .timKiem("", caDaChuyenDi).size(), "hộ"));
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bangHo.getItems().clear();
            CotBang.chuaTaiDuoc(bangHo);
            nhanSoDong.setText("");
            hienLoi(loi.getMessage());
        }
    }

    /**
     * Nạp lại bảng rồi chọn hộ vừa lưu; hộ không khớp từ khóa đang lọc thì
     * xóa từ khóa để vẫn thấy hộ đó.
     */
    private void napVaChon(Predicate<HoGiaDinh> hoVuaLuu) {
        napBang();
        if (!CotBang.chonDong(bangHo, hoVuaLuu)
                && !oTimKiem.getText().isBlank()) {
            // Xóa chữ trong ô tìm là bảng tự nạp lại.
            oTimKiem.clear();
            CotBang.chonDong(bangHo, hoVuaLuu);
        }
    }

    /** Lưu form: thêm hộ mới, hoặc lưu thay đổi của hộ đang sửa. */
    @FXML
    private void luu() {
        anThongBao();
        cacO.values().forEach(LoiDuoiO::an);
        if (!Ngay.hopLe(oNgaySinhChuHo, oNgayChuyenDen, oTamTruTu,
                oTamTruDen)) {
            return;
        }
        if (hoDangSua == null) {
            themHo();
        } else {
            luuSuaHo();
        }
    }

    /** Đưa hộ đang chọn lên form để sửa (US-028). */
    @FXML
    private void suaHo() {
        HoGiaDinh ho = bangHo.getSelectionModel().getSelectedItem();
        if (!suaDuoc(ho)) {
            return;
        }
        anThongBao();
        xoaTrangForm();
        cheDoSua(ho);
        oMaCanHo.setText(ho.maCanHo());
        oLoaiCanHo.setValue(ho.loaiCanHo());
        oTang.setText(String.valueOf(ho.tang()));
        oDienTich.setText(DienTich.dinhDang(ho.dienTich())
                .replace(" " + DienTich.DON_VI, "").replace(".", ""));
        oSoDienThoai.setText(ho.soDienThoai());
        Ngay.dat(oNgayChuyenDen, ho.ngayChuyenDen());
        nhapDo.datMoc();
        form.mo(oLoaiCanHo);
    }

    /**
     * Đổi form giữa thêm hộ và sửa hộ: khi sửa, mã căn hộ chỉ xem và các ô
     * về chủ hộ ẩn đi (chủ hộ là một nhân khẩu).
     *
     * @param ho hộ cần sửa, {@code null} để về chế độ thêm
     */
    private void cheDoSua(HoGiaDinh ho) {
        hoDangSua = ho;
        boolean sua = ho != null;
        tieuDeForm.setText(sua ? "Sửa hộ " + ho.maCanHo()
                : TIEU_DE_THEM);
        moTaForm.setText(sua ? "Đang sửa hộ " + ho.maCanHo() + ". Không thể "
                + "sửa mã căn hộ." : MO_TA_THEM);
        nutLuu.setText(sua ? "Lưu thay đổi" : "Lưu hộ gia đình");
        oMaCanHo.setEditable(!sua);
        oMaCanHo.setFocusTraversable(!sua);
        for (Node nhom : List.of(nhomChuHo, nhomGiayTo, nhomCuTru)) {
            nhom.setVisible(!sua);
            nhom.setManaged(!sua);
        }
    }

    private void luuSuaHo() {
        anThongBao();
        HoGiaDinh ho = hoDangSua;
        try {
            Map<O, String> loiSo = new EnumMap<>(O.class);
            Integer tang = docTang(loiSo);
            BigDecimal dienTich = docDienTich(loiSo);
            LoiNhapLieu.baoNeuCo(loiSo);
            YeuCauSuaHo yc = new YeuCauSuaHo(ho.id(), oLoaiCanHo.getValue(),
                    tang, dienTich, oSoDienThoai.getText(),
                    oNgayChuyenDen.getValue());
            Optional<YearMonth> thangChot =
                    hoGiaDinhService.thangChotCanNhac(ho, yc);
            if (thangChot.isPresent() && !HopThoai.hoiLai(
                    "Đổi diện tích hộ " + ho.maCanHo() + "?",
                    nhacDienTich(ho.dienTich(), yc.dienTich(),
                            thangChot.get()), "Lưu thay đổi", "Hủy")) {
                return;
            }
            if (!hoGiaDinhService.suaHoGiaDinh(yc)) {
                hienLoi("Chưa có thay đổi nào để lưu.");
                return;
            }
            xoaTrangForm();
            napVaChon(h -> h.id() == ho.id());
            hienThanhCong("Đã lưu thay đổi của hộ " + ho.maCanHo() + ".");
        } catch (LoiNhapLieu loi) {
            hienLoiTheoO(loi);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /** Câu nhắc trước khi đổi diện tích của hộ đã chốt công nợ (AC-082). */
    static String nhacDienTich(BigDecimal cu, BigDecimal moi,
            YearMonth thangChot) {
        return "Diện tích đổi từ " + DienTich.dinhDang(cu) + " thành "
                + DienTich.dinhDang(moi) + ". Hộ đã chốt công nợ đến tháng "
                + thangChot.format(DateTimeFormatter.ofPattern("MM/yyyy"))
                + ". Các tháng đã chốt giữ nguyên số tiền; diện tích mới áp "
                + "dụng từ lần chốt tiếp theo.";
    }

    private void themHo() {
        try {
            Map<O, String> loiSo = new EnumMap<>(O.class);
            Integer tang = docTang(loiSo);
            BigDecimal dienTich = docDienTich(loiSo);
            LoiNhapLieu.baoNeuCo(loiSo);

            YeuCauThemHo yc = new YeuCauThemHo(
                    oMaCanHo.getText(),
                    oLoaiCanHo.getValue(),
                    tang,
                    dienTich,
                    oSoDienThoai.getText(),
                    oNgayChuyenDen.getValue(),
                    oTenChuHo.getText(),
                    oNgaySinhChuHo.getValue(),
                    maGioiTinh(oGioiTinhChuHo.getValue()),
                    oCccdChuHo.getText(),
                    oLoaiCuTruChuHo.getValue(),
                    oNoiThuongTruChuHo.getText(),
                    oTamTruTu.getValue(),
                    oTamTruDen.getValue());

            hoGiaDinhService.themHoGiaDinh(yc);
            xoaTrangForm();
            napVaChon(h -> h.maCanHo().equalsIgnoreCase(
                    yc.maCanHo().strip()));
            hienThanhCong("Đã thêm hộ " + yc.maCanHo().strip()
                    .toUpperCase(Locale.ROOT) + ", chủ hộ "
                    + yc.tenChuHo().strip() + ".");
        } catch (LoiNhapLieu loi) {
            hienLoiTheoO(loi);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /**
     * Đánh dấu hộ đang chọn chuyển đi cùng mọi nhân khẩu đang ở, sau khi
     * hỏi xác nhận (không hoàn tác được; còn nợ thì báo số nợ, giả định
     * 21).
     */
    @FXML
    private void chuyenDiHo() {
        anThongBao();
        HoGiaDinh ho = bangHo.getSelectionModel().getSelectedItem();
        if (ho == null) {
            hienLoi("Vui lòng chọn một hộ trong bảng để đánh dấu chuyển đi.");
            return;
        }
        if (hoDaChuyenDi.contains(ho.id())) {
            hienLoi("Hộ " + ho.maCanHo() + " đã chuyển đi trước đó.");
            return;
        }
        try {
            BigDecimal no = hoGiaDinhService.tongNoCuaHo(ho.id());
            String noiDung = "Hộ " + ho.maCanHo() + " và " + ho.soThanhVien()
                    + " nhân khẩu đang ở sẽ chuyển sang trạng thái “Đã chuyển "
                    + "đi”. Không thể hoàn tác thao tác này.";
            if (no.signum() > 0) {
                noiDung += String.format(Locale.forLanguageTag("vi-VN"),
                        "%n%nHộ còn nợ %,.0f đ. Khoản nợ được giữ lại để tiếp "
                        + "tục thu.", no);
            }
            long soXe = phuongTienService.soXeDangGui(ho.id());
            if (soXe > 0) {
                noiDung += "\n\n" + soXe + " xe đang gửi của hộ cũng sẽ "
                        + "ngừng gửi.";
            }
            if (!HopThoai.xacNhan("Đánh dấu hộ " + ho.maCanHo()
                    + " chuyển đi?", noiDung, "Đánh dấu chuyển đi")) {
                return;
            }
            int soNguoi = hoGiaDinhService.chuyenDi(ho.id());
            if (hoDangSua != null && hoDangSua.id() == ho.id()) {
                xoaTrangForm();
            }
            napBang();
            hienThanhCong("Đã đánh dấu hộ " + ho.maCanHo() + " chuyển đi cùng "
                    + soNguoi + " nhân khẩu.");
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    @FXML
    private void nhapLai() {
        xoaTrangForm();
        anThongBao();
    }

    private String maGioiTinh(String nhan) {
        if (NHAN_NAM.equals(nhan)) {
            return "NAM";
        }
        if (NHAN_NU.equals(nhan)) {
            return "NU";
        }
        return null;
    }

    /** Tầng trong ô; trống thì để Service báo thiếu. */
    private Integer docTang(Map<O, String> loi) {
        String chuoi = oTang.getText();
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(chuoi.trim());
        } catch (NumberFormatException e) {
            loi.put(O.TANG, "Tầng phải là số nguyên, ví dụ 5.");
            return null;
        }
    }

    /** Diện tích trong ô; trống thì để Service báo thiếu. */
    private BigDecimal docDienTich(Map<O, String> loi) {
        String chuoi = oDienTich.getText();
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            return DienTich.doc(chuoi);
        } catch (NumberFormatException e) {
            loi.put(O.DIEN_TICH, "Diện tích phải là số, ví dụ 72,50.");
            return null;
        }
    }

    /** Xóa các ô, đưa form về chế độ thêm hộ và thu form lại. */
    private void xoaTrangForm() {
        form.thu();
        cheDoSua(null);
        oMaCanHo.clear();
        oLoaiCanHo.setValue(LoaiCanHo.CAN_HO);
        oTang.clear();
        oDienTich.clear();
        oSoDienThoai.clear();
        Ngay.dat(oNgayChuyenDen, LocalDate.now());
        oTenChuHo.clear();
        Ngay.dat(oNgaySinhChuHo, null);
        oGioiTinhChuHo.setValue(NHAN_NAM);
        oCccdChuHo.clear();
        oLoaiCuTruChuHo.setValue(LoaiCuTru.THUONG_TRU);
        oNoiThuongTruChuHo.clear();
        Ngay.dat(oTamTruTu, null);
        Ngay.dat(oTamTruDen, null);
        cacO.values().forEach(LoiDuoiO::an);
        nhapDo.datMoc();
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
    }

    private void hienLoi(String thongDiep) {
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(thongDiep);
        thongBaoLoi.setVisible(true);
    }

    /** Hiện câu báo dưới các ô sai và đưa con trỏ về ô sai đầu tiên. */
    private void hienLoiTheoO(LoiNhapLieu loi) {
        if (!LoiDuoiO.hienCacO(cacO, loi::loiCua, cuonTrang)) {
            hienLoi(loi.getMessage());
        }
    }

    private void hienThanhCong(String thongDiep) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(thongDiep);
        thongBaoThanhCong.setVisible(true);
    }
}