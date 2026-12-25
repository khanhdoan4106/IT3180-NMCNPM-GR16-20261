package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import javafx.scene.control.TableColumn;
import org.junit.jupiter.api.Test;

/** Bấm tiêu đề cột thì xếp theo giá trị, ô trống luôn ở cuối (ui.md). */
class SoSanhOTest {

    @Test
    void tienXepTheoSoKeCaAmVaKhong() {
        kiem("-1.200.000 đ", "-50.000 đ", "0 đ", "9.000 đ", "80.000 đ",
                "120.000 đ", "999.999.999 đ", "1.000.000.000 đ");
    }

    @Test
    void ngayXepTheoNamThangNgayRoiGio() {
        kiem("31/12/2025", "01/01/2026", "15/02/2026", "02/11/2026",
                "01/01/2027");
        kiem("31/12/2025 23:59", "05/09/2026 08:30", "05/09/2026 09:00",
                "01/10/2026 07:00");
        kiem("05/09/2026 09:00:02", "05/09/2026 09:00:10",
                "05/09/2026 10:00:00");
    }

    /** Chuỗi lấy từ hàm mà màn Tra cứu phí dùng: đổi cách ghi thì báo. */
    @Test
    void hanNopLanQuaHanVanXepTheoNgay() {
        LocalDate homNay = LocalDate.of(2026, 12, 23);
        String[] o = Stream.of(LocalDate.of(2025, 12, 31),
                LocalDate.of(2026, 1, 31), LocalDate.of(2026, 10, 31),
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 31),
                LocalDate.of(2027, 1, 31))
                .map(han -> Ngay.hanNopMotDong(han, homNay))
                .toArray(String[]::new);
        assertEquals("30/11/2026 – Quá hạn", o[3]);
        assertEquals("31/12/2026", o[4]);
        kiem(o);
    }

    @Test
    void thangXepTheoNamTruoc() {
        kiem("12/2025", "01/2026", "02/2026", "11/2026", "01/2027");
    }

    @Test
    void dienTichDonGiaVaSoXeXepTheoSo() {
        kiem("9,50 m²", "68 m²", "68,50 m²", "105,25 m²");
        kiem("800 đ/m²", "7.000 đ/m²", "70.000 đ/xe", "1.200.000 đ/xe");
        kiem("6.000 đ/hộ", "50.000 đ/hộ");
        kiem("2 xe", "10 xe");
        kiem("3 tháng", "12 tháng");
        kiem("2", "10", "100");
        kiem("9%", "66%", "100%");
    }

    /** Ă, Â, Đ, Ê, Ô, Ơ, Ư là chữ riêng; so từng từ rồi mới tới từ sau. */
    @Test
    void chuXepTheoBangChuCaiTiengViet() {
        kiem("An", "Ăn", "Ân", "Bùi", "Dương", "Đặng", "Hoa Zung",
                "Hoàng An", "Hồ", "Lê An", "Lê Minh Quân", "Ngô", "Nguyễn",
                "Vũ");
        kiem("A0101", "Đặng Văn An", "Đặng Văn Ân");
        kiem("admin", "thuquy1", "thuquy2");
    }

    /** Chữ tách dấu lưu từ trước vẫn xếp cùng chỗ với chữ dựng sẵn. */
    @Test
    void chuTachDauXepNhuChuDungSan() {
        String tachDau = java.text.Normalizer.normalize("Hồ",
                java.text.Normalizer.Form.NFD);
        kiem("Hoàng", tachDau, "Lê");
    }

    @Test
    void maGiuCachXepCu() {
        kiem("A0101", "A0102", "B0101");
        kiem("PT-2026-00009", "PT-2026-00010");
        kiem("001090000001", "001190000002");
    }

    @Test
    void cotLanSoVaChuThiSoDungTruoc() {
        kiem("0 đ", "50.000 đ", "15/12/2026", "Tùy tâm");
    }

    @Test
    void oTrongLuonCuoiKhiXepTangVaGiam() {
        List<String> cot = Arrays.asList("–", "50.000 đ", null, "0 đ", "",
                "-1.000 đ");
        assertEquals(List.of("-1.000 đ", "0 đ", "50.000 đ"),
                xep(cot, false).subList(0, 3));
        assertEquals(List.of("50.000 đ", "0 đ", "-1.000 đ"),
                xep(cot, true).subList(0, 3));
    }

    @Test
    void giaTriKhongPhaiChuXepTheoKieuCuaNo() {
        SoSanhO tang = new SoSanhO(() -> false);
        assertTrue(tang.compare(2, 10) < 0);
        assertTrue(tang.compare(false, true) < 0);
        assertTrue(tang.compare(null, 1) > 0);
    }

    @Test
    void cotCuaBangXepTheoGiaTriTheoChieuDangBam() {
        TableColumn<Object, String> cot = new TableColumn<>("Số tiền");
        CotBang.xepTheoGiaTri(cot);
        assertTrue(cot.getComparator().compare("9.000 đ", "80.000 đ") < 0);
        assertTrue(cot.getComparator().compare("–", "80.000 đ") > 0);
        cot.setSortType(TableColumn.SortType.DESCENDING);
        assertTrue(cot.getComparator().compare("–", "80.000 đ") < 0);
    }

    /** Danh sách đã đúng thứ tự: đảo rồi xếp lại phải ra như cũ. */
    private static void kiem(String... dungThuTu) {
        List<String> dung = List.of(dungThuTu);
        List<String> dao = new ArrayList<>(dung);
        Collections.reverse(dao);
        assertEquals(dung, xep(dao, false));
        assertEquals(dao, xep(dung, true));
    }

    /** Xếp như TableView: xếp giảm thì đảo kết quả của bộ so sánh. */
    private static List<String> xep(List<String> cot, boolean giam) {
        Comparator<Object> soSanh = new SoSanhO(() -> giam);
        List<String> kq = new ArrayList<>(cot);
        kq.sort(giam ? (a, b) -> soSanh.compare(b, a) : soSanh);
        return kq;
    }
}
