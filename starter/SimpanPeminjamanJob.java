import javax.swing.*;

public class SimpanPeminjamanJob implements Runnable {
    private Peminjaman data;
    private DialogKonfirmasi dialog;

    SimpanPeminjamanJob(Peminjaman data, DialogKonfirmasi dialog) {
        this.dialog = dialog;
        this.data = data;
    }

    @Override
    public void run() {
        // TODO 3a — Jalankan PeminjamanDao.simpan di thread pekerja.
        // Kirim hasil ke dialog hanya melalui SwingUtilities.invokeLater.
        throw new UnsupportedOperationException("TODO 3a belum diselesaikan.");
    }
}
