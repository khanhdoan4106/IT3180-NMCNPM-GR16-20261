package com.bluemoon.controller;

import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDaoJdbc;
import com.bluemoon.dao.PhuongTienDaoJdbc;
import com.bluemoon.dao.ThongKeDaoJdbc;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.KetQuaChotCongNo;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DienTich;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.DinhDangTien;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.NutGiaiThich;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.ThanhTyLe;
import com.bluemoon.util.TimKiem;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Màn hình Chốt công nợ và điều chỉnh khoản phải nộp (US-009, US-008,
 * {@code chot-cong-no.fxml}).
 */
public class ChotCongNoController {

    /** Số tháng đã qua được chọn để chốt bù (giả định 32). */
    static final int SO_THANG_CHON = 24;
    private static final DateTimeFormatter GIO_CHOT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String KHONG_CO = "–";
    /** Bảng hẹp hơn mức này thì bớt cột tiền gốc và ghi chú. */
    private static final double BANG_HEP = 900;

    private static final String KIEU_O_SAI = "o-sai";

    /** Hộ không được tạo khoản, đúng điều kiện ở ChotCongNoService. */
    private static final String BO_QUA = "Hộ chuyển đến sau tháng đó và hộ "
            + "chưa có diện tích không được tạo khoản.";

    private static final String NHAN_GHI_CHU = "Ghi chú / lý do";

    private final ChotCongNoService service;
    private final ThongKeService thongKe;
    private List<PhaiNop> danhSachThang = List.of();

    @FXML
    private ComboBox<YearMonth> cboThang;
    @FXML
    private Label loiThang;
    @FXML
    private NutGiaiThich luuYChot;
    @FXML
    private Label nhanTrangThaiThang;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;
    @FXML
    private Label lblCanhBao;

    /** Mở danh sách lưu ý của lần chốt vừa rồi. */
    @FXML
    private Button nutLuuY;
    @FXML
    private Label lblTongBang;
    @FXML
    private Button nutSuaSoTien;
    @FXML
    private KhungNut khungSuaSoTien;
    @FXML
    private TextField oTimKiem;
    @FXML
    private Label nhanSoDong;
    @FXML
    private Label lblBangTrong;
    @FXML
    private VBox khungThang;
    @FXML
    private VBox khungKhoan;
    @FXML
    private TableView<ThongKeCongNoThang> bangThang;
    @FXML
    private TableColumn<ThongKeCongNoThang, String> cotThang;
    @FXML
    private TableColumn<ThongKeCongNoThang, String> cotPhaiThu;
    @FXML
    private TableColumn<ThongKeCongNoThang, String> cotDaThu;
    @FXML
    private TableColumn<ThongKeCongNoThang, String> cotConThieu;
    @FXML
    private TableColumn<ThongKeCongNoThang, String> cotTyLe;
    @FXML
    private TableView<PhaiNop> bangPhaiNop;
    @FXML
    private TableColumn<PhaiNop, String> cotMaCanHo;
    @FXML
    private TableColumn<PhaiNop, String> cotChuHo;
    @FXML
    private TableColumn<PhaiNop, String> cotKhoan;
    @FXML
    private TableColumn<PhaiNop, String> cotDienTich;
    @FXML
    private TableColumn<PhaiNop, String> cotDonGia;
    @FXML
    private TableColumn<PhaiNop, String> cotSoTienGoc;
    @FXML
    private TableColumn<PhaiNop, String> cotSoTien;
    @FXML
    private TableColumn<PhaiNop, String> cotGhiChu;

    /** Dùng các DAO JDBC mặc định. */
    public ChotCongNoController() {
        this(new ChotCongNoService(new HoGiaDinhDaoJdbc(),
                new KhoanPhiDaoJdbc(), new PhuongTienDaoJdbc(),
                new DotThuDaoJdbc(), new PhaiNopDaoJdbc()),
                new ThongKeService(new ThongKeDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param service nghiệp vụ chốt công nợ
     * @param thongKe số liệu các tháng đã chốt
     */
    public ChotCongNoController(ChotCongNoService service,
            ThongKeService thongKe) {
        this.service = service;
        this.thongKe = thongKe;
    }

    @FXML
    private void initialize() {
        for (Label nhan : new Label[] {loiThang, thongBaoLoi,
                thongBaoThanhCong, lblCanhBao}) {
            nhan.managedProperty().bind(nhan.visibleProperty());
        }
        nutLuuY.managedProperty().bind(nutLuuY.visibleProperty());
        luuYChot.managedProperty().bind(luuYChot.visibleProperty());

        YearMonth hienTai = service.thangHienTai();
        List<YearMonth> cacThang = new ArrayList<>();
        for (int i = 0; i < SO_THANG_CHON; i++) {
            cacThang.add(hienTai.minusMonths(i));
        }
        cboThang.setItems(FXCollections.observableArrayList(cacThang));
        cboThang.setConverter(new StringConverter<>() {
            @Override
            public String toString(YearMonth thang) {
                return thang == null ? "" : "Tháng " + tenThang(thang);
            }

            @Override
            public YearMonth fromString(String chuoi) {
                return null;
            }
        });
        cboThang.setValue(DieuHuong.moSan(YearMonth.class)
                .filter(cacThang::contains).orElse(hienTai));
        cboThang.valueProperty().addListener((o, cu, moi) -> {
            anThongBao();
            taiThang();
        });

        cotMaCanHo.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().tenChuHo()));
        cotKhoan.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().tenKhoanPhi()));
        cotDienTich.setCellValueFactory(d -> new SimpleStringProperty(
                chuDienTich(d.getValue())));
        cotDonGia.setCellValueFactory(d -> new SimpleStringProperty(
                chuDonGia(d.getValue())));
        cotSoTienGoc.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().soTienGoc())));
        cotSoTien.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().soTien())));
        cotGhiChu.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().ghiChu()));
        CotBang.hienDuNoiDung(cotChuHo);
        CotBang.hienDuNoiDung(cotKhoan, ChotCongNoController::nhanDaSua);
        CotBang.rutGonCoChuThich(cotGhiChu);
        CotBang.gianTheoBang(bangPhaiNop, cotChuHo, cotKhoan, cotGhiChu);
        // Bảng hẹp: ai sửa, tiền gốc, ghi chú của khoản đã sửa đọc ở chú
        // thích của dòng.
        CotBang.chuThichDong(bangPhaiNop, ChotCongNoController::cauDaSua);
        bangPhaiNop.widthProperty().addListener((o, cu, moi) -> {
            boolean rong = moi.doubleValue() >= BANG_HEP;
            cotSoTienGoc.setVisible(rong);
            cotGhiChu.setVisible(rong);
        });

        cauHinhBangThang();
        nutSuaSoTien.disableProperty().bind(
                bangPhaiNop.getSelectionModel().selectedItemProperty()
                        .isNull());
        oTimKiem.textProperty().addListener((o, cu, moi) -> apDungLoc());
        GiaoDienChung.khiNhapDupDong(bangPhaiNop, this::suaSoTien);
        khungSuaSoTien.setNhac("Chọn một khoản trong bảng để tiếp tục.");

        taiThang();
    }

    /** Bảng các tháng đã chốt; bấm một tháng thì mở tháng đó. */
    private void cauHinhBangThang() {
        cotThang.setCellValueFactory(d -> new SimpleStringProperty(
                tenThang(d.getValue().thang())));
        cotPhaiThu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().tongPhaiNop())));
        cotDaThu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().daThu())));
        cotConThieu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().conNo())));
        cotTyLe.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tyLeThu() + "%"));
        ThanhTyLe.gan(cotTyLe, ThongKeCongNoThang::tyLeThu);
        khungThang.managedProperty().bind(khungThang.visibleProperty());
        khungKhoan.managedProperty().bind(khungKhoan.visibleProperty());
        khungKhoan.visibleProperty().bind(
                khungThang.visibleProperty().not());
        GiaoDienChung.khiChonDong(bangThang,
                dong -> cboThang.setValue(dong.thang()));
    }

    /**
     * Tháng đang chọn chưa chốt mà đã có tháng khác chốt thì hiện các tháng
     * đó thay cho bảng khoản trống.
     */
    private void hienCacThang(boolean chuaChot) {
        List<ThongKeCongNoThang> cacThang = chuaChot
                ? thongKe.thangDaChotGanDay() : List.of();
        bangThang.getItems().setAll(cacThang);
        khungThang.setVisible(!cacThang.isEmpty());
    }

    /**
     * Chữ ở cột "Diện tích / xe": số xe với phí gửi xe, diện tích với phí
     * theo m²; khoản thu hộ không tính theo hai số này nên hiện "–".
     *
     * @param pn khoản phải nộp
     * @return chữ hiện trong ô
     */
    static String chuDienTich(PhaiNop pn) {
        if (pn.cachTinh() == CachTinhPhi.THU_HO) {
            return KHONG_CO;
        }
        return laPhiXe(pn.cachTinh()) ? pn.soLuong() + " xe"
                : DienTich.dinhDang(pn.dienTich());
    }

    /**
     * Chữ ở cột "Đơn giá", kèm đơn vị như ở Danh mục khoản thu; khoản thu
     * hộ không có đơn giá nên hiện "–".
     *
     * @param pn khoản phải nộp
     * @return chữ hiện trong ô
     */
    static String chuDonGia(PhaiNop pn) {
        if (pn.cachTinh() == CachTinhPhi.THU_HO) {
            return KHONG_CO;
        }
        return SoTien.dinhDangDong(pn.donGia())
                + (laPhiXe(pn.cachTinh()) ? "/xe" : "/m²");
    }

    /**
     * Dấu dưới tên khoản; cột này luôn thấy, kể cả ở cửa sổ nhỏ nhất.
     *
     * @param pn khoản phải nộp
     * @return "Đã sửa", hoặc {@code null} khi khoản chưa sửa tiền
     */
    static String nhanDaSua(PhaiNop pn) {
        return pn.ngaySua() == null ? null : "Đã sửa";
    }

    /**
     * Ai sửa số tiền, lúc nào, từ bao nhiêu thành bao nhiêu.
     *
     * @param pn khoản phải nộp
     * @return câu nối sau tên khoản, rỗng khi khoản chưa sửa
     */
    static String cauDaSua(PhaiNop pn) {
        if (pn.ngaySua() == null) {
            return "";
        }
        return pn.tenNguoiSua() + " sửa lúc "
                + pn.ngaySua().format(GIO_CHOT)
                + (pn.soTien().compareTo(pn.soTienGoc()) == 0
                        ? ", số tiền bằng số tiền ban đầu "
                                + SoTien.dinhDangDong(pn.soTienGoc())
                        : ", từ " + SoTien.dinhDangDong(pn.soTienGoc())
                                + " thành "
                                + SoTien.dinhDangDong(pn.soTien()))
                + (pn.ghiChu() == null || pn.ghiChu().isBlank() ? ""
                        : ", ghi chú: " + pn.ghiChu().strip());
    }

    private static boolean laPhiXe(CachTinhPhi cachTinh) {
        return cachTinh == CachTinhPhi.THEO_XE_MAY
                || cachTinh == CachTinhPhi.THEO_O_TO;
    }

    /** Đọc lại trạng thái và danh sách khoản của tháng đang chọn. */
    @FXML
    public void taiLai() {
        anThongBao();
        taiThang();
    }

    /** Mở hộp thoại sửa số tiền phải nộp của dòng đang chọn (US-008). */
    @FXML
    public void suaSoTien() {
        anThongBao();
        PhaiNop chon = bangPhaiNop.getSelectionModel().getSelectedItem();
        if (chon == null) {
            hienLoi("Vui lòng chọn một khoản phải nộp trong bảng để sửa.");
            return;
        }
        try {
            service.kiemTraDuocSuaSoTien(chon.id());
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
            return;
        }
        Optional<PhaiNop> ketQua = moHopThoaiSuaSoTien(chon);
        if (ketQua.isEmpty()) {
            return;
        }
        PhaiNop daSua = ketQua.get();
        taiThang();
        chonDongTheoId(daSua.id());
        if (khongDoi(chon, daSua)) {
            lblCanhBao.setText("Chưa có thay đổi nào để lưu.");
            lblCanhBao.setVisible(true);
            return;
        }
        hienThanhCong("Đã cập nhật " + daSua.tenKhoanPhi() + " hộ "
                + daSua.maCanHo() + " thành "
                + SoTien.dinhDangDong(daSua.soTien()) + ".");
    }

    /** Số tiền và ghi chú đều như cũ, không có gì được ghi. */
    static boolean khongDoi(PhaiNop truoc, PhaiNop sau) {
        return truoc.soTien().compareTo(sau.soTien()) == 0
                && Objects.equals(truoc.ghiChu(), sau.ghiChu());
    }

    /** Chốt công nợ tháng đang chọn (UC014 bước 3–11). */
    @FXML
    public void chot() {
        anThongBao();
        YearMonth thang = cboThang.getValue();
        if (thang == null) {
            loiThang.setText("Vui lòng chọn tháng cần chốt.");
            loiThang.setVisible(true);
            cboThang.getStyleClass().add(KIEU_O_SAI);
            cboThang.requestFocus();
            return;
        }
        try {
            if (!HopThoai.xacNhan(
                    "Chốt công nợ tháng " + tenThang(thang) + "?",
                    noiDungHoiChot(thang, service.xemDotThu(thang).isPresent(),
                            thang.isBefore(service.thangHienTai())),
                    "Chốt công nợ")) {
                return;
            }
            KetQuaChotCongNo kq = service.chot(thang);
            hienKetQua(kq);
        } catch (LoiNghiepVu | LoiKhongCoQuyen e) {
            hienLoi(e.getMessage());
        } catch (LoiCsdl e) {
            hienLoi("Chưa chốt được công nợ tháng " + tenThang(thang) + ", "
                    + "không có khoản nào được lưu. " + e.getMessage());
        }
        taiThang();
    }

    /**
     * Nội dung hộp hỏi trước khi chốt: tháng nào, đơn giá nào, và chốt rồi
     * thì không bỏ được. Tháng đã chốt thì chỉ thêm khoản còn thiếu. Đơn
     * giá luôn lấy ở Danh mục khoản thu lúc bấm chốt, kể cả với tháng cũ.
     *
     * @param thang tháng cần chốt
     * @param daChot tháng đã chốt trước đó hay chưa
     * @param thangCu tháng trước tháng hiện tại hay không
     * @return câu hiện dưới câu hỏi
     */
    static String noiDungHoiChot(YearMonth thang, boolean daChot,
            boolean thangCu) {
        String ten = tenThang(thang);
        String donGia = thangCu ? "đơn giá hiện nay ở màn “Danh mục khoản "
                + "thu”, không phải đơn giá của tháng " + ten
                : "đơn giá đang áp dụng";
        if (daChot) {
            return "Công nợ tháng " + ten + " đã được chốt. Hệ thống chỉ bổ "
                    + "sung khoản còn thiếu và giữ nguyên các khoản đã có, kể "
                    + "cả khoản đã sửa số tiền. Khoản bổ sung tính theo "
                    + donGia + ". " + BO_QUA;
        }
        return "Hệ thống sẽ tạo khoản phải nộp tháng " + ten + " cho các hộ "
                + "đang ở theo " + donGia + ". " + BO_QUA + " Sau khi chốt, "
                + "không thể xóa khoản đã tạo.";
    }

    /**
     * Câu báo khi lần chốt có khoản mới; số hộ là số hộ thật sự có khoản
     * mới, không phải mọi hộ đang ở.
     *
     * @param kq kết quả chốt
     * @return câu hiện trên màn hình
     */
    static String cauDaChot(KetQuaChotCongNo kq) {
        return "Đã chốt công nợ tháng " + tenThang(YearMonth.from(kq.thang()))
                + ": tạo " + GiaoDienChung.soNguyen(kq.soKhoanTaoMoi())
                + " khoản phải nộp cho "
                + kq.soHoCoKhoanMoi() + " hộ"
                + (kq.soKhoanBoQua() > 0 ? ", giữ nguyên "
                        + GiaoDienChung.soNguyen(kq.soKhoanBoQua())
                        + " khoản đã có" : "") + ". Tổng "
                + "phải nộp của tháng là " + SoTien.dinhDangDong(kq.tongTien())
                + ".";
    }

    private void hienKetQua(KetQuaChotCongNo kq) {
        String thang = tenThang(YearMonth.from(kq.thang()));
        if (kq.soKhoanTaoMoi() > 0) {
            hienThanhCong(cauDaChot(kq));
        } else if (kq.dotThuId() > 0) {
            hienThanhCong("Tháng " + thang + " đã chốt đủ, không có khoản mới. "
                    + "Tổng phải nộp của tháng là "
                    + SoTien.dinhDangDong(kq.tongTien()) + ".");
        }
        if (!kq.danhSachCanhBao().isEmpty()) {
            List<String> cacY = List.copyOf(kq.danhSachCanhBao());
            nutLuuY.setText("Có " + cacY.size() + " lưu ý");
            nutLuuY.setOnAction(e -> HopThoai.baoLuuY(
                    "Lưu ý khi chốt tháng " + thang, cacY));
            nutLuuY.setVisible(true);
        }
    }

    private void taiThang() {
        YearMonth thang = cboThang.getValue();
        luuYChot.setVisible(false);
        if (thang == null) {
            nhanTrangThaiThang.setVisible(false);
            danhSachThang = List.of();
            bangPhaiNop.getItems().clear();
            return;
        }
        String ten = tenThang(thang);
        try {
            Optional<DotThu> dot = service.xemDotThu(thang);
            danhSachThang = service.danhSachPhaiNop(thang);
            hienCacThang(dot.isEmpty());
            CotBang.daTai(bangPhaiNop);
            apDungLoc();
            if (dot.isPresent()) {
                hienNhanThang(true);
                nhanTrangThaiThang.setTooltip(new Tooltip("Chốt lúc "
                        + dot.get().ngayChot().format(GIO_CHOT)
                        + "\nNgười chốt: " + dot.get().tenNguoiChot()));
                BigDecimal tong = BigDecimal.ZERO;
                for (PhaiNop pn : danhSachThang) {
                    tong = tong.add(pn.soTien());
                }
                lblTongBang.setText(SoTien.dinhDangDong(tong));
            } else {
                hienNhanThang(false);
                nhanTrangThaiThang.setTooltip(null);
                luuYChot.setVisible(true);
                lblTongBang.setText("–");
                lblBangTrong.setText("Tháng " + ten + " chưa chốt. Bấm "
                        + "“Chốt công nợ” để tạo khoản phải nộp.");
            }
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            danhSachThang = List.of();
            khungThang.setVisible(false);
            bangPhaiNop.getItems().clear();
            CotBang.chuaTaiDuoc(bangPhaiNop);
            nhanTrangThaiThang.setVisible(false);
            nhanSoDong.setText("");
            lblTongBang.setText("–");
            hienLoi(e.getMessage());
        }
    }

    private void apDungLoc() {
        if (CotBang.chuaTai(bangPhaiNop)) {
            return;
        }
        String tuKhoa = oTimKiem.getText();
        if (tuKhoa == null || tuKhoa.isBlank()) {
            CotBang.napGiuCho(bangPhaiNop, danhSachThang, PhaiNop::id);
            hienSoDong(danhSachThang.size());
            return;
        }
        lblBangTrong.setText(GiaoDienChung.cauBangTrong(tuKhoa, "",
                "khoản"));
        List<PhaiNop> ketQua = new ArrayList<>();
        for (PhaiNop pn : danhSachThang) {
            if (TimKiem.khop(pn.maCanHo(), tuKhoa)
                    || TimKiem.khop(pn.tenChuHo(), tuKhoa)
                    || TimKiem.khop(pn.tenKhoanPhi(), tuKhoa)) {
                ketQua.add(pn);
            }
        }
        CotBang.napGiuCho(bangPhaiNop, ketQua, PhaiNop::id);
        hienSoDong(ketQua.size());
    }

    private void hienSoDong(int soKhop) {
        nhanSoDong.setText(GiaoDienChung.soDong(soKhop,
                danhSachThang.size(), "khoản"));
    }

    private void chonDongTheoId(int id) {
        CotBang.chonDong(bangPhaiNop, pn -> pn.id() == id);
    }

    /** Ô Số tiền mới, có nút (?) cạnh tên ô. */
    static VBox khoiSoTienMoi(TextField oSoTien, Label loiSoTien) {
        VBox khoi = oForm("Số tiền mới (đ) *", oSoTien, loiSoTien);
        // Lấy tên ô ra trước: đặt thẳng vào hàng mới thì ô nhập bị thay.
        Node ten = khoi.getChildren().remove(0);
        khoi.getChildren().add(0, NutGiaiThich.canh(ten, "Số tiền mới",
                "Nhập 0 nếu hộ được miễn khoản này.\n"
                + "Giảm số tiền thì phải ghi lý do."));
        return khoi;
    }

    private Optional<PhaiNop> moHopThoaiSuaSoTien(PhaiNop pn) {
        Dialog<PhaiNop> hopThoai = new Dialog<>();
        hopThoai.setTitle("Sửa số tiền phải nộp");
        ButtonType loaiLuu = new ButtonType(
                "Lưu số tiền", ButtonBar.ButtonData.OK_DONE);
        hopThoai.getDialogPane().getButtonTypes().addAll(loaiLuu,
                new ButtonType("Hủy", ButtonBar.ButtonData.CANCEL_CLOSE));

        YearMonth thang = cboThang.getValue();
        String tenThang = thang == null ? "" : " (tháng " + tenThang(thang)
                + ")";
        VBox dau = HopThoai.phanDau("Sửa số tiền phải nộp",
                "Hộ " + pn.maCanHo() + " – " + pn.tenKhoanPhi() + tenThang
                        + ".");

        Label giaTriChuHo = chiXem(pn.tenChuHo());
        Label giaTriGoc = chiXem(SoTien.dinhDangDong(pn.soTienGoc()));
        Label giaTriHienTai = chiXem(SoTien.dinhDangDong(pn.soTien()));

        TextField oSoTien = new TextField(
                pn.soTien().setScale(0, RoundingMode.HALF_UP)
                        .toPlainString());
        oSoTien.getStyleClass().add(DinhDangTien.LOP_O_TIEN);
        Label loiSoTien = nhanLoi();

        TextField oGhiChu = new TextField(
                pn.ghiChu() == null ? "" : pn.ghiChu());
        oGhiChu.setPromptText("VD: Miễn giảm hộ khó khăn");
        Label loiGhiChu = nhanLoi();
        Label loiChung = nhanLoi();

        VBox khoiGhiChu = oForm(NHAN_GHI_CHU, oGhiChu, loiGhiChu);
        Label tenGhiChu = (Label) khoiGhiChu.getChildren().get(0);
        // Giảm tiền thì lý do là bắt buộc (giả định 74).
        oSoTien.textProperty().addListener((o, cu, moi) ->
                tenGhiChu.setText(ChotCongNoService.canLyDo(pn.soTien(),
                        SoTien.doc(moi)) ? NHAN_GHI_CHU + " *"
                        : NHAN_GHI_CHU));

        VBox noiDung = new VBox(dau,
                oForm("Chủ hộ", giaTriChuHo),
                oForm("Số tiền ban đầu (lúc chốt)", giaTriGoc),
                oForm("Số tiền hiện tại", giaTriHienTai),
                khoiSoTienMoi(oSoTien, loiSoTien),
                khoiGhiChu,
                loiChung);
        noiDung.getStyleClass().add("noi-dung");
        noiDung.setPrefWidth(500);

        HopThoai.ganKieu(hopThoai);
        hopThoai.getDialogPane().setContent(noiDung);
        Button nutLuu = (Button) hopThoai.getDialogPane().lookupButton(loaiLuu);
        nutLuu.getStyleClass().add("nut-chinh");

        PhaiNop[] ketQua = new PhaiNop[1];
        nutLuu.addEventFilter(ActionEvent.ACTION, suKien -> {
            anLoiHopThoai(oSoTien, loiSoTien, oGhiChu, loiGhiChu, loiChung);
            String loiTien = loiSoTienMoi(oSoTien.getText());
            if (loiTien != null) {
                hienLoiO(oSoTien, loiSoTien, loiTien);
                suKien.consume();
                return;
            }
            BigDecimal soTienMoi = SoTien.doc(oSoTien.getText());
            try {
                ketQua[0] = service.suaSoTien(
                        pn.id(), soTienMoi, oGhiChu.getText());
            } catch (LoiNhapLieu e) {
                hienLoiNhapLieuHopThoai(e, oSoTien, loiSoTien,
                        oGhiChu, loiGhiChu);
                suKien.consume();
            } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
                loiChung.setText(e.getMessage());
                loiChung.setVisible(true);
                suKien.consume();
            }
        });
        hopThoai.setResultConverter(nut -> nut == loaiLuu ? ketQua[0] : null);
        Platform.runLater(() -> {
            oSoTien.requestFocus();
            oSoTien.selectAll();
        });
        return hopThoai.showAndWait();
    }

    /**
     * Kiểm ô "Số tiền mới" của hộp thoại Sửa số tiền (US-008), đọc theo
     * {@link SoTien#doc(String)}.
     *
     * @param chuoi chữ trong ô
     * @return câu báo dưới ô, hoặc {@code null} khi hợp lệ
     */
    static String loiSoTienMoi(String chuoi) {
        if (chuoi == null || chuoi.isBlank()) {
            return "Vui lòng nhập số tiền mới.";
        }
        if (chuoi.strip().startsWith("-")) {
            return "Số tiền phải nộp không được âm.";
        }
        return SoTien.loi(chuoi, ChotCongNoService.SO_TIEN_TOI_DA);
    }

    private static void hienLoiNhapLieuHopThoai(LoiNhapLieu e,
            TextField oSoTien, Label loiSoTien, TextField oGhiChu,
            Label loiGhiChu) {
        String loiTien = e.loiCua(ChotCongNoService.O.SO_TIEN);
        if (loiTien != null) {
            hienLoiO(oSoTien, loiSoTien, loiTien);
        }
        String loiChu = e.loiCua(ChotCongNoService.O.GHI_CHU);
        if (loiChu != null) {
            hienLoiO(oGhiChu, loiGhiChu, loiChu);
        }
    }

    private static void anLoiHopThoai(TextField oSoTien, Label loiSoTien,
            TextField oGhiChu, Label loiGhiChu, Label loiChung) {
        loiSoTien.setVisible(false);
        oSoTien.getStyleClass().remove(KIEU_O_SAI);
        loiGhiChu.setVisible(false);
        oGhiChu.getStyleClass().remove(KIEU_O_SAI);
        loiChung.setVisible(false);
    }

    private static void hienLoiO(TextField o, Label nhan, String cau) {
        nhan.setText(cau);
        nhan.setVisible(true);
        if (!o.getStyleClass().contains(KIEU_O_SAI)) {
            o.getStyleClass().add(KIEU_O_SAI);
        }
        o.requestFocus();
    }

    private static Label chiXem(String giaTri) {
        Label nhan = new Label(giaTri == null ? "" : giaTri);
        nhan.getStyleClass().add("gia-tri-chi-xem");
        nhan.setWrapText(true);
        nhan.setMinHeight(Region.USE_PREF_SIZE);
        return nhan;
    }

    private static Label nhanLoi() {
        Label nhan = new Label();
        nhan.getStyleClass().add("thong-bao-loi");
        nhan.setWrapText(true);
        nhan.setMinHeight(Region.USE_PREF_SIZE);
        nhan.setVisible(false);
        nhan.managedProperty().bind(nhan.visibleProperty());
        return nhan;
    }

    private static VBox oForm(String nhan, Node... thanhPhan) {
        VBox box = new VBox();
        box.getStyleClass().add("o-form");
        Label tenO = new Label(nhan);
        tenO.getStyleClass().add("nhan-truong");
        box.getChildren().add(tenO);
        box.getChildren().addAll(thanhPhan);
        return box;
    }

    /** Nhãn bo tròn "Đã chốt" hoặc "Chưa chốt" cạnh ô chọn tháng. */
    private void hienNhanThang(boolean daChot) {
        if (nhanTrangThaiThang.getGraphic() == null) {
            nhanTrangThaiThang.setGraphic(NhanTrangThai.cham());
        }
        nhanTrangThaiThang.setText(daChot ? "Đã chốt" : "Chưa chốt");
        nhanTrangThaiThang.getStyleClass().removeAll("tot", "canh-bao");
        nhanTrangThaiThang.getStyleClass().add(daChot ? "tot" : "canh-bao");
        nhanTrangThaiThang.setVisible(true);
    }

    private static String tenThang(YearMonth thang) {
        return thang.format(ChotCongNoService.DINH_DANG_THANG);
    }

    private void anThongBao() {
        loiThang.setVisible(false);
        cboThang.getStyleClass().remove(KIEU_O_SAI);
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        lblCanhBao.setVisible(false);
        nutLuuY.setVisible(false);
    }

    private void hienLoi(String cau) {
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(cau);
        thongBaoLoi.setVisible(true);
    }

    private void hienThanhCong(String cau) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(cau);
        thongBaoThanhCong.setVisible(true);
    }
}
