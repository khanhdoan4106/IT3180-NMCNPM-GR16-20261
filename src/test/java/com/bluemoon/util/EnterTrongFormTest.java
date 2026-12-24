package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Enter trong ô chữ chạy đúng nút của khung chứa ô đó (ui.md): khung có
 * nút riêng thì chạy nút đó, form chính thì chạy nút lưu ở thanh kết.
 * Đọc thẳng FXML vì CI chạy không có màn hình.
 */
class EnterTrongFormTest {

    /** Màn có form thu gọn, nút lưu ở thanh kết. */
    private static final String[] CAC_MAN = {"ho-gia-dinh.fxml",
        "nhan-khau.fxml", "tam-tru-tam-vang.fxml", "phuong-tien.fxml",
        "danh-muc-khoan-thu.fxml"};

    /** Nút phụ trợ, không phải việc chính của khung. */
    private static final List<String> NUT_PHU_TRO =
            List.of("#nhapLai", "#taiLai");

    @Test
    void enterTrongOChuChayDungNutCuaKhung() throws Exception {
        for (String tep : CAC_MAN) {
            Element goc = doc(tep);
            String nutLuu = nutLuu(goc, tep).getAttribute("onAction");
            int soO = 0;
            for (Element o : cacThe(goc, "TextField")) {
                String ten = tep + " " + o.getAttribute("fx:id");
                if (o.getAttribute("fx:id").startsWith("oTim")) {
                    assertEquals("", o.getAttribute("onAction"), ten);
                    continue;
                }
                String mongDoi = nutRieng(khungChua(o)).orElse(nutLuu);
                assertEquals(mongDoi, o.getAttribute("onAction"), ten);
                soO++;
            }
            assertTrue(soO > 0, tep);
        }
    }

    @Test
    void nutLuuOThanhKetGhiLuu() throws Exception {
        for (String tep : CAC_MAN) {
            String chu = nutLuu(doc(tep), tep).getAttribute("text");
            assertTrue(chu.startsWith("Lưu "), tep + ": " + chu);
        }
    }

    @Test
    void khungDonGiaVaTinhThuChayNutRieng() throws Exception {
        for (Element o : cacThe(doc("danh-muc-khoan-thu.fxml"),
                "TextField")) {
            switch (o.getAttribute("fx:id")) {
                case "oDonGiaMoi" -> assertEquals("#capNhatDonGia",
                        o.getAttribute("onAction"));
                case "oDienTichTinhThu" -> assertEquals("#tinhThuPhi",
                        o.getAttribute("onAction"));
                default -> { }
            }
        }
    }

    @Test
    void moManThayDanhSachFormThuGonSan() throws Exception {
        for (String tep : CAC_MAN) {
            Element goc = doc(tep);
            Element form = cacThe(goc, "VBox").stream()
                    .filter(e -> e.getAttribute("fx:id").equals("khungForm"))
                    .findFirst().orElseThrow();
            assertEquals("false", form.getAttribute("visible"), tep);
            // Danh sách đứng ngay sau form.
            Element sau = (Element) cungCap(form);
            assertEquals(1, cacThe(sau, "TableView").size(), tep);
            assertTrue(cacThe(goc, "Button").stream().anyMatch(e ->
                    e.getAttribute("onAction").equals("#moFormThem")), tep);
        }
    }

    private static Node cungCap(Node n) {
        Node sau = n.getNextSibling();
        while (!(sau instanceof Element)) {
            sau = sau.getNextSibling();
        }
        return sau;
    }

    private static Element nutLuu(Element goc, String tep) {
        // Hai thanh kết thay nhau hiện, mỗi thanh một nút chính ở cuối.
        Element luu = null;
        for (Element ket : cacThe(goc, "HBox")) {
            if (!ket.getAttribute("styleClass").equals("thanh-ket")) {
                continue;
            }
            List<Element> nut = cacThe(ket, "Button");
            assertEquals(1, nut.stream().filter(EnterTrongFormTest::laChinh)
                    .count(), tep + ": mỗi thanh kết một nút chính");
            Element cuoi = nut.get(nut.size() - 1);
            assertTrue(laChinh(cuoi), tep + ": nút chính ngoài cùng phải");
            if (ket.getAttribute("fx:id").equals("ketForm")) {
                luu = cuoi;
            }
        }
        assertEquals(2, cacThe(goc, "Button").stream()
                .filter(EnterTrongFormTest::laChinh).count(), tep);
        return luu;
    }

    private static boolean laChinh(Element nut) {
        return nut.getAttribute("styleClass").contains("nut-chinh");
    }

    private static java.util.Optional<String> nutRieng(Element khung) {
        return cacThe(khung, "Button").stream()
                .map(e -> e.getAttribute("onAction"))
                .filter(h -> !NUT_PHU_TRO.contains(h)).findFirst();
    }

    private static Element khungChua(Element o) {
        Node n = o;
        while (n instanceof Element e) {
            String lop = e.getAttribute("styleClass");
            if (lop.contains("khoi-viec") || lop.equals("phan-form")) {
                return e;
            }
            n = n.getParentNode();
        }
        throw new AssertionError(o.getAttribute("fx:id")
                + " không nằm trong khung");
    }

    private static List<Element> cacThe(Element goc, String ten) {
        NodeList ds = goc.getElementsByTagName(ten);
        List<Element> ra = new ArrayList<>();
        for (int i = 0; i < ds.getLength(); i++) {
            ra.add((Element) ds.item(i));
        }
        return ra;
    }

    private static Element doc(String tep) throws Exception {
        try (InputStream vao = EnterTrongFormTest.class
                .getResourceAsStream("/com/bluemoon/view/" + tep)) {
            return DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(vao).getDocumentElement();
        }
    }
}
