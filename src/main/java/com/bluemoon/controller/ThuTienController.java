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
import com.bluemoon.util.DinhDangTien;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.OChonHo;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
    private final TraCuuPhiService traCuu;
    private final DongGopService dongGop;
    private final Map<Integer, TextField> oQuy = new LinkedHashMap<>();
    /** Tên quỹ theo mã, để câu báo nêu đúng quỹ. */
    private final Map<Integer, String> tenQuy = new LinkedHashMap<>();
    /** Phiếu chưa rõ do chính form này gửi đi lưu, nội dung còn trên form. */
    private PhieuChuaRo phieuCuaForm;
    @FXML private ScrollPane cuon;
    @FXML private ComboBox<HoTraCuuPhi> oHo;
    @FXML private TableView<DongNo> bangNo;
    @FXML private TableColumn<DongNo, Boolean> cotChon;
    @FXML private TableColumn<DongNo, String> cotThang;
    @FXML private TableColumn<DongNo, String> cotKhoan;
    @FXML private TableColumn<DongNo, String> cotTien;
    @FXML private VBox danhSachQuy;
    @FXML private ComboBox<HinhThucThanhToan> oHinhThuc;
    @FXML private TextField oNguoiNop;
    @FXML private TextField oGhiChu;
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

    public ThuTienController() {
        PhieuThuDaoJdbc dao = new PhieuThuDaoJdbc();
        traCuu = new TraCuuPhiService(new TraCuuPhiDaoJdbc());
        dongGop = new DongGopService(new HoGiaDinhDaoJdbc(),
                new KhoanPhiDaoJdbc(), dao);
    }

    @FXML
    private void initialize() {
        loi.managedProperty().bind(loi.visibleProperty());
        thanhCong.managedProperty().bind(thanhCong.visibleProperty());
        InBienLai.ganHang(hangThongBao, nutInBienLai);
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
        bangNo.setEditable(true);
        bangNo.setPlaceholder(new Label("Chọn hộ để xem khoản chưa đóng."));
        cotChon.setCellValueFactory(c -> c.getValue().chon);
        cotChon.setCellFactory(CheckBoxTableCell.forTableColumn(cotChon));
        cotThang.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().no.nhanDotThu()));
        cotKhoan.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().no.nhanKhoanPhi()));
        cotTien.setCellValueFactory(c -> new SimpleStringProperty(tien(
                c.getValue().no.soTien())));
        oHo.valueProperty().addListener((obs, cu, moi) -> {
            if (cu != null && (moi == null || cu.hoId() != moi.hoId())) {
                oQuy.values().forEach(TextField::clear);
                // Câu báo và nút In biên lai là của hộ trước.
                anThongBao();
            }
            nhanHoThu.setText(moi == null ? CauBaoThuPhi.nhanHo(null, null)
                    : CauBaoThuPhi.nhanHo(moi.maCanHo(), moi.tenChuHo()));
            taiCongNo(moi);
            nhacPhieuChuaRo();
        });
        nhanNgayThu.setText("Ngày thu dự kiến: "
                + LocalDate.now().format(NGAY));
        taiLai();
        FormNhapDo.theoDoi(this::duLieuNhap);
        FormNhapDo.nhacKhiRoi(CauBaoThuPhi::nhacPhieuChuaRo);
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

    @FXML public void taiLai() {
        try {
            HoTraCuuPhi cu = oHo.getValue();
            List<HoTraCuuPhi> ds = traCuu.timHo("");
            oHo.getItems().setAll(ds);
            HoTraCuuPhi giu = cu == null ? null : ds.stream()
                    .filter(h -> h.hoId() == cu.hoId())
                    .findFirst()
                    .orElse(null);
            oHo.setValue(giu);
            taoDanhSachQuy(dongGop.quyDangMo());
            taiCongNo(giu);
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(CauBaoThuPhi.khiDoc(e));
        }
    }

    private void taiCongNo(HoTraCuuPhi ho) {
        bangNo.getItems().clear();
        nhanDaChon.setText("");
        nhanTongNo.setText(tien(0));
        capNhatQuyChuyenDi(ho != null && !ho.dangO());
        if (ho == null) { capNhatTong(); return; }
        bangNo.setPlaceholder(
                new Label("Hộ không còn khoản bắt buộc nào chưa đóng."));
        try {
            KetQuaCongNo kq = traCuu.layCongNoCuaHo(ho.hoId());
            List<DongNo> ds = new ArrayList<>();
            for (KhoanNo n : kq.cacKhoanNo()) {
                DongNo dong = new DongNo(n);
                dong.chon.addListener((obs, cu, moi) -> {
                    loi.setVisible(false);
                    nhanDaChon.setText("");
                    capNhatTong();
                });
                ds.add(dong);
            }
            bangNo.getItems().setAll(ds);
            nhanTongNo.setText(tien(kq.tongNo()));
            capNhatTong();
        } catch (LoiKhongCoQuyen | LoiCsdl | IllegalArgumentException e) {
            bangNo.setPlaceholder(new Label("Chưa tải được khoản nợ của hộ. "
                    + "Bấm Tải lại để thử lần nữa."));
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
            o.setPrefWidth(300);
            o.textProperty().addListener((obs, cu, moi) -> capNhatTong());
            oQuy.put(q.id(), o);
            tenQuy.put(q.id(), q.ten());
            Label ten = new Label(q.ten());
            ten.getStyleClass().add("nhan-truong");
            ten.setWrapText(true);
            ten.setMinHeight(Region.USE_PREF_SIZE);
            // Câu lỗi dưới ô dài thì xuống dòng, không đẩy lệch cột tên.
            ten.setMinWidth(300);
            ten.setMaxWidth(300);
            VBox khoiO = new VBox(4, o, DongGopController.nhanMucDeNghi(q, o));
            HBox.setHgrow(khoiO, Priority.ALWAYS);
            o.setMaxWidth(300);
            HBox dong = new HBox(12, ten, khoiO);
            dong.setAlignment(Pos.BASELINE_LEFT);
            danhSachQuy.getChildren().add(dong);
        }
    }

    @FXML public void thuTatCa() {
        String cauLoi = loiThuTatCa(oHo.getValue() != null,
                !bangNo.getItems().isEmpty());
        if (!cauLoi.isEmpty()) {
            hienLoi(cauLoi);
            return;
        }
        loi.setVisible(false);
        bangNo.getItems().forEach(d -> d.chon.set(true));
        BigDecimal tong = bangNo.getItems().stream().map(d -> d.no.soTien())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        nhanDaChon.setText(cauDaChon(bangNo.getItems().size(), tong));
    }

    /** Câu nhắc bước tiếp theo sau khi bấm "Thu tất cả". */
    static String cauDaChon(int soKhoan, BigDecimal tong) {
        return "Đã chọn " + soKhoan + " khoản, tổng " + tien(tong)
                + ". Bấm Xác nhận thu để lập phiếu.";
    }

    /**
     * Vì sao chưa "Thu tất cả" được.
     *
     * @param daChonHo đã chọn hộ hay chưa
     * @param conNo hộ còn khoản bắt buộc chưa đóng hay không
     * @return câu báo, rỗng khi thu được
     */
    static String loiThuTatCa(boolean daChonHo, boolean conNo) {
        if (!daChonHo) {
            return "Vui lòng chọn hộ gia đình trước.";
        }
        return conNo ? ""
                : "Hộ không còn khoản phí bắt buộc nào chưa đóng.";
    }

    @FXML public void boChon() {
        bangNo.getItems().forEach(d -> d.chon.set(false));
    }

    @FXML public void xacNhanThu() {
        anThongBao();
        HoTraCuuPhi ho = oHo.getValue();
        if (ho == null) { hienLoi("Vui lòng chọn hộ gia đình."); return; }
        List<DongPhieuThu> dong = new ArrayList<>();
        for (DongNo d : bangNo.getItems()) {
            if (d.chon.get()) {
                dong.add(DongPhieuThu.khoanPhaiNop(d.no.khoanPhiId(),
                        d.no.phaiNopId(), d.no.soTien()));
            }
        }
        Map<Integer, BigDecimal> tienQuy = new LinkedHashMap<>();
        for (var muc : oQuy.entrySet()) {
            String text = muc.getValue().getText();
            if (text == null || text.isBlank()) continue;
            BigDecimal so = SoTien.doc(text);
            if (so == null) {
                TextField o = muc.getValue();
                LoiDuoiO.hien(o, cauSaiTienQuy(tenQuy.get(muc.getKey())));
                o.requestFocus();
                GiaoDienChung.cuonToi(cuon, o.getParent());
                return;
            }
            tienQuy.put(muc.getKey(), so);
        }
        BigDecimal tong = dong.stream().map(DongPhieuThu::soTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        for (BigDecimal so : tienQuy.values()) {
            tong = tong.add(so);
        }
        if (CauBaoThuPhi.baoThieuHinhThuc(oHinhThuc, tong, cuon)) {
            return;
        }
        boolean coPhieuCho = PhieuThuService.phieuChuaRo().isPresent();
        try {
            PhieuThu p = dongGop.thuTien(ho.hoId(), dong, tienQuy,
                    oHinhThuc.getValue(), oNguoiNop.getText(),
                    oGhiChu.getText());
            xoaFormDaLuu();
            taiCongNo(ho);
            nhanNgayThu.setText("Ngày thu: "
                    + p.thoiDiem().toLocalDate().format(NGAY));
            hienThanhCong("Đã lưu phiếu " + p.soBienLai()
                    + " cho hộ " + ho.maCanHo() + ", tổng "
                    + tien(p.tongTien()) + ".");
            inBienLai.hienNut(nutInBienLai, p);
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

    /** Câu báo tiền quỹ sai định dạng, nêu tên quỹ. */
    static String cauSaiTienQuy(String tenQuy) {
        return tenQuy + ": " + SoTien.SAI_DINH_DANG;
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
    private void anThongBao() {
        loi.setVisible(false);
        thanhCong.setVisible(false);
        nutInBienLai.setVisible(false);
        LoiDuoiO.an(oHinhThuc);
    }
    private static String tien(long n) {
        return NumberFormat.getIntegerInstance(VI).format(n) + " đ";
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
