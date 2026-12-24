package com.bluemoon.controller;

import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.TamTruTamVangDaoJdbc;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.TamTruTamVangService.O;
import com.bluemoon.service.TamTruTamVangService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.FormThuGon;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.OChonHo;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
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
import javafx.util.StringConverter;

/** Điều khiển màn hình quản lý tạm trú, tạm vắng. */
public class TamTruTamVangController {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String TIEU_DE_THEM = "Thêm khai báo";
    private static final String MO_TA_THEM = "Đang thêm khai báo cho hộ "
            + "đang chọn ở trên.";
    private static final String MO_TA_SUA =
            "Người của đợt không đổi được.";

    /** Bảng hẹp thì số CCCD, lý do đọc ở thanh kết khi chọn dòng. */
    private static final double BANG_HEP = 900;
    private static final double DU_COT_CCCD = 1100;

    private static final String CHUA_CHON_HO =
            "Chọn một hộ gia đình ở trên để xem lịch sử khai báo.";

    private final HoGiaDinhService hoService;
    private final TamTruTamVangService ttvService;

    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private ComboBox<HoGiaDinh> oHoGiaDinh;
    @FXML private ComboBox<NguoiTrongHo> oNhanKhau;
    @FXML private ComboBox<String> oLoaiKhaiBao;
    @FXML private TextField oSoGiay;
    @FXML private TextField oDiaChiVang;
    @FXML private DatePicker oTuNgay;
    @FXML private DatePicker oDenNgay;
    @FXML private TextField oLyDo;

    @FXML private ScrollPane cuonTrang;
    @FXML private Label tieuDeForm;
    @FXML private Label moTaForm;
    @FXML private HBox ketForm;
    @FXML private HBox ketDanhSach;
    @FXML private VBox khungForm;
    @FXML private Button nutLuu;
    @FXML private Button nutNhapLai;
    @FXML private Button nutSua;

    /** Ô nhập theo tên ô ở Service, đúng thứ tự trên form. */
    private final Map<O, Control> cacO = new LinkedHashMap<>();

    private FormThuGon form;

    /** Đợt đang sửa trên form; {@code null} khi form dùng để thêm. */
    private TamTruTamVang dotDangSua;

    @FXML
    private Label goiYChon;
    @FXML
    private Label moTaBang;
    @FXML private TableView<TamTruTamVang> bang;
    @FXML private Label bangTrong;
    @FXML private TableColumn<TamTruTamVang, String> cotHoTen;
    @FXML private TableColumn<TamTruTamVang, String> cotCccd;
    @FXML private TableColumn<TamTruTamVang, String> cotLoai;
    @FXML private TableColumn<TamTruTamVang, String> cotTuNgay;
    @FXML private TableColumn<TamTruTamVang, String> cotDenNgay;
    @FXML private TableColumn<TamTruTamVang, String> cotSoGiay;
    @FXML private TableColumn<TamTruTamVang, String> cotDiaChi;
    @FXML private TableColumn<TamTruTamVang, String> cotLyDo;

    /** Khởi tạo bộ điều khiển. */
    public TamTruTamVangController() {
        this.hoService = new HoGiaDinhService(new HoGiaDinhDaoJdbc());
        this.ttvService = new TamTruTamVangService(
                new TamTruTamVangDaoJdbc());
    }

    /** Dữ liệu chưa lưu trên form, để nhắc khi rời màn hình. */
    private FormNhapDo nhapDo;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());

        oLoaiKhaiBao.setItems(FXCollections.observableArrayList(
                "TAM_TRU", "TAM_VANG"));
        oLoaiKhaiBao.setConverter(new StringConverter<>() {
            @Override
            public String toString(String loai) {
                return nhanLoai(loai);
            }

            @Override
            public String fromString(String s) {
                return null;
            }
        });
        oLoaiKhaiBao.setValue("TAM_TRU");
        oLoaiKhaiBao.getSelectionModel().selectedItemProperty()
                .addListener((ob, cu, moi) -> capNhatTrangThaiForm(moi));
        capNhatTrangThaiForm("TAM_TRU");
        Ngay.ganDinhDang(oTuNgay);
        Ngay.ganDinhDang(oDenNgay);

        cacO.put(O.NHAN_KHAU, oNhanKhau);
        cacO.put(O.LOAI, oLoaiKhaiBao);
        cacO.put(O.NOI_DEN, oDiaChiVang);
        cacO.put(O.TU_NGAY, oTuNgay);
        cacO.put(O.DEN_NGAY, oDenNgay);
        cacO.put(O.SO_GIAY, oSoGiay);
        cacO.put(O.LY_DO, oLyDo);
        form = new FormThuGon(khungForm, ketForm, ketDanhSach, cuonTrang);
        cauHinhBang();
        cauHinhChonHo();
        cauHinhChonNhanKhau();
        nutSua.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !suaDuoc(bang.getSelectionModel().getSelectedItem()),
                bang.getSelectionModel().selectedItemProperty(),
                oNhanKhau.getItems()));
        GiaoDienChung.khiNhapDupDong(bang, this::suaKhaiBao);
        GiaoDienChung.goiYChon(goiYChon, bang, dot -> dot == null
                ? "Chọn một đợt trong danh sách để sửa."
                : suaDuoc(dot) ? "Đang chọn đợt của " + dot.hoTen()
                        + chiTiet(dot) + GiaoDienChung.CACH_SUA
                : dot.hoTen() + " đã chuyển đi, chỉ xem được.");
        moTaBang.textProperty().bind(Bindings.createStringBinding(
                () -> bang.getItems().size() + " đợt", bang.getItems()));
        bang.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            cotCccd.setVisible(moi.doubleValue() >= DU_COT_CCCD);
            cotLyDo.setVisible(rong);
        });
        nhapDo = FormNhapDo.theoDoi(
                cacO.values().toArray(Control[]::new));
        taiLai();
    }

    /** Số CCCD và lý do của đợt, vd ", CCCD 0012…, lý do: Công tác". */
    static String chiTiet(TamTruTamVang dot) {
        return (dot.soCccd() == null ? "" : ", CCCD " + dot.soCccd())
                + (dot.lyDo() == null || dot.lyDo().isBlank() ? ""
                        : ", lý do: " + dot.lyDo().strip());
    }

    /** Chỉ sửa được đợt của người đang ở (người có trong ô Nhân khẩu). */
    private boolean suaDuoc(TamTruTamVang dot) {
        return dot != null && oNhanKhau.getItems().stream()
                .anyMatch(nk -> nk.id() == dot.nhanKhauId());
    }

    private void capNhatTrangThaiForm(String loai) {
        if ("TAM_TRU".equals(loai)) {
            oDiaChiVang.clear();
            oDiaChiVang.setDisable(true);
        } else {
            oDiaChiVang.setDisable(false);
        }
    }

    private void cauHinhBang() {
        cotHoTen.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().hoTen()));
        cotCccd.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().soCccd()));
        cotLoai.setCellValueFactory(
                d -> new SimpleStringProperty(
                        nhanLoai(d.getValue().loai())));
        cotTuNgay.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().tuNgay().format(NGAY)));
        cotDenNgay.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().denNgay().format(NGAY)));
        cotSoGiay.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().soGiay()));
        cotDiaChi.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().diaChiTamVang()));
        cotLyDo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().lyDo()));
    }

    private static String nhanLoai(String loai) {
        if ("TAM_TRU".equals(loai)) {
            return "Tạm trú";
        }
        return "TAM_VANG".equals(loai) ? "Tạm vắng" : "";
    }

    private void cauHinhChonHo() {
        OChonHo.gan(oHoGiaDinh, HoGiaDinh::maCanHo, HoGiaDinh::tenChuHo);
        oHoGiaDinh.getSelectionModel().selectedItemProperty()
                .addListener((ob, cu, moi) -> {
                    // Đổi hộ thì bỏ dở việc sửa đợt của hộ cũ.
                    if (dotDangSua != null) {
                        xoaTrangForm();
                    }
                    napBangKhaiBao(moi);
                    taiDanhSachNhanKhau(moi);
                });
    }

    private void cauHinhChonNhanKhau() {
        oNhanKhau.setConverter(new StringConverter<>() {
            @Override
            public String toString(NguoiTrongHo nk) {
                if (nk == null) {
                    return "";
                }
                String cccd = nk.soCccd() == null
                        ? "Không CCCD" : nk.soCccd();
                return nk.hoTen() + " (" + cccd + ")";
            }

            @Override
            public NguoiTrongHo fromString(String s) {
                return null;
            }
        });
    }

    @FXML
    private void taiLai() {
        anThongBao();
        try {
            HoGiaDinh dangChon = oHoGiaDinh.getValue();
            List<HoGiaDinh> dsHo = hoService.layDanhSachDangO();
            oHoGiaDinh.getItems().setAll(dsHo);
            HoGiaDinh giu = dangChon == null ? null : dsHo.stream()
                    .filter(h -> h.id() == dangChon.id())
                    .findFirst().orElse(null);
            oHoGiaDinh.setValue(giu);
            napBangKhaiBao(giu);
            taiDanhSachNhanKhau(giu);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi.getMessage());
        }
    }

    private void taiDanhSachNhanKhau(HoGiaDinh ho) {
        if (ho == null) {
            oNhanKhau.getItems().clear();
            return;
        }
        try {
            List<NguoiTrongHo> dsNk = ttvService.layNguoiTrongHo(ho.id());
            oNhanKhau.getItems().setAll(dsNk);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void napBangKhaiBao(HoGiaDinh ho) {
        if (ho == null) {
            bang.getItems().clear();
            CotBang.daTai(bang);
            bangTrong.setText(CHUA_CHON_HO);
            return;
        }
        try {
            List<TamTruTamVang> ds = ttvService.layDanhSachTheoHo(ho.id());
            CotBang.daTai(bang);
            CotBang.napGiuCho(bang, ds, TamTruTamVang::id);
            bangTrong.setText(
                    "Hộ này chưa có đợt tạm trú, tạm vắng nào.");
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi.getMessage());
        }
    }

    /** Đưa đợt đang chọn lên form để sửa (US-031). */
    @FXML
    private void suaKhaiBao() {
        TamTruTamVang dot = bang.getSelectionModel().getSelectedItem();
        if (!suaDuoc(dot)) {
            return;
        }
        anThongBao();
        xoaTrangForm();
        cheDoSua(dot);
        oNhanKhau.getItems().stream()
                .filter(nk -> nk.id() == dot.nhanKhauId())
                .findFirst().ifPresent(oNhanKhau::setValue);
        oLoaiKhaiBao.setValue(dot.loai());
        oSoGiay.setText(dot.soGiay());
        Ngay.dat(oTuNgay, dot.tuNgay());
        Ngay.dat(oDenNgay, dot.denNgay());
        oDiaChiVang.setText(dot.diaChiTamVang());
        oLyDo.setText(dot.lyDo());
        nhapDo.datMoc();
        form.mo(oLoaiKhaiBao);
    }

    /**
     * Đổi form giữa thêm và sửa đợt; khi sửa thì ô Nhân khẩu bị khóa.
     *
     * @param dot đợt cần sửa, {@code null} để về chế độ thêm
     */
    private void cheDoSua(TamTruTamVang dot) {
        dotDangSua = dot;
        boolean sua = dot != null;
        tieuDeForm.setText(sua ? "Sửa đợt khai báo của " + dot.hoTen()
                : TIEU_DE_THEM);
        moTaForm.setText(sua ? MO_TA_SUA : MO_TA_THEM);
        nutLuu.setText(sua ? "Lưu thay đổi" : "Lưu khai báo");
        nutNhapLai.setText(sua ? "Hủy sửa" : "Hủy thêm");
        oNhanKhau.setDisable(sua);
    }

    /** Mở form trống để thêm khai báo. */
    @FXML
    private void moFormThem() {
        anThongBao();
        form.mo(oHoGiaDinh.getValue() == null ? oHoGiaDinh : oNhanKhau);
    }

    @FXML
    private void themKhaiBao() {
        anThongBao();
        cacO.values().forEach(LoiDuoiO::an);
        if (!Ngay.hopLe(oTuNgay, oDenNgay)) {
            return;
        }
        NguoiTrongHo nk = oNhanKhau.getValue();
        try {
            String soGiay = gonHoacNull(oSoGiay.getText());
            String lyDo = gonHoacNull(oLyDo.getText());
            String diaChi = gonHoacNull(oDiaChiVang.getText());

            YeuCauKhaiBao yc = new YeuCauKhaiBao(
                    nk == null ? 0 : nk.id(),
                    oLoaiKhaiBao.getValue(),
                    soGiay,
                    oTuNgay.getValue(),
                    oDenNgay.getValue(),
                    lyDo,
                    diaChi);

            if (dotDangSua != null) {
                int dotId = dotDangSua.id();
                if (!ttvService.suaKhaiBao(dotId, yc)) {
                    hienLoi("Chưa có thay đổi nào để lưu.");
                    return;
                }
                xoaTrangForm();
                napBangKhaiBao(oHoGiaDinh.getValue());
                bang.getItems().stream().filter(d -> d.id() == dotId)
                        .findFirst()
                        .ifPresent(bang.getSelectionModel()::select);
                hienThanhCong("Đã lưu thay đổi của đợt khai báo.");
                return;
            }
            ttvService.themKhaiBao(yc);
            xoaTrangForm();
            napBangKhaiBao(oHoGiaDinh.getValue());
            hienThanhCong("Đã thêm khai báo của " + nk.hoTen() + ", từ "
                    + Ngay.dinhDang(yc.tuNgay()) + " đến "
                    + Ngay.dinhDang(yc.denNgay()) + ".");
        } catch (LoiNhapLieu loi) {
            if (!LoiDuoiO.hienCacO(cacO, loi::loiCua, cuonTrang)) {
                hienLoi(loi.getMessage());
            }
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /**
     * Chữ đã cắt khoảng trắng, hoặc {@code null} nếu ô trống. Ô được điền
     * từ đợt không có số giấy, lý do, nơi đến trả về {@code null} chứ không
     * phải chuỗi rỗng.
     */
    static String gonHoacNull(String chu) {
        return chu == null || chu.isBlank() ? null : chu.trim();
    }

    @FXML
    private void nhapLai() {
        xoaTrangForm();
        anThongBao();
    }

    /** Xóa các ô và đưa form về chế độ thêm khai báo. */
    private void xoaTrangForm() {
        form.thu();
        cheDoSua(null);
        oNhanKhau.setValue(null);
        oLoaiKhaiBao.setValue("TAM_TRU");
        oSoGiay.clear();
        Ngay.dat(oTuNgay, null);
        Ngay.dat(oDenNgay, null);
        oLyDo.clear();
        oDiaChiVang.clear();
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