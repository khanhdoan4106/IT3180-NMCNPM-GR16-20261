package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.NoDongDaoJdbc;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NoDongService;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.TimKiem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Điều khiển màn hình danh sách hộ nợ đọng (US-017, AC-119). */
public class NoDongController {

    private final NoDongService service;
    private List<HoNoDong> danhSach = List.of();
    private final NumberFormat dinhDangSo =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));

    @FXML private TextField oTimKiem;
    @FXML private TableView<HoNoDong> bang;
    @FXML private TableColumn<HoNoDong, String> cotMaCanHo;
    @FXML private TableColumn<HoNoDong, String> cotChuHo;
    @FXML private TableColumn<HoNoDong, String> cotSoThangNo;
    @FXML private TableColumn<HoNoDong, String> cotTongTienNo;
    @FXML private TableColumn<HoNoDong, String> cotTienThuHo;
    @FXML private TableColumn<HoNoDong, String> cotTrangThai;
    @FXML private Label thongBaoLoi;
    @FXML
    private Label bangTrong;
    @FXML
    private Label nhanSoDong;

    /** Dùng DAO JDBC mặc định. */
    public NoDongController() {
        this(new NoDongService(new NoDongDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định.
     *
     * @param service nghiệp vụ nợ đọng
     */
    public NoDongController(NoDongService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        cotMaCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo()));
        cotSoThangNo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().soThangNo() + " tháng"));
        cotTongTienNo.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangSo.format(d.getValue().tongTienNo()) + " đ"));
        cotTienThuHo.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangSo.format(d.getValue().tienThuHo()) + " đ"));
        cotTrangThai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().dangO() ? "Đang ở" : "Đã chuyển đi"));
        NhanTrangThai.gan(cotTrangThai);
        oTimKiem.textProperty().addListener((o, cu, moi) -> apDungLoc());
        taiLai();
    }

    /** Đọc lại danh sách hộ còn nợ từ ba tháng đã chốt. */
    @FXML
    private void taiLai() {
        thongBaoLoi.setVisible(false);
        try {
            danhSach = service.danhSachNoDong();
            CotBang.daTai(bang);
            apDungLoc();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            danhSach = List.of();
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang);
            nhanSoDong.setText("");
            thongBaoLoi.setText(loi.getMessage());
            thongBaoLoi.setVisible(true);
        }
    }

    private void apDungLoc() {
        if (CotBang.chuaTai(bang)) {
            return;
        }
        String tuKhoa = oTimKiem.getText();
        List<HoNoDong> ketQua = danhSach.stream()
                .filter(ho -> TimKiem.khop(ho.maCanHo(), tuKhoa)
                        || TimKiem.khop(ho.tenChuHo(), tuKhoa))
                .toList();
        bangTrong.setText(GiaoDienChung.cauBangTrong(
                danhSach.isEmpty() ? "" : tuKhoa,
                "Không có hộ nào nợ từ 3 tháng trở lên.", "hộ"));
        CotBang.napGiuCho(bang, ketQua, HoNoDong::maCanHo);
        nhanSoDong.setText(GiaoDienChung.soDong(ketQua.size(),
                danhSach.size(), "hộ"));
    }
}