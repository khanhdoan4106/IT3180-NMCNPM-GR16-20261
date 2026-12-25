package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.KhoanPhi;
import com.bluemoon.model.LoaiKhoanPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiKhoanPhi;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.KhoanPhiService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.util.GiaoDienThu;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.Test;

/** Đơn giá kèm đơn vị ở Danh mục khoản thu (AC-016, AC-107). */
class DanhMucKhoanThuControllerTest {

    @Test
    void donGiaChiCoMotChuDong() {
        assertEquals("7.000 đ/m²", DanhMucKhoanThuController.chuDonGia(
                new BigDecimal("7000"), CachTinhPhi.THEO_DIEN_TICH));
        assertEquals("80.000 đ/xe", DanhMucKhoanThuController.chuDonGia(
                new BigDecimal("80000"), CachTinhPhi.THEO_XE_MAY));
        assertEquals("50.000 đ/hộ", DanhMucKhoanThuController.chuDonGia(
                new BigDecimal("50000"), CachTinhPhi.CO_DINH_THEO_HO));
    }

    @Test
    void khoanThuHoKhongChiSangKhungCapNhatDonGia() {
        assertTrue(DanhMucKhoanThuController.goiYThaoTac(
                khoan(CachTinhPhi.THU_HO))
                .contains("Nhập tiền điện, nước, internet"));
        assertTrue(DanhMucKhoanThuController.goiYThaoTac(
                khoan(CachTinhPhi.THEO_DIEN_TICH))
                .contains("ở phần chi tiết"));
    }

    private static KhoanPhi khoan(CachTinhPhi cach) {
        return new KhoanPhi(1, "Khoản", LoaiKhoanPhi.BAT_BUOC, cach, null,
                LocalDate.of(2026, 1, 1), null, TrangThaiKhoanPhi.DANG_THU,
                null);
    }

    /** Mở màn: khoản đã đóng ở cuối, chọn sẵn khoản đang thu đầu tiên. */
    @Test
    void khoanDangThuDungTruocVaDuocChonSan() throws Exception {
        List<KhoanPhi> ds = List.of(
                khoan(4, LoaiKhoanPhi.TU_NGUYEN, CachTinhPhi.KHONG_CO_DINH,
                        TrangThaiKhoanPhi.DA_DONG),
                khoan(3, LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THU_HO,
                        TrangThaiKhoanPhi.DANG_THU),
                khoan(2, LoaiKhoanPhi.BAT_BUOC, CachTinhPhi.THEO_DIEN_TICH,
                        TrangThaiKhoanPhi.DANG_THU),
                khoan(1, LoaiKhoanPhi.TU_NGUYEN, CachTinhPhi.KHONG_CO_DINH,
                        TrangThaiKhoanPhi.DANG_THU));
        KhoanPhiDao dao = (KhoanPhiDao) Proxy.newProxyInstance(
                KhoanPhiDao.class.getClassLoader(),
                new Class<?>[] {KhoanPhiDao.class}, (p, ham, thamSo) -> ds);
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
        try {
            GiaoDienThu.chay(() -> {
                Map<String, Object> o = GiaoDienThu.moMan(
                        "danh-muc-khoan-thu.fxml",
                        new DanhMucKhoanThuController(
                                new KhoanPhiService(dao)));
                TableView<?> bang = (TableView<?>) o.get("bangKhoanThu");
                assertEquals(List.of(2, 3, 1, 4), bang.getItems().stream()
                        .map(k -> ((KhoanPhi) k).id()).toList());
                assertEquals(0, bang.getSelectionModel()
                        .getSelectedIndex());
                assertEquals("Khoản 2",
                        ((Label) o.get("tenChiTiet")).getText());
                assertTrue(((Node) o.get("khoiDonGia")).isVisible());
                return null;
            });
        } finally {
            GiaoDienThu.chay(() -> {
                GiaoDienThu.dongHet();
                return null;
            });
        }
    }

    private static KhoanPhi khoan(int id, LoaiKhoanPhi loai,
            CachTinhPhi cach, TrangThaiKhoanPhi trangThai) {
        return new KhoanPhi(id, "Khoản " + id, loai, cach, null,
                LocalDate.of(2026, 1, 1), null, trangThai, null);
    }

    /** Ô số tiền mở ra thì bắt buộc nhập, nên nhãn phải có dấu *. */
    @Test
    void dauSaoSoTienCoDinhTheoHinhThucDongGop() throws Exception {
        KhoanPhiDao dao = (KhoanPhiDao) Proxy.newProxyInstance(
                KhoanPhiDao.class.getClassLoader(),
                new Class<?>[] {KhoanPhiDao.class},
                (p, ham, thamSo) -> List.of());
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
        String[] nhan = GiaoDienThu.chay(() -> {
            try {
                var o = GiaoDienThu.moMan("danh-muc-khoan-thu.fxml",
                        new DanhMucKhoanThuController(
                                new KhoanPhiService(dao)));
                Label dau = (Label) o.get("lblNhanDonGia");
                @SuppressWarnings("unchecked")
                var cach = (ComboBox<CachTinhPhi>) o.get("oCachTinh");
                String[] kq = new String[3];
                kq[0] = dau.getText();
                cach.setValue(CachTinhPhi.CO_DINH_THEO_HO);
                kq[1] = dau.getText();
                cach.setValue(CachTinhPhi.KHONG_CO_DINH);
                kq[2] = dau.getText();
                return kq;
            } finally {
                GiaoDienThu.dongHet();
            }
        });
        assertArrayEquals(new String[] {"Số tiền cố định (đ)",
            "Số tiền cố định (đ) *", "Số tiền cố định (đ)"}, nhan);
    }

    @Test
    void goiYDonGiaTheoKhoanDangChon() {
        assertEquals("VD: 8.000", DanhMucKhoanThuController.goiYDonGia(
                CachTinhPhi.THEO_DIEN_TICH));
        assertEquals("VD: 80.000", DanhMucKhoanThuController.goiYDonGia(
                CachTinhPhi.THEO_XE_MAY));
        assertEquals("VD: 1.300.000", DanhMucKhoanThuController.goiYDonGia(
                CachTinhPhi.THEO_O_TO));
    }
}
