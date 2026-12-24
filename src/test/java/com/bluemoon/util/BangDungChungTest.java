package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Quy tắc bảng dùng chung cho mọi màn (ui.md, mục Bảng). */
class BangDungChungTest {

    private static final String[] CAC_MAN = {"ho-gia-dinh", "nhan-khau",
        "tam-tru-tam-vang", "phuong-tien", "bao-cao-nhan-khau",
        "danh-muc-khoan-thu", "chot-cong-no", "nhap-thu-ho",
        "thong-bao-phi", "tra-cuu-phi", "thu-khoan", "phieu-thu",
        "no-dong", "bao-cao-thu"};

    /** Tiêu đề cột mà mọi màn phải cùng bề rộng khai báo. */
    private static final Set<String> CUNG_RONG = Set.of("Số CCCD",
            "Số biên lai", "Ngày thu", "Từ ngày", "Đến ngày", "Mã căn hộ");

    /** Cột tiền: căn phải cả ô lẫn tiêu đề. */
    private static final Set<String> COT_TIEN = Set.of("Số tiền",
            "Tổng tiền", "Tiền chung cư",
            "Tổng nợ", "Tổng tiền nợ", "Tiền gốc", "Đơn giá",
            "Mức thu /\nĐơn giá", "Tổng cần đóng", "Nợ tháng trước",
            "Khoản tháng", "Trong đó thu hộ");

    @Test
    void cauBangTrongPhanBietChuaCoVaKhongTimThay() {
        assertEquals("Chưa có hộ nào.",
                GiaoDienChung.cauBangTrong("  ", "Chưa có hộ nào.", "hộ"));
        assertEquals("Chưa có hộ nào.",
                GiaoDienChung.cauBangTrong(null, "Chưa có hộ nào.", "hộ"));
        assertEquals("Không tìm thấy hộ nào khớp với “A99”. Xóa chữ trong ô "
                + "tìm kiếm để xem lại tất cả.",
                GiaoDienChung.cauBangTrong(" A99 ", "Chưa có hộ nào.",
                        "hộ"));
    }

    @Test
    void napLaiGiuChoDangCuonLocThiVeDau() {
        assertEquals(12, CotBang.dongDauSauNap(200, 200, 12));
        assertEquals(12, CotBang.dongDauSauNap(200, 201, 12));
        assertEquals(0, CotBang.dongDauSauNap(200, 14, 12));
        assertEquals(1, CotBang.dongDauSauNap(3, 2, 2));
        assertEquals(0, CotBang.dongDauSauNap(0, 0, 0));
    }

    @Test
    void cotCungLoaiCungRongGiuaCacMan() throws Exception {
        Map<String, String> rong = new HashMap<>();
        for (String man : CAC_MAN) {
            for (Element cot : cacCot(man)) {
                String ten = cot.getAttribute("text");
                if (CUNG_RONG.contains(ten)) {
                    String w = cot.getAttribute("prefWidth");
                    String cu = rong.putIfAbsent(ten, w);
                    assertEquals(cu == null ? w : cu, w, man + ": " + ten);
                }
            }
        }
        assertEquals(CUNG_RONG, rong.keySet());
    }

    /** "28/02/2027" dài 99 px, ngày dài nhất 103,5 px, đệm ô 12 px. */
    @Test
    void cotNgayDuChoNgayDaiNhat() throws Exception {
        for (String man : CAC_MAN) {
            for (Element cot : cacCot(man)) {
                String ten = cot.getAttribute("text");
                if ("Từ ngày".equals(ten) || "Đến ngày".equals(ten)) {
                    assertEquals("122", cot.getAttribute("prefWidth"),
                            man + ": " + ten);
                }
            }
        }
    }

    /** "444.444.444 đ" dài 125,7 px, đệm ô 12 px. */
    @Test
    void cotTienDuChoHangTramTrieu() throws Exception {
        for (String man : CAC_MAN) {
            for (Element cot : cacCot(man)) {
                String ten = cot.getAttribute("text");
                if (COT_TIEN.contains(ten) && !ten.contains("ơn giá")) {
                    assertTrue(Double.parseDouble(cot.getAttribute(
                            "prefWidth")) >= 142, man + ": " + ten);
                }
            }
        }
    }

    @Test
    void cotTienCanPhai() throws Exception {
        for (String man : CAC_MAN) {
            for (Element cot : cacCot(man)) {
                String ten = cot.getAttribute("text");
                if (COT_TIEN.contains(ten)) {
                    assertTrue(cot.getAttribute("styleClass")
                            .contains("cot-so"), man + ": " + ten);
                }
            }
        }
    }

    /** Cột tiền không gồm thu hộ nên không được ghi "Tổng tiền". */
    @Test
    void baoCaoThuGhiRoTienChungCuVaNoiCoTienThuHo() throws Exception {
        assertTrue(Arrays.stream(cacCot("bao-cao-thu")).anyMatch(c ->
                "Tiền chung cư".equals(c.getAttribute("text"))));
        try (InputStream tep = BangDungChungTest.class.getResourceAsStream(
                "/com/bluemoon/view/bao-cao-thu.fxml")) {
            String man = new String(tep.readAllBytes(),
                    StandardCharsets.UTF_8);
            assertFalse(man.contains("text=\"Tổng tiền\""));
            assertTrue(man.contains("Tiền thu hộ nằm ở mục “Thu hộ” "
                    + "trong tệp Excel."));
        }
    }

    private static Element[] cacCot(String man) throws Exception {
        try (InputStream tep = BangDungChungTest.class.getResourceAsStream(
                "/com/bluemoon/view/" + man + ".fxml")) {
            NodeList cot = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder().parse(tep)
                    .getElementsByTagName("TableColumn");
            assertTrue(cot.getLength() > 0, man);
            Element[] ds = new Element[cot.getLength()];
            for (int i = 0; i < ds.length; i++) {
                ds[i] = (Element) cot.item(i);
            }
            return ds;
        }
    }

    @Test
    void oTrongGhiGachNgang() {
        assertEquals("–", CotBang.chuTrongO(null));
        assertEquals("–", CotBang.chuTrongO("  "));
        assertEquals("0", CotBang.chuTrongO(0));
        assertEquals("A0601", CotBang.chuTrongO("A0601"));
    }
}
