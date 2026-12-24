package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoThuDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DoiChieuQuy;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.XuatExcel;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.StringConverter;

/** Điều khiển màn hình xuất báo cáo thu Excel (US-018, AC-118). */
public class BaoCaoThuController {

    private static final DateTimeFormatter DINH_DANG_THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final BaoCaoThuService service =
            new BaoCaoThuService(new BaoCaoThuDaoJdbc());

    @FXML private ComboBox<YearMonth> oThang;
    @FXML private Label thongBao;
    @FXML private FlowPane doiChieuQuy;
    @FXML private Label quyTienMat;
    @FXML private Label quyChuyenKhoan;
    @FXML private Label quyTong;
    @FXML private Label quyThuHo;
    @FXML private TableView<DongBaoCaoThu> bang;
    @FXML private TableColumn<DongBaoCaoThu, String> cotStt;
    @FXML private TableColumn<DongBaoCaoThu, String> cotBienLai;
    @FXML private TableColumn<DongBaoCaoThu, String> cotCanHo;
    @FXML private TableColumn<DongBaoCaoThu, String> cotChuHo;
    @FXML private TableColumn<DongBaoCaoThu, String> cotTong;
    @FXML private TableColumn<DongBaoCaoThu, String> cotNgayThu;

    /** Bảng hẹp hơn mức này thì cột Ngày thu xếp hai dòng. */
    private static final double BANG_HEP = 800;

    /** Bề rộng cột Ngày thu khi xếp hai dòng: vừa đủ "dd/MM/yyyy". */
    private static final double NGAY_THU_HAI_DONG = 112;

    @FXML
    private void initialize() {
        thongBao.managedProperty().bind(thongBao.visibleProperty());
        doiChieuQuy.managedProperty().bind(doiChieuQuy.visibleProperty());
        doiChieuQuy.setVisible(false);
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
        // Bảng hẹp: ngày, giờ xếp hai dòng để nhường chỗ cho tên chủ hộ.
        CotBang.hienDuNoiDung(cotNgayThu);
        double rongNgayThu = cotNgayThu.getPrefWidth();
        bang.widthProperty().addListener((o, cu, moi) ->
                cotNgayThu.setPrefWidth(moi.doubleValue() < BANG_HEP
                        ? NGAY_THU_HAI_DONG : rongNgayThu));

        YearMonth hienTai = YearMonth.now();
        oThang.setConverter(new StringConverter<>() {
            @Override
            public String toString(YearMonth thang) {
                return thang == null ? ""
                        : "Tháng " + DINH_DANG_THANG.format(thang);
            }

            @Override
            public YearMonth fromString(String chuoi) {
                return null;
            }
        });
        try {
            oThang.getItems().setAll(service.cacThangChonDuoc(hienTai));
            oThang.setValue(hienTai);
            xemThang();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            oThang.getItems().setAll(hienTai);
            oThang.setValue(hienTai);
            CotBang.chuaTaiDuoc(bang, CotBang.CHUA_TAI_MO_LAI);
            hienLoi(loi.getMessage());
        }
        oThang.valueProperty().addListener((o, cu, moi) -> xemThang());
    }

    /** Hiện các phiếu thu của tháng đang chọn. */
    private BaoCaoThu xemThang() {
        try {
            YearMonth thang = oThang.getValue();
            BaoCaoThu baoCao = service.taoBaoCao(thang);
            CotBang.daTai(bang);
            bang.getItems().setAll(baoCao.cacPhieu());
            hienDoiChieuQuy(baoCao.doiChieuQuy());
            hienThongBao(baoCao.coDuLieu() ? moTaKetQua(baoCao)
                    : cauKhongCoDuLieu(thang));
            return baoCao;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            bang.getItems().clear();
            CotBang.chuaTaiDuoc(bang, CotBang.CHUA_TAI_MO_LAI);
            doiChieuQuy.setVisible(false);
            hienLoi(loi.getMessage());
            return null;
        }
    }

    @FXML
    private void xuatBaoCao() {
        BaoCaoThu baoCao = xemThang();
        if (baoCao != null && baoCao.coDuLieu()) {
            chonNoiLuu(baoCao);
        }
    }

    /** Tiền đã nhận trong tháng theo hình thức, gồm cả thu hộ. */
    private void hienDoiChieuQuy(DoiChieuQuy quy) {
        quyTienMat.setText("Tiền mặt: " + soTien(quy.tienMat()));
        quyChuyenKhoan.setText("Chuyển khoản: "
                + soTien(quy.chuyenKhoan()));
        quyTong.setText("Tổng đã nhận: " + soTien(quy.tongDaNhan()));
        quyThuHo.setText("Trong đó thu hộ: " + soTien(quy.thuHo()));
        doiChieuQuy.setVisible(true);
    }

    private void hienLoi(String cau) {
        hienThongBao(cau);
        thongBao.getStyleClass().setAll("label", "thong-bao-loi");
    }

    private void hienThongBao(String cau) {
        thongBao.getStyleClass().setAll("label", "chu-phu");
        thongBao.setText(cau);
        thongBao.setVisible(!cau.isEmpty());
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
            HopThoai.baoDaLuuTep("Đã xuất báo cáo thu", tep.toPath());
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