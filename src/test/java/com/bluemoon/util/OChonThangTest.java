package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.App;
import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.io.InputStream;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Ô chọn tháng ở mọi màn đủ rộng cho chữ của cả 12 tháng. */
class OChonThangTest {

    private static final Map<String, String> CAC_O = Map.of(
            "bao-cao-thu", "oThang", "phieu-thu", "chonThang",
            "thong-ke-khoan-thu", "chonThang", "chot-cong-no", "cboThang",
            "thong-bao-phi", "cboThang");

    /** Viền, đệm và nút mũi tên của ô chọn, đo trên ứng dụng. */
    private static final double NGOAI_CHU = 56;

    @Test
    void duChoChoMoiThang() throws Exception {
        double can = NGOAI_CHU + thangDaiNhat();
        for (Map.Entry<String, String> o : CAC_O.entrySet()) {
            double rong = beRong(o.getKey(), o.getValue());
            assertTrue(rong >= can, o.getKey() + ": ô rộng " + rong
                    + ", cần " + can);
        }
    }

    private static double thangDaiNhat() throws Exception {
        try (InputStream tep = App.class.getResourceAsStream(
                "fonts/BeVietnamPro-Regular.ttf")) {
            Font phong = Font.createFont(Font.TRUETYPE_FONT, tep)
                    .deriveFont(16f);
            FontRenderContext ve = new FontRenderContext(null, true, true);
            DateTimeFormatter dang = DateTimeFormatter.ofPattern("MM/yyyy");
            double max = 0;
            for (int i = 0; i < 120; i++) {
                max = Math.max(max, phong.getStringBounds("Tháng "
                        + dang.format(YearMonth.of(2026, 1).plusMonths(i)),
                        ve).getWidth());
            }
            return max;
        }
    }

    private static double beRong(String man, String id) throws Exception {
        try (InputStream tep = App.class.getResourceAsStream(
                "view/" + man + ".fxml")) {
            NodeList cacO = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder().parse(tep)
                    .getElementsByTagName("ComboBox");
            for (int i = 0; i < cacO.getLength(); i++) {
                Element o = (Element) cacO.item(i);
                if (id.equals(o.getAttribute("fx:id"))) {
                    return Double.parseDouble(o.getAttribute("prefWidth"));
                }
            }
        }
        throw new AssertionError(man + " không có ô " + id);
    }
}
