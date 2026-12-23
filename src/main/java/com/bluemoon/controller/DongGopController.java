package com.bluemoon.controller;

import com.bluemoon.dao.BienLaiDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.LoiPhieuChuaRo;
import com.bluemoon.dao.PhieuThuDaoJdbc;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.DongGopService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.LoiPhieuDaLuuTruoc;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.util.DinhDangTien;
import com.bluemoon.util.FormNhapDo;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.LoiDuoiO;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.OChonHo;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.binding.Bindings;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Tab "Đóng góp tự nguyện" của màn Thu phí (US-007, UC018,
 * {@code dong-gop.fxml}). Mỗi quỹ đang mở một dòng; để trống quỹ không
 * ghi lần này, nhập 0 nếu hộ không đóng.
 */
public class DongGopController {
    private static final String KIEU_O_SAI = "o-sai";

    /**
     * Khung quỹ hẹp hơn mức này (1120×645, cỡ tối thiểu theo ui.md) thì ô
     * số tiền xuống hàng riêng dưới mỗi quỹ, để không bị lưới che.
     */
    static final double NGUONG_XEP_DOC = 900;

    private final DongGopService service;

    @FXML
    private ScrollPane cuon;
    @FXML
    private HBox hangThongBao;
    @FXML
    private Button nutInBienLai;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;
    @FXML
    private ComboBox<HoGiaDinh> oHo;
    @FXML
    private GridPane luoiQuy;
    @FXML
    private Label tieuDeSoTien;
    @FXML
    private Label lblKhongCoQuy;
    @FXML
    private Label lblTong;
    @FXML
    private Label nhanHoThu;
    @FXML
    private Label nhanTongThu;
    @FXML
    private ComboBox<HinhThucThanhToan> oHinhThuc;
    @FXML
    private TextField oNguoiNop;
    @FXML
    private TextField oGhiChu;

    /** Ô số tiền theo mã quỹ, đúng thứ tự trên màn hình. */
    private final Map<Integer, TextField> oTheoQuy = new LinkedHashMap<>();
    /** Dòng báo lỗi dưới từng ô số tiền, theo mã quỹ. */
    private final Map<Integer, Label> loiTheoQuy = new LinkedHashMap<>();
    private final Map<Integer, KhoanPhi> quyTheoMa = new LinkedHashMap<>();
    /**
     * Các phần của từng hàng quỹ: tên, thời gian, mức đóng, trạng thái, ô
     * số tiền (kèm dòng lỗi), nhãn ô số tiền khi xếp dọc.
     */
    private final List<Node[]> hangQuy = new ArrayList<>();
    /** Phiếu chưa rõ do chính form này gửi đi lưu, nội dung còn trên form. */
    private PhieuChuaRo phieuCuaForm;
    /** Đang xếp ô số tiền xuống hàng riêng. */
    private boolean xepDoc;

    private final InBienLai inBienLai = new InBienLai(
            new BienLaiService(new BienLaiDaoJdbc()),
            this::chuaInDuoc, this::hienThanhCong);

    /** Dùng các DAO JDBC mặc định. */
    public DongGopController() {
        this(new DongGopService(new HoGiaDinhDaoJdbc(),
                new KhoanPhiDaoJdbc(), new PhieuThuDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param service nghiệp vụ đóng góp
     */
    public DongGopController(DongGopService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty()
                .bind(thongBaoThanhCong.visibleProperty());
        InBienLai.ganHang(hangThongBao, nutInBienLai);
        lblKhongCoQuy.managedProperty().bind(lblKhongCoQuy.visibleProperty());
        nhanTongThu.textProperty().bind(lblTong.textProperty());
        OChonHo.gan(oHo, HoGiaDinh::maCanHo, HoGiaDinh::tenChuHo);
        oHo.valueProperty().addListener((o, cu, moi) -> {
            nhanHoThu.setText(moi == null ? CauBaoThuPhi.nhanHo(null, null)
                    : CauBaoThuPhi.nhanHo(moi.maCanHo(), moi.tenChuHo()));
            anThongBao();
            hienTrangThai();
            nhacPhieuChuaRo();
        });
        oHinhThuc.setItems(FXCollections.observableArrayList(
                HinhThucThanhToan.values()));
        oHinhThuc.setConverter(new StringConverter<>() {
            @Override
            public String toString(HinhThucThanhToan h) {
                return h == null ? "" : h.getNhan();
            }

            @Override
            public HinhThucThanhToan fromString(String chuoi) {
                return null;
            }
        });
        tieuDeSoTien.managedProperty().bind(tieuDeSoTien.visibleProperty());
        luoiQuy.parentProperty().addListener((o, cu, moi) -> ngheKhung());
        ngheKhung();
        taiLai();
        FormNhapDo.theoDoi(this::duLieuNhap);
        FormNhapDo.nhacKhiRoi(CauBaoThuPhi::nhacPhieuChuaRo);
    }

    /** Dữ liệu chưa lưu; hộ đang chọn chỉ để xem nên không tính. */
    private List<Object> duLieuNhap() {
        return Arrays.asList(
                oTheoQuy.values().stream()
                        .map(o -> FormNhapDo.gon(o.getText()))
                        .filter(chu -> !chu.isEmpty()).toList(),
                oHinhThuc.getValue(), FormNhapDo.gon(oNguoiNop.getText()),
                FormNhapDo.gon(oGhiChu.getText()));
    }

    /** Đọc lại danh sách hộ và các quỹ đang mở. */
    @FXML
    public void taiLai() {
        anThongBao();
        try {
            HoGiaDinh dangChon = oHo.getValue();
            List<HoGiaDinh> dsHo = service.danhSachHo();
            oHo.getItems().setAll(dsHo);
            if (dangChon != null) {
                oHo.setValue(dsHo.stream()
                        .filter(h -> h.id() == dangChon.id())
                        .findFirst().orElse(null));
            }
            dungLuoi(service.quyDangMo());
            hienTrangThai();
            nhacPhieuChuaRo();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(CauBaoThuPhi.khiDoc(loi));
        }
    }

    private void dungLuoi(List<KhoanPhi> cacQuy) {
        // Giữ hàng tiêu đề (hàng 0), dựng lại các hàng quỹ.
        luoiQuy.getChildren().removeIf(n -> {
            Integer hang = GridPane.getRowIndex(n);
            return hang != null && hang > 0;
        });
        oTheoQuy.clear();
        loiTheoQuy.clear();
        quyTheoMa.clear();
        hangQuy.clear();
        for (KhoanPhi quy : cacQuy) {
            quyTheoMa.put(quy.id(), quy);
            TextField o = new TextField();
            o.setPromptText("VD: 50.000");
            DinhDangTien.gan(o);
            o.setPrefColumnCount(8);
            o.setMaxWidth(Region.USE_PREF_SIZE);
            o.setOnAction(e -> luu());
            theoDoi(o.textProperty(), this::capNhatTong);
            oTheoQuy.put(quy.id(), o);
            Label loi = new Label();
            loi.getStyleClass().add("thong-bao-loi");
            loi.setWrapText(true);
            loi.setMinHeight(Region.USE_PREF_SIZE);
            loi.setVisible(false);
            loi.managedProperty().bind(loi.visibleProperty());
            loiTheoQuy.put(quy.id(), loi);
            Label trangThai = giuRong(new Label());
            trangThai.setId("trangThai" + quy.id());
            Label ten = new Label(quy.ten());
            ten.setWrapText(true);
            ten.setMinHeight(Region.USE_PREF_SIZE);
            ten.setMinWidth(160);
            Label nhanO = new Label("Số tiền lần này (đ)");
            nhanO.getStyleClass().add("chu-phu");
            nhanO.setMinWidth(Region.USE_PREF_SIZE);
            nhanO.setLabelFor(o);
            hangQuy.add(new Node[] {ten,
                giuRong(new Label(Ngay.dinhDang(quy.tuNgay()) + " – "
                        + Ngay.dinhDang(quy.denNgay()))),
                giuRong(new Label(mucDong(quy))), trangThai,
                new VBox(4, o, nhanMucDeNghi(quy, o), loi), nhanO});
        }
        xepLuoi();
        lblKhongCoQuy.setVisible(cacQuy.isEmpty());
        capNhatTong();
    }

    /** Nghe bề rộng khung chứa lưới quỹ để đổi cách xếp khi hẹp. */
    private void ngheKhung() {
        if (luoiQuy.getParent() instanceof Region khung) {
            khung.widthProperty().addListener((o, cu, moi) -> {
                boolean hep = moi.doubleValue() > 0
                        && moi.doubleValue() < NGUONG_XEP_DOC;
                if (hep != xepDoc) {
                    xepDoc = hep;
                    xepLuoi();
                }
            });
        }
    }

    /**
     * Đặt các hàng quỹ vào lưới. Rộng: mỗi quỹ một hàng, ô số tiền ở cột
     * cuối. Hẹp: ô số tiền xuống hàng riêng dưới quỹ, có nhãn, để lưới không
     * rộng hơn khung.
     */
    private void xepLuoi() {
        luoiQuy.getChildren().removeIf(n -> {
            Integer hang = GridPane.getRowIndex(n);
            return hang != null && hang > 0;
        });
        tieuDeSoTien.setVisible(!xepDoc);
        int hang = 1;
        for (Node[] p : hangQuy) {
            for (Node n : p) {
                GridPane.clearConstraints(n);
            }
            if (xepDoc) {
                luoiQuy.addRow(hang++, p[0], p[1], p[2], p[3]);
                luoiQuy.add(p[5], 0, hang);
                luoiQuy.add(p[4], 1, hang++, 3, 1);
            } else {
                luoiQuy.addRow(hang++, p[0], p[1], p[2], p[3], p[4]);
            }
        }
    }

    private void hienTrangThai() {
        HoGiaDinh ho = oHo.getValue();
        Map<Integer, TrangThaiDongGop> daGhi = Map.of();
        if (ho != null) {
            try {
                daGhi = service.dongGopCuaHo(ho.id());
            } catch (LoiKhongCoQuyen | LoiCsdl loi) {
                hienLoi(CauBaoThuPhi.khiDoc(loi));
            }
        }
        for (KhoanPhi quy : quyTheoMa.values()) {
            Label nhan = (Label) luoiQuy.lookup("#trangThai" + quy.id());
            if (nhan == null) {
                continue;
            }
            nhan.getStyleClass().setAll("label");
            if (ho == null) {
                nhan.setText("–");
                continue;
            }
            TrangThaiDongGop tt = daGhi.getOrDefault(quy.id(),
                    TrangThaiDongGop.CHUA_THU);
            nhan.setText(tt.chuaThu() || tt.khongDong() ? tt.getNhan()
                    : tt.getNhan() + " " + SoTien.dinhDangDong(tt.tong()));
            // Nhãn bo tròn: đã đóng xanh, không đóng cam, chưa thu xám.
            nhan.getStyleClass().addAll("nhan-trang-thai", tt.chuaThu()
                    ? "trung-tinh" : tt.khongDong() ? "canh-bao" : "tot");
        }
    }

    /** Không rút gọn "…" cột ngày, số tiền, trạng thái (ui.md). */
    private static Label giuRong(Label nhan) {
        nhan.setMinWidth(Region.USE_PREF_SIZE);
        return nhan;
    }

    private static String mucDong(KhoanPhi quy) {
        return quy.cachTinh() == CachTinhPhi.CO_DINH_THEO_HO
                && quy.donGia() != null
                ? SoTien.dinhDangDong(quy.donGia()) + "/hộ" : "Tùy tâm";
    }

    /**
     * Dòng nhắc mức đóng của quỹ cố định theo hộ khi số đã nhập khác mức đó;
     * chỉ nhắc, không chặn (giả định 23).
     *
     * @param quy quỹ
     * @param chuoi chữ trong ô số tiền
     * @return vd "Mức đề nghị 50.000 đ/hộ", rỗng khi không cần nhắc
     */
    static String mucDeNghi(KhoanPhi quy, String chuoi) {
        BigDecimal so = docSoTien(chuoi);
        return so == null || quy.cachTinh() != CachTinhPhi.CO_DINH_THEO_HO
                || quy.donGia() == null || so.compareTo(quy.donGia()) == 0
                ? "" : "Mức đề nghị " + mucDong(quy);
    }

    /** Nhãn nhắc mức đóng đặt dưới ô số tiền, dùng chung với Thu khoản. */
    static Label nhanMucDeNghi(KhoanPhi quy, TextField o) {
        Label nhan = new Label();
        nhan.getStyleClass().add("chu-goi-y");
        nhan.setMinWidth(Region.USE_PREF_SIZE);
        nhan.textProperty().bind(Bindings.createStringBinding(
                () -> mucDeNghi(quy, o.getText()), o.textProperty()));
        nhan.visibleProperty().bind(nhan.textProperty().isNotEmpty());
        nhan.managedProperty().bind(nhan.visibleProperty());
        return nhan;
    }

    /**
     * Gọi lại mỗi khi chữ trong ô đổi: gõ, dán bằng chuột hay gán từ mã.
     */
    static void theoDoi(StringProperty chu, Runnable capNhat) {
        chu.addListener((o, cu, moi) -> capNhat.run());
    }

    private void capNhatTong() {
        BigDecimal tong = BigDecimal.ZERO;
        for (TextField o : oTheoQuy.values()) {
            BigDecimal so = docSoTien(o.getText());
            if (so != null) {
                tong = tong.add(so);
            }
        }
        lblTong.setText("Tổng lần này: " + SoTien.dinhDangDong(tong));
    }

    /** Lưu các quỹ có nhập số tiền thành một phiếu thu. */
    @FXML
    public void luu() {
        anThongBao();
        HoGiaDinh ho = oHo.getValue();
        if (ho == null) {
            hienLoi("Vui lòng chọn hộ gia đình.");
            oHo.requestFocus();
            GiaoDienChung.cuonToiDau(cuon);
            return;
        }
        anLoiCacO();
        Map<Integer, BigDecimal> soTien = new LinkedHashMap<>();
        TextField oSaiDau = null;
        for (Map.Entry<Integer, TextField> muc : oTheoQuy.entrySet()) {
            TextField o = muc.getValue();
            String chu = o.getText();
            if (chu == null || chu.isBlank()) {
                continue;
            }
            BigDecimal so = docSoTien(chu);
            if (so == null) {
                // Báo dưới mọi ô sai, đưa con trỏ về ô sai đầu tiên.
                o.getStyleClass().add(KIEU_O_SAI);
                Label loi = loiTheoQuy.get(muc.getKey());
                loi.setText(ThuTienController.cauSaiTienQuy(
                        quyTheoMa.get(muc.getKey()).ten()));
                loi.setVisible(true);
                if (oSaiDau == null) {
                    oSaiDau = o;
                }
                continue;
            }
            soTien.put(muc.getKey(), so);
        }
        if (oSaiDau != null) {
            oSaiDau.requestFocus();
            // Ô và câu báo dưới ô nằm chung một khối.
            GiaoDienChung.cuonToi(cuon, oSaiDau.getParent());
            return;
        }
        if (CauBaoThuPhi.baoThieuHinhThuc(oHinhThuc, soTien.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add), cuon)) {
            return;
        }
        boolean coPhieuCho = PhieuThuService.phieuChuaRo().isPresent();
        try {
            PhieuThu phieu = service.ghiDongGop(ho.id(), soTien,
                    oHinhThuc.getValue(), oNguoiNop.getText(),
                    oGhiChu.getText());
            xoaFormDaLuu();
            hienTrangThai();
            hienThanhCong("Đã lưu phiếu " + phieu.soBienLai() + " cho hộ "
                    + ho.maCanHo() + (phieu.tongTien().signum() == 0
                    ? ", không thu tiền."
                    : ", tổng " + SoTien.dinhDangDong(phieu.tongTien()) + "."));
            inBienLai.hienNut(nutInBienLai, phieu);
        } catch (LoiPhieuDaLuuTruoc loi) {
            daLuuTuLanTruoc(loi, ho);
        } catch (LoiNghiepVu | IllegalArgumentException | LoiKhongCoQuyen
                | LoiCsdl loi) {
            if (loi instanceof LoiPhieuChuaRo moi && !coPhieuCho) {
                phieuCuaForm = moi.phieu();
            }
            hienLoi(CauBaoThuPhi.khiLuu(loi));
        }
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
    private void daLuuTuLanTruoc(LoiPhieuDaLuuTruoc loi, HoGiaDinh ho) {
        boolean cungPhieu = phieuCuaForm != null
                && phieuCuaForm.phieu().hoId() == ho.id();
        phieuCuaForm = null;
        if (cungPhieu) {
            xoaFormDaLuu();
            hienTrangThai();
        }
        hienThanhCong(loi.getMessage() + (cungPhieu ? ""
                : CauBaoThuPhi.formConLai(ho.maCanHo())));
        inBienLai.hienNut(nutInBienLai, loi.phieu());
    }

    /** Xóa các ô đã nhập. */
    @FXML
    public void nhapLai() {
        anThongBao();
        anLoiCacO();
        xoaFormDaLuu();
        nhacPhieuChuaRo();
    }

    private void xoaFormDaLuu() {
        for (TextField o : oTheoQuy.values()) {
            o.clear();
        }
        oNguoiNop.clear();
        oGhiChu.clear();
        oHinhThuc.setValue(null);
        capNhatTong();
    }

    private void anLoiCacO() {
        for (TextField o : oTheoQuy.values()) {
            o.getStyleClass().remove(KIEU_O_SAI);
        }
        for (Label loi : loiTheoQuy.values()) {
            loi.setVisible(false);
        }
    }

    /**
     * Đọc số tiền trong ô theo {@link SoTien#doc(String)}.
     *
     * @return số tiền, {@code null} khi trống hoặc sai định dạng
     */
    static BigDecimal docSoTien(String chuoi) {
        return SoTien.doc(chuoi);
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        nutInBienLai.setVisible(false);
        LoiDuoiO.an(oHinhThuc);
    }

    /** Chưa in được thì giữ nút để bấm in lại. */
    private void chuaInDuoc(String cau) {
        hienLoi(cau);
        nutInBienLai.setVisible(true);
    }

    private void hienLoi(String cau) {
        nutInBienLai.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(cau);
        thongBaoLoi.setVisible(true);
        GiaoDienChung.cuonToiDau(cuon);
    }

    private void hienThanhCong(String cau) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(cau);
        thongBaoThanhCong.setVisible(true);
        GiaoDienChung.cuonToiDau(cuon);
    }
}
