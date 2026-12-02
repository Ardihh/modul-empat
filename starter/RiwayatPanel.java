import java.util.List;
import java.awt.*;
import javax.swing.table.*;
import javax.swing.*;

class RiwayatPanel extends JPanel {
    private static final String[] KOLOM_TABEL = {"ID", "Waktu", "Ruang", "Peminjam", "Alat tambahan", "Durasi"};
    private final ModelRiwayat modelTabel = new ModelRiwayat();

    private static class ModelRiwayat extends DefaultTableModel {
        ModelRiwayat() {
            super(KOLOM_TABEL, 0);
        }

        @Override
        public final boolean isCellEditable(final int r, final int c) {
            return false;
        }
    }
    private JComboBox<String> pilihFilter = new JComboBox<>();
    private JLabel labelStatus = GayaUi.teks("", 14, false, GayaUi.TEKS_REDUP);
    private JButton tombolSegarkan = GayaUi.tombol("Segarkan", false);
    private int idPermintaanAktif;

    RiwayatPanel(AppMain frame) {
        setLayout(new BorderLayout(0, 16));
        GayaUi.aturHalaman(this);

        JPanel atas = GayaUi.panelPolos(new BorderLayout(12, 0));
        atas.add(GayaUi.teks("Riwayat Peminjaman", 24, true, GayaUi.AKSEN), BorderLayout.WEST);

        pilihFilter.addItem("Semua ruang");
        for (Ruang r : Ruang.daftarBawaan()) {
            pilihFilter.addItem(r.nama);
        }
        pilihFilter.addActionListener(e -> muatData());
        JPanel panelFilter = GayaUi.panelPolos(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelFilter.add(GayaUi.teks("Filter ruang:", 14, false, GayaUi.TEKS_UTAMA));
        panelFilter.add(pilihFilter);
        atas.add(panelFilter, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        JTable tabelData = new JTable(modelTabel);
        tabelData.setRowHeight(30);
        tabelData.setShowHorizontalLines(true);
        tabelData.setShowVerticalLines(false);
        tabelData.setGridColor(GayaUi.GARIS);
        tabelData.getTableHeader().setReorderingAllowed(false);
        int[] ukuranKolom = {42, 145, 145, 130, 210, 88};
        java.util.List<Integer> urutanLebar = new java.util.ArrayList<>();
        for (int ukuran : ukuranKolom) {
            urutanLebar.add(Integer.valueOf(ukuran));
        }
        for (int nomor = 0; nomor < urutanLebar.size(); nomor++) {
            tabelData.getColumnModel().getColumn(nomor)
                    .setPreferredWidth(urutanLebar.get(nomor).intValue());
        }

        JPanel tengah = GayaUi.panelPolos(new BorderLayout(0, 8));
        tengah.add(new JScrollPane(tabelData), BorderLayout.CENTER);
        tengah.add(labelStatus, BorderLayout.SOUTH);
        add(tengah, BorderLayout.CENTER);

        final JButton tombolKembali = GayaUi.tombol("Kembali", false);
        tombolKembali.addActionListener(e -> frame.tampilkanDaftarRuang());
        tombolSegarkan.addActionListener(e -> muatData());

        JPanel bawah = GayaUi.panelPolos(new BorderLayout());
        bawah.add(tombolKembali, BorderLayout.WEST);
        bawah.add(tombolSegarkan, BorderLayout.LINE_END);
        add(bawah, BorderLayout.PAGE_END);
    }

    void muatData() {
        // TODO 4b — Naikkan idPermintaanAktif dan bersihkan tabel/status.
        // Nonaktifkan tombol Segarkan, lalu mulai MuatRiwayatJob.
        throw new UnsupportedOperationException("TODO 4b belum diselesaikan.");
    }

    void terapkanHasil(int idPermintaan, List<Object[]> baris, String galat) {
        // TODO 5 — Abaikan jika idPermintaan != idPermintaanAktif.
        // Untuk permintaan aktif: aktifkan tombol, lalu tangani gagal, kosong,
        // dan berisi sesuai hasil PeminjamanDao.
        throw new UnsupportedOperationException("TODO 5 belum diselesaikan.");
    }
}
