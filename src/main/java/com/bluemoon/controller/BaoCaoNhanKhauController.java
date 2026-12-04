package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoNhanKhauDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import com.bluemoon.service.BaoCaoNhanKhauService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.XuatExcel;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.print.PrinterJob;

/** Điều khiển màn hình báo cáo nhân khẩu tạm vắng. */
public class BaoCaoNhanKhauController {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BaoCaoNhanKhauService service =
            new BaoCaoNhanKhauService(new BaoCaoNhanKhauDaoJdbc());

    @FXML private DatePicker oNgayBaoCao;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoThanhCong;
    @FXML private Label thongBaoRong;
    @FXML private Label ngayBaoCaoIn;
    @FXML private TableView<DongBaoCaoNhanKhau> bang;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotHoTen;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotNgaySinh;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotCccd;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotCanHo;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotTuNgay;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotDenNgay;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotLyDo;
    @FXML private TableColumn<DongBaoCaoNhanKhau, String> cotNoiDen;
    @FXML private Button nutXuatExcel;
    @FXML private Button nutIn;
    @FXML private VBox vungIn;

    /** Khởi tạo bộ điều khiển và mặc định báo cáo hôm nay. */
    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(
                thongBaoLoi.visibleProperty());
        thongBaoThanhCong.managedProperty().bind(
                thongBaoThanhCong.visibleProperty());
        thongBaoRong.managedProperty().bind(
                thongBaoRong.visibleProperty());
        Ngay.ganDinhDang(oNgayBaoCao);
        oNgayBaoCao.setValue(LocalDate.now());
        cauHinhBang();
        taiBaoCao();
    }

    private void cauHinhBang() {
        cotHoTen.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().hoTen()));
        cotNgaySinh.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().ngaySinh().format(NGAY)));
        cotCccd.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().soCccd())));
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotTuNgay.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tuNgay().format(NGAY)));
        cotDenNgay.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().denNgay().format(NGAY)));
        cotLyDo.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().lyDo())));
        cotNoiDen.setCellValueFactory(d -> new SimpleStringProperty(
                giaTri(d.getValue().noiDen())));
    }

    private static String giaTri(String giaTri) {
        return giaTri == null ? "" : giaTri;
    }

    /** Tải danh sách tạm vắng theo ngày được chọn. */
    @FXML
    private void taiBaoCao() {
        anThongBao();
        LocalDate ngay = oNgayBaoCao.getValue();
        if (ngay == null) {
            hienLoi("Vui lòng chọn ngày báo cáo.");
            return;
        }
        try {
            List<DongBaoCaoNhanKhau> duLieu = service.lapBaoCao(ngay);
            bang.setItems(FXCollections.observableArrayList(duLieu));
            ngayBaoCaoIn.setText("Ngày báo cáo: " + ngay.format(NGAY));
            boolean rong = duLieu.isEmpty();
            thongBaoRong.setVisible(rong);
            if (rong) {
                thongBaoRong.setText(
                        "Không có dữ liệu nhân khẩu tạm vắng tại ngày "
                        + ngay.format(NGAY) + ".");
            }
            nutXuatExcel.setDisable(rong);
            nutIn.setDisable(rong);
        } catch (IllegalArgumentException | LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            nutXuatExcel.setDisable(true);
            nutIn.setDisable(true);
            hienLoi(loi.getMessage());
        }
    }

    /** Mở hộp thoại lưu và xuất báo cáo thành tệp Excel. */
    @FXML
    private void xuatExcel() {
        if (bang.getItems().isEmpty()) {
            hienLoi("Không có dữ liệu để xuất.");
            return;
        }
        FileChooser chonTep = new FileChooser();
        chonTep.setTitle("Lưu báo cáo nhân khẩu tạm vắng");
        chonTep.setInitialFileName("bao-cao-tam-vang-"
                + oNgayBaoCao.getValue() + ".xlsx");
        chonTep.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel (*.xlsx)", "*.xlsx"));
        Window cuaSo = bang.getScene() == null
                ? null : bang.getScene().getWindow();
        java.io.File tep = chonTep.showSaveDialog(cuaSo);
        if (tep == null) {
            return;
        }
        try {
            XuatExcel.xuatTamVang(Path.of(tep.toURI()),
                    oNgayBaoCao.getValue(), bang.getItems());
            hienThanhCong("Đã xuất báo cáo Excel thành công.");
        } catch (IOException | IllegalArgumentException loi) {
            hienLoi("Không thể xuất tệp Excel: " + loi.getMessage());
        }
    }

    /** In báo cáo; có thể chọn máy in PDF trong hộp thoại hệ thống. */
    @FXML
    private void inBaoCao() {
        if (bang.getItems().isEmpty()) {
            hienLoi("Không có dữ liệu để in.");
            return;
        }
        PrinterJob congViec = PrinterJob.createPrinterJob();
        if (congViec == null) {
            hienLoi("Không tìm thấy máy in khả dụng.");
            return;
        }
        Window cuaSo = bang.getScene() == null
                ? null : bang.getScene().getWindow();
        if (congViec.showPrintDialog(cuaSo)) {
            vungIn.applyCss();
            vungIn.layout();
            if (congViec.printPage(vungIn)) {
                congViec.endJob();
                hienThanhCong(
                        "Đã gửi báo cáo tới máy in. Có thể chọn máy in PDF.");
            } else {
                congViec.cancelJob();
                hienLoi("Không thể in báo cáo.");
            }
        } else {
            congViec.cancelJob();
        }
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoThanhCong.setVisible(false);
        thongBaoRong.setVisible(false);
    }

    private void hienLoi(String noiDung) {
        thongBaoLoi.setText(noiDung);
        thongBaoLoi.setVisible(true);
    }

    private void hienThanhCong(String noiDung) {
        thongBaoThanhCong.setText(noiDung);
        thongBaoThanhCong.setVisible(true);
    }
}
