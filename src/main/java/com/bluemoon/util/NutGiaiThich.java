package com.bluemoon.util;

import java.util.List;
import javafx.animation.PauseTransition;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

/**
 * Nút tròn (?) đứng cạnh thứ nó giải thích, hoặc nút (!) màu hổ phách cho
 * điều cần lưu ý (ui.md). Rê chuột, bấm chuột, Enter hoặc phím cách thì mở
 * {@link HopGiaiThich} ngay cạnh nút; bấm lần nữa, Esc hoặc bấm ra ngoài
 * thì đóng. Dùng thẳng trong FXML:
 * {@code <NutGiaiThich tieuDe="Cách tính" noiDung="Ý 1&#10;Ý 2"/>}.
 */
public class NutGiaiThich extends Button {

    /** Mỗi hộp giải thích có tối đa chừng này ý (ui.md). */
    public static final int SO_Y_TOI_DA = 4;

    /** Cạnh dấu hỏi, dấu chấm than trong nút, tính bằng điểm ảnh. */
    private static final double CANH_HINH = 24;

    /** Cạnh dấu chấm than trong viên lưu ý. */
    private static final double CANH_LUU_Y = 14;

    /** Rê chuột vào nút chừng này thì hiện chi tiết. */
    private static final Duration CHO_XEM = Duration.millis(200);

    private String tieuDe = "";
    private String noiDung = "";
    private String cauBam = "";
    private boolean luuY;
    private int so;
    private Runnable khiBam;
    private final HopGiaiThich hop = new HopGiaiThich(this);

    /** Tạo nút (?) trống; FXML gán tiêu đề và nội dung sau. */
    public NutGiaiThich() {
        getStyleClass().add("nut-giai-thich");
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        PauseTransition cho = new PauseTransition(CHO_XEM);
        setOnAction(e -> {
            // Đã bấm thì thôi chờ xem lướt, nếu không Esc xong hộp mở lại.
            cho.stop();
            if (khiBam == null) {
                hop.moHoacDong();
            } else {
                hop.dong();
                khiBam.run();
            }
        });
        cho.setOnFinished(e -> hop.xemLuot());
        hoverProperty().addListener((o, cu, re) -> {
            cho.stop();
            if (re) {
                cho.play();
            } else if (!isFocusVisible()) {
                hop.dongLuot();
            }
        });
        focusVisibleProperty().addListener((o, cu, toi) -> {
            if (toi) {
                hop.xemLuot();
            } else {
                hop.dongLuot();
            }
        });
        // Màn hình bị thay khi hộp đang mở thì hộp đóng theo.
        sceneProperty().addListener((o, cu, moi) -> hop.dong());
        veLai();
    }

    /** @return tiêu đề ngắn của hộp giải thích */
    public String getTieuDe() {
        return tieuDe;
    }

    /** @param tieuDe tiêu đề ngắn của hộp giải thích */
    public void setTieuDe(String tieuDe) {
        this.tieuDe = tieuDe;
        veLai();
    }

    /** @return các ý, mỗi ý một dòng */
    public String getNoiDung() {
        return noiDung;
    }

    /** @param noiDung các ý, mỗi ý một dòng, tối đa bốn ý */
    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung == null ? "" : noiDung;
        veLai();
    }

    /** @return {@code true} khi là nút (!) */
    public boolean isLuuY() {
        return luuY;
    }

    /** @param luuY {@code true} để thành nút (!) màu hổ phách */
    public void setLuuY(boolean luuY) {
        this.luuY = luuY;
        veLai();
    }

    /** @return số ghi cạnh dấu (!), 0 thì không ghi */
    public int getSo() {
        return so;
    }

    /** @param moi số người, số dòng cần lưu ý; 0 thì chỉ có dấu (!) */
    public void setSo(int moi) {
        so = moi;
        veLai();
    }

    /** @param viec việc khi bấm nút (!), vd lọc bảng; rê chuột vẫn xem */
    public void setKhiBam(Runnable viec) {
        khiBam = viec;
    }

    /** @return dòng nói bấm nút thì làm gì, rỗng khi không có */
    public String getCauBam() {
        return cauBam;
    }

    /** @param cau vd "Bấm để chỉ xem những người này"; đứng riêng một dòng */
    public void setCauBam(String cau) {
        cauBam = cau == null ? "" : cau;
        veLai();
    }

    /** @return từng ý của hộp, bỏ dòng trống */
    public List<String> cacY() {
        return noiDung.lines().map(String::strip)
                .filter(y -> !y.isEmpty()).toList();
    }

    /** @return hộp giải thích có đang mở không */
    public boolean dangMo() {
        return hop.dangMo();
    }

    private void veLai() {
        setGraphic(luuY
                ? BieuTuong.tao(BieuTuong.CHAM_THAN, CANH_LUU_Y)
                : BieuTuong.tao(BieuTuong.GIAI_THICH, CANH_HINH));
        setText(luuY && so > 0 ? String.valueOf(so) : "");
        setContentDisplay(getText().isEmpty() ? ContentDisplay.GRAPHIC_ONLY
                : ContentDisplay.LEFT);
        getStyleClass().remove("luu-y");
        if (luuY) {
            getStyleClass().add("luu-y");
        }
        // Trình đọc màn hình đọc luôn nội dung, không cần mở hộp.
        setAccessibleText((luuY ? "Lưu ý: " : "Giải thích: ")
                + (getText().isEmpty() ? "" : so + ", ") + tieuDe);
        setAccessibleHelp(cauBam.isEmpty() ? noiDung
                : noiDung + "\n" + cauBam);
    }

    /**
     * Đặt nút (?) ngay sau một nhãn dựng bằng mã.
     *
     * @param nhan nhãn hoặc tiêu đề cần giải thích
     * @param tieuDe tiêu đề hộp
     * @param noiDung các ý, mỗi ý một dòng
     * @return hàng gồm nhãn và nút
     */
    public static HBox canh(Node nhan, String tieuDe, String noiDung) {
        NutGiaiThich nut = new NutGiaiThich();
        nut.setTieuDe(tieuDe);
        nut.setNoiDung(noiDung);
        HBox hang = new HBox(nhan, nut);
        hang.getStyleClass().add("hang-nhan");
        return hang;
    }
}
