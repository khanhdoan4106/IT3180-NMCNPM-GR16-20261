package com.bluemoon.controller;

import com.bluemoon.dao.CuDanDaoJdbc;
import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDaoJdbc;
import com.bluemoon.dao.PhuongTienDaoJdbc;
import com.bluemoon.dao.ThongKeDaoJdbc;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.SoLieuCuDan;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.CuDanService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.util.BeRongCot;
import com.bluemoon.util.BieuDoCotCoNhan;
import com.bluemoon.util.BieuTuong;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.ManHinh;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Trang chính ({@code trang-chinh.fxml}): số hộ, số nhân khẩu, tổng thu
 * tháng và biểu đồ công nợ sáu tháng.
 */
public class TrangChinhController {

    private static final String KIEU_SO_DAI = "dai";
    /** Số chữ còn vừa thẻ ở cỡ to: "99.999.999 đ". */
    private static final int SO_CHU_VUA_THE = 12;
    /**
     * Màn hình ở khung Tác vụ nhanh, theo thứ tự hiện; chỉ hiện màn vai trò
     * được mở (US-022) và đã có giao diện.
     */
    private static final List<ManHinh> TAC_VU_NHANH = List.of(
            ManHinh.THU_PHI, ManHinh.HO_GIA_DINH, ManHinh.NHAN_KHAU,
            ManHinh.NO_DONG, ManHinh.BAO_CAO_THU);

    /** Cạnh biểu tượng trên nút tác vụ nhanh (điểm ảnh). */
    private static final double CANH_BIEU_TUONG_TAC_VU = 20;

    /** Thay cho tỷ lệ thu khi tháng này chưa chốt công nợ. */
    private static final String CHUA_CHOT_THANG = "Chưa chốt công nợ";

    /** Thay chữ số khi chưa đọc được dữ liệu. */
    private static final String CHUA_CO_SO = "–";

    private final CuDanService cuDanService =
            new CuDanService(new CuDanDaoJdbc());
    private final ThongKeService thongKeService =
            new ThongKeService(new ThongKeDaoJdbc());
    private final ChotCongNoService chotCongNoService =
            new ChotCongNoService(new HoGiaDinhDaoJdbc(),
                    new KhoanPhiDaoJdbc(), new PhuongTienDaoJdbc(),
                    new DotThuDaoJdbc(),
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
    private BieuDoCotCoNhan bieuDoCongNo;
    @FXML
    private VBox khungTacVuNhanh;
    @FXML
    private FlowPane hangTacVuNhanh;

    @FXML
    private void initialize() {
        // Từ trăm triệu ("100.000.000 đ") chữ nhỏ lại cho vừa thẻ.
        tongThuThang.textProperty().addListener((o, cu, moi) -> {
            tongThuThang.getStyleClass().remove(KIEU_SO_DAI);
            if (moi != null && moi.length() > SO_CHU_VUA_THE) {
                tongThuThang.getStyleClass().add(KIEU_SO_DAI);
            }
        });
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        hangNhacChot.managedProperty().bind(hangNhacChot.visibleProperty());
        khungTacVuNhanh.managedProperty().bind(
                khungTacVuNhanh.visibleProperty());
        // ui.md "Quy tắc biểu đồ": tính lại bề rộng cột khi trục X đổi
        // cỡ (cửa sổ đổi cỡ, chú giải xuống dòng...).
        bieuDoCongNo.getXAxis().widthProperty().addListener(
                o -> chinhBeRongCot());
        taoTacVuNhanh();
        taiLai();
    }

    /**
     * Các màn ở khung Tác vụ nhanh mà vai trò được mở, theo thứ tự hiện.
     *
     * @param vaiTro vai trò người đăng nhập
     * @return danh sách màn hình, rỗng khi không có màn nào
     */
    static List<ManHinh> tacVuNhanh(VaiTro vaiTro) {
        List<ManHinh> duocMo = new ArrayList<>();
        for (ManHinh manHinh : TAC_VU_NHANH) {
            if (manHinh.duocMo(vaiTro) && manHinh.getTepFxml() != null) {
                duocMo.add(manHinh);
            }
        }
        return duocMo;
    }

    private void taoTacVuNhanh() {
        List<ManHinh> cacMan = PhienDangNhap.nguoiDung()
                .map(NguoiDung::vaiTro).map(TrangChinhController::tacVuNhanh)
                .orElse(List.of());
        for (ManHinh manHinh : cacMan) {
            Button nut = new Button(manHinh.getTen());
            nut.getStyleClass().add("nut-tac-vu");
            String duongVe = BieuTuong.cua(manHinh);
            if (duongVe != null) {
                nut.setGraphic(BieuTuong.tao(duongVe, CANH_BIEU_TUONG_TAC_VU));
            }
            nut.setMinWidth(Button.USE_PREF_SIZE);
            nut.setOnAction(e -> DieuHuong.yeuCauMo(manHinh));
            hangTacVuNhanh.getChildren().add(nut);
        }
        khungTacVuNhanh.setVisible(!cacMan.isEmpty());
    }

    /**
     * Nạp lại số liệu. Số hộ, số nhân khẩu và phần thống kê thu (tổng thu,
     * tỷ lệ thu, biểu đồ) đọc riêng: phần này lỗi thì phần kia vẫn hiện.
     */
    @FXML
    private void taiLai() {
        hienNhacChot();
        String loiCuDan = taiSoLieuCuDan();
        String loiThongKe = taiThongKeThu();
        String loi = loiCuDan != null ? loiCuDan : loiThongKe;
        thongBaoLoi.setText(loi == null ? "" : loi);
        thongBaoLoi.setVisible(loi != null);
    }

    /** Trả về câu báo lỗi, hoặc {@code null} khi đọc được. */
    private String taiSoLieuCuDan() {
        try {
            SoLieuCuDan soLieu = cuDanService.laySoLieu();
            soHo.setText(dinhDangSo.format(soLieu.soHo()));
            soNhanKhau.setText(dinhDangSo.format(soLieu.soNhanKhau()));
            return null;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            soHo.setText(CHUA_CO_SO);
            soNhanKhau.setText(CHUA_CO_SO);
            return loi.getMessage();
        }
    }

    /** Trả về câu báo lỗi, hoặc {@code null} khi đọc được. */
    private String taiThongKeThu() {
        try {
            tongThuThang.setText(dinhDangSo.format(
                    thongKeService.tongThuThangHienTai()) + " đ");
            hienBieuDoCongNo(thongKeService.congNoSauThangGanNhat());
            return null;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            tongThuThang.setText(CHUA_CO_SO);
            tyLeThuThang.setText(CHUA_CO_SO);
            bieuDoCongNo.setData(FXCollections.observableArrayList());
            bieuDoCongNo.datChuDauCot(Map.of());
            return loi.getMessage();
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
            String nhan = nhanMoc(thang);
            themDuLieu(dungHan, nhan, thang.thuDungHan(),
                    "Thu đúng hạn");
            themDuLieu(treHan, nhan, thang.thuTreHan(),
                    "Thu trễ hạn");
            themDuLieu(conNo, nhan, thang.conNo(), "Còn nợ");
        }
        bieuDoCongNo.setData(FXCollections.observableArrayList(
                dungHan, treHan, conNo));
        bieuDoCongNo.datChuDauCot(tyLeTrenDauCot(cacThang));
        chinhBeRongCot();

        if (cacThang.isEmpty()) {
            tyLeThuThang.setText(CHUA_CHOT_THANG);
            return;
        }
        ThongKeCongNoThang hienTai = cacThang.get(cacThang.size() - 1);
        tyLeThuThang.setText(hienTai.daChot()
                ? "Tỷ lệ thu công nợ: " + hienTai.tyLeThu() + "%"
                : CHUA_CHOT_THANG);
    }

    /**
     * Nhãn mốc trên trục X: "MM/yyyy", tháng chưa chốt thêm dòng
     * "Chưa chốt".
     *
     * @param thang số liệu của tháng
     * @return nhãn mốc
     */
    static String nhanMoc(ThongKeCongNoThang thang) {
        String nhan = String.format(Locale.ROOT, "%02d/%d",
                thang.thang().getMonthValue(), thang.thang().getYear());
        return thang.daChot() ? nhan : nhan + "\nChưa chốt";
    }

    /**
     * Chữ trên đầu cột: tỷ lệ thu của mỗi tháng đã chốt, lấy từ
     * {@link ThongKeCongNoThang#tyLeThu()} (giả định 46). Tháng chưa chốt
     * không ghi.
     *
     * @param cacThang số liệu sáu tháng, theo thứ tự trên trục X
     * @return chữ theo nhãn mốc
     */
    static Map<String, String> tyLeTrenDauCot(
            List<ThongKeCongNoThang> cacThang) {
        Map<String, String> ketQua = new LinkedHashMap<>();
        for (ThongKeCongNoThang thang : cacThang) {
            if (thang.daChot()) {
                ketQua.put(nhanMoc(thang), thang.tyLeThu() + "%");
            }
        }
        return ketQua;
    }

    /**
     * Đặt khoảng trống giữa hai cột để cột rộng 45% khoảng mốc, tối đa
     * 72 px ({@link BeRongCot}). Cột chồng nên không có khoảng giữa các
     * chuỗi trong một mốc.
     */
    private void chinhBeRongCot() {
        int soMoc = bieuDoCongNo.getData().isEmpty() ? 0
                : bieuDoCongNo.getData().get(0).getData().size();
        bieuDoCongNo.setCategoryGap(BeRongCot.khoangGiuaCot(
                bieuDoCongNo.getXAxis().getWidth(), soMoc));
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
