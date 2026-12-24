package com.bluemoon.controller;

import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.LoiPhieuChuaRo;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.util.LoiDuoiO;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;

/**
 * Câu báo của màn Thu phí. Đang thu tiền thì nói trước tiên phiếu đã lưu,
 * chưa lưu hay chưa rõ, rồi mới nói cần làm gì; không nhắc tên phần mềm máy
 * chủ hay tệp cấu hình vì người thu không tự xử lý được.
 */
final class CauBaoThuPhi {

    private static final String GOI_NGUOI =
            "vẫn không được thì gọi người phụ trách máy.";

    /** Câu báo dưới ô chọn hộ. */
    static final String CHUA_CHON_HO = "Vui lòng chọn hộ gia đình.";

    private CauBaoThuPhi() {
    }

    /**
     * Câu báo khi bấm lưu phiếu mà không xong.
     *
     * @param loi lỗi bắt được
     * @return câu báo, mở đầu bằng tình trạng của phiếu
     */
    static String khiLuu(RuntimeException loi) {
        if (loi instanceof LoiPhieuChuaRo chuaRo) {
            return "Chưa rõ phiếu " + PhieuThuService.moTa(chuaRo.phieu())
                    + " đã lưu hay chưa, vì mất kết nối đúng lúc lưu. Đừng "
                    + "thu tiền lần nữa. Chờ một lát rồi bấm lưu lại: phần "
                    + "mềm kiểm phiếu này trước, không ghi trùng; "
                    + GOI_NGUOI;
        }
        if (loi instanceof LoiCsdl) {
            return "Phiếu chưa lưu, vì không kết nối được với máy chủ dữ "
                    + "liệu. Nội dung đã nhập còn nguyên; chờ một lát rồi "
                    + "bấm lưu lại, " + GOI_NGUOI;
        }
        return "Phiếu chưa lưu. " + loi.getMessage();
    }

    /**
     * Câu báo khi chỉ đọc dữ liệu hoặc in, không đụng tới việc lưu phiếu.
     *
     * @param loi lỗi bắt được
     * @return câu báo
     */
    static String khiDoc(RuntimeException loi) {
        String cau = loi instanceof LoiCsdl ? "Không đọc được dữ liệu, vì "
                + "không kết nối được với máy chủ dữ liệu. Chờ một lát rồi "
                + "thử lại, " + GOI_NGUOI : loi.getMessage();
        // Còn phiếu chưa rõ thì câu dặn không thu lại phải ở trước.
        String nhac = nhacPhieuChuaRo();
        return nhac == null ? cau : nhac + " " + cau;
    }

    /**
     * Báo dưới mọi ô sai của phiếu trước khi lưu: chưa chọn hộ, tiền quỹ
     * sai, có thu tiền mà chưa chọn hình thức. Con trỏ về ô sai đầu tiên.
     *
     * @param oHo ô chọn hộ
     * @param oQuySai ô tiền quỹ sai và câu báo của ô, theo thứ tự trên form
     * @param oHinhThuc ô hình thức thanh toán
     * @param tong tổng tiền của phiếu
     * @param cuon vùng cuộn chứa form
     * @return {@code true} khi có ô sai, chưa lưu được
     */
    static boolean baoOSai(ComboBox<?> oHo, Map<TextField, String> oQuySai,
            ComboBox<HinhThucThanhToan> oHinhThuc, BigDecimal tong,
            ScrollPane cuon) {
        Map<Control, String> cau = new LinkedHashMap<>();
        if (oHo.getValue() == null) {
            cau.put(oHo, CHUA_CHON_HO);
        }
        cau.putAll(oQuySai);
        if (tong.signum() > 0 && oHinhThuc.getValue() == null) {
            cau.put(oHinhThuc, PhieuThuService.LOI_THIEU_HINH_THUC);
        }
        Map<Control, Control> cacO = new LinkedHashMap<>();
        cau.keySet().forEach(o -> cacO.put(o, o));
        return LoiDuoiO.hienCacO(cacO, cau::get, cuon);
    }

    /**
     * Hộ ghi cạnh tổng tiền ở khung xác nhận, để đọc lại trước khi lưu.
     *
     * @param maCanHo mã căn hộ, {@code null} khi chưa chọn hộ
     * @param tenChuHo tên chủ hộ, có thể {@code null}
     * @return vd "Hộ A0101 – Đặng Văn Khoa"
     */
    static String nhanHo(String maCanHo, String tenChuHo) {
        return maCanHo == null ? "Chưa chọn hộ" : "Hộ " + maCanHo
                + (tenChuHo == null ? "" : " – " + tenChuHo);
    }

    /**
     * Câu nhắc khi đổi hộ hoặc rời màn mà còn phiếu chưa rõ.
     *
     * @return câu nhắc, {@code null} khi không có phiếu nào chưa rõ
     */
    static String nhacPhieuChuaRo() {
        return PhieuThuService.phieuChuaRo().map(CauBaoThuPhi::nhac)
                .orElse(null);
    }

    static String nhac(PhieuChuaRo phieu) {
        return "Phiếu " + PhieuThuService.moTa(phieu)
                + " chưa rõ đã lưu hay chưa. Đừng thu tiền lần nữa. Mở màn "
                + "Phiếu thu, tìm số " + phieu.phieu().soBienLai()
                + " để kiểm trước.";
    }

    /**
     * Câu thêm khi phiếu lần trước đã lưu mà form đang nhập là phiếu khác.
     *
     * @param maCanHo hộ của form đang nhập
     * @return câu báo
     */
    static String formConLai(String maCanHo) {
        return " Phiếu đang nhập cho hộ " + maCanHo + " chưa lưu; nếu là "
                + "lần thu khác thì bấm lưu lại.";
    }
}
