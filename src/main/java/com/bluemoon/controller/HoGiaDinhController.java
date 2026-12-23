package com.bluemoon.controller;

import javafx.scene.control.CheckBox;
import java.util.Set;
import java.util.Locale;
import java.util.HashSet;
import com.bluemoon.util.HopThoai;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.YeuCauSuaHo;
import com.bluemoon.model.YeuCauThemHo;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Điều khiển màn hình quản lý hộ gia đình ({@code ho-gia-dinh.fxml}).
 */
public class HoGiaDinhController {

    private static final String NHAN_NAM = "Nam";
    private static final String NHAN_NU = "Nữ";
    private static final String TIEU_DE_THEM = "THÊM HỘ GIA ĐÌNH MỚI";
    private static final String MO_TA_THEM = "Các ô có dấu * là bắt buộc; "
            + "ô ghi (tạm trú *) chỉ bắt buộc khi tạm trú.";
    private static final String MO_TA_SUA = "Các ô có dấu * là bắt buộc. "
            + "Mã căn hộ không sửa được: nhập sai mã thì đánh dấu hộ chuyển "
            + "đi rồi thêm lại.";

   private final DateTimeFormatter dinhDangNgay;
    private final HoGiaDinhService hoGiaDinhService;

    /** Khởi tạo controller với dịch vụ hộ gia đình mặc định. */
    public HoGiaDinhController() {
        HoGiaDinhDaoJdbc dao = new HoGiaDinhDaoJdbc();
        this.hoGiaDinhService = new HoGiaDinhService(dao);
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
    private Label goiYChon;
    @FXML
    private Label moTaBang;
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
    private Button nutLuu;
    @FXML
    private Button nutNhapLai;
    @FXML
    private Button nutSua;
    @FXML
    private Button nutChuyenDi;

    /** Hộ đang sửa trên form; {@code null} khi form dùng để thêm hộ. */
    private HoGiaDinh hoDangSua;

    /** Mã các hộ đã chuyển đi trong bảng đang hiện. */
    private Set<Integer> hoDaChuyenDi = new HashSet<>();

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty()
                .bind(thongBaoThanhCong.visibleProperty());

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

        cauHinhBang();
        BooleanBinding khongThaoTacDuoc = Bindings.createBooleanBinding(
                () -> !suaDuoc(bangHo.getSelectionModel().getSelectedItem()),
                bangHo.getSelectionModel().selectedItemProperty());
        nutSua.disableProperty().bind(khongThaoTacDuoc);
        nutChuyenDi.disableProperty().bind(khongThaoTacDuoc);
        GiaoDienChung.goiYChon(goiYChon, bangHo, ho -> ho == null
                ? "Chọn một hộ trong danh sách để sửa hoặc đánh dấu chuyển "
                        + "đi."
                : suaDuoc(ho) ? "Đang chọn hộ " + ho.maCanHo()
                        + GiaoDienChung.CACH_SUA
                : "Hộ " + ho.maCanHo() + " đã chuyển đi, chỉ xem được.");
        GiaoDienChung.khiNhapDupDong(bangHo, this::suaHo);
        GiaoDienChung.ganSoDong(moTaBang, bangHo, "hộ");
        taiLai();
    }

    /** Chỉ sửa được hộ đang ở (giả định 53). */
    private boolean suaDuoc(HoGiaDinh ho) {
        return ho != null && !hoDaChuyenDi.contains(ho.id());
    }

    private void cauHinhBang() {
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
            bangHoTrong.setText(GiaoDienChung.cauBangTrong(tuKhoa,
                    "Chưa có hộ nào đang ở. Nhập thông tin ở trên rồi bấm "
                    + "“Lưu hộ gia đình”.", "hộ"));
            CotBang.napGiuCho(bangHo, danhSach, HoGiaDinh::id);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bangHo.getItems().clear();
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
            oTimKiem.clear();
            napBang();
            CotBang.chonDong(bangHo, hoVuaLuu);
        }
    }

    /** Lưu form: thêm hộ mới, hoặc lưu thay đổi của hộ đang sửa. */
    @FXML
    private void luu() {
        anThongBao();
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
        cuonTrang.setVvalue(0);
        oLoaiCanHo.requestFocus();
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
        tieuDeForm.setText(sua ? "SỬA THÔNG TIN HỘ " + ho.maCanHo()
                : TIEU_DE_THEM);
        moTaForm.setText(sua ? MO_TA_SUA : MO_TA_THEM);
        nutLuu.setText(sua ? "Lưu thay đổi" : "Lưu hộ gia đình");
        nutNhapLai.setText(sua ? "Hủy sửa" : "Nhập lại");
        oMaCanHo.setEditable(!sua);
        oMaCanHo.setFocusTraversable(!sua);
        for (Node o : List.of(oTenChuHo, oNgaySinhChuHo, oGioiTinhChuHo,
                oCccdChuHo, oLoaiCuTruChuHo, oNoiThuongTruChuHo, oTamTruTu,
                oTamTruDen)) {
            // Ẩn cả ô lẫn nhãn; LuoiForm dồn các ô còn lại.
            o.getParent().setVisible(!sua);
            o.getParent().setManaged(!sua);
        }
    }

    private void luuSuaHo() {
        anThongBao();
        HoGiaDinh ho = hoDangSua;
        try {
            YeuCauSuaHo yc = new YeuCauSuaHo(ho.id(), oLoaiCanHo.getValue(),
                    docSoNguyen(oTang.getText(), "Tầng"),
                    docSoThuc(oDienTich.getText(), "Diện tích"),
                    oSoDienThoai.getText(), oNgayChuyenDen.getValue());
            Optional<YearMonth> thangChot =
                    hoGiaDinhService.thangChotCanNhac(ho, yc);
            if (thangChot.isPresent() && !HopThoai.xacNhan(
                    "Đổi diện tích hộ " + ho.maCanHo() + "?",
                    nhacDienTich(ho.dienTich(), yc.dienTich(),
                            thangChot.get()), "Lưu thay đổi")) {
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
                + ": các tháng đã chốt giữ nguyên số tiền, chỉ các lần chốt "
                + "sau tính theo diện tích mới.";
    }

    private void themHo() {
        try {
            Integer tang = docSoNguyen(oTang.getText(), "Tầng");
            BigDecimal dienTich = docSoThuc(
                    oDienTich.getText(), "Diện tích");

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
            hienLoi("Chọn một hộ trong danh sách để đánh dấu chuyển đi.");
            return;
        }
        if (hoDaChuyenDi.contains(ho.id())) {
            hienLoi("Hộ " + ho.maCanHo() + " đã chuyển đi trước đó.");
            return;
        }
        try {
            BigDecimal no = hoGiaDinhService.tongNoCuaHo(ho.id());
            String noiDung = "Hộ " + ho.maCanHo() + " và " + ho.soThanhVien()
                    + " nhân khẩu đang ở sẽ chuyển sang Đã chuyển đi. Thao "
                    + "tác này không hoàn tác được.";
            if (no.signum() > 0) {
                noiDung += String.format(Locale.forLanguageTag("vi-VN"),
                        "%n%nHộ còn nợ %,.0f đ. Khoản nợ được giữ để thu "
                        + "tiếp.", no);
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

    private Integer docSoNguyen(String chuoi, String tenTruong) {
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(chuoi.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    tenTruong + " phải là số nguyên, ví dụ 5.");
        }
    }

    private BigDecimal docSoThuc(String chuoi, String tenTruong) {
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            return DienTich.doc(chuoi);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    tenTruong + " phải là số, ví dụ 72,50.");
        }
    }

    /** Xóa các ô và đưa form về chế độ thêm hộ. */
    private void xoaTrangForm() {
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

    /** Hiện câu báo dưới ô sai và đưa con trỏ về ô đó. */
    private void hienLoiTheoO(LoiNhapLieu loi) {
        String cau = loi.loiCua(HoGiaDinhService.O.NGAY_CHUYEN_DEN);
        if (cau == null) {
            hienLoi(loi.getMessage());
            return;
        }
        LoiDuoiO.hien(oNgayChuyenDen, cau);
        oNgayChuyenDen.requestFocus();
        GiaoDienChung.cuonToi(cuonTrang, oNgayChuyenDen.getParent());
    }

    private void hienThanhCong(String thongDiep) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(thongDiep);
        thongBaoThanhCong.setVisible(true);
    }
}