package com.bluemoon.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.config.NguonKetNoi;
import com.bluemoon.model.BienLai;
import com.bluemoon.model.CuDan;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.LoaiCanHo;
import com.bluemoon.model.LocCuDan;
import com.bluemoon.model.LocDotCuTru;
import com.bluemoon.model.LocNhatKy;
import com.bluemoon.model.LocPhieuThu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.NhatKy;
import com.bluemoon.model.ThaoTac;
import com.bluemoon.model.YeuCauThemHo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Lọc và tải từng phần trên MySQL thật: Nhật ký, Phiếu thu, Nhân khẩu. */
class TraCuuDayDuIT {

    private static final LocPhieuThu MOI_PHIEU =
            new LocPhieuThu(null, null, null, null);

    private final NguonKetNoi nguon = CsdlKiemThu.nguonUngDung();
    private final TraCuuNhatKyDaoJdbc nhatKy =
            new TraCuuNhatKyDaoJdbc(nguon);
    private final BienLaiDaoJdbc bienLai = new BienLaiDaoJdbc(nguon);
    private NguoiDung quanTri;
    private int hoA;

    @BeforeEach
    void datLai() throws Exception {
        CsdlKiemThu.dungLaiBang();
        quanTri = CsdlKiemThu.taoQuanTriVien(nguon);
        hoA = themHo("A0601", "Nguyễn Văn Đức", "001090000001");
    }

    private int themHo(String ma, String chuHo, String cccd) {
        return new HoGiaDinhDaoJdbc(nguon).themHoGiaDinh(new YeuCauThemHo(
                ma, LoaiCanHo.CAN_HO, 6, new BigDecimal("70.00"),
                "0912345678", LocalDate.now(), chuHo,
                LocalDate.of(1980, 1, 1), "NAM", cccd), quanTri);
    }

    private void chay(String... cacLenh) throws SQLException {
        try (Connection kn = nguon.moKetNoi();
                Statement lenh = kn.createStatement()) {
            for (String sql : cacLenh) {
                lenh.executeUpdate(sql);
            }
        }
    }

    private void ghi(String luc, String thaoTac, String doiTuong,
            String noiDung) throws SQLException {
        chay("INSERT INTO nhat_ky (thoi_diem, tai_khoan_id, thao_tac, "
                + "doi_tuong, noi_dung) VALUES ('" + luc + "', "
                + quanTri.id() + ", '" + thaoTac + "', '" + doiTuong
                + "', '" + noiDung + "')");
    }

    private static LocNhatKy nam2020(String tuKhoa) {
        return new LocNhatKy(LocalDate.of(2020, 1, 1),
                LocalDate.of(2020, 12, 31), null, null, tuKhoa);
    }

    @Test
    void nhatKyLocTheoNgayNguoiThaoTacVaChu() throws SQLException {
        ghi("2019-12-31 23:59:59", "SUA_HO", "Hộ A0601", "năm trước");
        ghi("2020-01-01 00:00:00", "SUA_HO", "Hộ A0601", "Đổi tên Đức");
        ghi("2020-12-31 23:59:59", "THEM_HO", "Hộ B_02", "giảm 10%");
        ghi("2021-01-01 00:00:00", "SUA_HO", "Hộ A0601", "năm sau");

        assertEquals(2, nhatKy.dem(nam2020(null)));
        assertEquals(List.of("giảm 10%", "Đổi tên Đức"),
                nhatKy.tim(nam2020(" "), null, 200).stream()
                        .map(NhatKy::noiDung).toList());
        assertEquals(1, nhatKy.dem(nam2020("doi ten duc")));
        assertEquals(1, nhatKy.dem(nam2020("a0601")));
        assertEquals(1, nhatKy.dem(nam2020("%")));
        assertEquals(1, nhatKy.dem(nam2020("b_")));
        assertEquals(0, nhatKy.dem(nam2020("A_601")));
        assertEquals(1, nhatKy.dem(new LocNhatKy(LocalDate.of(2020, 1, 1),
                LocalDate.of(2020, 12, 31), quanTri.tenDangNhap(),
                ThaoTac.THEM_HO, null)));
        assertEquals(0, nhatKy.dem(new LocNhatKy(null, null, "khac", null,
                null)));
        assertEquals(List.of(quanTri.tenDangNhap()),
                nhatKy.cacNguoiThucHien());
    }

    /** Có dòng ghi thêm giữa hai lần tải thì phần sau không lặp dòng. */
    @Test
    void nhatKyTaiTungPhanKhongLapKhongSot() throws SQLException {
        for (int i = 0; i < 5; i++) {
            ghi("2020-06-01 08:00:00", "SUA_HO", "Hộ", "dòng " + i);
        }
        List<NhatKy> dau = nhatKy.tim(nam2020(null), null, 2);
        ghi("2020-06-01 09:00:00", "SUA_HO", "Hộ", "dòng mới");
        List<String> ketQua = new ArrayList<>(dau.stream()
                .map(NhatKy::noiDung).toList());
        nhatKy.tim(nam2020(null), dau.get(1).id(), 200)
                .forEach(n -> ketQua.add(n.noiDung()));

        assertEquals(List.of("dòng 4", "dòng 3", "dòng 2", "dòng 1",
                "dòng 0"), ketQua);
    }

    private void phieu(int nam, int so, int hoId, String luc, String cach,
            boolean daHuy) throws SQLException {
        chay("INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, hinh_thuc, "
                + "nguoi_thu, thoi_diem, da_huy, nguoi_huy, thoi_diem_huy, "
                + "ly_do_huy) VALUES (" + nam + ", " + so + ", " + hoId
                + ", 1000, '" + cach + "', " + quanTri.id() + ", '" + luc
                + "', " + daHuy + (daHuy ? ", " + quanTri.id() + ", '" + luc
                        + "', 'Nhầm')" : ", NULL, NULL, NULL)"));
    }

    private List<String> soPhieu(LocPhieuThu loc) {
        List<String> ketQua = bienLai.tim(loc, null, 200).stream()
                .map(BienLai::soBienLai).toList();
        assertEquals(ketQua.size(), bienLai.dem(loc));
        return ketQua;
    }

    @Test
    void phieuThuLocTheoThangTrangThaiHinhThucVaSoBienLai()
            throws SQLException {
        int hoB = themHo("B0601", "Trần Thị Lan", "001090000002");
        phieu(2025, 7, hoA, "2025-11-30 23:59:59", "TIEN_MAT", false);
        phieu(2025, 8, hoA, "2025-12-01 00:00:00", "TIEN_MAT", true);
        phieu(2025, 9, hoB, "2025-12-31 23:59:59", "CHUYEN_KHOAN", false);
        phieu(2026, 1, hoA, "2026-01-01 00:00:00", "TIEN_MAT", false);
        YearMonth t12 = YearMonth.of(2025, 12);

        assertEquals(4, soPhieu(MOI_PHIEU).size());
        assertEquals(List.of("PT-2025-00009", "PT-2025-00008"),
                soPhieu(new LocPhieuThu(t12, null, null, "")));
        assertEquals(List.of("PT-2025-00008"),
                soPhieu(new LocPhieuThu(t12, true, null, null)));
        assertEquals(List.of("PT-2025-00009"), soPhieu(new LocPhieuThu(t12,
                null, HinhThucThanhToan.CHUYEN_KHOAN, null)));
        // Mã căn hộ tìm trong tháng, số biên lai tìm trong mọi tháng.
        assertEquals(List.of("PT-2025-00008"),
                soPhieu(new LocPhieuThu(t12, null, null, "a0601")));
        assertEquals(List.of("PT-2025-00007"),
                soPhieu(new LocPhieuThu(t12, null, null, "pt-2025-00007")));
        assertEquals(List.of(),
                soPhieu(new LocPhieuThu(t12, true, null, "00007")));
        assertEquals(List.of(),
                soPhieu(new LocPhieuThu(null, null, null, "%_")));
        assertEquals(List.of(YearMonth.of(2026, 1), t12,
                YearMonth.of(2025, 11)), bienLai.cacThangCoPhieu());
    }

    @Test
    void ghiChuPhieuDocLaiDuocODanhSachVaChiTiet() throws SQLException {
        phieu(2026, 1, hoA, "2026-01-01 00:00:00", "TIEN_MAT", false);
        phieu(2026, 2, hoA, "2026-01-02 00:00:00", "TIEN_MAT", false);
        chay("UPDATE phieu_thu SET ghi_chu = 'Con gái nộp hộ' WHERE so = 2");

        List<BienLai> ds = bienLai.tim(MOI_PHIEU, null, 10);

        assertEquals("Con gái nộp hộ", ds.get(0).ghiChu());
        assertNull(ds.get(1).ghiChu());
        assertEquals("Con gái nộp hộ", bienLai.tim(ds.get(0).id())
                .orElseThrow().ghiChu());
    }

    @Test
    void phieuThuTaiTungPhanQuaMocNamTramPhieu() throws SQLException {
        StringBuilder sql = new StringBuilder("INSERT INTO phieu_thu (nam, "
                + "so, ho_id, tong_tien, hinh_thuc, nguoi_thu, thoi_diem) "
                + "VALUES ");
        for (int so = 1; so <= 520; so++) {
            sql.append(so == 1 ? "" : ", ").append("(2025, ").append(so)
                    .append(", ").append(hoA).append(", 1000, 'TIEN_MAT', ")
                    .append(quanTri.id()).append(", '2025-12-05 08:00:00')");
        }
        chay(sql.toString());

        List<BienLai> daCo = new ArrayList<>(
                bienLai.tim(MOI_PHIEU, null, 200));
        while (daCo.size() < bienLai.dem(MOI_PHIEU)) {
            daCo.addAll(bienLai.tim(MOI_PHIEU,
                    daCo.get(daCo.size() - 1).id(), 200));
        }
        assertEquals(520, daCo.stream().map(BienLai::id).distinct().count());
        assertEquals("PT-2025-00001", daCo.get(519).soBienLai());
    }

    @Test
    void moiNguoiCuaToaNhaXepTheoCanHoRoiChuHo() throws SQLException {
        LocalDate nay = LocalDate.of(2026, 12, 24);
        int hoB = themHo("B0601", "Đinh Thị Đục", "001090000002");
        chay("INSERT INTO nhan_khau (ho_id, ho_ten, ngay_sinh, gioi_tinh, "
                + "quan_he, trang_thai) VALUES "
                + "(" + hoB + ", 'Đinh Văn Cha', '1950-01-01', 'NAM', "
                + "'BO_ME', 'DANG_O'), "
                + "(" + hoB + ", 'Đinh Văn Đi', '1940-01-01', 'NAM', "
                + "'BO_ME', 'DA_CHUYEN_DI')");
        chay("INSERT INTO tam_tru_tam_vang (nhan_khau_id, loai, tu_ngay, "
                + "den_ngay) SELECT id, 'TAM_VANG', '2026-12-20', "
                + "'2026-12-24' FROM nhan_khau WHERE ho_ten LIKE 'Đinh %'");
        NhanKhauDaoJdbc dao = new NhanKhauDaoJdbc(nguon);

        List<CuDan> trongHoB = dao.layTatCa(nay).stream()
                .filter(c -> c.nk().hoId() == hoB).toList();
        assertEquals(List.of("Đinh Thị Đục", "Đinh Văn Cha", "Đinh Văn Đi"),
                trongHoB.stream().map(c -> c.nk().hoTen()).toList());
        assertEquals("B0601", trongHoB.get(0).maCanHo());
        assertTrue(trongHoB.get(0).laChuHo());
        assertEquals(List.of("Đang tạm vắng", "Đang tạm vắng",
                "Đã chuyển đi"),
                trongHoB.stream().map(CuDan::trangThai).toList());
        assertEquals(new BaoCaoNhanKhauDaoJdbc(nguon)
                .layDanhSachTamVang(nay).size(),
                trongHoB.stream().filter(LocCuDan.DANG_TAM_VANG::khop)
                        .count());
        assertFalse(dao.layTatCa(nay.plusDays(1)).stream()
                .anyMatch(CuDan::dangTamVang));
    }

    /** Hai màn đếm theo hai cách; phần chênh là người hết đợt. */
    @Test
    void tamTruTheoLoaiTruNguoiHetDotBangSoDotConHan() throws SQLException {
        LocalDate nay = LocalDate.of(2026, 12, 24);
        int ho = themHo("B0602", "Đinh Thị Chủ", "001090000003");
        for (String ten : List.of("Còn hạn", "Hết hạn", "Chưa khai")) {
            chay("INSERT INTO nhan_khau (ho_id, ho_ten, ngay_sinh, "
                    + "gioi_tinh, quan_he, trang_thai, loai_cu_tru) VALUES ("
                    + ho + ", '" + ten + "', '1990-01-01', 'NAM', 'KHAC', "
                    + "'DANG_O', 'TAM_TRU')");
        }
        for (String[] dot : new String[][] {{"Còn hạn", "2026-12-24"},
                {"Hết hạn", "2026-12-23"}}) {
            chay("INSERT INTO tam_tru_tam_vang (nhan_khau_id, loai, "
                    + "tu_ngay, den_ngay) SELECT id, 'TAM_TRU', "
                    + "'2026-06-01', '" + dot[1] + "' FROM nhan_khau "
                    + "WHERE ho_ten = '" + dot[0] + "'");
        }
        List<CuDan> trongHo = new NhanKhauDaoJdbc(nguon).layTatCa(nay)
                .stream().filter(c -> c.nk().hoId() == ho).toList();
        assertEquals(3, trongHo.stream().filter(LocCuDan.TAM_TRU::khop)
                .count());
        assertEquals(List.of("Hết hạn", "Chưa khai"), trongHo.stream()
                .filter(CuDan::thieuDotTamTru).map(c -> c.nk().hoTen())
                .toList());
        assertEquals(Arrays.asList(null, LocalDate.of(2026, 12, 23), null),
                Stream.of("Còn hạn", "Hết hạn", "Chưa khai")
                        .map(ten -> trongHo.stream().filter(c -> c.nk()
                                .hoTen().equals(ten)).findFirst()
                                .orElseThrow().hetHanTamTru()).toList());
        assertEquals(1, new TamTruTamVangDaoJdbc(nguon).layTatCa().stream()
                .filter(d -> d.dot().hoTen().equals("Còn hạn")
                        || d.dot().hoTen().equals("Hết hạn"))
                .filter(d -> LocDotCuTru.DANG_TAM_TRU.khop(d, nay))
                .count());
    }
}
