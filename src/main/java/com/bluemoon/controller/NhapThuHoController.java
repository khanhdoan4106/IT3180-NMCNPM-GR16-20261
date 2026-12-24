package com.bluemoon.controller;

import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.ThuHoDaoJdbc;
import com.bluemoon.model.DongTepThuHo;
import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.ThuHoService;
import com.bluemoon.service.ThuHoService.KetQuaXemTruoc;
import com.bluemoon.util.CotBang;
import com.bluemoon.util.NhanTrangThai;
import com.bluemoon.util.SoTien;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

/**
 * Điều khiển màn hình Nhập thu hộ từ tệp CSV ({@code nhap-thu-ho.fxml},
 * US-025 phần 1: AC-110 – AC-113, AC-116).
 */
public class NhapThuHoController {

    private static final String MO_TA_MAC_DINH =
            "Phần mềm kiểm tra mọi dòng trước khi nhập. Có một dòng sai thì "
            + "chưa nhập dòng nào.";

    private final ThuHoService service;

    @FXML private Button nutNhap;
    @FXML private Button nutChonTep;
    @FXML private Button nutKiemTraLai;
    @FXML private Button nutXoaXemTruoc;
    @FXML private Label lblTenTep;
    @FXML private Label lblTomTat;
    @FXML private Label thongBaoLoi;
    @FXML private Label thongBaoCanhBao;
    @FXML private Label thongBaoThanhCong;

    @FXML private TableView<DongTepThuHo> bangXemTruoc;
    @FXML private TableColumn<DongTepThuHo, String> cotDong;
    @FXML private TableColumn<DongTepThuHo, String> cotCanHo;
    @FXML private TableColumn<DongTepThuHo, String> cotDichVuKy;
    @FXML private TableColumn<DongTepThuHo, String> cotSoTien;
    @FXML private TableColumn<DongTepThuHo, String> cotKetQua;
    @FXML private TableColumn<DongTepThuHo, String> cotChiTietLoi;

    private Path tepDaChon;
    private KetQuaXemTruoc xemTruocHienTai;

    /** Khởi tạo controller với các DAO mặc định. */
    public NhapThuHoController() {
        this(new ThuHoService(new HoGiaDinhDaoJdbc(), new DotThuDaoJdbc(),
                new ThuHoDaoJdbc()));
    }

    /**
     * Dùng Service chỉ định (test).
     *
     * @param service nghiệp vụ nhập thu hộ
     */
    public NhapThuHoController(ThuHoService service) {
        this.service = service;
    }

    @FXML
    private void initialize() {
        thongBaoLoi.managedProperty().bind(thongBaoLoi.visibleProperty());
        thongBaoCanhBao.managedProperty()
                .bind(thongBaoCanhBao.visibleProperty());
        thongBaoThanhCong.managedProperty()
                .bind(thongBaoThanhCong.visibleProperty());
        cauHinhBang();
    }

    @FXML
    private void chonTep() {
        FileChooser hopChon = new FileChooser();
        hopChon.setTitle("Chọn tệp CSV thu hộ");
        hopChon.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Tệp CSV (*.csv)", "*.csv"));
        Window cuaSo = nutChonTep.getScene() == null
                ? null : nutChonTep.getScene().getWindow();
        File tep = hopChon.showOpenDialog(cuaSo);
        if (tep == null) {
            return;
        }
        tepDaChon = tep.toPath();
        taiVaKiemTra(tepDaChon);
    }

    @FXML
    private void kiemTraLai() {
        if (tepDaChon != null) {
            taiVaKiemTra(tepDaChon);
        }
    }

    @FXML
    private void xoaXemTruoc() {
        tepDaChon = null;
        xemTruocHienTai = null;
        bangXemTruoc.getItems().clear();
        lblTenTep.setText("Chưa chọn tệp nào.");
        lblTomTat.setText(MO_TA_MAC_DINH);
        nutNhap.setDisable(true);
        nutKiemTraLai.setDisable(true);
        nutXoaXemTruoc.setDisable(true);
        anThongBao();
    }

    @FXML
    private void nhapThuHo() {
        anThongBao();
        if (xemTruocHienTai == null) {
            hienLoi("Vui lòng chọn tệp CSV hợp lệ trước khi nhập.");
            return;
        }
        try {
            KetQuaNhapThuHo kq = service.nhap(xemTruocHienTai);
            xemTruocHienTai = null;
            nutNhap.setDisable(true);
            lblTomTat.setText("Các dòng dưới đây đã được nhập vào công nợ.");
            hienThanhCong("Đã nhập " + kq.soKhoan() + " khoản thu hộ, tổng "
                    + SoTien.dinhDangDong(kq.tongTien()) + ".");
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl loi) {
            hienLoi(loi.getMessage());
        }
    }

    private void taiVaKiemTra(Path tep) {
        anThongBao();
        lblTenTep.setText(tep.getFileName() == null
                ? tep.toString() : tep.getFileName().toString());
        nutKiemTraLai.setDisable(false);
        nutXoaXemTruoc.setDisable(false);
        try {
            KetQuaXemTruoc kq = service.xemTruoc(tep);
            xemTruocHienTai = kq;
            bangXemTruoc.getItems().setAll(kq.cacDong());
            lblTomTat.setText(tomTatXemTruoc(kq));
            if (kq.nhapDuoc()) {
                nutNhap.setDisable(false);
            } else {
                nutNhap.setDisable(true);
                hienCanhBao(cauCanhBaoDongSai(kq.cacDong()));
            }
        } catch (LoiNghiepVu | LoiKhongCoQuyen | LoiCsdl loi) {
            xemTruocHienTai = null;
            bangXemTruoc.getItems().clear();
            lblTomTat.setText(MO_TA_MAC_DINH);
            nutNhap.setDisable(true);
            hienLoi(loi.getMessage());
        }
    }

    private void cauHinhBang() {
        cotDong.setCellValueFactory(
                d -> new SimpleStringProperty(
                        String.valueOf(d.getValue().soDong())));
        cotCanHo.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().maCanHo()));
        cotDichVuKy.setCellValueFactory(d -> new SimpleStringProperty(
                dichVuVaKy(d.getValue().loaiDichVu(), d.getValue().ky())));
        cotSoTien.setCellValueFactory(
                d -> new SimpleStringProperty(
                        dinhDangSoTienHienThi(d.getValue())));
        cotKetQua.setCellValueFactory(
                d -> new SimpleStringProperty(
                        d.getValue().hopLe() ? "Hợp lệ" : "Lỗi"));
        NhanTrangThai.gan(cotKetQua);
        cotChiTietLoi.setCellValueFactory(
                d -> new SimpleStringProperty(
                        String.join("; ", d.getValue().loi())));
        // Hẹp thì xuống dòng: dịch vụ ở trên, kỳ ở dưới.
        CotBang.hienDuNoiDung(cotDichVuKy);
    }

    /**
     * Dịch vụ và kỳ ghi chung một cột để cột Chi tiết lỗi đủ rộng ở cửa sổ
     * nhỏ nhất.
     *
     * @param dichVu dịch vụ ghi trong tệp, có thể trống
     * @param ky kỳ ghi trong tệp, có thể trống
     * @return vd "DIEN 12/2026"
     */
    static String dichVuVaKy(String dichVu, String ky) {
        return Stream.of(dichVu, ky).filter(s -> s != null && !s.isBlank())
                .map(String::strip).collect(Collectors.joining(" "));
    }

    /**
     * Hiển thị số tiền có dấu chấm phân cách nếu dòng hợp lệ, ngược lại giữ
     * nguyên chữ trong tệp để người dùng thấy chỗ sai.
     *
     * @param dong dòng xem trước
     * @return chuỗi hiển thị ở cột Số tiền
     */
    static String dinhDangSoTienHienThi(DongTepThuHo dong) {
        if (dong.hopLe() && dong.soTien() != null && !dong.soTien().isBlank()) {
            try {
                return SoTien.dinhDangDong(new BigDecimal(dong.soTien()));
            } catch (NumberFormatException ignored) {
                return dong.soTien();
            }
        }
        return dong.soTien() == null ? "" : dong.soTien();
    }

    /**
     * Dòng tóm tắt trên bảng xem trước.
     *
     * @param kq kết quả xem trước
     * @return câu tóm tắt tiếng Việt
     */
    static String tomTatXemTruoc(KetQuaXemTruoc kq) {
        if (kq.nhapDuoc()) {
            return "Tổng " + kq.cacDong().size() + " dòng hợp lệ, tổng tiền "
                    + SoTien.dinhDangDong(kq.tongTienHopLe())
                    + ". Bấm “Nhập vào công nợ” để lưu.";
        }
        return "Hợp lệ: " + kq.soDongHopLe() + " dòng · Lỗi: "
                + kq.soDongLoi()
                + " dòng. Sửa tệp CSV rồi bấm “Kiểm tra lại”.";
    }

    /**
     * Câu cảnh báo liệt kê tất cả số dòng sai trong tệp (AC-111).
     *
     * @param cacDong các dòng sau kiểm tra
     * @return câu cảnh báo
     */
    static String cauCanhBaoDongSai(List<DongTepThuHo> cacDong) {
        List<DongTepThuHo> loi = cacDong.stream()
                .filter(d -> !d.hopLe())
                .toList();
        String dsDong = loi.stream()
                .map(d -> String.valueOf(d.soDong()))
                .collect(Collectors.joining(", "));
        return "Tệp có " + loi.size() + " dòng sai (dòng " + dsDong
                + "). Không nhập dòng nào; vui lòng sửa tệp rồi kiểm tra lại.";
    }

    private void hienLoi(String noiDung) {
        thongBaoLoi.setText(noiDung);
        thongBaoLoi.setVisible(true);
    }

    private void hienCanhBao(String noiDung) {
        thongBaoCanhBao.setText(noiDung);
        thongBaoCanhBao.setVisible(true);
    }

    private void hienThanhCong(String noiDung) {
        thongBaoThanhCong.setText(noiDung);
        thongBaoThanhCong.setVisible(true);
    }

    private void anThongBao() {
        thongBaoLoi.setVisible(false);
        thongBaoCanhBao.setVisible(false);
        thongBaoThanhCong.setVisible(false);
    }
}
