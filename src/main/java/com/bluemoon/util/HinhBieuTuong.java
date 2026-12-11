package com.bluemoon.util;

import javafx.scene.layout.StackPane;

/**
 * Biểu tượng dùng thẳng trong FXML, vd
 * {@code <HinhBieuTuong ten="TOA_NHA" canh="22"/>}. Tên là tên hằng trong
 * {@link BieuTuong}; màu đặt bằng CSS qua lớp {@code bieu-tuong}.
 */
public class HinhBieuTuong extends StackPane {

    private static final double CANH_MAC_DINH = 20;

    private String ten;
    private double canh = CANH_MAC_DINH;

    /** Tạo biểu tượng trống; FXML gán tên và cạnh sau. */
    public HinhBieuTuong() {
        getStyleClass().add("hinh-bieu-tuong");
    }

    /** @return tên hằng biểu tượng trong {@link BieuTuong} */
    public String getTen() {
        return ten;
    }

    /**
     * Gán biểu tượng theo tên hằng trong {@link BieuTuong}.
     *
     * @param ten tên hằng, vd {@code "TOA_NHA"}
     * @throws IllegalArgumentException khi không có hằng tên đó
     */
    public void setTen(String ten) {
        this.ten = ten;
        veLai();
    }

    /** @return cạnh biểu tượng (điểm ảnh) */
    public double getCanh() {
        return canh;
    }

    /** @param canh cạnh biểu tượng (điểm ảnh) */
    public void setCanh(double canh) {
        this.canh = canh;
        veLai();
    }

    private void veLai() {
        if (ten == null) {
            return;
        }
        String duongVe;
        try {
            duongVe = (String) BieuTuong.class.getField(ten).get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(
                    "Không có biểu tượng tên " + ten, e);
        }
        getChildren().setAll(BieuTuong.tao(duongVe, canh));
    }
}
