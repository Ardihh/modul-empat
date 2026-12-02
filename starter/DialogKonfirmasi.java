import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.*;
import javax.swing.*;

class DialogKonfirmasi extends JDialog {
    private AppMain frame;
    private Peminjaman data;
    private JLabel labelHitungMundur = GayaUi.teks("Batas waktu: 15 detik", 15, true, GayaUi.AKSEN);
    private JButton tombolPinjam = GayaUi.tombol("Pinjam", true);
    private Timer timerHitung;
    private long batasAkhirNanos;
    private boolean masihAktif;

    DialogKonfirmasi(AppMain frame, Peminjaman data) {
        super(frame, "Konfirmasi Peminjaman", true);
        this.frame = frame;
        this.data = data;

        JPanel isi = new JPanel();
        isi.setLayout(new BorderLayout(0, 16));
        GayaUi.aturHalaman(isi);
        isi.add(GayaUi.teks("Konfirmasi Peminjaman Ruang", 22, true, GayaUi.AKSEN), BorderLayout.NORTH);

        JPanel panelRincian = GayaUi.kartu(new GridLayout(0, 1, 0, 8));
        panelRincian.add(GayaUi.barisInfo("Ruang", data.ruang.nama, false));
        panelRincian.add(GayaUi.barisInfo("Peminjam", data.namaPeminjam, false));
        panelRincian.add(GayaUi.barisInfo("Durasi dasar", data.ruang.durasiDasarMenit + " menit", false));
        for (Alat alat : data.alatDipilih) {
            String ket = alat.tambahMenit > 0 ? "+" + alat.tambahMenit + " menit" : "Termasuk";
            panelRincian.add(GayaUi.barisInfo(alat.nama, ket, false));
        }
        panelRincian.add(new JSeparator());
        panelRincian.add(GayaUi.barisInfo("Total durasi", data.totalDurasiMenit() + " menit", true));
        isi.add(panelRincian, BorderLayout.CENTER);

        JPanel panelBawah = GayaUi.panelPolos(new BorderLayout(16, 0));
        panelBawah.add(labelHitungMundur, BorderLayout.WEST);
        panelBawah.add(tombolPinjam, BorderLayout.EAST);
        isi.add(panelBawah, BorderLayout.SOUTH);

        tombolPinjam.addActionListener(e -> kirimPeminjaman());
        timerHitung = new Timer(100, e -> hitungMundur());
        this.addWindowListener(new PenutupDialog());
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        setContentPane(isi);
        pack();
        getRootPane().setDefaultButton(tombolPinjam);
        setLocationRelativeTo(frame);
        setResizable(false);
    }

    void buka() {
        batasAkhirNanos = TimeUnit.SECONDS.toNanos(15L) + System.nanoTime();
        masihAktif = true;
        timerHitung.start();
        setModal(true);
        setVisible(true);
    }

    private void hentikanTimer() {
        masihAktif = false;
        timerHitung.stop();
    }

    private boolean hitungMundur() {
        // TODO 2 — Perbarui labelHitungMundur tiap detak timer.
        // Jika masihAktif false, kembalikan false.
        // Jika waktu habis, hentikan sekali, tutup dialog, kembali ke daftar ruang,
        // dan tampilkan satu pesan waktu habis.
        throw new UnsupportedOperationException("TODO 2 belum diselesaikan.");
    }

    private void kirimPeminjaman() {
        // TODO 3b — Periksa batas waktu sebelum membuat tugas.
        // Cegah klik ganda, nonaktifkan tombol, lalu jalankan
        // SimpanPeminjamanJob melalui new Thread(...).start().
        throw new UnsupportedOperationException("TODO 3b belum diselesaikan.");
    }

    void tampilkanSukses(int id) {
        this.dispose();
        frame.tampilkanDaftarRuang();
        Object[] notifikasi = new Object[]{"Nomor catatan", id};
        JOptionPane.showMessageDialog(
                frame,
                notifikasi[0] + ": " + notifikasi[1] + ".",
                "Penyimpanan Selesai",
                JOptionPane.PLAIN_MESSAGE);
    }

    void tampilkanError(String pesanGalat) {
        this.setModal(false);
        this.setVisible(false);
        this.dispose();
        String isiPesan = "Penyimpanan tidak diterima.\n" + pesanGalat;
        JOptionPane pesan = new JOptionPane(isiPesan, JOptionPane.ERROR_MESSAGE);
        JDialog jendela = pesan.createDialog(frame, "Catatan Gagal");
        jendela.setVisible(true);
    }

    private class PenutupDialog extends WindowAdapter {
        @Override
        public void windowClosed(final WindowEvent e) {
            hentikanTimer();
        }

        @Override
        public void windowClosing(final WindowEvent e) {
            if (masihAktif && hitungMundur()) {
                hentikanTimer();
                dispose();
            }
        }
    }
}
