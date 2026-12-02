public class Ruang {
    final String nama;
    final int kapasitas;
    final int durasiDasarMenit;
    final String keterangan;

    public Ruang(String nama, int kapasitas, int durasiDasarMenit, String keterangan) {
        this.nama = nama;
        this.kapasitas = kapasitas;
        this.durasiDasarMenit = durasiDasarMenit;
        this.keterangan = keterangan;
    }

    static Ruang[] daftarBawaan() {
        return new Ruang[] {
            new Ruang("Lab Pemrograman A", 40, 90, "40 unit PC, proyektor utama, papan tulis."),
            new Ruang("Lab Jaringan B", 30, 120, "30 unit PC, rak router, switch terkelola."),
            new Ruang("Lab Multimedia C", 25, 90, "25 workstation grafis dan audio.")
        };
    }
}
