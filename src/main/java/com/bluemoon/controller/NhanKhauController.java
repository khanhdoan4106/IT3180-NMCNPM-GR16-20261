package com.bluemoon.controller;

import com.bluemoon.dao.BienDongNhanKhauDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.NhanKhauDao;
import com.bluemoon.dao.NhanKhauDaoJdbc;
import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.CuDan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.LocCuDan;
import com.bluemoon.model.LyLichBoSung;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.QuanHe;
import com.bluemoon.model.YeuCauDoiChuHo;
import com.bluemoon.model.YeuCauThemNhanKhau;
import com.bluemoon.service.BienDongNhanKhauService;
import com.bluemoon.service.HoGiaDinhService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.NhanKhauService;
import com.bluemoon.service.NhanKhauService.O;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DaiSoLoc;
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
import com.bluemoon.util.NutGiaiThich;
import com.bluemoon.util.OChonHo;
import com.bluemoon.util.TimKiem;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.beans.InvalidationListener;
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
    private static final String MO_TA_SUA =
            "Đợt tạm trú, tạm vắng sửa ở màn “Tạm trú, tạm vắng”.";

    /** Bề rộng bảng đủ cho từng cột phụ; cột ẩn có ở "Xem chi tiết". */
    private static final double DU_GIOI_TINH = 830;
    private static final double DU_LOAI_CU_TRU = 930;
    private static final double DU_NOI_THUONG_TRU = 1080;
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

    @FXML private TextField oTim;
    @FXML private DaiSoLoc daiSo;
    /** Phần chênh giữa loại Tạm trú và đợt còn hạn, bấm để lọc. */
    private final NutGiaiThich nutThieuDot = new NutGiaiThich();
    /** Nhiều nhất chừng này người được nêu tên trong dấu (!). */
    private static final int SO_NGUOI_NEU_TEN = 5;
    private boolean chiThieuDot;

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
    @FXML private Button nutMoForm;
    @FXML private Button nutDoiChuHo;
    @FXML private Button nutLichSu;
    @FXML private KhungNut khungDoiChuHo;
    @FXML private KhungNut khungLichSu;
    @FXML private KhungNut khungXem;
    @FXML private KhungNut khungSua;
    @FXML private KhungNut khungChuyenDi;
    @FXML private KhungNut khungMoForm;

    private FormThuGon form;

    /** Ô nhập theo tên ô ở Service, đúng thứ tự trên màn. */
    private final Map<O, Control> cacO = new LinkedHashMap<>();

    /** Người đang sửa trên form; {@code null} khi form dùng để thêm. */
    private CuDan nkDangSua;

    /** Hộ sẽ nhận người đang thêm trên form. */
    private HoGiaDinh hoThem;

    /** Mọi người vừa đọc; bảng chỉ hiện phần khớp bộ lọc. */
    private List<CuDan> tatCa = List.of();

    @FXML
    private Label moTaBang;
    @FXML private TableView<CuDan> bang;
    @FXML private Label bangTrong;
    @FXML private TableColumn<CuDan, String> cotCanHo;
    @FXML private TableColumn<CuDan, String> cotHoTen;
    @FXML private TableColumn<CuDan, String> cotNgaySinh;
    @FXML private TableColumn<CuDan, String> cotGioiTinh;
    @FXML private TableColumn<CuDan, String> cotQuanHe;
    @FXML private TableColumn<CuDan, String> cotCccd;
    @FXML private TableColumn<CuDan, String> cotLoaiCuTru;
    @FXML private TableColumn<CuDan, String> cotNoiThuongTru;
    @FXML private TableColumn<CuDan, String> cotTrangThai;
    @FXML private CheckBox oHienDaChuyenDi;

    /** Khởi tạo controller. */
    public NhanKhauController() {
        this(new HoGiaDinhService(new HoGiaDinhDaoJdbc()),
                new NhanKhauService(new NhanKhauDaoJdbc()),
                new BienDongNhanKhauService(new BienDongNhanKhauDaoJdbc()));
    }

    /** Cho phép thay Service khi kiểm thử. */
    NhanKhauController(HoGiaDinhService hoService, NhanKhauService nkService,
            BienDongNhanKhauService bienDongService) {
        this.hoService = hoService;
        this.nkService = nkService;
        this.bienDongService = bienDongService;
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
        cauHinhLoc();
        cauHinhNutTheoHo();
        BooleanBinding khongThaoTacDuoc = Bindings.createBooleanBinding(
                () -> !suaDuoc(bang.getSelectionModel().getSelectedItem()),
                bang.getSelectionModel().selectedItemProperty());
        nutXem.disableProperty().bind(bang.getSelectionModel()
                .selectedItemProperty().isNull());
        nutSua.disableProperty().bind(khongThaoTacDuoc);
        nutChuyenDi.disableProperty().bind(khongThaoTacDuoc);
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
            double rong = moi.doubleValue();
            cotGioiTinh.setVisible(rong >= DU_GIOI_TINH);
            cotQuanHe.setVisible(rong >= DU_NOI_THUONG_TRU);
            cotLoaiCuTru.setVisible(rong >= DU_LOAI_CU_TRU);
            cotNoiThuongTru.setVisible(rong >= DU_NOI_THUONG_TRU);
        });
        // Ô chọn hộ dùng để lọc danh sách, không phải dữ liệu nhập.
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

    /** Mở form trống để thêm thành viên vào hộ đang làm việc. */
    @FXML
    private void moFormThem() {
        HoGiaDinh ho = hoDangLam();
        if (ho == null) {
            return;
        }
        anThongBao();
        datHoThem(ho);
        form.mo(oHoTen);
    }

    private void datHoThem(HoGiaDinh ho) {
        hoThem = ho;
        moTaForm.setText("Thêm vào hộ " + ho.maCanHo() + " – "
                + ho.tenChuHo() + ".");
    }

    /**
     * Hộ mà các nút theo hộ sẽ làm việc: hộ đang lọc, không lọc thì hộ của
     * người đang chọn.
     *
     * @return hộ đang ở, {@code null} khi chưa biết hộ nào
     */
    private HoGiaDinh hoDangLam() {
        HoGiaDinh dangLoc = oHoGiaDinh.getValue();
        CuDan nguoi = bang.getSelectionModel().getSelectedItem();
        return dangLoc != null || nguoi == null ? dangLoc
                : timHo(nguoi.nk().hoId());
    }

    /** Chưa biết hộ nào thì tắt các nút theo hộ, rê vào nút thấy cách chọn. */
    private void cauHinhNutTheoHo() {
        BooleanBinding chuaCoHo = Bindings.createBooleanBinding(
                () -> hoDangLam() == null, oHoGiaDinh.valueProperty(),
                bang.getSelectionModel().selectedItemProperty());
        nutMoForm.disableProperty().bind(chuaCoHo);
        nutDoiChuHo.disableProperty().bind(chuaCoHo);
        nutLichSu.disableProperty().bind(Bindings.createBooleanBinding(
                () -> oHoGiaDinh.getValue() == null && bang
                        .getSelectionModel().getSelectedItem() == null,
                oHoGiaDinh.valueProperty(),
                bang.getSelectionModel().selectedItemProperty()));
        InvalidationListener nhac = o -> {
            CuDan c = bang.getSelectionModel().getSelectedItem();
            String theoHo = nhacTheoHo(c);
            khungMoForm.setNhac(theoHo);
            khungDoiChuHo.setNhac(theoHo);
            khungLichSu.setNhac(theoHo);
            String theoNguoi = nhacTheoNguoi(c);
            khungXem.setNhac(theoNguoi);
            khungSua.setNhac(theoNguoi);
            khungChuyenDi.setNhac(theoNguoi);
        };
        bang.getSelectionModel().selectedItemProperty().addListener(nhac);
        nhac.invalidated(null);
    }

    /**
     * Lời nhắc khi nút theo hộ đang tắt.
     *
     * @param c người đang chọn, có thể {@code null}
     * @return cần làm gì để dùng được nút
     */
    static String nhacTheoHo(CuDan c) {
        return c == null ? "Lọc theo một hộ hoặc chọn một người trước."
                : "Hộ của người này không còn ở căn hộ " + c.maCanHo() + ".";
    }

    /**
     * Lời nhắc khi nút theo người đang tắt.
     *
     * @param c người đang chọn, có thể {@code null}
     * @return cần làm gì để dùng được nút
     */
    static String nhacTheoNguoi(CuDan c) {
        return c == null ? "Chọn một người trong bảng để tiếp tục."
                : c.nk().hoTen() + " đã chuyển đi, chỉ có thể xem.";
    }

    /** Chỉ sửa được người đang ở (giả định 53). */
    private static boolean suaDuoc(CuDan c) {
        return c != null && c.dangO();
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
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().trangThai()));
        NhanTrangThai.gan(cotTrangThai);
        cotHoTen.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().nk().hoTen()));
        cotNgaySinh.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().nk().ngaySinh().format(NGAY)));
        cotGioiTinh.setCellValueFactory(
                d -> new SimpleStringProperty(
                        "NAM".equals(d.getValue().nk().gioiTinh())
                                ? NAM : NU));
        cotQuanHe.setCellValueFactory(
                d -> new SimpleStringProperty(
                        QuanHe.tuMa(d.getValue().nk().quanHe()).getNhan()));
        // Bảng hẹp: quan hệ ghi dưới họ tên thay cho một cột riêng.
        CotBang.haiDong(cotHoTen, c -> cotQuanHe.isVisible() ? null
                : QuanHe.tuMa(c.nk().quanHe()).getNhan());
        // Đổi số cột thì dòng phụ hiện hoặc ẩn theo ở mọi dòng.
        cotQuanHe.visibleProperty().addListener(o -> bang.refresh());
        cotCccd.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().nk().soCccd() != null
                                ? d.getValue().nk().soCccd() : ""));
        cotLoaiCuTru.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().nk().loaiCuTru().getNhan()));
        NhanHinh.gan(cotLoaiCuTru);
        cotNoiThuongTru.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().nk().noiThuongTru() != null
                                ? d.getValue().nk().noiThuongTru() : ""));
    }

    private HoGiaDinh timHo(int hoId) {
        return oHoGiaDinh.getItems().stream()
                .filter(h -> h.id() == hoId).findFirst().orElse(null);
    }

    private void cauHinhLoc() {
        OChonHo.ganBoLoc(oHoGiaDinh, HoGiaDinh::maCanHo,
                HoGiaDinh::tenChuHo, "Mọi hộ");
        GiaoDienChung.gonKhiHep(daiSo);
        oHoGiaDinh.valueProperty().addListener((ob, cu, moi) -> {
            // Đổi hộ thì bỏ dở việc sửa người của hộ cũ.
            if (nkDangSua != null
                    && (moi == null || moi.id() != nkDangSua.nk().hoId())) {
                xoaTrangForm();
            } else if (hoThem != null && moi != null) {
                datHoThem(moi);
            }
            loc();
        });
        oTim.textProperty().addListener((o, cu, moi) -> loc());
        nutThieuDot.setLuuY(true);
        nutThieuDot.setVisible(false);
        nutThieuDot.managedProperty().bind(nutThieuDot.visibleProperty());
        nutThieuDot.setKhiBam(this::doiLocThieuDot);
        daiSo.themCanhSo(LocCuDan.TAM_TRU.ordinal(), nutThieuDot);
        daiSo.dangChonProperty().addListener((o, cu, moi) -> {
            chiThieuDot = false;
            loc();
        });
    }

    /** Hiện người khớp dải số, ô chọn hộ và ô tìm. */
    @FXML
    private void loc() {
        LocCuDan muc = LocCuDan.values()[daiSo.getDangChon()];
        // Người đã chuyển đi chỉ xem kèm ở mục đầu, không thuộc mục nào.
        boolean caDaDi = muc == LocCuDan.DANG_O
                && oHienDaChuyenDi.isSelected();
        oHienDaChuyenDi.setDisable(muc != LocCuDan.DANG_O);
        HoGiaDinh ho = oHoGiaDinh.getValue();
        List<CuDan> khop = tatCa.stream()
                .filter(c -> ho == null || c.nk().hoId() == ho.id())
                .filter(c -> khopChu(c, oTim.getText())).toList();
        CotBang.napGiuCho(bang, khop.stream()
                .filter(c -> chiThieuDot ? c.thieuDotTamTru()
                        : muc.khop(c) || caDaDi && !c.dangO())
                .toList(), c -> c.nk().id());
        bangTrong.setText(tatCa.isEmpty()
                ? "Chưa có nhân khẩu nào. Thêm hộ ở màn “Hộ gia đình” trước."
                : muc == LocCuDan.DANG_O && !caDaDi && !khop.isEmpty()
                ? "Chỉ tìm thấy người đã chuyển đi. Chọn “Hiện cả người đã "
                + "chuyển đi” để xem."
                : "Không tìm thấy người phù hợp. Xóa chữ trong ô tìm kiếm hoặc "
                + "bỏ bớt điều kiện lọc.");
        List<CuDan> thieu = tatCa.stream()
                .filter(CuDan::thieuDotTamTru).toList();
        nutThieuDot.setVisible(!thieu.isEmpty());
        nutThieuDot.setSo(thieu.size());
        nutThieuDot.setTieuDe(thieu.size() + " người tạm trú không có đợt còn "
                + "hiệu lực");
        nutThieuDot.setNoiDung(cauThieuDot(thieu));
        nutThieuDot.setCauBam(chiThieuDot
                ? "Bấm để xem lại mọi người tạm trú."
                : "Bấm để chỉ xem những người này.");
    }

    /**
     * Chi tiết của dấu (!) ở ô Tạm trú.
     *
     * @param thieu những người không có đợt tạm trú còn hạn
     * @return mỗi người một dòng
     */
    static String cauThieuDot(List<CuDan> thieu) {
        List<String> cacDong = new ArrayList<>();
        thieu.stream().limit(SO_NGUOI_NEU_TEN).forEach(c -> cacDong.add(
                c.nk().hoTen() + ", " + c.maCanHo() + ": "
                        + lyDoThieuDot(c)));
        if (thieu.size() > SO_NGUOI_NEU_TEN) {
            cacDong.add("và " + (thieu.size() - SO_NGUOI_NEU_TEN)
                    + " người khác");
        }
        return String.join("\n", cacDong);
    }

    private static String lyDoThieuDot(CuDan c) {
        return c.tamTruTu() != null
                ? "đợt mới từ " + Ngay.dinhDang(c.tamTruTu())
                : c.hetHanTamTru() != null
                ? "đã hết hạn " + Ngay.dinhDang(c.hetHanTamTru())
                : "chưa khai báo";
    }

    /** Bấm phần chênh thì chỉ xem những người đó, bấm lại thì bỏ. */
    private void doiLocThieuDot() {
        boolean moi = !chiThieuDot;
        daiSo.setDangChon(LocCuDan.TAM_TRU.ordinal());
        chiThieuDot = moi;
        loc();
    }

    private static boolean khopChu(CuDan c, String chu) {
        return TimKiem.khop(c.nk().hoTen(), chu)
                || TimKiem.khop(c.nk().soCccd(), chu)
                || TimKiem.khop(c.maCanHo(), chu);
    }

    @FXML
    private void taiLai() {
        anThongBao();
        try {
            nap();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            tatCa = List.of();
            daiSo.chuaCoSo();
            nutThieuDot.setVisible(false);
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi.getMessage());
        }
    }

    /** Đọc lại hộ và người, giữ hộ đang lọc; đếm dải số cả tòa nhà. */
    private void nap() {
        List<HoGiaDinh> dsHo = hoService.layDanhSachDangO();
        List<CuDan> dsNguoi = nkService.layTatCa(HomNay.ngay().get());
        HoGiaDinh dangLoc = oHoGiaDinh.getValue();
        tatCa = dsNguoi;
        daiSo.datSo(Arrays.stream(LocCuDan.values()).mapToInt(muc -> (int)
                tatCa.stream().filter(muc::khop).count()).toArray());
        CotBang.daTai(bang);
        oHoGiaDinh.getItems().setAll(dsHo);
        oHoGiaDinh.setValue(dangLoc == null ? null : timHo(dangLoc.id()));
        loc();
    }

    /** Sau khi lưu: đọc lại và chọn người vừa lưu, bộ lọc che thì bỏ lọc. */
    private void napVaChon(int nhanKhauId) {
        nap();
        if (bang.getItems().stream().noneMatch(
                c -> c.nk().id() == nhanKhauId)) {
            oTim.clear();
            oHoGiaDinh.setValue(null);
            chiThieuDot = false;
            daiSo.setDangChon(LocCuDan.DANG_O.ordinal());
        }
        CotBang.chonDong(bang, c -> c.nk().id() == nhanKhauId);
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
        CuDan nk = bang.getSelectionModel().getSelectedItem();
        if (!suaDuoc(nk)) {
            return;
        }
        anThongBao();
        try {
            YeuCauThemNhanKhau tt = nkService.layThongTin(nk.nk().id());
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
        CuDan nk = bang.getSelectionModel().getSelectedItem();
        if (nk == null) {
            return;
        }
        anThongBao();
        try {
            hienChiTiet(nk, nkService.layThongTin(nk.nk().id()));
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void hienChiTiet(CuDan nk, YeuCauThemNhanKhau tt) {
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
        VBox noiDung = new VBox(HopThoai.phanDau(nk.nk().hoTen(),
                "Căn hộ " + nk.maCanHo() + (nk.dangO()
                        ? ". Đang ở, chỉ xem."
                        : ". Đã chuyển đi, chỉ xem.")), luoi);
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
     * @param c người cần sửa, {@code null} để về chế độ thêm
     */
    private void cheDoSua(CuDan c) {
        nkDangSua = c;
        hoThem = null;
        NhanKhau nk = c == null ? null : c.nk();
        boolean sua = nk != null;
        tieuDeForm.setText(sua ? "Sửa thông tin " + nk.hoTen()
                : TIEU_DE_THEM);
        moTaForm.setText(sua ? MO_TA_SUA : "");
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
        NhanKhau nk = nkDangSua.nk();
        try {
            if (!nkService.suaNhanKhau(nk.id(), docForm(nk.hoId()))) {
                hienLoi("Chưa có thay đổi nào để lưu.");
                return;
            }
            String ten = oHoTen.getText().strip();
            xoaTrangForm();
            napVaChon(nk.id());
            hienThanhCong("Đã lưu thay đổi của " + ten + ".");
        } catch (LoiNhapLieu loi) {
            hienLoiTheoO(loi);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void themNhanKhau() {
        HoGiaDinh ho = hoThem;
        try {
            var yc = docForm(ho == null ? 0 : ho.id());
            int id = nkService.themNhanKhau(yc);
            xoaTrangForm();
            napVaChon(id);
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
        HoGiaDinh ho = hoDangLam();
        if (ho == null) {
            return;
        }
        List<NhanKhau> trongHo = dangOTrongHo(ho.id());
        NhanKhau chuHoCu = trongHo.stream()
                .filter(nk -> "CHU_HO".equals(nk.quanHe()))
                .findFirst().orElse(null);
        List<NhanKhau> ungVien = trongHo.stream()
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

    /** Người đang ở của một hộ, không phụ thuộc bộ lọc đang đặt. */
    private List<NhanKhau> dangOTrongHo(int hoId) {
        return tatCa.stream().filter(CuDan::dangO).map(CuDan::nk)
                .filter(nk -> nk.hoId() == hoId).toList();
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
                    && !HopThoai.hoiLai("Chủ hộ mới chưa đủ 18 tuổi?",
                            moi.hoTen() + " sinh ngày "
                                    + Ngay.dinhDang(moi.ngaySinh()) + ", chưa "
                                    + "đủ 18 tuổi. Vui lòng kiểm tra lại trước "
                                    + "khi lưu.", "Vẫn lưu", "Chọn lại")) {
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
                        + ". Vui lòng kiểm tra và sửa lại.");
    }

    /**
     * Đánh dấu thành viên đang chọn chuyển đi, sau khi hỏi xác nhận. Chủ hộ
     * phải đổi chủ hộ trước (Service từ chối và hướng dẫn).
     */
    @FXML
    private void chuyenDiNhanKhau() {
        anThongBao();
        CuDan c = bang.getSelectionModel().getSelectedItem();
        if (!suaDuoc(c)) {
            return;
        }
        NhanKhau nk = c.nk();
        if ("CHU_HO".equals(nk.quanHe())) {
            // Không làm được thì nói ngay, không hỏi xác nhận trước.
            boolean conNguoiKhac = dangOTrongHo(nk.hoId()).size() > 1;
            hienLoi(conNguoiKhac ? NhanKhauDao.LOI_CHU_HO_CON_THANH_VIEN
                    : NhanKhauDao.LOI_CHU_HO_MOT_MINH);
            return;
        }
        if (!HopThoai.xacNhan("Đánh dấu " + nk.hoTen() + " chuyển đi?",
                nk.hoTen() + " sẽ rời hộ " + c.maCanHo() + " và chuyển sang "
                        + "trạng thái “Đã chuyển đi”. Không thể hoàn tác thao "
                        + "tác này.",
                "Đánh dấu chuyển đi")) {
            return;
        }
        try {
            nkService.chuyenDi(nk.id());
            if (nkDangSua != null && nkDangSua.nk().id() == nk.id()) {
                xoaTrangForm();
            }
            nap();
            hienThanhCong("Đã đánh dấu " + nk.hoTen() + " chuyển đi.");
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    @FXML
    private void moLichSuBienDong() {
        anThongBao();
        HoGiaDinh dangLoc = oHoGiaDinh.getValue();
        CuDan c = bang.getSelectionModel().getSelectedItem();
        if (dangLoc == null && c == null) {
            return;
        }
        // Người đã chuyển đi cùng cả hộ thì hộ không còn trong ô chọn.
        int hoId = dangLoc != null ? dangLoc.id() : c.nk().hoId();
        String maCanHo = dangLoc != null ? dangLoc.maCanHo() : c.maCanHo();
        try {
            hienHopThoaiLichSu(maCanHo, bienDongService.layTheoHo(hoId));
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void hienHopThoaiLichSu(String maCanHo,
            List<BienDongNhanKhau> ds) {
        Dialog<Void> hopThoai = new Dialog<>();
        hopThoai.setTitle("Lịch sử biến động – Hộ " + maCanHo);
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
                "Hộ " + maCanHo + ". Biến động mới nhất ở trên cùng."),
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