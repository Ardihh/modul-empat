import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

public class HalamanKatalog extends JPanel {
    private static DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm:ss");
    private Timer jam;

    public HalamanKatalog(Main frame) {
        super(new BorderLayout(0, 20));
        Theme.halaman(this);

        JLabel status = Theme.label("Kasir DNE DEVS Aktif", 12, false, Theme.REDUP);
        JPanel merek = Theme.panel(new BorderLayout());
        merek.add(new JLabel(new ImageIcon("assets/logo_dne.png")), BorderLayout.WEST);
        merek.add(status, BorderLayout.EAST);

        JPanel kepala = Theme.panel(new BorderLayout(0, 16));
        kepala.add(merek, BorderLayout.NORTH);
        kepala.add(Theme.label("Pilih layanan website", 29, true, Theme.BIRU), BorderLayout.SOUTH);
        add(kepala, BorderLayout.NORTH);

        JPanel layanan = Theme.panel(new GridLayout(1, 3, 12, 0));
        for (Layanan produk : Layanan.KATALOG) {
            layanan.add(kartuLayanan(frame, produk));
        }
        add(layanan, BorderLayout.CENTER);

        JButton riwayat = Theme.tombol("list website yang pernah kami buat", false);
        riwayat.addActionListener(e -> frame.bukaRiwayat());
        JPanel bawah = Theme.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bawah.add(riwayat);
        add(bawah, BorderLayout.SOUTH);

        perbaruiJam(status);
        jam = new Timer(1000, e -> perbaruiJam(status));
        jam.start();
    }

    private JPanel kartuLayanan(Main frame, Layanan layanan) {
        JPanel kartu = Theme.kartu(new BorderLayout(0, 18));
        JPanel info = Theme.panel(new GridLayout(3, 1, 0, 4));
        JLabel ikon;
        if (layanan.gambar.isEmpty()) {
            ikon = Theme.label("</>", 25, true, Theme.BIRU);
        } else {
            ikon = new JLabel(new ImageIcon(layanan.gambar));
        }
        ikon.setPreferredSize(new Dimension(44, 36));
        ikon.setHorizontalAlignment(SwingConstants.LEFT);
        info.add(ikon);
        info.add(Theme.label(layanan.nama, 18, true, Theme.BIRU));
        info.add(Theme.label(Pesanan.rupiah(layanan.harga), 17, true, Theme.TEKS));
        kartu.add(info, BorderLayout.NORTH);

        JTextArea deskripsi = new JTextArea(layanan.deskripsi, 3, 16);
        deskripsi.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        deskripsi.setForeground(Theme.REDUP);
        deskripsi.setLineWrap(true);
        deskripsi.setWrapStyleWord(true);
        deskripsi.setOpaque(false);
        deskripsi.setEditable(false);
        deskripsi.setFocusable(false);
        kartu.add(deskripsi, BorderLayout.CENTER);

        JButton pilih = Theme.tombol("Pilih layanan", true);
        pilih.getAccessibleContext().setAccessibleName("Pilih " + layanan.nama);
        pilih.addActionListener(e -> frame.bukaPesanan(layanan));
        kartu.add(pilih, BorderLayout.SOUTH);
        return kartu;
    }

    private void perbaruiJam(JLabel status) {
        String waktu = LocalTime.now().format(FORMAT_JAM);
        status.setText("Kasir DNE DEVS Aktif • " + waktu);
    }

    void hentikanJam() {
        jam.stop();
    }
}
