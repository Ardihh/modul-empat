# DNE DEVS — Pemesanan Website

Aplikasi desktop Java Swing untuk praktikum Modul 4 tentang thread dan JDBC. Aplikasi menyimpan pesanan di MySQL dan menampilkan riwayatnya di menu utama.

Mulai dari [Soal Praktikum Modul 4](SOAL_PRAKTIKUM.md). Cari `TODO` di berkas Java untuk menemukan bagian yang perlu dilengkapi dalam 120 menit.

## Cara menjalankan

1. Pastikan JDK sudah terpasang dan MySQL sedang berjalan.
2. Impor [dne_devs_db.sql](dne_devs_db.sql) ke MySQL. Lengkapi koneksi di [DatabaseHelper.java](DatabaseHelper.java) sesuai soal 1.
3. Buka folder proyek di VS Code dengan dukungan Java, lalu jalankan [Main.java](Main.java).

## Alur setelah latihan selesai

Pilih **Website Profesional**, **E-Commerce**, atau **Custom Website**. Di halaman detail, centang opsi tambahan yang diinginkan dan periksa total harganya.

Klik **Lanjut ke checkout**, lalu tekan **Checkout** dalam 10 detik. Jika waktu habis, transaksi gagal dan aplikasi kembali ke katalog. Pesanan yang berhasil bisa dilihat melalui tombol **list website yang pernah kami buat**.
