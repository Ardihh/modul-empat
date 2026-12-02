import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class HalamanRiwayat extends JPanel {
    private DefaultTableModel model = new DefaultTableModel(
            new String[]{"No.", "Waktu pesanan", "Layanan", "Opsi tambahan", "Total harga"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JLabel status = Theme.label("", 14, false, Theme.REDUP);
    private JButton muatUlang = Theme.tombol("Muat ulang", false);
    private int nomorPemuatan;

    HalamanRiwayat(Main frame) {
        super(new BorderLayout(0, 18));
        Theme.halaman(this);
        add(Theme.label("List website yang pernah kami buat", 25, true, Theme.BIRU), BorderLayout.NORTH);

        JTable tabel = new JTable(model) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int baris = rowAtPoint(e.getPoint());
                int kolom = columnAtPoint(e.getPoint());
                return baris < 0 || kolom < 0 ? null : String.valueOf(getValueAt(baris, kolom));
            }
        };
        tabel.setRowHeight(30);
        tabel.setFillsViewportHeight(true);
        tabel.setGridColor(Theme.GARIS);
        tabel.setPreferredScrollableViewportSize(new Dimension(720, 240));
        int[] lebar = {45, 150, 155, 245, 125};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        JPanel isi = Theme.panel(new BorderLayout(0, 8));
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(status, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);

        JButton kembali = Theme.tombol("Kembali ke katalog", false);
        kembali.addActionListener(e -> frame.bukaKatalog());
        muatUlang.addActionListener(e -> muat());
        JPanel bawah = Theme.panel(new BorderLayout());
        bawah.add(kembali, BorderLayout.WEST);
        bawah.add(muatUlang, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);
    }

    void muat() {
        // TODO 4b — Siapkan tabel dan status, lalu mulai thread untuk permintaan ini.
    }

    void tampilkan(int nomor, List<Object[]> daftar, String pesanError) {
        // TODO 5 — Terima hanya hasil terbaru. Tangani kegagalan, daftar kosong, dan daftar berisi.
    }
}
