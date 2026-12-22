package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoThuDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.XuatExcel;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/** Điều khiển màn hình xuất báo cáo thu Excel (US-018, AC-118). */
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
        Ngay.ganDinhDang(oThang);
        oThang.setValue(LocalDate.now().withDayOfMonth(1));
        cotStt.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().stt())));
        cotBienLai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().soBienLai()));
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo()));
        cotTong.setCellValueFactory(d -> new SimpleStringProperty(
                soTien(d.getValue().tongTien())));
        cotNgayThu.setCellValueFactory(d -> new SimpleStringProperty(
                DINH_DANG_NGAY.format(d.getValue().thoiDiem())));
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
            if (!baoCao.coDuLieu()) {
                bang.setItems(FXCollections.observableArrayList());
                thongBao.setText(cauKhongCoDuLieu(thang));
                return;
            }
            bang.setItems(FXCollections.observableArrayList(
                    baoCao.cacPhieu()));
            thongBao.setText(moTaKetQua(baoCao));
            chonNoiLuu(baoCao);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            HopThoai.baoLoi("Không thể lập báo cáo", loi.getMessage());
        }
    }

    /**
     * Câu báo khi tháng không có phiếu thu nào còn hiệu lực (AC-051).
     *
     * @param thang tháng báo cáo
     * @return câu hiện trên màn, vd "Tháng 12/2026 không có dữ liệu thu."
     */
    static String cauKhongCoDuLieu(YearMonth thang) {
        return "Tháng " + DINH_DANG_THANG.format(thang.atDay(1))
                + " không có dữ liệu thu.";
    }

    private static String moTaKetQua(BaoCaoThu baoCao) {
        int soPhieuCc = baoCao.cacPhieu().size();
        int soPhieuTh = baoCao.thuHo().cacPhieu().size();
        if (soPhieuTh == 0) {
            return "Có " + soPhieuCc + " phiếu thu chưa hủy.";
        }
        if (soPhieuCc == 0) {
            return "Không có phiếu thu chung cư; có " + soPhieuTh
                    + " phiếu thu hộ.";
        }
        return "Có " + soPhieuCc + " phiếu thu chung cư và "
                + soPhieuTh + " phiếu thu hộ.";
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
        File tep = chonTep.showSaveDialog(cuaSo);
        if (tep == null) {
            return;
        }
        try {
            XuatExcel.xuatBaoCaoThu(tep.toPath(), baoCao);
            HopThoai.baoThanhCong("Xuất báo cáo",
                    "Đã lưu báo cáo thu tại: " + tep.getAbsolutePath());
        } catch (IOException | IllegalArgumentException loi) {
            HopThoai.baoLoi("Không thể lưu báo cáo",
                    "Không lưu được tệp Excel. Hãy đóng tệp nếu đang mở "
                            + "trong Excel rồi thử lại.");
        }
    }

    private static String soTien(BigDecimal tien) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", tien);
    }
}