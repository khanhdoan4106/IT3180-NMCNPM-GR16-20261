package com.bluemoon.util;

import java.util.function.Function;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

/**
 * Nhãn trạng thái bo tròn trong bảng (docs/design/ui.md): vẫn ghi đủ chữ,
 * màu chỉ hỗ trợ.
 */
public final class NhanTrangThai {

    /** Kiểu nhãn, ứng với lớp CSS cùng tên. */
    public enum Kieu {
        /** Đang hoạt động, đang ở, đang thu. */
        TOT("tot"),
        /** Cần chú ý. */
        CANH_BAO("canh-bao"),
        /** Bị khóa, lỗi. */
        XAU("xau"),
        /** Đã đóng, đã chuyển đi. */
        TRUNG_TINH("trung-tinh");

        private final String lop;

        Kieu(String lop) {
            this.lop = lop;
        }

        /**
         * Lớp CSS của nhãn.
         *
         * @return tên lớp trong giao-dien.css
         */
        public String getLop() {
            return lop;
        }
    }

    private NhanTrangThai() {
    }

    /**
     * Kiểu nhãn của một trạng thái hiển thị.
     *
     * @param trangThai chữ trạng thái, có thể {@code null}
     * @return kiểu nhãn; trung tính khi không biết
     */
    public static Kieu kieuCua(String trangThai) {
        if (trangThai == null) {
            return Kieu.TRUNG_TINH;
        }
        return switch (trangThai) {
            case "Đang ở", "Hoạt động", "Đang hoạt động", "Đang thu" ->
                    Kieu.TOT;
            case "Bị khóa", "Đã khóa" -> Kieu.XAU;
            case "Chuyển đến" -> Kieu.TOT;
            case "Tạm vắng" -> Kieu.CANH_BAO;
            default -> Kieu.TRUNG_TINH;
        };
    }

    /**
     * Hiện một cột trạng thái dạng nhãn bo tròn.
     *
     * @param <S> kiểu dòng của bảng
     * @param cot cột chữ trạng thái
     */
    public static <S> void gan(TableColumn<S, String> cot) {
        gan(cot, NhanTrangThai::kieuCua);
    }

    private static <S> void gan(TableColumn<S, String> cot,
            Function<String, Kieu> kieu) {
        cot.setCellFactory(c -> new TableCell<>() {
            private final Label nhan = new Label();

            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            }

            @Override
            protected void updateItem(String chu, boolean trong) {
                super.updateItem(chu, trong);
                if (trong || chu == null) {
                    setGraphic(null);
                    return;
                }
                nhan.setText(chu);
                nhan.getStyleClass().setAll("label", "nhan-trang-thai",
                        kieu.apply(chu).getLop());
                setGraphic(nhan);
            }
        });
    }
}
