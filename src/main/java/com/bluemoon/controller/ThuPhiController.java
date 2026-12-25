package com.bluemoon.controller;

import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.ThanhCongNoi;
import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * Màn Thu phí ({@code thu-phi.fxml}): giữ ba tab cùng một dữ liệu. Chuyển
 * sang tab nào thì tab đó đọc lại, nên phiếu vừa lập ở tab khác hay ở máy
 * khác hiện đúng ngay; dữ liệu đang nhập dở vẫn còn.
 */
public class ThuPhiController {

    @FXML private TabPane cacTab;
    @FXML private Tab tabTraCuu;
    @FXML private Tab tabThuKhoan;
    @FXML private Tab tabDongGop;
    @FXML private TraCuuPhiController traCuuController;
    @FXML private ThuTienController thuKhoanController;
    @FXML private DongGopController dongGopController;

    @FXML
    private void initialize() {
        traCuuController.datKhiThu(ho -> {
            if (thuKhoanController.moHo(ho)) {
                cacTab.getSelectionModel().select(tabThuKhoan);
            }
        });
        cacTab.getSelectionModel().selectedItemProperty().addListener(
                (o, cu, moi) -> {
                    ThanhCongNoi.an(cacTab);
                    if (moi == tabTraCuu) {
                        traCuuController.capNhat();
                    } else if (moi == tabThuKhoan) {
                        thuKhoanController.capNhat();
                    } else if (moi == tabDongGop) {
                        dongGopController.capNhat();
                    }
                });
        // Bảng "Hộ cần thu" ở Trang chính: vào thẳng tab thu với hộ đó.
        DieuHuong.moSan(HoTraCuuPhi.class).ifPresent(ho -> {
            thuKhoanController.moHo(ho);
            cacTab.getSelectionModel().select(tabThuKhoan);
        });
    }
}
