package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.LoiCauHinh;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.Test;

class LoiCsdlTest {

    @Test
    void loiCauHinhKhongBaoThuLai() {
        for (LoaiLoiCsdl loai : List.of(LoaiLoiCsdl.THIEU_CAU_HINH,
                LoaiLoiCsdl.SAI_DANG_NHAP, LoaiLoiCsdl.KHONG_CO_QUYEN,
                LoaiLoiCsdl.CHUA_DUNG_CSDL)) {
            String cau = loai.thongDiep();
            assertFalse(cau.contains("thử lại"), cau);
            assertTrue(cau.contains("liên hệ Quản trị viên"), cau);
        }
        assertEquals("Không thể kết nối tới máy chủ dữ liệu. Vui lòng kiểm tra "
                + "kết nối mạng rồi thử lại. Nếu vẫn lỗi, vui lòng liên hệ "
                + "Quản trị viên.",
                LoaiLoiCsdl.KHONG_TOI_MAY_CHU.thongDiep());
    }

    @Test
    void chiTietCoMaLoiNhungKhongCoCauGoc() {
        LoiCsdl loi = LoiCsdl.tu(new SQLException("Access denied for user "
                + "'bluemoon'@'10.0.0.5' password=bimat "
                + "jdbc:mysql://10.0.0.5:3306/bluemoon", "28000",
                LoiCsdl.MA_SAI_DANG_NHAP));

        String chiTiet = LoiCsdl.chiTietCua("Phiếu chưa lưu. "
                + loi.getMessage()).orElseThrow();

        assertTrue(chiTiet.contains("config/db.properties"), chiTiet);
        assertTrue(chiTiet.endsWith("Mã lỗi 1045, SQLState 28000."), chiTiet);
        for (String kin : List.of("bimat", "10.0.0.5", "jdbc:", "'bluemoon'",
                "Access denied")) {
            assertFalse(chiTiet.contains(kin), chiTiet);
        }
        assertTrue(LoiCsdl.chiTietCua("Vui lòng nhập biển số.").isEmpty());
        assertTrue(LoiCsdl.chiTietCua(null).isEmpty());
    }

    @Test
    void chiBaoChuaLuuKhiDaHoanTacXong() {
        SQLException loi = LoiCsdl.chuaLuu();
        assertEquals("Không lưu được dữ liệu. Vui lòng thử lại.",
                LoiCsdl.tu(loi).getMessage());

        loi.addSuppressed(new SQLException("rollback", "08S01"));
        assertEquals(LoaiLoiCsdl.KHAC, LoiCsdl.phanLoai(loi));
    }

    @Test
    void thieuTepCauHinh() {
        assertEquals(LoaiLoiCsdl.THIEU_CAU_HINH,
                LoiCsdl.phanLoai(new LoiCauHinh("thiếu tệp", null)));
    }

    @Test
    void mayChuChuaChay() {
        // Connector/J báo "Communications link failure" với SQLState 08S01
        SQLException loi = new SQLException("link failure", "08S01", 0);
        assertEquals(LoaiLoiCsdl.KHONG_TOI_MAY_CHU, LoiCsdl.phanLoai(loi));
    }

    @Test
    void saiMatKhau() {
        SQLException loi = new SQLException("Access denied", "28000",
                LoiCsdl.MA_SAI_DANG_NHAP);
        assertEquals(LoaiLoiCsdl.SAI_DANG_NHAP, LoiCsdl.phanLoai(loi));
    }

    @Test
    void chuaCapQuyen() {
        assertEquals(LoaiLoiCsdl.KHONG_CO_QUYEN, LoiCsdl.phanLoai(
                new SQLException("denied", "42000",
                        LoiCsdl.MA_KHONG_QUYEN_CSDL)));
        assertEquals(LoaiLoiCsdl.KHONG_CO_QUYEN, LoiCsdl.phanLoai(
                new SQLException("denied", "42000",
                        LoiCsdl.MA_KHONG_QUYEN_BANG)));
    }

    @Test
    void chuaCoCsdlHoacBang() {
        assertEquals(LoaiLoiCsdl.CHUA_DUNG_CSDL, LoiCsdl.phanLoai(
                new SQLException("Unknown database", "42000",
                        LoiCsdl.MA_KHONG_CO_CSDL)));
        assertEquals(LoaiLoiCsdl.CHUA_DUNG_CSDL, LoiCsdl.phanLoai(
                new SQLException("doesn't exist", "42S02",
                        LoiCsdl.MA_KHONG_CO_BANG)));
    }

    @Test
    void loiKhac() {
        assertEquals(LoaiLoiCsdl.KHAC, LoiCsdl.phanLoai(
                new SQLException("Duplicate entry", "23000", 1062)));
        assertEquals(LoaiLoiCsdl.KHAC,
                LoiCsdl.phanLoai(new SQLException("không rõ")));
    }

    @Test
    void cauBaoTiengVietVaGiuLoiGoc() {
        SQLException goc = new SQLException("Access denied", "28000",
                LoiCsdl.MA_SAI_DANG_NHAP);
        LoiCsdl loi = LoiCsdl.tu(goc);
        assertEquals(LoaiLoiCsdl.SAI_DANG_NHAP.thongDiep(), loi.getMessage());
        assertSame(goc, loi.getCause());
    }

    @Test
    void choKhoaQuaLauThiBaoDangXuLyOMayKhac() {
        for (int ma : new int[] {LoiCsdl.MA_CHO_KHOA, LoiCsdl.MA_KHOA_CHEO}) {
            assertEquals("Dữ liệu đang được xử lý ở máy khác. Vui lòng thử "
                    + "lại sau ít giây.", LoiCsdl.tu(new SQLException("x",
                            "40001", ma)).getMessage());
        }
    }
}
