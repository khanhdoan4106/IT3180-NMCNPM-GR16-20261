package com.bluemoon.util;

import java.util.function.Function;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Khung bọc một nút để nút đang tắt vẫn nói được vì sao: JavaFX không hiện
 * chú thích trên nút đã tắt, nên chú thích gắn vào khung. Nút đang bật thì
 * khung không nhắc gì.
 */
public class KhungNut extends StackPane {

    private static final Duration CHO = Duration.millis(200);

    private final Tooltip chu = new Tooltip();
    private String nhac = "";
    private ButtonBase nut;

    /** Tạo khung trống; FXML thêm nút sau. */
    public KhungNut() {
        setPickOnBounds(true);
        setMinWidth(USE_PREF_SIZE);
        chu.setShowDelay(CHO);
        managedProperty().bind(visibleProperty());
        getChildren().addListener((ListChangeListener<Node>) c -> {
            if (nut == null && !getChildren().isEmpty()) {
                nut = (ButtonBase) getChildren().get(0);
                visibleProperty().bind(nut.visibleProperty());
                nut.disabledProperty().addListener(o -> capNhat());
                capNhat();
            }
        });
    }

    /** @return câu nhắc khi nút đang tắt */
    public String getNhac() {
        return nhac;
    }

    /** @param cau vì sao nút tắt và cần làm gì; rỗng thì không nhắc */
    public void setNhac(String cau) {
        nhac = cau == null ? "" : cau;
        capNhat();
    }

    /**
     * Câu nhắc theo dòng đang chọn của bảng.
     *
     * @param bang bảng có dòng mà nút làm việc cùng
     * @param cau câu nhắc theo dòng, {@code null} khi chưa chọn dòng nào
     * @param <S> kiểu dòng của bảng
     */
    public <S> void nhacTheo(TableView<S> bang, Function<S, String> cau) {
        var chon = bang.getSelectionModel().selectedItemProperty();
        chon.addListener((o, cu, moi) -> setNhac(cau.apply(moi)));
        setNhac(cau.apply(chon.get()));
    }

    /** @return câu đang hiện khi rê chuột, rỗng khi nút dùng được */
    public String cauDangNhac() {
        return nut != null && nut.isDisabled() ? nhac : "";
    }

    private void capNhat() {
        String cau = cauDangNhac();
        chu.setText(cau);
        if (cau.isEmpty()) {
            chu.hide();
            Tooltip.uninstall(this, chu);
        } else {
            Tooltip.install(this, chu);
        }
        if (nut != null) {
            nut.setAccessibleHelp(cau);
        }
    }
}
