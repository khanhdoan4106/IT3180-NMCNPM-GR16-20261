package com.bluemoon.service;

import com.bluemoon.dao.BaoCaoThuDao;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.KhoanBaoCaoThu;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Nghiệp vụ lập báo cáo thu theo tháng (US-018). */
public class BaoCaoThuService {

    private final BaoCaoThuDao baoCaoThuDao;

    /**
     * Dùng DAO chỉ định.
     *
     * @param baoCaoThuDao DAO truy vấn báo cáo thu
     */
    public BaoCaoThuService(BaoCaoThuDao baoCaoThuDao) {
        this.baoCaoThuDao = baoCaoThuDao;
    }

    /**
     * Tổng hợp các phiếu thu chưa hủy thành bảng một phiếu một dòng.
     *
     * @param thang tháng báo cáo
     * @return báo cáo thu; danh sách phiếu rỗng khi tháng không có dữ liệu
     * @throws LoiKhongCoQuyen khi người dùng không được xem báo cáo thu
     */
    public BaoCaoThu taoBaoCao(YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.BAO_CAO_THU);
        if (thang == null) {
            throw new IllegalArgumentException("Vui lòng chọn tháng báo cáo.");
        }
        List<ChiTietBaoCaoThu> chiTiet =
                baoCaoThuDao.layDuLieuTheoThang(thang);
        Map<Integer, KhoanBaoCaoThu> cacKhoan = new TreeMap<>();
        Map<Integer, Map<Integer, BigDecimal>> tienTheoPhieu =
                new LinkedHashMap<>();
        Map<Integer, ChiTietBaoCaoThu> thongTinPhieu =
                new LinkedHashMap<>();
        Map<Integer, BigDecimal> tongTheoKhoan = new TreeMap<>();

        for (ChiTietBaoCaoThu dong : chiTiet) {
            cacKhoan.putIfAbsent(dong.khoanPhiId(),
                    new KhoanBaoCaoThu(dong.khoanPhiId(), dong.tenKhoan()));
            tienTheoPhieu.computeIfAbsent(dong.phieuThuId(),
                    id -> new TreeMap<>()).merge(dong.khoanPhiId(),
                    dong.soTien(), BigDecimal::add);
            thongTinPhieu.putIfAbsent(dong.phieuThuId(), dong);
            tongTheoKhoan.merge(dong.khoanPhiId(), dong.soTien(),
                    BigDecimal::add);
        }

        List<DongBaoCaoThu> cacPhieu = new ArrayList<>();
        BigDecimal tongTatCa = BigDecimal.ZERO;
        int stt = 1;
        for (Map.Entry<Integer, ChiTietBaoCaoThu> entry
                : thongTinPhieu.entrySet()) {
            ChiTietBaoCaoThu thongTin = entry.getValue();
            BigDecimal tongPhieu = thongTin.tongPhieu();
            tongTatCa = tongTatCa.add(tongPhieu);
            cacPhieu.add(new DongBaoCaoThu(stt++, thongTin.soBienLai(),
                    thongTin.maCanHo(), thongTin.tenChuHo(),
                    Map.copyOf(tienTheoPhieu.get(entry.getKey())),
                    tongPhieu, thongTin.thoiDiem()));
        }
        List<KhoanBaoCaoThu> danhSachKhoan = cacKhoan.values().stream()
                .sorted(Comparator.comparing(KhoanBaoCaoThu::ten,
                        String.CASE_INSENSITIVE_ORDER)).toList();
        return new BaoCaoThu(thang, danhSachKhoan, List.copyOf(cacPhieu),
                Map.copyOf(tongTheoKhoan), tongTatCa);
    }
}
