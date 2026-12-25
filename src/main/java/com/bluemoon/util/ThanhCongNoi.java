package com.bluemoon.util;

import java.util.List;
import java.util.regex.Pattern;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Câu báo làm xong việc, hiện ở một chỗ cho mọi màn: thẻ nổi giữa thanh đầu
 * nên không đẩy bố cục, không che tiêu đề và nút của màn. Thẻ tự ẩn sau
 * {@link #CHO}, đang rê chuột vào thì chưa ẩn. Câu có số biên lai ở lại tới
 * thao tác kế tiếp để người thu kịp chép số hoặc in. Câu báo lỗi không dùng
 * thẻ này.
 */
public final class ThanhCongNoi {

    /** Thời gian thẻ ở lại khi không có số biên lai. */
    static final Duration CHO = Duration.seconds(5);

    /** Bề rộng tối đa của câu trong thẻ, dài hơn thì xuống dòng. */
    private static final double RONG_CAU = 620;

    /** Nửa chiều cao thanh đầu, ngay trên vùng nội dung. */
    private static final double NUA_THANH_DAU = 32;

    private static final String LOP_CAU = "thong-bao-thanh-cong";
    private static final Pattern SO_BIEN_LAI =
            Pattern.compile("PT-\\d{4}-\\d+");

    private ThanhCongNoi() {
    }

    /**
     * Chuyển nhãn báo thành công của màn vào thẻ nổi, kèm nút "In biên lai"
     * nếu đứng cạnh. Màn vẫn đặt chữ, ẩn, hiện nhãn đó như thường.
     *
     * @param cau nhãn của màn; nhãn khác thì bỏ qua
     */
    static void gan(Label cau) {
        if (!cau.getStyleClass().contains(LOP_CAU)
                || !(cau.getParent() instanceof Pane cha)) {
            return;
        }
        HBox the = the(cau);
        cha.getChildren().remove(cau);
        the.getChildren().add(cau);
        for (Node con : cha.getChildren()) {
            if (con instanceof Button nut && "nutInBienLai".equals(
                    nut.getId())) {
                cha.getChildren().remove(nut);
                the.getChildren().add(nut);
                break;
            }
        }
        PauseTransition dem = new PauseTransition(CHO);
        dem.setOnFinished(e -> cau.setVisible(false));
        Runnable demLai = () -> {
            dem.stop();
            if (cau.isVisible() && tuAn(cau.getText()) && !the.isHover()) {
                dem.playFromStart();
            }
        };
        cau.visibleProperty().addListener((o, cu, hien) -> {
            go(the);
            if (hien) {
                dat(the, cha.getScene());
            }
            demLai.run();
        });
        cau.textProperty().addListener(o -> demLai.run());
        the.hoverProperty().addListener(o -> demLai.run());
    }

    /**
     * Báo xong việc ở màn dùng chung một nhãn cho cả lỗi và thành công.
     *
     * @param trongMan nút bất kỳ của màn đang mở
     * @param noiDung câu báo
     */
    public static void bao(Node trongMan, String noiDung) {
        Label cau = new Label(noiDung);
        cau.getStyleClass().add(LOP_CAU);
        HBox the = the(cau);
        the.getChildren().add(cau);
        PauseTransition dem = new PauseTransition(CHO);
        dem.setOnFinished(e -> go(the));
        the.hoverProperty().addListener((o, cu, re) -> {
            dem.stop();
            if (!re) {
                dem.playFromStart();
            }
        });
        dat(the, trongMan.getScene());
        dem.play();
    }

    /** Câu có số biên lai thì không tự ẩn. */
    static boolean tuAn(String cau) {
        return !SO_BIEN_LAI.matcher(cau).find();
    }

    private static HBox the(Label cau) {
        cau.setWrapText(true);
        cau.setMaxWidth(RONG_CAU);
        cau.setMinHeight(Region.USE_PREF_SIZE);
        HBox the = new HBox();
        the.setAlignment(Pos.CENTER_LEFT);
        the.getStyleClass().add("the-thanh-cong");
        the.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(the, Pos.TOP_CENTER);
        return the;
    }

    private static void dat(HBox the, Scene canh) {
        if (canh != null && canh.lookup(".vung-than") instanceof StackPane p) {
            p.getChildren().removeIf(ThanhCongNoi::laThe);
            the.translateYProperty().bind(the.heightProperty().divide(-2)
                    .subtract(NUA_THANH_DAU + p.getInsets().getTop()));
            p.getChildren().add(the);
        }
    }

    /**
     * Cất thẻ đang hiện, dùng khi chuyển tab: câu báo thuộc tab trước.
     *
     * @param trongMan nút bất kỳ của màn đang mở
     */
    public static void an(Node trongMan) {
        Scene canh = trongMan.getScene();
        if (canh != null && canh.lookup(".vung-than") instanceof Pane p) {
            for (Node the : List.copyOf(p.getChildren())) {
                if (laThe(the)) {
                    ((HBox) the).getChildren().get(0).setVisible(false);
                    p.getChildren().remove(the);
                }
            }
        }
    }

    private static boolean laThe(Node nut) {
        return nut.getStyleClass().contains("the-thanh-cong");
    }

    private static void go(HBox the) {
        Parent cha = the.getParent();
        if (cha instanceof Pane p) {
            p.getChildren().remove(the);
        }
    }
}
