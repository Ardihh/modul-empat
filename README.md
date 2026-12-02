# Modul Latihan Thread dan JDBC (Java Swing)

Repositori ini berisi situs web statis modul latihan Pemrograman Berorientasi Objek dengan topik **Thread dan JDBC di Java Swing** menggunakan skenario **Aplikasi Peminjaman Ruang Laboratorium Kampus**.

> **Peringatan:** Soal praktikum asli, proyek starter praktikum, dan berkas evaluasi tidak boleh dimasukkan ke repositori ini.

## Struktur Folder

- `docs/` — Berkas situs web statis yang diterbitkan melalui GitHub Pages (HTML, CSS, JS, dan SVG).
- `starter/` — Proyek Java starter untuk latihan (berisi `TODO 1` sampai `TODO 5`).
- `scripts/` — Skrip Node.js tanpa dependensi eksternal untuk sinkronisasi kode dan pemeriksaan kebocoran.

## Menjalankan Situs Secara Lokal

```bash
python -m http.server -d docs
```

Lalu buka `http://localhost:8000/` di peramban.

## Mengaktifkan GitHub Pages

1. Buka **Settings → Pages** pada repositori GitHub.
2. Pada **Build and deployment → Source**, pilih **Deploy from a branch**.
3. Pilih branch `main` dan folder `/docs`, lalu simpan.
