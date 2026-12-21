package com.bluemoon.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bluemoon.util.DocCsvThuHo.DongTho;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Kiểm thử đọc tệp CSV thông báo thu hộ (US-025, giả định 69). */
class DocCsvThuHoTest {

    @Test
    void docTepMauChuan_DuSauDongVaDungSoDong() throws IOException {
        Path tep = Path.of("src/test/resources/thu-ho/thu-ho-mau.csv");
        List<DongTho> ds = DocCsvThuHo.doc(tep);

        assertEquals(6, ds.size());
        assertEquals(2, ds.get(0).soDong());
        assertEquals("K01", ds.get(0).maCanHo());
        assertEquals("DIEN", ds.get(0).loaiDichVu());
        assertEquals("12/2026", ds.get(0).ky());
        assertEquals("865000", ds.get(0).soTien());
        assertNull(ds.get(0).loiCauTruc());
        assertEquals(7, ds.get(5).soDong());
        assertEquals("PH01", ds.get(5).maCanHo());
    }

    @Test
    void docTepChamPhayCoBomVaDongTrong_GiuDungSoDong() throws IOException {
        String noiDung = "\uFEFFma_can_ho;loai_dich_vu;ky;so_tien\n"
                + "A0601;DIEN;12/2026;452000\n"
                + "\n"
                + "\"A0602\";\"NUOC\";\"12/2026\";\"118000\"\n";

        List<DongTho> ds = DocCsvThuHo.doc(new StringReader(noiDung));

        assertEquals(2, ds.size());
        assertEquals(2, ds.get(0).soDong());
        assertEquals("A0601", ds.get(0).maCanHo());
        assertEquals(4, ds.get(1).soDong());
        assertEquals("A0602", ds.get(1).maCanHo());
        assertEquals("NUOC", ds.get(1).loaiDichVu());
    }

    @Test
    void saiTieuDeHoacTepTrong_NemLoi() {
        assertThrows(IllegalArgumentException.class,
                () -> DocCsvThuHo.doc(new StringReader("")));
        assertThrows(IllegalArgumentException.class,
                () -> DocCsvThuHo.doc(new StringReader("a,b,c,d\n1,2,3,4")));
    }

    @Test
    void dongThieuHoacThuaCot_GhiLoiCauTruc() throws IOException {
        String noiDung = "ma_can_ho,loai_dich_vu,ky,so_tien\n"
                + "A0601,DIEN,12/2026\n"
                + "A0601,DIEN,12/2026,100000,thua\n";

        List<DongTho> ds = DocCsvThuHo.doc(new StringReader(noiDung));

        assertEquals(2, ds.size());
        assertNotNull(ds.get(0).loiCauTruc());
        assertNotNull(ds.get(1).loiCauTruc());
    }
}
