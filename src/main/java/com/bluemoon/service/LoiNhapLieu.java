package com.bluemoon.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dữ liệu người dùng nhập chưa đúng. Mỗi ô sai có một câu báo riêng để
 * controller hiện ngay dưới ô đó (ui.md: lỗi nhập liệu hiện dưới ô sai).
 * Tên ô thường là một hằng enum của form.
 */
public class LoiNhapLieu extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    private final transient Map<Object, String> loiTheoO;

    /**
     * Tạo lỗi từ các ô sai.
     *
     * @param loiTheoO câu báo theo từng ô, theo thứ tự trên form
     */
    public LoiNhapLieu(Map<?, String> loiTheoO) {
        this(String.join(" ", loiTheoO.values()), loiTheoO);
    }

    /**
     * Tạo lỗi có câu chung riêng, dùng ở nơi không hiện được câu dưới ô.
     *
     * @param cauChung câu gộp mọi ô sai
     * @param loiTheoO câu báo theo từng ô, theo thứ tự trên form
     */
    public LoiNhapLieu(String cauChung, Map<?, String> loiTheoO) {
        super(cauChung);
        this.loiTheoO = Collections.unmodifiableMap(
                new LinkedHashMap<>(loiTheoO));
    }

    /**
     * Báo thiếu: một câu gộp "Vui lòng nhập đầy đủ: …" và câu riêng dưới
     * từng ô.
     *
     * @param thieu việc còn thiếu theo từng ô, mở đầu bằng "nhập" hoặc
     *        "chọn", vd "nhập tầng"; rỗng thì không báo
     * @throws LoiNhapLieu khi có ô còn thiếu
     */
    public static void baoThieu(Map<?, String> thieu) {
        if (thieu.isEmpty()) {
            return;
        }
        Map<Object, String> cau = new LinkedHashMap<>();
        thieu.forEach((o, viec) -> cau.put(o, "Vui lòng " + viec + "."));
        throw new LoiNhapLieu("Vui lòng nhập đầy đủ: "
                + thieu.values().stream()
                        .map(viec -> viec.substring(viec.indexOf(' ') + 1))
                        .collect(Collectors.joining(", ")) + ".", cau);
    }

    /**
     * Báo mọi ô sai đã gom được.
     *
     * @param loi câu báo theo từng ô; rỗng thì không báo
     * @throws LoiNhapLieu khi có ô sai
     */
    public static void baoNeuCo(Map<?, String> loi) {
        if (!loi.isEmpty()) {
            throw new LoiNhapLieu(loi);
        }
    }

    /**
     * Câu báo của một ô.
     *
     * @param o tên ô
     * @return câu báo, {@code null} nếu ô đó đúng
     */
    public String loiCua(Object o) {
        return loiTheoO.get(o);
    }
}
