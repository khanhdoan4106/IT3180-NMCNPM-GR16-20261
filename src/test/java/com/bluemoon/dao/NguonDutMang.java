package com.bluemoon.dao;

import com.bluemoon.config.NguonKetNoi;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Nguồn kết nối thật nhưng đứt đúng lúc cần: lỗi ném ra ở {@code commit()}
 * trước hoặc sau khi máy chủ đã lưu, như khi rút dây mạng.
 */
final class NguonDutMang implements NguonKetNoi {

    /** Lúc đứt kết nối. */
    enum Luc {
        /** Không đứt. */
        KHONG,
        /** Lệnh commit không tới máy chủ. */
        TRUOC_COMMIT,
        /** Máy chủ đã commit, trả lời không về tới máy trạm. */
        SAU_COMMIT,
        /** Đã nhận trả lời commit, đứt lúc đóng kết nối. */
        LUC_DONG,
        /** Đứt khi đang ghi các dòng, chưa gửi commit. */
        DANG_GHI
    }

    private final NguonKetNoi that;
    private Luc luc = Luc.KHONG;
    /** Số lần mở kết nối tiếp theo bị từ chối sau khi đứt. */
    private int tuChoiSauDut;
    private int tuChoi;

    NguonDutMang(NguonKetNoi that) {
        this.that = that;
    }

    /** Lần commit kế tiếp bị đứt, rồi từ chối thêm {@code soLan} lần mở. */
    void dut(Luc luc, int soLan) {
        this.luc = luc;
        this.tuChoiSauDut = soLan;
    }

    @Override
    public Connection moKetNoi() throws SQLException {
        if (tuChoi > 0) {
            tuChoi--;
            throw matKetNoi();
        }
        Connection kn = that.moKetNoi();
        return (Connection) Proxy.newProxyInstance(
                NguonDutMang.class.getClassLoader(),
                new Class<?>[] {Connection.class}, (o, ham, ts) -> {
                    String ten = ham.getName();
                    if (luc == Luc.DANG_GHI && ts != null
                            && ts[0] instanceof String sql && sql.startsWith(
                                    "INSERT INTO phieu_thu_chi_tiet")) {
                        throw dut(kn, false);
                    }
                    if ("commit".equals(ten) && (luc == Luc.TRUOC_COMMIT
                            || luc == Luc.SAU_COMMIT)) {
                        throw dut(kn, luc == Luc.SAU_COMMIT);
                    }
                    if ("close".equals(ten) && luc == Luc.LUC_DONG
                            && !kn.getAutoCommit()) {
                        throw dut(kn, false);
                    }
                    try {
                        return ham.invoke(kn, ts);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    private SQLException dut(Connection kn, boolean daCommit)
            throws SQLException {
        luc = Luc.KHONG;
        tuChoi = tuChoiSauDut;
        if (daCommit) {
            kn.commit();
        }
        kn.abort(Runnable::run);
        return matKetNoi();
    }

    private static SQLException matKetNoi() {
        return new SQLException("Communications link failure", "08S01");
    }
}
