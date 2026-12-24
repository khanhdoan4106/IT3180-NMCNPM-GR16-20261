package com.bluemoon.controller;

import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.ThongKeKhoanThuDaoJdbc;
import com.bluemoon.model.HoThuKhoan;
import com.bluemoon.model.KetQuaThongKeKhoanThu;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.TongQuanKhoanThu;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.ThongKeKhoanThuService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.SoTien;
import com.bluemoon.util.TimKiem;
import com.bluemoon.util.XuatExcel;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Điều khiển màn hình thống kê theo khoản thu (US-019). Chưa chọn khoản thì
 * hiện bảng tổng quan các khoản bắt buộc của tháng; chọn khoản thì hiện
 * tình hình nộp của từng hộ.
 */
public class ThongKeKhoanThuController {

    /** Mục đầu danh sách khoản: xem mọi khoản bắt buộc của tháng. */
    static final KhoanPhi MOI_KHOAN = new KhoanPhi(
            TongQuanKhoanThu.DONG_TONG, "Tất cả khoản bắt buộc",
            LoaiKhoanPhi.BAT_BUOC, null, null, null, null, null, null);

    static final String TAT_CA = "Tất cả";
    static final String CHUA_DONG = "Chưa đóng";
    static final String DA_DONG = "Đã đóng";

    static final String CHUA_CHOT_KHOAN =
            "Khoản này chưa có tháng nào được chốt công nợ.";
    private static final String CHUA_CHOT =
            "Chưa có tháng nào được chốt công nợ.";
    private static final String CHUA_GOP =
            "Chưa có hộ nào đóng góp khoản này.";
    private static final String CACH_TINH = "Tính theo tháng của khoản, "
            + "không theo tháng thu tiền, nên có thể khác Báo cáo thu.";

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final PseudoClass DONG_TONG =
            PseudoClass.getPseudoClass("tong");

    private final ThongKeKhoanThuService service;

    @FXML private Label thongBaoLoi;
    @FXML private Button nutXuat;
    @FXML private ComboBox<KhoanPhi> chonKhoan;
    @FXML private ComboBox<YearMonth> chonThang;
    @FXML private Label cachTinh;
    @FXML private HBox hangThe;
    @FXML private Label tieuDeBang;
    @FXML private Label moTaBang;
    @FXML private Button nutTongQuan;
    @FXML private HBox hangLoc;
    @FXML private TextField oTimKiem;
    @FXML private ComboBox<String> locTrangThai;
    @FXML private Label nhanSoDong;

    @FXML private TableView<TongQuanKhoanThu> bangKhoan;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotKhoan;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotPhaiThu;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotDaThu;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotConThieu;
    @FXML private TableColumn<TongQuanKhoanThu, String> cotTyLe;

    @FXML private TableView<HoThuKhoan> bangHo;
    @FXML private TableColumn<HoThuKhoan, String> cotCanHo;
    @FXML private TableColumn<HoThuKhoan, String> cotChuHo;
    @FXML private TableColumn<HoThuKhoan, String> cotPhaiNop;
    @FXML private TableColumn<HoThuKhoan, String> cotDaNop;
    @FXML private TableColumn<HoThuKhoan, String> cotNgayNop;
    @FXML private TableColumn<HoThuKhoan, String> cotTrangThai;

    /** Các khoản đang có, để bấm dòng tổng quan thì mở đúng khoản. */
    private List<KhoanPhi> cacKhoan = List.of();
    private KetQuaThongKeKhoanThu ketQua;
    /** Tháng đang xem, giữ lại khi đi qua khoản tự nguyện. */
    private YearMonth thangDangXem;
    private boolean dangNap;

    /** Dùng DAO JDBC mặc định. */
    public ThongKeKhoanThuController() {
        this(new ThongKeKhoanThuService(new KhoanPhiDaoJdbc(),
                new ThongKeKhoanThuDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định.
     *
     * @param service nghiệp vụ thống kê
     */
    public ThongKeKhoanThuController(ThongKeKhoanThuService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        for (Node n : List.of(thongBaoLoi, nutTongQuan, hangLoc, bangKhoan,
                bangHo)) {
            n.managedProperty().bind(n.visibleProperty());
        }
        hangThe.getChildren().forEach(
                n -> n.managedProperty().bind(n.visibleProperty()));
        chonKhoan.setConverter(chiDoc(KhoanPhi::ten));
        chonThang.setConverter(chiDoc(t -> "Tháng " + THANG.format(t)));
        locTrangThai.getItems().setAll(TAT_CA, CHUA_DONG, DA_DONG);
        locTrangThai.setValue(TAT_CA);
        cauHinhBangKhoan();
        cauHinhBangHo();
        chonKhoan.valueProperty().addListener((o, cu, moi) -> doiKhoan());
        chonThang.valueProperty().addListener((o, cu, moi) -> {
            if (!dangNap) {
                thangDangXem = moi;
                nap();
            }
        });
        oTimKiem.textProperty().addListener((o, cu, moi) -> hienCacHo());
        locTrangThai.valueProperty().addListener(
                (o, cu, moi) -> hienCacHo());
        try {
            cacKhoan = service.danhSachKhoan();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi);
        }
        List<KhoanPhi> mucChon = new ArrayList<>(cacKhoan);
        mucChon.add(0, MOI_KHOAN);
        chonKhoan.setItems(FXCollections.observableArrayList(mucChon));
        chonKhoan.setValue(MOI_KHOAN);
    }

    private static <T> StringConverter<T> chiDoc(
            Function<T, String> chu) {
        return new StringConverter<>() {
            @Override
            public String toString(T giaTri) {
                return giaTri == null ? "" : chu.apply(giaTri);
            }

            @Override
            public T fromString(String giaTri) {
                return null;
            }
        };
    }

    private void cauHinhBangKhoan() {
        cotKhoan.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenKhoan()));
        cotPhaiThu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().phaiThu())));
        cotDaThu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().daThu())));
        cotConThieu.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().conThieu())));
        cotTyLe.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tyLe() + "%"));
        // Xếp cột nào thì dòng tổng vẫn ở cuối.
        bangKhoan.setSortPolicy(bang -> {
            Comparator<TongQuanKhoanThu> theoCot = bang.getComparator();
            FXCollections.sort(bang.getItems(), theoCot == null
                    ? Comparator.comparing(TongQuanKhoanThu::laTong)
                    : tongOCuoi(theoCot));
            return true;
        });
        bangKhoan.setRowFactory(bang -> {
            TableRow<TongQuanKhoanThu> dong = new TableRow<>();
            dong.itemProperty().addListener((o, cu, moi) ->
                    dong.pseudoClassStateChanged(DONG_TONG,
                            moi != null && moi.laTong()));
            dong.setOnMouseClicked(e -> xemKhoan(dong.getItem()));
            return dong;
        });
        bangKhoan.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                xemKhoan(bangKhoan.getSelectionModel().getSelectedItem());
            }
        });
    }

    /**
     * Cách xếp giữ dòng tổng ở cuối bảng.
     *
     * @param theoCot cách xếp của cột người dùng bấm
     * @return cách xếp cho cả bảng
     */
    static Comparator<TongQuanKhoanThu> tongOCuoi(
            Comparator<TongQuanKhoanThu> theoCot) {
        return Comparator.comparing(TongQuanKhoanThu::laTong)
                .thenComparing(theoCot);
    }

    private void cauHinhBangHo() {
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo()));
        cotPhaiNop.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().phaiNop() == null ? ""
                        : SoTien.dinhDangDong(d.getValue().phaiNop())));
        cotDaNop.setCellValueFactory(d -> new SimpleStringProperty(
                SoTien.dinhDangDong(d.getValue().daNop())));
        cotNgayNop.setCellValueFactory(d -> new SimpleStringProperty(
                ngay(d.getValue())));
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                trangThai(d.getValue())));
        // "Đã đóng" ở Danh mục khoản thu là khoản đã ngừng thu, ở đây là
        // hộ đã nộp tiền.
        NhanTrangThai.gan(cotTrangThai, chu -> DA_DONG.equals(chu)
                ? NhanTrangThai.Kieu.TOT : NhanTrangThai.Kieu.CANH_BAO);
    }

    private static String ngay(HoThuKhoan ho) {
        return ho.daDong() ? NGAY.format(ho.ngayNop()) : "";
    }

    private static String trangThai(HoThuKhoan ho) {
        return ho.daDong() ? DA_DONG : CHUA_DONG;
    }

    private void xemKhoan(TongQuanKhoanThu dong) {
        if (dong != null && !dong.laTong()) {
            cacKhoan.stream().filter(k -> k.id() == dong.khoanPhiId())
                    .findFirst().ifPresent(chonKhoan::setValue);
        }
    }

    @FXML
    private void veTongQuan() {
        chonKhoan.setValue(MOI_KHOAN);
    }

    /** Đổi khoản: nạp lại các tháng, giữ tháng đang xem nếu khoản có. */
    private void doiKhoan() {
        KhoanPhi khoan = chonKhoan.getValue();
        boolean theoThang = khoan.loai() == LoaiKhoanPhi.BAT_BUOC;
        dangNap = true;
        try {
            oTimKiem.clear();
            locTrangThai.setValue(TAT_CA);
            chonThang.setDisable(!theoThang);
            chonThang.setPromptText(theoThang ? "Chọn tháng" : "Cả đợt");
            List<YearMonth> cacThang = !theoThang ? List.of()
                    : new ArrayList<>(khoan == MOI_KHOAN
                            ? service.cacThangDaChot()
                            : service.cacThangDaChot(khoan.id()));
            if (theoThang) {
                Collections.reverse(cacThang);
            }
            chonThang.getItems().setAll(cacThang);
            chonThang.setValue(thangMacDinh(cacThang, thangDangXem));
            if (chonThang.getValue() != null) {
                thangDangXem = chonThang.getValue();
            }
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            chonThang.getItems().clear();
            hienLoi(loi);
            return;
        } finally {
            dangNap = false;
        }
        nap();
    }

    /**
     * Tháng hiện khi đổi khoản.
     *
     * @param cacThang các tháng đã chốt của khoản, mới nhất trước
     * @param dangXem tháng đang xem, có thể {@code null}
     * @return tháng đang xem nếu khoản có, không thì tháng mới nhất
     */
    static YearMonth thangMacDinh(List<YearMonth> cacThang,
            YearMonth dangXem) {
        return dangXem != null && cacThang.contains(dangXem) ? dangXem
                : cacThang.isEmpty() ? null : cacThang.get(0);
    }

    /** Đọc số liệu theo khoản và tháng đang chọn. */
    private void nap() {
        KhoanPhi khoan = chonKhoan.getValue();
        YearMonth thang = chonThang.getValue();
        boolean tongQuan = khoan == MOI_KHOAN;
        boolean batBuoc = khoan.loai() == LoaiKhoanPhi.BAT_BUOC;
        thongBaoLoi.setVisible(false);
        ketQua = null;
        bangKhoan.setVisible(tongQuan);
        bangHo.setVisible(!tongQuan);
        nutTongQuan.setVisible(!tongQuan);
        hangLoc.setVisible(!tongQuan);
        locTrangThai.setVisible(batBuoc);
        cotPhaiNop.setVisible(batBuoc);
        cotTrangThai.setVisible(batBuoc);
        cotDaNop.setText(batBuoc ? "Đã nộp" : "Tổng đã\nđóng");
        cotNgayNop.setText(batBuoc ? "Ngày nộp" : "Ngày nộp\ngần nhất");
        cachTinh.setText(batBuoc ? CACH_TINH : "Tính cả đợt, từ "
                + NGAY.format(khoan.tuNgay()) + " đến "
                + NGAY.format(khoan.denNgay())
                + ". Không tính phiếu đã hủy.");
        String nhanThang = thang == null ? "" : THANG.format(thang);
        tieuDeBang.setText(tongQuan
                ? "CÁC KHOẢN BẮT BUỘC " + chuThang(nhanThang)
                : khoan.ten().toUpperCase(VI) + " "
                        + (batBuoc ? chuThang(nhanThang) : ""));
        moTaBang.setText(tongQuan
                ? "Bấm một dòng để xem từng hộ. Không gồm thu hộ."
                : batBuoc ? "Gồm cả hộ đã chuyển đi, không gồm khoản 0 đ."
                : "Các hộ đã đóng góp. Khoản tự nguyện nên không có số "
                        + "còn thiếu.");
        bangKhoan.getItems().clear();
        bangHo.getItems().clear();
        nutXuat.setDisable(true);
        cacThe(tongQuan, batBuoc);
        try {
            if (batBuoc && thang == null) {
                Label cau = new Label(tongQuan ? CHUA_CHOT : CHUA_CHOT_KHOAN);
                bangKhoan.setPlaceholder(cau);
                bangHo.setPlaceholder(new Label(cau.getText()));
                nhanSoDong.setText("");
            } else if (tongQuan) {
                CotBang.daTai(bangKhoan);
                hienTongQuan(service.tongQuan(thang));
            } else {
                ketQua = service.thongKe(khoan.id(), thang);
                CotBang.daTai(bangHo);
                hienCacThe(batBuoc);
                hienCacHo();
            }
        } catch (LoiKhongCoQuyen | LoiCsdl | IllegalArgumentException loi) {
            hienLoi(loi);
        }
    }

    private static String chuThang(String thang) {
        return thang.isEmpty() ? "" : "THÁNG " + thang;
    }

    private void hienLoi(RuntimeException loi) {
        thongBaoLoi.setText(loi.getMessage());
        thongBaoLoi.setVisible(true);
        nhanSoDong.setText("");
        nutXuat.setDisable(true);
        CotBang.chuaTaiDuoc(bangKhoan, CotBang.CHUA_TAI_MO_LAI);
        CotBang.chuaTaiDuoc(bangHo, CotBang.CHUA_TAI_MO_LAI);
    }

    /** Đặt tên các thẻ theo kiểu đang xem, số để "–" tới khi đọc xong. */
    private void cacThe(boolean tongQuan, boolean batBuoc) {
        if (batBuoc) {
            the(0, "Phải thu", "–", "");
            the(1, "Đã thu", "–", "");
            the(2, "Còn thiếu", "–", "");
            the(3, tongQuan ? "Tỷ lệ đã thu" : "Số hộ đã đóng", "–", "");
        } else {
            the(0, "Đã thu", "–", "");
            the(1, "Số hộ đã đóng góp", "–", "");
            the(2, "Trung bình mỗi hộ đã đóng", "–", "");
        }
        hangThe.getChildren().get(3).setVisible(batBuoc);
    }

    private void the(int viTri, String ten, String so, String kem) {
        VBox the = (VBox) hangThe.getChildren().get(viTri);
        ((Label) the.getChildren().get(0)).setText(ten);
        HBox dong = (HBox) the.getChildren().get(1);
        ((Label) dong.getChildren().get(0)).setText(so);
        ((Label) dong.getChildren().get(1)).setText(kem);
    }

    private void hienTongQuan(List<TongQuanKhoanThu> cacDong) {
        bangKhoan.setPlaceholder(new Label(
                "Tháng này không có khoản bắt buộc nào."));
        if (cacDong.isEmpty()) {
            return;
        }
        TongQuanKhoanThu tong = TongQuanKhoanThu.tong(cacDong);
        List<TongQuanKhoanThu> dong = new ArrayList<>(cacDong);
        dong.add(tong);
        bangKhoan.getItems().setAll(dong);
        bangKhoan.sort();
        the(0, "Phải thu", SoTien.dinhDangDong(tong.phaiThu()), "");
        the(1, "Đã thu", SoTien.dinhDangDong(tong.daThu()), "");
        the(2, "Còn thiếu", SoTien.dinhDangDong(tong.conThieu()), "");
        the(3, "Tỷ lệ đã thu", tong.tyLe() + "%", "");
        nutXuat.setDisable(false);
    }

    private void hienCacThe(boolean batBuoc) {
        String daThu = SoTien.dinhDangDong(ketQua.tongThu());
        if (batBuoc) {
            the(0, "Phải thu", SoTien.dinhDangDong(ketQua.phaiThu()), "");
            the(1, "Đã thu", daThu, "");
            the(2, "Còn thiếu", SoTien.dinhDangDong(ketQua.conThieu()), "");
            the(3, "Số hộ đã đóng", ketQua.soHoDaDong() + "/"
                    + ketQua.cacHo().size() + " hộ",
                    ketQua.tyLeHo() + "%");
        } else {
            the(0, "Đã thu", daThu, "");
            the(1, "Số hộ đã đóng góp", ketQua.soHoDaDong() + " hộ", "");
            the(2, "Trung bình mỗi hộ đã đóng",
                    SoTien.dinhDangDong(ketQua.trungBinhMoiHo()), "");
        }
    }

    /** Lọc các hộ theo ô tìm và trạng thái, không đọc lại CSDL. */
    private void hienCacHo() {
        if (dangNap || ketQua == null) {
            return;
        }
        boolean batBuoc =
                ketQua.khoanPhi().loai() == LoaiKhoanPhi.BAT_BUOC;
        String tuKhoa = oTimKiem.getText();
        String loc = locTrangThai.getValue();
        List<HoThuKhoan> khop = loc(ketQua.cacHo(), loc, tuKhoa);
        boolean dangLoc = !tuKhoa.isBlank() || !TAT_CA.equals(loc);
        String cau = ketQua.cacHo().isEmpty() || !dangLoc
                ? batBuoc ? "Không có hộ nào phải nộp khoản này." : CHUA_GOP
                : tuKhoa.isBlank() ? CHUA_DONG.equals(loc)
                        ? "Mọi hộ đã đóng khoản này."
                        : "Chưa có hộ nào đóng khoản này."
                : GiaoDienChung.cauBangTrong(tuKhoa, "", "hộ");
        bangHo.setPlaceholder(new Label(cau));
        CotBang.napGiuCho(bangHo, khop, h -> h);
        bangHo.sort();
        nhanSoDong.setText(GiaoDienChung.soDong(khop.size(),
                ketQua.cacHo().size(), "hộ"));
        nutXuat.setDisable(khop.isEmpty());
    }

    /**
     * Lọc danh sách hộ của một khoản.
     *
     * @param cacHo mọi hộ của khoản
     * @param trangThai {@link #TAT_CA}, {@link #CHUA_DONG} hoặc
     *         {@link #DA_DONG}
     * @param tuKhoa mã căn hộ hoặc tên chủ hộ, không cần dấu
     * @return các hộ khớp cả hai điều kiện
     */
    static List<HoThuKhoan> loc(List<HoThuKhoan> cacHo, String trangThai,
            String tuKhoa) {
        return cacHo.stream()
                .filter(h -> TAT_CA.equals(trangThai)
                        || trangThai(h).equals(trangThai))
                .filter(h -> TimKiem.khop(h.maCanHo(), tuKhoa)
                        || TimKiem.khop(h.tenChuHo(), tuKhoa))
                .toList();
    }

    @FXML
    private void xuatExcel() {
        boolean tongQuan = ketQua == null;
        KhoanPhi khoan = chonKhoan.getValue();
        YearMonth thang = chonThang.getValue();
        List<TongQuanKhoanThu> cacDong = List.copyOf(bangKhoan.getItems());
        List<HoThuKhoan> cacHo = List.copyOf(bangHo.getItems());
        List<String> thongTin = new ArrayList<>(List.of(
                "Thống kê theo khoản thu: " + khoan.ten(),
                (thang == null ? "" : "Tháng " + THANG.format(thang) + ". ")
                        + cachTinh.getText()));
        if (!tongQuan && cacHo.size() < ketQua.cacHo().size()) {
            thongTin.add("Đang lọc: " + nhanSoDong.getText());
        }
        String ten = "thong-ke-" + (tongQuan ? "khoan-thu"
                : LuuExcel.tenTep(khoan.ten()))
                + (thang == null ? "" : "-" + thang);
        LuuExcel.luu(nutXuat, ten, "Đã xuất thống kê", tep -> {
            if (tongQuan) {
                XuatExcel.xuatBang(tep, "Tong quan",
                        List.of("Khoản thu", "Phải thu", "Đã thu",
                                "Còn thiếu", "Tỷ lệ đã thu"),
                        thongTin, dongTongQuan(cacDong));
            } else {
                boolean batBuoc = khoan.loai() == LoaiKhoanPhi.BAT_BUOC;
                XuatExcel.xuatBang(tep, "Tung ho", batBuoc
                        ? List.of("STT", "Mã căn hộ", "Chủ hộ", "Phải nộp",
                                "Đã nộp", "Ngày nộp", "Trạng thái")
                        : List.of("STT", "Mã căn hộ", "Chủ hộ",
                                "Tổng đã đóng", "Ngày nộp gần nhất"),
                        thongTin, dongCacHo(cacHo, batBuoc));
            }
        });
    }

    /**
     * Các dòng của bảng tổng quan trong tệp Excel.
     *
     * @param cacDong các dòng đang xem, đã có dòng tổng
     * @return ô tiền là số
     */
    static List<List<Object>> dongTongQuan(List<TongQuanKhoanThu> cacDong) {
        List<List<Object>> ketQua = new ArrayList<>();
        for (TongQuanKhoanThu d : cacDong) {
            ketQua.add(List.of(d.tenKhoan(), d.phaiThu(), d.daThu(),
                    d.conThieu(), d.tyLe() + "%"));
        }
        return ketQua;
    }

    /**
     * Các dòng của bảng từng hộ trong tệp Excel, cuối cùng là dòng cộng.
     *
     * @param cacHo các hộ đang xem
     * @param batBuoc khoản bắt buộc thì có Phải nộp, Trạng thái
     * @return ô tiền là số
     */
    static List<List<Object>> dongCacHo(List<HoThuKhoan> cacHo,
            boolean batBuoc) {
        List<List<Object>> ketQua = new ArrayList<>();
        BigDecimal phaiNop = BigDecimal.ZERO;
        BigDecimal daNop = BigDecimal.ZERO;
        for (HoThuKhoan h : cacHo) {
            daNop = daNop.add(h.daNop());
            if (batBuoc) {
                phaiNop = phaiNop.add(h.phaiNop());
                ketQua.add(List.of(ketQua.size() + 1, h.maCanHo(),
                        h.tenChuHo(), h.phaiNop(), h.daNop(), ngay(h),
                        trangThai(h)));
            } else {
                ketQua.add(List.of(ketQua.size() + 1, h.maCanHo(),
                        h.tenChuHo(), h.daNop(), ngay(h)));
            }
        }
        ketQua.add(batBuoc
                ? List.of("", "", "Tổng cộng", phaiNop, daNop, "", "")
                : List.of("", "", "Tổng cộng", daNop, ""));
        return ketQua;
    }
}
