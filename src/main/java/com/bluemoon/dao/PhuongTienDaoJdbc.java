package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhuongTien;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/** {@link PhuongTienDao} trên MySQL. Chưa cài đặt (US-024). */
public class PhuongTienDaoJdbc implements PhuongTienDao {

    private final NguonKetNoi nguonKetNoi;
    private final NhatKyDao nhatKyDao;

    /** Dùng cấu hình mặc định trong {@code config/db.properties}. */
    public PhuongTienDaoJdbc() {
        this(KetNoiCsdl::moKetNoi);
    }

    /**
     * Dùng nguồn kết nối chỉ định (test).
     *
     * @param nguonKetNoi nguồn cấp kết nối CSDL
     */
    public PhuongTienDaoJdbc(NguonKetNoi nguonKetNoi) {
        this.nguonKetNoi = nguonKetNoi;
        this.nhatKyDao = new NhatKyDaoJdbc(nguonKetNoi);
    }

    @Override
    public List<PhuongTien> timKiem(String tuKhoa) {
        throw new UnsupportedOperationException("Chưa làm: AC-101, AC-105");
    }

    @Override
    public Optional<PhuongTien> timDangGuiTheoBienSo(String bienSo) {
        throw new UnsupportedOperationException("Chưa làm: AC-102");
    }

    @Override
    public int them(PhuongTien xe, NguoiDung nguoiDung) {
        throw new UnsupportedOperationException("Chưa làm: AC-101, AC-109");
    }

    @Override
    public void capNhat(PhuongTien xe, NguoiDung nguoiDung) {
        throw new UnsupportedOperationException("Chưa làm: AC-104, AC-109");
    }

    @Override
    public void ngungGui(int id, LocalDate ngayNgung, NguoiDung nguoiDung) {
        throw new UnsupportedOperationException("Chưa làm: AC-105, AC-109");
    }

    @Override
    public List<PhuongTien> danhSachTinhPhi(YearMonth thang) {
        throw new UnsupportedOperationException("Chưa làm: AC-106");
    }
}
