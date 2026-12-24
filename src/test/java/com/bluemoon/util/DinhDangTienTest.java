package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Tự thêm dấu chấm khi gõ tiền; dấu | trong chuỗi là con trỏ. */
class DinhDangTienTest {

    @Test
    void goLanLuotThiHienDauChamNgay() {
        assertEquals("5|", go("|", "5"));
        assertEquals("500|", go("|", "500"));
        assertEquals("5.000|", go("|", "5000"));
        assertEquals("500.000|", go("|", "500000"));
        assertEquals("1.250.000|", go("|", "1250000"));
        assertEquals("0|", go("|", "0"));
    }

    @Test
    void suaGiuaSoConTroKhongNhay() {
        assertEquals("1.29|5.000", go("1.2|5.000", "9"));
        assertEquals("9|1.250.000", go("|1.250.000", "9"));
        assertEquals("12|.500.000", go("1|.500.000", "2"));
    }

    @Test
    void xoaLuiVaXoaToi() {
        assertEquals("1.20|5", xoaLui("12.00|5"));
        assertEquals("|", xoaLui("5|"));
        assertEquals("50.000|", xoaLui("500.000|"));
        assertEquals("150|.000", xoaLui("1.500|.000"));
        assertEquals("10|.000", xoaToi("10|5.000"));
    }

    @Test
    void xoaTrungDauChamThiXoaChuSoBenCanh() {
        assertEquals("|500", xoaLui("1.|500"));
        assertEquals("1|00", xoaToi("1|.500"));
    }

    @Test
    void danNhanCacCachVietQuenThuoc() {
        for (String chu : new String[] {"500 000", "500.000 đ", "500.000đ",
            "500000", " 500.000 ", "500\u00A0000", "500.000 VNĐ",
            "500000 đồng"}) {
            assertEquals("500.000|", dan("|", chu), chu);
        }
        assertEquals("1.500.000|", dan("1|", "500 000"));
    }

    @Test
    void khongDoanHoSoKhongChac() {
        for (String chu : new String[] {"500k", "-500000", "10.5", "10,5",
            "500.000,50", "1.50.000", "50 5", "5tr", "1000.500", "05"}) {
            assertEquals(chu + "|", dan("|", chu));
            assertNull(SoTien.doc(chu), chu);
        }
    }

    @Test
    void goTungPhimSoLeVanLaSoLe() {
        String o = "|";
        for (String phim : "10.5".split("")) {
            o = go1(o, phim);
        }
        assertEquals("10.5|", o);
        o = "|";
        for (String phim : "-500000".split("")) {
            o = go1(o, phim);
        }
        assertEquals("-500000|", o);
        o = "|";
        for (String phim : "500000k".split("")) {
            o = go1(o, phim);
        }
        assertEquals("500.000k|", o);
        assertEquals("500.000|", xoaLui(o));
    }

    @Test
    void goTungPhimCoDauChamHayKhoangTrangVanDung() {
        for (String chu : new String[] {"1.250.000", "1 250 000"}) {
            String o = "|";
            for (String phim : chu.split("")) {
                o = go1(o, phim);
            }
            assertEquals("1.250.000|", o);
        }
    }

    @Test
    void soLuuVaoKhongDoiSoVoiGoLien() {
        for (String chu : new String[] {"0", "7", "10500", "999999999999"}) {
            String hien = go("|", chu).replace("|", "");
            assertEquals(new BigDecimal(chu), SoTien.doc(hien));
        }
        // Quá 12 chữ số vẫn bị từ chối như trước.
        assertNull(SoTien.doc(go("|", "1000000000000").replace("|", "")));
    }

    @Test
    void oTienTrongFxmlCoDanhDau() throws Exception {
        String fxml = Files.readString(Path.of("src/main/resources/com/"
                + "bluemoon/view/danh-muc-khoan-thu.fxml"));
        for (String id : new String[] {"oDonGia", "oDonGiaMoi"}) {
            assertTrue(laOTien(fxml, id), id);
        }
        assertTrue(!laOTien(fxml, "oDienTichTinhThu"));
    }

    private static boolean laOTien(String fxml, String id) {
        return Pattern.compile("fx:id=\"" + id + "\"[^>]*"
                + "styleClass=\"o-tien\"").matcher(fxml).find();
    }

    /** Gõ từng phím một. */
    private static String go(String o, String chu) {
        String kq = o;
        for (String phim : chu.split("")) {
            kq = go1(kq, phim);
        }
        return kq;
    }

    private static String go1(String o, String phim) {
        return dan(o, phim);
    }

    private static String dan(String o, String chu) {
        int c = o.indexOf('|');
        return viet(DinhDangTien.sua(o.replace("|", ""), c, c, chu, c));
    }

    private static String xoaLui(String o) {
        int c = o.indexOf('|');
        return viet(DinhDangTien.sua(o.replace("|", ""), c - 1, c, "", c));
    }

    private static String xoaToi(String o) {
        int c = o.indexOf('|');
        return viet(DinhDangTien.sua(o.replace("|", ""), c, c + 1, "", c));
    }

    private static String viet(DinhDangTien.KetQua kq) {
        return new StringBuilder(kq.chu()).insert(kq.conTro(), "|")
                .toString();
    }
}
