# Praktikum Modul 4 — Thread dan JDBC

Kamu akan melengkapi dua fitur aplikasi pemesanan website. Saat pelanggan menekan **Checkout**, aplikasi menyimpan satu pesanan. Saat pelanggan membuka **list website yang pernah kami buat**, aplikasi membaca pesanan dari MySQL. Kedua pekerjaan database harus berjalan di belakang layar agar jendela tetap merespons klik.

Buka folder proyek di VS Code. Cari `TODO` dengan fitur pencarian seluruh folder. Nomor pada komentar cocok dengan nomor soal. Katalog, perhitungan harga, komponen tampilan, dan query di [PesananDAO.java](PesananDAO.java) sudah disediakan.

### 1. Hubungkan aplikasi ke MySQL 

**Kerjakan `TODO 1` di [DatabaseHelper.java](DatabaseHelper.java).**

1. Jalankan MySQL dan impor [dne_devs_db.sql](dne_devs_db.sql). Pastikan database `dne_devs_db` memiliki tabel `pesanan` dan `pesanan_opsi`.
2. Lengkapi `getConnection()` agar mengembalikan sebuah `Connection` dari `DriverManager.getConnection(...)`. Untuk MySQL lokal dengan port bawaan, gunakan URL `jdbc:mysql://localhost:3306/dne_devs_db`, nama pengguna, dan kata sandi MySQL milikmu. Ganti baris `throw` sementara di dalam method. Pertahankan `throws SQLException` pada deklarasinya karena DAO sudah menangani kegagalan koneksi.
3. Jalankan [Main.java](Main.java). Pastikan katalog terbuka dan total harga berubah ketika opsi dicentang. Koneksi database akan teruji ketika fitur simpan dan riwayat selesai.

### 2. Beri pelanggan 10 detik untuk checkout 

**Kerjakan `TODO 2` pada `perbaruiWaktu()` di [DialogCheckout.java](DialogCheckout.java).**

Baca dulu `buka()`. Method itu menyimpan batas akhir di `tenggat`, mengubah `menunggu` menjadi aktif, dan memulai timer Swing. Timer memanggil `perbaruiWaktu()` setiap 100 milidetik. Method yang sama juga akan dipakai tombol Checkout untuk memutuskan apakah pesanan masih boleh diproses.

1. Jika dialog sudah berhenti menunggu, langsung kembalikan `false`. Dengan begitu, kejadian berikutnya tidak menampilkan pesan gagal untuk kedua kalinya.
2. Tentukan sisa waktu di dalam `perbaruiWaktu()`. Kamu bisa langsung memakai rumus pada hint di bawah. Jika `detik > 0`, tampilkan nilainya pada label `waktu` (misalnya “Sisa waktu 3 detik”), lalu kembalikan `true`.
3. Jika `detik == 0`, panggil `berhentiMenunggu()`, tutup dialog dengan `dispose()`, kembalikan pengguna ke katalog, dan tampilkan satu pesan bahwa transaksi gagal karena waktu habis. Kembalikan `false`. Biarkan timer yang mengatur pembaruan berikutnya sehingga jendela tetap bisa diklik.

**Hint pembulatan waktu.** Setelah memeriksa `menunggu`, kamu bisa memakai potongan ini di dalam `perbaruiWaktu()`. Saat tersisa 0,3 detik, label masih menunjukkan 1 detik. Saat tenggat tercapai, nilainya 0.

```java
long sisaNanos = tenggat - System.nanoTime();
long detik = 0;
if (sisaNanos > 0) {
    detik = TimeUnit.NANOSECONDS.toSeconds(sisaNanos - 1) + 1;
}
```

**Coba sekarang.** Buka checkout dan biarkan 10 detik berlalu. Setelah pesan ditutup, kamu harus berada di katalog dan bisa memulai pesanan baru.

### 3. Simpan pesanan dengan Runnable 

**3a.** Lengkapi kelas dan `run()` di [ProsesSimpanPesananTask.java](ProsesSimpanPesananTask.java). Kelas ini mewakili satu pekerjaan simpan. Konstruktor sudah menerima `pesanan` yang dipilih serta `dialog` yang akan memberi tahu hasilnya.

1. Tambahkan `implements Runnable` pada deklarasi kelas dan `@Override` pada `run()`.
2. Di dalam `run()`, buat satu objek `PesananDAO`. Panggil `simpan(pesanan)` sekali dan simpan nilai kembaliannya.
3. Jika hasilnya `-1`, kirim `pesanError` dari objek DAO yang sama ke `dialog.tampilkanGagal(...)`. Jika berhasil, kirim ID hasil penyimpanan ke `dialog.tampilkanBerhasil(...)`.
4. Jadwalkan pemanggilan method dialog melalui `SwingUtilities.invokeLater(...)`. Swing memakai **Event Dispatch Thread (EDT)** untuk menangani klik dan memperbarui tampilan. Akses database berlangsung di thread pekerja, lalu hasilnya dikirim kembali ke EDT.

**3b.** Lengkapi `konfirmasi()` di [DialogCheckout.java](DialogCheckout.java). Method ini sudah terhubung ke tombol **Checkout**.

1. Periksa `perbaruiWaktu()` saat tombol ditekan. Jika hasilnya `false`, akhiri method sebelum membuat tugas simpan.
2. Untuk klik yang masih tepat waktu, panggil `berhentiMenunggu()`, nonaktifkan tombol, dan ubah label menjadi “Menyimpan pesanan…”. Lakukan ini sebelum memulai tugas supaya dua klik cepat hanya menghasilkan satu pesanan.
3. Buat `ProsesSimpanPesananTask` dengan pesanan saat ini dan dialog ini (`this`). Berikan tugas itu kepada sebuah `Thread`, lalu panggil `start()`. Memanggil `run()` langsung dari handler tombol akan menjalankan akses database di EDT.

### 4. Baca riwayat dengan kelas turunan Thread 

**4a.** Lengkapi [MuatRiwayatThread.java](MuatRiwayatThread.java). Setiap objek membawa `halaman` tujuan dan `nomor` permintaan.

1. Tambahkan `extends Thread` pada deklarasi kelas dan `@Override` pada `run()`.
2. Dalam `run()`, buat objek `PesananDAO` dan panggil `daftarPesanan()` sekali. Simpan hasilnya sebagai `List<Object[]>`. Setiap `Object[]` memuat satu baris tabel.
3. Gunakan `SwingUtilities.invokeLater(...)` untuk memanggil `halaman.tampilkan(...)`. Teruskan nomor milik permintaan ini, daftar hasil, dan `pesanError` dari DAO yang dipakai. Teruskan juga hasil `null` agar halaman dapat menampilkan kegagalan.

**4b.** Lengkapi `muat()` di [HalamanRiwayat.java](HalamanRiwayat.java). Method ini dipanggil ketika halaman dibuka maupun saat tombol **Muat ulang** ditekan.

1. Naikkan `nomorPemuatan` untuk menandai permintaan baru. Bersihkan baris sebelumnya dengan `model.setRowCount(0)`.
2. Tampilkan status “Memuat pesanan…”, bersihkan tooltip status lama, dan nonaktifkan **Muat ulang** selama permintaan berlangsung.
3. Buat satu `MuatRiwayatThread` dengan halaman ini dan nomor terbaru. Objek itu sendiri sudah merupakan thread, jadi mulai pekerjaannya dengan `start()`.

### 5. Tampilkan hasil pemuatan terbaru 

**Kerjakan `TODO 5` pada `tampilkan(...)` di [HalamanRiwayat.java](HalamanRiwayat.java).**

Pengguna bisa kembali ke katalog lalu membuka riwayat lagi saat permintaan pertama masih berjalan. Misalnya, hasil permintaan 1 tiba setelah permintaan 2 dimulai. Bandingkan parameter `nomor` dengan `nomorPemuatan` **sebelum** mengubah tombol, status, atau tabel. Abaikan hasil jika nomornya berbeda.

Untuk hasil dengan nomor yang sesuai, aktifkan kembali **Muat ulang**, lalu tangani ketiga kemungkinan berikut.

| Hasil dari DAO | Tampilan yang diharapkan |
| --- | --- |
| `daftar == null` | Tampilkan status gagal memuat. Pasang `pesanError` sebagai tooltip pada label status agar pengguna bisa melihat alasannya. |
| Daftar kosong | Biarkan tabel kosong dan tampilkan “Belum ada pesanan.” |
| Daftar berisi | Masukkan setiap baris dengan `model.addRow(...)`, lalu tampilkan jumlah pesanan pada status. |

### 6. Uji alur lengkap ·

Gunakan MySQL lokal untuk percobaan. Catat jumlah awal baris di riwayat agar kamu bisa membandingkan hasil setiap uji.

| Percobaan | Tanda berhasil |
| --- | --- |
| Buka riwayat pada database latihan yang masih kosong. | Muncul “Belum ada pesanan.” dan **Muat ulang** bisa ditekan. Untuk database yang sudah berisi, pakai jumlah awal sebagai pembanding pada uji berikutnya. |
| Pilih **Website Profesional** dan **Hosting 1 tahun**. Tekan **Checkout** dua kali dengan cepat sebelum waktu habis. | Muncul satu konfirmasi dengan ID. Riwayat bertambah tepat satu baris dengan layanan, opsi hosting, dan total Rp1.149.000. |
| Buka checkout baru dan biarkan 10 detik berlalu. | Pesan gagal muncul sekali, aplikasi kembali ke katalog, dan jumlah pesanan tetap. |
| Tekan **Muat ulang** beberapa kali setelah setiap pemuatan selesai. | Jumlah dan isi baris konsisten. Baris yang sama tidak berlipat. |
| Untuk menguji kegagalan, ganti sementara nama database di URL dengan nama yang tidak ada, lalu mulai ulang aplikasi. Coba checkout dan buka riwayat. Setelah itu, pulihkan URL dan jalankan kembali. | Checkout menampilkan alasan gagal. Riwayat menampilkan status gagal dan tombol **Muat ulang** aktif kembali. Setelah URL dipulihkan, riwayat dapat dibaca lagi. |

**Periksa penggunaan thread.** Pasang breakpoint tepat sebelum pemanggilan DAO di masing-masing `run()`. Saat debugger berhenti, evaluasi `SwingUtilities.isEventDispatchThread()` di Debug Console. Hasilnya harus `false`. Ulangi pemeriksaan di `tampilkanBerhasil(...)` atau `tampilkan(...)` saat hasil diterima. Di sana hasilnya harus `true`.
