import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.*;

final class GayaUi {
    static final Color LATAR = new Color(247, 248, 250);
    static final Color KARTU = Color.WHITE;
    static final Color TEKS_UTAMA = new Color(24, 32, 44);
    static final Color TEKS_REDUP = new Color(92, 102, 118);
    static final Color AKSEN = new Color(26, 78, 138);
    static final Color PERINGATAN = new Color(176, 84, 18);
    static final Color GARIS = new Color(216, 222, 230);

    private GayaUi() {
    }

    static void aturHalaman(final JPanel panel) {
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        panel.setBackground(LATAR);
    }

    static JPanel panelPolos(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    static JPanel kartu(final LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(KARTU);
        p.setBorder(new CompoundBorder(
                new LineBorder(GARIS, 1),
                new EmptyBorder(16, 18, 16, 18)));
        return p;
    }

    static JLabel teks(String isi, int ukuranTeks, boolean tebal, Color warnaTeks) {
        JLabel l = new JLabel(isi);
        int gaya = tebal ? Font.BOLD : Font.PLAIN;
        l.setFont(new Font("SansSerif", gaya, ukuranTeks));
        l.setForeground(warnaTeks);
        return l;
    }

    static JButton tombol(String judul, boolean utama) {
        JButton b = new JButton(judul);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (utama) {
            b.setBackground(AKSEN);
            b.setForeground(Color.WHITE);
        } else {
            b.setBackground(KARTU);
            b.setForeground(TEKS_UTAMA);
        }
        return b;
    }

    static JPanel barisInfo(String kiri, String kanan, boolean tebal) {
        JPanel p = panelPolos(new BorderLayout(12, 0));
        p.add(teks(kiri, 14, tebal, TEKS_UTAMA), BorderLayout.WEST);
        p.add(teks(kanan, 14, tebal, TEKS_UTAMA), BorderLayout.EAST);
        return p;
    }
}
