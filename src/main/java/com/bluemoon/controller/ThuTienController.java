package com.bluemoon.controller;

import com.bluemoon.dao.BienLaiDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.LoiPhieuChuaRo;
import com.bluemoon.dao.PhieuThuDaoJdbc;
import com.bluemoon.dao.TraCuuPhiDaoJdbc;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.DongGopService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.LoiPhieuDaLuuTruoc;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.service.TraCuuPhiService.KetQuaCongNo;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DinhDangTien;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.MotBuoc;
import com.bluemoon.util.MucDo;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.OChonHo;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Màn thu các khoản bắt buộc của một hộ (US-011). */
public class ThuTienController {

    private static final Locale VI = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Bảng nợ cao tới mức này rồi mới cuộn, khoảng năm khoản. */
    private static final double CAO_BANG_NO = 240;

    /** Bề rộng tên quỹ và ô tiền quỹ, tính bằng điểm ảnh. */
    private static final double RONG_O_QUY = 240;
    private final TraCuuPhiService traCuu;
    private final DongGopService dongGop;
    private final Map<Integer, TextField> oQuy = new LinkedHashMap<>();
    /** Tên quỹ theo mã, để câu báo nêu đúng quỹ. */
    private final Map<Integer, String> tenQuy = new LinkedHashMap<>();
    /** Phiếu chưa rõ do chính form này gửi đi lưu, nội dung còn trên form. */
    private PhieuChuaRo phieuCuaForm;
    /** Đang nạp lại danh sách hộ, chưa phải người dùng đổi hộ. */
    private boolean dangCapNhat;
    @FXML private ScrollPane cuon;
    @FXML private MotBuoc buocHo;
    @FXML private MotBuoc buocKhoan;
    @FXML private MotBuoc buocHinhThuc;
    @FXML private HBox hangDaChon;
    @FXML private ComboBox<HoTraCuuPhi> oHo;
    @FXML private TableView<HoTraCuuPhi> bangHoNo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotNoCanHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotNoChuHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotNoSoThang;
    @FXML private TableColumn<HoTraCuuPhi, String> cotNoSoKhoan;
    @FXML private TableColumn<HoTraCuuPhi, String> cotNoTong;
    @FXML private Label nhanCongNo;
    @FXML private TableView<DongNo> bangNo;
    @FXML private TableColumn<DongNo, Boolean> cotChon;
    @FXML private TableColumn<DongNo, String> cotThang;
    @FXML private TableColumn<DongNo, String> cotKhoan;
    @FXML private TableColumn<DongNo, String> cotTien;
    @FXML private VBox danhSachQuy;
    @FXML private ComboBox<HinhThucThanhToan> oHinhThuc;
    @FXML private TextField oNguoiNop;
    @FXML private TextField oGhiChu;
    @FXML private Button nutBoChon;
    @FXML private Button nutThuTatCa;
    @FXML private Button nutXacNhan;
    @FXML private Label nhanCanLam;
    @FXML private Label nhanDaChon;
    @FXML private Label nhanTongNo;
    @FXML private Label nhanTongPhieu;
    @FXML private Label nhanHoThu;
    @FXML private Label nhanNgayThu;
    @FXML private Label loi;
    @FXML private Label thanhCong;
    @FXML private HBox hangThongBao;
    @FXML private Button nutInBienLai;
    private final InBienLai inBienLai = new InBienLai(
            new BienLaiService(new BienLaiDaoJdbc()),
            this::chuaInDuoc, this::hienThanhCong);

    /** Dùng các DAO JDBC mặc định. */
    public ThuTienController() {
        this(new TraCuuPhiService(new TraCuuPhiDaoJdbc()),
                new DongGopService(new HoGiaDinhDaoJdbc(),
                        new KhoanPhiDaoJdbc(), new PhieuThuDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param traCuu đọc hộ và công nợ
     * @param dongGop lập phiếu thu
     */
    ThuTienController(TraCuuPhiService traCuu, DongGopService dongGop) {
        this.traCuu = traCuu;
        this.dongGop = dongGop;
    }

    @FXML
    private void initialize() {
        // Vài khoản nợ thì hiện hết, nhiều khoản mới cuộn trong bảng.
        bangNo.minHeightProperty().bind(Bindings.min(
                bangNo.prefHeightProperty(), CAO_BANG_NO));
        loi.managedProperty().bind(loi.visibleProperty());
        thanhCong.managedProperty().bind(thanhCong.visibleProperty());
        InBienLai.ganHang(hangThongBao, nutInBienLai);
        nhanCanLam.managedProperty().bind(nhanCanLam.visibleProperty());
        hangDaChon.visibleProperty().bind(
                nhanDaChon.textProperty().isNotEmpty());
        hangDaChon.managedProperty().bind(hangDaChon.visibleProperty());
        nhanDaChon.setText("");
        OChonHo.gan(oHo, HoTraCuuPhi::maCanHo, HoTraCuuPhi::tenChuHo);
        oHinhThuc.getItems().setAll(HinhThucThanhToan.values());
        oHinhThuc.setConverter(new StringConverter<>() {
            @Override public String toString(HinhThucThanhToan h) {
                return h == null ? "" : h.getNhan();
            }
            @Override public HinhThucThanhToan fromString(String s) {
                return null;
            }
        });
        oHinhThuc.setValue(null);
        oHinhThuc.valueProperty().addListener((o, cu, moi) -> hienBuoc());
        cauHinhBangHoNo();
        bangNo.setEditable(true);
        cotChon.setCellValueFactory(c -> c.getValue().chon);
        cotChon.setCellFactory(CheckBoxTableCell.forTableColumn(cotChon));
        cotThang.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().no.nhanDotThu()));
        cotKhoan.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().no.nhanKhoanPhi()));
        cotTien.setCellValueFactory(c -> new SimpleStringProperty(tien(
                c.getValue().no.soTien())));
        oHo.valueProperty().addListener((obs, cu, moi) -> {
            if (dangCapNhat) {
                return;
            }
            if (cu != null && (moi == null || cu.hoId() != moi.hoId())) {
                oQuy.values().forEach(TextField::clear);
                // Câu báo và nút In biên lai là của hộ trước.
                anThongBao();
                hienNgayDuKien();
            }
            nhanHoThu.setText(moi == null ? CauBaoThuPhi.nhanHo(null, null)
                    : CauBaoThuPhi.nhanHo(moi.maCanHo(), moi.tenChuHo()));
            if (moi == null && cu != null) {
                docHoNo();
            }
            taiCongNo(moi);
            nhacPhieuChuaRo();
        });
        hienNgayDuKien();
        for (Button nut : List.of(nutBoChon, nutThuTatCa)) {
            nut.managedProperty().bind(nut.visibleProperty());
            nut.visibleProperty().bind(oHo.valueProperty().isNotNull());
        }
        nutBoChon.setDisable(true);
        taiLai();
        FormNhapDo.theoDoi(this::duLieuNhap);
        FormNhapDo.nhacKhiRoi(CauBaoThuPhi::nhacPhieuChuaRo);
    }

    /**
     * Chưa chọn hộ thì hiện các hộ còn nợ để bấm chọn. Không tự chọn sẵn
     * hộ nào, tránh thu nhầm.
     */
    private void cauHinhBangHoNo() {
        cotNoCanHo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().maCanHo()));
        cotNoChuHo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().tenChuHo()));
        cotNoSoThang.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().soThangNo() + " tháng"));
        NhanTrangThai.gan(cotNoSoThang, chu -> MucDo.noThang(
                Integer.parseInt(chu.split(" ")[0])));
        cotNoSoKhoan.setCellValueFactory(c -> new SimpleStringProperty(
                String.valueOf(c.getValue().soKhoanNo())));
        cotNoTong.setCellValueFactory(c -> new SimpleStringProperty(
                tien(c.getValue().tongNo())));
        bangHoNo.setPlaceholder(new Label(
                "Không còn hộ nào nợ khoản bắt buộc."));
        bangHoNo.visibleProperty().bind(oHo.valueProperty().isNull());
        bangNo.visibleProperty().bind(bangHoNo.visibleProperty().not());
        for (TableView<?> bang : List.of(bangHoNo, bangNo)) {
            bang.managedProperty().bind(bang.visibleProperty());
        }
        GiaoDienChung.khiChonDong(bangHoNo, oHo::setValue);
    }

    /** Đọc lại các hộ còn nợ khi vừa bỏ chọn một hộ. */
    private void docHoNo() {
        try {
            hienHoNo(traCuu.timHo(""));
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            bangHoNo.getItems().clear();
            CotBang.chuaTaiDuoc(bangHoNo);
            hienLoi(CauBaoThuPhi.khiDoc(e));
        }
    }

    private void hienHoNo(List<HoTraCuuPhi> ds) {
        CotBang.daTai(bangHoNo);
        bangHoNo.getItems().setAll(ds.stream().filter(HoTraCuuPhi::conNo)
                .sorted(HoTraCuuPhi.NO_LAU_TRUOC).toList());
    }

    /** Ngày đổi theo {@link HomNay} khi phần mềm mở qua đêm. */
    private void hienNgayDuKien() {
        nhanNgayThu.textProperty().bind(Bindings.createStringBinding(
                () -> "Ngày thu dự kiến: "
                        + HomNay.ngay().get().format(NGAY), HomNay.ngay()));
    }

    /**
     * Chọn sẵn hộ từ tab Tra cứu phí. Đang nhập dở phiếu của hộ khác thì
     * hỏi trước.
     *
     * @param ho hộ cần thu
     * @return {@code false} khi người dùng muốn giữ phiếu đang nhập
     */
    boolean moHo(HoTraCuuPhi ho) {
        HoTraCuuPhi dangChon = oHo.getValue();
        if (dangChon != null && dangChon.hoId() == ho.hoId()) {
            return true;
        }
        if (dangNhap()) {
            if (!HopThoai.xacNhan("Bỏ phiếu đang nhập?", "Tab “Thu khoản bắt "
                    + "buộc” còn phiếu nhập dở"
                    + (dangChon == null ? "" : " của hộ " + dangChon.maCanHo())
                    + ". Nếu thu hộ " + ho.maCanHo() + ", phiếu đó phải nhập "
                    + "lại.",
                    "Bỏ phiếu đó", "Giữ lại")) {
                return false;
            }
            xoaFormDaLuu();
        }
        HoTraCuuPhi trongO = oHo.getItems().stream()
                .filter(h -> h.hoId() == ho.hoId()).findFirst().orElse(ho);
        oHo.setValue(trongO);
        cuon.setVvalue(0);
        return true;
    }

    private boolean dangNhap() {
        return bangNo.getItems().stream().anyMatch(d -> d.chon.get())
                || oQuy.values().stream().anyMatch(
                        o -> !FormNhapDo.gon(o.getText()).isEmpty())
                || oHinhThuc.getValue() != null
                || !FormNhapDo.gon(oNguoiNop.getText()).isEmpty()
                || !FormNhapDo.gon(oGhiChu.getText()).isEmpty();
    }

    /** Dữ liệu chưa lưu; hộ đang chọn chỉ để xem nên không tính. */
    private List<Object> duLieuNhap() {
        return Arrays.asList(
                bangNo.getItems().stream().filter(d -> d.chon.get())
                        .map(d -> d.no.phaiNopId()).toList(),
                oQuy.values().stream().map(o -> FormNhapDo.gon(o.getText()))
                        .filter(chu -> !chu.isEmpty()).toList(),
                oHinhThuc.getValue(), FormNhapDo.gon(oNguoiNop.getText()),
                FormNhapDo.gon(oGhiChu.getText()));
    }

    /** Đọc lại danh sách hộ, quỹ và công nợ, giữ mọi thứ đang nhập. */
    @FXML public void taiLai() {
        anThongBao();
        capNhat();
    }

    /** Như {@link #taiLai()} nhưng giữ câu báo và nút In biên lai. */
    void capNhat() {
        try {
            HoTraCuuPhi cu = oHo.getValue();
            Set<Integer> dangChon = bangNo.getItems().stream()
                    .filter(d -> d.chon.get()).map(d -> d.no.phaiNopId())
                    .collect(Collectors.toSet());
            Map<Integer, String> dangGo = new HashMap<>();
            oQuy.forEach((ma, o) -> dangGo.put(ma, o.getText()));
            List<HoTraCuuPhi> ds = traCuu.timHo("");
            List<KhoanPhi> cacQuy = dongGop.quyDangMo();
            HoTraCuuPhi giu = cu == null ? null : ds.stream()
                    .filter(h -> h.hoId() == cu.hoId())
                    .findFirst()
                    .orElse(null);
            hienHoNo(ds);
            dangCapNhat = giu != null;
            oHo.getItems().setAll(ds);
            oHo.setValue(giu);
            dangCapNhat = false;
            taoDanhSachQuy(cacQuy);
            oQuy.forEach((ma, o) -> o.setText(dangGo.getOrDefault(ma, "")));
            taiCongNo(giu);
            bangNo.getItems().forEach(d -> d.chon.set(
                    dangChon.contains(d.no.phaiNopId())));
            nhacPhieuChuaRo();
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            CotBang.chuaTaiDuoc(bangNo);
            CotBang.chuaTaiDuoc(bangHoNo);
            hienNut();
            hienLoi(CauBaoThuPhi.khiDoc(e));
        } finally {
            dangCapNhat = false;
        }
    }

    private void taiCongNo(HoTraCuuPhi ho) {
        bangNo.getItems().clear();
        nhanDaChon.setText("");
        nhanCongNo.setText(ho == null ? "Tổng còn nợ" : "Còn nợ");
        nhanTongNo.setText(tien(ho != null ? BigDecimal.ZERO
                : bangHoNo.getItems().stream().map(HoTraCuuPhi::tongNo)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)));
        buocKhoan.setTen(ho == null ? "Chọn hộ còn nợ" : "Khoản thu");
        capNhatQuyChuyenDi(ho != null && !ho.dangO());
        CotBang.daTai(bangNo);
        bangNo.setPlaceholder(new Label(
                "Hộ không còn khoản bắt buộc nào chưa nộp."));
        if (ho == null) {
            capNhatTong();
            return;
        }
        try {
            KetQuaCongNo kq = traCuu.layCongNoCuaHo(ho.hoId());
            List<DongNo> ds = new ArrayList<>();
            for (KhoanNo n : kq.cacKhoanNo()) {
                DongNo dong = new DongNo(n);
                dong.chon.addListener((obs, cu, moi) -> {
                    anLoi();
                    nhanDaChon.setText("");
                    capNhatTong();
                });
                ds.add(dong);
            }
            bangNo.getItems().setAll(ds);
            nhanTongNo.setText(tien(kq.tongNo()));
            capNhatTong();
        } catch (LoiKhongCoQuyen | LoiCsdl | IllegalArgumentException e) {
            CotBang.chuaTaiDuoc(bangNo);
            nhanTongNo.setText("–");
            capNhatTong();
            hienLoi(CauBaoThuPhi.khiDoc(e));
        }
    }

    private void taoDanhSachQuy(List<KhoanPhi> ds) {
        danhSachQuy.getChildren().clear();
        oQuy.clear();
        tenQuy.clear();
        for (KhoanPhi q : ds) {
            TextField o = new TextField();
            o.setPromptText("VD: 50.000");
            DinhDangTien.gan(o);
            o.setPrefWidth(RONG_O_QUY);
            o.textProperty().addListener((obs, cu, moi) -> capNhatTong());
            oQuy.put(q.id(), o);
            tenQuy.put(q.id(), q.ten());
            Label ten = new Label(q.ten());
            ten.setWrapText(true);
            ten.setMinHeight(Region.USE_PREF_SIZE);
            // Câu lỗi dưới ô dài thì xuống dòng, không đẩy lệch cột tên.
            ten.setMinWidth(RONG_O_QUY);
            ten.setMaxWidth(RONG_O_QUY);
            VBox khoiO = new VBox(4, o, DongGopController.nhanMucDeNghi(q, o));
            HBox.setHgrow(khoiO, Priority.ALWAYS);
            o.setMaxWidth(RONG_O_QUY);
            HBox dong = new HBox(12, ten, khoiO);
            dong.setAlignment(Pos.BASELINE_LEFT);
            danhSachQuy.getChildren().add(dong);
        }
    }

    /**
     * Thu mọi khoản hộ đang nợ trong một lần (AC-033): chọn hết, hỏi lại
     * một lần rồi lập phiếu ngay. Chưa chọn hình thức thì báo ở ô đó, các
     * khoản vẫn được chọn sẵn.
     */
    @FXML public void thuTatCa() {
        anThongBao();
        if (oHo.getValue() != null && bangNo.getItems().isEmpty()) {
            return;
        }
        bangNo.getItems().forEach(d -> d.chon.set(true));
        PhieuNhap phieu = docPhieu();
        if (phieu == null) {
            if (oHo.getValue() != null) {
                nhanDaChon.setText(cauDaChon(bangNo.getItems().size(),
                        bangNo.getItems().stream().map(d -> d.no.soTien())
                                .reduce(BigDecimal.ZERO, BigDecimal::add)));
            }
            return;
        }
        Map<String, BigDecimal> cacQuy = new LinkedHashMap<>();
        phieu.tienQuy().forEach((ma, so) -> cacQuy.put(tenQuy.get(ma), so));
        if (HopThoai.hoiLai("Thu tất cả của hộ "
                + oHo.getValue().maCanHo() + "?",
                noiDungThuTatCa(oHo.getValue(), phieu.khoan().size(),
                        phieu.tongKhoan(), cacQuy,
                        oHinhThuc.getValue().getNhan()),
                "Thu " + tien(phieu.tong()), "Hủy")) {
            luuPhieu(phieu);
        }
    }

    /**
     * Nội dung hộp hỏi trước khi thu tất cả.
     *
     * @param ho hộ đang thu
     * @param soKhoan số khoản bắt buộc
     * @param tongKhoan tổng các khoản bắt buộc
     * @param cacQuy tiền quỹ đã gõ, theo tên quỹ
     * @param hinhThuc hình thức thanh toán
     * @return hộ, số khoản, quỹ nếu có, tổng tiền, hình thức
     */
    static String noiDungThuTatCa(HoTraCuuPhi ho, int soKhoan,
            BigDecimal tongKhoan, Map<String, BigDecimal> cacQuy,
            String hinhThuc) {
        StringBuilder cau = new StringBuilder(CauBaoThuPhi.nhanHo(
                ho.maCanHo(), ho.tenChuHo()))
                .append("\n").append(soKhoan).append(" khoản bắt buộc: ")
                .append(tien(tongKhoan));
        BigDecimal tong = tongKhoan;
        for (var quy : cacQuy.entrySet()) {
            cau.append("\nĐóng góp ").append(quy.getKey()).append(": ")
                    .append(tien(quy.getValue()));
            tong = tong.add(quy.getValue());
        }
        return cau.append("\nTổng phiếu: ").append(tien(tong))
                .append("\nHình thức: ").append(hinhThuc).toString();
    }

    /** Câu nhắc khi "Thu tất cả" còn thiếu thông tin trên form. */
    static String cauDaChon(int soKhoan, BigDecimal tong) {
        return "Đã chọn " + soKhoan + " khoản, tổng " + tien(tong) + ". Điền ô "
                + "còn thiếu rồi bấm “Xác nhận thu”.";
    }

    @FXML public void boChon() {
        bangNo.getItems().forEach(d -> d.chon.set(false));
    }

    /** Nội dung phiếu đọc từ form, đã kiểm các ô. */
    private record PhieuNhap(List<DongPhieuThu> khoan,
            Map<Integer, BigDecimal> tienQuy) {

        private BigDecimal tongKhoan() {
            return khoan.stream().map(DongPhieuThu::soTien)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        private BigDecimal tong() {
            return tienQuy.values().stream()
                    .reduce(tongKhoan(), BigDecimal::add);
        }
    }

    /** Đọc form; có ô sai thì báo ở ô đó và trả về {@code null}. */
    private PhieuNhap docPhieu() {
        List<DongPhieuThu> dong = new ArrayList<>();
        for (DongNo d : bangNo.getItems()) {
            if (d.chon.get()) {
                dong.add(DongPhieuThu.khoanPhaiNop(d.no.khoanPhiId(),
                        d.no.phaiNopId(), d.no.soTien()));
            }
        }
        Map<Integer, BigDecimal> tienQuy = new LinkedHashMap<>();
        Map<TextField, String> oQuySai = new LinkedHashMap<>();
        for (var muc : oQuy.entrySet()) {
            String text = muc.getValue().getText();
            if (text == null || text.isBlank()) continue;
            BigDecimal so = SoTien.doc(text);
            if (so == null) {
                oQuySai.put(muc.getValue(),
                        cauSaiTienQuy(tenQuy.get(muc.getKey()), text));
            } else {
                tienQuy.put(muc.getKey(), so);
            }
        }
        PhieuNhap phieu = new PhieuNhap(dong, tienQuy);
        return CauBaoThuPhi.baoOSai(oHo, oQuySai, oHinhThuc, phieu.tong(),
                cuon) ? null : phieu;
    }

    @FXML public void xacNhanThu() {
        anThongBao();
        PhieuNhap phieu = docPhieu();
        if (phieu != null) {
            luuPhieu(phieu);
        }
    }

    private void luuPhieu(PhieuNhap phieu) {
        HoTraCuuPhi ho = oHo.getValue();
        boolean coPhieuCho = PhieuThuService.phieuChuaRo().isPresent();
        try {
            PhieuThu p = dongGop.thuTien(ho.hoId(), phieu.khoan(),
                    phieu.tienQuy(), oHinhThuc.getValue(), oNguoiNop.getText(),
                    oGhiChu.getText());
            phieuCuaForm = null;
            xoaFormDaLuu();
            taiCongNo(ho);
            nhanNgayThu.textProperty().unbind();
            nhanNgayThu.setText("Ngày thu: "
                    + p.thoiDiem().toLocalDate().format(NGAY));
            hienThanhCong("Đã lưu phiếu " + p.soBienLai()
                    + " cho hộ " + ho.maCanHo() + ", tổng "
                    + tien(p.tongTien()) + ".");
            inBienLai.hienNut(nutInBienLai, p);
            CauBaoThuPhi.roiNutLuu(nutInBienLai, oHo);
        } catch (LoiPhieuDaLuuTruoc e) {
            daLuuTuLanTruoc(e, ho);
        } catch (LoiNghiepVu | IllegalArgumentException
                | LoiKhongCoQuyen | LoiCsdl e) {
            if (e instanceof LoiPhieuChuaRo moi && !coPhieuCho) {
                phieuCuaForm = moi.phieu();
            }
            // Câu báo từ DAO khi khoản phải nộp đã đổi ở máy khác.
            if (e.getMessage() != null
                    && e.getMessage().endsWith(PhieuThuDaoJdbc.TRA_CUU_LAI)) {
                taiCongNo(ho);
            }
            hienLoi(CauBaoThuPhi.khiLuu(e));
        }
    }

    private void xoaFormDaLuu() {
        oNguoiNop.clear();
        oGhiChu.clear();
        oHinhThuc.setValue(null);
        oQuy.values().forEach(TextField::clear);
        bangNo.getItems().forEach(d -> d.chon.set(false));
    }

    /** Còn phiếu chưa rõ thì nhắc đi kiểm (đổi hộ, tải lại, nhập lại). */
    private void nhacPhieuChuaRo() {
        String nhac = CauBaoThuPhi.nhacPhieuChuaRo();
        if (nhac != null) {
            hienLoi(nhac);
        }
    }

    /**
     * Lần trước thật ra đã lưu. Form còn đúng phiếu đó thì xóa trắng như
     * vừa lưu xong; là phiếu khác thì giữ nguyên để lưu tiếp.
     */
    private void daLuuTuLanTruoc(LoiPhieuDaLuuTruoc loi, HoTraCuuPhi ho) {
        boolean cungPhieu = phieuCuaForm != null
                && phieuCuaForm.phieu().hoId() == ho.hoId();
        phieuCuaForm = null;
        if (cungPhieu) {
            xoaFormDaLuu();
            taiCongNo(ho);
        }
        hienThanhCong(loi.getMessage() + (cungPhieu ? ""
                : CauBaoThuPhi.formConLai(ho.maCanHo())));
        inBienLai.hienNut(nutInBienLai, loi.phieu());
    }

    /** Câu báo tiền quỹ sai cách viết hoặc vượt mức, nêu tên quỹ. */
    static String cauSaiTienQuy(String tenQuy, String chuoi) {
        return tenQuy + ": " + SoTien.loi(chuoi, SoTien.LON_NHAT);
    }

    private void capNhatTong() {
        BigDecimal tong = bangNo.getItems().stream().filter(d -> d.chon.get())
                .map(d -> d.no.soTien())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (oHo.getValue() != null && oHo.getValue().dangO()) {
            for (TextField o : oQuy.values()) {
                BigDecimal so = SoTien.doc(o.getText());
                if (so != null) tong = tong.add(so);
            }
        }
        nhanTongPhieu.setText(tien(tong));
        nutBoChon.setDisable(bangNo.getItems().stream()
                .noneMatch(d -> d.chon.get()));
        hienBuoc();
    }

    /** Ba bước trên màn theo đúng những gì đã chọn, đã nhập. */
    private void hienBuoc() {
        CauBaoThuPhi.hienBuoc(oHo.getValue() != null,
                bangNo.getItems().stream().anyMatch(d -> d.chon.get()),
                oQuy.values(), oHinhThuc.getValue() != null, buocHo,
                buocKhoan, buocHinhThuc);
        hienNut();
    }

    /**
     * Hộ hết nợ thì không có gì để "Thu tất cả"; chưa chọn khoản, chưa
     * nhập quỹ thì chưa thu được. Nút tắt thì chân khung ghi việc cần làm.
     */
    private void hienNut() {
        boolean coNo = !bangNo.getItems().isEmpty();
        boolean coGi = CauBaoThuPhi.daNhap(oQuy.values())
                || bangNo.getItems().stream().anyMatch(d -> d.chon.get());
        nutThuTatCa.setDisable(!coNo);
        nutXacNhan.setDisable(!coGi);
        boolean chuaTai = CotBang.chuaTai(bangNo);
        nhanCanLam.setVisible(!coGi && !chuaTai);
        nhanCanLam.setText(CauBaoThuPhi.canLam(oHo.getValue() != null, coNo,
                oQuy.values().stream().anyMatch(o -> !o.isDisabled())));
    }

    private void capNhatQuyChuyenDi(boolean daChuyenDi) {
        for (TextField o : oQuy.values()) {
            o.setDisable(daChuyenDi);
            if (daChuyenDi) o.clear();
        }
    }

    private void hienThanhCong(String s) {
        loi.setVisible(false);
        thanhCong.setText(s);
        thanhCong.setVisible(true);
        cuonToiThongBao();
    }

    /** Chưa in được thì giữ nút để bấm in lại. */
    private void chuaInDuoc(String s) {
        hienLoi(s);
        nutInBienLai.setVisible(true);
    }

    private void hienLoi(String s) {
        nutInBienLai.setVisible(false);
        thanhCong.setVisible(false); loi.setText(s); loi.setVisible(true);
        cuonToiThongBao();
    }
    /** Thông báo nằm ở đầu vùng cuộn, nút xác nhận ở cuối (ui.md). */
    private void cuonToiThongBao() {
        GiaoDienChung.cuonToiDau(cuon);
    }
    /** Bỏ câu lỗi; còn phiếu chưa rõ thì thay bằng câu nhắc phiếu đó. */
    private void anLoi() {
        String nhac = CauBaoThuPhi.nhacPhieuChuaRo();
        loi.setText(nhac);
        loi.setVisible(nhac != null);
    }
    private void anThongBao() {
        anLoi();
        thanhCong.setVisible(false);
        nutInBienLai.setVisible(false);
        LoiDuoiO.an(oHo);
        LoiDuoiO.an(oHinhThuc);
    }
    private static String tien(BigDecimal n) {
        return NumberFormat.getIntegerInstance(VI).format(n) + " đ";
    }

    private static final class DongNo {
        private final KhoanNo no;
        private final BooleanProperty chon = new SimpleBooleanProperty(false);
        private DongNo(KhoanNo no) { this.no = no; }
    }
}
