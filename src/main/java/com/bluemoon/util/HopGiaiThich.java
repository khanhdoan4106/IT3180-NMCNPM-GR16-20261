package com.bluemoon.util;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;

/**
 * Hộp nhỏ mở cạnh nút (?) hoặc (!): một tiêu đề ngắn và các ý. Hộp luôn
 * nằm trong cửa sổ: hết chỗ bên dưới thì mở lên trên, sát mép phải thì
 * lùi sang trái.
 */
final class HopGiaiThich {

    /** Bề rộng hộp, tính bằng điểm ảnh. */
    static final double RONG = 380;

    /** Khoảng cách từ hộp tới nút và tới mép cửa sổ. */
    static final double LE = 8;

    /** Bấm vào nút khi hộp đang mở: hộp vừa tự đóng thì không mở lại. */
    private static final long VUA_DONG = 300;

    private final NutGiaiThich nut;
    private Popup cuaSo;
    private long tuDongLuc;
    /** Mở vì rê chuột hoặc đi phím tới: rời nút là đóng. */
    private boolean luot;

    HopGiaiThich(NutGiaiThich nut) {
        this.nut = nut;
    }

    boolean dangMo() {
        return cuaSo != null && cuaSo.isShowing();
    }

    void moHoacDong() {
        if (dangMo() && luot) {
            // Đang xem lướt mà bấm: giữ hộp lại tới khi bấm ra ngoài.
            luot = false;
            cuaSo.setAutoHide(true);
        } else if (dangMo()) {
            dong();
        } else if (System.currentTimeMillis() - tuDongLuc > VUA_DONG) {
            luot = false;
            mo();
        }
    }

    /** Hiện khi rê chuột hoặc đi phím tới nút, không giành chuột. */
    void xemLuot() {
        if (!dangMo() && nut.getScene() != null
                && nut.getScene().getWindow() != null) {
            luot = true;
            mo();
        }
    }

    /** Rời nút: đóng hộp đang xem lướt, giữ hộp đã bấm mở. */
    void dongLuot() {
        if (luot) {
            dong();
        }
    }

    void dong() {
        if (cuaSo != null) {
            cuaSo.hide();
            cuaSo = null;
        }
    }

    private void mo() {
        Scene canh = nut.getScene();
        VBox noiDung = dung();
        cuaSo = new Popup();
        cuaSo.setAutoHide(!luot);
        cuaSo.setHideOnEscape(true);
        cuaSo.setConsumeAutoHidingEvents(false);
        cuaSo.setOnAutoHide(e -> tuDongLuc = System.currentTimeMillis());
        cuaSo.setAnchorLocation(
                PopupWindow.AnchorLocation.CONTENT_TOP_LEFT);
        cuaSo.getScene().getStylesheets().setAll(HopThoai.duongDanCss());
        cuaSo.getContent().setAll(noiDung);
        noiDung.applyCss();
        double cao = noiDung.prefHeight(RONG);
        Bounds o = nut.localToScene(nut.getLayoutBounds());
        Point2D cho = viTri(o, RONG, cao, canh.getWidth(),
                canh.getHeight());
        cuaSo.show(nut, canh.getWindow().getX() + canh.getX() + cho.getX(),
                canh.getWindow().getY() + canh.getY() + cho.getY());
    }

    private VBox dung() {
        Label tieuDe = doan(nut.getTieuDe(), "tieu-de-giai-thich");
        VBox noiDung = new VBox(tieuDe);
        for (String y : nut.cacY()) {
            Label chu = doan(y, "y-giai-thich");
            HBox.setHgrow(chu, Priority.ALWAYS);
            Region cham = new Region();
            cham.getStyleClass().add("cham-y");
            HBox hang = new HBox(cham, chu);
            hang.getStyleClass().add("hang-y");
            noiDung.getChildren().add(hang);
        }
        if (!nut.getCauBam().isEmpty()) {
            noiDung.getChildren().add(doan(nut.getCauBam(), "cau-bam"));
        }
        noiDung.getStyleClass().add("hop-giai-thich");
        if (nut.isLuuY()) {
            noiDung.getStyleClass().add("luu-y");
        }
        noiDung.setPrefWidth(RONG);
        noiDung.setMaxWidth(RONG);
        return noiDung;
    }

    private static Label doan(String chu, String lop) {
        Label nhan = new Label(chu);
        nhan.setWrapText(true);
        nhan.setMinHeight(Region.USE_PREF_SIZE);
        nhan.getStyleClass().add(lop);
        return nhan;
    }

    /**
     * Góc trên trái của hộp trong cảnh.
     *
     * @param o khung của nút trong cảnh
     * @param rong bề rộng hộp
     * @param cao chiều cao hộp
     * @param rongCanh bề rộng cảnh
     * @param caoCanh chiều cao cảnh
     * @return vị trí để hộp không tràn khỏi cửa sổ
     */
    static Point2D viTri(Bounds o, double rong, double cao, double rongCanh,
            double caoCanh) {
        double x = Math.max(LE,
                Math.min(o.getMinX() - LE, rongCanh - rong - LE));
        double y = o.getMaxY() + LE;
        if (y + cao > caoCanh - LE) {
            y = o.getMinY() - LE - cao;
        }
        if (y < LE) {
            y = Math.max(LE, caoCanh - cao - LE);
        }
        return new Point2D(x, y);
    }
}
