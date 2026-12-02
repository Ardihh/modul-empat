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

        JTable tabelData = new JTable(modelTabel) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int baris = rowAtPoint(e.getPoint());
                int kolom = columnAtPoint(e.getPoint());
                return baris < 0 || kolom < 0 ? null : String.valueOf(getValueAt(baris, kolom));
            }
        };
        tabelData.setRowHeight(28);
        tabelData.setFillsViewportHeight(true);
        tabelData.setGridColor(GayaUi.GARIS);
        tabelData.setPreferredScrollableViewportSize(new Dimension(760, 240));
        int[] lebar = {42, 145, 145, 130, 210, 88};
        for (int i = 0; i < lebar.length; i++) {
            tabelData.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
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
        idPermintaanAktif++;
        modelTabel.setRowCount(0);
        labelStatus.setText("Memuat riwayat peminjaman...");
        labelStatus.setToolTipText(null);
        tombolSegarkan.setEnabled(false);
        String filter = String.valueOf(pilihFilter.getSelectedItem());
        MuatRiwayatJob job = new MuatRiwayatJob(this, idPermintaanAktif, filter);
        job.start();
    }

    void terapkanHasil(int idPermintaan, List<Object[]> baris, String galat) {
        if (idPermintaan != idPermintaanAktif) {
            return;
        }
        tombolSegarkan.setEnabled(true);
        if (baris == null) {
            labelStatus.setText("Gagal memuat riwayat. Arahkan kursor ke teks ini untuk detail.");
            labelStatus.setToolTipText(galat);
            return;
        }
        if (baris.isEmpty()) {
            labelStatus.setText("Belum ada data peminjaman.");
            return;
        }
        for (Object[] satuBaris : baris) {
            modelTabel.addRow(satuBaris);
        }
        labelStatus.setText("Menampilkan " + baris.size() + " catatan peminjaman.");
    }
}
