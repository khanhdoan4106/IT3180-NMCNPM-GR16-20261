package com.bluemoon.util;

import java.util.Map;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

/**
 * Ô bảng có biểu tượng nhỏ đứng trước chữ: hình thức thanh toán, loại xe,
 * loại cư trú, loại khoản. Biểu tượng chỉ hỗ trợ, chữ luôn ghi đủ.
 */
public final class NhanHinh {

    private static final double CANH = 18;

    /** Biểu tượng theo chữ trong ô. */
    private static final Map<String, String> THEO_CHU = Map.of(
            "Bắt buộc", BieuTuong.PHIEU_THU,
            "Tự nguyện", BieuTuong.TU_NGUYEN,
            "Xe máy", BieuTuong.XE_MAY,
            "Ô tô", BieuTuong.PHUONG_TIEN,
            "Tiền mặt", BieuTuong.TIEN_MAT,
            "Chuyển khoản", BieuTuong.CHUYEN_KHOAN,
            "Thường trú", BieuTuong.NHA,
            "Tạm trú", BieuTuong.TAM_TRU,
            "Tạm vắng", BieuTuong.DI_VANG);

    private NhanHinh() {
    }

    /**
     * Nhãn có biểu tượng đứng trước chữ.
     *
     * @param chu chữ của nhãn
     * @return nhãn; chữ lạ thì không có biểu tượng
     */
    public static Label tao(String chu) {
        Label nhan = new Label(chu);
        dat(nhan, chu);
        return nhan;
    }

    private static void dat(Label nhan, String chu) {
        String hinh = THEO_CHU.get(chu);
        nhan.setText(chu);
        nhan.setGraphic(hinh == null ? null : BieuTuong.tao(hinh, CANH));
        nhan.getStyleClass().setAll("label", "nhan-hinh");
    }

    /**
     * Vẽ một cột chữ kèm biểu tượng.
     *
     * @param cot cột chữ
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void gan(TableColumn<S, String> cot) {
        cot.setCellFactory(c -> new TableCell<>() {
            private final Label nhan = new Label();

            @Override
            protected void updateItem(String chu, boolean trong) {
                super.updateItem(chu, trong);
                boolean co = !trong && chu != null && !chu.isBlank();
                setText(trong ? null : CotBang.chuTrongO(chu));
                setContentDisplay(co ? ContentDisplay.GRAPHIC_ONLY
                        : ContentDisplay.TEXT_ONLY);
                if (co) {
                    dat(nhan, chu);
                }
                setGraphic(co ? nhan : null);
            }
        });
    }
}
