package com.bluemoon.controller;

import com.bluemoon.dao.BaoCaoThuDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.service.BaoCaoThuService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.util.BieuDoCotNhom;
import com.bluemoon.util.BieuDoDuong;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.DaiSo;
import com.bluemoon.util.GiaoDienChung;
import com.bluemoon.util.HaiBieuDo;
import com.bluemoon.util.HomNay;
import com.bluemoon.util.KhungBieuDo;
import com.bluemoon.util.KhungBieuDo.MucChuGiai;
import com.bluemoon.util.KhungNut;
import com.bluemoon.util.MocBieuDo;
import com.bluemoon.util.Ngay;
import com.bluemoon.util.NhanHinh;
import com.bluemoon.util.OSo;
import com.bluemoon.util.ThuTheoThang;
import com.bluemoon.util.ThuTheoThang.Khoang;
import com.bluemoon.util.VungMoc;
import com.bluemoon.util.XuatExcel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Điều khiển màn hình xuất báo cáo thu Excel (US-018, AC-118). */
public class BaoCaoThuController {

    private static final DateTimeFormatter DINH_DANG_THANG =
            DateTimeFormatter.ofPattern("MM/yyyy");
    private static final DateTimeFormatter NGAY_GIO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final BaoCaoThuService service;
    @FXML private ComboBox<YearMonth> oThang;
    @FXML private Label thongBao;
    @FXML private Label thongBaoLoi;
    @FXML private DaiSo doiChieuQuy;
    @FXML private HBox dauTrang;
    @FXML private HBox hangLoc;
    @FXML private VBox khung;
    @FXML private OSo quyTong;
    @FXML private OSo quyTienMat;
    @FXML private OSo quyChuyenKhoan;
    @FXML private HaiBieuDo haiBieuDo;
    @FXML private KhungBieuDo khungTuan;
    @FXML private BieuDoCotNhom bieuDoTuan;
    @FXML private BieuDoDuong bieuDoCongDon;
    @FXML private TableView<DongBaoCaoThu> bang;
    @FXML private TableColumn<DongBaoCaoThu, String> cotBienLai;
    @FXML private TableColumn<DongBaoCaoThu, String> cotNgayThu;
    @FXML private TableColumn<DongBaoCaoThu, String> cotCanHo;
    @FXML private TableColumn<DongBaoCaoThu, String> cotChuHo;
    @FXML private TableColumn<DongBaoCaoThu, String> cotTong;
    @FXML private TableColumn<DongBaoCaoThu, String> cotHinhThuc;
    @FXML private ComboBox<HinhThucThanhToan> chonHinhThuc;
    @FXML private Label nhanSoDong;
    @FXML private KhungNut khungXuat;
    @FXML private Button nutXuat;

    /** Báo cáo của tháng đang chọn; {@code null} khi chưa đọc được. */
    private BaoCaoThu dangXem;

    /** Mọi phiếu của tháng, cả thu hộ, chưa lọc theo hình thức. */
    private List<DongBaoCaoThu> cacPhieu = List.of();

    /** Khoảng ngày đang lọc bảng; {@code null} khi xem cả tháng. */
    private Khoang khoangChon;

    /** Bảng rộng từ mức này thì ngày thu là cột riêng, mỗi phiếu một dòng. */
    private static final double DU_COT_NGAY = 940;

    private static final String CHUA_TOI = "Chưa tới";
    private static final double MOT_TRIEU = 1_000_000d;

    /** Trục ngày ghi cách nhau chừng này ngày. */
    private static final int CACH_NGAY = 5;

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
        thongBao.managedProperty().bind(thongBao.visibleProperty());
        cotBienLai.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().soBienLai()));
        CotBang.haiDong(cotBienLai, d -> cotNgayThu.isVisible() ? null
                : NGAY_GIO.format(d.thoiDiem()));
        // Đổi số cột thì dòng phụ hiện hoặc ẩn theo ở mọi dòng.
        cotNgayThu.visibleProperty().addListener(o -> bang.refresh());
        cotNgayThu.setCellValueFactory(d -> new SimpleStringProperty(
                NGAY_GIO.format(d.getValue().thoiDiem())));
        bang.widthProperty().addListener((o, cu, moi) -> {
            cotNgayThu.setVisible(moi.doubleValue() >= DU_COT_NGAY);
            datHangLoc(moi.doubleValue() >= DU_COT_NGAY);
            hienSoDong();
        });
        cotCanHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().maCanHo()));
        cotChuHo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().tenChuHo()));
        cotTong.setCellValueFactory(d -> new SimpleStringProperty(
                soTien(d.getValue().tongTien())));
        cotHinhThuc.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().hinhThuc() == null ? ""
                        : d.getValue().hinhThuc().getNhan()));
        NhanHinh.gan(cotHinhThuc);
        chonHinhThuc.getItems().add(null);
        chonHinhThuc.getItems().addAll(HinhThucThanhToan.values());
        GiaoDienChung.mucTatCa(chonHinhThuc, "Tất cả hình thức",
                HinhThucThanhToan::getNhan);
        chonHinhThuc.valueProperty().addListener(
                (o, cu, moi) -> {
                    khoangChon = null;
                    hienTheoHinhThuc();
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
            String cau = BienLaiController.cauThangMoSan(hienTai, moSan);
            oThang.setTooltip(cau.isEmpty() ? null : new Tooltip(cau));
            oThang.setValue(moSan);
            xemThang();
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            oThang.getItems().setAll(hienTai);
            oThang.setValue(hienTai);
            CotBang.chuaTaiDuoc(bang, CotBang.CHUA_TAI_MO_LAI);
            haiBieuDo.coSoLieu(false);
            hienLoi(loi.getMessage());
        }
        oThang.valueProperty().addListener((o, cu, moi) -> {
            oThang.setTooltip(null);
            hienThongBao("");
            khoangChon = null;
            xemThang();
        });
    }

    /** Đủ rộng thì bộ lọc cạnh tên trang, hẹp thì một hàng ở đầu khung. */
    private void datHangLoc(boolean canhTen) {
        Pane cho = canhTen ? dauTrang : khung;
        if (hangLoc.getParent() == cho) {
            return;
        }
        // Chờ xếp chỗ xong mới dời, vì đang ở giữa lượt xếp của bảng.
        Platform.runLater(() -> {
            ((Pane) hangLoc.getParent()).getChildren().remove(hangLoc);
            hangLoc.getStyleClass().setAll(canhTen
                    ? List.of("loc-dau-trang")
                    : List.of("phan", "dau", "nhat", "loc-dau-trang"));
            cho.getChildren().add(canhTen ? cho.getChildren().size() : 0,
                    hangLoc);
        });
    }

    /** Hiện các phiếu thu của tháng đang chọn. */
    private BaoCaoThu xemThang() {
        try {
            YearMonth thang = oThang.getValue();
            BaoCaoThu baoCao = service.taoBaoCao(thang);
            CotBang.daTai(bang);
            dangXem = baoCao;
            cacPhieu = ThuTheoThang.moiPhieu(baoCao);
            thongBaoLoi.setVisible(false);
            hienTheoHinhThuc();
            return baoCao;
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            dangXem = null;
            nutXuat.setDisable(true);
            cacPhieu = List.of();
            bang.getItems().clear();
            nhanSoDong.setText("");
            CotBang.chuaTaiDuoc(bang, CotBang.CHUA_TAI_MO_LAI);
            doiChieuQuy.setVisible(false);
            haiBieuDo.coSoLieu(false);
            hienLoi(loi.getMessage());
            return null;
        }
    }

    /** Ô số, hai biểu đồ và bảng cùng tính trên các phiếu khớp. */
    private void hienTheoHinhThuc() {
        if (CotBang.chuaTai(bang)) {
            return;
        }
        List<DongBaoCaoThu> khop =
                loc(cacPhieu, chonHinhThuc.getValue());
        hienDoiChieuQuy(khop);
        veBieuDo(khop);
        List<DongBaoCaoThu> trongBang = khoangChon == null ? khop
                : khop.stream().filter(khoangChon::chua).toList();
        bang.getItems().setAll(trongBang);
        hienSoDong();
        capNhatNutXuat(khop.isEmpty());
    }

    /**
     * Số phiếu trong bảng; ô Tổng đã ghi số phiếu nên chỉ nói khi đang lọc.
     * Màn hẹp không đủ chỗ cạnh tên trang thì ghi ở đầu khung.
     */
    private void hienSoDong() {
        String cau = khoangChon == null ? "" : "Ngày " + khoangChon.ten()
                + ": " + bang.getItems().size() + " phiếu";
        boolean rong = cotNgayThu.isVisible();
        nhanSoDong.setText(rong ? cau : "");
        if (khoangChon != null) {
            hienThongBao(rong ? "" : cau);
        } else if (thongBao.getText().startsWith("Ngày ")) {
            hienThongBao("");
        }
    }

    /** Không có phiếu để xuất thì tắt nút, rê vào nút thấy lý do. */
    private void capNhatNutXuat(boolean khongKhop) {
        HinhThucThanhToan hinhThuc = chonHinhThuc.getValue();
        boolean trong = !dangXem.coDuLieu();
        nutXuat.setDisable(trong || khongKhop);
        khungXuat.setNhac(trong ? cauKhongCoDuLieu(dangXem.thang())
                : hinhThuc == null ? "" : "Không có phiếu "
                + hinhThuc.getNhan().toLowerCase(Locale.forLanguageTag(
                        "vi-VN")) + ". Chọn “Tất cả hình thức” để xuất cả "
                + "tháng.");
    }

    /** Vẽ đúng các phiếu đang cộng ở ô số, không theo khoảng đang chọn. */
    private void veBieuDo(List<DongBaoCaoThu> khop) {
        boolean co = ThuTheoThang.cong(khop).tong().signum() > 0;
        haiBieuDo.coSoLieu(co);
        if (!co) {
            return;
        }
        YearMonth thang = oThang.getValue();
        LocalDate homNay = HomNay.ngay().get();
        HinhThucThanhToan loc = chonHinhThuc.getValue();
        String tenThang = DINH_DANG_THANG.format(thang);
        bieuDoTuan.setTenTruc("Khoảng ngày trong tháng " + tenThang);
        bieuDoTuan.datMoc(ThuTheoThang.cacKhoang(thang).stream()
                .map(k -> mocTuan(k, khop, homNay)).toList());
        List<MucChuGiai> muc = new ArrayList<>();
        if (loc != HinhThucThanhToan.CHUYEN_KHOAN) {
            muc.add(new MucChuGiai("Tiền mặt", "mau-chinh"));
        }
        if (loc != HinhThucThanhToan.TIEN_MAT) {
            muc.add(new MucChuGiai("Chuyển khoản", "mau-ngoc"));
        }
        khungTuan.datChuGiai(muc.toArray(MucChuGiai[]::new));
        bieuDoCongDon.setTenTruc("Ngày trong tháng " + tenThang);
        List<MocBieuDo> cacNgay = cacMocNgay(thang, homNay, khop);
        bieuDoCongDon.datMoc(cacNgay, ngayKhongThu(cacNgay, khop));
    }

    private MocBieuDo mocTuan(Khoang khoang, List<DongBaoCaoThu> khop,
            LocalDate homNay) {
        ThuTrongNgay thu = ThuTheoThang.cong(
                khop.stream().filter(khoang::chua).toList());
        boolean chuaToi = thu.soPhieu() == 0
                && khoang.tu().isAfter(homNay);
        boolean dangChon = khoang.equals(khoangChon);
        String ten = khoang.ten();
        String cau = cauReChuot("Ngày " + ten + "/"
                + DINH_DANG_THANG.format(khoang.tu()), thu, chuaToi)
                + (thu.soPhieu() == 0 ? "" : dangChon
                        ? "\nBấm lại để xem cả tháng"
                        : "\nBấm để chỉ xem các phiếu này");
        return new MocBieuDo(ten, ten, List.of(trieu(thu.tienMat()),
                trieu(thu.chuyenKhoan())), chuaToi ? CHUA_TOI
                        : thu.tong().signum() == 0 ? "Không thu" : "",
                new VungMoc(cau, thu.soPhieu() == 0 ? null
                        : () -> chonKhoang(khoang),
                        dangChon ? VungMoc.NOI_BAT : ""));
    }

    /** Bấm một nhóm cột thì lọc bảng theo khoảng đó, bấm lại thì bỏ. */
    private void chonKhoang(Khoang khoang) {
        khoangChon = khoang.equals(khoangChon) ? null : khoang;
        hienTheoHinhThuc();
        bieuDoTuan.vung(khoang.ten()).requestFocus();
    }

    /**
     * Mỗi ngày một mốc; ngày chưa tới không có số nên đường dừng ở hôm nay.
     *
     * @param thang tháng đang xem
     * @param homNay ngày hiện tại
     * @param khop các phiếu cần cộng
     * @return các mốc từ ngày 1 tới cuối tháng
     */
    static List<MocBieuDo> cacMocNgay(YearMonth thang, LocalDate homNay,
            List<DongBaoCaoThu> khop) {
        List<BigDecimal> congDon =
                ThuTheoThang.congDon(thang, homNay, khop);
        List<MocBieuDo> ketQua = new ArrayList<>();
        for (int ngay = 1; ngay <= thang.lengthOfMonth(); ngay++) {
            boolean co = ngay <= congDon.size();
            String dau = "Tới ngày " + Ngay.dinhDang(thang.atDay(ngay));
            ketQua.add(new MocBieuDo(String.valueOf(ngay),
                    ngay == 1 || ngay % CACH_NGAY == 0
                            ? String.valueOf(ngay) : null,
                    co ? List.of(trieu(congDon.get(ngay - 1))) : List.of(),
                    "", new VungMoc(co ? dau + ": "
                            + soTien(congDon.get(ngay - 1))
                            : dau + "\n" + CHUA_TOI, null, "")));
        }
        return ketQua;
    }

    /** Ngày không có phiếu thì không đặt điểm trên đường cộng dồn. */
    private static Set<String> ngayKhongThu(List<MocBieuDo> cacNgay,
            List<DongBaoCaoThu> khop) {
        Set<String> ketQua = new HashSet<>();
        cacNgay.forEach(m -> ketQua.add(m.ten()));
        khop.forEach(p -> ketQua.remove(
                String.valueOf(p.thoiDiem().getDayOfMonth())));
        return ketQua;
    }

    private static double trieu(BigDecimal tien) {
        return tien.doubleValue() / MOT_TRIEU;
    }

    /**
     * Chữ hiện khi rê chuột vào một khoảng ngày.
     *
     * @param dau tên khoảng
     * @param thu số thu trong khoảng
     * @param chuaToi khoảng chưa tới
     * @return đủ số phiếu, từng hình thức và tổng
     */
    static String cauReChuot(String dau, ThuTrongNgay thu,
            boolean chuaToi) {
        return chuaToi ? dau + "\n" + CHUA_TOI
                : thu.soPhieu() == 0 ? dau + "\nKhông thu"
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

    /** Tiền đã nhận theo hình thức, gồm cả thu hộ. */
    private void hienDoiChieuQuy(List<DongBaoCaoThu> khop) {
        ThuTrongNgay thu = ThuTheoThang.cong(khop);
        quyTong.setSo(soTien(thu.tong()));
        quyTong.setPhu(moTaTong(khop));
        quyTong.setGiaiThich(giaiThichTong(khop,
                dangXem.thuHo().cacPhieu()));
        int tienMat = ThuTheoThang.phanTramTienMat(thu);
        datTyTrong(quyTienMat, thu.tienMat(), tienMat);
        datTyTrong(quyChuyenKhoan, thu.chuyenKhoan(),
                tienMat < 0 ? -1 : 100 - tienMat);
        doiChieuQuy.setVisible(true);
    }

    private static void datTyTrong(OSo o, BigDecimal tien, int phanTram) {
        o.setSo(soTien(tien));
        o.setPhu(phanTram < 0 ? "" : phanTram + "% tổng đã nhận");
        o.datTyTrong(phanTram);
    }

    /**
     * Dòng phụ của ô Tổng đã nhận.
     *
     * @param khop các phiếu đang cộng
     * @return vd "14 phiếu, 9 hộ"
     */
    static String moTaTong(List<DongBaoCaoThu> khop) {
        return khop.isEmpty() ? "" : khop.size() + " phiếu, " + khop.stream()
                .map(DongBaoCaoThu::maCanHo).distinct().count() + " hộ";
    }

    /**
     * Phần tiền điện, nước, internet của các phiếu đang cộng, ghi trong nút
     * (?) cạnh tên ô.
     *
     * @param khop các phiếu đang cộng
     * @param cacThuHo phần thu hộ của các phiếu trong tháng
     * @return rỗng khi không có khoản này
     */
    static String giaiThichTong(List<DongBaoCaoThu> khop,
            List<DongBaoCaoThu> cacThuHo) {
        Set<String> soBienLai = khop.stream().map(DongBaoCaoThu::soBienLai)
                .collect(Collectors.toSet());
        BigDecimal thuHo = cacThuHo.stream()
                .filter(p -> soBienLai.contains(p.soBienLai()))
                .map(DongBaoCaoThu::tongTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return thuHo.signum() == 0 ? ""
                : "Trong đó tiền điện, nước, internet: " + soTien(thuHo);
    }

    private void hienLoi(String cau) {
        hienThongBao("");
        thongBaoLoi.setText(cau);
        thongBaoLoi.setVisible(true);
    }

    private void hienThongBao(String cau) {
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

    private void chonNoiLuu(BaoCaoThu baoCao) {
        LuuExcel.luu(bang, "bao-cao-thu-" + baoCao.thang(),
                "Đã xuất báo cáo thu",
                tep -> XuatExcel.xuatBaoCaoThu(tep, baoCao));
    }

    private static String soTien(BigDecimal tien) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,.0f đ", tien);
    }
}