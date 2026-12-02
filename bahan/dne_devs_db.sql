CREATE DATABASE IF NOT EXISTS dne_devs_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dne_devs_db;

-- Tabel induk juga dapat berasal dari versi pertama aplikasi.
CREATE TABLE IF NOT EXISTS pesanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    layanan VARCHAR(100) NOT NULL,
    hosting_1_tahun BOOLEAN NOT NULL DEFAULT FALSE,
    total_harga INT NOT NULL,
    waktu_pesan TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Harga per opsi disalin saat checkout sehingga riwayat mengikuti harga transaksi.
CREATE TABLE IF NOT EXISTS pesanan_opsi (
    pesanan_id INT NOT NULL,
    nama_opsi VARCHAR(100) NOT NULL,
    harga INT NOT NULL,
    PRIMARY KEY (pesanan_id, nama_opsi),
    FOREIGN KEY (pesanan_id) REFERENCES pesanan(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Salin pilihan hosting dari pesanan lama. Aman dijalankan kembali.
INSERT INTO pesanan_opsi (pesanan_id, nama_opsi, harga)
SELECT p.id, 'Hosting 1 tahun', 100000
FROM pesanan p
WHERE p.hosting_1_tahun = TRUE
  AND NOT EXISTS (
      SELECT 1 FROM pesanan_opsi o
      WHERE o.pesanan_id = p.id AND o.nama_opsi = 'Hosting 1 tahun'
  );
