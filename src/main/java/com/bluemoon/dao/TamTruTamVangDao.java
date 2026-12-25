package com.bluemoon.dao;

import com.bluemoon.model.DotCuTru;
import com.bluemoon.model.LoaiCuTru;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TamTruTamVang;
import com.bluemoon.model.TamTruTamVang.NguoiTrongHo;
import com.bluemoon.model.YeuCauKhaiBao;
import java.time.LocalDate;
import java.util.List;

/** Giao diện truy cập dữ liệu tạm trú, tạm vắng. */
public interface TamTruTamVangDao {

    /** Câu báo khi đợt mới chồng ngày với đợt đã có (giả định 11). */
    String LOI_CHONG_NGAY = "Đợt này trùng ngày với một đợt tạm trú hoặc tạm "
            + "vắng đã có của nhân khẩu.";

    /** Lấy danh sách nhân khẩu đang ở trong hộ. */
    List<NguoiTrongHo> layNguoiTrongHo(int hoId);

    /** Lấy danh sách khai báo tạm trú, tạm vắng theo hộ. */
    List<TamTruTamVang> layDanhSachTheoHo(int hoId);

    /** Mọi đợt của tòa nhà, kể cả của người và hộ đã chuyển đi. */
    List<DotCuTru> layTatCa();

    /**
     * Lấy loại cư trú của nhân khẩu đang ở.
     *
     * @param nhanKhauId định danh nhân khẩu
     * @return loại cư trú, {@code null} nếu không có nhân khẩu đang ở này
     */
    LoaiCuTru layLoaiCuTru(int nhanKhauId);

    /**
     * Ngày sinh của nhân khẩu, để chặn đợt bắt đầu trước khi người đó sinh.
     *
     * @param nhanKhauId định danh nhân khẩu
     * @return ngày sinh, {@code null} nếu không có nhân khẩu này
     */
    LocalDate layNgaySinh(int nhanKhauId);

    /**
     * Kiểm tra nhân khẩu đã có đợt nào chồng lên khoảng ngày cho trước.
     *
     * @param nhanKhauId định danh nhân khẩu
     * @param tuNgay ngày bắt đầu đợt mới
     * @param denNgay ngày kết thúc đợt mới
     * @return {@code true} nếu có đợt chồng ngày
     */
    boolean coDotChongNgay(int nhanKhauId, LocalDate tuNgay,
            LocalDate denNgay);

    /**
     * Thêm khai báo và nhật ký trong cùng một giao dịch. Giao dịch khóa dòng
     * nhân khẩu rồi kiểm tra lại chồng ngày, nên hai máy cùng lưu một lúc
     * cũng không tạo được hai đợt chồng nhau.
     */
    int themKhaiBao(YeuCauKhaiBao yc, NguoiDung nguoiDung);

    /** Câu báo khi ghi tạm trú cho người thường trú. */
    String LOI_THUONG_TRU =
            "Người thường trú chỉ được khai báo tạm vắng.";

    /** Câu báo khi ghi tạm vắng cho người tạm trú. */
    String LOI_TAM_TRU =
            "Người tạm trú chỉ được khai báo tạm trú.";

    /** Câu báo khi số giấy đã dùng cho đợt khác. */
    String LOI_TRUNG_SO_GIAY = "Số giấy %s đã dùng cho một đợt khác.";

    /**
     * Sửa một đợt của người đang ở, đính chính dòng lịch sử biến động của
     * đợt và ghi nhật ký {@code SUA_TAM_TRU_TAM_VANG} trong cùng giao dịch
     * (US-031, giả định 60). Người của đợt giữ nguyên:
     * {@code yc.nhanKhauId()} bị bỏ qua.
     *
     * @param dotId đợt cần sửa
     * @param yc thông tin mới
     * @param nguoiDung người thực hiện
     * @return {@code false} khi không có gì đổi; không ghi gì
     * @throws IllegalArgumentException khi không sửa được: người đã chuyển
     *         đi, chồng ngày, sai loại cư trú, trùng số giấy
     */
    boolean suaKhaiBao(int dotId, YeuCauKhaiBao yc, NguoiDung nguoiDung);
}
