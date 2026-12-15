package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.NoDongDaoJdbc;
import com.bluemoon.model.HoNoDong;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NoDongService;
import com.bluemoon.util.TimKiem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoRong;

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
        thongBaoRong.managedProperty().bind(thongBaoRong.visibleProperty());
        cotMaCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo()
                        + (d.getValue().dangO() ? "" : " (Đã chuyển đi)")));
        cotSoThangNo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().soThangNo() + " tháng"));
        cotTongTienNo.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangSo.format(d.getValue().tongTienNo()) + " đ"));
        cotTienThuHo.setCellValueFactory(d -> new SimpleStringProperty(
                dinhDangSo.format(d.getValue().tienThuHo()) + " đ"));
        oTimKiem.textProperty().addListener((o, cu, moi) -> apDungLoc());
        taiLai();
    }

    /** Đọc lại danh sách hộ còn nợ từ ba tháng đã chốt. */
    @FXML
    private void taiLai() {
        thongBaoLoi.setVisible(false);
        thongBaoRong.setVisible(false);
        try {
            danhSach = service.danhSachNoDong();
            apDungLoc();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            danhSach = List.of();
            bang.setItems(FXCollections.observableArrayList());
            thongBaoLoi.setText(loi.getMessage());
            thongBaoLoi.setVisible(true);
        }
    }

    private void apDungLoc() {
        String tuKhoa = oTimKiem.getText();
        List<HoNoDong> ketQua = danhSach.stream()
                .filter(ho -> TimKiem.khop(ho.maCanHo(), tuKhoa)
                        || TimKiem.khop(ho.tenChuHo(), tuKhoa))
                .toList();
        bang.setItems(FXCollections.observableArrayList(ketQua));
        thongBaoRong.setVisible(ketQua.isEmpty());
        thongBaoRong.setText(danhSach.isEmpty()
                ? "Không có hộ nào nợ từ 3 tháng trở lên."
                : "Không tìm thấy hộ phù hợp.");
    }
}