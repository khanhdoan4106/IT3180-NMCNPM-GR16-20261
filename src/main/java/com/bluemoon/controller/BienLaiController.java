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
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.NhanHinh;
import com.bluemoon.util.NhanTrangThai;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Màn hình Phiếu thu: xem, in biên lai (US-013), hủy phiếu (US-014). */
public class BienLaiController {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");

    /** Bảng rộng từ mức này thì đủ chỗ cho cột Hình thức. */
    private static final double DU_HINH_THUC = 540;

    /** Từ mức này thì thêm cột Trạng thái. */
    private static final double DU_TRANG_THAI = 740;

    /** Từ mức này thì thêm cột Người thu. */
    private static final double DU_NGUOI_THU = 890;

    private static final PseudoClass NHO =
            PseudoClass.getPseudoClass("nho");

    private final BienLaiService bienLai;
    private final InBienLai inBienLai;
    private final PhieuThuService phieuThu;

    private static final String CHUA_CO_PHIEU = "Chưa có phiếu thu nào. Phiếu "
            + "lập ở màn “Thu phí” sẽ hiện ở đây.";
    private static final String CHUA_CHON =
            "Chọn một phiếu trong bảng để tiếp tục.";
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
    @FXML private TableColumn<BienLai, String> cotNguoiThu;
    @FXML private TableColumn<BienLai, String> cotTrangThai;
    @FXML private ScrollPane cuonTrang;
    @FXML private ScrollPane khungChiTiet;
    @FXML private Label tieuDeChiTiet;
    @FXML private GridPane luoiChiTiet;
    @FXML private Label tongPhieu;
    @FXML private Label moTaPhieuDaHuy;
    @FXML private TableView<DongBienLai> bangKhoan;
    @FXML private TableColumn<DongBienLai, String> cotKhoan;
    @FXML private TableColumn<DongBienLai, String> cotSoTien;
    @FXML private Button nutIn;
    @FXML private Button nutHuy;
    @FXML private KhungNut khungIn;
    @FXML private KhungNut khungHuy;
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
        cotTong.setCellValueFactory(c -> new SimpleStringProperty(
                tien(c.getValue().tongTien())));
        cotHinhThuc.setCellValueFactory(c -> new SimpleStringProperty(
                hinhThuc(c.getValue())));
        cotTrangThai.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().daHuy() ? DA_HUY : CON_HIEU_LUC));
        NhanTrangThai.gan(cotTrangThai);
        cotNguoiThu.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().nguoiThu()));
        cotKhoan.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().moTa()));
        cotSoTien.setCellValueFactory(c -> new SimpleStringProperty(
                tien(c.getValue().soTien())));
        // Giờ thu ghi dưới số biên lai; số biên lai tăng theo giờ thu nên
        // xếp theo cột này là xếp theo giờ. Bảng hẹp bớt các cột đã có ở
        // khung chi tiết, phiếu hủy thì ghi luôn dưới số.
        bangKhoan.minHeightProperty().bind(bangKhoan.prefHeightProperty());
        CotBang.haiDong(cotSo, phieu -> (phieu.daHuy()
                && !cotTrangThai.isVisible() ? DA_HUY + ", " : "")
                + NGAY_GIO.format(phieu.thoiDiem()));
        // Đổi số cột thì dòng phụ hiện hoặc ẩn theo ở mọi dòng.
        cotTrangThai.visibleProperty().addListener(o -> bangPhieu.refresh());
        NhanHinh.gan(cotHinhThuc);
        bangPhieu.widthProperty().addListener((o, cu, moi) -> {
            double rong = moi.doubleValue();
            boolean nho = rong < DU_HINH_THUC;
            cotHinhThuc.setVisible(!nho);
            cotNguoiThu.setVisible(rong >= DU_NGUOI_THU);
            if (rong >= DU_TRANG_THAI != cotTrangThai.isVisible()) {
                cotTrangThai.setVisible(rong >= DU_TRANG_THAI);
                bangPhieu.refresh();
            }
            // Số phiếu và tổng tiền phải vừa một dòng.
            tongPhieu.pseudoClassStateChanged(NHO, nho);
            hienSoPhieu(bangPhieu.getSelectionModel().getSelectedItem());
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
            tieuDeChiTiet.setText((cotHinhThuc.isVisible() ? "Phiếu " : "")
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
            return "Không tìm thấy phiếu phù hợp. Chọn “Tất cả các tháng” hoặc "
                    + "bỏ bớt điều kiện lọc.";
        }
        return loc.thang() == null ? CHUA_CO_PHIEU
                : "Tháng " + THANG.format(loc.thang()) + " chưa có phiếu thu "
                + "nào. Phiếu lập ở màn “Thu phí” sẽ hiện ở đây.";
    }

    /** Hiện người nộp, các khoản và ai đã hủy phiếu đang chọn. */
    private void hienChiTiet(BienLai phieu) {
        khungChiTiet.setVisible(phieu != null);
        if (phieu == null) {
            return;
        }
        hienSoPhieu(phieu);
        tongPhieu.setText(tien(phieu.tongTien()));
        hienLuoiChiTiet(phieu);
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

    private void hienLuoiChiTiet(BienLai phieu) {
        luoiChiTiet.getChildren().clear();
        int o = 0;
        for (Map.Entry<String, String> muc : chiTiet(phieu).entrySet()) {
            Label ten = new Label(muc.getKey());
            ten.getStyleClass().add("chu-phu");
            Label giaTri = "Hình thức".equals(muc.getKey())
                    ? NhanHinh.tao(muc.getValue())
                    : new Label(muc.getValue());
            giaTri.getStyleClass().add("gia-tri-chi-xem");
            giaTri.setWrapText(true);
            giaTri.setMinHeight(Region.USE_PREF_SIZE);
            VBox khoi = new VBox(ten, giaTri);
            boolean caHang = "Ghi chú".equals(muc.getKey());
            luoiChiTiet.add(khoi, o % 2, o / 2, caHang ? 2 : 1, 1);
            o++;
        }
    }

    /**
     * Các ô thông tin của một phiếu, đọc theo hàng, mỗi hàng hai ô.
     *
     * @param phieu phiếu đang chọn
     * @return tên ô và giá trị; ghi chú chỉ có khi phiếu có ghi chú
     */
    static Map<String, String> chiTiet(BienLai phieu) {
        Map<String, String> muc = new LinkedHashMap<>();
        muc.put("Căn hộ", phieu.maCanHo());
        muc.put("Chủ hộ", phieu.tenChuHo());
        muc.put("Người nộp", phieu.nguoiNop());
        muc.put("Người thu", phieu.nguoiThu());
        muc.put("Thu lúc", NGAY_GIO.format(phieu.thoiDiem()));
        muc.put("Hình thức", hinhThuc(phieu).isEmpty()
                ? "Không thu tiền" : hinhThuc(phieu));
        muc.put("Số lần in", Integer.toString(phieu.soLanIn()));
        muc.replaceAll((ten, giaTri) -> giaTri == null || giaTri.isBlank()
                ? "Không ghi" : giaTri);
        if (phieu.ghiChu() != null && !phieu.ghiChu().isBlank()) {
            muc.put("Ghi chú", phieu.ghiChu());
        }
        return muc;
    }

    /** Bật nút theo phiếu đang chọn; nút tắt thì rê vào thấy vì sao. */
    private void chonPhieu(BienLai phieu) {
        nutIn.setDisable(phieu == null
                || !BienLaiService.coBienLai(phieu.tongTien()));
        khungIn.setNhac(phieu == null ? CHUA_CHON
                : "Phiếu không thu tiền nên không có biên lai.");
        Optional<String> khongHuy = phieu == null ? Optional.of(CHUA_CHON)
                : phieu.daHuy() ? Optional.of("Phiếu này đã hủy.")
                : bienLai.lyDoKhongHuy(phieu);
        nutHuy.setDisable(khongHuy.isPresent());
        khungHuy.setNhac(khongHuy.orElse(""));
        hienChiTiet(phieu);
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
        try {
            String noiDung = noiDungHoiHuy(chon, bienLai.tim(chon.id())
                    .map(BienLai::cacKhoan).orElse(List.of()));
            Optional<String> lyDo = hoiLyDo(chon);
            if (lyDo.isEmpty() || !HopThoai.xacNhan(
                    "Hủy phiếu " + chon.soBienLai() + "?", noiDung,
                    "Hủy phiếu", "Không hủy")) {
                return;
            }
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

    /**
     * Hậu quả của việc hủy phiếu. Chỉ khoản phải nộp trở lại chưa nộp, nên
     * số tiền không gộp phần đóng góp.
     *
     * @param phieu phiếu sắp hủy
     * @param cacKhoan các khoản trong phiếu
     * @return câu hiện dưới câu hỏi
     */
    static String noiDungHoiHuy(BienLai phieu, List<DongBienLai> cacKhoan) {
        List<DongBienLai> phaiNop = cacKhoan.stream()
                .filter(k -> k.thang() != null).toList();
        String cau = phaiNop.isEmpty() ? "Phần đóng góp trong phiếu của hộ "
                + phieu.maCanHo() + ", số tiền " + tien(phieu.tongTien())
                + ", sẽ không còn được tính."
                : "Các khoản trong phiếu của hộ " + phieu.maCanHo()
                + ", số tiền " + tien(phaiNop.stream()
                        .map(DongBienLai::soTien)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                + ", sẽ trở lại trạng thái chưa nộp."
                + (phaiNop.size() == cacKhoan.size() ? ""
                        : " Phần đóng góp trong phiếu không còn được tính.");
        return cau + " Phiếu vẫn được lưu với trạng thái “Đã hủy” và không "
                + "thể khôi phục.";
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
