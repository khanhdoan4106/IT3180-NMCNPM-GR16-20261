package com.bluemoon.controller;

import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.TamTruTamVangDaoJdbc;
import com.bluemoon.model.DotCuTru;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LocDotCuTru;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.YeuCauKhaiBao;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.TamTruTamVangService;
import com.bluemoon.service.TamTruTamVangService.O;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DaiSoLoc;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.FormThuGon;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanHinh;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.OChonHo;
import com.bluemoon.util.TimKiem;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;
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

/**
 * Điều khiển màn hình quản lý tạm trú, tạm vắng. Mở màn là thấy các đợt của
 * cả tòa nhà; dải số, ô tìm, ô chọn hộ chỉ thu hẹp danh sách đó.
 */
public class TamTruTamVangController {

    private static final String TIEU_DE_THEM = "Thêm khai báo";
    private static final String MO_TA_THEM =
            "Chọn hộ rồi chọn người cần khai báo.";
    private static final String MO_TA_SUA =
            "Không thể đổi người của đợt.";

    /**
     * Bảng hẹp thì cột "Loại", "Còn lại", "Lý do" thành dòng phụ của
     * cột bên cạnh; hẹp nữa thì đọc ở chú thích của dòng.
     */
    private static final double BANG_HEP = 1120;
    private static final double BANG_VUA = 960;

    private static final String CHUA_CO_DOT = "Chưa có khai báo tạm trú, tạm "
            + "vắng. Bấm “Thêm khai báo” để bắt đầu.";
    private static final String KHONG_KHOP =
            "Không tìm thấy đợt phù hợp. Bấm “Tất cả” hoặc xóa chữ trong ô tìm "
            + "kiếm để xem lại.";

    private final HoGiaDinhService hoService;
    private final TamTruTamVangService ttvService;

    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private DaiSoLoc daiSo;
    @FXML private TextField oTim;
    @FXML private ComboBox<HoGiaDinh> oHoGiaDinh;
    @FXML private ComboBox<HoGiaDinh> oHoForm;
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
    @FXML private Button nutSua;
    @FXML private KhungNut khungSua;

    /** Ô nhập theo tên ô ở Service, đúng thứ tự trên form. */
    private final Map<O, Control> cacO = new LinkedHashMap<>();

    private FormThuGon form;

    /** Đợt đang sửa trên form; {@code null} khi form dùng để thêm. */
    private DotCuTru dotDangSua;

    /** Mọi đợt vừa đọc, đã xếp thứ tự; bảng chỉ hiện phần khớp bộ lọc. */
    private List<DotCuTru> tatCa = List.of();

    @FXML
    private Label moTaBang;
    @FXML private TableView<DotCuTru> bang;
    @FXML private Label bangTrong;
    @FXML private TableColumn<DotCuTru, String> cotCanHo;
    @FXML private TableColumn<DotCuTru, String> cotHoTen;
    @FXML private TableColumn<DotCuTru, String> cotLoai;
    @FXML private TableColumn<DotCuTru, String> cotTuNgay;
    @FXML private TableColumn<DotCuTru, String> cotDenNgay;
    @FXML private TableColumn<DotCuTru, String> cotConLai;
    @FXML private TableColumn<DotCuTru, String> cotNoiDen;
    @FXML private TableColumn<DotCuTru, String> cotLyDo;
    @FXML private TableColumn<DotCuTru, String> cotTrangThai;

    /** Khởi tạo bộ điều khiển. */
    public TamTruTamVangController() {
        this(new HoGiaDinhService(new HoGiaDinhDaoJdbc()),
                new TamTruTamVangService(new TamTruTamVangDaoJdbc()));
    }

    /** Cho phép thay Service khi kiểm thử. */
    TamTruTamVangController(HoGiaDinhService hoService,
            TamTruTamVangService ttvService) {
        this.hoService = hoService;
        this.ttvService = ttvService;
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
        cauHinhLoc();
        cauHinhChonNhanKhau();
        nutSua.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !suaDuoc(bang.getSelectionModel().getSelectedItem()),
                bang.getSelectionModel().selectedItemProperty()));
        GiaoDienChung.khiNhapDupDong(bang, this::suaKhaiBao);
        khungSua.nhacTheo(bang, TamTruTamVangController::nhacChon);
        CotBang.chuThichDong(bang, d -> d.dot().hoTen() + ", từ "
                + Ngay.dinhDang(d.dot().tuNgay()) + " đến "
                + Ngay.dinhDang(d.dot().denNgay()) + chiTiet(d.dot()) + ".");
        moTaBang.textProperty().bind(Bindings.createStringBinding(
                () -> bang.getItems().size() + " đợt", bang.getItems()));
        bang.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            boolean doi = rong != cotLyDo.isVisible();
            cotLyDo.setVisible(rong);
            cotConLai.setVisible(rong);
            cotLoai.setVisible(rong);
            cotNoiDen.setVisible(moi.doubleValue() >= BANG_VUA);
            cotTuNgay.setVisible(moi.doubleValue() >= BANG_VUA);
            if (doi) {
                bang.refresh();
            }
        });
        nhapDo = FormNhapDo.theoDoi(Stream.concat(Stream.of(oHoForm),
                cacO.values().stream()).toArray(Control[]::new));
        taiLai();
    }

    /** Vì sao nút Sửa đang tắt. */
    static String nhacChon(DotCuTru d) {
        return d == null ? "Chọn một đợt trong bảng để tiếp tục."
                : d.dot().hoTen() + " đã chuyển đi, chỉ có thể xem.";
    }

    /** Phần của đợt có thể bị ẩn cột, vd ", CCCD 0012…, đến Huế". */
    static String chiTiet(TamTruTamVang dot) {
        return kem(", CCCD ", dot.soCccd())
                + kem(", số giấy ", dot.soGiay())
                + kem(", nơi đến: ", dot.diaChiTamVang())
                + kem(", lý do: ", dot.lyDo());
    }

    private static String kem(String nhan, String chu) {
        return chu == null || chu.isBlank() ? "" : nhan + chu.strip();
    }

    /** Chỉ sửa được đợt của người đang ở. */
    private static boolean suaDuoc(DotCuTru d) {
        return d != null && d.conO();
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
        cot(cotCanHo, DotCuTru::maCanHo);
        cot(cotHoTen, d -> d.dot().hoTen());
        cot(cotLoai, d -> nhanLoai(d.dot().loai()));
        cot(cotTuNgay, d -> Ngay.dinhDang(d.dot().tuNgay()));
        cot(cotDenNgay, d -> Ngay.dinhDang(d.dot().denNgay()));
        cot(cotConLai, d -> d.conLai(homNay()));
        cot(cotNoiDen, d -> noiDenHoacSoGiay(d.dot()));
        cot(cotLyDo, d -> d.dot().lyDo());
        cot(cotTrangThai, d -> d.nhanTrangThai(homNay()));
        NhanTrangThai.gan(cotTrangThai);
        NhanHinh.gan(cotLoai);
        CotBang.haiDong(cotHoTen, d -> cotLoai.isVisible() ? null
                : nhanLoai(d.dot().loai()));
        CotBang.haiDong(cotDenNgay, d -> cotConLai.isVisible() ? null
                : d.conLai(homNay()));
        CotBang.haiDong(cotNoiDen, d -> cotLyDo.isVisible() ? null
                : gonHoacNull(d.dot().lyDo()));
    }

    private static void cot(TableColumn<DotCuTru, String> cot,
            Function<DotCuTru, String> chu) {
        cot.setCellValueFactory(
                d -> new SimpleStringProperty(chu.apply(d.getValue())));
    }

    /** Nơi đến của đợt tạm vắng; không có thì số giấy. */
    static String noiDenHoacSoGiay(TamTruTamVang dot) {
        String noiDen = gonHoacNull(dot.diaChiTamVang());
        String soGiay = gonHoacNull(dot.soGiay());
        return noiDen != null || soGiay == null ? noiDen
                : "Số giấy " + soGiay;
    }

    private static LocalDate homNay() {
        return HomNay.ngay().get();
    }

    private static String nhanLoai(String loai) {
        if ("TAM_TRU".equals(loai)) {
            return "Tạm trú";
        }
        return "TAM_VANG".equals(loai) ? "Tạm vắng" : "";
    }

    private void cauHinhLoc() {
        OChonHo.ganBoLoc(oHoGiaDinh, HoGiaDinh::maCanHo,
                HoGiaDinh::tenChuHo, "Mọi hộ");
        OChonHo.gan(oHoForm, HoGiaDinh::maCanHo, HoGiaDinh::tenChuHo);
        oHoForm.valueProperty().addListener(
                (o, cu, moi) -> taiDanhSachNhanKhau(moi));
        daiSo.setDangChon(DieuHuong.moSan(LocDotCuTru.class)
                .orElse(LocDotCuTru.TAT_CA).ordinal());
        GiaoDienChung.gonKhiHep(daiSo);
        oHoGiaDinh.valueProperty().addListener((o, cu, moi) -> loc());
        oTim.textProperty().addListener((o, cu, moi) -> loc());
        daiSo.dangChonProperty().addListener((o, cu, moi) -> loc());
    }

    /** Hiện các đợt khớp dải số, ô chọn hộ và ô tìm. */
    private void loc() {
        LocDotCuTru muc = LocDotCuTru.values()[daiSo.getDangChon()];
        HoGiaDinh ho = oHoGiaDinh.getValue();
        String chu = oTim.getText();
        CotBang.napGiuCho(bang, tatCa.stream()
                .filter(d -> muc.khop(d, homNay()))
                .filter(d -> ho == null || d.hoId() == ho.id())
                .filter(d -> khopChu(d, chu)).toList(), d -> d.dot().id());
        bangTrong.setText(tatCa.isEmpty() ? CHUA_CO_DOT : KHONG_KHOP);
    }

    private static boolean khopChu(DotCuTru d, String chu) {
        return TimKiem.khop(d.maCanHo(), chu)
                || TimKiem.khop(d.dot().hoTen(), chu)
                || TimKiem.khop(d.dot().soCccd(), chu);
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
            HoGiaDinh dangNhap = oHoForm.getValue();
            NguoiTrongHo nguoi = oNhanKhau.getValue();
            oHoForm.getItems().setAll(dsHo);
            chonHoForm(dangNhap == null ? 0 : dangNhap.id());
            chonNguoi(nguoi == null ? 0 : nguoi.id());
            napDot();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            tatCa = List.of();
            daiSo.chuaCoSo();
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi.getMessage());
        }
    }

    /** Đọc lại mọi đợt, đếm lại dải số (đếm cả tòa nhà). */
    private void napDot() {
        tatCa = ttvService.layTatCa(homNay());
        daiSo.datSo(Arrays.stream(LocDotCuTru.values())
                .mapToInt(muc -> (int) tatCa.stream()
                        .filter(d -> muc.khop(d, homNay())).count())
                .toArray());
        CotBang.daTai(bang);
        loc();
    }

    /** Sau khi lưu: đọc lại và chọn đợt vừa lưu, bộ lọc che thì bỏ lọc. */
    private void napVaChon(int dotId) {
        napDot();
        if (bang.getItems().stream().noneMatch(d -> d.dot().id() == dotId)) {
            oTim.clear();
            oHoGiaDinh.setValue(null);
            daiSo.setDangChon(LocDotCuTru.TAT_CA.ordinal());
        }
        CotBang.chonDong(bang, d -> d.dot().id() == dotId);
    }

    private void chonHoForm(int hoId) {
        oHoForm.setValue(oHoForm.getItems().stream()
                .filter(h -> h.id() == hoId).findFirst().orElse(null));
    }

    private void chonNguoi(int nhanKhauId) {
        oNhanKhau.setValue(oNhanKhau.getItems().stream()
                .filter(nk -> nk.id() == nhanKhauId)
                .findFirst().orElse(null));
    }

    private void taiDanhSachNhanKhau(HoGiaDinh ho) {
        oNhanKhau.setValue(null);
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

    /** Đưa đợt đang chọn lên form để sửa (US-031). */
    @FXML
    private void suaKhaiBao() {
        DotCuTru d = bang.getSelectionModel().getSelectedItem();
        if (!suaDuoc(d)) {
            return;
        }
        anThongBao();
        xoaTrangForm();
        cheDoSua(d);
        TamTruTamVang dot = d.dot();
        chonHoForm(d.hoId());
        chonNguoi(dot.nhanKhauId());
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
     * Đổi form giữa thêm và sửa đợt; khi sửa thì khóa ô hộ, ô người.
     *
     * @param dot đợt cần sửa, {@code null} để về chế độ thêm
     */
    private void cheDoSua(DotCuTru dot) {
        dotDangSua = dot;
        boolean sua = dot != null;
        tieuDeForm.setText(sua ? "Sửa đợt khai báo của "
                + dot.dot().hoTen() : TIEU_DE_THEM);
        moTaForm.setText(sua ? MO_TA_SUA : MO_TA_THEM);
        nutLuu.setText(sua ? "Lưu thay đổi" : "Lưu khai báo");
        oHoForm.setDisable(sua);
        oNhanKhau.setDisable(sua);
    }

    /** Mở form trống để thêm khai báo. */
    @FXML
    private void moFormThem() {
        anThongBao();
        // Đang lọc theo hộ nào thì khai báo cho hộ đó.
        HoGiaDinh ho = oHoGiaDinh.getValue();
        chonHoForm(ho == null ? 0 : ho.id());
        nhapDo.datMoc();
        form.mo(ho == null ? oHoForm : oNhanKhau);
    }

    @FXML
    private void themKhaiBao() {
        anThongBao();
        cacO.values().forEach(LoiDuoiO::an);
        LoiDuoiO.an(oHoForm);
        if (!Ngay.hopLe(oTuNgay, oDenNgay)) {
            return;
        }
        if (oHoForm.getValue() == null) {
            LoiDuoiO.hien(oHoForm, "Vui lòng chọn hộ gia đình.");
            oHoForm.requestFocus();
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

            if (!HopThoai.hoiLai(ttvService.kiemTra(dotDangSua == null ? null
                    : dotDangSua.dot(), yc))) {
                return;
            }
            if (dotDangSua != null) {
                int dotId = dotDangSua.dot().id();
                if (!ttvService.suaKhaiBao(dotId, yc)) {
                    hienLoi("Chưa có thay đổi nào để lưu.");
                    return;
                }
                xoaTrangForm();
                napVaChon(dotId);
                hienThanhCong("Đã lưu thay đổi của đợt khai báo.");
                return;
            }
            int dotMoi = ttvService.themKhaiBao(yc);
            xoaTrangForm();
            napVaChon(dotMoi);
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
        oHoForm.setValue(null);
        LoiDuoiO.an(oHoForm);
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