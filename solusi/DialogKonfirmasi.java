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
        if (!masihAktif) {
            return false;
        }
        long sisaNanos = batasAkhirNanos - System.nanoTime();
        long sisaDetik = sisaNanos <= 0 ? 0 : (sisaNanos + 999_999_999L) / 1_000_000_000L;
        if (sisaDetik > 0) {
            labelHitungMundur.setText("Batas waktu: " + sisaDetik + " detik");
            return true;
        }
        hentikanTimer();
        dispose();
        frame.tampilkanDaftarRuang();
        JOptionPane.showMessageDialog(
                frame,
                "Pengajuan dibatalkan karena batas 15 detik telah habis.",
                "Waktu Habis",
                JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private void kirimPeminjaman() {
        if (!hitungMundur()) {
            return;
        }
        hentikanTimer();
        tombolPinjam.setEnabled(false);
        labelHitungMundur.setText("Menyimpan peminjaman...");
        Thread pekerja = new Thread(new SimpanPeminjamanJob(data, this));
        pekerja.start();
    }

    void tampilkanSukses(int id) {
        dispose();
        frame.tampilkanDaftarRuang();
        JOptionPane.showMessageDialog(
                frame,
                "Peminjaman #" + id + " berhasil dicatat ke database.",
                "Peminjaman Dicatat",
                JOptionPane.INFORMATION_MESSAGE);
    }

    void tampilkanError(String pesanGalat) {
        dispose();
        JOptionPane.showMessageDialog(
                frame,
                "Gagal menyimpan peminjaman.\n" + pesanGalat,
                "Peminjaman Gagal",
                JOptionPane.ERROR_MESSAGE);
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
