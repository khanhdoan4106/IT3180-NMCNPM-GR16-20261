package com.bluemoon.controller;

import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.YeuCauTaoKhoanTuNguyen;
import com.bluemoon.service.KhoanPhiService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.LoiNhapLieu;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanTrangThai;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * Điều khiển màn hình Danh mục khoản thu, tính phí tự động và tạo khoản thu
 * tự nguyện (US-005, US-006, {@code danh-muc-khoan-thu.fxml}).
 */
public class DanhMucKhoanThuController {

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");
    private static final String KIEU_O_SAI = "o-sai";

    private final KhoanPhiService khoanPhiService;

    /**
     * Các khoản bắt buộc, nạp riêng với bảng để ô chọn và phần tính thử
     * không phụ thuộc ô tìm kiếm.
     */
    private List<KhoanPhi> khoanBatBuoc = new ArrayList<>();

    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;

    @FXML
    private ComboBox<KhoanPhi> cboKhoanPhiBatBuoc;
    @FXML
    private Label lblDonGiaHienTai;
    @FXML
    private TextField oDonGiaMoi;
    @FXML
    private Label loiDonGiaMoi;

    @FXML
    private TextField oDienTichTinhThu;
    @FXML
    private Label loiDienTich;
    @FXML
    private Label lblKetQuaPhiDichVu;
    @FXML
    private Label lblKetQuaPhiQuanLy;
    @FXML
    private Label lblTongCongPhi;

    @FXML
    private TextField oTenKhoanThu;
    @FXML
    private ComboBox<CachTinhPhi> oCachTinh;
    @FXML
    private TextField oDonGia;
    @FXML
    private TextField oGhiChu;
    @FXML
    private DatePicker oTuNgay;
    @FXML
    private DatePicker oDenNgay;

    @FXML
    private TextField oTimKiem;
    @FXML
    private TableView<KhoanPhi> bangKhoanThu;
    @FXML
    private TableColumn<KhoanPhi, String> cotTen;
    @FXML
    private TableColumn<KhoanPhi, String> cotLoai;
    @FXML
    private TableColumn<KhoanPhi, String> cotCachTinh;
    @FXML
    private TableColumn<KhoanPhi, String> cotDonGia;
    @FXML
    private TableColumn<KhoanPhi, String> cotTuNgay;
    @FXML
    private TableColumn<KhoanPhi, String> cotDenNgay;
    @FXML
    private TableColumn<KhoanPhi, String> cotTrangThai;
    @FXML
    private TableColumn<KhoanPhi, String> cotGhiChu;

    /**
     * Khởi tạo controller với service mặc định.
     */
    public DanhMucKhoanThuController() {
        this(new KhoanPhiService(new KhoanPhiDaoJdbc()));
    }

    /**
     * Khởi tạo controller với service được chỉ định (dùng trong kiểm thử).
     *
     * @param khoanPhiService dịch vụ nghiệp vụ khoản phí
     */
    public DanhMucKhoanThuController(KhoanPhiService khoanPhiService) {
        this.khoanPhiService = khoanPhiService;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
        loiDonGiaMoi.managedProperty().bind(loiDonGiaMoi.visibleProperty());
        loiDienTich.managedProperty().bind(loiDienTich.visibleProperty());

        // Khoản tự nguyện chỉ áp dụng cố định theo hộ hoặc tùy tâm đóng góp
        oCachTinh.setItems(FXCollections.observableArrayList(
                CachTinhPhi.KHONG_CO_DINH, CachTinhPhi.CO_DINH_THEO_HO));
        oCachTinh.setValue(CachTinhPhi.KHONG_CO_DINH);
        oDonGia.setDisable(true);

        oCachTinh.valueProperty().addListener((obs, cu, moi) -> {
            boolean khongCoDinh = (moi == CachTinhPhi.KHONG_CO_DINH);
            oDonGia.setDisable(khongCoDinh);
            if (khongCoDinh) {
                oDonGia.clear();
            }
        });

        Ngay.ganDinhDang(oTuNgay);
        Ngay.ganDinhDang(oDenNgay);
        oTuNgay.setValue(LocalDate.now());

        cboKhoanPhiBatBuoc.setConverter(new StringConverter<>() {
            @Override
            public String toString(KhoanPhi kp) {
                return kp != null ? kp.ten() : "";
            }

            @Override
            public KhoanPhi fromString(String string) {
                return null;
            }
        });

        cboKhoanPhiBatBuoc.valueProperty().addListener((obs, cu, moi) -> {
            if (moi != null && moi.donGia() != null) {
                lblDonGiaHienTai.setText(soTien(moi.donGia()) + "/m²");
            } else {
                lblDonGiaHienTai.setText("-");
            }
        });

        bangKhoanThu.getSelectionModel().selectedItemProperty()
                .addListener((obs, cu, moi) -> {
                    if (moi != null
                            && moi.loai() == LoaiKhoanPhi.BAT_BUOC) {
                        for (KhoanPhi item : khoanBatBuoc) {
                            if (item.id() == moi.id()) {
                                cboKhoanPhiBatBuoc.setValue(item);
                                break;
                            }
                        }
                    }
                });

        cauHinhBang();
        taiLai();
    }

    private void cauHinhBang() {
        cotTen.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().ten()));
        cotLoai.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().loai().getTen()));
        cotCachTinh.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().cachTinh().getTen()));
        cotDonGia.setCellValueFactory(d ->
                new SimpleStringProperty(dinhDangDonGia(d.getValue())));
        cotTuNgay.setCellValueFactory(d ->
                new SimpleStringProperty(Ngay.dinhDang(d.getValue().tuNgay())));
        cotDenNgay.setCellValueFactory(d -> {
            LocalDate den = d.getValue().denNgay();
            return new SimpleStringProperty(den == null
                    ? "-" : Ngay.dinhDang(den));
        });
        cotTrangThai.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().trangThai().getTen()));
        NhanTrangThai.gan(cotTrangThai);
        cotGhiChu.setCellValueFactory(d -> {
            String gc = d.getValue().ghiChu();
            return new SimpleStringProperty(gc == null ? "" : gc);
        });
    }

    private String dinhDangDonGia(KhoanPhi kp) {
        BigDecimal dg = kp.donGia();
        if (dg == null) {
            return "-";
        }
        if (kp.loai() == LoaiKhoanPhi.BAT_BUOC
                && kp.cachTinh() == CachTinhPhi.THEO_DIEN_TICH) {
            return soTien(dg) + "/m²";
        }
        return soTien(dg) + "/hộ";
    }

    /** Số tiền theo ui.md: dấu chấm ngăn cách hàng nghìn, kèm "đ". */
    private static String soTien(BigDecimal giaTri) {
        return String.format(VI_VN, "%,.0f đ", giaTri);
    }

    /**
     * Tải lại danh sách khoản thu từ CSDL và hiển thị lên bảng.
     */
    @FXML
    public void taiLai() {
        anThongBao();
        napKhoanBatBuoc();
        napBang();
    }

    /**
     * Tìm kiếm khoản thu theo từ khóa gõ vào ô tìm kiếm.
     */
    @FXML
    public void timKiem() {
        napBang();
    }

    /** Nạp bảng theo ô tìm kiếm; chỉ ảnh hưởng bảng danh sách. */
    private void napBang() {
        try {
            String tuKhoa = oTimKiem != null ? oTimKiem.getText() : "";
            bangKhoanThu.getItems().setAll(khoanPhiService.timKiem(tuKhoa));
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            bangKhoanThu.getItems().clear();
            hienLoi(e.getMessage());
        }
    }

    /**
     * Nạp các khoản bắt buộc cho ô chọn và phần tính thử, không theo ô tìm
     * kiếm.
     */
    private void napKhoanBatBuoc() {
        KhoanPhi dangChon = cboKhoanPhiBatBuoc.getValue();
        try {
            khoanBatBuoc = khoanPhiService.layKhoanBatBuoc();
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            khoanBatBuoc = new ArrayList<>();
            hienLoi(e.getMessage());
        }
        cboKhoanPhiBatBuoc.setItems(
                FXCollections.observableArrayList(khoanBatBuoc));
        KhoanPhi chonLai = null;
        if (dangChon != null) {
            for (KhoanPhi item : khoanBatBuoc) {
                if (item.id() == dangChon.id()) {
                    chonLai = item;
                    break;
                }
            }
        }
        if (chonLai == null && !khoanBatBuoc.isEmpty()) {
            chonLai = khoanBatBuoc.get(0);
        }
        cboKhoanPhiBatBuoc.setValue(chonLai);
        tinhThuKhiGo();
    }

    /**
     * Cập nhật đơn giá cho khoản phí bắt buộc (US-005, AC-016).
     */
    @FXML
    public void capNhatDonGia() {
        anThongBao();
        anLoiO(oDonGiaMoi, loiDonGiaMoi);
        KhoanPhi chon = cboKhoanPhiBatBuoc.getValue();
        if (chon == null) {
            hienLoi("Chưa có khoản phí bắt buộc để cập nhật đơn giá.");
            return;
        }
        String chuoi = oDonGiaMoi.getText();
        if (chuoi == null || chuoi.isBlank()) {
            hienLoiO(oDonGiaMoi, loiDonGiaMoi, "Vui lòng nhập đơn giá mới.");
            return;
        }
        BigDecimal donGiaMoi = docSoNguyen(chuoi);
        if (donGiaMoi == null) {
            hienLoiO(oDonGiaMoi, loiDonGiaMoi,
                    "Đơn giá chỉ gồm chữ số, vd 8.000.");
            return;
        }
        try {
            khoanPhiService.capNhatDonGia(chon.id(), donGiaMoi);
            oDonGiaMoi.clear();
            napKhoanBatBuoc();
            napBang();
            hienThanhCong("Đã cập nhật đơn giá " + chon.ten() + " thành "
                    + soTien(donGiaMoi) + "/m².");
        } catch (LoiNhapLieu e) {
            String cau = e.loiCua(KhoanPhiService.O.DON_GIA);
            hienLoiO(oDonGiaMoi, loiDonGiaMoi,
                    cau != null ? cau : e.getMessage());
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
        }
    }

    /**
     * Tính thử khi bấm "Tính phí" hoặc Enter; ô trống hay sai thì báo lỗi
     * dưới ô (AC-015, AC-018).
     */
    @FXML
    public void tinhThuPhi() {
        anLoiO(oDienTichTinhThu, loiDienTich);
        String chuoi = oDienTichTinhThu.getText();
        if (chuoi == null || chuoi.isBlank()) {
            datRongKetQuaTinhThu();
            hienLoiO(oDienTichTinhThu, loiDienTich,
                    "Vui lòng nhập diện tích căn hộ.");
            return;
        }
        BigDecimal dienTich = docDienTich(chuoi);
        if (dienTich == null) {
            datRongKetQuaTinhThu();
            hienLoiO(oDienTichTinhThu, loiDienTich,
                    "Diện tích phải là số lớn hơn 0, vd 72,50.");
            return;
        }
        hienKetQuaTinhThu(dienTich);
    }

    /**
     * Tính lại trong lúc gõ; chưa hợp lệ thì hiện "-", không báo lỗi giữa
     * chừng.
     */
    @FXML
    public void tinhThuKhiGo() {
        anLoiO(oDienTichTinhThu, loiDienTich);
        BigDecimal dienTich = docDienTich(oDienTichTinhThu.getText());
        if (dienTich == null) {
            datRongKetQuaTinhThu();
            return;
        }
        hienKetQuaTinhThu(dienTich);
    }

    /**
     * Hiện phí theo đơn giá hiện hành; khoản nào chưa có thì hiện "-",
     * không dùng đơn giá mặc định.
     */
    private void hienKetQuaTinhThu(BigDecimal dienTich) {
        BigDecimal dgDichVu = null;
        BigDecimal dgQuanLy = null;
        for (KhoanPhi kp : khoanBatBuoc) {
            String ten = kp.ten().toLowerCase(VI_VN);
            if (ten.contains("dịch vụ") && kp.donGia() != null) {
                dgDichVu = kp.donGia();
            } else if (ten.contains("quản lý") && kp.donGia() != null) {
                dgQuanLy = kp.donGia();
            }
        }

        BigDecimal tong = null;
        if (dgDichVu != null) {
            BigDecimal phi = khoanPhiService.tinhPhi(dienTich, dgDichVu);
            lblKetQuaPhiDichVu.setText(soTien(phi));
            tong = phi;
        } else {
            lblKetQuaPhiDichVu.setText("-");
        }
        if (dgQuanLy != null) {
            BigDecimal phi = khoanPhiService.tinhPhi(dienTich, dgQuanLy);
            lblKetQuaPhiQuanLy.setText(soTien(phi));
            tong = tong == null ? phi : tong.add(phi);
        } else {
            lblKetQuaPhiQuanLy.setText("-");
        }
        lblTongCongPhi.setText(tong == null ? "-" : soTien(tong));
    }

    private void datRongKetQuaTinhThu() {
        lblKetQuaPhiDichVu.setText("-");
        lblKetQuaPhiQuanLy.setText("-");
        lblTongCongPhi.setText("-");
    }

    /**
     * Đọc diện tích, nhận cả dấu phẩy lẫn dấu chấm thập phân (ui.md).
     *
     * @return diện tích lớn hơn 0, hoặc {@code null} khi trống hay sai
     */
    private static BigDecimal docDienTich(String chuoi) {
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            BigDecimal dt = new BigDecimal(chuoi.trim().replace(",", "."));
            return dt.compareTo(BigDecimal.ZERO) > 0 ? dt : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Đọc số tiền nguyên đồng, bỏ dấu chấm ngăn cách hàng nghìn.
     *
     * @return số tiền, hoặc {@code null} khi có ký tự không phải chữ số
     */
    private static BigDecimal docSoNguyen(String chuoi) {
        String sach = chuoi.trim().replace(".", "").replace(" ", "");
        if (!sach.matches("\\d+")) {
            return null;
        }
        return new BigDecimal(sach);
    }

    private static void hienLoiO(TextField o, Label nhan, String cau) {
        nhan.setText(cau);
        nhan.setVisible(true);
        if (!o.getStyleClass().contains(KIEU_O_SAI)) {
            o.getStyleClass().add(KIEU_O_SAI);
        }
        o.requestFocus();
    }

    private static void anLoiO(TextField o, Label nhan) {
        nhan.setVisible(false);
        o.getStyleClass().remove(KIEU_O_SAI);
    }

    /**
     * Xử lý sự kiện bấm nút "Lưu khoản thu" (US-006, AC-019).
     */
    @FXML
    public void taoKhoan() {
        try {
            anThongBao();
            CachTinhPhi cachTinh = oCachTinh.getValue();
            BigDecimal donGia = null;

            if (cachTinh == CachTinhPhi.CO_DINH_THEO_HO) {
                donGia = docSoTien(oDonGia.getText());
            }

            YeuCauTaoKhoanTuNguyen yc = new YeuCauTaoKhoanTuNguyen(
                    oTenKhoanThu.getText(),
                    cachTinh,
                    donGia,
                    oTuNgay.getValue(),
                    oDenNgay.getValue(),
                    oGhiChu.getText());

            khoanPhiService.taoKhoanTuNguyen(yc);
            xoaForm();
            napKhoanBatBuoc();
            napBang();
            hienThanhCong("Đã tạo khoản thu tự nguyện thành công.");
        } catch (LoiNhapLieu | LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl e) {
            hienLoi(e.getMessage());
        }
    }

    /**
     * Xóa trắng các ô nhập trên form tạo khoản thu.
     */
    @FXML
    public void nhapLai() {
        xoaForm();
        anThongBao();
    }

    private BigDecimal docSoTien(String chuoi) {
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            String sach = chuoi.trim().replace(".", "").replace(",", ".");
            return new BigDecimal(sach);
        } catch (NumberFormatException e) {
            throw new LoiNghiepVu("Số tiền không hợp lệ.");
        }
    }

    private void xoaForm() {
        oTenKhoanThu.clear();
        oCachTinh.setValue(CachTinhPhi.KHONG_CO_DINH);
        oDonGia.clear();
        oDonGia.setDisable(true);
        oGhiChu.clear();
        oTuNgay.setValue(LocalDate.now());
        oDenNgay.setValue(null);
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
    }

    private void hienLoi(String thongDiep) {
        thongBaoThanhCong.setVisible(false);
        thongBaoLoi.setText(thongDiep);
        thongBaoLoi.setVisible(true);
    }

    private void hienThanhCong(String thongDiep) {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setText(thongDiep);
        thongBaoThanhCong.setVisible(true);
    }
}
