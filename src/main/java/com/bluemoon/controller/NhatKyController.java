package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.TraCuuNhatKyDaoJdbc;
import com.bluemoon.model.LocNhatKy;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.TrangDuLieu;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NhatKyService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.LuoiThongTin;
import com.bluemoon.util.Ngay;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/** Màn hình xem nhật ký thao tác, chỉ Quản trị viên (TS-002). */
public class NhatKyController {

    /** Bảng hẹp hơn mức này thì bớt cột nội dung thay đổi. */
    private static final double BANG_HEP = 760;

    /** Cửa sổ nhỏ nhất: người thực hiện đọc ở phần chi tiết. */
    private static final double BANG_NHO = 500;

    private static final DateTimeFormatter DINH_DANG_THOI_DIEM =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String MOI_NGUOI = "Mọi người";

    /** Số ký tự của nội dung hiện trong bảng. */
    private static final int DAI_TOI_DA = 80;

    /** Thứ tự ghi nhật ký, cũ trước; bảng có thể đang xếp theo cột khác. */
    private static final Comparator<NhatKy> CU_TRUOC = Comparator
            .comparing(NhatKy::thoiDiem).thenComparing(NhatKy::id);

    private final NhatKyService nhatKyService;

    @FXML private DatePicker oTuNgay;
    @FXML private DatePicker oDenNgay;
    @FXML private ComboBox<String> chonNguoi;
    @FXML private ComboBox<ThaoTac> chonThaoTac;
    @FXML private TextField oTimKiem;
    @FXML private Label nhanSoDong;
    @FXML private Button nutXemThem;
    @FXML private Label bangTrong;
    @FXML private TableView<NhatKy> bangNhatKy;
    @FXML private TableColumn<NhatKy, String> cotThoiDiem;
    @FXML private TableColumn<NhatKy, String> cotNguoiDung;
    @FXML private TableColumn<NhatKy, String> cotThaoTac;
    @FXML private TableColumn<NhatKy, String> cotDoiTuong;
    @FXML private TableColumn<NhatKy, String> cotNoiDung;
    @FXML private ScrollPane cuonTrang;
    @FXML private VBox khungChiTiet;
    @FXML private Label tieuDeChiTiet;
    @FXML private GridPane luoiChiTiet;
    @FXML private TextArea oChiTiet;
    @FXML private Label thongBaoLoi;

    /** Đang đổi nhiều ô lọc cùng lúc thì chưa tải lại. */
    private boolean dangDat;

    /** Dùng DAO JDBC mặc định. */
    public NhatKyController() {
        this(new NhatKyService(new TraCuuNhatKyDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param nhatKyService đọc nhật ký
     */
    NhatKyController(NhatKyService nhatKyService) {
        this.nhatKyService = nhatKyService;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(
                thongBaoLoi.visibleProperty());
        nutXemThem.managedProperty().bind(nutXemThem.visibleProperty());
        cauHinhBang();
        LocNhatKy macDinh = LocNhatKy.macDinh(LocalDate.now());
        Ngay.ganDinhDang(oTuNgay);
        Ngay.ganDinhDang(oDenNgay);
        Ngay.dat(oTuNgay, macDinh.tuNgay());
        Ngay.dat(oDenNgay, macDinh.denNgay());
        chonNguoi.getItems().setAll(MOI_NGUOI);
        chonNguoi.setValue(MOI_NGUOI);
        // Mục đầu null là "Mọi thao tác".
        chonThaoTac.getItems().add(null);
        chonThaoTac.getItems().addAll(ThaoTac.values());
        GiaoDienChung.mucTatCa(chonThaoTac, "Mọi thao tác",
                ThaoTac::getNhan);
        oTuNgay.valueProperty().addListener((o, cu, moi) -> loc());
        oDenNgay.valueProperty().addListener((o, cu, moi) -> loc());
        chonNguoi.valueProperty().addListener((o, cu, moi) -> loc());
        chonThaoTac.valueProperty().addListener((o, cu, moi) -> loc());
        GiaoDienChung.khiNgungGo(oTimKiem, this::loc);
        taiLai();
    }

    private void cauHinhBang() {
        cotThoiDiem.setCellValueFactory(c -> new SimpleStringProperty(
                DINH_DANG_THOI_DIEM.format(c.getValue().thoiDiem())));
        cotNguoiDung.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().tenDangNhap()));
        cotThaoTac.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().thaoTac().getNhan()));
        cotDoiTuong.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().doiTuong()));
        cotNoiDung.setCellValueFactory(c -> new SimpleStringProperty(
                rutGon(c.getValue().noiDung())));
        // Cửa sổ nhỏ: mọi cột đều co và xuống dòng, nhường chỗ cho cột nội
        // dung thay đổi.
        for (TableColumn<NhatKy, String> cot : List.of(cotThoiDiem,
                cotNguoiDung, cotThaoTac, cotDoiTuong, cotNoiDung)) {
            CotBang.hienDuNoiDung(cot);
        }
        CotBang.gianTheoBang(bangNhatKy, cotThoiDiem, cotNguoiDung,
                cotThaoTac, cotDoiTuong, cotNoiDung);
        GiaoDienChung.tabRaKhoiO(oChiTiet);
        bangNhatKy.getSelectionModel().selectedItemProperty().addListener(
                (o, cu, moi) -> {
                    hienChiTiet(moi);
                    if (moi != null && bangNhatKy.isFocused()) {
                        Platform.runLater(() -> GiaoDienChung.cuonToi(
                                cuonTrang, khungChiTiet));
                    }
                });
        hienChiTiet(null);
        khungChiTiet.managedProperty().bind(
                khungChiTiet.visibleProperty());
        // Chi tiết đã ở ngay bên cạnh thì bảng không cần cột nội dung.
        bangNhatKy.widthProperty().addListener((o, cu, moi) -> {
            cotNoiDung.setVisible(moi.doubleValue() >= BANG_HEP);
            cotNguoiDung.setVisible(moi.doubleValue() >= BANG_NHO);
        });
    }

    private void hienChiTiet(NhatKy dong) {
        khungChiTiet.setVisible(dong != null);
        if (dong != null) {
            tieuDeChiTiet.setText(dong.thaoTac().getNhan());
            Map<String, String> cacO = new LinkedHashMap<>();
            cacO.put("Thời điểm",
                    DINH_DANG_THOI_DIEM.format(dong.thoiDiem()));
            cacO.put("Người thực hiện", dong.tenDangNhap());
            cacO.put("Đối tượng", dong.doiTuong());
            LuoiThongTin.hien(luoiChiTiet, cacO);
        }
        oChiTiet.setText(noiDungDayDu(dong));
    }

    /** Đọc lại nhật ký, giữ bộ lọc và số dòng đang xem. */
    @FXML
    private void taiLai() {
        try {
            String dangChon = chonNguoi.getValue();
            List<String> cacNguoi = nhatKyService.cacNguoiThucHien();
            dangDat = true;
            GiaoDienChung.napMuc(chonNguoi, MOI_NGUOI, cacNguoi,
                    cacNguoi.contains(dangChon) ? dangChon : MOI_NGUOI);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
            return;
        } finally {
            dangDat = false;
        }
        tai(Math.max(TrangDuLieu.SO_DONG, bangNhatKy.getItems().size()));
    }

    /** Bộ lọc đổi: xem lại từ dòng mới nhất. */
    private void loc() {
        if (!dangDat) {
            tai(TrangDuLieu.SO_DONG);
        }
    }

    private void tai(int soDong) {
        thongBaoLoi.setVisible(false);
        LoiDuoiO.an(oDenNgay);
        if (!Ngay.hopLe(oTuNgay, oDenNgay)) {
            return;
        }
        try {
            TrangDuLieu<NhatKy> trang =
                    nhatKyService.tim(boLoc(), null, soDong);
            CotBang.daTai(bangNhatKy);
            bangTrong.setText(cauBangTrong(boLoc(), LocalDate.now()));
            CotBang.napGiuCho(bangNhatKy, trang.cacDong(), NhatKy::id);
            CotBang.chonDongDau(bangNhatKy);
            hienSoDong(trang.tong());
        } catch (IllegalArgumentException loi) {
            LoiDuoiO.hien(oDenNgay, loi.getMessage());
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /** Lấy tiếp các dòng cũ hơn, giữ nguyên chỗ đang xem. */
    @FXML
    private void xemThem() {
        List<NhatKy> dangCo = bangNhatKy.getItems();
        if (dangCo.isEmpty()) {
            return;
        }
        try {
            int cuNhat = dangCo.stream().min(CU_TRUOC).orElseThrow().id();
            TrangDuLieu<NhatKy> trang = nhatKyService.tim(boLoc(), cuNhat,
                    TrangDuLieu.SO_DONG);
            thongBaoLoi.setVisible(false);
            dangCo.addAll(trang.cacDong());
            hienSoDong(trang.tong());
        } catch (IllegalArgumentException loi) {
            LoiDuoiO.hien(oDenNgay, loi.getMessage());
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            // Giữ các dòng đã tải, chỉ báo phần sau chưa lấy được.
            thongBaoLoi.setText(loi.getMessage());
            thongBaoLoi.setVisible(true);
        }
    }

    /**
     * Câu trong bảng khi không có dòng nào.
     *
     * @param loc bộ lọc đang dùng
     * @param homNay ngày hôm nay
     * @return chưa đổi bộ lọc thì nói vì sao trống, đã lọc thì nói cách bỏ
     */
    static String cauBangTrong(LocNhatKy loc, LocalDate homNay) {
        LocNhatKy macDinh = LocNhatKy.macDinh(homNay);
        boolean chuaLoc = loc.tenDangNhap() == null && loc.thaoTac() == null
                && (loc.tuKhoa() == null || loc.tuKhoa().isBlank())
                && macDinh.tuNgay().equals(loc.tuNgay())
                && macDinh.denNgay().equals(loc.denNgay());
        return chuaLoc ? "30 ngày qua chưa có thao tác nào. Chọn “Từ ngày” sớm "
                + "hơn để xem các thao tác cũ."
                : "Không tìm thấy thao tác phù hợp. Chọn khoảng ngày rộng hơn "
                + "hoặc bỏ bớt điều kiện lọc.";
    }

    private LocNhatKy boLoc() {
        return new LocNhatKy(oTuNgay.getValue(), oDenNgay.getValue(),
                MOI_NGUOI.equals(chonNguoi.getValue()) ? null
                        : chonNguoi.getValue(),
                chonThaoTac.getValue(), oTimKiem.getText());
    }

    private void hienSoDong(int tong) {
        int dangHien = bangNhatKy.getItems().size();
        nhanSoDong.setText(GiaoDienChung.soDong(dangHien, tong, "dòng"));
        nutXemThem.setVisible(dangHien < tong);
    }

    private void hienLoi(String cau) {
        bangNhatKy.getItems().clear();
        nhanSoDong.setText("");
        nutXemThem.setVisible(false);
        CotBang.chuaTaiDuoc(bangNhatKy);
        thongBaoLoi.setText(cau);
        thongBaoLoi.setVisible(true);
    }

    /**
     * Nội dung dài thì cắt bớt trong bảng, để một dòng không chiếm cả bảng;
     * đọc đủ ở ô dưới bảng.
     *
     * @param noiDung nội dung thay đổi
     * @return chữ hiện trong bảng
     */
    static String rutGon(String noiDung) {
        return noiDung == null || noiDung.length() <= DAI_TOI_DA ? noiDung
                : noiDung.substring(0, DAI_TOI_DA).strip() + "…";
    }

    /**
     * Nội dung đầy đủ của một dòng, đọc và chép được.
     *
     * @param dong dòng đang chọn, {@code null} khi chưa chọn
     * @return chữ hiện ở ô chi tiết
     */
    static String noiDungDayDu(NhatKy dong) {
        return dong == null || dong.noiDung() == null ? "" : dong.noiDung();
    }
}
