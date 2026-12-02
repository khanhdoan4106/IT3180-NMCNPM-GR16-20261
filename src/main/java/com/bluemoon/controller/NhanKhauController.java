package com.bluemoon.controller;


import javafx.scene.layout.VBox;
import javafx.scene.Node;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.HopThoai;
import com.bluemoon.dao.NhanKhauDao;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.dao.BienDongNhanKhauDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.NhanKhauDaoJdbc;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.service.BienDongNhanKhauService;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NhanKhauService;
import com.bluemoon.util.Ngay;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.GridPane;

/**
 * Điều khiển màn hình quản lý nhân khẩu ({@code nhan-khau.fxml}).
 */
public class NhanKhauController {

    private static final String NAM = "Nam";
    private static final String NU = "Nữ";
    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final HoGiaDinhService hoService;
    private final NhanKhauService nkService;
    private final BienDongNhanKhauService bienDongService;

    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private ComboBox<HoGiaDinh> oHoGiaDinh;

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

    @FXML private TableView<NhanKhau> bang;
    @FXML private TableColumn<NhanKhau, String> cotHoTen;
    @FXML private TableColumn<NhanKhau, String> cotNgaySinh;
    @FXML private TableColumn<NhanKhau, String> cotGioiTinh;
    @FXML private TableColumn<NhanKhau, String> cotQuanHe;
    @FXML private TableColumn<NhanKhau, String> cotCccd;
    @FXML private TableColumn<NhanKhau, String> cotLoaiCuTru;
    @FXML private TableColumn<NhanKhau, String> cotNoiThuongTru;

    /** Khởi tạo controller. */
    public NhanKhauController() {
        this.hoService = new HoGiaDinhService(new HoGiaDinhDaoJdbc());
        this.nkService = new NhanKhauService(new NhanKhauDaoJdbc());
        this.bienDongService = new BienDongNhanKhauService(
                new BienDongNhanKhauDaoJdbc());
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(
                thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());

        oGioiTinh.setItems(FXCollections.observableArrayList(NAM, NU));
        oGioiTinh.setValue(NAM);

        oQuanHe.setItems(FXCollections.observableArrayList(
                QuanHe.VO_CHONG, QuanHe.CON, QuanHe.BO_ME, QuanHe.KHAC));
        oQuanHe.setValue(QuanHe.CON);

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

        cauHinhBang();
        cauHinhChonHo();
        taiLai();
    }

    private void cauHinhBang() {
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

    private void cauHinhChonHo() {
        oHoGiaDinh.setConverter(new StringConverter<HoGiaDinh>() {
            @Override
            public String toString(HoGiaDinh ho) {
                if (ho == null) {
                    return "";
                }
                return ho.maCanHo() + " - " + ho.tenChuHo();
            }

            @Override
            public HoGiaDinh fromString(String s) {
                return null;
            }
        });

        oHoGiaDinh.getSelectionModel().selectedItemProperty()
                .addListener((ob, cu, moi) -> napBangNhanKhau(moi));
    }

    @FXML
    private void taiLai() {
        anThongBao();
        try {
            List<HoGiaDinh> dsHo = hoService.layDanhSachDangO();
            oHoGiaDinh.getItems().setAll(dsHo);
            HoGiaDinh dangChon = oHoGiaDinh.getValue();
            if (dangChon != null && !dsHo.contains(dangChon)) {
                oHoGiaDinh.setValue(null);
            } else {
                napBangNhanKhau(oHoGiaDinh.getValue());
            }
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void napBangNhanKhau(HoGiaDinh ho) {
        if (ho == null) {
            bang.getItems().clear();
            return;
        }
        try {
            List<NhanKhau> ds = nkService.layDanhSachTheoHo(ho.id());
            bang.getItems().setAll(ds);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            hienLoi(loi.getMessage());
        }
    }

    @FXML
    private void themNhanKhau() {
        HoGiaDinh ho = oHoGiaDinh.getValue();
        if (ho == null) {
            hienLoi("Vui lòng chọn một hộ gia đình.");
            return;
        }
        try {
            YeuCauThemNhanKhau yc = new YeuCauThemNhanKhau(
                    ho.id(),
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
                    oTamTruDen.getValue());

            nkService.themNhanKhau(yc);
            xoaTrangForm();
            napBangNhanKhau(ho);
            hienThanhCong("Đã thêm nhân khẩu thành công.");
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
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
        List<NhanKhau> tatCa = bang.getItems();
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
            hienThanhCong("Đã đổi chủ hộ thành công.");
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private Optional<YeuCauDoiChuHo> hienHopThoaiDoiChuHo(
            HoGiaDinh ho, NhanKhau chuHoCu, List<NhanKhau> ungVien) {
        Dialog<YeuCauDoiChuHo> hopThoai = new Dialog<>();
        hopThoai.setTitle("Đổi chủ hộ - Hộ " + ho.maCanHo());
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
        chonQuanHeCu.setValue(QuanHe.VO_CHONG);
        chonQuanHeCu.disableProperty().bind(oRoiHo.selectedProperty());

        Label chuHoHienTai = new Label(
                chuHoCu != null ? chuHoCu.hoTen() : "");
        chuHoHienTai.getStyleClass().add("gia-tri-chi-xem");
        chonMoi.setMaxWidth(Double.MAX_VALUE);
        chonQuanHeCu.setMaxWidth(Double.MAX_VALUE);
        VBox noiDung = new VBox(
                dauKhung("ĐỔI CHỦ HỘ", "Hộ " + ho.maCanHo()
                        + ": chọn thành viên đang ở làm chủ hộ mới."),
                oForm("Chủ hộ hiện tại", chuHoHienTai),
                oForm("Chủ hộ mới *", chonMoi),
                oRoiHo,
                oForm("Quan hệ mới của chủ hộ cũ", chonQuanHeCu));
        noiDung.getStyleClass().add("noi-dung");
        noiDung.setPrefWidth(440);

        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(noiDung);
        hopThoai.getDialogPane().lookupButton(nutLuu).getStyleClass()
                .add("nut-chinh");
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
        hopThoai.setTitle("Lịch sử biến động - Hộ " + ho.maCanHo());
        hopThoai.getDialogPane().getButtonTypes().add(
                new ButtonType("Đóng", ButtonBar.ButtonData.CANCEL_CLOSE));
        HopThoai.ganKieu(hopThoai);

        TableView<BienDongNhanKhau> bangLs = new TableView<>();
        bangLs.setPrefSize(840, 420);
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
        bangLs.getItems().setAll(ds);

        VBox noiDung = new VBox(dauKhung("LỊCH SỬ BIẾN ĐỘNG",
                "Hộ " + ho.maCanHo() + ", mới nhất ở trên; chỉ xem."),
                bangLs);
        noiDung.getStyleClass().add("noi-dung");
        hopThoai.getDialogPane().setContent(noiDung);
        hopThoai.showAndWait();
    }

    /** Tiêu đề khung in hoa và dòng phụ, như đầu khung trong FXML. */
    private static VBox dauKhung(String tieuDe, String moTa) {
        Label td = new Label(tieuDe);
        td.getStyleClass().add("tieu-de-khung");
        Label mt = new Label(moTa);
        mt.getStyleClass().add("mo-ta-khung");
        mt.setWrapText(true);
        VBox dau = new VBox(td, mt);
        dau.getStyleClass().add("dau-khung");
        return dau;
    }

    /** Nhãn đứng trên ô nhập (o-form trong ui.md). */
    private static VBox oForm(String nhan, Node o) {
        VBox khoi = new VBox(new Label(nhan), o);
        khoi.getStyleClass().add("o-form");
        return khoi;
    }

    private void xoaTrangForm() {
        oHoTen.clear();
        oNgaySinh.setValue(null);
        oGioiTinh.setValue(NAM);
        oQuanHe.setValue(QuanHe.CON);
        oCccd.clear();
        oDanToc.clear();
        oTonGiao.clear();
        oNgheNghiep.clear();
        oLoaiCuTru.setValue(LoaiCuTru.THUONG_TRU);
        oNoiThuongTru.clear();
        oTamTruTu.setValue(null);
        oTamTruDen.setValue(null);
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