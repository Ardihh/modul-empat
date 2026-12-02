const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const DOCS_DIR = path.join(ROOT, 'docs');

function escapeHtml(text) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;');
}

function prosesHtml(filePath) {
  let html = fs.readFileSync(filePath, 'utf8');
  let jumlah = 0;

  const regex = /(<pre\b[^>]*data-sumber="([^"]+)"(?:[^>]*data-mulai="(\d+)")?(?:[^>]*data-akhir="(\d+)")?[^>]*>\s*<code[^>]*>)([\s\S]*?)(<\/code>\s*<\/pre>)/g;

  html = html.replace(regex, (match, pembuka, sumber, mulaiStr, akhirStr, _isiLama, penutup) => {
    const sumberPath = path.join(ROOT, sumber);
    if (!fs.existsSync(sumberPath)) {
      throw new Error(`Berkas sumber tidak ditemukan: ${sumber} (di ${path.basename(filePath)})`);
    }
    const baris = fs.readFileSync(sumberPath, 'utf8').replace(/\r\n/g, '\n').split('\n');
    const mulai = mulaiStr ? Math.max(1, parseInt(mulaiStr, 10)) : 1;
    const akhir = akhirStr ? Math.min(baris.length, parseInt(akhirStr, 10)) : baris.length;
    const potongan = baris.slice(mulai - 1, akhir).join('\n').replace(/\n+$/, '');
    jumlah++;
    return `${pembuka}${escapeHtml(potongan)}${penutup}`;
  });

  if (jumlah > 0) {
    fs.writeFileSync(filePath, html, 'utf8');
  }
  return jumlah;
}

const berkasHtml = fs.readdirSync(DOCS_DIR).filter((f) => f.endsWith('.html'));
let total = 0;
for (const berkas of berkasHtml) {
  const n = prosesHtml(path.join(DOCS_DIR, berkas));
  total += n;
  if (n > 0) {
    console.log(`${berkas}: ${n} blok kode disinkronkan.`);
  }
}
console.log(`Selesai. Total ${total} blok kode disinkronkan.`);
