import javax.swing.*;

public class SimpanPeminjamanJob implements Runnable {
    private Peminjaman data;
    private DialogKonfirmasi dialog;

    SimpanPeminjamanJob(Peminjaman data, DialogKonfirmasi dialog) {
        this.data = data;
        this.dialog = dialog;
    }

    @Override
    public void run() {
        PeminjamanDao dao = new PeminjamanDao();
        int idBaru = dao.simpan(data);
        SwingUtilities.invokeLater(() -> {
            if (idBaru == -1) {
                dialog.tampilkanError(dao.galatTerakhir);
            } else {
                dialog.tampilkanSukses(idBaru);
            }
        });
    }
}
