package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.NoDongDaoJdbc;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NoDongService;
import com.bluemoon.util.BieuDoCotCoNhan;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DaiSo;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.KhungBieuDo;
import com.bluemoon.util.KhungBieuDo.MucChuGiai;
import com.bluemoon.util.MucDo;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.NhanTrangThai.Kieu;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.TimKiem;
import com.bluemoon.util.VungMoc;
import com.bluemoon.util.XuatExcel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Điều khiển màn hình danh sách hộ nợ đọng (US-017, AC-119). */
public class NoDongController {

    /**
     * Bảng hẹp hơn mức này thì bỏ hai cột Trong đó thu hộ, Trạng thái: tiền
     * thu hộ ghi dưới tổng nợ, "Đã chuyển đi" ghi dưới tên chủ hộ.
     */
    private static final double BANG_HEP = 1000;

    /** Danh sách cạnh chi tiết: điện thoại, nợ từ chỉ ghi ở chi tiết. */
    private static final double BANG_RAT_HEP = 700;

    /** Cửa sổ nhỏ nhất: số tháng nợ, tiền thu hộ đọc ở chi tiết. */
    private static final double BANG_NHO = 500;

    /** Bề rộng cột Tổng tiền nợ khi có thêm dòng tiền thu hộ. */
    private static final double RONG_KEM_THU_HO = 206;

    /** Khoảng trống thêm cho ô hai dòng. */
    private static final double LE_O = 12;

    /** Vị trí cột Số điện thoại trong tệp Excel. */
    private static final int COT_DIEN_THOAI = 3;

    /** Cột cuối của biểu đồ gộp các hộ nợ từ chừng này tháng. */
    private static final int COT_CUOI = 4;

    /** Trục số hộ có nhiều nhất chừng này vạch. */
    private static final int SO_VACH = 4;

    private static final String CHUYEN_DI = "Đã chuyển đi";
    private static final String CHUA_CHON =
            "Chọn một hộ trong danh sách để xem từng khoản còn nợ.";
    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    private final NoDongService service;
    /** Mọi hộ còn nợ, từ 1 tháng; biểu đồ vẽ theo danh sách này. */
    private List<HoNoDong> moiHoNo = List.of();
    /** Phần của danh sách trên đang được lọc, trước ô tìm kiếm. */
    private List<HoNoDong> danhSach = List.of();
    /** Cột đang chọn trên biểu đồ (1–4 tháng), 0 khi không chọn. */
    private int cotDangChon;
    /** Thủ quỹ không xem số điện thoại, cả trên màn lẫn trong tệp. */
    private boolean coDienThoai;
    private boolean dangDoiCot;

    @FXML private Button nutXuat;
    @FXML private Label thongBaoLoi;
    @FXML private ScrollPane cuonTrang;
    @FXML private KhungBieuDo khungBieuDo;
    @FXML private BieuDoCotCoNhan bieuDo;
    @FXML private NumberAxis trucSoHo;
    @FXML private DaiSo daiSo;
    @FXML private Label nhanNoLau;
    @FXML private Label soNoLau;
    @FXML private Label nhanNoMoi;
    @FXML private Label soNoMoi;
    @FXML private Button nutBoCot;
    @FXML private Label theSoHo;
    @FXML private Label theTongNo;
    @FXML private TextField oTimKiem;
    @FXML private ComboBox<Integer> chonMucNo;
    @FXML private Label nhanSoDong;
    @FXML private Label bangTrong;
    @FXML private Label nhanMucThap;
    @FXML private Button nutMucThap;
    @FXML private TableView<HoNoDong> bang;
    @FXML private TableColumn<HoNoDong, String> cotMaCanHo;
    @FXML private TableColumn<HoNoDong, String> cotChuHo;
    @FXML private TableColumn<HoNoDong, String> cotDienThoai;
    @FXML private TableColumn<HoNoDong, String> cotNoTu;
    @FXML private TableColumn<HoNoDong, String> cotSoThangNo;
    @FXML private TableColumn<HoNoDong, String> cotTongTienNo;
    @FXML private TableColumn<HoNoDong, String> cotTienThuHo;
    @FXML private TableColumn<HoNoDong, String> cotTrangThai;

    @FXML private VBox khungChiTiet;
    @FXML private Label tieuDeChiTiet;
    @FXML private Label moTaChiTiet;
    @FXML private TableView<KhoanNo> bangKhoan;
    @FXML private TableColumn<KhoanNo, String> cotThang;
    @FXML private TableColumn<KhoanNo, String> cotKhoan;
    @FXML private TableColumn<KhoanNo, String> cotSoTien;
    @FXML private TableColumn<KhoanNo, String> cotHanNop;
    @FXML private Label tongChiTiet;

    /** Dùng DAO JDBC mặc định. */
    public NoDongController() {
        this(new NoDongService(new NoDongDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định.
     *
     * @param service nghiệp vụ nợ đọng
     */
    public NoDongController(NoDongService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        nhanMucThap.managedProperty().bind(nhanMucThap.visibleProperty());
        nutMucThap.managedProperty().bind(nutMucThap.visibleProperty());
        nutMucThap.visibleProperty().bind(nhanMucThap.visibleProperty());
        khungChiTiet.managedProperty().bind(khungChiTiet.visibleProperty());
        cauHinhBangHo();
        cauHinhBangKhoan();
        chonMucNo.getItems().setAll(1, 2,
                NoDongService.SO_THANG_NO_TOI_THIEU);
        chonMucNo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer so) {
                return so == null ? "" : "Nợ từ " + so + " tháng";
            }

            @Override
            public Integer fromString(String chu) {
                return null;
            }
        });
        chonMucNo.setValue(DieuHuong.moSan(Integer.class)
                .orElse(NoDongService.SO_THANG_NO_TOI_THIEU));
        chonMucNo.valueProperty().addListener((o, cu, moi) -> {
            if (!dangDoiCot) {
                cotDangChon = 0;
                locTheoMuc();
            }
        });
        nutBoCot.managedProperty().bind(nutBoCot.visibleProperty());
        daiSo.managedProperty().bind(daiSo.visibleProperty());
        GiaoDienChung.gonKhiHep(daiSo);
        bieuDo.tuChinhBeRongCot();
        oTimKiem.textProperty().addListener((o, cu, moi) -> apDungLoc());
        taiLai();
    }

    private void cauHinhBangHo() {
        cotMaCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                cotTrangThai.isVisible() || d.getValue().dangO()
                        ? d.getValue().tenChuHo()
                        : d.getValue().tenChuHo() + "\n" + CHUYEN_DI));
        cotDienThoai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().soDienThoai()));
        cotNoTu.setCellValueFactory(d -> new SimpleStringProperty(
                thang(d.getValue().noTuThang())));
        cotSoThangNo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().soThangNo() + " tháng"));
        NhanTrangThai.gan(cotSoThangNo, chu -> MucDo.noThang(
                Integer.parseInt(chu.split(" ")[0])));
        cotTongTienNo.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tongTienNo())));
        cotTienThuHo.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tienThuHo())));
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                trangThai(d.getValue())));
        NhanTrangThai.gan(cotTrangThai);
        double rongTong = cotTongTienNo.getPrefWidth();
        // Cột cuối chừa thêm lề ở mép khung như CotBang.
        double rongNho = rongTong + CotBang.LE_MEP;
        cotTongTienNo.setCellFactory(c -> new TableCell<>() {
            @Override
            protected double computePrefHeight(double rongO) {
                String chu = getText();
                return super.computePrefHeight(rongO)
                        + (chu != null && chu.contains("\n") ? LE_O : 0);
            }

            @Override
            protected void updateItem(String tien, boolean trong) {
                super.updateItem(tien, trong);
                HoNoDong ho = trong ? null : getTableRow().getItem();
                setText(trong ? null : ho == null
                        || cotTienThuHo.isVisible()
                        || !cotSoThangNo.isVisible()
                        || ho.tienThuHo().signum() == 0 ? tien
                        : tien + "\nthu hộ "
                                + SoTien.dinhDangDong(ho.tienThuHo()));
            }
        });
        bang.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            if (rong != cotTrangThai.isVisible()) {
                cotTrangThai.setVisible(rong);
                cotTienThuHo.setVisible(rong);
                cotTongTienNo.setPrefWidth(
                        rong ? rongTong : RONG_KEM_THU_HO);
                bang.refresh();
            }
            boolean nho = moi.doubleValue() < BANG_NHO;
            if (nho == cotSoThangNo.isVisible()) {
                cotSoThangNo.setVisible(!nho);
                cotTongTienNo.setPrefWidth(nho ? rongNho
                        : rong ? rongTong : RONG_KEM_THU_HO);
                bang.refresh();
            }
            hienCotTheoBeRong(moi.doubleValue());
        });
        bang.getSelectionModel().selectedItemProperty().addListener(
                (o, cu, moi) -> {
                    hienChiTiet(moi);
                    if (moi != null && bang.isFocused()) {
                        Platform.runLater(() -> GiaoDienChung.cuonToi(
                                cuonTrang, khungChiTiet));
                    }
                });
    }

    private void hienCotTheoBeRong(double rong) {
        boolean vua = rong >= BANG_RAT_HEP;
        cotDienThoai.setVisible(vua && coDienThoai);
        cotNoTu.setVisible(vua);
    }

    private void cauHinhBangKhoan() {
        cotThang.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().nhanDotThu()));
        cotSoTien.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().soTien())));
        cotHanNop.setCellValueFactory(d -> new SimpleStringProperty(
                Ngay.hanNopMotDong(d.getValue().hanNop(),
                        LocalDate.now())));
        HanNopTheoBang.gan(bangKhoan, cotThang, cotKhoan, cotHanNop,
                KhoanNo::nhanKhoanPhi, KhoanNo::hanNop);
    }

    private static String thang(YearMonth thang) {
        return thang == null ? "" : THANG.format(thang);
    }

    private static String trangThai(HoNoDong ho) {
        return ho.dangO() ? "Đang ở" : CHUYEN_DI;
    }

    /** Đọc lại danh sách hộ nợ theo mức đang chọn. */
    @FXML
    private void taiLai() {
        thongBaoLoi.setVisible(false);
        try {
            coDienThoai = service.xemDuocSoDienThoai();
            moiHoNo = service.danhSachNoDong(1);
            hienCotTheoBeRong(bang.getWidth());
            CotBang.daTai(bang);
            hienTongHop();
            locTheoMuc();
            hienChiTiet(bang.getSelectionModel().getSelectedItem());
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            moiHoNo = List.of();
            danhSach = List.of();
            daiSo.setVisible(false);
            khungBieuDo.khongCoSoLieu("Chưa đọc được số liệu.");
            bang.getItems().clear();
            theSoHo.setText("");
            theTongNo.setText("–");
            nhanSoDong.setText("");
            nutXuat.setDisable(true);
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi);
        }
    }

    /** Lọc theo ô "Nợ từ" và cột đang chọn, không đọc lại CSDL. */
    private void locTheoMuc() {
        if (CotBang.chuaTai(bang)) {
            return;
        }
        int tuSoThang = chonMucNo.getValue();
        danhSach = moiHoNo.stream().filter(ho -> trongLoc(cotCua(ho),
                ho.soThangNo())).toList();
        nutBoCot.setVisible(cotDangChon > 0);
        nutBoCot.setText("Bỏ lọc nợ " + tenCot(cotDangChon));
        goiYMucThap(tuSoThang);
        theSoHo.setText("của " + danhSach.size() + " hộ");
        theTongNo.setText(SoTien.dinhDangDong(tongNo(danhSach)));
        datVung();
        apDungLoc();
    }

    private boolean trongLoc(int cot, int soThang) {
        return cotDangChon > 0 ? cot == cotDangChon
                : soThang >= chonMucNo.getValue();
    }

    private static int cotCua(HoNoDong ho) {
        return Math.min(ho.soThangNo(), COT_CUOI);
    }

    /**
     * Tên cột trên biểu đồ.
     *
     * @param cot từ 1 đến 4
     * @return vd "2 tháng", cột cuối gộp là "từ 4 tháng"
     */
    static String tenCot(int cot) {
        return (cot == COT_CUOI ? "từ " : "") + cot + " tháng";
    }

    /**
     * Đếm hộ theo số tháng nợ, đúng các cột của biểu đồ.
     *
     * @param cacHo các hộ còn nợ
     * @return số hộ nợ 1, 2, 3 và từ 4 tháng
     */
    static int[] soHoTheoThang(List<HoNoDong> cacHo) {
        int[] so = new int[COT_CUOI];
        cacHo.forEach(ho -> so[cotCua(ho) - 1]++);
        return so;
    }

    /** Biểu đồ và hai số bên cạnh, tính trên mọi hộ còn nợ. */
    private void hienTongHop() {
        daiSo.setVisible(!moiHoNo.isEmpty());
        if (moiHoNo.isEmpty()) {
            khungBieuDo.khongCoSoLieu("Không hộ nào còn nợ.");
            return;
        }
        int nguong = NoDongService.SO_THANG_NO_TOI_THIEU;
        List<HoNoDong> noLau = moiHoNo.stream()
                .filter(ho -> ho.soThangNo() >= nguong).toList();
        List<HoNoDong> noMoi = moiHoNo.stream()
                .filter(ho -> ho.soThangNo() < nguong).toList();
        nhanNoLau.setText("Nợ từ " + nguong + " tháng: " + noLau.size()
                + " hộ");
        soNoLau.setText(SoTien.dinhDangDong(tongNo(noLau)));
        MucDo.dat(soNoLau.getParent(),
                noLau.isEmpty() ? Kieu.TRUNG_TINH : Kieu.XAU);
        nhanNoMoi.setText("Nợ 1–" + (nguong - 1) + " tháng: "
                + noMoi.size() + " hộ");
        soNoMoi.setText(SoTien.dinhDangDong(tongNo(noMoi)));
        MucDo.dat(soNoMoi.getParent(),
                noMoi.isEmpty() ? Kieu.TRUNG_TINH : Kieu.CANH_BAO);
        int[] so = soHoTheoThang(moiHoNo);
        XYChart.Series<String, Number> cam = new XYChart.Series<>();
        XYChart.Series<String, Number> doDam = new XYChart.Series<>();
        Map<String, String> chu = new LinkedHashMap<>();
        for (int cot = 1; cot <= COT_CUOI; cot++) {
            boolean lau = MucDo.noThang(cot) == Kieu.XAU;
            cam.getData().add(new XYChart.Data<>(tenCot(cot),
                    lau ? 0 : so[cot - 1]));
            doDam.getData().add(new XYChart.Data<>(tenCot(cot),
                    lau ? so[cot - 1] : 0));
            chu.put(tenCot(cot), so[cot - 1] + " hộ");
        }
        int caoNhat = Arrays.stream(so).max().orElse(1);
        int buoc = Math.max(1, (caoNhat + SO_VACH - 1) / SO_VACH);
        trucSoHo.setTickUnit(buoc);
        // Thêm chỗ cho chữ trên cột cao nhất, đỉnh trục đúng vạch chia.
        trucSoHo.setUpperBound(buoc * (caoNhat / buoc + 1 + (
                caoNhat / buoc >= SO_VACH - 1 ? 1 : 0)));
        bieuDo.setData(FXCollections.observableArrayList(cam, doDam));
        bieuDo.datChuDauCot(chu);
        khungBieuDo.datChuGiai(
                new MucChuGiai("1–" + (nguong - 1) + " tháng",
                        "phan-tre-han"),
                new MucChuGiai("Từ " + nguong + " tháng", "phan-qua-han"));
        khungBieuDo.coSoLieu();
    }

    /** Cột ngoài phần đang lọc mờ đi; bấm cột thì chỉ xem các hộ đó. */
    private void datVung() {
        if (moiHoNo.isEmpty()) {
            return;
        }
        Map<String, VungMoc> vung = new LinkedHashMap<>();
        for (int i = 1; i <= COT_CUOI; i++) {
            int cot = i;
            List<HoNoDong> cacHo = moiHoNo.stream()
                    .filter(ho -> cotCua(ho) == cot).toList();
            vung.put(tenCot(cot), new VungMoc("Nợ " + tenCot(cot) + ": "
                    + cacHo.size() + " hộ\nCòn nợ: "
                    + SoTien.dinhDangDong(tongNo(cacHo)),
                    cacHo.isEmpty() ? null : () -> chonCot(cot),
                    cot == cotDangChon ? VungMoc.NOI_BAT
                            : trongLoc(cot, cot) ? "" : VungMoc.MO));
        }
        bieuDo.datVung(vung);
    }

    /** Bấm lại cột đang chọn thì bỏ chọn. */
    private void chonCot(int cot) {
        cotDangChon = cot == cotDangChon ? 0 : cot;
        dangDoiCot = true;
        chonMucNo.setValue(1);
        dangDoiCot = false;
        locTheoMuc();
    }

    @FXML
    private void boCot() {
        chonCot(cotDangChon);
    }

    /** Không hộ nào ở mức đang chọn thì chỉ sang mức thấp nhất. */
    private void goiYMucThap(int tuSoThang) {
        int soHo = danhSach.isEmpty() && tuSoThang > 1 ? moiHoNo.size() : 0;
        nhanMucThap.setVisible(soHo > 0);
        nhanMucThap.setText("Có " + soHo + " hộ nợ từ 1 tháng.");
        khungChiTiet.setVisible(!danhSach.isEmpty());
    }

    @FXML
    private void xemMucThap() {
        chonMucNo.setValue(1);
    }

    private void hienLoi(RuntimeException loi) {
        thongBaoLoi.setText(loi.getMessage());
        thongBaoLoi.setVisible(true);
    }

    private static BigDecimal tongNo(List<HoNoDong> cacHo) {
        return cacHo.stream().map(HoNoDong::tongTienNo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void apDungLoc() {
        if (CotBang.chuaTai(bang)) {
            return;
        }
        String tuKhoa = oTimKiem.getText();
        List<HoNoDong> ketQua = danhSach.stream()
                .filter(ho -> TimKiem.khop(ho.maCanHo(), tuKhoa)
                        || TimKiem.khop(ho.tenChuHo(), tuKhoa))
                .toList();
        bangTrong.setText(GiaoDienChung.cauBangTrong(
                danhSach.isEmpty() ? "" : tuKhoa,
                "Không có hộ nợ từ " + chonMucNo.getValue()
                        + " tháng.", "hộ"));
        CotBang.napGiuCho(bang, ketQua, HoNoDong::hoId);
        CotBang.chonDongDau(bang);
        nhanSoDong.setText(GiaoDienChung.soDong(ketQua.size(),
                danhSach.size(), "hộ"));
        nutXuat.setDisable(ketQua.isEmpty());
    }

    private void hienChiTiet(HoNoDong ho) {
        bangKhoan.getItems().clear();
        tongChiTiet.setText("–");
        CotBang.daTai(bangKhoan);
        bangKhoan.setPlaceholder(new Label(CHUA_CHON));
        tieuDeChiTiet.setText(ho == null ? "Chưa chọn hộ"
                : ho.maCanHo() + " – " + ho.tenChuHo());
        moTaChiTiet.setText(ho == null ? "" : moTa(ho));
        if (ho == null) {
            return;
        }
        try {
            List<KhoanNo> cacKhoan = service.cacKhoanNo(ho.hoId());
            bangKhoan.setPlaceholder(new Label("Hộ không còn khoản thu "
                    + "bắt buộc nào chưa đóng."));
            bangKhoan.getItems().setAll(cacKhoan);
            tongChiTiet.setText(SoTien.dinhDangDong(cacKhoan.stream()
                    .map(KhoanNo::soTien)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)));
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            CotBang.chuaTaiDuoc(bangKhoan);
            hienLoi(loi);
        }
    }

    /**
     * Dòng dưới tên hộ ở phần chi tiết.
     *
     * @param ho hộ đang chọn
     * @return vd "Nợ từ 09/2026 (3 tháng), điện thoại 0912345678"
     */
    static String moTa(HoNoDong ho) {
        return "Nợ từ " + thang(ho.noTuThang()) + " (" + ho.soThangNo()
                + " tháng)" + (ho.soDienThoai() == null
                        || ho.soDienThoai().isBlank() ? ""
                        : ", điện thoại " + ho.soDienThoai())
                + (ho.tienThuHo().signum() == 0 ? "" : ", trong đó thu hộ "
                        + SoTien.dinhDangDong(ho.tienThuHo()))
                + (ho.dangO() ? "" : ". " + CHUYEN_DI);
    }

    @FXML
    private void xuatExcel() {
        List<HoNoDong> cacHo = List.copyOf(bang.getItems());
        List<String> thongTin = new ArrayList<>(List.of(
                "Các hộ nợ từ " + chonMucNo.getValue()
                        + " tháng đã chốt trở lên",
                "Ngày lập: " + DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        .format(LocalDate.now())));
        if (cotDangChon > 0) {
            thongTin.set(0, "Các hộ nợ " + tenCot(cotDangChon));
        }
        if (cacHo.size() < danhSach.size()) {
            thongTin.add("Đang lọc: " + nhanSoDong.getText());
        }
        LuuExcel.luu(nutXuat, "ho-no-dong-" + LocalDate.now(),
                "Đã xuất danh sách nợ", tep -> XuatExcel.xuatBang(tep,
                        "Ho no dong", tenCotExcel(coDienThoai),
                        thongTin, dongExcel(cacHo, coDienThoai)));
    }

    /**
     * Tên cột của tệp Excel.
     *
     * @param coDienThoai có cột Số điện thoại hay không
     * @return tên cột theo thứ tự
     */
    static List<String> tenCotExcel(boolean coDienThoai) {
        List<String> cot = new ArrayList<>(List.of("STT", "Mã căn hộ",
                "Chủ hộ", "Số điện thoại", "Nợ từ tháng", "Số tháng nợ",
                "Tổng tiền nợ", "Trong đó thu hộ", "Trạng thái"));
        if (!coDienThoai) {
            cot.remove(COT_DIEN_THOAI);
        }
        return cot;
    }

    /**
     * Các dòng trong tệp Excel, cuối cùng là dòng cộng.
     *
     * @param cacHo các hộ đang xem
     * @param coDienThoai có cột Số điện thoại hay không
     * @return ô tiền là số, số điện thoại là chữ để giữ số 0 đầu
     */
    static List<List<Object>> dongExcel(List<HoNoDong> cacHo,
            boolean coDienThoai) {
        List<List<Object>> ketQua = new ArrayList<>();
        for (HoNoDong h : cacHo) {
            ketQua.add(List.of(ketQua.size() + 1, h.maCanHo(), h.tenChuHo(),
                    h.soDienThoai() == null ? "" : h.soDienThoai(),
                    thang(h.noTuThang()), h.soThangNo(), h.tongTienNo(),
                    h.tienThuHo(), trangThai(h)));
        }
        ketQua.add(List.of("", "", "Tổng cộng", "", "", "", tongNo(cacHo),
                cacHo.stream().map(HoNoDong::tienThuHo)
                        .reduce(BigDecimal.ZERO, BigDecimal::add), ""));
        if (!coDienThoai) {
            ketQua.replaceAll(dong -> {
                List<Object> bot = new ArrayList<>(dong);
                bot.remove(COT_DIEN_THOAI);
                return bot;
            });
        }
        return ketQua;
    }
}
