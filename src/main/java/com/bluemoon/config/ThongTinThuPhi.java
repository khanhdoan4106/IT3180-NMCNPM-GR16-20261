package com.bluemoon.config;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Nơi nộp, số tài khoản, điện thoại in cuối thông báo phí, đọc từ tệp
 * {@code config/thong-tin-thu-phi.properties} (UTF-8). Tệp không bắt buộc:
 * thiếu tệp hoặc để trống dòng nào thì không in dòng đó.
 */
public final class ThongTinThuPhi {

    /** Đường dẫn tệp, tính từ thư mục chạy ứng dụng. */
    public static final Path TEP = Path.of("config",
            "thong-tin-thu-phi.properties");

    /** Khóa trong tệp và nhãn in ra, theo thứ tự in. */
    private static final String[][] CAC_DONG = {
        {"noi_nop", "Nơi nộp"},
        {"so_tai_khoan", "Số tài khoản"},
        {"dien_thoai", "Điện thoại liên hệ"},
    };

    /** Notepad của Windows có thể ghi ký tự này ở đầu tệp UTF-8. */
    private static final String DAU_TEP_UTF8 = "\uFEFF";

    private static final System.Logger NHAT_KY =
            System.getLogger(ThongTinThuPhi.class.getName());

    private ThongTinThuPhi() {
    }

    /**
     * Các dòng cần in, vd "Nơi nộp: …".
     *
     * @param tep đường dẫn tệp
     * @return các dòng đã điền; rỗng khi thiếu tệp hoặc không đọc được
     */
    public static List<String> cacDong(Path tep) {
        List<String> ketQua = new ArrayList<>();
        if (!Files.exists(tep)) {
            return ketQua;
        }
        Properties p = new Properties();
        try {
            String chu = Files.readString(tep, StandardCharsets.UTF_8);
            p.load(new StringReader(chu.startsWith(DAU_TEP_UTF8)
                    ? chu.substring(1) : chu));
        } catch (IOException | IllegalArgumentException loi) {
            NHAT_KY.log(System.Logger.Level.WARNING,
                    "Không đọc được " + tep + ", thông báo phí không in "
                    + "phần nơi nộp", loi);
            return ketQua;
        }
        for (String[] dong : CAC_DONG) {
            String giaTri = p.getProperty(dong[0], "").strip();
            if (!giaTri.isEmpty() && !laChuGiuCho(giaTri)) {
                ketQua.add(dong[1] + ": " + giaTri);
            }
        }
        return ketQua;
    }

    /** Chữ "&lt;…&gt;" của tệp mẫu chưa thay thì coi như để trống. */
    private static boolean laChuGiuCho(String giaTri) {
        return giaTri.startsWith("<") && giaTri.endsWith(">");
    }
}
