package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.Test;

/** Biểu đồ tự vẽ, nút có lời nhắc khi tắt và màu của phần tô. */
class BieuDoVeTest {

    private static final double SAI_SO = 1e-6;

    private static MocBieuDo moc(String ten, Double so) {
        return new MocBieuDo(ten, ten, Arrays.asList(so), "",
                new VungMoc(ten, null, ""));
    }

    /** Đường cộng dồn không uốn ra ngoài hai giá trị ở hai đầu đoạn. */
    @Test
    void duongKhongVuotGiaTriHaiDau() {
        double[] x = {0, 1, 2, 8, 9, 20, 21};
        double[] y = {0, 5, 5, 6, 40, 41, 41};
        double[] m = BieuDoDuong.doDoc(x, y);
        for (int i = 0; i < x.length - 1; i++) {
            double h = x[i + 1] - x[i];
            for (int k = 0; k <= 50; k++) {
                double t = k / 50.0;
                double gt = (1 + 2 * t) * (1 - t) * (1 - t) * y[i]
                        + t * (1 - t) * (1 - t) * h * m[i]
                        + t * t * (3 - 2 * t) * y[i + 1]
                        + t * t * (t - 1) * h * m[i + 1];
                assertTrue(gt >= y[i] - SAI_SO && gt <= y[i + 1] + SAI_SO,
                        "đoạn " + i + ": " + gt);
            }
        }
    }

    /** Chỉ ngày có phiếu mới có chấm; đường vẫn kéo tới hôm nay. */
    @Test
    void chamChiONgayCoPhieu() throws Exception {
        GiaoDienThu.chay(() -> {
            BieuDoDuong duong = new BieuDoDuong();
            duong.datMoc(List.of(moc("1", 2.0), moc("2", 2.0),
                    moc("3", 5.0), moc("4", 5.0)), Set.of("2", "4"));
            assertEquals(List.of("1", "3"), duong.cacDiem());
            assertEquals(1, duong.soDoan());
            return null;
        });
    }

    /** Tháng chưa chốt không có số: đường ngắt, không thành 0%. */
    @Test
    void tyLeGhiMoiDiemVaBoThangChuaChot() throws Exception {
        GiaoDienThu.chay(() -> {
            BieuDoDuong duong = new BieuDoDuong();
            duong.setGhiMoiSo(true);
            duong.setDinhDang(so -> Math.round(so) + "%");
            duong.datMoc(List.of(moc("9", 82.0), moc("10", 82.0),
                    moc("11", 69.0), moc("12", null)));
            assertEquals(List.of("82%", "82%", "69%"), duong.cacChu());
            assertEquals("69%", duong.chuCuoi());
            return null;
        });
    }

    /** Nhãn phần trăm đứng ngoài đường, dốc lên, dốc xuống, gãy khúc. */
    @Test
    void nhanPhanTramKhongBiDuongChayQua() throws Exception {
        GiaoDienThu.chay(() -> {
            double[][] cac = {{95, 90, 82, 70, 60, 40},
                {40, 60, 70, 82, 90, 95}, {100, 20, 100, 20, 100, 20},
                {90, 88, 91, 35, 89, 92}, {82, 82, 69, 100, 0, 50},
                {100, 100, 100, 100, 100, 12}};
            for (double rong : new double[] {300, 420, 600}) {
                for (double[] so : cac) {
                    BieuDoDuong duong = new BieuDoDuong();
                    duong.setGhiMoiSo(true);
                    duong.setTran(100);
                    duong.setDinhDang(s -> Math.round(s) + "%");
                    java.util.List<MocBieuDo> moc =
                            new java.util.ArrayList<>();
                    for (int i = 0; i < so.length; i++) {
                        moc.add(moc("T" + i, so[i]));
                    }
                    duong.datMoc(moc);
                    new javafx.scene.Scene(new javafx.scene.Group(duong));
                    duong.resize(rong, 200);
                    duong.layout();
                    assertEquals(0, duong.soChuBiCat(), rong + " "
                            + Arrays.toString(so));
                }
            }
            return null;
        });
    }

    @Test
    void soTrenBieuDoLuonMotChuSoLe() {
        assertEquals("1,0", BieuDoThanhNgang.so(1));
        assertEquals("2,7", BieuDoThanhNgang.so(2.6775));
    }

    /** Nút tắt thì khung nói vì sao, nút dùng được thì không nhắc. */
    @Test
    void nutTatNoiViSaoTheoDongDangChon() throws Exception {
        GiaoDienThu.chay(() -> {
            TableView<String> bang = new TableView<>(
                    FXCollections.observableArrayList("A", "B"));
            Button nut = new Button("Sửa");
            nut.disableProperty().bind(bang.getSelectionModel()
                    .selectedItemProperty().isNotEqualTo("A"));
            KhungNut khung = new KhungNut();
            khung.getChildren().add(nut);
            khung.nhacTheo(bang, dong -> dong == null ? "Chọn một dòng."
                    : dong + " chỉ xem được.");
            assertEquals("Chọn một dòng.", khung.cauDangNhac());
            assertEquals("Chọn một dòng.", nut.getAccessibleHelp());
            bang.getSelectionModel().select("B");
            assertEquals("B chỉ xem được.", khung.cauDangNhac());
            bang.getSelectionModel().select("A");
            assertEquals("", khung.cauDangNhac());
            assertTrue(khung.isPickOnBounds());
            return null;
        });
    }

    /** Nút chính có biểu tượng trước chữ, nút phụ thì không. */
    @Test
    void chiNutChinhCoBieuTuong() throws Exception {
        GiaoDienThu.chay(() -> {
            Button chinh = new Button("Thu 200.000 đ");
            chinh.getStyleClass().add("nut-chinh");
            GiaoDienChung.hinhNutChinh(chinh);
            assertNotNull(chinh.getGraphic());
            Button phu = new Button("Thu tất cả khoản còn nợ");
            GiaoDienChung.hinhNutChinh(phu);
            assertNull(phu.getGraphic());
            return null;
        });
    }

    /** Phần tô của biểu đồ nổi trên nền thường và nền khi rê chuột. */
    @Test
    void mauPhanToDuTuongPhan() {
        for (int mau : new int[] {0x315CEB, 0x0E9384}) {
            assertTrue(tuongPhan(mau, 0xFFFFFF) >= 3);
            assertTrue(tuongPhan(mau, 0xEEF3FF) >= 3);
        }
        assertTrue(tuongPhan(0xC97A2B, 0xFFFFFF) >= 3);
        assertTrue(tuongPhan(0x8A4B08, 0xFFF3DC) >= 4.5);
        assertTrue(tuongPhan(0x1B3798, 0xEAF0FF) >= 4.5);
        assertTrue(tuongPhan(0x0B6B60, 0xE3F5F2) >= 4.5);
        assertFalse(tuongPhan(0xB4C6FA, 0xFFFFFF) >= 3,
                "nền phải thu chỉ là phần nền, số ghi ở cuối thanh");
    }

    private static double tuongPhan(int a, int b) {
        double x = doSang(a);
        double y = doSang(b);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    private static double doSang(int mau) {
        double[] he = {0.2126, 0.7152, 0.0722};
        double tong = 0;
        for (int i = 0; i < he.length; i++) {
            double c = (mau >> (16 - 8 * i) & 0xFF) / 255.0;
            tong += he[i] * (c <= 0.03928 ? c / 12.92
                    : Math.pow((c + 0.055) / 1.055, 2.4));
        }
        return tong;
    }
}
