package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.NoDongDaoJdbc;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NoDongService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HinhBieuTuong;
import com.bluemoon.util.MucDo;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.TimKiem;
import com.bluemoon.util.XuatExcel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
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

    /** Mục "Nợ 1–2 tháng" của ô chọn mức nợ. */
    private static final int NO_MOI = 0;

    private static final String CHUYEN_DI = "Đã chuyển đi";
    private static final String CHUA_CHON =
            "Chọn một hộ trong bảng để xem từng khoản còn nợ.";
    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    private final NoDongService service;
    /** Mọi hộ còn nợ, từ 1 tháng. */
    private List<HoNoDong> moiHoNo = List.of();
    /** Phần của danh sách trên đang được lọc, trước ô tìm kiếm. */
    private List<HoNoDong> danhSach = List.of();
    /** Thủ quỹ không xem số điện thoại, cả trên màn lẫn trong tệp. */
    private boolean coDienThoai;

    @FXML private Button nutXuat;
    @FXML private Label thongBaoLoi;
    @FXML private ScrollPane cuonTrang;
    @FXML private HBox daiSo;
    @FXML private ToggleButton oNoLau;
    @FXML private ToggleButton oNoMoi;
    @FXML private Label nhanNoLau;
    @FXML private Label soNoLau;
    @FXML private Label nhanNoMoi;
    @FXML private Label soNoMoi;
    @FXML private Label theSoHo;
    @FXML private Label theTongNo;
    @FXML private TextField oTimKiem;
    @FXML private ComboBox<Integer> chonMucNo;
    @FXML private Label nhanSoDong;
    @FXML private Label bangTrong;
    @FXML private HinhBieuTuong hinhTrong;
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
                NoDongService.SO_THANG_NO_TOI_THIEU, NO_MOI);
        chonMucNo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer so) {
                return so == null ? "" : tenMuc(so);
            }

            @Override
            public Integer fromString(String chu) {
                return null;
            }
        });
        chonMucNo.setValue(DieuHuong.moSan(Integer.class)
                .orElse(NoDongService.SO_THANG_NO_TOI_THIEU));
        chonMucNo.valueProperty().addListener((o, cu, moi) ->
                locTheoMuc());
        oNoLau.setOnAction(e -> chonMuc(
                NoDongService.SO_THANG_NO_TOI_THIEU));
        oNoMoi.setOnAction(e -> chonMuc(NO_MOI));
        daiSo.managedProperty().bind(daiSo.visibleProperty());
        GiaoDienChung.gonKhiHep(daiSo);
        oTimKiem.textProperty().addListener((o, cu, moi) -> apDungLoc());
        taiLai();
    }

    private void cauHinhBangHo() {
        cotMaCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo()));
        CotBang.haiDong(cotChuHo, ho -> cotTrangThai.isVisible()
                || ho.dangO() ? null : CHUYEN_DI);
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
            bang.getItems().clear();
            theSoHo.setText("");
            theTongNo.setText("–");
            nhanSoDong.setText("");
            nutXuat.setDisable(true);
            CotBang.chuaTaiDuoc(bang);
            hienLoi(loi);
        }
    }

    /** Lọc theo mức nợ đang chọn, không đọc lại CSDL. */
    private void locTheoMuc() {
        if (CotBang.chuaTai(bang)) {
            return;
        }
        int muc = chonMucNo.getValue();
        danhSach = moiHoNo.stream().filter(ho -> trongMuc(ho, muc))
                .toList();
        oNoLau.setSelected(muc == NoDongService.SO_THANG_NO_TOI_THIEU);
        oNoMoi.setSelected(muc == NO_MOI);
        goiYMucThap(muc);
        apDungLoc();
    }

    private static boolean trongMuc(HoNoDong ho, int muc) {
        return muc == NO_MOI ? MucDo.noThang(ho.soThangNo())
                == NhanTrangThai.Kieu.CANH_BAO : ho.soThangNo() >= muc;
    }

    /**
     * Tên một mức nợ, dùng chung cho ô chọn, dải số, câu báo và tệp Excel.
     *
     * @param muc số tháng nợ ít nhất, 0 là nhóm nợ chưa lâu
     * @return vd "Nợ từ 3 tháng", "Nợ 1–2 tháng"
     */
    static String tenMuc(int muc) {
        return muc == NO_MOI ? "Nợ 1–"
                + (NoDongService.SO_THANG_NO_TOI_THIEU - 1) + " tháng"
                : "Nợ từ " + muc + " tháng";
    }

    /** Hai nhóm nợ, tính trên mọi hộ còn nợ; không ai nợ thì ẩn. */
    private void hienTongHop() {
        daiSo.setVisible(!moiHoNo.isEmpty());
        hienNhom(NoDongService.SO_THANG_NO_TOI_THIEU, oNoLau, nhanNoLau,
                soNoLau);
        hienNhom(NO_MOI, oNoMoi, nhanNoMoi, soNoMoi);
    }

    private void hienNhom(int muc, ToggleButton oSo, Label nhan, Label so) {
        List<HoNoDong> cacHo = moiHoNo.stream()
                .filter(ho -> trongMuc(ho, muc)).toList();
        nhan.setText(tenMuc(muc) + ": " + cacHo.size() + " hộ");
        so.setText(SoTien.dinhDangDong(tongNo(cacHo)));
        oSo.setAccessibleText(nhan.getText() + ", " + so.getText());
    }

    /** Bấm một ô thì chỉ xem nhóm đó, bấm lại thì xem mọi hộ còn nợ. */
    private void chonMuc(int muc) {
        chonMucNo.setValue(chonMucNo.getValue() == muc ? 1 : muc);
    }

    /** Không hộ nào ở mức đang chọn thì chỉ sang mức thấp nhất. */
    private void goiYMucThap(int muc) {
        int soHo = danhSach.isEmpty() && muc != 1 ? moiHoNo.size() : 0;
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
                "Không có hộ " + tenMuc(chonMucNo.getValue())
                        .toLowerCase(Locale.ROOT) + ".", "hộ"));
        // Dấu tích chỉ hợp khi không hộ nào nợ, không phải khi tìm không ra.
        hinhTrong.setVisible(danhSach.isEmpty());
        theSoHo.setText("của " + ketQua.size() + " hộ");
        theTongNo.setText(SoTien.dinhDangDong(tongNo(ketQua)));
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
            bangKhoan.setPlaceholder(new Label("Hộ không còn khoản bắt buộc "
                    + "nào chưa nộp."));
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
                "Các hộ " + tenMuc(chonMucNo.getValue())
                        .toLowerCase(Locale.ROOT) + ", tính các tháng "
                        + "đã chốt",
                "Ngày lập: " + DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        .format(LocalDate.now())));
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
        List<String> cot = new ArrayList<>(List.of("STT", "Căn hộ",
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
