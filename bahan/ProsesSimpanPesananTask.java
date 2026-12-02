import javax.swing.SwingUtilities;

// TODO 3a — Lengkapi deklarasi kelas sebagai Runnable dan tandai run() dengan @Override.
public class ProsesSimpanPesananTask {
    private Pesanan pesanan;
    private DialogCheckout dialog;

    ProsesSimpanPesananTask(Pesanan pesanan, DialogCheckout dialog) {
        this.pesanan = pesanan;
        this.dialog = dialog;
    }

    public void run() {
        // TODO 3a — Simpan pesanan melalui DAO di thread pekerja.
        // Kirim hasil berhasil atau gagal ke dialog melalui EDT.
    }
}
