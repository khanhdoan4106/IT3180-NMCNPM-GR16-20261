package com.bluemoon.util;

import java.time.LocalDate;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.util.Duration;

/**
 * Ngày hôm nay cho các nhãn đang hiện. Phần mềm mở qua đêm thì nhãn tự đổi
 * sang ngày mới, không phải mở lại.
 */
public final class HomNay {

    private static final Duration NHIP_KIEM = Duration.seconds(20);
    private static final ReadOnlyObjectWrapper<LocalDate> NGAY =
            new ReadOnlyObjectWrapper<>(LocalDate.now());
    private static Timeline nhip;

    private HomNay() {
    }

    /** Bắt đầu kiểm ngày theo nhịp; gọi nhiều lần vẫn chỉ một nhịp. */
    public static void batDau() {
        capNhat(LocalDate.now());
        if (nhip == null) {
            nhip = new Timeline(new KeyFrame(NHIP_KIEM,
                    e -> capNhat(LocalDate.now())));
            nhip.setCycleCount(Animation.INDEFINITE);
            nhip.play();
        }
    }

    /**
     * Ngày hôm nay, đổi khi sang ngày mới.
     *
     * @return thuộc tính chỉ đọc
     */
    public static ReadOnlyObjectProperty<LocalDate> ngay() {
        return NGAY.getReadOnlyProperty();
    }

    /**
     * Đặt ngày vừa đọc từ đồng hồ; ngày không đổi thì không báo ai.
     *
     * @param ngay ngày hiện tại
     */
    static void capNhat(LocalDate ngay) {
        if (!ngay.equals(NGAY.get())) {
            NGAY.set(ngay);
        }
    }
}
