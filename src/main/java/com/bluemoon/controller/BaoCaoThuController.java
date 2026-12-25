package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoThuDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DoiChieuQuy;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.BieuDoCotCoNhan;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DaiSo;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.KhungBieuDo;
import com.bluemoon.util.KhungBieuDo.MucChuGiai;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.VungMoc;
import com.bluemoon.util.XuatExcel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;

/** Điều khiển màn hình xuất báo cáo thu Excel (US-018, AC-118). */
public class BaoCaoThuController {

    private static final DateTimeFormatter DINH_DANG_THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final BaoCaoThuService service;
    /** Câu nói vì sao màn mở ở tháng khác; rỗng khi người dùng tự chọn. */
    private String cauMoSan = "";

    @FXML private ComboBox<YearMonth> oThang;
    @FXML private Label thongBao;
    @FXML private Label thongBaoLoi;
    @FXML private DaiSo doiChieuQuy;
    @FXML private KhungBieuDo khungBieuDo;
    @FXML private BieuDoCotCoNhan bieuDo;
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
    @FXML private TableColumn<DongBaoCaoThu, String> cotHinhThuc;
    @FXML private ComboBox<HinhThucThanhToan> chonHinhThuc;
    @FXML private Label nhanSoDong;
    @FXML private Button nutXuat;

    /** Báo cáo của tháng đang chọn; {@code null} khi chưa đọc được. */
    private BaoCaoThu dangXem;

    /** Mọi phiếu thu chung cư của tháng, chưa lọc theo hình thức. */
    private List<DongBaoCaoThu> cacPhieu = List.of();

    private static final double MOT_TRIEU = 1_000_000d;

    /** Trục ngày ghi cách nhau chừng này ngày. */
    private static final int CACH_NGAY = 5;

    /** Bảng hẹp hơn mức này thì cột Ngày thu xếp hai dòng. */
    private static final double BANG_HEP = 800;

    /** Bề rộng cột Ngày thu khi xếp hai dòng: vừa đủ "dd/MM/yyyy". */
    private static final double NGAY_THU_HAI_DONG = 112;

    /** Bề rộng cột Hình thức khi "Chuyển khoản" xếp hai dòng. */
    private static final double HINH_THUC_HAI_DONG = 96;

    /** Dùng DAO JDBC mặc định. */
    public BaoCaoThuController() {
        this(new BaoCaoThuService(new BaoCaoThuDaoJdbc()));
    }

    /** Cho phép thay Service khi kiểm thử. */
    BaoCaoThuController(BaoCaoThuService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        doiChieuQuy.managedProperty().bind(doiChieuQuy.visibleProperty());
        doiChieuQuy.setVisible(false);
        GiaoDienChung.gonKhiHep(doiChieuQuy);
        bieuDo.tuChinhBeRongCot();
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
        cotHinhThuc.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().hinhThuc() == null ? ""
                        : d.getValue().hinhThuc().getNhan()));
        chonHinhThuc.getItems().add(null);
        chonHinhThuc.getItems().addAll(HinhThucThanhToan.values());
        GiaoDienChung.mucTatCa(chonHinhThuc, "Tất cả hình thức",
                HinhThucThanhToan::getNhan);
        chonHinhThuc.valueProperty().addListener(
                (o, cu, moi) -> hienTheoHinhThuc());
        // Bảng hẹp: ngày giờ, hình thức xếp hai dòng, bỏ số thứ tự để
        // nhường chỗ cho tên chủ hộ.
        CotBang.hienDuNoiDung(cotNgayThu);
        CotBang.hienDuNoiDung(cotHinhThuc);
        double rongNgayThu = cotNgayThu.getPrefWidth();
        double rongHinhThuc = cotHinhThuc.getPrefWidth();
        bang.widthProperty().addListener((o, cu, moi) -> {
            boolean hep = moi.doubleValue() < BANG_HEP;
            cotStt.setVisible(!hep);
            cotNgayThu.setPrefWidth(hep ? NGAY_THU_HAI_DONG : rongNgayThu);
            cotHinhThuc.setPrefWidth(hep ? HINH_THUC_HAI_DONG
                    : rongHinhThuc);
        });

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
            YearMonth moSan = service.thangMoSan(hienTai);
            cauMoSan = BienLaiController.cauThangMoSan(hienTai, moSan);
            oThang.setValue(moSan);
            xemThang();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            oThang.getItems().setAll(hienTai);
            oThang.setValue(hienTai);
            CotBang.chuaTaiDuoc(bang, CotBang.CHUA_TAI_MO_LAI);
            khungBieuDo.khongCoSoLieu("Chưa đọc được số liệu.");
            hienLoi(loi.getMessage());
        }
        oThang.valueProperty().addListener((o, cu, moi) -> {
            cauMoSan = "";
            xemThang();
        });
    }

    /** Hiện các phiếu thu của tháng đang chọn. */
    private BaoCaoThu xemThang() {
        try {
            YearMonth thang = oThang.getValue();
            BaoCaoThu baoCao = service.taoBaoCao(thang);
            CotBang.daTai(bang);
            dangXem = baoCao;
            cacPhieu = baoCao.cacPhieu();
            hienTheoHinhThuc();
            hienDoiChieuQuy(baoCao.doiChieuQuy());
            return baoCao;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            dangXem = null;
            nutXuat.setDisable(true);
            cacPhieu = List.of();
            bang.getItems().clear();
            nhanSoDong.setText("");
            CotBang.chuaTaiDuoc(bang, CotBang.CHUA_TAI_MO_LAI);
            doiChieuQuy.setVisible(false);
            khungBieuDo.khongCoSoLieu("Chưa đọc được số liệu.");
            hienLoi(loi.getMessage());
            return null;
        }
    }

    /** Lọc bảng trên màn; đối chiếu quỹ và tệp Excel vẫn tính cả tháng. */
    private void hienTheoHinhThuc() {
        if (CotBang.chuaTai(bang)) {
            return;
        }
        List<DongBaoCaoThu> khop =
                loc(cacPhieu, chonHinhThuc.getValue());
        bang.getItems().setAll(khop);
        nhanSoDong.setText(GiaoDienChung.soDong(khop.size(),
                cacPhieu.size(), "phiếu"));
        veBieuDo(khop);
        capNhatNutXuat(khop.isEmpty());
    }

    /** Không có phiếu để xuất thì tắt nút, chân khung ghi lý do. */
    private void capNhatNutXuat(boolean bangTrong) {
        if (dangXem == null) {
            nutXuat.setDisable(true);
            return;
        }
        HinhThucThanhToan hinhThuc = chonHinhThuc.getValue();
        boolean locHet = hinhThuc != null && bangTrong
                && dangXem.coDuLieu();
        nutXuat.setDisable(locHet || !dangXem.coDuLieu());
        String cau = !dangXem.coDuLieu()
                ? cauKhongCoDuLieu(dangXem.thang()) + " Chưa có gì để xuất."
                : locHet ? "Không có phiếu " + hinhThuc.getNhan()
                        .toLowerCase(Locale.forLanguageTag("vi-VN"))
                        + " để xuất. Chọn “Tất cả hình thức” để xuất cả "
                        + "tháng."
                : moTaKetQua(dangXem);
        hienThongBao((cauMoSan + " " + cau).strip());
    }

    /** Vẽ đúng các phiếu đang có trong bảng, nên lọc bảng là lọc cả hai. */
    private void veBieuDo(List<DongBaoCaoThu> khop) {
        YearMonth thang = oThang.getValue();
        Map<Integer, ThuTrongNgay> theoNgay = theoNgay(khop);
        if (theoNgay.values().stream().allMatch(
                t -> t.tong().signum() == 0)) {
            khungBieuDo.khongCoSoLieu(cacPhieu.isEmpty()
                    ? "Tháng này chưa có phiếu thu."
                    : "Không có phiếu nào theo hình thức này.");
            return;
        }
        HinhThucThanhToan loc = chonHinhThuc.getValue();
        XYChart.Series<String, Number> tienMat = new XYChart.Series<>();
        XYChart.Series<String, Number> chuyenKhoan = new XYChart.Series<>();
        Map<String, VungMoc> vung = new LinkedHashMap<>();
        for (int ngay = 1; ngay <= thang.lengthOfMonth(); ngay++) {
            ThuTrongNgay thu = theoNgay.getOrDefault(ngay, new ThuTrongNgay(
                    0, BigDecimal.ZERO, BigDecimal.ZERO));
            String moc = String.valueOf(ngay);
            tienMat.getData().add(new XYChart.Data<>(moc,
                    thu.tienMat().doubleValue() / MOT_TRIEU));
            chuyenKhoan.getData().add(new XYChart.Data<>(moc,
                    thu.chuyenKhoan().doubleValue() / MOT_TRIEU));
            vung.put(moc, new VungMoc(cauReChuot(thang.atDay(ngay), thu),
                    null, thang.atDay(ngay).equals(HomNay.ngay().get())
                            ? VungMoc.NOI_BAT : ""));
        }
        bieuDo.getXAxis().setLabel("Ngày trong tháng "
                + DINH_DANG_THANG.format(thang));
        bieuDo.setData(FXCollections.observableArrayList(
                tienMat, chuyenKhoan));
        bieuDo.datVung(vung);
        bieuDo.chiGhiMoc(vung.keySet().stream().filter(ngay ->
                "1".equals(ngay) || Integer.parseInt(ngay) % CACH_NGAY == 0)
                .toList());
        List<MucChuGiai> muc = new ArrayList<>();
        if (loc != HinhThucThanhToan.CHUYEN_KHOAN) {
            muc.add(new MucChuGiai("Tiền mặt", "phan-da-thu"));
        }
        if (loc != HinhThucThanhToan.TIEN_MAT) {
            muc.add(new MucChuGiai("Chuyển khoản", "phan-nhat"));
        }
        khungBieuDo.datChuGiai(muc.toArray(MucChuGiai[]::new));
        khungBieuDo.coSoLieu();
    }

    /**
     * Cộng tiền chung cư của các phiếu theo ngày thu.
     *
     * @param cacPhieu các phiếu đang có trong bảng
     * @return số thu theo ngày trong tháng; ngày không thu thì không có
     */
    static Map<Integer, ThuTrongNgay> theoNgay(
            List<DongBaoCaoThu> cacPhieu) {
        Map<Integer, ThuTrongNgay> ketQua = new TreeMap<>();
        for (DongBaoCaoThu p : cacPhieu) {
            boolean ck = p.hinhThuc() == HinhThucThanhToan.CHUYEN_KHOAN;
            ketQua.merge(p.thoiDiem().getDayOfMonth(), new ThuTrongNgay(1,
                    ck ? BigDecimal.ZERO : p.tongTien(),
                    ck ? p.tongTien() : BigDecimal.ZERO),
                    (a, b) -> new ThuTrongNgay(a.soPhieu() + b.soPhieu(),
                            a.tienMat().add(b.tienMat()),
                            a.chuyenKhoan().add(b.chuyenKhoan())));
        }
        return ketQua;
    }

    /**
     * Chữ hiện khi rê chuột vào một ngày.
     *
     * @param ngay ngày thu
     * @param thu số thu trong ngày
     * @return đủ số phiếu, từng hình thức và tổng
     */
    static String cauReChuot(LocalDate ngay, ThuTrongNgay thu) {
        String dau = "Ngày " + Ngay.dinhDang(ngay);
        return thu.soPhieu() == 0 ? dau + "\nKhông thu"
                : dau + ": " + thu.soPhieu() + " phiếu\nTiền mặt: "
                + soTien(thu.tienMat()) + "\nChuyển khoản: "
                + soTien(thu.chuyenKhoan()) + "\nTổng: "
                + soTien(thu.tong());
    }

    /**
     * Các phiếu có một hình thức thanh toán.
     *
     * @param cacPhieu các phiếu của tháng
     * @param hinhThuc hình thức cần xem, {@code null} là tất cả
     * @return các phiếu khớp, giữ thứ tự và số thứ tự
     */
    static List<DongBaoCaoThu> loc(List<DongBaoCaoThu> cacPhieu,
            HinhThucThanhToan hinhThuc) {
        return cacPhieu.stream().filter(p -> hinhThuc == null
                || p.hinhThuc() == hinhThuc).toList();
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
        quyTienMat.setText(soTien(quy.tienMat()));
        quyChuyenKhoan.setText(soTien(quy.chuyenKhoan()));
        quyTong.setText(soTien(quy.tongDaNhan()));
        quyThuHo.setText(soTien(quy.thuHo()));
        doiChieuQuy.setVisible(true);
    }

    private void hienLoi(String cau) {
        thongBao.setText("");
        thongBaoLoi.setText(cau);
        thongBaoLoi.setVisible(true);
    }

    private void hienThongBao(String cau) {
        thongBaoLoi.setVisible(false);
        thongBao.setText(cau);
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
        LuuExcel.luu(bang, "bao-cao-thu-" + baoCao.thang(),
                "Đã xuất báo cáo thu",
                tep -> XuatExcel.xuatBaoCaoThu(tep, baoCao));
    }

    private static String soTien(BigDecimal tien) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", tien);
    }
}