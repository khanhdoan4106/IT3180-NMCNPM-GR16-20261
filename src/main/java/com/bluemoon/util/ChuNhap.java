package com.bluemoon.util;

import java.text.Normalizer;

/**
 * Chữ người dùng nhập, đưa về một dạng trước khi kiểm tra và lưu. Chữ dán từ
 * nơi khác có thể ở dạng Unicode tổ hợp (chữ và dấu là hai ký tự); lưu
 * nguyên thì cùng một tên có hai cách viết, tìm và so trùng không ra. Không
 * dùng cho mật khẩu.
 */
public final class ChuNhap {

    private ChuNhap() {
    }

    /**
     * Đổi về dạng Unicode dựng sẵn (NFC), bỏ khoảng trắng hai đầu.
     *
     * @param chu chữ trong ô nhập, có thể {@code null}
     * @return chữ để lưu, {@code null} khi ô trống
     */
    public static String gon(String chu) {
        return chu == null || chu.isBlank() ? null
                : Normalizer.normalize(chu, Normalizer.Form.NFC).strip();
    }
}
