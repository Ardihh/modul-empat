import javax.swing.*;
import java.awt.*;

class PanelDaftarRuang extends JPanel {
    PanelDaftarRuang(AppMain frame) {
        setLayout(new BorderLayout(0, 18));
        GayaUi.aturHalaman(this);

        JPanel atas = GayaUi.panelPolos(new BorderLayout(0, 6));
        atas.add(GayaUi.teks("Sistem Peminjaman Ruang Lab", 24, true, GayaUi.AKSEN), BorderLayout.NORTH);
        atas.add(GayaUi.teks("Pilih ruang laboratorium yang akan digunakan.", 14, false, GayaUi.TEKS_REDUP), BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);

        JPanel daftar = GayaUi.panelPolos(new GridLayout(1, 3, 14, 0));
        for (Ruang ruang : Ruang.daftarBawaan()) {
            JPanel kartuRuang = GayaUi.kartu(new BorderLayout(0, 10));
            JPanel info = GayaUi.panelPolos(new GridLayout(0, 1, 0, 6));
            info.add(GayaUi.teks(ruang.nama, 17, true, GayaUi.TEKS_UTAMA));
            info.add(GayaUi.teks("Kapasitas " + ruang.kapasitas + " orang", 13, false, GayaUi.TEKS_REDUP));
            info.add(GayaUi.teks("Durasi dasar " + ruang.durasiDasarMenit + " menit", 13, true, GayaUi.AKSEN));
            JTextArea ket = new JTextArea(ruang.keterangan);
            ket.setEditable(false);
            ket.setLineWrap(true);
            ket.setWrapStyleWord(true);
            ket.setOpaque(false);
            ket.setFont(new Font("SansSerif", Font.PLAIN, 13));
            ket.setForeground(GayaUi.TEKS_REDUP);

            JButton pilih = GayaUi.tombol("Pilih ruang", true);
            pilih.addActionListener(e -> frame.tampilkanDetailRuang(ruang));

            kartuRuang.add(pilih, BorderLayout.SOUTH);
            kartuRuang.add(ket, BorderLayout.CENTER);
            kartuRuang.add(info, BorderLayout.NORTH);
            daftar.add(kartuRuang);
        }
        add(daftar, BorderLayout.CENTER);

        JPanel bawah = GayaUi.panelPolos(new BorderLayout());
        JButton tombolRiwayat = GayaUi.tombol("Riwayat Peminjaman", false);
        tombolRiwayat.addActionListener(e -> frame.tampilkanRiwayat());
        bawah.add(tombolRiwayat, BorderLayout.LINE_END);
        add(bawah, BorderLayout.SOUTH);
    }
}
