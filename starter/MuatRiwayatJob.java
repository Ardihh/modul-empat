import java.util.*;
import javax.swing.*;

// TODO 4a — Warisi Thread dan beri @Override pada run().
class MuatRiwayatJob {
    private RiwayatPanel panel;
    private int idPermintaan;
    private String filterRuang;

    MuatRiwayatJob(RiwayatPanel panel, int idPermintaan, String filterRuang) {
        this.panel = panel;
        this.idPermintaan = idPermintaan;
        this.filterRuang = filterRuang;
    }

    public void run() {
        // TODO 4a — Baca daftar riwayat lewat PeminjamanDao di thread pekerja.
        // Kirim idPermintaan, daftar hasil, dan galatTerakhir ke panel melalui EDT.
    }
}
