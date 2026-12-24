package com.bluemoon.controller;

import com.bluemoon.dao.CuDanDaoJdbc;
import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDaoJdbc;
import com.bluemoon.dao.PhuongTienDaoJdbc;
import com.bluemoon.dao.ThongKeDaoJdbc;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.SoLieuCuDan;
import com.bluemoon.model.ThongKeCongNoThang;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.CuDanService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.NoDongService;
import com.bluemoon.service.PhienDangNhap;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.util.BeRongCot;
import com.bluemoon.util.BieuDoCotCoNhan;
import com.bluemoon.util.BieuTuong;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.SoTien;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.AccessibleRole;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Trang chính ({@code trang-chinh.fxml}): số hộ, số nhân khẩu, tổng thu
 * tháng và biểu đồ công nợ sáu tháng.
 */
public class TrangChinhController {

    private static final String KIEU_GON = "gon";
    /** Màn hình ở khung Tác vụ nhanh của từng vai trò, theo thứ tự hiện. */
    private static final Map<VaiTro, List<ManHinh>> TAC_VU_NHANH = Map.of(
            VaiTro.QUAN_TRI, List.of(ManHinh.THU_PHI, ManHinh.HO_GIA_DINH,
                    ManHinh.NHAN_KHAU, ManHinh.NO_DONG,
                    ManHinh.BAO_CAO_THU),
            VaiTro.THU_QUY, List.of(ManHinh.THU_PHI, ManHinh.PHIEU_THU,
                    ManHinh.CHOT_CONG_NO, ManHinh.BAO_CAO_THU));

    /** Cạnh biểu tượng trên nút tác vụ nhanh (điểm ảnh). */
    private static final double CANH_BIEU_TUONG_TAC_VU = 20;

    /** Hẹp hơn mức này thì thẻ bớt lề để vẫn vừa một hàng. */
    private static final double THE_GON = 1160;

    /** Hẹp hơn mức này thì bốn thẻ xếp hai hàng. */
    private static final double THE_HAI_HANG = 900;

    /** Rê chuột vào cột bao lâu thì hiện số tiền. */
    private static final Duration CHO_HIEN_SO = Duration.millis(200);

    /** Thay chữ số khi chưa đọc được dữ liệu. */
    private static final String CHUA_CO_SO = "–";

    /** Chữ trên đầu cột của tháng đã chốt mà không ai phải nộp gì. */
    static final String KHONG_PHAI_NOP = "Không có\nkhoản\nphải nộp";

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
    private Label thuHoThang;
    @FXML
    private Label tongConNo;
    @FXML
    private Label soHoNoLau;
    @FXML
    private Label congNoThangNay;
    @FXML
    private GridPane luoiThe;
    @FXML
    private VBox theHo;
    @FXML
    private VBox theNhanKhau;
    @FXML
    private VBox theDaThu;
    @FXML
    private VBox theConNo;
    @FXML
    private Label thongBaoLoi;
    @FXML
    private HBox hangNhacChot;
    @FXML
    private Label cauNhacChot;
    @FXML
    private Button nutChot;
    @FXML
    private BieuDoCotCoNhan bieuDoCongNo;
    @FXML
    private HBox khungTacVuNhanh;
    @FXML
    private FlowPane hangTacVuNhanh;

    /** Các tháng đang được nhắc chốt, cũ nhất trước. */
    private List<YearMonth> thangChuaChot = List.of();

    /** Sang ngày mới thì đọc lại số; giữ ở đây để không bị thu hồi sớm. */
    private final ChangeListener<LocalDate> khiSangNgay =
            (o, cu, moi) -> taiLai();

    @FXML
    private void initialize() {
        luoiThe.widthProperty().addListener((o, cu, moi) -> xepThe(
                moi.doubleValue()));
        ganCacThe();
        HomNay.ngay().addListener(new WeakChangeListener<>(khiSangNgay));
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
     * Các màn ở khung Tác vụ nhanh của vai trò, theo thứ tự hiện.
     *
     * @param vaiTro vai trò người đăng nhập
     * @return danh sách màn hình
     */
    static List<ManHinh> tacVuNhanh(VaiTro vaiTro) {
        return TAC_VU_NHANH.get(vaiTro);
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
     * Bốn thẻ một hàng, đủ chỗ cho "999.999.999 đ"; cửa sổ nhỏ nhất thì hai
     * hàng hai thẻ.
     */
    private void xepThe(double rong) {
        boolean haiHang = rong < THE_HAI_HANG;
        List<VBox> cacThe = List.of(theHo, theNhanKhau, theDaThu, theConNo);
        int moiHang = haiHang ? 2 : cacThe.size();
        for (int i = 0; i < cacThe.size(); i++) {
            GridPane.setConstraints(cacThe.get(i), i % moiHang, i / moiHang);
        }
        luoiThe.getColumnConstraints().clear();
        for (int i = 0; i < moiHang; i++) {
            ColumnConstraints cot = new ColumnConstraints();
            cot.setPercentWidth(100.0 / moiHang);
            luoiThe.getColumnConstraints().add(cot);
        }
        luoiThe.getStyleClass().remove(KIEU_GON);
        if (rong < THE_GON) {
            luoiThe.getStyleClass().add(KIEU_GON);
        }
    }

    private void ganCacThe() {
        VaiTro vaiTro = PhienDangNhap.nguoiDung().map(NguoiDung::vaiTro)
                .orElse(null);
        ganThe(theHo, ManHinh.HO_GIA_DINH, null, vaiTro);
        ganThe(theNhanKhau, ManHinh.NHAN_KHAU, null, vaiTro);
        ganThe(theDaThu, ManHinh.BAO_CAO_THU, null, vaiTro);
        // Mở Hộ nợ đọng ở mức từ 1 tháng để Tổng nợ khớp số trên thẻ.
        ManHinh manNo = manCuaTheConNo(vaiTro);
        ganThe(theConNo, manNo, manNo == ManHinh.NO_DONG ? 1 : null, vaiTro);
    }

    /**
     * Màn mở ra khi bấm thẻ "Còn nợ".
     *
     * @param vaiTro vai trò người đăng nhập
     * @return Hộ nợ đọng nếu được mở, không thì Thu phí
     */
    static ManHinh manCuaTheConNo(VaiTro vaiTro) {
        return ManHinh.NO_DONG.duocMo(vaiTro) ? ManHinh.NO_DONG
                : ManHinh.THU_PHI;
    }

    /**
     * Cho thẻ mở được màn liên quan bằng chuột, Enter hoặc phím cách. Vai
     * trò không được mở màn đó thì thẻ chỉ để đọc.
     */
    private static void ganThe(VBox the, ManHinh manHinh, Object moSan,
            VaiTro vaiTro) {
        if (!manHinh.duocMo(vaiTro)) {
            return;
        }
        the.getStyleClass().add("bam-duoc");
        the.setFocusTraversable(true);
        the.setAccessibleRole(AccessibleRole.BUTTON);
        the.setAccessibleText("Mở " + manHinh.getTen());
        Tooltip.install(the, new Tooltip("Mở " + manHinh.getTen()));
        the.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                DieuHuong.yeuCauMo(manHinh, moSan);
            }
        });
        the.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER
                    || e.getCode() == KeyCode.SPACE) {
                e.consume();
                DieuHuong.yeuCauMo(manHinh, moSan);
            }
        });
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
            thuHoThang.setText("Theo ngày thu, chưa gồm thu hộ "
                    + dinhDangSo.format(thongKeService.thuHoThangHienTai())
                    + " đ");
            CongNoConLai conNo = thongKeService.congNoConLai();
            tongConNo.setText(dinhDangSo.format(conNo.tongNo()) + " đ");
            soHoNoLau.setText(dinhDangSo.format(conNo.soHoNoLau())
                    + " hộ nợ từ " + NoDongService.SO_THANG_NO_TOI_THIEU
                    + " tháng");
            hienBieuDoCongNo(thongKeService.congNoSauThangGanNhat());
            return null;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            tongThuThang.setText(CHUA_CO_SO);
            tongConNo.setText(CHUA_CO_SO);
            thuHoThang.setText("");
            soHoNoLau.setText("");
            congNoThangNay.setText("");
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

        congNoThangNay.setText(cauCongNoThang(
                cacThang.get(cacThang.size() - 1)));
    }

    /**
     * Dòng công nợ của tháng này ở khung biểu đồ; tính theo tháng của
     * khoản nên khác số "Đã thu tháng này" tính theo ngày thu.
     *
     * @param thang số liệu của tháng
     * @return vd "Công nợ tháng 12/2026: đã thu 1.000 / 2.000 đ (50%)"
     */
    static String cauCongNoThang(ThongKeCongNoThang thang) {
        String dau = "Công nợ tháng " + ChotCongNoService.DINH_DANG_THANG
                .format(thang.thang()) + ": ";
        if (!thang.daChot()) {
            return dau + "chưa chốt";
        }
        if (thang.tongPhaiNop().signum() == 0) {
            return dau + "không có khoản phải nộp";
        }
        return dau + "đã thu " + SoTien.dinhDangDong(thang.thuDungHan()
                .add(thang.thuTreHan())).replace(" đ", "") + " / "
                + SoTien.dinhDangDong(thang.tongPhaiNop()) + " ("
                + thang.tyLeThu() + "%)";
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
                ketQua.put(nhanMoc(thang), thang.tongPhaiNop().signum() == 0
                        ? KHONG_PHAI_NOP : thang.tyLeThu() + "%");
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
            String nhan, BigDecimal soTien, String tenChuoi) {
        XYChart.Data<String, Number> duLieu = new XYChart.Data<>(
                nhan, soTien.doubleValue() / 1_000_000d);
        duLieu.nodeProperty().addListener((observable, cu, moi) -> {
            if (moi != null) {
                Tooltip chuThich = new Tooltip(chuThichCot(nhan, tenChuoi,
                        soTien));
                chuThich.setShowDelay(CHO_HIEN_SO);
                Tooltip.install(moi, chuThich);
            }
        });
        chuoi.getData().add(duLieu);
    }

    /**
     * Chữ hiện khi rê chuột vào một phần của cột.
     *
     * @param thang nhãn tháng, vd "12/2026"
     * @param tenPhan tên phần trong chú giải
     * @param soTien số tiền đủ, không làm tròn
     * @return vd "Tháng 12/2026, Còn nợ: 67.214.000 đ"
     */
    static String chuThichCot(String thang, String tenPhan,
            BigDecimal soTien) {
        return "Tháng " + thang + ", " + tenPhan + ": "
                + SoTien.dinhDangDong(soTien);
    }

    /** Giả định 15, 84: nhắc tháng này và các tháng bị bỏ quên. */
    private void hienNhacChot() {
        thangChuaChot = chotCongNoService.cacThangChuaChot();
        hangNhacChot.setVisible(!thangChuaChot.isEmpty());
        if (!thangChuaChot.isEmpty()) {
            cauNhacChot.setText(ChotCongNoService.cauNhacChot(thangChuaChot));
            nutChot.setText("Mở chốt tháng " + ChotCongNoService
                    .DINH_DANG_THANG.format(thangChuaChot.get(0)));
        }
    }

    @FXML
    private void moChotCongNo() {
        DieuHuong.yeuCauMo(ManHinh.CHOT_CONG_NO, thangChuaChot.get(0));
    }
}
