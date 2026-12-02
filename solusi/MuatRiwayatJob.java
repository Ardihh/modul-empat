import java.util.*;
import javax.swing.*;

class MuatRiwayatJob extends Thread {
    private RiwayatPanel panel;
    private int idPermintaan;
    private String filterRuang;

    MuatRiwayatJob(RiwayatPanel panel, int idPermintaan, String filterRuang) {
        this.panel = panel;
        this.idPermintaan = idPermintaan;
        this.filterRuang = filterRuang;
    }

    @Override
    public void run() {
        PeminjamanDao dao = new PeminjamanDao();
        List<Object[]> daftar = dao.ambilRiwayat(filterRuang);
        String galat = dao.galatTerakhir;
        SwingUtilities.invokeLater(() -> panel.terapkanHasil(idPermintaan, daftar, galat));
    }
}
