package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.DongBaoCaoNhanKhau;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn báo cáo nhân khẩu tạm vắng, tạm trú bằng JDBC. */
public class BaoCaoNhanKhauDaoJdbc implements BaoCaoNhanKhauDao {

    private static final String SQL_THEO_LOAI =
            "SELECT n.ho_ten, n.ngay_sinh, n.so_cccd, n.noi_thuong_tru, "
            + "h.ma_can_ho, t.tu_ngay, t.den_ngay, t.ly_do, "
            + "t.dia_chi_tam_vang, t.so_giay "
            + "FROM tam_tru_tam_vang t "
            + "JOIN nhan_khau n ON n.id = t.nhan_khau_id "
            + "JOIN ho_gia_dinh h ON h.id = n.ho_id "
            + "WHERE t.loai = ? "
            + "AND n.trang_thai = 'DANG_O' AND h.trang_thai = 'DANG_O' "
            + "AND t.tu_ngay <= ? AND t.den_ngay >= ? "
            + "ORDER BY h.ma_can_ho, n.ho_ten";

    private final NguonKetNoi nguon;

    /** Khởi tạo với nguồn kết nối mặc định. */
    public BaoCaoNhanKhauDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /** Khởi tạo với nguồn kết nối tùy chỉnh để kiểm thử. */
    public BaoCaoNhanKhauDaoJdbc(NguonKetNoi nguon) {
        this.nguon = nguon;
    }

    @Override
    public List<DongBaoCaoNhanKhau> layDanhSachTamVang(LocalDate ngay) {
        return layTheoLoai("TAM_VANG", ngay);
    }

    @Override
    public List<DongBaoCaoNhanKhau> layDanhSachTamTru(LocalDate ngay) {
        return layTheoLoai("TAM_TRU", ngay);
    }

    private List<DongBaoCaoNhanKhau> layTheoLoai(String loai,
            LocalDate ngay) {
        List<DongBaoCaoNhanKhau> ketQua = new ArrayList<>();
        try (Connection kn = nguon.moKetNoi();
                PreparedStatement ps = kn.prepareStatement(SQL_THEO_LOAI)) {
            ps.setString(1, loai);
            ps.setDate(2, java.sql.Date.valueOf(ngay));
            ps.setDate(3, java.sql.Date.valueOf(ngay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(new DongBaoCaoNhanKhau(
                            rs.getString("ho_ten"),
                            rs.getDate("ngay_sinh").toLocalDate(),
                            rs.getString("so_cccd"),
                            rs.getString("ma_can_ho"),
                            rs.getDate("tu_ngay").toLocalDate(),
                            rs.getDate("den_ngay").toLocalDate(),
                            rs.getString("ly_do"),
                            rs.getString("dia_chi_tam_vang"),
                            rs.getString("noi_thuong_tru"),
                            rs.getString("so_giay")));
                }
            }
            return ketQua;
        } catch (SQLException loi) {
            throw LoiCsdl.tu(loi);
        }
    }
}
