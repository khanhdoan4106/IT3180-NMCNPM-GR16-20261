package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoThuDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.KhoanBaoCaoThu;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.HopThoai;
import java.io.IOException;
import java.nio.file.Path;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/** Điều khiển màn hình xuất báo cáo thu Excel (US-018). */
public class BaoCaoThuController {

    private static final DateTimeFormatter DINH_DANG_THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final BaoCaoThuService service =
            new BaoCaoThuService(new BaoCaoThuDaoJdbc());

    @FXML private DatePicker oThang;
    @FXML private Label thongBao;
    @FXML private TableView<DongBaoCaoThu> bang;
    @FXML private TableColumn<DongBaoCaoThu, String> cotStt;
    @FXML private TableColumn<DongBaoCaoThu, String> cotBienLai;
    @FXML private TableColumn<DongBaoCaoThu, String> cotCanHo;
    @FXML private TableColumn<DongBaoCaoThu, String> cotChuHo;
    @FXML private TableColumn<DongBaoCaoThu, String> cotTong;
    @FXML private TableColumn<DongBaoCaoThu, String> cotNgayThu;

    @FXML
    private void initialize() {
        com.bluemoon.util.Ngay.ganDinhDang(oThang);
        oThang.setValue(java.time.LocalDate.now().withDayOfMonth(1));
        cotStt.setCellValueFactory(d -> new javafx.beans.property
                .SimpleStringProperty(String.valueOf(d.getValue().stt())));
        cotBienLai.setCellValueFactory(d -> new javafx.beans.property
                .SimpleStringProperty(d.getValue().soBienLai()));
        cotCanHo.setCellValueFactory(d -> new javafx.beans.property
                .SimpleStringProperty(d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new javafx.beans.property
                .SimpleStringProperty(d.getValue().tenChuHo()));
        cotTong.setCellValueFactory(d -> new javafx.beans.property
                .SimpleStringProperty(soTien(d.getValue().tongTien())));
        cotNgayThu.setCellValueFactory(d -> new javafx.beans.property
                .SimpleStringProperty(DINH_DANG_NGAY.format(
                        d.getValue().thoiDiem())));
    }

    @FXML
    private void xuatBaoCao() {
        if (oThang.getValue() == null) {
            thongBao.setText("Vui lòng chọn tháng báo cáo.");
            return;
        }
        try {
            YearMonth thang = YearMonth.from(oThang.getValue());
            BaoCaoThu baoCao = service.taoBaoCao(thang);
            if (baoCao.cacPhieu().isEmpty()) {
                bang.setItems(FXCollections.observableArrayList());
                thongBao.setText("Tháng " + DINH_DANG_THANG.format(
                        thang.atDay(1)) + " không có dữ liệu thu.");
                return;
            }
            bang.setItems(FXCollections.observableArrayList(
                    baoCao.cacPhieu()));
            thongBao.setText("Có " + baoCao.cacPhieu().size()
                    + " phiếu thu chưa hủy.");
            chonNoiLuu(baoCao);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            HopThoai.baoLoi("Không thể lập báo cáo", loi.getMessage());
        }
    }

    private void chonNoiLuu(BaoCaoThu baoCao) {
        FileChooser chonTep = new FileChooser();
        chonTep.setTitle("Lưu báo cáo thu");
        chonTep.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Tệp Excel (*.xlsx)", "*.xlsx"));
        chonTep.setInitialFileName("bao-cao-thu-"
                + baoCao.thang().format(DateTimeFormatter.ofPattern("yyyy-MM"))
                + ".xlsx");
        Window cuaSo = bang.getScene().getWindow();
        java.io.File tep = chonTep.showSaveDialog(cuaSo);
        if (tep == null) {
            return;
        }
        try {
            com.bluemoon.util.XuatExcel.xuatBang(tep.toPath(),
                    "Bao cao thu", tieuDe(baoCao),
                    List.of("Báo cáo thu tháng "
                            + DINH_DANG_THANG.format(
                                    baoCao.thang().atDay(1))),
                    duLieu(baoCao));
            HopThoai.baoThanhCong("Xuất báo cáo",
                    "Đã lưu báo cáo thu tại: " + tep.getAbsolutePath());
        } catch (IOException | IllegalArgumentException loi) {
            HopThoai.baoLoi("Không thể lưu báo cáo",
                    "Không lưu được tệp Excel. Hãy đóng tệp nếu đang mở "
                            + "trong Excel rồi thử lại.");
        }
    }

    private static List<String> tieuDe(BaoCaoThu baoCao) {
        List<String> ketQua = new ArrayList<>(List.of(
                "STT", "Mã căn hộ", "Chủ hộ"));
        for (KhoanBaoCaoThu khoan : baoCao.cacKhoan()) {
            ketQua.add(khoan.ten());
        }
        ketQua.addAll(List.of("Tổng", "Ngày thu", "Số biên lai"));
        return ketQua;
    }

    private static List<List<String>> duLieu(BaoCaoThu baoCao) {
        List<List<String>> ketQua = new ArrayList<>();
        for (DongBaoCaoThu phieu : baoCao.cacPhieu()) {
            List<String> dong = new ArrayList<>(List.of(
                    String.valueOf(phieu.stt()), phieu.maCanHo(),
                    phieu.tenChuHo()));
            for (KhoanBaoCaoThu khoan : baoCao.cacKhoan()) {
                dong.add(soTien(phieu.tienTheoKhoan().getOrDefault(
                        khoan.id(), java.math.BigDecimal.ZERO)));
            }
            dong.add(soTien(phieu.tongTien()));
            dong.add(DINH_DANG_NGAY.format(phieu.thoiDiem()));
            dong.add(phieu.soBienLai());
            ketQua.add(dong);
        }
        List<String> tong = new ArrayList<>(List.of("", "", "Tổng cộng"));
        for (KhoanBaoCaoThu khoan : baoCao.cacKhoan()) {
            tong.add(soTien(baoCao.tongTheoKhoan().getOrDefault(
                    khoan.id(), java.math.BigDecimal.ZERO)));
        }
        tong.add(soTien(baoCao.tongTien()));
        tong.add("");
        tong.add("");
        ketQua.add(tong);
        return ketQua;
    }

    private static String soTien(java.math.BigDecimal tien) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", tien);
    }
}
