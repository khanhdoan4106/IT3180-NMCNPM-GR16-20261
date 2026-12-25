package com.bluemoon.controller;

import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauTaoKhoanTuNguyen;
import com.bluemoon.service.KhoanPhiService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.FormThuGon;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanHinh;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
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

/**
 * Điều khiển màn hình Danh mục khoản thu, tính phí tự động và tạo khoản thu
 * tự nguyện (US-005, US-006, {@code danh-muc-khoan-thu.fxml}).
 */
public class DanhMucKhoanThuController {

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");
    private static final String KIEU_O_SAI = "o-sai";
    private static final String TIEU_DE_TAO = "Tạo khoản thu tự nguyện";
    private static final String MO_TA_TAO = "Đang tạo khoản tự nguyện mới.";
    private static final String MO_TA_SUA =
            "Phiếu đã lập giữ nguyên số tiền.";

    /** Danh sách cạnh chi tiết: chỉ giữ tên, mức thu, trạng thái. */
    private static final double BANG_HEP = 700;

    /** Cửa sổ nhỏ nhất: "Đã ngừng thu" ghi dưới tên khoản. */
    private static final double BANG_NHO = 500;

    /** Dưới mức này bớt cột loại. */
    private static final double DU_COT_LOAI = 800;

    /** Dưới mức này bớt cách tính, ghi chú (có ở phần chi tiết). */
    private static final double BANG_VUA = 1100;

    private final KhoanPhiService khoanPhiService;

    /**
     * Các khoản bắt buộc, nạp riêng với bảng để ô chọn và phần tính thử
     * không phụ thuộc ô tìm kiếm.
     */
    private List<KhoanPhi> khoanBatBuoc = new ArrayList<>();

    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;

    @FXML
    private ScrollPane khungChiTiet;
    @FXML
    private Label tenChiTiet;
    @FXML
    private Label moTaChiTiet;
    @FXML
    private Label nhanMucThu;
    @FXML
    private VBox khoiDonGia;
    @FXML
    private VBox khoiTinhThu;
    @FXML
    private Label lblDonGiaHienTai;
    @FXML
    private TextField oDonGiaMoi;
    @FXML
    private Label loiDonGiaMoi;

    @FXML
    private TextField oDienTichTinhThu;
    @FXML
    private Label loiDienTich;
    @FXML
    private Label lblKetQuaPhiDichVu;
    @FXML
    private Label lblKetQuaPhiQuanLy;
    @FXML
    private Label lblTongCongPhi;

    @FXML
    private TextField oTenKhoanThu;
    @FXML
    private ComboBox<CachTinhPhi> oCachTinh;
    @FXML
    private TextField oDonGia;
    @FXML
    private Label lblNhanDonGia;
    @FXML
    private Label lblNhanDonGiaMoi;
    @FXML
    private TextField oGhiChu;
    @FXML
    private DatePicker oTuNgay;
    @FXML
    private DatePicker oDenNgay;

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
    private Button nutLuu;
    @FXML
    private Button nutSua;
    @FXML private KhungNut khungSua;
    @FXML
    private Button nutDongMo;
    @FXML private KhungNut khungDongMo;

    private FormThuGon form;

    /** Ô nhập theo tên ô của Service, đúng thứ tự trên form. */
    private final Map<KhoanPhiService.O, Control> cacO =
            new LinkedHashMap<>();

    /** Khoản đang sửa trên form; {@code null} khi form dùng để tạo mới. */
    private KhoanPhi dangSua;

    @FXML
    private TextField oTimKiem;
    @FXML
    private Label nhanSoDong;
    @FXML
    private Label bangTrong;
    @FXML
    private TableView<KhoanPhi> bangKhoanThu;
    @FXML
    private TableColumn<KhoanPhi, String> cotTen;
    @FXML
    private TableColumn<KhoanPhi, String> cotLoai;
    @FXML
    private TableColumn<KhoanPhi, String> cotCachTinh;
    @FXML
    private TableColumn<KhoanPhi, String> cotDonGia;
    @FXML
    private TableColumn<KhoanPhi, String> cotTuNgay;
    @FXML
    private TableColumn<KhoanPhi, String> cotDenNgay;
    @FXML
    private TableColumn<KhoanPhi, String> cotTrangThai;
    @FXML
    private TableColumn<KhoanPhi, String> cotGhiChu;

    /**
     * Khởi tạo controller với service mặc định.
     */
    public DanhMucKhoanThuController() {
        this(new KhoanPhiService(new KhoanPhiDaoJdbc()));
    }

    /**
     * Khởi tạo controller với service được chỉ định (dùng trong kiểm thử).
     *
     * @param khoanPhiService dịch vụ nghiệp vụ khoản phí
     */
    public DanhMucKhoanThuController(KhoanPhiService khoanPhiService) {
        this.khoanPhiService = khoanPhiService;
    }

    /** Dữ liệu chưa lưu trên form, để nhắc khi rời màn hình. */
    private FormNhapDo nhapDo;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
        loiDonGiaMoi.managedProperty().bind(loiDonGiaMoi.visibleProperty());
        loiDienTich.managedProperty().bind(loiDienTich.visibleProperty());
        oTimKiem.textProperty().addListener((o, cu, moi) -> napBang());
        oDienTichTinhThu.textProperty().addListener(
                (o, cu, moi) -> tinhThuKhiGo());
        form = new FormThuGon(khungForm, ketForm, ketDanhSach,
                cuonTrang);

        // Khoản tự nguyện chỉ áp dụng cố định theo hộ hoặc tùy tâm đóng góp
        oCachTinh.setItems(FXCollections.observableArrayList(
                CachTinhPhi.KHONG_CO_DINH, CachTinhPhi.CO_DINH_THEO_HO));
        oCachTinh.setValue(CachTinhPhi.KHONG_CO_DINH);
        oDonGia.setDisable(true);

        oCachTinh.valueProperty().addListener((obs, cu, moi) -> {
            boolean khongCoDinh = (moi == CachTinhPhi.KHONG_CO_DINH);
            oDonGia.setDisable(khongCoDinh);
            lblNhanDonGia.setText("Số tiền cố định (đ)"
                    + (khongCoDinh ? "" : " *"));
            if (khongCoDinh) {
                oDonGia.clear();
                LoiDuoiO.an(oDonGia);
            }
        });

        cacO.put(KhoanPhiService.O.TEN, oTenKhoanThu);
        cacO.put(KhoanPhiService.O.CACH_TINH, oCachTinh);
        cacO.put(KhoanPhiService.O.DON_GIA, oDonGia);
        cacO.put(KhoanPhiService.O.GHI_CHU, oGhiChu);
        cacO.put(KhoanPhiService.O.TU_NGAY, oTuNgay);
        cacO.put(KhoanPhiService.O.DEN_NGAY, oDenNgay);
        Ngay.ganDinhDang(oTuNgay);
        Ngay.ganDinhDang(oDenNgay);
        Ngay.dat(oTuNgay, LocalDate.now());

        for (Node n : List.of(khungChiTiet, khoiDonGia, khoiTinhThu)) {
            n.managedProperty().bind(n.visibleProperty());
        }
        hienChiTiet(null);
        bangKhoanThu.getSelectionModel().selectedItemProperty()
                .addListener((obs, cu, moi) -> {
                    // Đơn giá gõ dở là của khoản cũ, không để sang khoản mới.
                    if (cu != null && moi != null && cu.id() != moi.id()) {
                        oDonGiaMoi.clear();
                        anLoiO(oDonGiaMoi, loiDonGiaMoi);
                    }
                    hienChiTiet(moi);
                    if (moi != null && bangKhoanThu.isFocused()) {
                        Platform.runLater(() -> GiaoDienChung.cuonToi(
                                cuonTrang, khungChiTiet));
                    }
                });
        bangKhoanThu.widthProperty().addListener((o, cu, moi) -> {
            boolean vua = moi.doubleValue() >= BANG_VUA;
            boolean hep = moi.doubleValue() < BANG_HEP;
            cotCachTinh.setVisible(vua);
            cotGhiChu.setVisible(vua);
            cotLoai.setVisible(moi.doubleValue() >= DU_COT_LOAI);
            cotTuNgay.setVisible(!hep);
            cotDenNgay.setVisible(!hep);
            boolean nho = moi.doubleValue() < BANG_NHO;
            if (nho == cotTrangThai.isVisible()) {
                cotTrangThai.setVisible(!nho);
                bangKhoanThu.refresh();
            }
        });
        CotBang.hienDuNoiDung(cotTen, kp -> cotTrangThai.isVisible()
                || kp.trangThai() != TrangThaiKhoanPhi.DA_DONG ? null
                : kp.trangThai().getTen(), kp -> CotBang.NHAN_XAM);

        cauHinhBang();
        bangKhoanThu.getSelectionModel().selectedItemProperty()
                .addListener((obs, cu, moi) -> capNhatNut(moi));
        capNhatNut(null);
        GiaoDienChung.khiNhapDupDong(bangKhoanThu, this::suaKhoan);
        khungSua.nhacTheo(bangKhoanThu,
                DanhMucKhoanThuController::goiYThaoTac);
        khungDongMo.nhacTheo(bangKhoanThu,
                DanhMucKhoanThuController::goiYThaoTac);
        NhanHinh.gan(cotLoai);
        nhapDo = FormNhapDo.theoDoi(oTenKhoanThu, oCachTinh, oDonGia,
                oTuNgay, oDenNgay, oGhiChu);
        FormNhapDo.theoDoi(oDonGiaMoi);
        taiLai();
    }

    /** Khoản đổi được đơn giá: bắt buộc, không phải thu hộ. */
    private static boolean laBatBuoc(KhoanPhi kp) {
        return kp != null && kp.loai() == LoaiKhoanPhi.BAT_BUOC
                && kp.cachTinh() != CachTinhPhi.THU_HO;
    }

    /** Phần chi tiết: mức thu, thời gian, và việc làm được với khoản. */
    private void hienChiTiet(KhoanPhi kp) {
        khungChiTiet.setVisible(kp != null);
        khoiDonGia.setVisible(laBatBuoc(kp));
        khoiTinhThu.setVisible(laBatBuoc(kp)
                && kp.cachTinh() == CachTinhPhi.THEO_DIEN_TICH);
        if (kp == null) {
            return;
        }
        tenChiTiet.setText(kp.ten());
        moTaChiTiet.setText(moTa(kp));
        nhanMucThu.setText(laBatBuoc(kp) ? "Đơn giá hiện tại" : "Mức thu");
        lblDonGiaHienTai.setText(dinhDangDonGia(kp));
        if (laBatBuoc(kp)) {
            oDonGiaMoi.setPromptText(goiYDonGia(kp.cachTinh()));
            lblNhanDonGiaMoi.setText("Đơn giá mới ("
                    + donViDonGia(kp.cachTinh()) + ") *");
        }
    }

    /**
     * Loại, cách tính, thời gian và ghi chú của một khoản.
     *
     * @param kp khoản đang chọn
     * @return câu ở đầu phần chi tiết
     */
    static String moTa(KhoanPhi kp) {
        String thoiGian = kp.tuNgay() == null ? ""
                : ". Từ " + Ngay.dinhDang(kp.tuNgay()) + (kp.denNgay() == null
                        ? "" : " đến " + Ngay.dinhDang(kp.denNgay()));
        return kp.loai().getTen() + ", " + kp.cachTinh().getTen()
                .toLowerCase(VI_VN) + thoiGian + ". "
                + kp.trangThai().getTen() + "."
                + (kp.ghiChu() == null || kp.ghiChu().isBlank() ? ""
                        : " Ghi chú: " + kp.ghiChu().strip());
    }

    /** Vì sao nút Sửa, Đóng khoản tắt với khoản đang chọn. */
    static String goiYThaoTac(KhoanPhi kp) {
        if (kp == null) {
            return "Chọn một khoản tự nguyện trong bảng để tiếp tục.";
        }
        if (kp.cachTinh() == CachTinhPhi.THU_HO) {
            return kp.ten() + " là khoản thu hộ: số tiền lấy từ tệp ở màn "
                    + "“Nhập thu hộ”, không thể sửa ở đây.";
        }
        if (kp.loai() != LoaiKhoanPhi.TU_NGUYEN) {
            return kp.ten() + " là khoản bắt buộc: chỉ có thể đổi đơn giá, ở "
                    + "phần chi tiết.";
        }
        return kp.trangThai() == TrangThaiKhoanPhi.DA_DONG
                ? kp.ten() + " đã ngừng thu. Bấm “Thu trở lại” trước "
                        + "khi sửa."
                : "";
    }

    /** Sửa được khoản tự nguyện đang thu; ngừng thu, thu trở lại khoản đó. */
    private void capNhatNut(KhoanPhi kp) {
        boolean tuNguyen = kp != null && kp.loai() == LoaiKhoanPhi.TU_NGUYEN;
        boolean daDong = tuNguyen
                && kp.trangThai() == TrangThaiKhoanPhi.DA_DONG;
        nutSua.setDisable(!tuNguyen || daDong);
        nutDongMo.setDisable(!tuNguyen);
        nutDongMo.setText(daDong ? "Thu trở lại" : "Ngừng thu");
    }

    private void cauHinhBang() {
        cotTen.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().ten()));
        cotLoai.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().loai().getTen()));
        cotCachTinh.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().cachTinh().getTen()));
        cotDonGia.setCellValueFactory(d ->
                new SimpleStringProperty(dinhDangDonGia(d.getValue())));
        CotBang.hienDuNoiDung(cotCachTinh);
        CotBang.hienDuNoiDung(cotDonGia);
        cotTuNgay.setCellValueFactory(d ->
                new SimpleStringProperty(Ngay.dinhDang(d.getValue().tuNgay())));
        cotDenNgay.setCellValueFactory(d -> {
            LocalDate den = d.getValue().denNgay();
            return new SimpleStringProperty(den == null
                    ? "–" : Ngay.dinhDang(den));
        });
        cotTrangThai.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().trangThai().getTen()));
        NhanTrangThai.gan(cotTrangThai);
        cotGhiChu.setCellValueFactory(d -> {
            String gc = d.getValue().ghiChu();
            return new SimpleStringProperty(gc == null ? "" : gc);
        });
    }

    private static String dinhDangDonGia(KhoanPhi kp) {
        return kp.donGia() == null
                ? "–" : chuDonGia(kp.donGia(), kp.cachTinh());
    }

    /**
     * Đơn giá kèm đơn vị, chỉ một chữ "đ": "7.000 đ/m²", "70.000
     * đ/xe", như màn Chốt công nợ.
     *
     * @param donGia số tiền
     * @param cachTinh cách tính của khoản thu
     * @return chữ hiện cho người dùng
     */
    static String chuDonGia(BigDecimal donGia, CachTinhPhi cachTinh) {
        return SoTien.dinhDangDong(donGia)
                + donViDonGia(cachTinh).substring(1);
    }

    /**
     * Chữ gợi ý trong ô đơn giá mới, cùng cỡ tiền với khoản đang chọn.
     *
     * @param cachTinh cách tính của khoản đang chọn
     * @return vd "VD: 8.000" cho phí theo m²
     */
    static String goiYDonGia(CachTinhPhi cachTinh) {
        return switch (cachTinh) {
            case THEO_XE_MAY -> "VD: 80.000";
            case THEO_O_TO -> "VD: 1.300.000";
            default -> "VD: 8.000";
        };
    }

    private static String donViDonGia(CachTinhPhi cachTinh) {
        return switch (cachTinh) {
            case THEO_DIEN_TICH -> "đ/m²";
            case THEO_XE_MAY, THEO_O_TO -> "đ/xe";
            default -> "đ/hộ";
        };
    }

    /** Số tiền theo ui.md: dấu chấm ngăn cách hàng nghìn, kèm "đ". */
    /**
     * Tải lại danh sách khoản thu từ CSDL và hiển thị lên bảng.
     */
    @FXML
    public void taiLai() {
        anThongBao();
        napKhoanBatBuoc();
        napBang();
    }

    /**
     * Khoản đang thu trước khoản đã đóng. Trong các khoản đang thu, khoản
     * có đơn giá sửa được đứng đầu, nên mở màn là phần chi tiết có việc để
     * làm. Còn lại giữ thứ tự cũ.
     *
     * @param ds các khoản theo thứ tự đọc từ CSDL
     * @return danh sách đã xếp
     */
    static List<KhoanPhi> xepDangThuTruoc(List<KhoanPhi> ds) {
        return ds.stream().sorted(Comparator
                .comparing((KhoanPhi k) -> k.trangThai()
                        == TrangThaiKhoanPhi.DA_DONG)
                .thenComparing(k -> !laBatBuoc(k))).toList();
    }

    /** Nạp bảng theo ô tìm kiếm; chỉ ảnh hưởng bảng danh sách. */
    private void napBang() {
        try {
            String tuKhoa = oTimKiem != null ? oTimKiem.getText() : "";
            bangTrong.setText(GiaoDienChung.cauBangTrong(tuKhoa,
                    "Chưa có khoản thu nào.", "khoản thu"));
            List<KhoanPhi> ds = xepDangThuTruoc(
                    khoanPhiService.timKiem(tuKhoa));
            CotBang.daTai(bangKhoanThu);
            CotBang.napGiuCho(bangKhoanThu, ds, KhoanPhi::id);
            CotBang.chonDongDau(bangKhoanThu);
            nhanSoDong.setText(GiaoDienChung.soDong(ds.size(),
                    tuKhoa.isBlank() ? ds.size()
                            : khoanPhiService.timKiem("").size(), "khoản"));
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            bangKhoanThu.getItems().clear();
            CotBang.chuaTaiDuoc(bangKhoanThu);
            nhanSoDong.setText("");
            hienLoi(e.getMessage());
        }
    }

    /**
     * Nạp các khoản bắt buộc cho ô chọn và phần tính thử, không theo ô tìm
     * kiếm.
     */
    private void napKhoanBatBuoc() {
        try {
            khoanBatBuoc = khoanPhiService.layKhoanBatBuoc();
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            khoanBatBuoc = new ArrayList<>();
            hienLoi(e.getMessage());
        }
        tinhThuKhiGo();
    }

    /**
     * Cập nhật đơn giá cho khoản phí bắt buộc (US-005, AC-016).
     */
    @FXML
    public void capNhatDonGia() {
        anThongBao();
        anLoiO(oDonGiaMoi, loiDonGiaMoi);
        KhoanPhi chon = bangKhoanThu.getSelectionModel()
                .getSelectedItem();
        if (!laBatBuoc(chon)) {
            hienLoi("Vui lòng chọn một khoản bắt buộc trong bảng để đổi đơn "
                    + "giá.");
            return;
        }
        String chuoi = oDonGiaMoi.getText();
        if (chuoi == null || chuoi.isBlank()) {
            hienLoiO(oDonGiaMoi, loiDonGiaMoi, "Vui lòng nhập đơn giá mới.");
            return;
        }
        BigDecimal donGiaMoi = SoTien.docMoiMuc(chuoi);
        if (donGiaMoi == null) {
            hienLoiO(oDonGiaMoi, loiDonGiaMoi, SoTien.SAI_DINH_DANG);
            return;
        }
        try {
            if (!khoanPhiService.capNhatDonGia(chon.id(), donGiaMoi)) {
                hienLoi("Chưa có thay đổi nào để lưu.");
                return;
            }
            oDonGiaMoi.clear();
            napKhoanBatBuoc();
            napBang();
            hienThanhCong("Đã cập nhật đơn giá " + chon.ten() + " thành "
                    + chuDonGia(donGiaMoi, chon.cachTinh()) + ".");
        } catch (LoiNhapLieu e) {
            String cau = e.loiCua(KhoanPhiService.O.DON_GIA);
            hienLoiO(oDonGiaMoi, loiDonGiaMoi,
                    cau != null ? cau : e.getMessage());
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
        }
    }

    /**
     * Tính thử khi bấm "Tính phí" hoặc Enter; ô trống hay sai thì báo lỗi
     * dưới ô (AC-015, AC-018).
     */
    @FXML
    public void tinhThuPhi() {
        anLoiO(oDienTichTinhThu, loiDienTich);
        String chuoi = oDienTichTinhThu.getText();
        if (chuoi == null || chuoi.isBlank()) {
            datRongKetQuaTinhThu();
            hienLoiO(oDienTichTinhThu, loiDienTich,
                    "Vui lòng nhập diện tích căn hộ.");
            return;
        }
        BigDecimal dienTich = docDienTich(chuoi);
        if (dienTich == null) {
            datRongKetQuaTinhThu();
            hienLoiO(oDienTichTinhThu, loiDienTich,
                    "Diện tích phải là số lớn hơn 0, ví dụ 72,50.");
            return;
        }
        hienKetQuaTinhThu(dienTich);
    }

    /**
     * Tính lại trong lúc gõ; chưa hợp lệ thì hiện "–", không báo lỗi giữa
     * chừng.
     */
    private void tinhThuKhiGo() {
        anLoiO(oDienTichTinhThu, loiDienTich);
        BigDecimal dienTich = docDienTich(oDienTichTinhThu.getText());
        if (dienTich == null) {
            datRongKetQuaTinhThu();
            return;
        }
        hienKetQuaTinhThu(dienTich);
    }

    /**
     * Hiện phí theo đơn giá hiện hành; khoản nào chưa có thì hiện "–",
     * không dùng đơn giá mặc định.
     */
    private void hienKetQuaTinhThu(BigDecimal dienTich) {
        BigDecimal dgDichVu = null;
        BigDecimal dgQuanLy = null;
        for (KhoanPhi kp : khoanBatBuoc) {
            if (kp.cachTinh() != CachTinhPhi.THEO_DIEN_TICH) {
                continue;
            }
            String ten = kp.ten().toLowerCase(VI_VN);
            if (ten.contains("dịch vụ") && kp.donGia() != null) {
                dgDichVu = kp.donGia();
            } else if (ten.contains("quản lý") && kp.donGia() != null) {
                dgQuanLy = kp.donGia();
            }
        }

        BigDecimal tong = null;
        if (dgDichVu != null) {
            BigDecimal phi = khoanPhiService.tinhPhi(dienTich, dgDichVu);
            lblKetQuaPhiDichVu.setText(SoTien.dinhDangDong(phi));
            tong = phi;
        } else {
            lblKetQuaPhiDichVu.setText("–");
        }
        if (dgQuanLy != null) {
            BigDecimal phi = khoanPhiService.tinhPhi(dienTich, dgQuanLy);
            lblKetQuaPhiQuanLy.setText(SoTien.dinhDangDong(phi));
            tong = tong == null ? phi : tong.add(phi);
        } else {
            lblKetQuaPhiQuanLy.setText("–");
        }
        lblTongCongPhi.setText(tong == null ? "–" : SoTien.dinhDangDong(tong));
    }

    private void datRongKetQuaTinhThu() {
        lblKetQuaPhiDichVu.setText("–");
        lblKetQuaPhiQuanLy.setText("–");
        lblTongCongPhi.setText("–");
    }

    /**
     * Đọc diện tích, nhận cả dấu phẩy lẫn dấu chấm thập phân (ui.md).
     *
     * @return diện tích lớn hơn 0, hoặc {@code null} khi trống hay sai
     */
    private static BigDecimal docDienTich(String chuoi) {
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            BigDecimal dt = DienTich.doc(chuoi);
            return dt.compareTo(BigDecimal.ZERO) > 0 ? dt : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void hienLoiO(TextField o, Label nhan, String cau) {
        nhan.setText(cau);
        nhan.setVisible(true);
        if (!o.getStyleClass().contains(KIEU_O_SAI)) {
            o.getStyleClass().add(KIEU_O_SAI);
        }
        o.requestFocus();
    }

    private static void anLoiO(TextField o, Label nhan) {
        nhan.setVisible(false);
        o.getStyleClass().remove(KIEU_O_SAI);
    }

    /** Đưa khoản tự nguyện đang chọn lên form để sửa (US-030). */
    @FXML
    private void suaKhoan() {
        KhoanPhi kp = bangKhoanThu.getSelectionModel().getSelectedItem();
        if (kp == null || nutSua.isDisabled()) {
            return;
        }
        anThongBao();
        xoaForm();
        cheDoSua(kp);
        oTenKhoanThu.setText(kp.ten());
        oCachTinh.setValue(kp.cachTinh());
        oDonGia.setText(kp.donGia() == null ? ""
                : SoTien.dinhDang(kp.donGia()));
        Ngay.dat(oTuNgay, kp.tuNgay());
        Ngay.dat(oDenNgay, kp.denNgay());
        oGhiChu.setText(kp.ghiChu());
        nhapDo.datMoc();
        form.mo(oTenKhoanThu);
    }

    /** Mở form trống để tạo khoản tự nguyện. */
    @FXML
    private void moFormThem() {
        anThongBao();
        form.mo(oTenKhoanThu);
    }

    /** Ngừng thu khoản sau khi hỏi lại, hoặc thu trở lại. */
    @FXML
    private void dongMoKhoan() {
        KhoanPhi kp = bangKhoanThu.getSelectionModel().getSelectedItem();
        if (kp == null) {
            return;
        }
        anThongBao();
        boolean moLai = kp.trangThai() == TrangThaiKhoanPhi.DA_DONG;
        if (!moLai && !HopThoai.xacNhan("Ngừng thu “" + kp.ten() + "”?",
                "Khoản đã ngừng thu không còn hiện ở tab “Đóng góp tự nguyện”, "
                + "nhưng vẫn có trong thống kê và báo cáo. Có thể thu trở lại "
                + "sau.", "Ngừng thu")) {
            return;
        }
        try {
            if (moLai) {
                khoanPhiService.moLaiKhoan(kp.id());
            } else {
                khoanPhiService.dongKhoan(kp.id());
            }
            if (dangSua != null && dangSua.id() == kp.id()) {
                xoaForm();
            }
            napBang();
            chonTrongBang(kp.id());
            hienThanhCong((moLai ? "Đã thu trở lại khoản "
                    : "Đã ngừng thu khoản ") + kp.ten() + ".");
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
        }
    }

    private void chonTrongBang(int id) {
        CotBang.chonDong(bangKhoanThu, k -> k.id() == id);
    }

    /**
     * Đổi form giữa tạo và sửa khoản tự nguyện.
     *
     * @param kp khoản cần sửa, {@code null} để về chế độ tạo
     */
    private void cheDoSua(KhoanPhi kp) {
        dangSua = kp;
        boolean sua = kp != null;
        tieuDeForm.setText(sua ? "Sửa khoản thu " + kp.ten() : TIEU_DE_TAO);
        moTaForm.setText(sua ? MO_TA_SUA : MO_TA_TAO);
        nutLuu.setText(sua ? "Lưu thay đổi" : "Lưu khoản thu");
    }

    /**
     * Xử lý sự kiện bấm nút "Lưu khoản thu" (US-006, AC-019) hoặc "Lưu thay
     * đổi" khi đang sửa (US-030).
     */
    @FXML
    public void taoKhoan() {
        try {
            anThongBao();
            cacO.values().forEach(LoiDuoiO::an);
            if (!Ngay.hopLe(oTuNgay, oDenNgay)) {
                return;
            }
            CachTinhPhi cachTinh = oCachTinh.getValue();
            BigDecimal donGia = null;

            if (cachTinh == CachTinhPhi.CO_DINH_THEO_HO) {
                String chuoi = oDonGia.getText();
                // Trống thì để Service báo thiếu số tiền; sai định dạng thì
                // báo dưới ô và không lưu.
                if (chuoi != null && !chuoi.isBlank()) {
                    donGia = SoTien.docMoiMuc(chuoi);
                    if (donGia == null) {
                        LoiDuoiO.hienCacO(Map.of(oDonGia, oDonGia),
                                o -> SoTien.SAI_DINH_DANG, cuonTrang);
                        return;
                    }
                }
            }

            YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                    oTenKhoanThu.getText(),
                    cachTinh,
                    donGia,
                    oTuNgay.getValue(),
                    oDenNgay.getValue(),
                    oGhiChu.getText());

            if (dangSua != null) {
                int id = dangSua.id();
                if (!khoanPhiService.suaKhoanTuNguyen(id, yc)) {
                    hienLoi("Chưa có thay đổi nào để lưu.");
                    return;
                }
                xoaForm();
                napBang();
                chonTrongBang(id);
                hienThanhCong("Đã lưu thay đổi của khoản "
                        + yc.ten().strip() + ".");
                return;
            }
            khoanPhiService.taoKhoanTuNguyen(yc);
            xoaForm();
            napKhoanBatBuoc();
            napBang();
            hienThanhCong("Đã tạo khoản thu " + yc.ten().strip() + ".");
        } catch (LoiNhapLieu e) {
            if (!LoiDuoiO.hienCacO(cacO, e::loiCua, cuonTrang)) {
                hienLoi(e.getMessage());
            }
        } catch (LoiNghiepVu | IllegalArgumentException
                | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
        }
    }

    /**
     * Xóa trắng các ô nhập trên form tạo khoản thu.
     */
    @FXML
    public void nhapLai() {
        xoaForm();
        anThongBao();
    }

    /** Xóa các ô, đưa form về chế độ tạo khoản mới và thu form lại. */
    private void xoaForm() {
        form.thu();
        cheDoSua(null);
        oTenKhoanThu.clear();
        oCachTinh.setValue(CachTinhPhi.KHONG_CO_DINH);
        oDonGia.clear();
        oDonGia.setDisable(true);
        oGhiChu.clear();
        Ngay.dat(oTuNgay, LocalDate.now());
        Ngay.dat(oDenNgay, null);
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

    private void hienThanhCong(String thongDiep) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(thongDiep);
        thongBaoThanhCong.setVisible(true);
    }
}
