class Opsi {
    String nama;
    int harga;
    boolean hosting;

    Opsi(String nama, int harga, boolean hosting) {
        this.nama = nama;
        this.harga = harga;
        this.hosting = hosting;
    }

    static Opsi[] DAFTAR = {
        new Opsi("Hosting 1 tahun", 100000, true),
        new Opsi("Pengerjaan prioritas", 350000, false),
        new Opsi("Tambahan 2 kali revisi", 150000, false)
    };
}
