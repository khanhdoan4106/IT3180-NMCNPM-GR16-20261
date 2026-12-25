package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.LoaiLoiCsdl;
import com.bluemoon.dao.LoiCsdl;
import com.bluemoon.dao.LoiPhieuChuaRo;
import com.bluemoon.dao.PhieuThuDao;
import com.bluemoon.model.DongPhieuThu;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhieuChuaRo;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.VaiTro;
import com.bluemoon.model.YeuCauLapPhieu;
import com.bluemoon.service.LoiNghiepVu;
import com.bluemoon.service.LoiPhieuDaLuuTruoc;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.PhieuThuService;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Câu báo khi đang thu tiền: nói tình trạng phiếu trước tiên. */
class CauBaoThuPhiTest {

    private static final PhieuChuaRo PHIEU = new PhieuChuaRo(
            new PhieuThu(51, 2026, 51, 1, new BigDecimal("350000"),
                    HinhThucThanhToan.TIEN_MAT,
                    LocalDateTime.of(2026, 12, 23, 9, 0)), 2, "A0101");

    @Test
    void noiTinhTrangPhieuTruocTien() {
        assertTrue(CauBaoThuPhi.khiLuu(new LoiPhieuChuaRo(PHIEU, null))
                .startsWith("Chưa rõ phiếu PT-2026-00051 (hộ A0101, "
                        + "350.000 đ) đã lưu hay chưa"));
        assertEquals("Phiếu chưa lưu. Phiếu chưa có khoản nào.",
                CauBaoThuPhi.khiLuu(
                        new LoiNghiepVu("Phiếu chưa có khoản nào.")));
        assertTrue(new LoiPhieuDaLuuTruoc(PHIEU, PHIEU.phieu()).getMessage()
                .startsWith("Phiếu PT-2026-00051 (hộ A0101, 350.000 đ) đã "
                        + "được lưu từ lần trước."));
    }

    @Test
    void khongNhacMySqlHayTepCauHinh() {
        for (LoaiLoiCsdl loai : LoaiLoiCsdl.values()) {
            LoiCsdl loi = new LoiCsdl(loai, null);
            assertTrue(CauBaoThuPhi.khiLuu(loi).startsWith("Phiếu chưa lưu"));
            for (String cau : new String[] {CauBaoThuPhi.khiLuu(loi),
                CauBaoThuPhi.khiDoc(loi),
                CauBaoThuPhi.khiLuu(new LoiPhieuChuaRo(PHIEU, null))}) {
                assertFalse(cau.contains("MySQL"), cau);
                assertFalse(cau.contains("config"), cau);
                assertFalse(cau.contains("người phụ trách"), cau);
            }
        }
    }

    @Test
    void ghiHoCanhTongTien() {
        assertEquals("Hộ A0101 – Đặng Văn Khoa",
                CauBaoThuPhi.nhanHo("A0101", "Đặng Văn Khoa"));
        assertEquals("Hộ A0101", CauBaoThuPhi.nhanHo("A0101", null));
        assertEquals("Chưa chọn hộ", CauBaoThuPhi.nhanHo(null, null));
    }

    @Test
    void nhacMoManPhieuThuKemSoBienLai() {
        assertEquals("Phiếu PT-2026-00051 (hộ A0101, 350.000 đ) chưa rõ đã lưu "
                + "hay chưa. Không thu tiền lần nữa. Mở màn “Phiếu thu”, tìm "
                + "số PT-2026-00051 để kiểm tra trước.",
                CauBaoThuPhi.nhac(PHIEU));
    }

    @Test
    void conPhieuChuaRoThiDocHongVanDanDungThuLai() {
        PhienKiemThu.batDau(new NguoiDung(2, "thuquy", "Thủ quỹ",
                VaiTro.THU_QUY));
        boolean[] kiemDuoc = {false};
        PhieuThuService service = new PhieuThuService(
                (PhieuThuDao) Proxy.newProxyInstance(
                        PhieuThuDao.class.getClassLoader(),
                        new Class<?>[] {PhieuThuDao.class},
                        (o, ham, thamSo) -> {
                            if (ham.getName().equals("timPhieu")
                                    && kiemDuoc[0]) {
                                return Optional.of(PHIEU.phieu());
                            }
                            throw new LoiPhieuChuaRo(PHIEU, null);
                        }));
        YeuCauLapPhieu yeuCau = new YeuCauLapPhieu(1,
                List.of(DongPhieuThu.khoanPhaiNop(1, 1,
                        new BigDecimal("350000"))),
                HinhThucThanhToan.TIEN_MAT, null, null);
        assertThrows(LoiPhieuChuaRo.class, () -> service.lapPhieu(yeuCau));

        // Tải lại không được: vẫn dặn, và nói cả lỗi đọc.
        String docHong = CauBaoThuPhi.khiDoc(
                new LoiCsdl(LoaiLoiCsdl.values()[0], null));
        assertTrue(docHong.contains("Không thu tiền lần nữa"), docHong);
        assertTrue(docHong.contains(LoaiLoiCsdl.values()[0].thongDiep()),
                docHong);
        // Tải lại được: câu nhắc còn tới khi phần mềm kiểm xong phiếu.
        assertTrue(CauBaoThuPhi.nhacPhieuChuaRo()
                .contains("Không thu tiền lần nữa"));
        kiemDuoc[0] = true;
        assertThrows(LoiPhieuDaLuuTruoc.class,
                () -> service.lapPhieu(yeuCau));
        assertNull(CauBaoThuPhi.nhacPhieuChuaRo());
        assertFalse(CauBaoThuPhi.khiDoc(
                new LoiCsdl(LoaiLoiCsdl.values()[0], null))
                .contains("Không thu tiền"));
    }

    @AfterEach
    void quenPhieu() {
        PhienKiemThu.quenPhieuChuaRo();
    }
}
