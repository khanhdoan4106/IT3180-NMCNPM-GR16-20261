package com.bluemoon.util;

import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Dải số bấm được: mỗi ô là tên và số lượng, bấm để lọc danh sách bên dưới.
 * Luôn có đúng một ô đang chọn.
 */
public class DaiSoLoc extends NhanLoc {

    private List<String> cacHinh = List.of();

    /** Tạo dải trống; FXML gán tên các ô sau. */
    public DaiSoLoc() {
        getStyleClass().setAll("dai-so");
    }

    /** @return tên hằng biểu tượng của các ô, cách nhau dấu gạch đứng */
    public String getCacHinh() {
        return String.join("|", cacHinh);
    }

    /** @param ten biểu tượng từng ô, ô đầu là ô quan trọng nhất */
    public void setCacHinh(String ten) {
        cacHinh = List.of(ten.split("\\|"));
        if (!getChildren().isEmpty()) {
            setCacNhan(getCacNhan());
        }
    }

    private int viTriO(String ten) {
        return List.of(getCacNhan().split("\\|")).indexOf(ten);
    }

    @Override
    protected ToggleButton taoNut(String ten) {
        Label nhan = new Label(ten);
        nhan.getStyleClass().add("nhan-truong");
        nhan.setMinWidth(USE_PREF_SIZE);
        Label so = new Label("–");
        so.getStyleClass().add("so-quan-trong");
        HBox hang = new HBox(so);
        hang.getStyleClass().add("hang-so");
        VBox chu = new VBox(nhan, hang);
        HBox khoi = new HBox(chu);
        khoi.getStyleClass().add("khoi-o-so");
        int viTri = viTriO(ten);
        if (viTri < cacHinh.size()) {
            StackPane o = OSo.oHinh(cacHinh.get(viTri));
            if (viTri == 0) {
                o.getStyleClass().add("chinh");
            }
            khoi.getChildren().add(0, o);
        }
        ToggleButton nut = new ToggleButton(null, khoi);
        nut.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        nut.getStyleClass().add("o-so-loc");
        // Các ô chia đều bề ngang, không ô nào hẹp hơn chữ của nó.
        nut.setPrefWidth(1);
        nut.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nut, Priority.ALWAYS);
        datSo(nut, ten, "–");
        return nut;
    }

    /**
     * Đặt thêm một nút cạnh số của một ô, vd phần chênh cần xem riêng.
     *
     * @param viTri vị trí ô, từ 0
     * @param nut nút đặt cạnh số
     */
    public void themCanhSo(int viTri, Node nut) {
        hangSo((ToggleButton) getChildren().get(viTri)).getChildren()
                .add(nut);
    }

    private static HBox hangSo(ToggleButton nut) {
        var khoi = ((HBox) nut.getGraphic()).getChildren();
        return (HBox) ((VBox) khoi.get(khoi.size() - 1)).getChildren()
                .get(1);
    }

    @Override
    protected void datSo(ToggleButton nut, String ten, String so) {
        ((Label) hangSo(nut).getChildren().get(0)).setText(so);
        nut.setAccessibleText(ten + ": " + so);
    }
}
