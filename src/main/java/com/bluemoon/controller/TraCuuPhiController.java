package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.TraCuuPhiDaoJdbc;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NoDongService;
import com.bluemoon.service.TraCuuPhiService.KetQuaCongNo;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.MucDo;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Tab "Tra cứu phí" của màn Thu phí ({@code tra-cuu-phi.fxml}, US-010,
 * UC016): tìm hộ theo mã căn hộ hoặc tên chủ hộ, chọn hộ để xem các khoản
 * bắt buộc chưa đóng (AC-030); không có hộ khớp thì báo "Không tìm thấy
 * hộ" (AC-031).
 */
public class TraCuuPhiController {

    /** Danh sách hẹp hơn mức này thì bớt cột trạng thái. */
    private static final double BANG_HEP = 700;

    /** Cửa sổ nhỏ nhất: số khoản nợ đọc ở chi tiết. */
    private static final double BANG_NHO = 500;

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");
    private static final NumberFormat DINH_DANG_TIEN =
            NumberFormat.getNumberInstance(VI_VN);
    private static final String CHUA_CHON_HO =
            "Chọn một hộ trong danh sách để xem công nợ.";
    private static final String HET_NO =
            "Hộ không còn khoản thu bắt buộc nào chưa đóng.";

    private final TraCuuPhiService service;

    @FXML private Label thongBaoLoi;
    @FXML private TextField oTimKiem;
    @FXML
    private Label nhanSoDong;
    @FXML private Label lblKhongThay;

    @FXML private TableView<HoTraCuuPhi> bangHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotMaCanHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotChuHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotTrangThaiHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotSoKhoanNo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotTongNoHo;

    @FXML private ScrollPane cuonTrang;
    @FXML private VBox khungCongNo;
    @FXML private VBox khungMotHo;
    @FXML private VBox khungTongHop;
    @FXML private Label nhanSoHoNo;
    @FXML private Label nhanTongNo;
    @FXML private Label nhanSoHoNoLau;
    @FXML private Label nhanHoDangChon;
    @FXML private Label nhanCanhBaoChuyenDi;

    @FXML private TableView<KhoanNo> bangKhoanNo;
    @FXML private TableColumn<KhoanNo, String> cotDotThu;
    @FXML private TableColumn<KhoanNo, String> cotTenKhoanPhi;
    @FXML private TableColumn<KhoanNo, String> cotHanNop;
    @FXML private TableColumn<KhoanNo, String> cotSoTien;
    @FXML private Label nhanConNo;
    @FXML private Label nhanTongCongNo;
    @FXML private Button nutThu;
    @FXML private Label nhanVaoThu;

    private Consumer<HoTraCuuPhi> khiThu = ho -> { };
    /** Nút Tải lại xóa ô tìm rồi tự đọc, không để ô tìm đọc thêm lần nữa. */
    private boolean dangXoaTim;

    /** Khởi tạo controller mặc định. */
    public TraCuuPhiController() {
        this(new TraCuuPhiService(new TraCuuPhiDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param service nghiệp vụ tra cứu phí
     */
    public TraCuuPhiController(TraCuuPhiService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        lblKhongThay.managedProperty().bind(lblKhongThay.visibleProperty());
        nhanCanhBaoChuyenDi.managedProperty().bind(
                nhanCanhBaoChuyenDi.visibleProperty());

        for (VBox khung : List.of(khungMotHo, khungTongHop)) {
            khung.managedProperty().bind(khung.visibleProperty());
        }
        khungMotHo.visibleProperty().bind(bangHo.getSelectionModel()
                .selectedItemProperty().isNotNull());
        khungTongHop.visibleProperty().bind(
                khungMotHo.visibleProperty().not());

        cauHinhBangHo();
        cauHinhBangKhoanNo();

        bangHo.getSelectionModel().selectedItemProperty().addListener(
                (obs, cu, moi) -> hienThiCongNo(moi));
        // Chọn hộ bằng chuột hay phím mũi tên: cuộn cho thấy bảng công nợ.
        // Đang gõ ở ô tìm thì không cuộn, kẻo ô tìm ra ngoài màn.
        bangHo.getSelectionModel().selectedItemProperty().addListener(
                (obs, cu, moi) -> {
                    if (moi != null && bangHo.isFocused()) {
                        Platform.runLater(this::cuonToiCongNo);
                    }
                });
        // Hộ đã được chọn sẵn sau khi tìm: bấm vào vẫn cuộn tới công nợ.
        bangHo.setOnMouseClicked(e -> {
            if (bangHo.getSelectionModel().getSelectedItem() != null) {
                cuonToiCongNo();
            }
        });

        nhanVaoThu.textProperty().bind(Bindings.createStringBinding(
                () -> cauThanhKet(
                        bangHo.getSelectionModel().getSelectedItem()),
                bangHo.getSelectionModel().selectedItemProperty()));
        nutThu.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !cauVaoThu(bangHo.getSelectionModel()
                        .getSelectedItem()).isEmpty(),
                bangHo.getSelectionModel().selectedItemProperty()));
        oTimKiem.textProperty().addListener((o, cu, moi) -> {
            if (!dangXoaTim) {
                timKiem();
            }
        });

        taiDanhSachHo("");
    }

    /**
     * Vì sao chưa thu được hộ đang chọn.
     *
     * @param ho hộ đang chọn, {@code null} khi chưa chọn
     * @return câu cạnh nút "Thu tiền hộ này"; rỗng khi thu được
     */
    static String cauVaoThu(HoTraCuuPhi ho) {
        if (ho == null) {
            return "Chọn một hộ để thu tiền.";
        }
        return ho.soKhoanNo() > 0 ? "" : "Hộ " + ho.maCanHo()
                + " không còn khoản bắt buộc nào chưa đóng.";
    }

    /** Câu ở thanh kết: hộ đang chọn còn nợ bao nhiêu, hoặc vì sao mờ. */
    static String cauThanhKet(HoTraCuuPhi ho) {
        String vaoThu = cauVaoThu(ho);
        return vaoThu.isEmpty() ? "Hộ " + ho.maCanHo() + " còn nợ "
                + dinhDangTien(ho.tongNo()) + ", " + ho.soKhoanNo()
                + " khoản." : vaoThu;
    }

    /**
     * Việc làm khi bấm "Thu tiền hộ này".
     *
     * @param viec nhận hộ đang chọn
     */
    void datKhiThu(Consumer<HoTraCuuPhi> viec) {
        khiThu = viec;
    }

    @FXML
    private void thuHoNay() {
        HoTraCuuPhi ho = bangHo.getSelectionModel().getSelectedItem();
        if (ho != null) {
            khiThu.accept(ho);
        }
    }

    /** Đọc lại, giữ chữ đang tìm và hộ đang chọn. */
    void capNhat() {
        anLoi();
        HoTraCuuPhi cu = bangHo.getSelectionModel().getSelectedItem();
        double cuon = cuonTrang.getVvalue();
        taiDanhSachHo(oTimKiem.getText());
        if (cu != null) {
            CotBang.chonDong(bangHo, h -> h.hoId() == cu.hoId());
        }
        cuonTrang.setVvalue(cuon);
    }

    @FXML
    private void timKiem() {
        anLoi();
        taiDanhSachHo(oTimKiem.getText());
    }

    @FXML
    private void taiLai() {
        anLoi();
        dangXoaTim = true;
        oTimKiem.clear();
        dangXoaTim = false;
        taiDanhSachHo("");
    }

    private void cuonToiCongNo() {
        GiaoDienChung.cuonToi(cuonTrang, khungCongNo);
    }

    private void cauHinhBangHo() {
        bangHo.setPlaceholder(new Label("Chưa có hộ nào cần thu phí."));
        cotMaCanHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(
                d -> new SimpleStringProperty(cotTrangThaiHo.isVisible()
                        || d.getValue().dangO() ? d.getValue().tenChuHo()
                        : d.getValue().tenChuHo() + "\nĐã chuyển đi"));
        bangHo.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            if (rong != cotTrangThaiHo.isVisible()) {
                cotTrangThaiHo.setVisible(rong);
                bangHo.refresh();
            }
            cotSoKhoanNo.setVisible(moi.doubleValue() >= BANG_NHO);
        });
        cotTrangThaiHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().dangO() ? "Đang ở" : "Đã chuyển đi"));
        NhanTrangThai.gan(cotTrangThaiHo);
        cotSoKhoanNo.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().soKhoanNo())));
        cotTongNoHo.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangTien(d.getValue().tongNo())));
    }

    private void cauHinhBangKhoanNo() {
        bangKhoanNo.setPlaceholder(new Label(CHUA_CHON_HO));
        cotDotThu.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().nhanDotThu()));
        cotHanNop.setCellValueFactory(d -> new SimpleStringProperty(
                Ngay.hanNopMotDong(d.getValue().hanNop(),
                        LocalDate.now())));
        HanNopTheoBang.gan(bangKhoanNo, cotDotThu, cotTenKhoanPhi, cotHanNop,
                KhoanNo::nhanKhoanPhi, KhoanNo::hanNop);
        cotSoTien.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangTien(d.getValue().soTien())));
    }

    private void taiDanhSachHo(String tuKhoa) {
        try {
            List<HoTraCuuPhi> ds = service.timHo(tuKhoa).stream()
                    .sorted(Comparator.comparing(ho -> !ho.conNo()))
                    .toList();
            boolean coTuKhoa = tuKhoa != null && !tuKhoa.isBlank();
            List<HoTraCuuPhi> tatCa = coTuKhoa ? service.timHo("") : ds;
            CotBang.daTai(bangHo);
            bangHo.getItems().setAll(ds);
            nhanSoDong.setText(GiaoDienChung.soDong(ds.size(),
                    tatCa.size(), "hộ"));
            hienTongHop(tatCa);
            if (ds.isEmpty() && coTuKhoa) {
                String cau = cauKhongThay(tuKhoa);
                lblKhongThay.setText(cau);
                lblKhongThay.setVisible(true);
                // Câu báo đã ở dưới ô tìm, bảng chỉ để trống.
                bangHo.setPlaceholder(new Label(""));
            } else {
                lblKhongThay.setVisible(false);
                bangHo.setPlaceholder(
                        new Label("Chưa có hộ nào cần thu phí."));
            }
            int viTri = viTriChon(ds, tuKhoa);
            if (viTri >= 0) {
                bangHo.getSelectionModel().select(viTri);
                bangHo.scrollTo(viTri);
                if (coTuKhoa && ds.size() == 1) {
                    Platform.runLater(this::cuonToiCongNo);
                }
            } else {
                bangHo.getSelectionModel().clearSelection();
                xoaChiTietCongNo();
            }
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            bangHo.getItems().clear();
            xoaChiTietCongNo();
            lblKhongThay.setVisible(false);
            nhanSoDong.setText("");
            for (Label so : List.of(nhanSoHoNo, nhanTongNo,
                    nhanSoHoNoLau)) {
                so.setText("–");
            }
            CotBang.chuaTaiDuoc(bangHo);
            CotBang.chuaTaiDuoc(bangKhoanNo);
            hienLoi(CauBaoThuPhi.khiDoc(loi));
        }
    }

    /** Chưa chọn hộ thì bên phải là số liệu cả tòa nhà, không theo ô tìm. */
    private void hienTongHop(List<HoTraCuuPhi> tatCa) {
        nhanSoHoNo.setText(tatCa.stream().filter(HoTraCuuPhi::conNo).count()
                + " hộ");
        nhanTongNo.setText(dinhDangTien(tatCa.stream()
                .map(HoTraCuuPhi::tongNo)
                .reduce(BigDecimal.ZERO, BigDecimal::add)));
        long noLau = tatCa.stream().filter(ho -> ho.soThangNo()
                >= NoDongService.SO_THANG_NO_TOI_THIEU).count();
        nhanSoHoNoLau.setText(noLau + " hộ");
        MucDo.dat(nhanSoHoNoLau, noLau > 0 ? NhanTrangThai.Kieu.XAU
                : NhanTrangThai.Kieu.TOT);
    }

    private void hienThiCongNo(HoTraCuuPhi ho) {
        anLoi();
        if (ho == null) {
            xoaChiTietCongNo();
            return;
        }
        nhanHoDangChon.setText(ho.maCanHo()
                + (ho.tenChuHo() == null ? "" : " – " + ho.tenChuHo()));
        if (!ho.dangO()) {
            nhanCanhBaoChuyenDi.setText(
                    "Hộ đã chuyển đi – chỉ thu các khoản còn nợ.");
            nhanCanhBaoChuyenDi.setVisible(true);
        } else {
            nhanCanhBaoChuyenDi.setVisible(false);
        }
        try {
            KetQuaCongNo kq = service.layCongNoCuaHo(ho.hoId());
            CotBang.daTai(bangKhoanNo);
            bangKhoanNo.setPlaceholder(new Label(HET_NO));
            bangKhoanNo.getItems().setAll(kq.cacKhoanNo());
            nhanTongCongNo.setText(dinhDangTien(kq.tongNo()));
            nhanConNo.setText(kq.cacKhoanNo().isEmpty() ? "Còn nợ"
                    : "Còn nợ " + kq.cacKhoanNo().size() + " khoản");
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            bangKhoanNo.getItems().clear();
            nhanTongCongNo.setText("–");
            CotBang.chuaTaiDuoc(bangKhoanNo);
            hienLoi(CauBaoThuPhi.khiDoc(loi));
        }
    }

    private void xoaChiTietCongNo() {
        nhanCanhBaoChuyenDi.setVisible(false);
        CotBang.daTai(bangKhoanNo);
        bangKhoanNo.setPlaceholder(new Label(CHUA_CHON_HO));
        bangKhoanNo.getItems().clear();
    }

    /**
     * Câu báo khi không có hộ nào khớp từ khóa (AC-031).
     *
     * @param tuKhoa chữ người dùng gõ
     * @return câu báo
     */
    static String cauKhongThay(String tuKhoa) {
        return "Không tìm thấy hộ “" + tuKhoa.strip()
                + "”. Kiểm tra lại mã căn hộ hoặc tên chủ hộ.";
    }

    /**
     * Dòng tự chọn sau khi tìm: chỉ một hộ khớp thì chọn hộ đó; nhiều hộ
     * mà có hộ đúng mã căn hộ đã gõ (vd gõ 1205 khớp cả 12051) thì chọn hộ
     * đúng mã (AC-030).
     *
     * @param ds kết quả tìm
     * @param tuKhoa chữ người dùng gõ
     * @return vị trí cần chọn, -1 khi không tự chọn
     */
    static int viTriChon(List<HoTraCuuPhi> ds, String tuKhoa) {
        if (ds.size() == 1) {
            return 0;
        }
        if (tuKhoa == null || tuKhoa.isBlank()) {
            return -1;
        }
        String ma = tuKhoa.strip();
        for (int i = 0; i < ds.size(); i++) {
            if (ma.equalsIgnoreCase(ds.get(i).maCanHo())) {
                return i;
            }
        }
        return -1;
    }

    private void hienLoi(String noiDung) {
        thongBaoLoi.setText(noiDung);
        thongBaoLoi.setVisible(true);
    }

    private void anLoi() {
        thongBaoLoi.setVisible(false);
    }

    private static String dinhDangTien(BigDecimal soTien) {
        return DINH_DANG_TIEN.format(soTien) + " đ";
    }
}