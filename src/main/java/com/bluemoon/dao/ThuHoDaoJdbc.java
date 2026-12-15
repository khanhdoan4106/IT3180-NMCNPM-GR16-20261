package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.KetQuaNhapThuHo;
import com.bluemoon.model.KhoanThuHo;
import com.bluemoon.model.NguoiDung;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;

/** {@link ThuHoDao} trên MySQL. Chưa cài đặt (US-025). */
public class ThuHoDaoJdbc implements ThuHoDao {

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;

    /** Dùng cấu hình mặc định trong {@code config/db.properties}. */
    public ThuHoDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định (test).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public ThuHoDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = new NhatKyDaoJdbc(nguonKetNoi);
    }

    @Override
    public Set<KhoaThuHo> daNhap(YearMonth ky) {
        throw new UnsupportedOperationException("Chưa làm: AC-112");
    }

    @Override
    public KetQuaNhapThuHo nhap(List<KhoanThuHo> khoan, String tenTep,
            NguoiDung nguoiDung) {
        throw new UnsupportedOperationException("Chưa làm: AC-113");
    }
}
