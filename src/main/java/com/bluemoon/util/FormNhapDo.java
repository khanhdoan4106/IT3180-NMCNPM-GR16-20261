package com.bluemoon.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextInputControl;

/**
 * Nhắc khi rời một form đang nhập dở (ui.md). Mỗi màn hình đăng ký các ô
 * nhập của mình; dữ liệu được so với lúc mở form nên vừa mở, vừa lưu xong
 * hoặc sửa rồi trả lại như cũ đều không tính là nhập dở. Ô tìm kiếm và
 * dòng đang chọn trong bảng không đăng ký.
 */
public final class FormNhapDo {

    /** Form của màn đang mở; màn khác được nạp thì bỏ hết. */
    private static final List<FormNhapDo> CAC_FORM = new ArrayList<>();

    private final Supplier<?> duLieu;
    private Object luc;

    private FormNhapDo(Supplier<?> duLieu) {
        this.duLieu = duLieu;
        datMoc();
    }

    /**
     * Theo dõi các ô nhập của một form, lấy dữ liệu hiện tại làm mốc. Gọi
     * ở cuối {@code initialize}.
     *
     * @param cacO các ô nhập, không gồm ô chỉ để tìm hay xem
     * @return form, để đặt lại mốc sau khi điền sẵn hoặc lưu xong
     */
    public static FormNhapDo theoDoi(Control... cacO) {
        return theoDoi(() -> Arrays.stream(cacO).map(FormNhapDo::giaTri)
                .toList());
    }

    /**
     * Như {@link #theoDoi(Control...)} cho form có ô dựng lúc chạy.
     *
     * @param duLieu cách đọc dữ liệu đang nhập, so bằng {@code equals}
     * @return form
     */
    public static FormNhapDo theoDoi(Supplier<?> duLieu) {
        FormNhapDo form = new FormNhapDo(duLieu);
        CAC_FORM.add(form);
        return form;
    }

    /** Coi dữ liệu đang có trên form là đã lưu. */
    public void datMoc() {
        luc = duLieu.get();
    }

    /** Bỏ các form của màn cũ, gọi trước khi nạp màn khác. */
    static void boTatCa() {
        CAC_FORM.clear();
    }

    /**
     * Màn đang mở có dữ liệu chưa lưu hay không.
     *
     * @return {@code true} khi có ô khác lúc mở form
     */
    public static boolean dangDo() {
        return CAC_FORM.stream().anyMatch(
                f -> !Objects.equals(f.luc, f.duLieu.get()));
    }

    /**
     * Hỏi trước khi bỏ dữ liệu đang nhập; nút chọn sẵn là ở lại.
     *
     * @return {@code true} khi được rời màn hình
     */
    public static boolean dongYBo() {
        return !dangDo() || HopThoai.xacNhan("Bỏ thay đổi?",
                "Dữ liệu vừa nhập chưa được lưu. Rời màn hình này thì phải "
                + "nhập lại từ đầu.", "Bỏ thay đổi", "Ở lại");
    }

    /**
     * Chữ trong ô để so sánh, bỏ khoảng trắng hai đầu.
     *
     * @param chu chữ trong ô, có thể {@code null}
     * @return chữ đã bỏ khoảng trắng, rỗng khi ô trống
     */
    public static String gon(String chu) {
        return chu == null ? "" : chu.strip();
    }

    private static Object giaTri(Control o) {
        if (o instanceof TextInputControl oChu) {
            return gon(oChu.getText());
        }
        if (o instanceof DatePicker oNgay) {
            // Ngày gõ dở chưa đọc được thì chỉ có ở phần chữ.
            return gon(oNgay.getEditor().getText());
        }
        if (o instanceof ComboBox<?> oChon) {
            return oChon.isEditable() ? gon(oChon.getEditor().getText())
                    : oChon.getValue();
        }
        throw new IllegalArgumentException("Chưa đọc được ô " + o);
    }
}
