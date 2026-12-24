package com.bluemoon.controller;

import com.bluemoon.dao.BienLaiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhieuThuDaoJdbc;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.DongBienLai;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.TrangDuLieu;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.NhanTrangThai;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Màn hình Phiếu thu: xem, in biên lai (US-013), hủy phiếu (US-014). */
public class BienLaiController {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    /** Bảng hẹp hơn mức này thì bớt cột, xem {@link #cauHinhBang}. */
    private static final double BANG_HEP = 1040;

    /** Từ mức này đủ chỗ cho hình thức, ngày thu trên một dòng. */
    private static final double BANG_VUA = 850;

    /** Danh sách cạnh chi tiết: hình thức, ngày thu đọc ở chi tiết. */
    private static final double BANG_RAT_HEP = 700;

    /** Cửa sổ nhỏ nhất: "Đã hủy" ghi dưới số biên lai. */
    private static final double BANG_NHO = 500;

    /**
     * Bề rộng khi bảng hẹp: số biên lai, tổng tiền, hình thức, ngày, trạng
     * thái.
     */
    private static final double[] RONG_HEP = {170, 134, 74, 112, 158};

    private static final PseudoClass NHO =
            PseudoClass.getPseudoClass("nho");

    /** Như trên, cửa sổ nhỏ nhất: chỉ còn số biên lai, tổng tiền. */
    private static final double[] RONG_NHO = {168, 156, 74, 112, 158};

    /** Như trên, khi hình thức và ngày thu vừa đủ một dòng. */
    private static final double[] RONG_VUA = {166, 136, 128, 164, 150};

    private final BienLaiService bienLai;
    private final InBienLai inBienLai;
    private final PhieuThuService phieuThu;

    private static final String CHUA_CO_PHIEU = "Chưa có phiếu thu nào. "
            + "Phiếu lập ở màn Thu phí sẽ hiện ở đây.";
    static final String DA_HUY = "Đã hủy";
    static final String CON_HIEU_LUC = "Còn hiệu lực";

    /** Thứ tự lập phiếu, cũ trước; bảng có thể đang xếp theo cột khác. */
    private static final Comparator<BienLai> CU_TRUOC = Comparator
            .comparing(BienLai::thoiDiem).thenComparing(BienLai::id);

    @FXML private TextField oTim;
    @FXML private ComboBox<YearMonth> chonThang;
    @FXML private ComboBox<String> chonTrangThai;
    @FXML private ComboBox<HinhThucThanhToan> chonHinhThuc;
    @FXML private Label nhanSoDong;
    @FXML private Button nutXemThem;
    @FXML private Label bangTrong;
    @FXML private TableView<BienLai> bangPhieu;
    @FXML private TableColumn<BienLai, String> cotSo;
    @FXML private TableColumn<BienLai, String> cotHo;
    @FXML private TableColumn<BienLai, String> cotTong;
    @FXML private TableColumn<BienLai, String> cotHinhThuc;
    @FXML private TableColumn<BienLai, String> cotNgay;
    @FXML private TableColumn<BienLai, String> cotNguoiThu;
    @FXML private TableColumn<BienLai, String> cotSoLanIn;
    @FXML private TableColumn<BienLai, String> cotTrangThai;
    @FXML private ScrollPane cuonTrang;
    @FXML private ScrollPane khungChiTiet;
    @FXML private Label tieuDeChiTiet;
    @FXML private Label moTaPhieu;
    @FXML private Label tongPhieu;
    @FXML private Label moTaPhieuDaHuy;
    @FXML private TableView<DongBienLai> bangKhoan;
    @FXML private TableColumn<DongBienLai, String> cotKhoan;
    @FXML private TableColumn<DongBienLai, String> cotSoTien;
    @FXML private Button nutIn;
    @FXML private Button nutHuy;
    @FXML private Label ghiChuPhieu;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private Label nhanThangMoSan;

    /** Tháng do phần mềm mở sẵn; người dùng đã chọn tháng thì thôi. */
    private boolean tuMoThang = true;

    /** Đang đổi nhiều ô lọc cùng lúc thì chưa tải lại. */
    private boolean dangDat;

    /** Dùng các DAO JDBC mặc định. */
    public BienLaiController() {
        this(new BienLaiService(new BienLaiDaoJdbc()),
                new PhieuThuService(new PhieuThuDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param bienLai đọc và in biên lai
     * @param phieuThu hủy phiếu
     */
    BienLaiController(BienLaiService bienLai, PhieuThuService phieuThu) {
        this.bienLai = bienLai;
        this.phieuThu = phieuThu;
        this.inBienLai = new InBienLai(bienLai, this::hienLoi, this::daIn);
    }

    @FXML
    private void initialize() {
        for (Label nhan : List.of(thongBaoLoi, thongBaoThanhCong,
                moTaPhieuDaHuy, nhanThangMoSan)) {
            nhan.managedProperty().bind(nhan.visibleProperty());
        }
        nutXemThem.managedProperty().bind(nutXemThem.visibleProperty());
        khungChiTiet.managedProperty().bind(khungChiTiet.visibleProperty());
        cauHinhBang();
        chonThang.getItems().setAll(null, YearMonth.now());
        GiaoDienChung.mucTatCa(chonThang, "Tất cả các tháng",
                thang -> "Tháng " + THANG.format(thang));
        chonThang.setValue(YearMonth.now());
        chonTrangThai.getItems().setAll(null, CON_HIEU_LUC, DA_HUY);
        GiaoDienChung.mucTatCa(chonTrangThai, "Mọi trạng thái",
                chu -> chu);
        chonHinhThuc.getItems().add(null);
        chonHinhThuc.getItems().addAll(HinhThucThanhToan.values());
        GiaoDienChung.mucTatCa(chonHinhThuc, "Mọi hình thức",
                HinhThucThanhToan::getNhan);
        chonPhieu(null);
        chonThang.valueProperty().addListener((o, cu, moi) -> {
            if (!dangDat) {
                tuMoThang = false;
                nhanThangMoSan.setVisible(false);
            }
            loc();
        });
        chonTrangThai.valueProperty().addListener((o, cu, moi) -> loc());
        chonHinhThuc.valueProperty().addListener((o, cu, moi) -> loc());
        GiaoDienChung.khiNgungGo(oTim, this::loc);
        Optional<BienLai> moSan = DieuHuong.moSan(BienLai.class);
        moSan.ifPresent(phieu -> {
            dangDat = true;
            tuMoThang = false;
            chonThang.setValue(YearMonth.from(phieu.thoiDiem()));
            dangDat = false;
        });
        taiLai();
        moSan.ifPresent(this::moPhieu);
    }

    /** Chọn đúng phiếu bấm ở Trang chính, kể cả khi chưa tải tới. */
    private void moPhieu(BienLai phieu) {
        if (!CotBang.chonDong(bangPhieu, p -> p.id() == phieu.id())) {
            oTim.setText(phieu.soBienLai());
        }
    }

    private void cauHinhBang() {
        cotSo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().soBienLai()));
        cotHo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().maCanHo()));
        cotNgay.setCellValueFactory(c -> new SimpleStringProperty(
                NGAY_GIO.format(c.getValue().thoiDiem())));
        cotTong.setCellValueFactory(c -> new SimpleStringProperty(
                tien(c.getValue().tongTien())));
        cotHinhThuc.setCellValueFactory(c -> new SimpleStringProperty(
                hinhThuc(c.getValue())));
        cotSoLanIn.setCellValueFactory(c -> new SimpleStringProperty(
                Integer.toString(c.getValue().soLanIn())));
        cotTrangThai.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().daHuy() ? DA_HUY : CON_HIEU_LUC));
        NhanTrangThai.gan(cotTrangThai);
        cotNguoiThu.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().nguoiThu()));
        cotKhoan.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().moTa()));
        cotSoTien.setCellValueFactory(c -> new SimpleStringProperty(
                tien(c.getValue().soTien())));
        // Bảng hẹp: ngày giờ, hình thức xếp hai dòng; người thu và số lần
        // in xem ở khung chi tiết.
        bangKhoan.minHeightProperty().bind(bangKhoan.prefHeightProperty());
        CotBang.hienDuNoiDung(cotSo, phieu -> phieu.daHuy()
                && !cotTrangThai.isVisible() ? DA_HUY : null,
                phieu -> CotBang.NHAN_XAM);
        CotBang.hienDuNoiDung(cotNgay);
        CotBang.hienDuNoiDung(cotHinhThuc);
        List<TableColumn<BienLai, String>> cacCot = List.of(cotSo,
                cotTong, cotHinhThuc, cotNgay, cotTrangThai);
        // Cột đầu, cột cuối chừa thêm lề ở mép khung như CotBang.
        double[] rong = cacCot.stream().mapToDouble(cot ->
                cot.getPrefWidth() + (cot == cotSo || cot == cotTrangThai
                        ? CotBang.LE_MEP : 0)).toArray();
        bangPhieu.widthProperty().addListener((o, cu, moi) -> {
            boolean hep = moi.doubleValue() < BANG_HEP;
            cotNguoiThu.setVisible(!hep);
            cotSoLanIn.setVisible(!hep);
            boolean ratHep = moi.doubleValue() < BANG_RAT_HEP;
            cotHinhThuc.setVisible(!ratHep);
            cotNgay.setVisible(!ratHep);
            boolean nho = moi.doubleValue() < BANG_NHO;
            if (nho == cotTrangThai.isVisible()) {
                cotTrangThai.setVisible(!nho);
                bangPhieu.refresh();
                // Số phiếu và tổng tiền phải vừa một dòng.
                tongPhieu.pseudoClassStateChanged(NHO, nho);
                hienSoPhieu(bangPhieu.getSelectionModel()
                        .getSelectedItem());
            }
            double[] gon = nho ? RONG_NHO
                    : moi.doubleValue() < BANG_VUA ? RONG_HEP : RONG_VUA;
            for (int i = 0; i < cacCot.size(); i++) {
                cacCot.get(i).setPrefWidth(hep ? gon[i] : rong[i]);
            }
        });
        bangPhieu.getSelectionModel().selectedItemProperty()
                .addListener((obs, cu, moi) -> {
                    chonPhieu(moi);
                    if (moi != null && bangPhieu.isFocused()) {
                        Platform.runLater(() -> GiaoDienChung.cuonToi(
                                cuonTrang, khungChiTiet));
                    }
                });
    }

    private void hienSoPhieu(BienLai phieu) {
        if (phieu != null) {
            tieuDeChiTiet.setText((cotTrangThai.isVisible() ? "Phiếu " : "")
                    + phieu.soBienLai());
        }
    }

    private static String hinhThuc(BienLai phieu) {
        // Phiếu 0 đ không có hình thức thanh toán.
        return phieu.hinhThuc() == null ? "" : HinhThucThanhToan
                .valueOf(phieu.hinhThuc()).getNhan();
    }

    /** Đọc lại danh sách, giữ bộ lọc, số dòng và phiếu đang xem. */
    @FXML
    private void taiLai() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        try {
            YearMonth hienTai = YearMonth.now();
            YearMonth dangChon = tuMoThang ? bienLai.thangMoSan(hienTai)
                    : chonThang.getValue();
            List<YearMonth> cacThang = bienLai.cacThangChonDuoc(hienTai);
            String cau = tuMoThang ? cauThangMoSan(hienTai, dangChon) : "";
            nhanThangMoSan.setText(cau);
            nhanThangMoSan.setVisible(!cau.isEmpty());
            dangDat = true;
            GiaoDienChung.napMuc(chonThang, null, cacThang, dangChon);
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            khongTaiDuoc(e.getMessage());
            return;
        } finally {
            dangDat = false;
        }
        tai(Math.max(TrangDuLieu.SO_DONG, bangPhieu.getItems().size()));
    }

    /** Bộ lọc đổi: xem lại từ phiếu mới nhất. */
    private void loc() {
        if (!dangDat) {
            thongBaoLoi.setVisible(false);
            thongBaoThanhCong.setVisible(false);
            tai(TrangDuLieu.SO_DONG);
        }
    }

    private void tai(int soDong) {
        try {
            TrangDuLieu<BienLai> trang = bienLai.tim(boLoc(), null, soDong);
            CotBang.daTai(bangPhieu);
            bangTrong.setText(cauBangTrong(boLoc()));
            CotBang.napGiuCho(bangPhieu, trang.cacDong(), BienLai::id);
            CotBang.chonDongDau(bangPhieu);
            hienSoDong(trang.tong());
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            khongTaiDuoc(e.getMessage());
        }
    }

    private void khongTaiDuoc(String cau) {
        bangPhieu.getItems().clear();
        nhanSoDong.setText("");
        nutXemThem.setVisible(false);
        CotBang.chuaTaiDuoc(bangPhieu);
        hienLoi(cau);
    }

    /** Lấy tiếp các phiếu cũ hơn, giữ nguyên chỗ đang xem. */
    @FXML
    private void xemThem() {
        List<BienLai> dangCo = bangPhieu.getItems();
        if (dangCo.isEmpty()) {
            return;
        }
        try {
            int cuNhat = dangCo.stream().min(CU_TRUOC).orElseThrow().id();
            TrangDuLieu<BienLai> trang = bienLai.tim(boLoc(), cuNhat,
                    TrangDuLieu.SO_DONG);
            thongBaoLoi.setVisible(false);
            dangCo.addAll(trang.cacDong());
            hienSoDong(trang.tong());
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            // Giữ các phiếu đã tải, chỉ báo phần sau chưa lấy được.
            hienLoi(e.getMessage());
        }
    }

    private LocPhieuThu boLoc() {
        String trangThai = chonTrangThai.getValue();
        return new LocPhieuThu(chonThang.getValue(),
                trangThai == null ? null : DA_HUY.equals(trangThai),
                chonHinhThuc.getValue(), oTim.getText());
    }

    private void hienSoDong(int tong) {
        int dangHien = bangPhieu.getItems().size();
        nhanSoDong.setText(GiaoDienChung.soDong(dangHien, tong, "phiếu"));
        nutXemThem.setVisible(dangHien < tong);
    }

    /**
     * Câu nói vì sao màn không mở ở tháng này.
     *
     * @param hienTai tháng hiện tại
     * @param dangXem tháng được mở sẵn
     * @return câu báo, rỗng khi đang xem đúng tháng này
     */
    static String cauThangMoSan(YearMonth hienTai, YearMonth dangXem) {
        return hienTai.equals(dangXem) ? "" : "Tháng "
                + THANG.format(hienTai) + " chưa có phiếu, đang xem tháng "
                + THANG.format(dangXem) + ".";
    }

    /**
     * Câu trong bảng trống: chưa có phiếu nào, tháng chưa có phiếu, hoặc
     * không phiếu nào khớp bộ lọc.
     *
     * @param loc bộ lọc đang dùng
     * @return câu báo
     */
    static String cauBangTrong(LocPhieuThu loc) {
        boolean chiLocThang = loc.daHuy() == null && loc.hinhThuc() == null;
        if (loc.tuKhoa() != null && !loc.tuKhoa().isBlank()
                || !chiLocThang) {
            return "Không có phiếu nào khớp bộ lọc. Chọn “Tất cả các "
                    + "tháng” hoặc bỏ bớt điều kiện.";
        }
        return loc.thang() == null ? CHUA_CO_PHIEU
                : "Tháng " + THANG.format(loc.thang()) + " chưa có phiếu "
                        + "thu nào. Phiếu lập ở màn Thu phí sẽ hiện ở đây.";
    }

    /** Hiện người nộp, các khoản và ai đã hủy phiếu đang chọn. */
    private void hienChiTiet(BienLai phieu) {
        khungChiTiet.setVisible(phieu != null);
        if (phieu == null) {
            return;
        }
        hienSoPhieu(phieu);
        tongPhieu.setText(tien(phieu.tongTien()));
        moTaPhieu.setText("Thu lúc " + NGAY_GIO.format(phieu.thoiDiem())
                + ". " + moTaChiTiet(phieu));
        moTaPhieuDaHuy.setVisible(phieu.daHuy());
        moTaPhieuDaHuy.setText(phieu.daHuy()
                ? "Phiếu đã hủy. " + moTaHuy(phieu) : "");
        try {
            CotBang.daTai(bangKhoan);
            bangKhoan.getItems().setAll(bienLai.tim(phieu.id())
                    .map(BienLai::cacKhoan).orElse(List.of()));
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            bangKhoan.getItems().clear();
            CotBang.chuaTaiDuoc(bangKhoan);
            hienLoi(e.getMessage());
        }
    }

    /**
     * Căn hộ, chủ hộ, người nộp, hình thức và ghi chú của một phiếu.
     *
     * @param phieu phiếu đang chọn
     * @return câu mô tả
     */
    static String moTaChiTiet(BienLai phieu) {
        String chuHo = phieu.tenChuHo() == null ? ""
                : ", chủ hộ " + phieu.tenChuHo();
        String nguoiNop = phieu.nguoiNop() == null
                || phieu.nguoiNop().isBlank() ? "không ghi"
                        : phieu.nguoiNop();
        String cach = hinhThuc(phieu);
        return "Căn hộ " + phieu.maCanHo() + chuHo + ". Người nộp: "
                + nguoiNop + ". Người thu: " + phieu.nguoiThu() + ". "
                + (cach.isEmpty() ? "Phiếu không thu tiền."
                        : cach + ", tổng " + tien(phieu.tongTien())
                                + ". Đã in " + phieu.soLanIn() + " lần.")
                + (phieu.ghiChu() == null || phieu.ghiChu().isBlank() ? ""
                        : " Ghi chú: " + phieu.ghiChu());
    }

    /**
     * Bật nút theo phiếu đang chọn; dưới bảng ghi ai đã hủy, hoặc vì sao
     * không hủy được.
     */
    private void chonPhieu(BienLai phieu) {
        nutIn.setDisable(phieu == null
                || !BienLaiService.coBienLai(phieu.tongTien()));
        String ghiChu = "Chọn một phiếu trong danh sách để xem, in biên lai "
                + "hoặc hủy.";
        boolean huyDuoc = false;
        if (phieu != null && phieu.daHuy()) {
            ghiChu = "Phiếu " + phieu.soBienLai() + " đã hủy, chỉ xem và "
                    + "in lại được.";
        } else if (phieu != null) {
            Optional<String> lyDo = bienLai.lyDoKhongHuy(phieu);
            huyDuoc = lyDo.isEmpty();
            ghiChu = "Đang chọn phiếu " + phieu.soBienLai() + ". "
                    + (nutIn.isDisabled()
                            ? "Phiếu không thu tiền nên không có biên lai. "
                            : "")
                    + lyDo.map(s -> "Không hủy được: " + s).orElse("");
        }
        hienChiTiet(phieu);
        nutHuy.setDisable(!huyDuoc);
        ghiChuPhieu.setText(ghiChu);
    }

    static String moTaHuy(BienLai phieu) {
        return "Người hủy: " + phieu.nguoiHuy() + ", lúc "
                + NGAY_GIO.format(phieu.thoiDiemHuy()) + ". Lý do: "
                + phieu.lyDoHuy();
    }

    /** Phiếu sắp hủy, ghi trong hộp nhập lý do để đối chiếu với giấy. */
    static String moTaPhieuHuy(BienLai phieu) {
        return "Phiếu " + phieu.soBienLai() + " của căn hộ " + phieu.maCanHo()
                + "\nSố tiền: " + tien(phieu.tongTien());
    }

    /** Hỏi lý do, hỏi xác nhận rồi hủy phiếu đang chọn (US-014). */
    @FXML
    private void huyPhieu() {
        BienLai chon = bangPhieu.getSelectionModel().getSelectedItem();
        if (chon == null || chon.daHuy()) {
            return;
        }
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        Optional<String> lyDo = hoiLyDo(chon);
        if (lyDo.isEmpty() || !HopThoai.xacNhan(
                "Hủy phiếu " + chon.soBienLai() + "?",
                "Phiếu của hộ " + chon.maCanHo() + ", số tiền "
                + tien(chon.tongTien()) + ". Các khoản thu trong phiếu trở "
                + "lại chưa đóng, tiền đóng góp trong phiếu không còn được "
                + "tính. Phiếu vẫn được lưu và không khôi phục lại được.",
                "Hủy phiếu", "Không hủy")) {
            return;
        }
        try {
            String so = phieuThu.huyPhieu(chon.id(), lyDo.get());
            taiLai();
            thongBaoThanhCong.setText("Đã hủy phiếu " + so + " của hộ "
                    + chon.maCanHo() + ", số tiền " + tien(chon.tongTien())
                    + ".");
            thongBaoThanhCong.setVisible(true);
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            // Phiếu có thể vừa đổi ở máy khác: nạp lại rồi mới báo.
            taiLai();
            hienLoi(e.getMessage());
        }
    }

    private Optional<String> hoiLyDo(BienLai phieu) {
        ButtonType tiepTuc = new ButtonType("Tiếp tục",
                ButtonBar.ButtonData.OK_DONE);
        ButtonType dong = new ButtonType("Đóng",
                ButtonBar.ButtonData.CANCEL_CLOSE);
        Dialog<String> hopThoai = new Dialog<>();
        hopThoai.setTitle("Hủy phiếu " + phieu.soBienLai());
        hopThoai.getDialogPane().getButtonTypes().setAll(tiepTuc, dong);
        TextArea oLyDo = new TextArea();
        oLyDo.setId("oLyDo");
        oLyDo.setWrapText(true);
        oLyDo.setPrefRowCount(3);
        GiaoDienChung.tabRaKhoiO(oLyDo);
        Label loi = new Label();
        loi.getStyleClass().add("thong-bao-loi");
        loi.setWrapText(true);
        loi.setMinHeight(Region.USE_PREF_SIZE);
        loi.managedProperty().bind(loi.textProperty().isNotEmpty());
        Label nhanLyDo = new Label("Lý do hủy *");
        nhanLyDo.getStyleClass().add("nhan-truong");
        VBox khoiLyDo = new VBox(nhanLyDo, oLyDo, loi);
        khoiLyDo.getStyleClass().add("o-form");
        VBox noiDung = new VBox(HopThoai.phanDau("Hủy phiếu thu",
                moTaPhieuHuy(phieu)), khoiLyDo);
        noiDung.getStyleClass().add("noi-dung");
        noiDung.setPrefWidth(500);
        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(noiDung);
        Button nutTiepTuc = (Button) hopThoai.getDialogPane()
                .lookupButton(tiepTuc);
        nutTiepTuc.getStyleClass().add("nut-chinh");
        nutTiepTuc.addEventFilter(ActionEvent.ACTION, suKien -> {
            try {
                PhieuThuService.kiemTraLyDo(oLyDo.getText());
            } catch (LoiNghiepVu e) {
                loi.setText(e.getMessage());
                hopThoai.getDialogPane().getScene().getWindow().sizeToScene();
                oLyDo.requestFocus();
                suKien.consume();
            }
        });
        // JavaFX đặt tiêu điểm vào nút mặc định sau khi hiện: chờ một nhịp.
        hopThoai.setOnShown(suKien -> Platform.runLater(
                oLyDo::requestFocus));
        hopThoai.setResultConverter(nut -> nut == tiepTuc
                ? oLyDo.getText() : null);
        return hopThoai.showAndWait();
    }

    /** Mở hộp xem trước của phiếu đang chọn. */
    @FXML
    private void xemTruocVaIn() {
        BienLai chon = bangPhieu.getSelectionModel().getSelectedItem();
        if (chon != null) {
            inBienLai.xemTruoc(chon.id(), bangPhieu.getScene().getWindow());
        }
    }

    /** Nạp lại số lần in rồi báo đã in. */
    private void daIn(String cau) {
        taiLai();
        thongBaoThanhCong.setText(cau);
        thongBaoThanhCong.setVisible(true);
    }

    private void hienLoi(String noiDung) {
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(noiDung);
        thongBaoLoi.setVisible(true);
    }

    private static String tien(BigDecimal soTien) {
        return NumberFormat.getIntegerInstance(VI).format(soTien) + " đ";
    }
}
