package com.bluemoon.util;

import java.util.function.Function;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.shape.Circle;

/**
 * Nhãn trạng thái bo tròn trong bảng (docs/design/ui.md): vẫn ghi đủ chữ,
 * màu chỉ hỗ trợ.
 */
public final class NhanTrangThai {

    /** Bán kính chấm màu trước chữ trạng thái (điểm ảnh). */
    private static final double BAN_KINH_CHAM = 4;

    /** Kiểu nhãn, ứng với lớp CSS cùng tên. */
    public enum Kieu {
        /** Đã đóng, đang hoạt động, đang ở, đang thu. */
        TOT("tot"),
        /** Trễ hạn, sắp hết hạn, chưa đủ. */
        CANH_BAO("canh-bao"),
        /** Quá hạn, nợ từ 3 tháng, dòng có lỗi. */
        XAU("xau"),
        /** Thông tin chung, chưa tới hạn. */
        THONG_TIN("thong-tin"),
        /** Đã khóa, đã hủy, đã ngừng, đã chuyển đi. */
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
            case "Đang ở", "Hoạt động", "Đang hoạt động", "Đang thu",
                    "Còn hiệu lực", "Chuyển đến", "Đang gửi", "Hợp lệ" ->
                    Kieu.TOT;
            case "Lỗi" -> Kieu.XAU;
            case "Tạm vắng", "Đang tạm trú", "Đang tạm vắng" -> Kieu.THONG_TIN;
            case "Sắp hết hạn" -> Kieu.CANH_BAO;
            default -> Kieu.TRUNG_TINH;
        };
    }

    /**
     * Chấm tròn đứng trước chữ của nhãn trạng thái.
     *
     * @return chấm, màu theo chữ của nhãn (CSS lớp "cham")
     */
    public static Circle cham() {
        Circle cham = new Circle(BAN_KINH_CHAM);
        cham.getStyleClass().add("cham");
        return cham;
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

    /**
     * Như {@link #gan(TableColumn)}, khi cùng một chữ mang nghĩa khác các
     * bảng còn lại.
     *
     * @param <S> kiểu dòng của bảng
     * @param cot cột chữ trạng thái
     * @param kieu kiểu nhãn theo chữ trạng thái; {@code null} thì ghi chữ
     *        thường, không có nhãn
     */
    public static <S> void gan(TableColumn<S, String> cot,
            Function<String, Kieu> kieu) {
        cot.setCellFactory(c -> new TableCell<>() {
            private final Label nhan = new Label();

            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                // Chấm tròn trước chữ, cùng màu chữ của nhãn (CSS lớp
                // "cham"); màu chỉ hỗ trợ, chữ vẫn ghi đủ trạng thái.
                nhan.setGraphic(cham());
            }

            @Override
            protected void updateItem(String chu, boolean trong) {
                super.updateItem(chu, trong);
                Kieu loai = trong || chu == null ? null : kieu.apply(chu);
                setContentDisplay(loai == null ? ContentDisplay.TEXT_ONLY
                        : ContentDisplay.GRAPHIC_ONLY);
                setText(trong ? null : CotBang.chuTrongO(chu));
                if (loai == null) {
                    setGraphic(null);
                    return;
                }
                nhan.setText(chu);
                nhan.getStyleClass().setAll("label", "nhan-trang-thai",
                        loai.getLop());
                setGraphic(nhan);
            }
        });
    }
}
