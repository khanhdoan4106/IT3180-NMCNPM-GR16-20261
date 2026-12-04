package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.TraCuuPhiDaoJdbc;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.service.TraCuuPhiService.KetQuaCongNo;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Điều khiển khu vực tra cứu công nợ phí ({@code tra-cuu-phi.fxml}, US-010).
 */
public class TraCuuPhiController {

    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat DINH_DANG_TIEN =
            NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));

    private final TraCuuPhiService service;

    @FXML private Label thongBaoLoi;
    @FXML private TextField oTimKiem;

    @FXML private TableView<HoTraCuuPhi> bangHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotMaCanHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotChuHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotTrangThaiHo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotSoKhoanNo;
    @FXML private TableColumn<HoTraCuuPhi, String> cotTongNoHo;

    @FXML private Label nhanHoDangChon;
    @FXML private Label nhanCanhBaoChuyenDi;

    @FXML private TableView<KhoanNo> bangKhoanNo;
    @FXML private TableColumn<KhoanNo, String> cotDotThu;
    @FXML private TableColumn<KhoanNo, String> cotTenKhoanPhi;
    @FXML private TableColumn<KhoanNo, String> cotHanNop;
    @FXML private TableColumn<KhoanNo, String> cotSoTien;
    @FXML private Label nhanTongCongNo;

    /** Khởi tạo controller mặc định. */
    public TraCuuPhiController() {
        this.service = new TraCuuPhiService(new TraCuuPhiDaoJdbc());
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        nhanCanhBaoChuyenDi.managedProperty().bind(
                nhanCanhBaoChuyenDi.visibleProperty());

        cauHinhBangHo();
        cauHinhBangKhoanNo();

        bangHo.getSelectionModel().selectedItemProperty().addListener(
                (obs, cu, moi) -> hienThiCongNo(moi));

        taiDanhSachHo("");
    }

    @FXML
    private void timKiem() {
        anLoi();
        taiDanhSachHo(oTimKiem.getText());
    }

    @FXML
    private void taiLai() {
        anLoi();
        oTimKiem.clear();
        taiDanhSachHo("");
    }

    private void cauHinhBangHo() {
        bangHo.setPlaceholder(
                new Label("Không tìm thấy hộ gia đình phù hợp."));
        cotMaCanHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().tenChuHo()));
        cotTrangThaiHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().dangO() ? "Đang ở" : "Đã chuyển đi"));
        cotSoKhoanNo.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().soKhoanNo())));
        cotTongNoHo.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangTien(d.getValue().tongNo())));
    }

    private void cauHinhBangKhoanNo() {
        bangKhoanNo.setPlaceholder(
                new Label("Hộ không còn khoản phí bắt buộc nào chưa đóng."));
        cotDotThu.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().nhanDotThu()));
        cotTenKhoanPhi.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().tenKhoanPhi()));
        cotHanNop.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().hanNop().format(DINH_DANG_NGAY)));
        cotSoTien.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangTien(d.getValue().soTien())));
    }

    private void taiDanhSachHo(String tuKhoa) {
        try {
            List<HoTraCuuPhi> ds = service.timHo(tuKhoa);
            bangHo.getItems().setAll(ds);
            if (ds.size() == 1) {
                bangHo.getSelectionModel().selectFirst();
            } else {
                xoaChiTietCongNo();
            }
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void hienThiCongNo(HoTraCuuPhi ho) {
        anLoi();
        if (ho == null) {
            xoaChiTietCongNo();
            return;
        }
        nhanHoDangChon.setText(
                "Công nợ hộ " + ho.maCanHo() + " – " + ho.tenChuHo());
        if (!ho.dangO()) {
            nhanCanhBaoChuyenDi.setText(
                    "Hộ đã chuyển đi – chỉ thu các khoản còn nợ.");
            nhanCanhBaoChuyenDi.setVisible(true);
        } else {
            nhanCanhBaoChuyenDi.setVisible(false);
        }
        try {
            KetQuaCongNo kq = service.layCongNoCuaHo(ho.hoId());
            bangKhoanNo.getItems().setAll(kq.cacKhoanNo());
            nhanTongCongNo.setText(dinhDangTien(kq.tongNo()));
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void xoaChiTietCongNo() {
        nhanHoDangChon.setText("Chọn một hộ để xem chi tiết công nợ");
        nhanCanhBaoChuyenDi.setVisible(false);
        bangKhoanNo.getItems().clear();
        nhanTongCongNo.setText(dinhDangTien(0));
    }

    private void hienLoi(String noiDung) {
        thongBaoLoi.setText(noiDung);
        thongBaoLoi.setVisible(true);
    }

    private void anLoi() {
        thongBaoLoi.setVisible(false);
    }

    private static String dinhDangTien(long soTien) {
        return DINH_DANG_TIEN.format(soTien) + " đ";
    }
}