import java.util.List;
import javax.swing.SwingUtilities;

// TODO 4a — Jadikan kelas ini turunan Thread dan tandai run() dengan @Override.
class MuatRiwayatThread {
    private HalamanRiwayat halaman;
    private int nomor;

    MuatRiwayatThread(HalamanRiwayat halaman, int nomor) {
        this.halaman = halaman;
        this.nomor = nomor;
    }

    public void run() {
        // TODO 4a — Ambil daftar melalui DAO di thread pekerja.
        // Teruskan nomor pemuatan, daftar, dan pesan error ke halaman melalui EDT.
    }
}
