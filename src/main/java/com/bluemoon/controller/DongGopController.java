package com.bluemoon.controller;

import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhieuThuDaoJdbc;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.service.DongGopService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Tab "Đóng góp tự nguyện" của màn Thu phí (US-007, UC018,
 * {@code dong-gop.fxml}). Mỗi quỹ đang mở một dòng; để trống quỹ không
 * ghi lần này, nhập 0 nếu hộ không đóng.
 */
public class DongGopController {

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");
    private static final String KIEU_O_SAI = "o-sai";

    private final DongGopService service;

    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;
    @FXML
    private ComboBox<HoGiaDinh> oHo;
    @FXML
    private GridPane luoiQuy;
    @FXML
    private Label lblKhongCoQuy;
    @FXML
    private Label lblTong;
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
        lblKhongCoQuy.managedProperty().bind(lblKhongCoQuy.visibleProperty());
        oHo.setConverter(new StringConverter<>() {
            @Override
            public String toString(HoGiaDinh ho) {
                return ho == null ? "" : ho.maCanHo() + " - " + ho.tenChuHo();
            }

            @Override
            public HoGiaDinh fromString(String chuoi) {
                return null;
            }
        });
        oHo.valueProperty().addListener((o, cu, moi) -> {
            anThongBao();
            hienTrangThai();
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
        oHinhThuc.setValue(HinhThucThanhToan.TIEN_MAT);
        taiLai();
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
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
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
        int hang = 1;
        for (KhoanPhi quy : cacQuy) {
            quyTheoMa.put(quy.id(), quy);
            TextField o = new TextField();
            o.setPromptText("VD: 50.000");
            o.setPrefColumnCount(8);
            o.setOnAction(e -> luu());
            o.setOnKeyReleased(e -> capNhatTong());
            oTheoQuy.put(quy.id(), o);
            Label loi = new Label();
            loi.getStyleClass().add("thong-bao-loi");
            loi.setWrapText(true);
            loi.setVisible(false);
            loi.managedProperty().bind(loi.visibleProperty());
            loiTheoQuy.put(quy.id(), loi);
            Label trangThai = giuRong(new Label());
            trangThai.setId("trangThai" + quy.id());
            Label ten = new Label(quy.ten());
            ten.setWrapText(true);
            ten.setMinWidth(160);
            luoiQuy.addRow(hang++, ten,
                    giuRong(new Label(Ngay.dinhDang(quy.tuNgay()) + " – "
                            + Ngay.dinhDang(quy.denNgay()))),
                    giuRong(new Label(mucDong(quy))), trangThai,
                    new VBox(4, o, loi));
        }
        lblKhongCoQuy.setVisible(cacQuy.isEmpty());
        capNhatTong();
    }

    private void hienTrangThai() {
        HoGiaDinh ho = oHo.getValue();
        Map<Integer, TrangThaiDongGop> daGhi = Map.of();
        if (ho != null) {
            try {
                daGhi = service.dongGopCuaHo(ho.id());
            } catch (LoiKhongCoQuyen | LoiCsdl loi) {
                hienLoi(loi.getMessage());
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
                    : tt.getNhan() + " " + soTien(tt.tong()));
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
                ? soTien(quy.donGia()) + "/hộ" : "Tùy tâm";
    }

    private void capNhatTong() {
        BigDecimal tong = BigDecimal.ZERO;
        for (TextField o : oTheoQuy.values()) {
            BigDecimal so = docSoTien(o.getText());
            if (so != null) {
                tong = tong.add(so);
            }
        }
        lblTong.setText("Tổng lần này: " + soTien(tong));
    }

    /** Lưu các quỹ có nhập số tiền thành một phiếu thu. */
    @FXML
    public void luu() {
        anThongBao();
        HoGiaDinh ho = oHo.getValue();
        if (ho == null) {
            hienLoi("Vui lòng chọn hộ gia đình.");
            oHo.requestFocus();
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
                loi.setText(SoTien.SAI_DINH_DANG);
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
            return;
        }
        try {
            PhieuThu phieu = service.ghiDongGop(ho.id(), soTien,
                    oHinhThuc.getValue(), oNguoiNop.getText(),
                    oGhiChu.getText());
            for (TextField o : oTheoQuy.values()) {
                o.clear();
            }
            oNguoiNop.clear();
            oGhiChu.clear();
            capNhatTong();
            hienTrangThai();
            hienThanhCong("Đã lập phiếu " + phieu.soBienLai() + " cho hộ "
                    + ho.maCanHo() + (phieu.tongTien().signum() == 0
                    ? ", không thu tiền."
                    : ", tổng " + soTien(phieu.tongTien()) + "."));
        } catch (LoiNghiepVu | IllegalArgumentException | LoiKhongCoQuyen
                | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    /** Xóa các ô đã nhập. */
    @FXML
    public void nhapLai() {
        anThongBao();
        for (TextField o : oTheoQuy.values()) {
            o.clear();
        }
        anLoiCacO();
        oNguoiNop.clear();
        oGhiChu.clear();
        oHinhThuc.setValue(HinhThucThanhToan.TIEN_MAT);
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

    private static String soTien(BigDecimal giaTri) {
        return String.format(VI_VN, "%,.0f đ", giaTri);
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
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
