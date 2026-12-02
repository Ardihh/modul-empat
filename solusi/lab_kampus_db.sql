CREATE DATABASE IF NOT EXISTS lab_kampus_db
    DEFAULT CHARACTER SET = utf8mb4
    DEFAULT COLLATE = utf8mb4_unicode_ci;

USE lab_kampus_db;

CREATE TABLE IF NOT EXISTS peminjaman (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nama_ruang VARCHAR(100) NOT NULL,
    nama_peminjam VARCHAR(100) NOT NULL,
    durasi_menit INT NOT NULL,
    waktu_pinjam TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS peminjaman_alat (
    peminjaman_id INT NOT NULL,
    nama_alat VARCHAR(100) NOT NULL,
    PRIMARY KEY (peminjaman_id, nama_alat),
    FOREIGN KEY (peminjaman_id) REFERENCES peminjaman(id) ON DELETE CASCADE
) ENGINE = InnoDB;
