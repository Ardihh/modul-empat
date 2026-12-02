public class Alat {
    final String nama;
    final int tambahMenit;

    public Alat(String nama, int tambahMenit) {
        this.nama = nama;
        this.tambahMenit = tambahMenit;
    }

    static Alat[] daftarTambahan() {
        return new Alat[] {
            new Alat("Proyektor LCD", 0),
            new Alat("Kabel HDMI Cadangan", 0),
            new Alat("Papan Tulis Portable", 0),
            new Alat("Ekstensi Waktu 30 Menit", 30)
        };
    }
}
