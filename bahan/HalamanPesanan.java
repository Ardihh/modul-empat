import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class HalamanPesanan extends JPanel {
    private Layanan layanan;
    private JLabel nama = Theme.label("", 21, true, Theme.BIRU);
    private JLabel deskripsi = Theme.label("", 14, false, Theme.REDUP);
    private JLabel harga = Theme.label("", 17, true, Theme.TEKS);
    private JLabel total = Theme.label("", 22, true, Theme.BIRU);
    private JCheckBox[] pilihan = new JCheckBox[Opsi.DAFTAR.length];

    public HalamanPesanan(Main frame) {
        super(new BorderLayout(0, 18));
        Theme.halaman(this);
        add(Theme.label("Detail pesanan", 29, true, Theme.BIRU), BorderLayout.NORTH);

        JPanel rincian = Theme.kartu(new BorderLayout(0, 18));
        JPanel produk = Theme.panel(new BorderLayout(12, 5));
        produk.add(nama, BorderLayout.WEST);
        produk.add(harga, BorderLayout.EAST);
        produk.add(deskripsi, BorderLayout.SOUTH);
        rincian.add(produk, BorderLayout.NORTH);

        JPanel tambahan = Theme.panel(new GridLayout(0, 1, 0, 4));
        tambahan.add(Theme.label("Opsi tambahan", 16, true, Theme.TEKS));
        for (int i = 0; i < Opsi.DAFTAR.length; i++) {
            Opsi opsi = Opsi.DAFTAR[i];
            JCheckBox kotak = new JCheckBox(opsi.nama);
            kotak.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            kotak.setOpaque(false);
            kotak.addItemListener(e -> perbaruiTotal());
            pilihan[i] = kotak;

            JPanel baris = Theme.panel(new BorderLayout());
            baris.add(kotak, BorderLayout.WEST);
            baris.add(Theme.label("+ " + Pesanan.rupiah(opsi.harga), 15, false, Theme.TEKS), BorderLayout.EAST);
            tambahan.add(baris);
        }
        rincian.add(tambahan, BorderLayout.CENTER);

        JPanel ringkasan = Theme.panel(new BorderLayout());
        ringkasan.add(Theme.label("Total pesanan", 17, true, Theme.TEKS), BorderLayout.WEST);
        ringkasan.add(total, BorderLayout.EAST);
        rincian.add(ringkasan, BorderLayout.SOUTH);
        add(rincian, BorderLayout.CENTER);

        JButton kembali = Theme.tombol("Kembali ke katalog", false);
        kembali.addActionListener(e -> frame.bukaKatalog());
        JButton lanjut = Theme.tombol("Lanjut ke checkout", true);
        lanjut.addActionListener(e -> frame.bukaCheckout(pesanan()));
        JPanel bawah = Theme.panel(new BorderLayout());
        bawah.add(kembali, BorderLayout.WEST);
        bawah.add(lanjut, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);
    }

    void tampilkan(Layanan layanan) {
        this.layanan = layanan;
        nama.setText(layanan.nama);
        deskripsi.setText(layanan.deskripsi);
        harga.setText(Pesanan.rupiah(layanan.harga));
        for (JCheckBox kotak : pilihan) {
            kotak.setSelected(false);
        }
        perbaruiTotal();
    }

    private Pesanan pesanan() {
        ArrayList<Opsi> opsi = new ArrayList<>();
        for (int i = 0; i < pilihan.length; i++) {
            if (pilihan[i].isSelected()) {
                opsi.add(Opsi.DAFTAR[i]);
            }
        }
        return new Pesanan(layanan, opsi);
    }

    private void perbaruiTotal() {
        total.setText(Pesanan.rupiah(pesanan().total()));
    }
}
