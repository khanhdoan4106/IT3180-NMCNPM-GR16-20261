package com.bluemoon.controller;

import com.bluemoon.dao.KhoanPhiDaoJdbc;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.ThongKeKhoanThuDaoJdbc;
import com.bluemoon.model.KetQuaThongKeKhoanThu;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.service.LoiKhongCoQuyen;
import com.bluemoon.service.ThongKeKhoanThuService;
import com.bluemoon.util.HopThoai;
import com.bluemoon.util.LoiDuoiO;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.util.StringConverter;

/** Điều khiển màn hình thống kê theo khoản thu (US-019). */
public class ThongKeKhoanThuController {

    private final ThongKeKhoanThuService service =
            new ThongKeKhoanThuService(new KhoanPhiDaoJdbc(),
                    new ThongKeKhoanThuDaoJdbc());

    @FXML private ComboBox<KhoanPhi> chonKhoan;
    @FXML private ComboBox<YearMonth> chonThang;
    @FXML private Label nhanDot;
    @FXML private Label nhanTong;
    @FXML private Label thongBao;

    @FXML
    private void initialize() {
        chonKhoan.setConverter(new StringConverter<>() {
            @Override
            public String toString(KhoanPhi khoan) {
                return khoan == null ? "" : khoan.ten();
            }

            @Override
            public KhoanPhi fromString(String giaTri) {
                return null;
            }
        });
        chonThang.setConverter(new StringConverter<>() {
            @Override
            public String toString(YearMonth thang) {
                return thang == null ? "" : thang.format(
                        DateTimeFormatter.ofPattern("MM/yyyy"));
            }

            @Override
            public YearMonth fromString(String giaTri) {
                return null;
            }
        });
        xoaKetQuaKhiDoi(chonThang.valueProperty(), nhanDot.textProperty(),
                nhanTong.textProperty());
        taiDanhSachKhoan();
        chonKhoan.valueProperty().addListener((o, cu, moi) ->
                doiKhoan(moi));
    }

    /**
     * Đổi tháng thì xóa kết quả của tháng cũ, để số trên màn luôn đúng
     * tháng đang chọn; bấm "Xem thống kê" mới tính lại.
     *
     * @param thang tháng đang chọn
     * @param dot chữ ghi đợt thu
     * @param tong chữ ghi tổng đã thu
     */
    static void xoaKetQuaKhiDoi(ObservableValue<YearMonth> thang,
            StringProperty dot, StringProperty tong) {
        thang.addListener((o, cu, moi) -> {
            dot.set("");
            tong.set("–");
        });
    }

    private void taiDanhSachKhoan() {
        try {
            chonKhoan.setItems(FXCollections.observableArrayList(
                    service.danhSachKhoan()));
        } catch (LoiKhongCoQuyen | LoiCsdl loi) {
            thongBao.setText(loi.getMessage());
        }
    }

    private void doiKhoan(KhoanPhi khoan) {
        chonThang.getItems().clear();
        nhanTong.setText("–");
        nhanDot.setText("");
        thongBao.setText("");
        LoiDuoiO.an(chonThang);
        if (khoan == null) {
            chonThang.setDisable(true);
            return;
        }
        if (khoan.loai() == LoaiKhoanPhi.BAT_BUOC) {
            chonThang.setDisable(false);
            try {
                List<YearMonth> thang = service.cacThangDaChot(khoan.id());
                chonThang.setItems(FXCollections.observableArrayList(thang));
                if (thang.isEmpty()) {
                    thongBao.setText(
                            "Khoản này chưa có tháng nào được chốt công nợ.");
                }
            } catch (LoiKhongCoQuyen | LoiCsdl loi) {
                thongBao.setText(loi.getMessage());
            }
        } else {
            chonThang.setDisable(true);
            nhanDot.setText("Thời gian thu: "
                    + DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    .format(khoan.tuNgay())
                    + " – " + DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    .format(khoan.denNgay()));
        }
    }

    private static void baoThieu(ComboBox<?> o, String cau) {
        LoiDuoiO.hienCacO(Map.of(o, o), k -> cau, null);
    }

    @FXML
    private void thongKe() {
        KhoanPhi khoan = chonKhoan.getValue();
        if (khoan == null) {
            baoThieu(chonKhoan, "Vui lòng chọn khoản thu.");
            return;
        }
        YearMonth thang = khoan.loai() == LoaiKhoanPhi.BAT_BUOC
                ? chonThang.getValue() : null;
        if (khoan.loai() == LoaiKhoanPhi.BAT_BUOC && thang == null) {
            baoThieu(chonThang, "Vui lòng chọn tháng đã chốt.");
            return;
        }
        try {
            KetQuaThongKeKhoanThu ketQua = service.thongKe(
                    khoan.id(), thang);
            nhanDot.setText("Đợt: " + ketQua.moTaDot());
            nhanTong.setText(String.format(Locale.forLanguageTag("vi-VN"),
                    "%,.0f đ", ketQua.tongThu()));
            thongBao.setText("");
        } catch (LoiKhongCoQuyen | LoiCsdl | IllegalArgumentException loi) {
            HopThoai.baoLoi("Không thể thống kê", loi.getMessage());
        }
    }
}
