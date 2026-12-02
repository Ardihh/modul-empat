import javax.swing.*;

// TODO 3a — Implementasikan Runnable dan tambahkan @Override pada run().
public class SimpanPeminjamanJob {
    private Peminjaman data;
    private DialogKonfirmasi dialog;

    SimpanPeminjamanJob(Peminjaman data, DialogKonfirmasi dialog) {
        this.dialog = dialog;
        this.data = data;
    }

    public void run() {
        // TODO 3a — Jalankan simpan peminjaman lewat PeminjamanDao di thread pekerja.
        // Kirim hasil sukses atau galat ke dialog melalui SwingUtilities.invokeLater(...).
    }
}
