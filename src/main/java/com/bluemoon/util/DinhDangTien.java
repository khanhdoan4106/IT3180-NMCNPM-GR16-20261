package com.bluemoon.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Tự thêm dấu chấm ngăn hàng nghìn trong lúc gõ ở ô tiền: gõ 500000 hiện
 * 500.000 (ui.md). Chỉ đổi cách hiện, số đọc bằng {@link SoTien#doc} không
 * đổi. Chữ không chắc là số tiền (500k, -500, 10.5) thì giữ nguyên như
 * người dùng gõ để lúc lưu báo lỗi, không đoán hộ.
 */
public final class DinhDangTien {

    /** Lớp CSS đánh dấu ô tiền trong FXML. */
    public static final String LOP_O_TIEN = "o-tien";

    /** Số viết đúng dạng ô này tự viết ra. */
    private static final Pattern CHUAN =
            Pattern.compile("|0|[1-9]\\d{0,2}(?:\\.\\d{3})*");

    /** Viết liền, hoặc nhóm ba chữ số ngăn bằng chấm, khoảng trắng. */
    private static final Pattern CHEP_VAO = Pattern.compile(
            "(0|[1-9]\\d*|[1-9]\\d{0,2}(?:[. ]\\d{3})+)"
            + "(?: ?(?:đ|đồng|vnđ|₫))?",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private static final Pattern SO = Pattern.compile("0|[1-9]\\d*");

    private DinhDangTien() {
    }

    /**
     * Chữ trong ô sau khi sửa.
     *
     * @param chu chữ mới
     * @param conTro vị trí con trỏ
     */
    record KetQua(String chu, int conTro) { }

    /**
     * Gắn cách viết số tiền cho một ô; số đang có trong ô được viết lại.
     *
     * @param o ô tiền
     */
    public static void gan(TextField o) {
        if (o.getTextFormatter() != null) {
            return;
        }
        String dangCo = o.getText();
        o.setTextFormatter(new TextFormatter<>(DinhDangTien::loc));
        if (dangCo != null && !dangCo.isEmpty()) {
            o.setText(dangCo);
        }
        o.addEventFilter(KeyEvent.KEY_PRESSED, e -> chuyenEsc(o, e));
    }

    /**
     * Ô có TextFormatter giữ phím Esc lại, hộp thoại không đóng được;
     * chuyển phím cho khung chứa ô như ô chữ thường.
     */
    private static void chuyenEsc(TextField o, KeyEvent phim) {
        if (phim.getCode() == KeyCode.ESCAPE && o.getParent() != null) {
            phim.consume();
            o.getParent().fireEvent(new KeyEvent(phim.getEventType(),
                    phim.getCharacter(), phim.getText(), phim.getCode(),
                    phim.isShiftDown(), phim.isControlDown(),
                    phim.isAltDown(), phim.isMetaDown()));
        }
    }

    private static TextFormatter.Change loc(TextFormatter.Change doi) {
        if (!doi.isContentChange()) {
            return doi;
        }
        String cu = doi.getControlText();
        KetQua kq = sua(cu, doi.getRangeStart(), doi.getRangeEnd(),
                doi.getText(), doi.getControlCaretPosition());
        String moi = kq.chu();
        // Chỉ thay đoạn khác nhau để hoàn tác về đúng chỗ vừa sửa.
        int dau = 0;
        int ngan = Math.min(cu.length(), moi.length());
        while (dau < ngan && cu.charAt(dau) == moi.charAt(dau)) {
            dau++;
        }
        int duoi = 0;
        while (duoi < ngan - dau && cu.charAt(cu.length() - 1 - duoi)
                == moi.charAt(moi.length() - 1 - duoi)) {
            duoi++;
        }
        doi.setText("");
        doi.setRange(dau, cu.length() - duoi);
        doi.setText(moi.substring(dau, moi.length() - duoi));
        doi.selectRange(kq.conTro(), kq.conTro());
        return doi;
    }

    /**
     * Tính chữ và chỗ con trỏ sau một lần gõ, xóa hay dán.
     *
     * @param cu chữ đang có trong ô
     * @param dau đầu đoạn bị thay
     * @param cuoi cuối đoạn bị thay
     * @param chen chữ đưa vào, rỗng khi xóa
     * @param conTroCu chỗ con trỏ trước khi sửa
     * @return chữ và chỗ con trỏ mới
     */
    static KetQua sua(String cu, int dau, int cuoi, String chen,
            int conTroCu) {
        boolean cuChuan = CHUAN.matcher(cu).matches();
        int tu = dau;
        int den = cuoi;
        if (cuChuan && chen.isEmpty() && cu.substring(tu, den).equals(".")) {
            // Xóa đúng dấu chấm: dấu này tự có nên xóa chữ số bên cạnh.
            if (conTroCu == den) {
                tu--;
            } else {
                den++;
            }
        }
        // Dán cả một số tiền vào giữa số đang có: chỉ lấy chữ số.
        String dan = cuChuan && chen.length() > 1
                ? docChepVao(chen, true) : null;
        String them = dan == null ? chen : dan;
        String moi = cu.substring(0, tu) + them + cu.substring(den);
        int conTro = tu + them.length();
        String so = cuChuan && them.chars().allMatch(DinhDangTien::laSo)
                ? moi.replace(".", "") : docChepVao(moi, them.length() > 1);
        if (so == null || !so.isEmpty() && !SO.matcher(so).matches()) {
            return new KetQua(moi, conTro);
        }
        int soTruoc = (int) moi.substring(0, conTro).chars()
                .filter(DinhDangTien::laSo).count();
        return new KetQua(chiaNhom(so), viTriSau(so.length(), soTruoc));
    }

    /** Các chữ số của số tiền chép từ nơi khác, null khi không chắc. */
    private static String docChepVao(String chu, boolean dan) {
        String gon = chu.replaceAll("[\\s\\u00A0\\u202F]+", " ");
        Matcher m = CHEP_VAO.matcher(dan ? gon.strip() : gon);
        return m.matches() ? m.group(1).replaceAll("[. ]", "") : null;
    }

    private static boolean laSo(int kyTu) {
        return kyTu >= '0' && kyTu <= '9';
    }

    private static String chiaNhom(String so) {
        StringBuilder s = new StringBuilder(so);
        for (int i = so.length() - 3; i > 0; i -= 3) {
            s.insert(i, '.');
        }
        return s.toString();
    }

    /** Chỗ con trỏ ngay sau chữ số thứ {@code thu} khi đã chia nhóm. */
    private static int viTriSau(int tongChuSo, int thu) {
        if (thu == 0) {
            return 0;
        }
        return thu + (tongChuSo - 1) / 3 - (tongChuSo - thu) / 3;
    }
}
