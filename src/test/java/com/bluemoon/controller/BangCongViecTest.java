package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.BienLaiDao;
import com.bluemoon.dao.CuDanDao;
import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.PhaiNopDao;
import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.dao.TamTruTamVangDao;
import com.bluemoon.dao.ThongKeDao;
import com.bluemoon.dao.TraCuuPhiDao;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.CongNoConLai;
import com.bluemoon.model.DotCuTru;
import com.bluemoon.model.HoChuaDongDu;
import com.bluemoon.model.HoTraCuuPhi;
import com.bluemoon.model.LocDotCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.SoLieuCuDan;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.ThuTrongNgay;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.BienLaiService;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.CuDanService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.TamTruTamVangService;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.service.TraCuuPhiService;
import com.bluemoon.util.DieuHuong;
import com.bluemoon.util.GiaoDienThu;
import com.bluemoon.util.ManHinh;
import com.bluemoon.util.NutGiaiThich;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;
import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Trang chính theo vai trò: bảng công việc của Thủ quỹ, số cư dân. */
class BangCongViecTest {

    private Map<String, Object> o;
    private ManHinh daMo;
    private Object moSan;

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            DieuHuong.datCachMo(man -> { });
            return null;
        });
    }

    @Test
    @SuppressWarnings("unchecked")
    void thuQuyThayTienMinhThuVaHoCanThu() throws Exception {
        GiaoDienThu.chay(() -> {
            mo(VaiTro.THU_QUY, 10);
            assertFalse(hien("theHo"));
            assertFalse(hien("theNhanKhau"));
            assertTrue(hien("khungCongViec"));
            assertEquals("700.000 đ", chu("toiThuHomNay"));
            assertEquals("6/14 hộ", chu("soHoChuaDu"));
            assertEquals("Tháng 11/2026", chu("thangHoChuaDu"));
            assertTrue(((NutGiaiThich) o.get("giaiThichDaThu")).getNoiDung()
                    .endsWith("Chưa gồm tiền điện, nước, internet: 90.000 đ"));

            // Nợ lâu nhất trước, tối đa tám dòng, không có hộ hết nợ.
            TableView<HoTraCuuPhi> bang =
                    (TableView<HoTraCuuPhi>) o.get("bangCanThu");
            assertEquals(TrangChinhController.SO_HO_CAN_THU,
                    bang.getItems().size());
            assertEquals(10, bang.getItems().get(0).soThangNo());
            assertEquals("8 trong 10 hộ", chu("soHoCanThu"));

            nhanEnter(bang);
            assertEquals(ManHinh.THU_PHI, daMo);
            assertEquals(10, ((HoTraCuuPhi) moSan).hoId());

            TableView<BienLai> phieu =
                    (TableView<BienLai>) o.get("bangPhieu");
            nhanEnter(phieu);
            assertEquals(ManHinh.PHIEU_THU, daMo);
            assertEquals(3, ((BienLai) moSan).id());

            nhanPhim((Node) o.get("theConNo"));
            assertEquals(ManHinh.NO_DONG, daMo);
            assertEquals(1, moSan);
            nhanPhim((Node) o.get("theHoChuaDu"));
            assertEquals(ManHinh.THONG_KE_KHOAN_THU, daMo);
            assertEquals(YearMonth.of(2026, 11), moSan);
            return null;
        });
    }

    @Test
    void chuaCoPhieuChuaChotThiNoiRo() throws Exception {
        GiaoDienThu.chay(() -> {
            mo(VaiTro.THU_QUY, 0);
            assertEquals("0 đ", chu("toiThuHomNay"));
            assertEquals("Tiền mặt: 0 đ\nChuyển khoản: 0 đ",
                    chu("toiThuTheoHinhThuc"));
            assertEquals("–", chu("soHoChuaDu"));
            assertEquals("Chưa chốt tháng nào", chu("thangHoChuaDu"));
            return null;
        });
    }

    @Test
    void quanTriVienThaySoTamVangTamTruBamDuoc() throws Exception {
        GiaoDienThu.chay(() -> {
            mo(VaiTro.QUAN_TRI, 3);
            assertTrue(hien("theHo"));
            assertFalse(hien("khungCongViec"));
            assertFalse(hien("theToiThu"));
            Hyperlink vang = (Hyperlink) o.get("soTamVang");
            Hyperlink tru = (Hyperlink) o.get("soTamTru");
            assertEquals("1 tạm vắng,", vang.getText());
            assertEquals("1 tạm trú", tru.getText());
            tru.fire();
            assertEquals(ManHinh.TAM_TRU_TAM_VANG, daMo);
            assertEquals(LocDotCuTru.DANG_TAM_TRU, moSan);
            return null;
        });
    }

    private void mo(VaiTro vaiTro, int soHoNo) {
        PhienKiemThu.batDau(new NguoiDung(2, "a", "Người dùng", vaiTro));
        DieuHuong.datCachMo(man -> {
            daMo = man;
            moSan = DieuHuong.moSan(Object.class).orElse(null);
        });
        boolean co = soHoNo > 0;
        ThongKeDao thongKe = dao(ThongKeDao.class, ten -> switch (ten) {
            case "congNoConLai" -> new CongNoConLai(BigDecimal.TEN,
                    BigDecimal.ONE, 1);
            case "thuCuaNguoi" -> co ? new ThuTrongNgay(4,
                    new BigDecimal("450000"), new BigDecimal("250000"))
                    : new ThuTrongNgay(0, BigDecimal.ZERO, BigDecimal.ZERO);
            case "hoChuaDongDu" -> co ? Optional.of(new HoChuaDongDu(
                    YearMonth.of(2026, 11), 6, 14)) : Optional.empty();
            case "congNoTheoThang" -> List.of();
            case "tongThuHo" -> new BigDecimal(co ? "90000" : "0");
            default -> BigDecimal.ZERO;
        });
        List<HoTraCuuPhi> cacHo = IntStream.rangeClosed(0, soHoNo)
                .mapToObj(i -> new HoTraCuuPhi(i, "A" + (100 + i),
                        "Chủ hộ " + i, true, i, i,
                        BigDecimal.valueOf(i * 1000L))).toList();
        LocalDate nay = LocalDate.now();
        List<DotCuTru> cacDot = List.of(dot("TAM_VANG", nay, nay, true),
                dot("TAM_TRU", nay, nay.plusDays(30), true),
                dot("TAM_VANG", nay, nay.plusDays(30), false),
                dot("TAM_TRU", nay.minusDays(9), nay.minusDays(1), true));
        BienLai phieu = new BienLai(3, "PT-2026-00003", "A0101", "Chủ hộ",
                "TIEN_MAT", "Người nộp", "Thủ quỹ", 2, true,
                LocalDateTime.now(), BigDecimal.TEN, 0, false, null, null,
                null, List.of(), null);
        o = GiaoDienThu.moMan("trang-chinh.fxml", new TrangChinhController(
                new CuDanService(dao(CuDanDao.class,
                        ten -> new SoLieuCuDan(14, 26))),
                new ThongKeService(thongKe),
                new ChotCongNoService(dao(HoGiaDinhDao.class, ten -> null),
                        dao(KhoanPhiDao.class, ten -> null),
                        dao(PhuongTienDao.class, ten -> null),
                        dao(DotThuDao.class, ten -> List.of()),
                        dao(PhaiNopDao.class, ten -> null)),
                new TraCuuPhiService(dao(TraCuuPhiDao.class, ten -> cacHo)),
                new BienLaiService(dao(BienLaiDao.class,
                        ten -> co ? List.of(phieu) : List.of())),
                new TamTruTamVangService(dao(TamTruTamVangDao.class,
                        ten -> cacDot))));
    }

    private static DotCuTru dot(String loai, LocalDate tu, LocalDate den,
            boolean conO) {
        return new DotCuTru(new TamTruTamVang(1, 1, "Người", null, loai,
                null, tu, den, null, null), 1, "A0101", conO);
    }

    private static void nhanEnter(TableView<?> bang) {
        bang.getSelectionModel().select(0);
        bang.fireEvent(phim(KeyCode.ENTER));
    }

    private static void nhanPhim(Node the) {
        the.fireEvent(phim(KeyCode.ENTER));
    }

    private static KeyEvent phim(KeyCode ma) {
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", ma, false, false,
                false, false);
    }

    private boolean hien(String ten) {
        return ((Node) o.get(ten)).isVisible();
    }

    private String chu(String ten) {
        return ((Label) o.get(ten)).getText();
    }

    private static <T> T dao(Class<T> lop, Function<String, Object> tra) {
        return lop.cast(Proxy.newProxyInstance(lop.getClassLoader(),
                new Class<?>[] {lop},
                (p, ham, thamSo) -> tra.apply(ham.getName())));
    }
}
