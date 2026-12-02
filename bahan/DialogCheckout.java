import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.TimeUnit;
import javax.swing.*;

class DialogCheckout extends JDialog {
    private Main frame;
    private Pesanan pesanan;
    private JLabel waktu = Theme.label("Sisa waktu 10 detik", 16, true, Theme.BIRU);
    private JButton checkout = Theme.tombol("Checkout", true);
    private Timer timer;
    private long tenggat;
    private boolean menunggu;

    DialogCheckout(Main frame, Pesanan pesanan) {
        super(frame, "Checkout", true);
        this.frame = frame;
        this.pesanan = pesanan;

        JPanel isi = new JPanel(new BorderLayout(0, 18));
        Theme.halaman(isi);
        isi.add(Theme.label("Konfirmasi pesanan", 24, true, Theme.BIRU), BorderLayout.NORTH);
        JPanel rincian = Theme.kartu(new GridLayout(0, 1, 0, 9));
        rincian.add(Theme.baris(pesanan.layanan.nama, Pesanan.rupiah(pesanan.layanan.harga), false));
        for (Opsi opsi : pesanan.opsi) {
            rincian.add(Theme.baris(opsi.nama, Pesanan.rupiah(opsi.harga), false));
        }
        rincian.add(new JSeparator());
        rincian.add(Theme.baris("Total", Pesanan.rupiah(pesanan.total()), true));
        isi.add(rincian, BorderLayout.CENTER);

        JPanel bawah = Theme.panel(new BorderLayout(18, 0));
        bawah.add(waktu, BorderLayout.WEST);
        bawah.add(checkout, BorderLayout.EAST);
        isi.add(bawah, BorderLayout.SOUTH);
        checkout.addActionListener(e -> konfirmasi());
        timer = new Timer(100, e -> perbaruiWaktu());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (menunggu && perbaruiWaktu()) {
                    berhentiMenunggu();
                    dispose();
                }
            }
            @Override
            public void windowClosed(WindowEvent e) {
                berhentiMenunggu();
            }
        });
        setContentPane(isi);
        getRootPane().setDefaultButton(checkout);
        pack();
        setResizable(false);
        setLocationRelativeTo(frame);
    }

    void buka() {
        tenggat = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        menunggu = true;
        timer.start();
        setVisible(true);
    }

    private void berhentiMenunggu() {
        menunggu = false;
        timer.stop();
    }

    private boolean perbaruiWaktu() {
        // TODO 2 — Perbarui label dan tangani waktu habis. Lihat hint waktu pada soal 2.
        return menunggu; // Sementara agar dialog latihan bisa ditutup lewat tombol jendela.
    }

    private void konfirmasi() {
        // TODO 3b — Periksa tenggat, cegah klik ganda, lalu mulai thread penyimpanan.
    }

    void tampilkanBerhasil(int id) {
        dispose();
        frame.bukaKatalog();
        JOptionPane.showMessageDialog(frame, "Pesanan #" + id + " berhasil disimpan.",
                "Checkout berhasil", JOptionPane.INFORMATION_MESSAGE, new ImageIcon("assets/check.png"));
    }

    void tampilkanGagal(String alasan) {
        dispose();
        JOptionPane.showMessageDialog(frame, "Gagal menyimpan pesanan.\n" + alasan,
                "Checkout gagal", JOptionPane.ERROR_MESSAGE);
    }
}
