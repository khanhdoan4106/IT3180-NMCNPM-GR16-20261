package com.bluemoon.controller;

import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDaoJdbc;
import com.bluemoon.model.DotThu;
import com.bluemoon.model.KetQuaChotCongNo;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.util.DienTich;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;

/** Màn hình Chốt công nợ (US-009, UC014, {@code chot-cong-no.fxml}). */
public class ChotCongNoController {

    /** Số tháng đã qua được chọn để chốt bù (giả định 32). */
    static final int SO_THANG_CHON = 24;

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");
    private static final DateTimeFormatter GIO_CHOT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String KIEU_O_SAI = "o-sai";

    private final ChotCongNoService service;

    @FXML
    private ComboBox<YearMonth> cboThang;
    @FXML
    private Label loiThang;
    @FXML
    private Label lblTrangThaiThang;
    @FXML
    private Label nhanTrangThaiThang;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private Label thongBaoThanhCong;
    @FXML
    private Label lblCanhBao;
    @FXML
    private Label lblTieuDeBang;
    @FXML
    private Label lblTongBang;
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
    private TableColumn<PhaiNop, String> cotSoTien;

    /** Dùng các DAO JDBC mặc định. */
    public ChotCongNoController() {
        this(new ChotCongNoService(new HoGiaDinhDaoJdbc(),
                new KhoanPhiDaoJdbc(), new DotThuDaoJdbc(),
                new PhaiNopDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param service nghiệp vụ chốt công nợ
     */
    public ChotCongNoController(ChotCongNoService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        for (Label nhan : new Label[] {loiThang, thongBaoLoi,
                thongBaoThanhCong, lblCanhBao}) {
            nhan.managedProperty().bind(nhan.visibleProperty());
        }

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
        cboThang.setValue(hienTai);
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
                DienTich.dinhDang(d.getValue().dienTich())));
        cotDonGia.setCellValueFactory(d -> new SimpleStringProperty(
                soTien(d.getValue().donGia()) + "/m²"));
        cotSoTien.setCellValueFactory(d -> new SimpleStringProperty(
                soTien(d.getValue().soTien())));

        taiThang();
    }

    /** Đọc lại trạng thái và danh sách khoản của tháng đang chọn. */
    @FXML
    public void taiLai() {
        anThongBao();
        taiThang();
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
            KetQuaChotCongNo kq = service.chot(thang);
            hienKetQua(kq);
        } catch (LoiNghiepVu | LoiKhongCoQuyen e) {
            hienLoi(e.getMessage());
        } catch (LoiCsdl e) {
            hienLoi("Chưa chốt được công nợ tháng " + tenThang(thang)
                    + ", không có khoản nào được lưu. " + e.getMessage());
        }
        taiThang();
    }

    private void hienKetQua(KetQuaChotCongNo kq) {
        String thang = tenThang(YearMonth.from(kq.thang()));
        if (kq.soKhoanTaoMoi() > 0) {
            String cau = "Đã chốt công nợ tháng " + thang + ": tạo "
                    + kq.soKhoanTaoMoi() + " khoản phải nộp cho "
                    + kq.soHoDuocChot() + " hộ";
            if (kq.soKhoanBoQua() > 0) {
                cau += ", giữ nguyên " + kq.soKhoanBoQua() + " khoản đã có";
            }
            hienThanhCong(cau + ". Tổng phải nộp của tháng "
                    + soTien(kq.tongTien()) + ".");
        } else if (kq.dotThuId() > 0) {
            hienThanhCong("Tháng " + thang + " đã chốt đủ, không có khoản "
                    + "mới. Tổng phải nộp của tháng " + soTien(kq.tongTien())
                    + ".");
        }
        if (!kq.danhSachCanhBao().isEmpty()) {
            lblCanhBao.setText("Lưu ý: "
                    + String.join(" ", kq.danhSachCanhBao()));
            lblCanhBao.setVisible(true);
        }
    }

    private void taiThang() {
        YearMonth thang = cboThang.getValue();
        if (thang == null) {
            lblTrangThaiThang.setText("");
            nhanTrangThaiThang.setVisible(false);
            bangPhaiNop.getItems().clear();
            return;
        }
        String ten = tenThang(thang);
        lblTieuDeBang.setText("KHOẢN PHẢI NỘP THÁNG " + ten);
        try {
            Optional<DotThu> dot = service.xemDotThu(thang);
            List<PhaiNop> ds = service.danhSachPhaiNop(thang);
            bangPhaiNop.getItems().setAll(ds);
            if (dot.isPresent()) {
                hienNhanThang(true);
                lblTrangThaiThang.setText("Chốt lúc "
                        + dot.get().ngayChot().format(GIO_CHOT) + ".");
                BigDecimal tong = BigDecimal.ZERO;
                for (PhaiNop pn : ds) {
                    tong = tong.add(pn.soTien());
                }
                lblTongBang.setText(ds.size() + " khoản, tổng "
                        + soTien(tong) + ".");
            } else {
                hienNhanThang(false);
                lblTrangThaiThang.setText("");
                lblTongBang.setText("Tháng " + ten + " chưa chốt.");
            }
        } catch (LoiKhongCoQuyen | LoiCsdl e) {
            bangPhaiNop.getItems().clear();
            lblTongBang.setText("");
            hienLoi(e.getMessage());
        }
    }

    /** Nhãn bo tròn "Đã chốt" hoặc "Chưa chốt" cạnh ô chọn tháng. */
    private void hienNhanThang(boolean daChot) {
        nhanTrangThaiThang.setText(daChot ? "Đã chốt" : "Chưa chốt");
        nhanTrangThaiThang.getStyleClass().removeAll("tot", "canh-bao");
        nhanTrangThaiThang.getStyleClass().add(daChot ? "tot" : "canh-bao");
        nhanTrangThaiThang.setVisible(true);
    }

    private static String tenThang(YearMonth thang) {
        return thang.format(ChotCongNoService.DINH_DANG_THANG);
    }

    private static String soTien(BigDecimal giaTri) {
        return String.format(VI_VN, "%,.0f đ", giaTri);
    }

    private void anThongBao() {
        loiThang.setVisible(false);
        cboThang.getStyleClass().remove(KIEU_O_SAI);
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        lblCanhBao.setVisible(false);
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
