import java.awt.CardLayout;
import javax.swing.*;

public class AppMain extends JFrame {
    private final CardLayout tataKartu = new CardLayout(0, 0);
    private JPanel wadah = new JPanel(tataKartu);
    private PanelDaftarRuang panelDaftar;
    private PanelDetailRuang panelDetail;
    private RiwayatPanel panelRiwayat;

    public AppMain() {
        super("Peminjaman Ruang Laboratorium Kampus");
        panelDaftar = new PanelDaftarRuang(this);
        panelDetail = new PanelDetailRuang(this);
        panelRiwayat = new RiwayatPanel(this);

        wadah.add(panelDaftar, "daftar");
        wadah.add(panelDetail, "detail");
        wadah.add(panelRiwayat, "riwayat");

        setContentPane(wadah);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 480);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    void tampilkanDaftarRuang() {
        tataKartu.show(wadah, "daftar");
    }

    void tampilkanDetailRuang(Ruang ruang) {
        panelDetail.muatRuang(ruang);
        tataKartu.show(wadah, "detail");
    }

    void tampilkanRiwayat() {
        tataKartu.show(wadah, "riwayat");
        panelRiwayat.muatData();
    }

    public static void main(final String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new AppMain().setVisible(true));
    }
}
