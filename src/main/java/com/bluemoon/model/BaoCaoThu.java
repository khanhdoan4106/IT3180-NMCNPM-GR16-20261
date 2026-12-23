package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 * Báo cáo thu trong một tháng, gồm phần thu chung cư và mục thu hộ riêng
 * (US-018, AC-118).
 *
 * @param thang tháng lập báo cáo
 * @param cacKhoan danh sách khoản thu của chung cư tạo thành các cột
 * @param cacPhieu các phiếu thu chưa hủy có khoản của chung cư
 * @param tongTheoKhoan tổng tiền cuối bảng theo từng khoản của chung cư
 * @param tongTien tổng tiền thu của chung cư
 * @param thuHo mục thu hộ tách riêng
 * @param doiChieuQuy tiền đã nhận theo hình thức thanh toán, gồm cả thu hộ
 */
public record BaoCaoThu(
        YearMonth thang,
        List<KhoanBaoCaoThu> cacKhoan,
        List<DongBaoCaoThu> cacPhieu,
        Map<Integer, BigDecimal> tongTheoKhoan,
        BigDecimal tongTien,
        MucThuHoBaoCao thuHo,
        DoiChieuQuy doiChieuQuy) {

    /** Chuẩn hóa mục thu hộ và đối chiếu quỹ rỗng khi truyền null. */
    public BaoCaoThu {
        if (thuHo == null) {
            thuHo = MucThuHoBaoCao.RONG;
        }
        if (doiChieuQuy == null) {
            doiChieuQuy = DoiChieuQuy.RONG;
        }
    }

    /** Khởi tạo báo cáo chỉ có phần thu chung cư (tương thích v1.0). */
    public BaoCaoThu(YearMonth thang, List<KhoanBaoCaoThu> cacKhoan,
            List<DongBaoCaoThu> cacPhieu,
            Map<Integer, BigDecimal> tongTheoKhoan, BigDecimal tongTien) {
        this(thang, cacKhoan, cacPhieu, tongTheoKhoan, tongTien,
                MucThuHoBaoCao.RONG, DoiChieuQuy.RONG);
    }

    /**
     * Báo cáo có ít nhất một phiếu thu chung cư hoặc một phiếu thu hộ.
     *
     * @return {@code true} khi có dữ liệu để xuất báo cáo
     */
    public boolean coDuLieu() {
        return !cacPhieu.isEmpty() || !thuHo.laRong();
    }
}