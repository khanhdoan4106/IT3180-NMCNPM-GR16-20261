package com.bluemoon.util;

import com.bluemoon.util.NhanTrangThai.Kieu;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Dải số bấm được: mỗi ô là tên và số lượng, bấm để lọc danh sách bên dưới.
 * Luôn có đúng một ô đang chọn.
 */
public class DaiSoLoc extends NhanLoc {

    private List<Kieu> cacKieu = List.of();

    /** Tạo dải trống; FXML gán tên các ô sau. */
    public DaiSoLoc() {
        getStyleClass().setAll("dai-so");
    }

    @Override
    protected ToggleButton taoNut(String ten) {
        Label nhan = new Label(ten);
        nhan.getStyleClass().add("nhan-truong");
        nhan.setMinWidth(USE_PREF_SIZE);
        Label so = new Label("–");
        so.getStyleClass().add("so-quan-trong");
        ToggleButton nut = new ToggleButton(null, new VBox(nhan, so));
        nut.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        nut.getStyleClass().add("o-so-loc");
        // Các ô chia đều bề ngang, không ô nào hẹp hơn chữ của nó.
        nut.setPrefWidth(1);
        nut.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nut, Priority.ALWAYS);
        datSo(nut, ten, "–");
        return nut;
    }

    /** @return ý nghĩa của các ô, cách nhau bằng dấu gạch đứng */
    public String getCacKieu() {
        return cacKieu.stream().map(Enum::name)
                .collect(Collectors.joining("|"));
    }

    /** @param chu ý nghĩa từng ô, vd {@code "THONG_TIN|CANH_BAO"} */
    public void setCacKieu(String chu) {
        cacKieu = Arrays.stream(chu.split("\\|")).map(Kieu::valueOf)
                .toList();
    }

    /** Vạch màu theo ý nghĩa của ô; không có gì để xem thì xám. */
    private void toMau(ToggleButton nut, String so) {
        int i = getChildren().indexOf(nut);
        if (i >= 0 && i < cacKieu.size()) {
            MucDo.dat(nut, "0".equals(so) ? Kieu.TRUNG_TINH
                    : cacKieu.get(i));
        }
    }

    @Override
    protected void datSo(ToggleButton nut, String ten, String so) {
        ((Label) ((VBox) nut.getGraphic()).getChildren().get(1)).setText(so);
        toMau(nut, so);
        nut.setAccessibleText(ten + ": " + so);
    }
}
