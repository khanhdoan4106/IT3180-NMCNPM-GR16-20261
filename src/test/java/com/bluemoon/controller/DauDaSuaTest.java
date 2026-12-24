package com.bluemoon.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bluemoon.dao.DotThuDao;
import com.bluemoon.dao.HoGiaDinhDao;
import com.bluemoon.dao.KhoanPhiDao;
import com.bluemoon.dao.PhaiNopDao;
import com.bluemoon.dao.PhuongTienDao;
import com.bluemoon.dao.ThongKeDao;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.PhaiNop;
import com.bluemoon.model.VaiTro;
import com.bluemoon.service.ChotCongNoService;
import com.bluemoon.service.PhienKiemThu;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.util.GiaoDienThu;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Dấu "Đã sửa" ở Chốt công nợ thấy được ở cửa sổ nhỏ nhất. */
class DauDaSuaTest {

    @Test
    void thayDauMaKhongCuonNgang() throws Exception {
        PhienKiemThu.batDau(new NguoiDung(1, "admin", "Quản trị viên",
                VaiTro.QUAN_TRI));
        GiaoDienThu.chay(() -> {
            TableView<?> bang = (TableView<?>) GiaoDienThu.moMan(
                    "chot-cong-no.fxml", new ChotCongNoController(service(),
                            new ThongKeService(DaoThuPhiGia.giaDao(
                                    ThongKeDao.class, "congNoTheoThang",
                                    List.of()))))
                    .get("bangPhaiNop");
            List<Label> dau = bang.lookupAll(".nhan-trang-thai").stream()
                    .filter(Node::isVisible).map(n -> (Label) n)
                    .toList();
            assertEquals(1, dau.size(), "chỉ khoản đã sửa có dấu");
            assertEquals("Đã sửa", dau.get(0).getText());
            Bounds cho = bang.sceneToLocal(dau.get(0).localToScene(
                    dau.get(0).getBoundsInLocal()));
            assertTrue(cho.getWidth() > 0 && cho.getMinX() >= 0
                    && cho.getMaxX() <= bang.getWidth(),
                    "dấu ở " + cho + ", bảng rộng " + bang.getWidth());
            return null;
        });
    }

    private static ChotCongNoService service() {
        return new ChotCongNoService(
                DaoThuPhiGia.giaDao(HoGiaDinhDao.class, "", null),
                DaoThuPhiGia.giaDao(KhoanPhiDao.class, "", null),
                DaoThuPhiGia.giaDao(PhuongTienDao.class, "", null),
                DaoThuPhiGia.giaDao(DotThuDao.class, "timTheoThang",
                        Optional.empty()),
                DaoThuPhiGia.giaDao(PhaiNopDao.class, "danhSachTheoThang",
                        List.of(khoan(1, null), khoan(2,
                                LocalDateTime.of(2026, 12, 24, 9, 5)))));
    }

    private static PhaiNop khoan(int id, LocalDateTime ngaySua) {
        return new PhaiNop(id, 1, id, "A010" + id, "Nguyễn Thị Lan", 1,
                "Phí dịch vụ", CachTinhPhi.THEO_DIEN_TICH,
                new BigDecimal("68.50"), new BigDecimal("7000"), 1,
                new BigDecimal("479500"), new BigDecimal("411000"),
                ngaySua == null ? null : 2, ngaySua, "Hộ mới về ở",
                "Lê Văn Bình");
    }

    @AfterEach
    void dong() throws Exception {
        GiaoDienThu.chay(() -> {
            GiaoDienThu.dongHet();
            return null;
        });
    }
}
