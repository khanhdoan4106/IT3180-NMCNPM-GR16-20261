package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/**
 * Dãy nhãn lọc bấm được, kèm số lượng, vd "Tất cả 18 · Hợp lệ 14 · Có lỗi
 * 4". Luôn có đúng một nhãn đang chọn.
 */
public class NhanLoc extends HBox {

    private final ToggleGroup nhom = new ToggleGroup();
    private final List<ToggleButton> cacNut = new ArrayList<>();
    private final IntegerProperty dangChon = new SimpleIntegerProperty(0);
    private List<String> ten = List.of();

    /** Tạo dãy trống; FXML gán tên các nhãn sau. */
    public NhanLoc() {
        getStyleClass().add("day-nhan-loc");
        dangChon.addListener((o, cu, moi) ->
                cacNut.get(moi.intValue()).setSelected(true));
        nhom.selectedToggleProperty().addListener((o, cu, moi) -> {
            if (moi == null) {
                // Bấm lại nhãn đang chọn: vẫn giữ nhãn đó.
                cu.setSelected(true);
            } else {
                dangChon.set(cacNut.indexOf(moi));
            }
        });
    }

    /** @return tên các nhãn, cách nhau bằng dấu gạch đứng */
    public String getCacNhan() {
        return String.join("|", ten);
    }

    /** @param cacNhan tên các nhãn, vd {@code "Tất cả|Hợp lệ|Có lỗi"} */
    public void setCacNhan(String cacNhan) {
        ten = List.of(cacNhan.split("\\|"));
        cacNut.clear();
        getChildren().clear();
        for (String t : ten) {
            ToggleButton nut = taoNut(t);
            nut.setToggleGroup(nhom);
            cacNut.add(nut);
        }
        getChildren().setAll(cacNut);
        cacNut.get(dangChon.get()).setSelected(true);
    }

    /**
     * Ghi số lượng cạnh tên từng nhãn.
     *
     * @param soLuong số dòng của từng nhãn, đúng thứ tự
     */
    public void datSo(int... soLuong) {
        for (int i = 0; i < soLuong.length; i++) {
            datSo(cacNut.get(i), ten.get(i), 
                    GiaoDienChung.soNguyen(soLuong[i]));
        }
    }

    /** Chưa đọc được số thì ghi "–", không để số cũ. */
    public void chuaCoSo() {
        for (int i = 0; i < cacNut.size(); i++) {
            datSo(cacNut.get(i), ten.get(i), "–");
        }
    }

    /**
     * Tạo nút của một nhãn.
     *
     * @param tenNhan tên nhãn
     */
    protected ToggleButton taoNut(String tenNhan) {
        ToggleButton nut = new ToggleButton(tenNhan);
        nut.getStyleClass().add("nhan-loc");
        nut.setMinWidth(Region.USE_PREF_SIZE);
        return nut;
    }

    /**
     * Ghi số của một nhãn.
     *
     * @param nut nút của nhãn
     * @param tenNhan tên nhãn
     * @param so chữ số lượng
     */
    protected void datSo(ToggleButton nut, String tenNhan, String so) {
        nut.setText(tenNhan + "  " + so);
    }

    /** @return vị trí nhãn đang chọn, từ 0 */
    public int getDangChon() {
        return dangChon.get();
    }

    /** @param viTri vị trí nhãn cần chọn, từ 0 */
    public void setDangChon(int viTri) {
        dangChon.set(viTri);
    }

    /** @return vị trí nhãn đang chọn */
    public IntegerProperty dangChonProperty() {
        return dangChon;
    }
}
