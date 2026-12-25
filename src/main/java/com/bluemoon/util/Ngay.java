package com.bluemoon.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import javafx.application.Platform;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

/**
 * Hiện và đọc ngày theo dạng {@code dd/MM/yyyy} (docs/design/ui.md, mục
 * "Cách viết chữ hiển thị"). Dùng chung cho mọi màn hình, không tự viết lại
 * định dạng ngày trong Controller hay Service.
 */
public final class Ngay {

    /** Dạng ngày hiện cho người dùng. */
    public static final String MAU = "dd/MM/yyyy";

    /** Chữ gợi ý của ô ngày còn trống (ui.md). */
    public static final String GOI_Y = "ngày/tháng/năm";

    private static final DateTimeFormatter HIEN = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    /**
     * Đọc ngày: nhận cả "5/9/2026" lẫn "05/09/2026"; ngày không có thật
     * (vd 31/02/2026) bị từ chối.
     */
    private static final DateTimeFormatter DOC = DateTimeFormatter
            .ofPattern("d/M/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private Ngay() {
    }

    /**
     * Hiện ngày dạng {@code dd/MM/yyyy}.
     *
     * @param ngay ngày cần hiện, có thể {@code null}
     * @return vd "05/09/2026"; chuỗi rỗng khi {@code ngay} là {@code null}
     */
    public static String dinhDang(LocalDate ngay) {
        return ngay == null ? "" : HIEN.format(ngay);
    }

    /**
     * Đọc ngày người dùng gõ, bỏ khoảng trắng hai đầu.
     *
     * @param chuoi chữ người dùng gõ, dạng {@code dd/MM/yyyy}
     * @return ngày đọc được
     * @throws IllegalArgumentException khi trống, sai dạng hoặc ngày không
     *         có thật; câu báo tiếng Việt hiện được cho người dùng
     */
    public static LocalDate doc(String chuoi) {
        String gon = chuoi == null ? "" : chuoi.strip();
        if (gon.isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập ngày theo dạng ngày/tháng/năm, ví dụ "
                    + "05/09/2026.");
        }
        try {
            return LocalDate.parse(gon, DOC);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(cauSai(gon), e);
        }
    }

    /**
     * Bộ chuyển đổi ngày cho {@link DatePicker}. Ô trống cho ngày
     * {@code null}; chữ sai dạng ném {@link DateTimeParseException} để
     * {@link DatePicker} trả lại ngày cũ thay vì báo lỗi luồng giao diện.
     *
     * @return bộ chuyển đổi dạng {@code dd/MM/yyyy}
     */
    public static StringConverter<LocalDate> boChuyenDoi() {
        return new StringConverter<>() {
            @Override
            public String toString(LocalDate ngay) {
                return dinhDang(ngay);
            }

            @Override
            public LocalDate fromString(String chuoi) {
                if (chuoi == null || chuoi.isBlank()) {
                    return null;
                }
                return LocalDate.parse(chuoi.strip(), DOC);
            }
        };
    }

    /**
     * Gắn dạng {@code dd/MM/yyyy} cho ô ngày, kèm chữ gợi ý
     * "ngày/tháng/năm" nếu ô chưa có gợi ý. Gõ ngày không có thật rồi rời ô
     * hoặc nhấn Enter: chữ đã gõ giữ nguyên, câu báo hiện dưới ô, giá trị
     * của ô là {@code null}. Trước khi lưu phải gọi {@link #hopLe}.
     *
     * @param oNgay ô ngày trên màn hình
     */
    public static void ganDinhDang(DatePicker oNgay) {
        StringConverter<LocalDate> goc = boChuyenDoi();
        String[] giuChu = {null};
        oNgay.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate ngay) {
                return goc.toString(ngay);
            }

            @Override
            public LocalDate fromString(String chuoi) {
                String loi = loiCua(chuoi);
                if (loi == null) {
                    return goc.fromString(chuoi);
                }
                giuChu[0] = chuoi;
                Platform.runLater(() -> giuChu[0] = null);
                LoiDuoiO.hien(oNgay, loi);
                return null;
            }
        });
        // Chọn trên lịch: DatePicker đổi giá trị trước, đổi chữ sau. Đổi chữ
        // ngay để hopLe gọi trong lúc đó không đọc phải ngày cũ.
        oNgay.valueProperty().addListener((o, cu, moi) -> {
            if (moi != null) {
                oNgay.getEditor().setText(dinhDang(moi));
            }
        });
        // Đọc hỏng thì DatePicker xóa trắng ô: trả lại chữ người dùng gõ.
        oNgay.getEditor().textProperty().addListener((o, cu, moi) -> {
            String chu = giuChu[0];
            if (chu != null && !chu.equals(moi)) {
                oNgay.getEditor().setText(chu);
            }
        });
        if (oNgay.getPromptText() == null
                || oNgay.getPromptText().isEmpty()) {
            oNgay.setPromptText(GOI_Y);
        }
    }

    /**
     * Đọc chữ đang có trong các ô ngày (kể cả ô chưa rời con trỏ) và báo
     * dưới mọi ô có ngày sai, đưa con trỏ về ô sai đầu tiên. Ô đang tắt
     * hoặc đang ẩn được bỏ qua.
     *
     * @param cacO các ô ngày của form, theo thứ tự trên form
     * @return {@code true} khi không ô nào sai; {@code false} thì không lưu
     */
    public static boolean hopLe(DatePicker... cacO) {
        DatePicker saiDau = null;
        for (DatePicker o : cacO) {
            String loi = boQua(o) ? null : nhanChu(o);
            if (loi != null) {
                LoiDuoiO.hien(o, loi);
                saiDau = saiDau == null ? o : saiDau;
            }
        }
        if (saiDau != null) {
            saiDau.requestFocus();
            GiaoDienChung.cuonToi(saiDau.getParent());
        }
        return saiDau == null;
    }

    /**
     * Như {@link #hopLe} nhưng trả câu báo về để gộp với lỗi của các ô khác,
     * không hiện ngay.
     *
     * @param <K> kiểu tên ô
     * @param cacO các ô của form; chỉ xét ô ngày đang hiện
     * @return câu báo theo tên ô, rỗng khi mọi ngày đều đúng
     */
    public static <K> Map<K, String> loiCacO(
            Map<K, ? extends Control> cacO) {
        Map<K, String> loi = new LinkedHashMap<>();
        cacO.forEach((ten, o) -> {
            if (o instanceof DatePicker ngay && !boQua(ngay)) {
                String cau = nhanChu(ngay);
                if (cau != null) {
                    loi.put(ten, cau);
                }
            }
        });
        return loi;
    }

    private static boolean boQua(DatePicker o) {
        return o.isDisabled()
                || o.getParent() != null && !o.getParent().isVisible();
    }

    /** Nhận chữ đang có trong ô; trả về câu báo khi chữ không phải ngày. */
    private static String nhanChu(DatePicker o) {
        String chu = o.getEditor().getText();
        String loi = loiCua(chu);
        if (loi == null) {
            LocalDate ngay = boChuyenDoi().fromString(chu);
            if (!Objects.equals(ngay, o.getValue())) {
                o.setValue(ngay);
            }
        }
        return loi;
    }

    /**
     * Đặt ngày cho ô từ mã, xóa cả chữ sai và câu báo còn lại trong ô.
     *
     * @param oNgay ô ngày
     * @param ngay ngày cần đặt, {@code null} để ô trống
     */
    public static void dat(DatePicker oNgay, LocalDate ngay) {
        oNgay.setValue(ngay);
        oNgay.getEditor().setText(dinhDang(ngay));
        LoiDuoiO.an(oNgay);
    }

    /**
     * Hạn nộp trên màn hình và giấy in; đã qua hạn thì thêm dòng "Quá hạn".
     *
     * @param han ngày cuối cùng còn được nộp đúng hạn
     * @param tinhToi ngày xem hoặc ngày in
     * @return vd "30/11/2026" hoặc "30/11/2026\nQuá hạn"
     */
    public static String hanNop(LocalDate han, LocalDate tinhToi) {
        return dinhDang(han) + (han.isBefore(tinhToi) ? "\nQuá hạn" : "");
    }

    /**
     * Hạn nộp viết trên một dòng, cho ô của bảng. {@link SoSanhO} phải đọc
     * được ngày trong chuỗi này để xếp cột.
     *
     * @param han ngày cuối cùng còn được nộp đúng hạn
     * @param tinhToi ngày xem
     * @return vd "30/11/2026" hoặc "30/11/2026 – Quá hạn"
     */
    public static String hanNopMotDong(LocalDate han, LocalDate tinhToi) {
        return hanNop(han, tinhToi).replace("\n", " – ");
    }

    /**
     * Câu báo cho chữ trong ô ngày; ô trống không tính là sai.
     *
     * @param chuoi chữ trong ô
     * @return câu báo, {@code null} khi trống hoặc là ngày có thật
     */
    static String loiCua(String chuoi) {
        if (chuoi == null || chuoi.isBlank()) {
            return null;
        }
        try {
            LocalDate.parse(chuoi.strip(), DOC);
            return null;
        } catch (DateTimeParseException loi) {
            return cauSai(chuoi);
        }
    }

    private static String cauSai(String chuoi) {
        return "Ngày “" + chuoi.strip() + "” không đúng. Vui lòng nhập theo "
                + "dạng ngày/tháng/năm, ví dụ 05/09/2026.";
    }
}
