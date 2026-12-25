package com.bluemoon.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.util.Callback;
import javafx.util.Duration;

/**
 * Quy tắc giao diện dùng chung (ui.md) áp cho cả một màn hình vừa nạp,
 * để không phải gọi riêng ở từng controller: bảng theo
 * {@link CotBang#chuanHoa}, lưới form ba cột theo {@link LuoiForm}.
 */
public final class GiaoDienChung {

    /** Dải số hẹp hơn mức này thì dùng chữ số nhỏ. */
    private static final double DAI_SO_HEP = 940;

    /** Lớp CSS của lưới form. */
    private static final String LOP_LUOI_FORM = "luoi-form";

    /** Khoảng thời gian coi hai lần bấm là một, tính bằng mili giây. */
    static final long CHO_GIUA_HAI_LAN = 400;

    /** Lớp CSS của nút chính, mỗi màn mỗi lúc một nút. */
    private static final String NUT_CHINH = "nut-chinh";

    private static final double CANH_HINH_NUT = 18;

    /** Biểu tượng của nút chính theo chữ đầu câu trên nút. */
    private static final Map<String, String> HINH_NUT = Map.ofEntries(
            Map.entry("Thêm ", BieuTuong.THEM),
            Map.entry("Tạo ", BieuTuong.THEM),
            Map.entry("Đăng ký ", BieuTuong.THEM),
            Map.entry("Lưu", BieuTuong.TICH),
            Map.entry("Xác nhận", BieuTuong.TICH),
            Map.entry("Đổi ", BieuTuong.TICH),
            Map.entry("Xuất ", BieuTuong.XUAT_TEP),
            Map.entry("In", BieuTuong.MAY_IN),
            Map.entry("Xem trước / In", BieuTuong.MAY_IN),
            Map.entry("Lập báo cáo", BieuTuong.BAO_CAO_THU),
            Map.entry("Chốt ", BieuTuong.CHOT_CONG_NO),
            Map.entry("Chọn tệp", BieuTuong.TAI_TEP),
            Map.entry("Nhập vào", BieuTuong.NHAP_THU_HO),
            Map.entry("Thu ", BieuTuong.THU_PHI),
            Map.entry("Mở chốt", BieuTuong.CHOT_CONG_NO),
            Map.entry("Tiếp tục", BieuTuong.TICH),
            Map.entry("Đồng ý", BieuTuong.TICH),
            Map.entry("Đăng nhập", BieuTuong.DANG_NHAP));

    /** Ngừng gõ bao lâu thì tìm trong CSDL, tính bằng mili giây. */
    static final int CHO_NGUNG_GO = 300;

    /** Khoảng cách thêm trước nút nguy hiểm, tính bằng điểm ảnh. */
    private static final double TACH_NUT_NGUY_HIEM = 16;

    /** Ô chọn đang hiện chữ gợi ý: tô màu chữ phụ, khác giá trị đã chọn. */
    private static final PseudoClass LA_GOI_Y =
            PseudoClass.getPseudoClass("goi-y");

    private GiaoDienChung() {
    }

    /**
     * Chạy {@code viec} khi nhấp đúp vào một dòng có dữ liệu của bảng, hoặc
     * nhấn Enter khi bảng có tiêu điểm và đang chọn một dòng; nhấp đúp tiêu
     * đề cột hay phần trống thì không.
     *
     * @param bang bảng
     * @param viec việc cần làm với dòng đang chọn
     */
    public static void khiNhapDupDong(TableView<?> bang, Runnable viec) {
        bang.setOnMouseClicked(suKien -> {
            if (suKien.getClickCount() != 2
                    || suKien.getButton() != MouseButton.PRIMARY) {
                return;
            }
            Node nut = suKien.getPickResult().getIntersectedNode();
            while (nut != null && !(nut instanceof TableRow<?>)) {
                nut = nut.getParent();
            }
            if (nut instanceof TableRow<?> dong && !dong.isEmpty()) {
                viec.run();
            }
        });
        bang.addEventHandler(KeyEvent.KEY_PRESSED, suKien -> {
            if (suKien.getCode() == KeyCode.ENTER
                    && bang.getSelectionModel().getSelectedItem() != null) {
                suKien.consume();
                viec.run();
            }
        });
    }

    /**
     * Chạy {@code viec} khi bấm chuột vào một dòng có dữ liệu, hoặc nhấn
     * Enter ở dòng đang chọn. Phím mũi tên chỉ đổi dòng, chưa chạy.
     *
     * @param bang bảng
     * @param viec việc cần làm với dòng được chọn
     * @param <S> kiểu dòng của bảng
     */
    public static <S> void khiChonDong(TableView<S> bang, Consumer<S> viec) {
        bang.setOnMouseClicked(suKien -> {
            Node nut = suKien.getPickResult().getIntersectedNode();
            while (nut != null && !(nut instanceof TableRow<?>)) {
                nut = nut.getParent();
            }
            if (suKien.getButton() == MouseButton.PRIMARY
                    && nut instanceof TableRow<?> dong && !dong.isEmpty()) {
                viec.accept(bang.getItems().get(dong.getIndex()));
            }
        });
        bang.addEventHandler(KeyEvent.KEY_PRESSED, suKien -> {
            S dong = bang.getSelectionModel().getSelectedItem();
            if (suKien.getCode() == KeyCode.ENTER && dong != null) {
                suKien.consume();
                viec.accept(dong);
            }
        });
    }

    /**
     * Số dòng ghi cạnh ô tìm: "14 hộ", đang lọc thì "3 trong 14 hộ".
     *
     * @param soKhop số dòng đang hiện
     * @param tong số dòng khi không gõ từ khóa
     * @param donVi đơn vị đếm, vd "hộ"
     * @return chữ hiện cho người dùng
     */
    public static String soDong(int soKhop, int tong, String donVi) {
        return (soKhop == tong ? "" : soNguyen(soKhop) + " trong ")
                + soNguyen(tong) + " " + donVi;
    }

    private static String soNguyen(int so) {
        return String.format(Locale.forLanguageTag("vi-VN"), "%,d", so);
    }

    /**
     * Chạy {@code viec} khi người dùng ngừng gõ một nhịp hoặc nhấn Enter,
     * dùng cho ô tìm đọc CSDL: không đọc lại sau từng chữ.
     *
     * @param o ô tìm kiếm
     * @param viec việc cần làm
     */
    public static void khiNgungGo(TextField o, Runnable viec) {
        PauseTransition cho = new PauseTransition(
                Duration.millis(CHO_NGUNG_GO));
        cho.setOnFinished(e -> viec.run());
        o.textProperty().addListener((ob, cu, moi) -> cho.playFromStart());
        o.setOnAction(e -> {
            cho.stop();
            viec.run();
        });
    }

    /**
     * Ô chọn dùng để lọc, có mục {@code null} mang nghĩa "tất cả".
     *
     * @param o ô chọn đã có mục {@code null}
     * @param nhanTatCa chữ của mục {@code null}
     * @param nhan chữ của một mục
     * @param <T> kiểu của mục
     */
    public static <T> void mucTatCa(ComboBox<T> o, String nhanTatCa,
            Function<T, String> nhan) {
        Callback<ListView<T>, ListCell<T>> o1 = ds -> new ListCell<>() {
            @Override
            protected void updateItem(T muc, boolean trong) {
                super.updateItem(muc, trong);
                // Mục "tất cả" cũng là null nên không xét "trong" ở nút.
                setText(muc != null ? nhan.apply(muc)
                        : trong && ds != null ? null : nhanTatCa);
            }
        };
        o.setCellFactory(o1);
        o.setButtonCell(o1.call(null));
    }

    /**
     * Nạp lại mục của ô lọc, giữ mục đang chọn. Phải chọn lại theo vị trí:
     * chỉ đặt giá trị thì ô quên vị trí, lần sau bấm mục đầu không đổi gì.
     *
     * @param o ô chọn dùng để lọc
     * @param mucDau mục "tất cả", có thể là {@code null}
     * @param cacMuc các mục còn lại
     * @param chon mục cần chọn
     * @param <T> kiểu của mục
     */
    public static <T> void napMuc(ComboBox<T> o, T mucDau, List<T> cacMuc,
            T chon) {
        List<T> muc = new ArrayList<>();
        muc.add(mucDau);
        muc.addAll(cacMuc);
        o.getItems().setAll(muc);
        o.setValue(chon);
        o.getSelectionModel().select(muc.indexOf(chon));
    }

    /**
     * Ghi số dòng của bảng trước dòng mô tả sẵn có, vd "3 người. Theo hộ
     * đang chọn ở trên."; dùng cho bảng không có ô tìm, bảng trống thì chỉ
     * còn dòng mô tả.
     *
     * @param nhan nhãn đang ghi dòng mô tả
     * @param bang bảng cần đếm
     * @param donVi đơn vị đếm, vd "hộ"
     */
    public static void ganSoDong(Label nhan, TableView<?> bang,
            String donVi) {
        String moTa = nhan.getText();
        nhan.textProperty().bind(Bindings.createStringBinding(
                () -> bang.getItems().isEmpty() ? moTa
                        : bang.getItems().size() + " " + donVi + ". " + moTa,
                bang.getItems()));
    }

    /**
     * Câu báo khi bảng trống: chưa có dữ liệu, hoặc có dữ liệu mà không
     * dòng nào khớp chữ đang tìm.
     *
     * @param tuKhoa chữ trong ô tìm kiếm
     * @param chuaCo câu báo khi không tìm gì mà bảng vẫn trống
     * @param donVi tên một dòng của bảng, vd "hộ"
     * @return câu báo
     */
    public static String cauBangTrong(String tuKhoa, String chuaCo,
            String donVi) {
        return tuKhoa == null || tuKhoa.isBlank() ? chuaCo
                : "Không tìm thấy " + donVi + " phù hợp với “" + tuKhoa.strip()
                + "”. Xóa chữ trong ô tìm kiếm để xem lại tất cả.";
    }

    /**
     * Bỏ qua lần chạy thứ hai khi bấm nút, nhấn Enter hai lần liên tiếp:
     * lần sau tới trong {@link #CHO_GIUA_HAI_LAN} ms sau khi việc trước
     * xong. Không có quy tắc này, lần hai chạy trên form vừa xóa trắng và
     * câu báo lỗi thay mất câu báo đã lưu.
     */
    private static void chongLapLai(Node nut) {
        long[] xongLuc = {0};
        nut.addEventFilter(ActionEvent.ACTION, suKien -> {
            if (laLanLap(xongLuc[0], System.currentTimeMillis())) {
                suKien.consume();
                return;
            }
            xongLuc[0] = System.currentTimeMillis();
            Platform.runLater(
                    () -> xongLuc[0] = System.currentTimeMillis());
        });
    }

    /**
     * Phím Tab trong ô nhiều dòng chuyển sang ô, nút kế tiếp như ô một
     * dòng, không chèn dấu tab vào chữ.
     *
     * @param o ô nhiều dòng
     */
    public static void tabRaKhoiO(TextArea o) {
        o.addEventFilter(KeyEvent.KEY_PRESSED, phim -> {
            if (phim.getCode() == KeyCode.TAB && !phim.isShiftDown()
                    && !phim.isControlDown()) {
                phim.consume();
                // Ctrl+Tab là phím JavaFX dành để rời ô nhiều dòng.
                o.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "",
                        KeyCode.TAB, false, true, false, false));
            }
        });
    }

    /**
     * Lần bấm này có phải lần thứ hai của một lần bấm đúp không.
     *
     * @param xongLuc lúc việc của lần bấm trước xong, 0 khi chưa bấm
     * @param luc lúc bấm, tính bằng mili giây
     * @return {@code true} khi cần bỏ qua
     */
    static boolean laLanLap(long xongLuc, long luc) {
        return luc - xongLuc < CHO_GIUA_HAI_LAN;
    }

    /**
     * Cuộn vùng cuộn về đầu, nơi đặt thông báo của màn (ui.md: thông báo
     * luôn nhìn thấy).
     *
     * @param cuon vùng cuộn của màn
     */
    public static void cuonToiDau(ScrollPane cuon) {
        cuon.setVvalue(cuon.getVmin());
    }

    /**
     * Cuộn cho một khối hiện trọn trong khung nhìn (ScrollPane không tự
     * cuộn tới ô có tiêu điểm).
     *
     * @param cuon vùng cuộn chứa khối
     * @param khoi khối cần thấy, vd ô nhập kèm câu báo lỗi
     */
    public static void cuonToi(ScrollPane cuon, Node khoi) {
        Node noiDung = cuon.getContent();
        cuon.applyCss();
        cuon.layout();
        Bounds b = noiDung.sceneToLocal(
                khoi.localToScene(khoi.getBoundsInLocal()));
        cuon.setVvalue(viTriCuon(cuon.getVvalue(),
                noiDung.getBoundsInLocal().getHeight(),
                cuon.getViewportBounds().getHeight(),
                b.getMinY(), b.getMaxY()));
    }

    /**
     * Cuộn vùng cuộn gần nhất đang chứa khối; khối không nằm trong vùng
     * cuộn nào (vd trong hộp thoại) thì không làm gì.
     *
     * @param khoi khối cần thấy, có thể {@code null}
     */
    public static void cuonToi(Node khoi) {
        Node cha = khoi;
        while (cha != null && !(cha instanceof ScrollPane)) {
            cha = cha.getParent();
        }
        if (cha instanceof ScrollPane cuon) {
            cuonToi(cuon, khoi);
        }
    }

    /**
     * Vị trí cuộn (0 đến 1) để thấy trọn đoạn từ {@code tren} tới
     * {@code duoi}; đang thấy sẵn thì giữ nguyên chỗ cuộn.
     *
     * @param dangO vị trí đang cuộn
     * @param caoNoiDung chiều cao nội dung
     * @param caoKhung chiều cao khung nhìn
     * @param tren mép trên của khối trong nội dung
     * @param duoi mép dưới của khối trong nội dung
     * @return vị trí cuộn mới
     */
    static double viTriCuon(double dangO, double caoNoiDung, double caoKhung,
            double tren, double duoi) {
        double thua = caoNoiDung - caoKhung;
        if (thua <= 0) {
            return 0;
        }
        double dinh = dangO * thua;
        if (tren < dinh) {
            dinh = tren;
        } else if (duoi > dinh + caoKhung) {
            dinh = Math.min(tren, duoi - caoKhung);
        }
        return Math.max(0, Math.min(1, dinh / thua));
    }

    /**
     * Ô chọn có chữ gợi ý: xóa lựa chọn thì hiện lại gợi ý. Ô mặc định của
     * JavaFX chỉ hiện gợi ý trước lần chọn đầu tiên.
     */
    private static <T> void giuGoiY(ComboBox<T> oChon) {
        if (oChon.isEditable() || oChon.getButtonCell() != null
                || oChon.getPromptText() == null
                || oChon.getPromptText().isEmpty()) {
            return;
        }
        oChon.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T muc, boolean trong) {
                super.updateItem(muc, trong);
                pseudoClassStateChanged(LA_GOI_Y, trong || muc == null);
                if (trong || muc == null) {
                    setText(oChon.getPromptText());
                } else {
                    setText(oChon.getConverter() == null ? muc.toString()
                            : oChon.getConverter().toString(muc));
                }
            }
        });
    }

    /** Nút không rút gọn chữ; nút nguy hiểm đứng tách khỏi nút bên cạnh. */
    private static void chuanHoaNut(Button nut) {
        nut.setMinWidth(Region.USE_PREF_SIZE);
        Node khoi = nut.getParent() instanceof KhungNut khung ? khung : nut;
        if (nut.getStyleClass().contains("nut-nguy-hiem")
                && khoi.getParent() != null
                && khoi.getParent().getChildrenUnmodifiable().indexOf(khoi)
                        > 0) {
            Insets le = new Insets(0, 0, 0, TACH_NUT_NGUY_HIEM);
            HBox.setMargin(khoi, le);
            FlowPane.setMargin(khoi, le);
        }
        hinhNutChinh(nut);
        chongLapLai(nut);
    }

    /**
     * Nút chính có biểu tượng trước chữ, nút phụ thì không; nút đổi vai
     * giữa chừng thì biểu tượng đổi theo. Nút đã có biểu tượng riêng trong
     * FXML thì giữ nguyên.
     *
     * @param nut nút của màn hình hoặc hộp thoại
     */
    static void hinhNutChinh(Button nut) {
        if (nut.getGraphic() != null) {
            return;
        }
        InvalidationListener dat = o -> nut.setGraphic(
                nut.getStyleClass().contains(NUT_CHINH)
                        ? hinhTheoChu(nut.getText()) : null);
        nut.getStyleClass().addListener(dat);
        dat.invalidated(null);
    }

    private static Node hinhTheoChu(String chu) {
        return HINH_NUT.entrySet().stream()
                .filter(e -> chu != null && chu.startsWith(e.getKey()))
                .findFirst()
                .map(e -> BieuTuong.tao(e.getValue(), CANH_HINH_NUT))
                .orElse(null);
    }

    /** Quy tắc của riêng một nút, dùng cho cả màn hình lẫn hộp thoại. */
    private static void trangTri(Node nut) {
        if (nut instanceof Label nhan) {
            DauBatBuoc.gan(nhan);
            ChiTietKyThuat.gan(nhan);
        } else if (nut instanceof PasswordField o) {
            XemMatKhau.gan(o);
        } else if (nut instanceof TextField o && o.getStyleClass()
                .contains(DinhDangTien.LOP_O_TIEN)) {
            DinhDangTien.gan(o);
        }
    }

    /**
     * Áp quy tắc của nhãn và ô nhập cho nội dung một hộp thoại dựng bằng
     * mã; {@link HopThoai#ganKieu} tự gọi.
     *
     * @param goc nội dung hộp thoại
     */
    static void apDungHopThoai(Node goc) {
        if (goc == null) {
            return;
        }
        trangTri(goc);
        if (goc instanceof ComboBox<?> oChon) {
            giuGoiY(oChon);
        } else if (goc instanceof Parent cha) {
            cha.getChildrenUnmodifiable()
                    .forEach(GiaoDienChung::apDungHopThoai);
        }
    }

    /**
     * Áp quy tắc chung cho mọi nút trong cây, kể cả nội dung khung cuộn và
     * các tab (chưa nằm trong cây con khi chưa hiện).
     *
     * @param goc nút gốc của màn hình
     */
    public static void apDung(Node goc) {
        if (goc == null) {
            return;
        }
        trangTri(goc);
        if (goc instanceof TableView<?> bang) {
            CotBang.chuanHoa(bang);
        } else if (goc instanceof Button nut) {
            chuanHoaNut(nut);
            CapNhatLuc.gan(nut);
        } else if (goc instanceof TextField) {
            chongLapLai(goc);
        } else if (goc instanceof ComboBox<?> oChon) {
            giuGoiY(oChon);
        } else if (goc instanceof GridPane luoi
                && luoi.getStyleClass().contains(LOP_LUOI_FORM)
                && luoi.getColumnConstraints().size() == LuoiForm.SO_COT_RONG) {
            LuoiForm.gan(luoi);
        }
        if (goc instanceof ScrollPane cuon) {
            apDung(cuon.getContent());
        } else if (goc instanceof TabPane cacTab) {
            // Sang tab khác thì ẩn lại mật khẩu đang xem.
            cacTab.getSelectionModel().selectedItemProperty().addListener(
                    (o, cu, moi) -> cacTab.lookupAll(".password-field")
                            .forEach(m -> XemMatKhau.an((PasswordField) m)));
            for (Tab tab : cacTab.getTabs()) {
                apDung(tab.getContent());
            }
        } else if (goc instanceof Parent cha) {
            // Chép ra: nút "Tải lại" thêm nhãn giờ vào chính hàng này.
            for (Node con : List.copyOf(cha.getChildrenUnmodifiable())) {
                apDung(con);
            }
        }
    }

    /**
     * Dải số tổng bốn ô: chỗ hẹp thì con số nhỏ lại để tiền tỷ vẫn đủ chữ
     * (kiểu {@code dai-so:gon} trong giao-dien.css).
     *
     * @param dai dải số tổng
     */
    public static void gonKhiHep(Region dai) {
        PseudoClass gon = PseudoClass.getPseudoClass("gon");
        dai.setMinWidth(0);
        dai.pseudoClassStateChanged(gon, true);
        dai.widthProperty().addListener((o, cu, moi) ->
                dai.pseudoClassStateChanged(gon,
                        moi.doubleValue() < DAI_SO_HEP));
    }
}
