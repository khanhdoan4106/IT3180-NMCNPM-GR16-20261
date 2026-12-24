package com.bluemoon.service;

import com.bluemoon.dao.BaoCaoThuDao;
import com.bluemoon.model.BaoCaoThu;
import com.bluemoon.model.ChiTietBaoCaoThu;
import com.bluemoon.model.DoiChieuQuy;
import com.bluemoon.model.DongBaoCaoThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.KhoanBaoCaoThu;
import com.bluemoon.model.MucThuHoBaoCao;
import com.bluemoon.util.ManHinh;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Nghiệp vụ lập báo cáo thu theo tháng, tách mục thu hộ (US-018, AC-118). */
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
     * Tổng hợp các phiếu thu chưa hủy thành hai phần: thu của chung cư và
     * mục thu hộ tách riêng.
     *
     * @param thang tháng báo cáo
     * @return báo cáo thu; {@link BaoCaoThu#coDuLieu()} là {@code false}
     *         khi tháng không có dữ liệu nào
     * @throws LoiKhongCoQuyen khi người dùng không được xem báo cáo thu
     */
    public BaoCaoThu taoBaoCao(YearMonth thang) {
        PhanQuyen.yeuCau(ManHinh.BAO_CAO_THU);
        if (thang == null) {
            throw new IllegalArgumentException("Vui lòng chọn tháng báo cáo.");
        }
        List<ChiTietBaoCaoThu> chiTiet =
                baoCaoThuDao.layDuLieuTheoThang(thang);
        List<ChiTietBaoCaoThu> dongChungCu = new ArrayList<>();
        List<ChiTietBaoCaoThu> dongThuHo = new ArrayList<>();
        for (ChiTietBaoCaoThu dong : chiTiet) {
            if (dong.laThuHo()) {
                dongThuHo.add(dong);
            } else {
                dongChungCu.add(dong);
            }
        }
        KetQuaNhom chungCu = tongHopNhom(dongChungCu);
        KetQuaNhom thuHo = tongHopNhom(dongThuHo);
        MucThuHoBaoCao mucThuHo = new MucThuHoBaoCao(
                thuHo.cacKhoan(), thuHo.cacPhieu(),
                thuHo.tongTheoKhoan(), thuHo.tongTien());
        return new BaoCaoThu(thang, chungCu.cacKhoan(), chungCu.cacPhieu(),
                chungCu.tongTheoKhoan(), chungCu.tongTien(), mucThuHo,
                doiChieuQuy(chiTiet, thuHo.tongTien()));
    }

    /**
     * Tháng mở sẵn: tháng này, tháng này chưa thu gì thì tháng gần nhất có
     * phiếu còn hiệu lực (giả định 91).
     *
     * @param hienTai tháng hiện tại
     * @return tháng nên xem trước
     * @throws LoiKhongCoQuyen khi người dùng không được xem báo cáo thu
     */
    public YearMonth thangMoSan(YearMonth hienTai) {
        PhanQuyen.yeuCau(ManHinh.BAO_CAO_THU);
        return baoCaoThuDao.thangGanNhatCoThu(hienTai).orElse(hienTai);
    }

    /**
     * Các tháng chọn được trên màn Báo cáo thu: mọi tháng đã có phiếu thu
     * và luôn có tháng hiện tại, kể cả khi chưa có phiếu nào.
     *
     * @param hienTai tháng hiện tại
     * @return các tháng, mới nhất trước
     * @throws LoiKhongCoQuyen khi người dùng không được xem báo cáo thu
     */
    public List<YearMonth> cacThangChonDuoc(YearMonth hienTai) {
        PhanQuyen.yeuCau(ManHinh.BAO_CAO_THU);
        TreeSet<YearMonth> cacThang =
                new TreeSet<>(Comparator.reverseOrder());
        cacThang.add(hienTai);
        cacThang.addAll(baoCaoThuDao.cacThangCoPhieuThu());
        return List.copyOf(cacThang);
    }

    /**
     * Cộng tổng tiền của từng phiếu theo hình thức thanh toán. Lấy tổng ghi
     * trên phiếu, không cộng lại từng khoản, để so được với hai mục thu.
     */
    private static DoiChieuQuy doiChieuQuy(List<ChiTietBaoCaoThu> chiTiet,
            BigDecimal tongThuHo) {
        Map<HinhThucThanhToan, BigDecimal> daNhan =
                new EnumMap<>(HinhThucThanhToan.class);
        Set<Integer> daCong = new HashSet<>();
        for (ChiTietBaoCaoThu dong : chiTiet) {
            // Phiếu 0 đ không có hình thức thanh toán.
            if (dong.hinhThuc() != null && daCong.add(dong.phieuThuId())) {
                daNhan.merge(dong.hinhThuc(), dong.tongPhieu(),
                        BigDecimal::add);
            }
        }
        return new DoiChieuQuy(
                daNhan.getOrDefault(HinhThucThanhToan.TIEN_MAT,
                        BigDecimal.ZERO),
                daNhan.getOrDefault(HinhThucThanhToan.CHUYEN_KHOAN,
                        BigDecimal.ZERO),
                tongThuHo);
    }

    private static KetQuaNhom tongHopNhom(List<ChiTietBaoCaoThu> chiTiet) {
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
            Map<Integer, BigDecimal> tienKhoan =
                    tienTheoPhieu.get(entry.getKey());
            BigDecimal tongPhieu = tienKhoan.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            tongTatCa = tongTatCa.add(tongPhieu);
            cacPhieu.add(new DongBaoCaoThu(stt++, thongTin.soBienLai(),
                    thongTin.maCanHo(), thongTin.tenChuHo(),
                    Map.copyOf(tienKhoan), tongPhieu, thongTin.thoiDiem(),
                    thongTin.hinhThuc(), thongTin.ghiChu()));
        }
        List<KhoanBaoCaoThu> danhSachKhoan = cacKhoan.values().stream()
                .sorted(Comparator.comparing(KhoanBaoCaoThu::ten,
                        String.CASE_INSENSITIVE_ORDER)).toList();
        return new KetQuaNhom(danhSachKhoan, List.copyOf(cacPhieu),
                Map.copyOf(tongTheoKhoan), tongTatCa);
    }

    private record KetQuaNhom(
            List<KhoanBaoCaoThu> cacKhoan,
            List<DongBaoCaoThu> cacPhieu,
            Map<Integer, BigDecimal> tongTheoKhoan,
            BigDecimal tongTien) {
    }
}