package com.bluemoon.controller;

import com.bluemoon.dao.CuDanDaoJdbc;
import com.bluemoon.dao.DotThuDaoJdbc;
import com.bluemoon.dao.HoGiaDinhDaoJdbc;
import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.PhaiNopDaoJdbc;
import com.bluemoon.dao.ThongKeDaoJdbc;
import com.bluemoon.model.SoLieuCuDan;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.CuDanService;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.ManHinh;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Trang chính ({@code trang-chinh.fxml}): số hộ và số nhân khẩu đang ở,
 * nút "Tải lại". Mẫu cho mọi controller: chỉ gọi Service, bắt
 * {@link LoiCsdl} và hiện câu báo của nó ở nhãn lỗi.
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
    private Label thongBaoLoi;
    @FXML
    private HBox hangNhacChot;
    @FXML
    private Label cauNhacChot;

    @FXML
    private void initialize() {
        // Nhãn lỗi chỉ chiếm chỗ khi đang hiện (ui.md).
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
            thongBaoLoi.setVisible(false);
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            soHo.setText(CHUA_CO_SO);
            soNhanKhau.setText(CHUA_CO_SO);
            tongThuThang.setText(CHUA_CO_SO);
            thongBaoLoi.setText(loi.getMessage());
            thongBaoLoi.setVisible(true);
        }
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
