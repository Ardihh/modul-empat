class Layanan {
    String nama;
    String deskripsi;
    int harga;
    String gambar;

    Layanan(String nama, String deskripsi, int harga, String gambar) {
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.harga = harga;
        this.gambar = gambar;
    }

    static Layanan[] KATALOG = {
        new Layanan("Website Profesional", "Profil bisnis, layanan, dan kontak dalam satu website.", 1049000, "assets/company.png"),
        new Layanan("E-Commerce", "Toko online dengan katalog produk dan keranjang belanja.", 2499000, "assets/ecommerce.png"),
        new Layanan("Custom Website", "Website dengan desain dan fitur sesuai kebutuhan Anda.", 3499000, "")
    };
}
