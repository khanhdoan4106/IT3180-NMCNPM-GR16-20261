package com.bluemoon.dao;

import com.bluemoon.config.KetNoiCsdl;
import com.bluemoon.config.NguonKetNoi;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;

/**
 * Đường nối tới MySQL thật có thể treo: kết nối còn mở nhưng máy chủ không
 * trả lời nữa, như khi rớt mạng giữa chừng.
 */
final class CauNoiTreo implements AutoCloseable {

    /** Lúc bắt đầu treo; chỉ áp dụng cho một kết nối rồi trở lại thường. */
    enum Treo {
        /** Không treo. */
        KHONG,
        /** Lệnh commit không tới máy chủ. */
        TRUOC_COMMIT,
        /** Máy chủ đã commit nhưng trả lời không về tới. */
        SAU_COMMIT
    }

    private static final int CHO_MS = 1500;

    private final ServerSocket cua;
    private final URI that;
    private final Properties cauHinh = new Properties();
    private volatile Treo treo = Treo.KHONG;

    CauNoiTreo() throws IOException {
        cua = new ServerSocket(0, 20, InetAddress.getLoopbackAddress());
        String url = System.getenv("BLUEMOON_DB_URL");
        that = URI.create(url.substring("jdbc:".length()));
        cauHinh.setProperty("url", url.replaceFirst("//[^/]+/",
                "//127.0.0.1:" + cua.getLocalPort() + "/")
                + (url.contains("?") ? "&" : "?")
                + "socketTimeout=" + CHO_MS);
        cauHinh.setProperty("user", System.getenv("BLUEMOON_DB_USER"));
        String matKhau = System.getenv("BLUEMOON_DB_PASSWORD");
        cauHinh.setProperty("password", matKhau == null ? "" : matKhau);
        chayNen(this::nhan);
    }

    /** Nguồn kết nối đi qua đường này, chờ trả lời tối đa 1,5 giây. */
    NguonKetNoi nguon() {
        return () -> KetNoiCsdl.moKetNoi(cauHinh);
    }

    void treo(Treo luc) {
        treo = luc;
    }

    private void nhan() throws IOException {
        while (true) {
            Socket khach = cua.accept();
            Socket mayChu = new Socket(that.getHost(),
                    that.getPort() < 0 ? 3306 : that.getPort());
            boolean[] nuotTraLoi = {false};
            chayNen(() -> guiDi(khach, mayChu, nuotTraLoi));
            chayNen(() -> traVe(mayChu, khach, nuotTraLoi));
        }
    }

    private void guiDi(Socket khach, Socket mayChu, boolean[] nuotTraLoi)
            throws IOException {
        try (khach; mayChu) {
            InputStream vao = khach.getInputStream();
            OutputStream ra = mayChu.getOutputStream();
            byte[] dem = new byte[65536];
            for (int n = vao.read(dem); n >= 0; n = vao.read(dem)) {
                boolean commit = new String(dem, 0, n,
                        StandardCharsets.ISO_8859_1).toLowerCase(Locale.ROOT)
                        .endsWith("commit");
                Treo luc = commit ? treo : Treo.KHONG;
                if (luc != Treo.KHONG) {
                    treo = Treo.KHONG;
                    nuotTraLoi[0] = true;
                }
                if (luc != Treo.TRUOC_COMMIT) {
                    ra.write(dem, 0, n);
                }
            }
        }
    }

    private static void traVe(Socket mayChu, Socket khach,
            boolean[] nuotTraLoi) throws IOException {
        InputStream vao = mayChu.getInputStream();
        OutputStream ra = khach.getOutputStream();
        byte[] dem = new byte[65536];
        for (int n = vao.read(dem); n >= 0; n = vao.read(dem)) {
            if (!nuotTraLoi[0]) {
                ra.write(dem, 0, n);
            }
        }
    }

    private interface Viec {
        void lam() throws IOException;
    }

    private static void chayNen(Viec viec) {
        Thread luong = new Thread(() -> {
            try {
                viec.lam();
            } catch (IOException e) {
                // Một đầu đã đóng: hết việc của luồng này.
                return;
            }
        });
        luong.setDaemon(true);
        luong.start();
    }

    @Override
    public void close() throws IOException {
        cua.close();
    }
}
