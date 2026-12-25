package com.bluemoon.controller;

import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.ThuHoDaoJdbc;
import com.bluemoon.model.DongTepThuHo;
import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.model.KyThuHo;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.ThuHoService.KetQuaXemTruoc;
import com.bluemoon.service.ThuHoService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DocCsvThuHo;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.NhanLoc;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.ThanhBuoc;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/**
 * Điều khiển màn hình Nhập thu hộ từ tệp CSV ({@code nhap-thu-ho.fxml},
 * US-025 phần 1: AC-110 – AC-113, AC-116).
 */
public class NhapThuHoController {

    private static final PseudoClass DANG_KEO =
            PseudoClass.getPseudoClass("dang-keo");

    private static final DateTimeFormatter KY =
            DateTimeFormatter.ofPattern("MM/yyyy");

    private static final PseudoClass GON =
            PseudoClass.getPseudoClass("gon");

    /** Bước đang làm trên thanh bước. */
    private static final int BUOC_CHON_TEP = 1;
    private static final int BUOC_KIEM_TRA = 2;
    private static final int BUOC_NHAP = 3;
    private static final int DA_XONG = 4;

    /** Vị trí nhãn lọc. */
    private static final int LOC_HOP_LE = 1;
    private static final int LOC_CO_LOI = 2;

    private final ThuHoService service;

    @FXML private VBox khung;
    @FXML private ThanhBuoc thanhBuoc;
    @FXML private VBox vungChonTep;
    @FXML private VBox khungTha;
    @FXML private StackPane hinhTaiTep;
    @FXML private Button nutChonTep;
    @FXML private Button nutDocLai;
    @FXML private Label thongBaoLoi;

    @FXML private VBox vungDaNhap;
    @FXML private Label nhanSoKy;
    @FXML private TableView<KyThuHo> bangDaNhap;
    @FXML private TableColumn<KyThuHo, String> cotKy;
    @FXML private TableColumn<KyThuHo, String> cotDichVu;
    @FXML private TableColumn<KyThuHo, String> cotSoHo;
    @FXML private TableColumn<KyThuHo, String> cotTong;
    @FXML private TableColumn<KyThuHo, String> cotDaThu;

    @FXML private VBox vungKiemTra;
    @FXML private Label lblTenTep;
    @FXML private Label lblTomTat;
    @FXML private Button nutKiemTraLai;
    @FXML private NhanLoc nhanLoc;

    @FXML private HBox thanhKet;
    @FXML private VBox khoiTong;
    @FXML private Label lblTongTien;
    @FXML private Label thongBaoCanhBao;
    @FXML private Label thongBaoLoiNhap;
    @FXML private Label thongBaoThanhCong;
    @FXML private Button nutNhap;

    @FXML private TableView<DongTepThuHo> bangXemTruoc;
    @FXML private TableColumn<DongTepThuHo, String> cotDong;
    @FXML private TableColumn<DongTepThuHo, String> cotCanHo;
    @FXML private TableColumn<DongTepThuHo, String> cotDichVuKy;
    @FXML private TableColumn<DongTepThuHo, String> cotSoTien;
    @FXML private TableColumn<DongTepThuHo, String> cotKetQua;
    @FXML private TableColumn<DongTepThuHo, String> cotChiTietLoi;

    private Path tepDaChon;
    private KetQuaXemTruoc xemTruocHienTai;
    private List<DongTepThuHo> cacDong = List.of();

    /** Khởi tạo controller với các DAO mặc định. */
    public NhapThuHoController() {
        this(new ThuHoService(new HoGiaDinhDaoJdbc(), new DotThuDaoJdbc(),
                new ThuHoDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param service nghiệp vụ nhập thu hộ
     */
    public NhapThuHoController(ThuHoService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        for (Node khoi : new Node[] {thongBaoLoi, nutDocLai, vungChonTep,
            vungKiemTra, thanhKet, khoiTong, thongBaoCanhBao,
            thongBaoLoiNhap, thongBaoThanhCong}) {
            khoi.managedProperty().bind(khoi.visibleProperty());
        }
        vungChonTep.visibleProperty().bind(
                vungKiemTra.visibleProperty().not());
        thanhKet.visibleProperty().bind(vungKiemTra.visibleProperty());
        // Chưa có tệp thì khung cao hết cỡ để thả tệp vào đâu cũng được.
        khung.maxHeightProperty().bind(Bindings
                .when(vungKiemTra.visibleProperty()
                        .or(vungDaNhap.visibleProperty()))
                .then(Region.USE_PREF_SIZE).otherwise(Double.MAX_VALUE));
        nhanLoc.dangChonProperty().addListener((o, cu, moi) -> loc());
        cauHinhBang();
        cauHinhBangDaNhap();
        nhanTepTha();
        docCacKy();
    }

    private void cauHinhBangDaNhap() {
        cotKy.setCellValueFactory(d -> new SimpleStringProperty(
                KY.format(d.getValue().ky())));
        cotDichVu.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenKhoan()));
        cotSoHo.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().soHo())));
        cotTong.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tongTien())));
        cotDaThu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().daThu())));
        vungDaNhap.managedProperty().bind(vungDaNhap.visibleProperty());
        vungDaNhap.visibleProperty().bind(vungKiemTra.visibleProperty().not()
                .and(Bindings.isNotEmpty(bangDaNhap.getItems())));
        hinhTaiTep.managedProperty().bind(hinhTaiTep.visibleProperty());
        hinhTaiTep.visibleProperty().bind(
                Bindings.isEmpty(bangDaNhap.getItems()));
        hinhTaiTep.visibleProperty().addListener((o, cu, trong) -> {
            vungChonTep.pseudoClassStateChanged(GON, !trong);
            VBox.setVgrow(vungChonTep,
                    trong ? Priority.ALWAYS : Priority.NEVER);
        });
    }

    /** Đọc các kỳ đã nhập; chưa có kỳ nào thì bảng tự ẩn. */
    private void docCacKy() {
        try {
            bangDaNhap.getItems().setAll(service.cacKyDaNhap());
            nhanSoKy.setText(demThang(bangDaNhap.getItems()));
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bangDaNhap.getItems().clear();
            hien(thongBaoLoi, loi.getMessage());
        }
    }

    /**
     * Số tháng đã nhập; mỗi dòng là một khoản của một tháng nên tháng có
     * nhiều khoản thì ghi thêm số khoản, khớp với số dòng của bảng.
     */
    static String demThang(List<KyThuHo> cacDong) {
        long soThang = cacDong.stream().map(KyThuHo::ky).distinct()
                .count();
        return soThang + " tháng" + (soThang == cacDong.size() ? ""
                : ", " + cacDong.size() + " khoản");
    }

    /** Kéo một tệp CSV thả vào khung cũng như bấm nút chọn tệp. */
    private void nhanTepTha() {
        khung.setOnDragOver(suKien -> {
            if (tepTha(suKien.getDragboard()) != null) {
                suKien.acceptTransferModes(TransferMode.COPY);
                khungTha.pseudoClassStateChanged(DANG_KEO, true);
            }
            suKien.consume();
        });
        khung.setOnDragExited(suKien ->
                khungTha.pseudoClassStateChanged(DANG_KEO, false));
        khung.setOnDragDropped(suKien -> {
            Path tep = tepTha(suKien.getDragboard());
            suKien.setDropCompleted(tep != null);
            suKien.consume();
            if (tep != null) {
                nhanTep(tep);
            }
        });
    }

    private static Path tepTha(Dragboard bang) {
        return bang.hasFiles() ? tepCsv(bang.getFiles()) : null;
    }

    /**
     * Tệp nhận được khi kéo thả: đúng một tệp có đuôi .csv.
     *
     * @param cacTep các tệp đang kéo
     * @return tệp CSV, {@code null} khi không nhận
     */
    static Path tepCsv(List<File> cacTep) {
        return cacTep.size() == 1 && cacTep.get(0).getName()
                .toLowerCase(Locale.ROOT).endsWith(".csv")
                ? cacTep.get(0).toPath() : null;
    }

    @FXML
    private void chonTep() {
        FileChooser hopChon = hopTep("Chọn tệp CSV thu hộ");
        File tep = hopChon.showOpenDialog(khung.getScene().getWindow());
        if (tep != null) {
            nhanTep(tep.toPath());
        }
    }

    private void nhanTep(Path tep) {
        tepDaChon = tep;
        taiVaKiemTra(tep);
    }

    private static FileChooser hopTep(String tieuDe) {
        FileChooser hop = new FileChooser();
        hop.setTitle(tieuDe);
        hop.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Tệp CSV (*.csv)", "*.csv"));
        return hop;
    }

    /** Lưu một tệp CSV đúng định dạng để người dùng điền tiếp. */
    @FXML
    private void luuTepMau() {
        FileChooser hopLuu = hopTep("Lưu tệp mẫu");
        hopLuu.setInitialFileName("mau-thu-ho.csv");
        File tep = hopLuu.showSaveDialog(khung.getScene().getWindow());
        if (tep == null) {
            return;
        }
        try {
            Files.writeString(tep.toPath(),
                    DocCsvThuHo.tepMau(YearMonth.now()));
            HopThoai.baoDaLuuTep("Đã lưu tệp mẫu", tep.toPath());
        } catch (IOException loi) {
            HopThoai.baoLoi("Không thể lưu tệp",
                    "Không lưu được tệp mẫu. Hãy đóng tệp nếu đang mở rồi "
                            + "thử lại.");
        }
    }

    @FXML
    private void kiemTraLai() {
        if (tepDaChon != null) {
            taiVaKiemTra(tepDaChon);
        }
    }

    @FXML
    private void boTep() {
        tepDaChon = null;
        veChonTep();
        docCacKy();
    }

    private void veChonTep() {
        xemTruocHienTai = null;
        cacDong = List.of();
        bangXemTruoc.getItems().clear();
        anThongBao();
        nutDocLai.setVisible(tepDaChon != null);
        vungKiemTra.setVisible(false);
        thanhBuoc.setDangLam(BUOC_CHON_TEP);
    }

    @FXML
    private void nhapThuHo() {
        anThongBao();
        if (xemTruocHienTai == null) {
            hien(thongBaoLoiNhap,
                    "Vui lòng chọn tệp CSV hợp lệ trước khi nhập.");
            return;
        }
        try {
            KetQuaNhapThuHo kq = service.nhap(xemTruocHienTai);
            xemTruocHienTai = null;
            nutNhap.setDisable(true);
            nutKiemTraLai.setDisable(true);
            khoiTong.setVisible(false);
            thanhBuoc.setDangLam(DA_XONG);
            hien(thongBaoThanhCong, "Đã nhập " + kq.soKhoan()
                    + " khoản thu hộ, tổng "
                    + SoTien.dinhDangDong(kq.tongTien())
                    + ". Các dòng ở trên đã có trong công nợ.");
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl loi) {
            hien(thongBaoLoiNhap, loi.getMessage());
        }
    }

    private void taiVaKiemTra(Path tep) {
        anThongBao();
        try {
            KetQuaXemTruoc kq = service.xemTruoc(tep);
            boolean duoc = kq.nhapDuoc();
            xemTruocHienTai = kq;
            cacDong = kq.cacDong();
            lblTenTep.setText(tep.getFileName().toString());
            lblTomTat.setText(tomTat(kq));
            lblTongTien.setText(SoTien.dinhDangDong(kq.tongTienHopLe()));
            khoiTong.setVisible(duoc);
            nhanLoc.datSo(cacDong.size(), kq.soDongHopLe(), kq.soDongLoi());
            nhanLoc.setDangChon(0);
            loc();
            nutNhap.setDisable(!duoc);
            nutKiemTraLai.setDisable(false);
            vungKiemTra.setVisible(true);
            thanhBuoc.setDangLam(duoc ? BUOC_NHAP : BUOC_KIEM_TRA);
            if (!duoc) {
                hien(thongBaoCanhBao, cauCanhBaoDongSai(cacDong));
            }
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl loi) {
            veChonTep();
            hien(thongBaoLoi, loi.getMessage());
        }
    }

    private void loc() {
        int chon = nhanLoc.getDangChon();
        bangXemTruoc.getItems().setAll(cacDong.stream()
                .filter(d -> chon != LOC_HOP_LE || d.hopLe())
                .filter(d -> chon != LOC_CO_LOI || !d.hopLe()).toList());
    }

    private void cauHinhBang() {
        cotDong.setCellValueFactory(
                d -> new SimpleStringProperty(
                        String.valueOf(d.getValue().soDong())));
        cotCanHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().maCanHo()));
        cotDichVuKy.setCellValueFactory(d -> new SimpleStringProperty(
                dichVuVaKy(d.getValue().loaiDichVu(), d.getValue().ky())));
        cotSoTien.setCellValueFactory(
                d -> new SimpleStringProperty(
                        dinhDangSoTienHienThi(d.getValue())));
        cotKetQua.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().hopLe() ? "Hợp lệ" : "Lỗi"));
        NhanTrangThai.gan(cotKetQua);
        cotChiTietLoi.setCellValueFactory(
                d -> new SimpleStringProperty(
                        String.join("; ", d.getValue().loi())));
        // Hẹp thì xuống dòng: dịch vụ ở trên, kỳ ở dưới.
        CotBang.hienDuNoiDung(cotDichVuKy);
    }

    /**
     * Dịch vụ và kỳ ghi chung một cột để cột Chi tiết lỗi đủ rộng ở cửa sổ
     * nhỏ nhất.
     *
     * @param dichVu dịch vụ ghi trong tệp, có thể trống
     * @param ky kỳ ghi trong tệp, có thể trống
     * @return vd "DIEN 12/2026"
     */
    static String dichVuVaKy(String dichVu, String ky) {
        return Stream.of(dichVu, ky).filter(s -> s != null && !s.isBlank())
                .map(String::strip).collect(Collectors.joining(" "));
    }

    /**
     * Số tiền đọc được (chỉ gồm chữ số) thì có dấu chấm phân cách, kể cả
     * dòng lỗi ở cột khác; sai định dạng thì giữ nguyên chữ trong tệp để
     * người dùng thấy chỗ sai.
     *
     * @param dong dòng xem trước
     * @return chuỗi hiển thị ở cột Số tiền
     */
    static String dinhDangSoTienHienThi(DongTepThuHo dong) {
        String chu = dong.soTien() == null ? "" : dong.soTien();
        return chu.strip().matches("\\d+")
                ? SoTien.dinhDangDong(new BigDecimal(chu.strip())) : chu;
    }

    /**
     * Dòng tóm tắt dưới tên tệp.
     *
     * @param kq kết quả xem trước
     * @return vd "18 dòng, 14 hợp lệ, 4 có lỗi"
     */
    static String tomTat(KetQuaXemTruoc kq) {
        int tong = kq.cacDong().size();
        return kq.nhapDuoc() ? tong + " dòng, tất cả hợp lệ"
                : tong + " dòng, " + kq.soDongHopLe() + " hợp lệ, "
                        + kq.soDongLoi() + " có lỗi";
    }

    /**
     * Câu cảnh báo liệt kê tất cả số dòng sai trong tệp (AC-111).
     *
     * @param cacDong các dòng sau kiểm tra
     * @return câu cảnh báo
     */
    static String cauCanhBaoDongSai(List<DongTepThuHo> cacDong) {
        List<DongTepThuHo> loi = cacDong.stream()
                .filter(d -> !d.hopLe())
                .toList();
        String dsDong = loi.stream()
                .map(d -> String.valueOf(d.soDong()))
                .collect(Collectors.joining(", "));
        return "Chưa nhập được: " + loi.size() + " dòng sai (dòng " + dsDong
                + "). Sửa tệp CSV rồi bấm “Kiểm tra lại”.";
    }

    private static void hien(Label nhan, String noiDung) {
        nhan.setText(noiDung);
        nhan.setVisible(true);
    }

    private void anThongBao() {
        for (Label nhan : new Label[] {thongBaoLoi, thongBaoLoiNhap,
            thongBaoCanhBao, thongBaoThanhCong}) {
            nhan.setVisible(false);
        }
    }
}
