package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.DefaultProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.value.ChangeListener;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Khung của một biểu đồ nằm trên bảng (ui.md, "Quy tắc biểu đồ"): tên,
 * chú giải, nút "Ẩn biểu đồ". Cửa sổ thấp thì tự thu gọn để nhường chỗ cho
 * bảng; người dùng đã bấm nút thì theo ý người dùng. Không có dữ liệu thì
 * chỉ còn một câu ngắn.
 */
@DefaultProperty("bieuDo")
public class KhungBieuDo extends VBox {

    /** Cửa sổ thấp hơn mức này thì biểu đồ tự thu gọn. */
    static final double CUA_SO_THAP = 700;

    static final String HIEN = "Hiện biểu đồ";
    static final String AN = "Ẩn biểu đồ";

    private final Label tieuDe = new Label();
    private final NutGiaiThich giaiThich = new NutGiaiThich();
    private final Label donVi = new Label();
    private final Label cauTrong = new Label();
    private final FlowPane chuGiai = new FlowPane();
    private final Hyperlink nut = new Hyperlink();
    private final VBox than = new VBox();
    private final ReadOnlyBooleanWrapper dangVe =
            new ReadOnlyBooleanWrapper(true);
    private final ChangeListener<Number> khiDoiCao =
            (o, cu, moi) -> capNhat();

    private Node bieuDo;
    /** Người dùng đã bấm ẩn hay hiện; {@code null} khi chưa bấm. */
    private Boolean tuChon;
    private boolean coDuLieu = true;
    /** Ẩn hiện theo một khung khác, khung này không có nút. */
    private boolean theoKhung;
    private KhungBieuDo khungTheo;

    /** Tạo khung trống. */
    public KhungBieuDo() {
        getStyleClass().addAll("phan", "khung-bieu-do");
        tieuDe.getStyleClass().add("tieu-de-khung");
        tieuDe.setMinWidth(Region.USE_PREF_SIZE);
        cauTrong.getStyleClass().add("chu-phu");
        cauTrong.setWrapText(true);
        cauTrong.setMinHeight(Region.USE_PREF_SIZE);
        donVi.getStyleClass().add("don-vi-truc");
        chuGiai.getStyleClass().add("chu-giai");
        HBox.setHgrow(chuGiai, Priority.ALWAYS);
        nut.getStyleClass().add("so-bam");
        nut.setMinWidth(Region.USE_PREF_SIZE);
        nut.setOnAction(e -> {
            nut.setVisited(false);
            tuChon = !dangVe.get();
            capNhat();
            if (khungTheo != null) {
                khungTheo.tuChon = tuChon;
                khungTheo.capNhat();
            }
        });
        HBox dau = new HBox(tieuDe, giaiThich, chuGiai, cauTrong,
                nut);
        giaiThich.setVisible(false);
        dau.getStyleClass().add("dau-bieu-do");
        for (Node n : List.of(cauTrong, nut, than, donVi, giaiThich)) {
            n.managedProperty().bind(n.visibleProperty());
        }
        // Thu gọn vẫn giữ chỗ chú giải để nút nằm sát mép phải.
        chuGiai.managedProperty().bind(cauTrong.visibleProperty().not());
        VBox.setVgrow(than, Priority.ALWAYS);
        getChildren().addAll(dau, than);
        managedProperty().bind(visibleProperty());
        sceneProperty().addListener((o, cu, moi) -> {
            nghe(cu, false);
            nghe(moi, true);
            capNhat();
        });
        capNhat();
    }

    private void nghe(Scene canh, boolean them) {
        if (canh != null && them) {
            canh.heightProperty().addListener(khiDoiCao);
        } else if (canh != null) {
            canh.heightProperty().removeListener(khiDoiCao);
        }
    }

    private void capNhat() {
        boolean thap = getScene() != null && getScene().getHeight() > 0
                && getScene().getHeight() < CUA_SO_THAP;
        boolean mo = coDuLieu && (tuChon == null ? !thap : tuChon);
        than.setVisible(mo);
        chuGiai.setVisible(mo);
        cauTrong.setVisible(!coDuLieu);
        nut.setVisible(coDuLieu && !theoKhung);
        nut.setText(mo ? AN : HIEN);
        dangVe.set(mo);
        // Phần tổng hợp đo lại chiều cao, kể cả khi dangVe không đổi.
        if (getParent() != null) {
            getParent().requestLayout();
        }
    }

    /**
     * Ẩn hiện cùng lúc với một khung khác.
     *
     * @param chinh khung giữ nút ẩn hiện
     */
    void theo(KhungBieuDo chinh) {
        theoKhung = true;
        chinh.khungTheo = this;
        capNhat();
    }

    /** @return biểu đồ có đang hiện không */
    public ReadOnlyBooleanProperty dangVeProperty() {
        return dangVe.getReadOnlyProperty();
    }

    /** @return biểu đồ có đang hiện không */
    public boolean isDangVe() {
        return dangVe.get();
    }

    /** @return tên biểu đồ */
    public String getTieuDe() {
        return tieuDe.getText();
    }

    /** @param chu tên biểu đồ */
    public void setTieuDe(String chu) {
        tieuDe.setText(chu);
    }

    /** @return các ý giải thích số liệu, rỗng khi không có */
    public String getGiaiThich() {
        return giaiThich.getNoiDung();
    }

    /** @param chu mỗi ý một dòng, hiện trong nút (?) cạnh tên biểu đồ */
    public void setGiaiThich(String chu) {
        giaiThich.setTieuDe(tieuDe.getText());
        giaiThich.setNoiDung(chu);
        giaiThich.setVisible(!chu.isBlank());
    }

    /** @return đơn vị của trục đứng, rỗng khi trục đứng là tên mục */
    public String getDonVi() {
        return donVi.getText();
    }

    /** @param chu đơn vị của trục đứng, ghi ngang ở đầu trục */
    public void setDonVi(String chu) {
        donVi.setText(chu);
    }

    /** @return biểu đồ bên trong */
    public Node getBieuDo() {
        return bieuDo;
    }

    /** @param nut biểu đồ bên trong */
    public void setBieuDo(Node nut) {
        bieuDo = nut;
        donVi.visibleProperty().bind(donVi.textProperty().isNotEmpty());
        than.getChildren().setAll(donVi, nut);
        VBox.setVgrow(nut, Priority.ALWAYS);
    }

    /** Có số liệu: vẽ biểu đồ (hoặc giữ thu gọn). */
    public void coSoLieu() {
        coDuLieu = true;
        setVisible(true);
        capNhat();
    }

    /**
     * Không có số liệu: ẩn biểu đồ, hiện một câu.
     *
     * @param cau câu ngắn, vd "Tháng này chưa có phiếu thu nào."; rỗng
     *        thì ẩn cả khung vì bảng đã nói lý do
     */
    public void khongCoSoLieu(String cau) {
        coDuLieu = false;
        cauTrong.setText(cau);
        setVisible(!cau.isEmpty());
        capNhat();
    }

    /**
     * Đặt chú giải, mỗi mục một ô màu và tên.
     *
     * @param cacMuc các mục theo thứ tự chồng
     */
    public void datChuGiai(MucChuGiai... cacMuc) {
        chuGiai.getChildren().setAll(taoChuGiai(cacMuc));
    }

    /**
     * Các nhãn của chú giải.
     *
     * @param cacMuc các mục theo thứ tự chồng
     * @return mỗi mục một nhãn có ô màu đứng trước
     */
    public static List<Node> taoChuGiai(MucChuGiai... cacMuc) {
        List<Node> ketQua = new ArrayList<>();
        for (MucChuGiai muc : cacMuc) {
            Region o = new Region();
            o.getStyleClass().addAll("o-chu-giai", muc.lop());
            Label nhan = new Label(muc.ten(), o);
            nhan.getStyleClass().add("muc-chu-giai");
            nhan.setMinWidth(Region.USE_PREF_SIZE);
            ketQua.add(nhan);
        }
        return ketQua;
    }

    /**
     * Một mục chú giải.
     *
     * @param ten tên phần
     * @param lop lớp CSS tô màu, cùng lớp với phần đó trên biểu đồ
     */
    public record MucChuGiai(String ten, String lop) {
    }
}
