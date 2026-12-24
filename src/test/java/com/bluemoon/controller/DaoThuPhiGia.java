package com.bluemoon.controller;

import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.LoiPhieuChuaRo;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.dao.TraCuuPhiDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoGiaDinh;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.KhoanNo;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDongGop;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.service.DongGopService;
import com.bluemoon.service.TraCuuPhiService;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Hai hộ, mỗi hộ nợ một khoản; giả lập đứt mạng đúng lúc lưu phiếu. */
final class DaoThuPhiGia implements PhieuThuDao, TraCuuPhiDao {

    /** Số tiền mỗi hộ đang nợ. */
    static final BigDecimal TIEN = new BigDecimal("350000");

    /** Mã quỹ duy nhất đang mở. */
    static final int QUY = 9;

    /** Các phiếu đã vào CSDL. */
    final List<PhieuThu> daLuu = new ArrayList<>();

    /** Lần lưu kế tiếp đứt mạng. */
    boolean dutMang;

    /** Hộ không còn khoản bắt buộc nào chưa đóng. */
    boolean hetNo;

    /** Khi đứt mạng, phiếu đã kịp vào CSDL. */
    boolean kipLuu;

    private int soKeTiep = 1;

    TraCuuPhiService traCuu() {
        return new TraCuuPhiService(this);
    }

    DongGopService dongGop() {
        return new DongGopService(giaDao(HoGiaDinhDao.class,
                "layDanhSachDangO", List.of(ho(1, "A0101"), ho(2, "B0202"))),
                giaDao(KhoanPhiDao.class, "layDanhSach", List.of(
                        new KhoanPhi(QUY, "Quỹ biển đảo",
                                LoaiKhoanPhi.TU_NGUYEN,
                                CachTinhPhi.KHONG_CO_DINH, null,
                                LocalDate.of(2020, 1, 1), null,
                                TrangThaiKhoanPhi.DANG_THU, null))),
                this);
    }

    private static HoGiaDinh ho(int id, String maCanHo) {
        return new HoGiaDinh(id, maCanHo, LoaiCanHo.values()[0], 1,
                new BigDecimal("50"), "Chủ hộ " + maCanHo, null, 1, null);
    }

    /** DAO chỉ trả lời một hàm; gọi hàm khác thì báo lỗi. */
    static <T> T giaDao(Class<T> lop, String tenHam, Object ketQua) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop}, (o, ham, thamSo) -> {
                    if (ham.getName().equals(tenHam)) {
                        return ketQua;
                    }
                    throw new UnsupportedOperationException(ham.getName());
                }));
    }

    @Override
    public PhieuThu lapPhieu(YeuCauLapPhieu yc, NguoiDung nguoiThu) {
        BigDecimal tong = yc.cacDong().stream().map(d -> d.soTien())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDateTime luc = LocalDateTime.now();
        PhieuThu phieu = new PhieuThu(soKeTiep, luc.getYear(), soKeTiep,
                yc.hoId(), tong, HinhThucThanhToan.TIEN_MAT, luc);
        soKeTiep++;
        if (!dutMang || kipLuu) {
            daLuu.add(phieu);
        }
        if (dutMang) {
            dutMang = false;
            throw new LoiPhieuChuaRo(new PhieuChuaRo(phieu, nguoiThu.id(),
                    yc.hoId() == 1 ? "A0101" : "B0202"), null);
        }
        return phieu;
    }

    @Override
    public Optional<PhieuThu> timPhieu(PhieuChuaRo chuaRo) {
        return daLuu.stream().filter(p -> p.id() == chuaRo.phieu().id())
                .findFirst();
    }

    @Override
    public Map<Integer, TrangThaiDongGop> dongGopCuaHo(int hoId) {
        return Map.of();
    }

    @Override
    public String huyPhieu(int phieuId, String lyDo, NguoiDung nguoiHuy,
            boolean chiPhieuCuaMinh) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<HoTraCuuPhi> layDanhSachHoTraCuu() {
        return List.of(new HoTraCuuPhi(1, "A0101", "Chủ hộ A0101", true, 1,
                1, TIEN), new HoTraCuuPhi(2, "B0202", "Chủ hộ B0202", true,
                        2, 1, TIEN));
    }

    @Override
    public List<KhoanNo> layKhoanNoTheoHo(int hoId) {
        return hetNo ? List.of() : List.of(new KhoanNo(hoId, hoId, 2026, 12, 3,
                "Phí dịch vụ", TIEN));
    }
}
