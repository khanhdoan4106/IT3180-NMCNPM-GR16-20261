package com.bluemoon.controller;

import com.bluemoon.dao.CuDanDaoJdbc;
import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDaoJdbc;
import com.bluemoon.dao.ThongKeDaoJdbc;
import com.bluemoon.model.SoLieuCuDan;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.CuDanService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.ManHinh;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

/**
 * Trang chính ({@code trang-chinh.fxml}): số hộ, số nhân khẩu, tổng thu
 * tháng và biểu đồ công nợ sáu tháng.
 */
public class TrangChinhController {

    /** Thay chữ số khi chưa đọc được dữ liệu. */
    private static final String CHUA_CO_SO = "–";

    private final CuDanService cuDanService =
            new CuDanService(new CuDanDaoJdbc());
    private final ThongKeService thongKeService =
            new ThongKeService(new ThongKeDaoJdbc());
    private final ChotCongNoService chotCongNoService =
            new ChotCongNoService(new HoGiaDinhDaoJdbc(),
                    new KhoanPhiDaoJdbc(), new DotThuDaoJdbc(),
                    new PhaiNopDaoJdbc());
    private final NumberFormat dinhDangSo =
            NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));

    @FXML
    private Label soHo;
    @FXML
    private Label soNhanKhau;
    @FXML
    private Label tongThuThang;
    @FXML
    private Label tyLeThuThang;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private HBox hangNhacChot;
    @FXML
    private Label cauNhacChot;
    @FXML
    private StackedBarChart<String, Number> bieuDoCongNo;

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        hangNhacChot.managedProperty().bind(hangNhacChot.visibleProperty());
        taiLai();
    }

    @FXML
    private void taiLai() {
        hienNhacChot();
        try {
            SoLieuCuDan soLieu = cuDanService.laySoLieu();
            soHo.setText(dinhDangSo.format(soLieu.soHo()));
            soNhanKhau.setText(dinhDangSo.format(soLieu.soNhanKhau()));
            tongThuThang.setText(dinhDangSo.format(
                    thongKeService.tongThuThangHienTai()) + " đ");
            hienBieuDoCongNo(thongKeService.congNoSauThangGanNhat());
            thongBaoLoi.setVisible(false);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            soHo.setText(CHUA_CO_SO);
            soNhanKhau.setText(CHUA_CO_SO);
            tongThuThang.setText(CHUA_CO_SO);
            tyLeThuThang.setText(CHUA_CO_SO);
            bieuDoCongNo.setData(FXCollections.observableArrayList());
            thongBaoLoi.setText(loi.getMessage());
            thongBaoLoi.setVisible(true);
        }
    }

    private void hienBieuDoCongNo(List<ThongKeCongNoThang> cacThang) {
        XYChart.Series<String, Number> dungHan = new XYChart.Series<>();
        dungHan.setName("Thu đúng hạn");
        XYChart.Series<String, Number> treHan = new XYChart.Series<>();
        treHan.setName("Thu trễ hạn");
        XYChart.Series<String, Number> conNo = new XYChart.Series<>();
        conNo.setName("Còn nợ");

        for (ThongKeCongNoThang thang : cacThang) {
            String nhan = String.format(Locale.ROOT, "%02d/%d",
                    thang.thang().getMonthValue(), thang.thang().getYear());
            if (!thang.daChot()) {
                nhan += "\nChưa chốt";
            }
            themDuLieu(dungHan, nhan, thang.thuDungHan(),
                    "Thu đúng hạn");
            themDuLieu(treHan, nhan, thang.thuTreHan(),
                    "Thu trễ hạn");
            themDuLieu(conNo, nhan, thang.conNo(), "Còn nợ");
        }
        bieuDoCongNo.setData(FXCollections.observableArrayList(
                dungHan, treHan, conNo));
        bieuDoCongNo.setCategoryGap(32);
        bieuDoCongNo.setBarGap(2);

        ThongKeCongNoThang hienTai = cacThang.get(cacThang.size() - 1);
        tyLeThuThang.setText(hienTai.daChot()
                ? "Tỷ lệ thu công nợ: " + hienTai.tyLeThu() + "%"
                : "Tỷ lệ thu công nợ: Chưa chốt");
    }

    private void themDuLieu(XYChart.Series<String, Number> chuoi,
            String nhan, java.math.BigDecimal soTien, String tenChuoi) {
        XYChart.Data<String, Number> duLieu = new XYChart.Data<>(
                nhan, soTien.doubleValue() / 1_000_000d);
        duLieu.nodeProperty().addListener((observable, cu, moi) -> {
            if (moi != null) {
                Tooltip.install(moi, new Tooltip(tenChuoi + ": "
                        + dinhDangSo.format(soTien) + " đ"));
            }
        });
        chuoi.getData().add(duLieu);
    }

    /** Giả định 15: nhắc chốt khi tháng hiện tại chưa chốt. */
    private void hienNhacChot() {
        Optional<String> cau = chotCongNoService.cauNhacChot();
        cauNhacChot.setText(cau.orElse(""));
        hangNhacChot.setVisible(cau.isPresent());
    }

    @FXML
    private void moChotCongNo() {
        DieuHuong.yeuCauMo(ManHinh.CHOT_CONG_NO);
    }
}
