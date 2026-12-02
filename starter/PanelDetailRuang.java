import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.*;
import javax.swing.*;

class PanelDetailRuang extends JPanel {
    private AppMain frame;
    private Ruang ruangAktif;
    private JLabel judulRuang = GayaUi.teks("", 22, true, GayaUi.AKSEN);
    private JLabel infoRuang = GayaUi.teks("", 14, false, GayaUi.TEKS_REDUP);
    private JTextField inputPeminjam = new JTextField(20);
    private JLabel labelTotalDurasi = GayaUi.teks("", 15, true, GayaUi.TEKS_UTAMA);
    private List<JCheckBox> daftarCekAlat = new ArrayList<>();
    private Alat[] alatTersedia = Alat.daftarTambahan();

    PanelDetailRuang(AppMain frame) {
        setLayout(new BorderLayout(0, 16));
        this.frame = frame;
        GayaUi.aturHalaman(this);

        JPanel atas = GayaUi.panelPolos(new GridLayout(0, 1, 0, 4));
        atas.add(judulRuang);
        atas.add(infoRuang);
        add(atas, BorderLayout.NORTH);

        JPanel formulir = GayaUi.kartu(new BorderLayout(0, 14));
        JPanel barisNama = GayaUi.panelPolos(new FlowLayout(FlowLayout.LEADING, 0, 0));
        barisNama.add(GayaUi.teks("Nama peminjam:  ", 14, true, GayaUi.TEKS_UTAMA));
        barisNama.add(inputPeminjam);
        formulir.add(barisNama, BorderLayout.NORTH);

        JPanel panelAlat = GayaUi.panelPolos(new GridLayout(0, 1, 0, 6));
        panelAlat.add(GayaUi.teks("Alat atau fasilitas tambahan:", 14, true, GayaUi.TEKS_UTAMA));
        for (Alat alat : alatTersedia) {
            String label = alat.tambahMenit > 0
                    ? alat.nama + " (+" + alat.tambahMenit + " menit)"
                    : alat.nama;
            JCheckBox cek = new JCheckBox(label);
            cek.setOpaque(false);
            cek.setFont(new Font("SansSerif", Font.PLAIN, 14));
            cek.addActionListener(e -> perbaruiDurasi());
            daftarCekAlat.add(cek);
            panelAlat.add(cek);
        }
        formulir.add(panelAlat, BorderLayout.CENTER);
        formulir.add(labelTotalDurasi, BorderLayout.SOUTH);
        add(formulir, BorderLayout.CENTER);

        final JButton tombolKembali = GayaUi.tombol("Kembali", false);
        tombolKembali.addActionListener(e -> frame.tampilkanDaftarRuang());
        JButton ajukan = GayaUi.tombol("Ajukan Peminjaman", true);
        ajukan.addActionListener(e -> bukaKonfirmasi());

        JPanel bawah = GayaUi.panelPolos(new BorderLayout());
        bawah.add(tombolKembali, BorderLayout.WEST);
        bawah.add(ajukan, BorderLayout.LINE_END);
        add(bawah, BorderLayout.PAGE_END);
    }

    void muatRuang(Ruang ruang) {
        this.ruangAktif = ruang;
        judulRuang.setText(ruang.nama);
        infoRuang.setText("Kapasitas " + ruang.kapasitas + " orang — " + ruang.keterangan);
        inputPeminjam.setText("");
        for (JCheckBox cek : daftarCekAlat) {
            cek.setSelected(false);
        }
        perbaruiDurasi();
    }

    private void perbaruiDurasi() {
        if (ruangAktif == null) {
            return;
        }
        int total = ruangAktif.durasiDasarMenit;
        for (int i = 0; i < alatTersedia.length; i++) {
            if (daftarCekAlat.get(i).isSelected()) {
                total += alatTersedia[i].tambahMenit;
            }
        }
        labelTotalDurasi.setText("Total durasi peminjaman: " + total + " menit");
    }

    private void bukaKonfirmasi() {
        String peminjam = inputPeminjam.getText().trim();
        if (peminjam.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Isi nama peminjam terlebih dahulu.",
                    "Data Belum Lengkap",
                    JOptionPane.WARNING_MESSAGE);
            inputPeminjam.requestFocusInWindow();
            return;
        }
        List<Alat> dipilih = new ArrayList<Alat>();
        for (int i = 0; i < alatTersedia.length; i++) {
            if (daftarCekAlat.get(i).isSelected()) {
                dipilih.add(alatTersedia[i]);
            }
        }
        Peminjaman data = new Peminjaman(ruangAktif, peminjam, dipilih);
        new DialogKonfirmasi(frame, data).buka();
    }
}
