import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class Pesanan {
    Layanan layanan;
    ArrayList<Opsi> opsi;

    Pesanan(Layanan layanan, ArrayList<Opsi> opsi) {
        this.layanan = layanan;
        this.opsi = new ArrayList<>(opsi);
    }

    boolean pakaiHosting() {
        for (Opsi pilihan : opsi) {
            if (pilihan.hosting) {
                return true;
            }
        }
        return false;
    }

    int total() {
        int total = layanan.harga;
        for (Opsi pilihan : opsi) {
            total += pilihan.harga;
        }
        return total;
    }

    static String rupiah(int nilai) {
        return "Rp" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }
}
