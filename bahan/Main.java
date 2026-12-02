import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame {
    private CardLayout navigasi = new CardLayout();
    private JPanel halaman = new JPanel(navigasi);
    private HalamanPesanan detail = new HalamanPesanan(this);
    private HalamanRiwayat riwayat = new HalamanRiwayat(this);

    public Main() {
        super("DNE DEVS");
        HalamanKatalog katalog = new HalamanKatalog(this);
        halaman.add(katalog, "katalog");
        halaman.add(detail, "detail");
        halaman.add(riwayat, "riwayat");
        setContentPane(halaman);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                katalog.hentikanJam();
            }
        });
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    void bukaKatalog() {
        navigasi.show(halaman, "katalog");
    }

    void bukaPesanan(Layanan layanan) {
        detail.tampilkan(layanan);
        navigasi.show(halaman, "detail");
    }

    void bukaCheckout(Pesanan pesanan) {
        new DialogCheckout(this, pesanan).buka();
    }

    void bukaRiwayat() {
        navigasi.show(halaman, "riwayat");
        riwayat.muat();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
