const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const REPO_ROOT = path.resolve(__dirname, '..');
const BAHAN_DIR = path.resolve(REPO_ROOT, '..', 'bahan');

const KATA_TERLARANG = [
  'Pesanan', 'PesananDAO', 'Layanan', 'Opsi', 'DatabaseHelper',
  'DialogCheckout', 'HalamanRiwayat', 'HalamanPesanan', 'MuatRiwayatThread',
  'ProsesSimpanPesananTask', 'perbaruiWaktu', 'berhentiMenunggu',
  'nomorPemuatan', 'tenggat', 'menunggu', 'dne_devs_db', 'pesanan_opsi',
  'Muat ulang', '10 detik', '1.149.000'
];

const EKSTENSI_TEKS = new Set(['.html', '.css', '.js', '.java', '.sql', '.md', '.json']);

function kumpulkanBerkas(dir, daftar = []) {
  for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
    if (ent.name === '.git') continue;
    const p = path.join(dir, ent.name);
    if (ent.isDirectory()) {
      kumpulkanBerkas(p, daftar);
    } else {
      daftar.push(p);
    }
  }
  return daftar;
}

function normalisasi(teks) {
  return teks.replace(/\s+/g, ' ').trim();
}

function sha256(filePath) {
  return crypto.createHash('sha256').update(fs.readFileSync(filePath)).digest('hex');
}

let totalTemuan = 0;

// 1. Cek kata terlarang di seluruh repositori
const semuaBerkasRepo = kumpulkanBerkas(REPO_ROOT).filter(
  (b) => path.resolve(b) !== path.resolve(__filename)
);
for (const berkas of semuaBerkasRepo) {
  const ext = path.extname(berkas).toLowerCase();
  if (!EKSTENSI_TEKS.has(ext)) continue;
  const rel = path.relative(REPO_ROOT, berkas);
  const isi = fs.readFileSync(berkas, 'utf8');
  const isiLower = isi.toLowerCase();

  for (const kata of KATA_TERLARANG) {
    if (isiLower.includes(kata.toLowerCase())) {
      console.error(`[KATA TERLARANG] "${kata}" ditemukan di ${rel}`);
      totalTemuan++;
    }
  }
}

// 2. Cek potongan 40 karakter dari bahan/*.java, *.md, *.sql
const potonganSet = new Set();
if (fs.existsSync(BAHAN_DIR)) {
  const berkasBahan = fs.readdirSync(BAHAN_DIR).filter((f) => {
    const ext = path.extname(f).toLowerCase();
    return ext === '.java' || ext === '.md' || ext === '.sql';
  });

  for (const nama of berkasBahan) {
    const norm = normalisasi(fs.readFileSync(path.join(BAHAN_DIR, nama), 'utf8'));
    for (let i = 0; i <= norm.length - 40; i++) {
      potonganSet.add(norm.slice(i, i + 40));
    }
  }

  for (const berkas of semuaBerkasRepo) {
    const ext = path.extname(berkas).toLowerCase();
    if (!EKSTENSI_TEKS.has(ext)) continue;
    const rel = path.relative(REPO_ROOT, berkas);
    const normRepo = normalisasi(fs.readFileSync(berkas, 'utf8'));
    for (const pot of potonganSet) {
      if (normRepo.includes(pot)) {
        console.error(`[POTONGAN 40-KAR] Ditemukan di ${rel}: "${pot}"`);
        totalTemuan++;
        break;
      }
    }
  }

  // 3. Cek hash berkas bahan vs repositori
  const hashBahan = new Map();
  for (const b of kumpulkanBerkas(BAHAN_DIR)) {
    const stat = fs.statSync(b);
    if (stat.size > 0) {
      hashBahan.set(sha256(b), path.relative(BAHAN_DIR, b));
    }
  }
  for (const r of semuaBerkasRepo) {
    const stat = fs.statSync(r);
    if (stat.size === 0) continue;
    const h = sha256(r);
    if (hashBahan.has(h)) {
      console.error(`[HASH SAMA] ${path.relative(REPO_ROOT, r)} identik dengan bahan/${hashBahan.get(h)}`);
      totalTemuan++;
    }
  }
}

// 4. Cek jalur absolut href="/ atau src="/ di docs/
const docsFiles = kumpulkanBerkas(path.join(REPO_ROOT, 'docs'));
for (const f of docsFiles) {
  if (!f.endsWith('.html')) continue;
  const rel = path.relative(REPO_ROOT, f);
  const isi = fs.readFileSync(f, 'utf8');
  if (/(href|src)=["']\//i.test(isi)) {
    console.error(`[JALUR ABSOLUT] Ditemukan href="/" atau src="/" di ${rel}`);
    totalTemuan++;
  }
}

console.log(`Pemeriksaan selesai. Total temuan kebocoran/pelanggaran: ${totalTemuan}`);
process.exit(totalTemuan > 0 ? 1 : 0);
