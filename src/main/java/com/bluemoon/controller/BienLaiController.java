package com.bluemoon.controller;

import com.bluemoon.dao.BienLaiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhieuThuDaoJdbc;
import com.bluemoon.model.BienLai;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.TimKiem;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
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
    private final BienLaiService bienLai = new BienLaiService(
            new BienLaiDaoJdbc());
    private final InBienLai inBienLai = new InBienLai(bienLai,
            this::hienLoi, this::daIn);

    private final PhieuThuService phieuThu = new PhieuThuService(
            new PhieuThuDaoJdbc());

    private final ObservableList<BienLai> cacPhieu =
            FXCollections.observableArrayList();

    private static final String CHUA_CO_PHIEU = "Chưa có phiếu thu nào. "
            + "Phiếu lập ở màn Thu phí sẽ hiện ở đây.";

    @FXML private TextField oTim;
    @FXML
    private Label nhanSoDong;
    @FXML private TableColumn<BienLai, String> cotNguoiThu;
    @FXML private TableView<BienLai> bangPhieu;
    @FXML private TableColumn<BienLai, String> cotSo;
    @FXML private TableColumn<BienLai, String> cotHo;
    @FXML private TableColumn<BienLai, String> cotNgay;
    @FXML private TableColumn<BienLai, String> cotTong;
    @FXML private TableColumn<BienLai, String> cotSoLanIn;
    @FXML private TableColumn<BienLai, String> cotTrangThai;
    @FXML private Button nutIn;
    @FXML private Button nutHuy;
    @FXML private Label ghiChuPhieu;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
        cotSo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().soBienLai()));
        cotHo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().maCanHo()));
        cotNgay.setCellValueFactory(c -> new SimpleStringProperty(
                NGAY_GIO.format(c.getValue().thoiDiem())));
        cotTong.setCellValueFactory(c -> new SimpleStringProperty(
                tien(c.getValue().tongTien())));
        cotSoLanIn.setCellValueFactory(c -> new SimpleStringProperty(
                Integer.toString(c.getValue().soLanIn())));
        cotTrangThai.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().daHuy() ? "Đã hủy" : "Còn hiệu lực"));
        bangPhieu.getSelectionModel().selectedItemProperty()
                .addListener((obs, cu, moi) -> chonPhieu(moi));
        NhanTrangThai.gan(cotTrangThai);
        cotNguoiThu.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().nguoiThu()));
        FilteredList<BienLai> daLoc = new FilteredList<>(cacPhieu);
        SortedList<BienLai> daXep = new SortedList<>(daLoc);
        daXep.comparatorProperty().bind(bangPhieu.comparatorProperty());
        bangPhieu.setItems(daXep);
        nhanSoDong.textProperty().bind(Bindings.createStringBinding(
                () -> GiaoDienChung.soDong(daLoc.size(), cacPhieu.size(),
                        "phiếu"), daLoc, cacPhieu));
        chonPhieu(null);
        Label trong = new Label(CHUA_CO_PHIEU);
        bangPhieu.setPlaceholder(trong);
        oTim.textProperty().addListener((obs, cu, moi) -> {
            daLoc.setPredicate(phieu -> khop(phieu, moi));
            trong.setText(GiaoDienChung.cauBangTrong(moi,
                    CHUA_CO_PHIEU, "phiếu"));
        });
        taiLai();
    }

    @FXML
    private void taiLai() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        try {
            BienLai chon = bangPhieu.getSelectionModel().getSelectedItem();
            cacPhieu.setAll(bienLai.danhSachMoiNhat());
            CotBang.daTai(bangPhieu);
            bangPhieu.getSelectionModel().clearSelection();
            if (chon != null) {
                CotBang.chonDong(bangPhieu, p -> p.id() == chon.id());
            }
        } catch (LoiCsdl | LoiKhongCoQuyen e) {
            cacPhieu.clear();
            CotBang.chuaTaiDuoc(bangPhieu);
            hienLoi(e.getMessage());
        }
    }

    /** Số biên lai hoặc mã căn hộ chứa từ khóa; rỗng thì hiện tất cả. */
    static boolean khop(BienLai phieu, String tuKhoa) {
        return TimKiem.khop(phieu.soBienLai(), tuKhoa)
                || TimKiem.khop(phieu.maCanHo(), tuKhoa);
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
            ghiChu = "Phiếu " + phieu.soBienLai() + " đã hủy. "
                    + moTaHuy(phieu);
        } else if (phieu != null) {
            Optional<String> lyDo = bienLai.lyDoKhongHuy(phieu);
            huyDuoc = lyDo.isEmpty();
            ghiChu = "Đang chọn phiếu " + phieu.soBienLai() + ". "
                    + (nutIn.isDisabled()
                            ? "Phiếu không thu tiền nên không có biên lai. "
                            : "")
                    + lyDo.map(s -> "Không hủy được: " + s).orElse("");
        }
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
        Label moTaPhieu = new Label(moTaPhieuHuy(phieu)
                + "\nÔ có dấu * là bắt buộc.");
        moTaPhieu.setWrapText(true);
        moTaPhieu.setMinHeight(Region.USE_PREF_SIZE);
        VBox noiDung = new VBox(8, moTaPhieu, nhanLyDo, oLyDo, loi);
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
