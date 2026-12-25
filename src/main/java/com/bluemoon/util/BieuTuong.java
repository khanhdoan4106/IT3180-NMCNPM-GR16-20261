package com.bluemoon.util;

import java.util.EnumMap;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/**
 * Biểu tượng vẽ bằng {@link SVGPath} (không cần thư viện ngoài), dùng cho
 * menu trái, thẻ số liệu và thanh đầu.
 *
 * <p>Đường vẽ lấy từ bộ Material Design Icons (Pictogrammers, gói
 * {@code @mdi/js} 7.4.47, giấy phép Apache 2.0), khung gốc 24×24. Màu
 * biểu tượng đặt bằng CSS qua lớp {@code bieu-tuong} ({@code -fx-fill}),
 * không viết mã màu trong code.
 */
public final class BieuTuong {

    /** Cạnh khung gốc của mọi đường vẽ. */
    private static final double KHUNG_GOC = 24;

    /** Biểu tượng mdiViewDashboardOutline. */
    public static final String TRANG_CHU =
            "M19,5V7H15V5H19M9,5V11H5V5H9M19,13V19H15V13H19M9,17V19H5"
            + "V17H9M21,3H13V9H21V3M11,3H3V13H11V3M21,11H13V21H21V11M11"
            + ",15H3V21H11V15Z";

    /** Biểu tượng mdiHomeGroup. */
    public static final String HO_GIA_DINH =
            "M17,16H15V22H12V17H8V22H5V16H3L10,10L17,16M6,2L10,6H9V9H"
            + "7V6H5V9H3V6H2L6,2M18,3L23,8H22V12H19V9H17V12H15.34L14,10"
            + ".87V8H13L18,3Z";

    /** Biểu tượng mdiAccountMultipleOutline. */
    public static final String NHAN_KHAU =
            "M13.07 10.41A5 5 0 0 0 13.07 4.59A3.39 3.39 0 0 1 15 4A3"
            + ".5 3.5 0 0 1 15 11A3.39 3.39 0 0 1 13.07 10.41M5.5 7.5A3"
            + ".5 3.5 0 1 1 9 11A3.5 3.5 0 0 1 5.5 7.5M7.5 7.5A1.5 1.5 "
            + "0 1 0 9 6A1.5 1.5 0 0 0 7.5 7.5M16 17V19H2V17S2 13 9 13 "
            + "16 17 16 17M14 17C13.86 16.22 12.67 15 9 15S4.07 16.31 4"
            + " 17M15.95 13A5.32 5.32 0 0 1 18 17V19H22V17S22 13.37 15."
            + "94 13Z";

    /** Biểu tượng mdiAccountClockOutline. */
    public static final String TAM_TRU =
            "M16,14H17.5V16.82L19.94,18.23L19.19,19.53L16,17.69V14M17"
            + ",12A5,5 0 0,0 12,17A5,5 0 0,0 17,22A5,5 0 0,0 22,17A5,5 "
            + "0 0,0 17,12M17,10A7,7 0 0,1 24,17A7,7 0 0,1 17,24C14.21,"
            + "24 11.8,22.36 10.67,20H1V17C1,14.34 6.33,13 9,13C9.6,13 "
            + "10.34,13.07 11.12,13.2C12.36,11.28 14.53,10 17,10M10,17C"
            + "10,16.3 10.1,15.62 10.29,15C9.87,14.93 9.43,14.9 9,14.9C"
            + "6.03,14.9 2.9,16.36 2.9,17V18.1H10.09C10.03,17.74 10,17."
            + "37 10,17M9,4A4,4 0 0,1 13,8A4,4 0 0,1 9,12A4,4 0 0,1 5,8"
            + "A4,4 0 0,1 9,4M9,5.9A2.1,2.1 0 0,0 6.9,8A2.1,2.1 0 0,0 9"
            + ",10.1A2.1,2.1 0 0,0 11.1,8A2.1,2.1 0 0,0 9,5.9Z";

    /** Biểu tượng mdiCarOutline. */
    public static final String PHUONG_TIEN =
            "M18.9 6C18.7 5.4 18.1 5 17.5 5H6.5C5.8 5 5.3 5.4 5.1 6L3"
            + " 12V20C3 20.5 3.5 21 4 21H5C5.6 21 6 20.5 6 20V19H18V20C"
            + "18 20.5 18.5 21 19 21H20C20.5 21 21 20.5 21 20V12L18.9 6"
            + "M6.8 7H17.1L18.2 10H5.8L6.8 7M19 17H5V12H19V17M7.5 13C8."
            + "3 13 9 13.7 9 14.5S8.3 16 7.5 16 6 15.3 6 14.5 6.7 13 7."
            + "5 13M16.5 13C17.3 13 18 13.7 18 14.5S17.3 16 16.5 16C15."
            + "7 16 15 15.3 15 14.5S15.7 13 16.5 13Z";

    /** Biểu tượng mdiMopedOutline. */
    public static final String XE_MAY =
            "M19 7C19 5.9 18.11 5 17 5H14V7H17V9.65L13.5 14H10V9H6C3."
            + "79 9 2 10.79 2 13V16H4C4 17.66 5.34 19 7 19S10 17.66 10 "
            + "16H14.5L19 10.35V7M4 14V13C4 11.9 4.9 11 6 11H8V14H4M7 1"
            + "7C6.4 17 6 16.6 6 16H8C8 16.6 7.6 17 7 17M5 6H10V8H5V6M1"
            + "9 13C17.3 13 16 14.3 16 16S17.3 19 19 19 22 17.7 22 16 2"
            + "0.7 13 19 13M19 17C18.4 17 18 16.6 18 16S18.4 15 19 15 2"
            + "0 15.4 20 16 19.6 17 19 17Z";

    /** Biểu tượng mdiHeartOutline: khoản tự nguyện. */
    public static final String TU_NGUYEN =
            "M12.1,18.55L12,18.65L11.89,18.55C7.14,14.24 4,11.39 4,8."
            + "5C4,6.5 5.5,5 7.5,5C9.04,5 10.54,6 11.07,7.36H12.93C13.4"
            + "6,6 14.96,5 16.5,5C18.5,5 20,6.5 20,8.5C20,11.39 16.86,1"
            + "4.24 12.1,18.55M16.5,3C14.76,3 13.09,3.81 12,5.08C10.91,"
            + "3.81 9.24,3 7.5,3C4.42,3 2,5.41 2,8.5C2,12.27 5.4,15.36 "
            + "10.55,20.03L12,21.35L13.45,20.03C18.6,15.36 22,12.27 22,"
            + "8.5C22,5.41 19.58,3 16.5,3Z";

    /** Biểu tượng mdiLogin. */
    public static final String DANG_NHAP =
            "M11 7L9.6 8.4L12.2 11H2V13H12.2L9.6 15.6L11 17L16 12L11 "
            + "7M20 19H12V21H20C21.1 21 22 20.1 22 19V5C22 3.9 21.1 3 2"
            + "0 3H12V5H20V19Z";

    /** Khay trống: bảng chưa có dòng nào. */
    public static final String TRONG =
            "M5 3H19C20.1 3 21 3.9 21 5V19C21 20.1 20.1 21 19 21H5C3."
            + "9 21 3 20.1 3 19V5C3 3.9 3.9 3 5 3M5 5V13H8.5L10 16H14L1"
            + "5.5 13H19V5H5M5 15V19H19V15H16.7L15.2 18H8.8L7.3 15H5Z";

    /** Biểu tượng mdiFileAccountOutline. */
    public static final String BAO_CAO_NHAN_KHAU =
            "M14 2H6C4.89 2 4 2.9 4 4V20C4 21.11 4.89 22 6 22H18C19.1"
            + "1 22 20 21.11 20 20V8L14 2M18 20H6V4H13V9H18V20M13 13C13"
            + " 14.1 12.1 15 11 15S9 14.1 9 13 9.9 11 11 11 13 11.9 13 "
            + "13M15 18V19H7V18C7 16.67 9.67 16 11 16S15 16.67 15 18Z";

    /** Biểu tượng mdiTagMultipleOutline. */
    public static final String KHOAN_THU =
            "M6.5 10C7.3 10 8 9.3 8 8.5S7.3 7 6.5 7 5 7.7 5 8.5 5.7 1"
            + "0 6.5 10M9 6L16 13L11 18L4 11V6H9M9 4H4C2.9 4 2 4.9 2 6V"
            + "11C2 11.6 2.2 12.1 2.6 12.4L9.6 19.4C9.9 19.8 10.4 20 11"
            + " 20S12.1 19.8 12.4 19.4L17.4 14.4C17.8 14 18 13.5 18 13C"
            + "18 12.4 17.8 11.9 17.4 11.6L10.4 4.6C10.1 4.2 9.6 4 9 4M"
            + "13.5 5.7L14.5 4.7L21.4 11.6C21.8 12 22 12.5 22 13S21.8 1"
            + "4.1 21.4 14.4L16 19.8L15 18.8L20.7 13L13.5 5.7Z";

    /** Biểu tượng mdiCalendarCheckOutline. */
    public static final String CHOT_CONG_NO =
            "M19 3H18V1H16V3H8V1H6V3H5C3.9 3 3 3.9 3 5V19C3 20.11 3.9"
            + " 21 5 21H19C20.11 21 21 20.11 21 19V5C21 3.9 20.11 3 19 "
            + "3M19 19H5V9H19V19M5 7V5H19V7H5M10.56 17.46L16.5 11.53L15"
            + ".43 10.47L10.56 15.34L8.45 13.23L7.39 14.29L10.56 17.46Z";

    /** Biểu tượng mdiFileImportOutline. */
    public static final String NHAP_THU_HO =
            "M14 2H6C4.89 2 4 2.9 4 4V20C4 21.11 4.89 22 6 22H18C19.1"
            + "1 22 20 21.11 20 20V8L14 2M18 20H6V4H13V9H18V20M15 11.93"
            + "V19H7.93L10.05 16.88L7.22 14.05L10.05 11.22L12.88 14.05L"
            + "15 11.93Z";

    /** Biểu tượng mdiBullhornOutline. */
    public static final String THONG_BAO =
            "M12,8H4A2,2 0 0,0 2,10V14A2,2 0 0,0 4,16H5V20A1,1 0 0,0 "
            + "6,21H8A1,1 0 0,0 9,20V16H12L17,20V4L12,8M15,15.6L13,14H4"
            + "V10H13L15,8.4V15.6M21.5,12C21.5,13.71 20.54,15.26 19,16V"
            + "8C20.53,8.75 21.5,10.3 21.5,12Z";

    /** Biểu tượng mdiCashMultiple. */
    public static final String THU_PHI =
            "M5,6H23V18H5V6M14,9A3,3 0 0,1 17,12A3,3 0 0,1 14,15A3,3 "
            + "0 0,1 11,12A3,3 0 0,1 14,9M9,8A2,2 0 0,1 7,10V14A2,2 0 0"
            + ",1 9,16H19A2,2 0 0,1 21,14V10A2,2 0 0,1 19,8H9M1,10H3V20"
            + "H19V22H1V10Z";

    /** Biểu tượng mdiReceiptTextOutline. */
    public static final String PHIEU_THU =
            "M19.5 3.5L18 2L16.5 3.5L15 2L13.5 3.5L12 2L10.5 3.5L9 2L"
            + "7.5 3.5L6 2L4.5 3.5L3 2V22L4.5 20.5L6 22L7.5 20.5L9 22L1"
            + "0.5 20.5L12 22L13.5 20.5L15 22L16.5 20.5L18 22L19.5 20.5"
            + "L21 22V2L19.5 3.5M19 19H5V5H19V19M6 15H18V17H6M6 11H18V1"
            + "3H6M6 7H18V9H6V7Z";

    /** Biểu tượng mdiAlertCircleOutline (cả hộp thoại báo lỗi). */
    public static final String NO_DONG =
            "M11,15H13V17H11V15M11,7H13V13H11V7M12,2C6.47,2 2,6.5 2,1"
            + "2A10,10 0 0,0 12,22A10,10 0 0,0 22,12A10,10 0 0,0 12,2M1"
            + "2,20A8,8 0 0,1 4,12A8,8 0 0,1 12,4A8,8 0 0,1 20,12A8,8 0"
            + " 0,1 12,20Z";

    /** Biểu tượng mdiChartBar. */
    public static final String THONG_KE =
            "M22,21H2V3H4V19H6V10H10V19H12V6H16V19H18V14H22V21Z";

    /** Biểu tượng mdiFileChartOutline. */
    public static final String BAO_CAO_THU =
            "M14 2H6C4.9 2 4 2.9 4 4V20C4 21.1 4.9 22 6 22H18C19.1 22"
            + " 20 21.1 20 20V8L14 2M18 20H6V4H13V9H18V20M9 13V19H7V13H"
            + "9M15 15V19H17V15H15M11 11V19H13V11H11Z";

    /** Biểu tượng mdiAccountCogOutline. */
    public static final String TAI_KHOAN =
            "M10 4A4 4 0 0 0 6 8A4 4 0 0 0 10 12A4 4 0 0 0 14 8A4 4 0"
            + " 0 0 10 4M10 6A2 2 0 0 1 12 8A2 2 0 0 1 10 10A2 2 0 0 1 "
            + "8 8A2 2 0 0 1 10 6M17 12C16.84 12 16.76 12.08 16.76 12.2"
            + "4L16.5 13.5C16.28 13.68 15.96 13.84 15.72 14L14.44 13.5C"
            + "14.36 13.5 14.2 13.5 14.12 13.6L13.16 15.36C13.08 15.44 "
            + "13.08 15.6 13.24 15.68L14.28 16.5V17.5L13.24 18.32C13.16"
            + " 18.4 13.08 18.56 13.16 18.64L14.12 20.4C14.2 20.5 14.36"
            + " 20.5 14.44 20.5L15.72 20C15.96 20.16 16.28 20.32 16.5 2"
            + "0.5L16.76 21.76C16.76 21.92 16.84 22 17 22H19C19.08 22 1"
            + "9.24 21.92 19.24 21.76L19.4 20.5C19.72 20.32 20.04 20.16"
            + " 20.28 20L21.5 20.5C21.64 20.5 21.8 20.5 21.8 20.4L22.84"
            + " 18.64C22.92 18.56 22.84 18.4 22.76 18.32L21.72 17.5V16."
            + "5L22.76 15.68C22.84 15.6 22.92 15.44 22.84 15.36L21.8 13"
            + ".6C21.8 13.5 21.64 13.5 21.5 13.5L20.28 14C20.04 13.84 1"
            + "9.72 13.68 19.4 13.5L19.24 12.24C19.24 12.08 19.08 12 19"
            + " 12H17M10 13C7.33 13 2 14.33 2 17V20H11.67C11.39 19.41 1"
            + "1.19 18.77 11.09 18.1H3.9V17C3.9 16.36 7.03 14.9 10 14.9"
            + "C10.43 14.9 10.87 14.94 11.3 15C11.5 14.36 11.77 13.76 1"
            + "2.12 13.21C11.34 13.08 10.6 13 10 13M18.04 15.5C18.84 15"
            + ".5 19.5 16.16 19.5 17.04C19.5 17.84 18.84 18.5 18.04 18."
            + "5C17.16 18.5 16.5 17.84 16.5 17.04C16.5 16.16 17.16 15.5"
            + " 18.04 15.5Z";

    /** Biểu tượng mdiHistory. */
    public static final String NHAT_KY =
            "M13.5,8H12V13L16.28,15.54L17,14.33L13.5,12.25V8M13,3A9,9"
            + " 0 0,0 4,12H1L4.96,16.03L9,12H6A7,7 0 0,1 13,5A7,7 0 0,1"
            + " 20,12A7,7 0 0,1 13,19C11.07,19 9.32,18.21 8.06,16.94L6."
            + "64,18.36C8.27,20 10.5,21 13,21A9,9 0 0,0 22,12A9,9 0 0,0"
            + " 13,3";

    /** Biểu tượng mdiHomeCityOutline. */
    public static final String TOA_NHA =
            "M10,2V4.26L12,5.59V4H22V19H17V21H24V2H10M7.5,5L0,10V21H1"
            + "5V10L7.5,5M14,6V6.93L15.61,8H16V6H14M18,6V8H20V6H18M7.5,"
            + "7.5L13,11V19H10V13H5V19H2V11L7.5,7.5M18,10V12H20V10H18M1"
            + "8,14V16H20V14H18Z";

    /** Biểu tượng mdiAccountGroupOutline. */
    public static final String NHOM_NGUOI =
            "M12,5A3.5,3.5 0 0,0 8.5,8.5A3.5,3.5 0 0,0 12,12A3.5,3.5 "
            + "0 0,0 15.5,8.5A3.5,3.5 0 0,0 12,5M12,7A1.5,1.5 0 0,1 13."
            + "5,8.5A1.5,1.5 0 0,1 12,10A1.5,1.5 0 0,1 10.5,8.5A1.5,1.5"
            + " 0 0,1 12,7M5.5,8A2.5,2.5 0 0,0 3,10.5C3,11.44 3.53,12.2"
            + "5 4.29,12.68C4.65,12.88 5.06,13 5.5,13C5.94,13 6.35,12.8"
            + "8 6.71,12.68C7.08,12.47 7.39,12.17 7.62,11.81C6.89,10.86"
            + " 6.5,9.7 6.5,8.5C6.5,8.41 6.5,8.31 6.5,8.22C6.2,8.08 5.8"
            + "6,8 5.5,8M18.5,8C18.14,8 17.8,8.08 17.5,8.22C17.5,8.31 1"
            + "7.5,8.41 17.5,8.5C17.5,9.7 17.11,10.86 16.38,11.81C16.5,"
            + "12 16.63,12.15 16.78,12.3C16.94,12.45 17.1,12.58 17.29,1"
            + "2.68C17.65,12.88 18.06,13 18.5,13C18.94,13 19.35,12.88 1"
            + "9.71,12.68C20.47,12.25 21,11.44 21,10.5A2.5,2.5 0 0,0 18"
            + ".5,8M12,14C9.66,14 5,15.17 5,17.5V19H19V17.5C19,15.17 14"
            + ".34,14 12,14M4.71,14.55C2.78,14.78 0,15.76 0,17.5V19H3V1"
            + "7.07C3,16.06 3.69,15.22 4.71,14.55M19.29,14.55C20.31,15."
            + "22 21,16.06 21,17.07V19H24V17.5C24,15.76 21.22,14.78 19."
            + "29,14.55M12,16C13.53,16 15.24,16.5 16.23,17H7.77C8.76,16"
            + ".5 10.47,16 12,16Z";

    /** Biểu tượng mdiCashCheck. */
    public static final String DA_THU =
            "M3 6V18H13.32C13.1 17.33 13 16.66 13 16H7C7 14.9 6.11 14"
            + " 5 14V10C6.11 10 7 9.11 7 8H17C17 9.11 17.9 10 19 10V10."
            + "06C19.67 10.06 20.34 10.18 21 10.4V6H3M12 9C10.3 9.03 9 "
            + "10.3 9 12C9 13.7 10.3 14.94 12 15C12.38 15 12.77 14.92 1"
            + "3.14 14.77C13.41 13.67 13.86 12.63 14.97 11.61C14.85 10."
            + "28 13.59 8.97 12 9M21.63 12.27L17.76 16.17L16.41 14.8L15"
            + " 16.22L17.75 19L23.03 13.68L21.63 12.27Z";

    /** Biểu tượng mdiCalendarMonthOutline. */
    public static final String LICH =
            "M7 11H9V13H7V11M21 5V19C21 20.11 20.11 21 19 21H5C3.89 2"
            + "1 3 20.1 3 19V5C3 3.9 3.9 3 5 3H6V1H8V3H16V1H18V3H19C20."
            + "11 3 21 3.9 21 5M5 7H19V5H5V7M19 19V9H5V19H19M15 13V11H1"
            + "7V13H15M11 13V11H13V13H11M7 15H9V17H7V15M15 17V15H17V17H"
            + "15M11 17V15H13V17H11Z";

    /** Biểu tượng mdiAlertOutline (băng nhắc chốt công nợ, hỏi xác nhận). */
    public static final String CANH_BAO =
            "M12 2L1 21H23M12 6L19.53 19H4.47M11 10V14H13V10M11 16V18H"
            + "13V16";

    /** Biểu tượng mdiCheckCircleOutline. */
    public static final String HOAN_THANH =
            "M12 2C6.5 2 2 6.5 2 12S6.5 22 12 22 22 17.5 22 12 17.5 2"
            + " 12 2M12 20C7.59 20 4 16.41 4 12S7.59 4 12 4 20 7.59 20 "
            + "12 16.41 20 12 20M16.59 7.58L10 14.17L7.41 11.59L6 13L10"
            + " 17L18 9L16.59 7.58Z";

    /** Dấu hỏi trong vòng tròn (mdiHelpCircleOutline): nút giải thích. */
    public static final String GIAI_THICH =
            "M11 18H13V16H11V18M12 2A10 10 0 0 0 2 12A10 10 0 0 0 12 22"
            + "A10 10 0 0 0 22 12A10 10 0 0 0 12 2M12 20C7.59 20 4 16.41"
            + " 4 12C4 7.59 7.59 4 12 4C16.41 4 20 7.59 20 12C20 16.41 1"
            + "6.41 20 12 20M12 6A4 4 0 0 0 8 10H10A2 2 0 0 1 12 8A2 2 0"
            + " 0 1 14 10C14 12 11 11.75 11 15H13C13 12.75 16 12.5 16 10"
            + "A4 4 0 0 0 12 6Z";

    /** Dấu chấm than trong vòng tròn (mdiAlertCircle): nút lưu ý. */
    public static final String LUU_Y =
            "M13 13H11V7H13M13 17H11V15H13M12 2A10 10 0 0 0 2 12A10 10 "
            + "0 0 0 12 22A10 10 0 0 0 22 12A10 10 0 0 0 12 2Z";

    /** Dấu tích (mdiCheckBold): bước đã xong. */
    public static final String TICH =
            "M9 20.42L2.79 14.21L5.62 11.38L9 14.77L18.88 4.88L21.71 7."
            + "71L9 20.42Z";

    /** Mũi tên lên trong khay (mdiTrayArrowUp): chọn, thả tệp. */
    public static final String TAI_TEP =
            "M2 12H4V17H20V12H22V17C22 18.11 21.11 19 20 19H4C2.9 19 2 "
            + "18.11 2 17V12M12 2L6.46 7.46L7.88 8.88L11 5.75V15H13V5.75"
            + "L16.13 8.88L17.55 7.45L12 2Z";

    /** Biểu tượng mdiLogout. */
    public static final String DANG_XUAT =
            "M17 7L15.59 8.41L18.17 11H8V13H18.17L15.59 15.58L17 17L2"
            + "2 12M4 5H12V3H4C2.9 3 2 3.9 2 5V19C2 20.1 2.9 21 4 21H12"
            + "V19H4V5Z";

    /** Tờ tiền (mdiCash): trả tiền mặt. */
    public static final String TIEN_MAT =
            "M3,6H21V18H3V6M12,9A3,3 0 0,1 15,12A3,3 0 0,1 12,15A3,3 0"
            + " 0,1 9,12A3,3 0 0,1 12,9M7,8A2,2 0 0,1 5,10V14A2,2 0 0,1"
            + " 7,16H17A2,2 0 0,1 19,14V10A2,2 0 0,1 17,8H7Z";

    /** Hai mũi tên ngược chiều (mdiSwapHorizontal): chuyển khoản. */
    public static final String CHUYEN_KHOAN =
            "M21,9L17,5V8H10V10H17V13M7,11L3,15L7,19V16H14V14H7V11Z";

    /** Ngôi nhà (mdiHomeOutline): thường trú. */
    public static final String NHA =
            "M12 5.69L17 10.19V18H15V12H9V18H7V10.19L12 5.69M12 3L2 12"
            + "H5V20H11V14H13V20H19V12H22L12 3Z";

    /** Mũi tên ra khỏi khung (mdiLogoutVariant): đang đi vắng. */
    public static final String DI_VANG =
            "M14.08,15.59L16.67,13H7V11H16.67L14.08,8.41L15.5,7L20.5,12"
            + "L15.5,17L14.08,15.59M19,3A2,2 0 0,1 21,5V9.67L19,7.67V5H"
            + "5V19H19V16.33L21,14.33V19A2,2 0 0,1 19,21H5C3.89,21 3,20"
            + ".1 3,19V5C3,3.89 3.89,3 5,3H19Z";

    /** Máy in (mdiPrinterOutline). */
    public static final String MAY_IN =
            "M19 8C20.66 8 22 9.34 22 11V17H18V21H6V17H2V11C2 9.34 3.34"
            + " 8 5 8H6V3H18V8H19M8 5V8H16V5H8M16 19V15H8V19H16M18 15H20"
            + "V11C20 10.45 19.55 10 19 10H5C4.45 10 4 10.45 4 11V15H6V1"
            + "3H18V15M19 11.5C19 12.05 18.55 12.5 18 12.5C17.45 12.5 17"
            + " 12.05 17 11.5C17 10.95 17.45 10.5 18 10.5C18.55 10.5 19 "
            + "10.95 19 11.5Z";

    /** Mũi tên xuống khay (mdiTrayArrowDown): xuất tệp. */
    public static final String XUAT_TEP =
            "M2 12H4V17H20V12H22V17C22 18.11 21.11 19 20 19H4C2.9 19 2 "
            + "18.11 2 17V12M12 15L17.55 9.54L16.13 8.13L13 11.25V2H11V1"
            + "1.25L7.88 8.13L6.46 9.55L12 15Z";

    /** Dấu cộng (mdiPlus): thêm mới. */
    public static final String THEM =
            "M19,13H13V19H11V13H5V11H11V5H13V11H19V13Z";

    /** Dấu chấm than không vòng (mdiExclamationThick): dấu lưu ý. */
    public static final String CHAM_THAN =
            "M10 3H14V14H10V3M10 21V17H14V21H10Z";

    /** Biểu tượng mdiEye: hiện mật khẩu. */
    static final String MAT =
            "M12 9A3 3 0 0 0 9 12A3 3 0 0 0 12 15A3 3 0 0 0 15 12A3 3 "
            + "0 0 0 12 9M12 17A5 5 0 0 1 7 12A5 5 0 0 1 12 7A5 5 0 0 "
            + "1 17 12A5 5 0 0 1 12 17M12 4.5C7 4.5 2.73 7.61 1 12C2.73"
            + " 16.39 7 19.5 12 19.5S21.27 16.39 23 12C21.27 7.61 17 4."
            + "5 12 4.5Z";

    /** Biểu tượng mdiEyeOff: ẩn mật khẩu. */
    static final String MAT_GACH =
            "M11.83 9L15 12.16C15 12.11 15 12.05 15 12A3 3 0 0 0 12 9C"
            + "11.94 9 11.89 9 11.83 9M7.53 9.8L9.08 11.35C9.03 11.56 9"
            + " 11.77 9 12A3 3 0 0 0 12 15C12.22 15 12.44 14.97 12.65 1"
            + "4.92L14.2 16.47C13.53 16.8 12.79 17 12 17A5 5 0 0 1 7 12"
            + "C7 11.21 7.2 10.47 7.53 9.8M2 4.27L4.28 6.55L4.73 7C3.08"
            + " 8.3 1.78 10 1 12C2.73 16.39 7 19.5 12 19.5C13.55 19.5 1"
            + "5.03 19.2 16.38 18.66L16.81 19.08L19.73 22L21 20.73L3.27"
            + " 3M12 7A5 5 0 0 1 17 12C17 12.64 16.87 13.26 16.64 13.82"
            + "L19.57 16.75C21.07 15.5 22.27 13.86 23 12C21.27 7.61 17 "
            + "4.5 12 4.5C10.6 4.5 9.26 4.75 8 5.2L10.17 7.35C10.74 7.1"
            + "3 11.35 7 12 7Z";

    private static final Map<ManHinh, String> THEO_MAN_HINH =
            new EnumMap<>(ManHinh.class);

    static {
        THEO_MAN_HINH.put(ManHinh.TRANG_CHINH, TRANG_CHU);
        THEO_MAN_HINH.put(ManHinh.HO_GIA_DINH, HO_GIA_DINH);
        THEO_MAN_HINH.put(ManHinh.NHAN_KHAU, NHAN_KHAU);
        THEO_MAN_HINH.put(ManHinh.TAM_TRU_TAM_VANG, TAM_TRU);
        THEO_MAN_HINH.put(ManHinh.PHUONG_TIEN, PHUONG_TIEN);
        THEO_MAN_HINH.put(ManHinh.BAO_CAO_NHAN_KHAU, BAO_CAO_NHAN_KHAU);
        THEO_MAN_HINH.put(ManHinh.DANH_MUC_KHOAN_THU, KHOAN_THU);
        THEO_MAN_HINH.put(ManHinh.CHOT_CONG_NO, CHOT_CONG_NO);
        THEO_MAN_HINH.put(ManHinh.NHAP_THU_HO, NHAP_THU_HO);
        THEO_MAN_HINH.put(ManHinh.THONG_BAO_PHI, THONG_BAO);
        THEO_MAN_HINH.put(ManHinh.THU_PHI, THU_PHI);
        THEO_MAN_HINH.put(ManHinh.PHIEU_THU, PHIEU_THU);
        THEO_MAN_HINH.put(ManHinh.NO_DONG, NO_DONG);
        THEO_MAN_HINH.put(ManHinh.THONG_KE_KHOAN_THU, THONG_KE);
        THEO_MAN_HINH.put(ManHinh.BAO_CAO_THU, BAO_CAO_THU);
        THEO_MAN_HINH.put(ManHinh.TAI_KHOAN, TAI_KHOAN);
        THEO_MAN_HINH.put(ManHinh.NHAT_KY, NHAT_KY);
    }

    private BieuTuong() {
    }

    /**
     * Đường vẽ biểu tượng của một màn hình.
     *
     * @param manHinh màn hình
     * @return đường vẽ SVG, {@code null} nếu màn chưa có biểu tượng (khi
     *         đó dùng ô viết tắt {@link VietTat})
     */
    public static String cua(ManHinh manHinh) {
        return THEO_MAN_HINH.get(manHinh);
    }

    /**
     * Tạo biểu tượng vuông cạnh {@code canh} điểm ảnh.
     *
     * @param duongVe đường vẽ SVG trong khung 24×24
     * @param canh cạnh biểu tượng (điểm ảnh)
     * @return khung chứa biểu tượng; hình vẽ có lớp CSS {@code bieu-tuong}
     */
    public static Node tao(String duongVe, double canh) {
        SVGPath hinh = new SVGPath();
        hinh.setContent(duongVe);
        hinh.getStyleClass().add("bieu-tuong");
        double tiLe = canh / KHUNG_GOC;
        hinh.setScaleX(tiLe);
        hinh.setScaleY(tiLe);
        StackPane khung = new StackPane(hinh);
        khung.setMinSize(canh, canh);
        khung.setPrefSize(canh, canh);
        khung.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return khung;
    }
}
