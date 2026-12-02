(function () {
  'use strict';

  function initMenuMobile() {
    var tombol = document.querySelector('.tombol-menu');
    var nav = document.querySelector('.nav-samping');
    if (!tombol || !nav) return;
    tombol.addEventListener('click', function () {
      var terbuka = nav.classList.toggle('terbuka');
      tombol.setAttribute('aria-expanded', terbuka ? 'true' : 'false');
    });
  }

  function tandaiNavAktif() {
    var path = window.location.pathname.split('/').pop() || 'index.html';
    var tautan = document.querySelectorAll('.nav-daftar a');
    tautan.forEach(function (a) {
      var href = a.getAttribute('href');
      if (href === path) {
        a.setAttribute('aria-current', 'page');
      }
    });
  }

  function escapeHtml(teks) {
    return teks
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');
  }

  function sorotJava(kode) {
    var kataKunci = new Set([
      'abstract', 'boolean', 'break', 'byte', 'case', 'catch', 'char', 'class',
      'continue', 'default', 'do', 'double', 'else', 'extends', 'false', 'final',
      'finally', 'float', 'for', 'if', 'implements', 'import', 'instanceof',
      'int', 'interface', 'long', 'new', 'null', 'package', 'private',
      'protected', 'public', 'return', 'short', 'static', 'super', 'switch',
      'this', 'throw', 'throws', 'true', 'try', 'void', 'while'
    ]);

    var tokenRegex = /(\/\/[^\n]*|\/\*[\s\S]*?\*\/|"(?:\\.|[^"\\])*"|\b\d[\d_]*L?\b|\b[A-Za-z_]\w*\b)/g;
    var hasil = '';
    var indeks = 0;
    var m;

    while ((m = tokenRegex.exec(kode)) !== null) {
      if (m.index > indeks) {
        hasil += escapeHtml(kode.slice(indeks, m.index));
      }
      var tok = m[0];
      if (tok.startsWith('//') || tok.startsWith('/*')) {
        var kelasKomentar = /TODO\b/.test(tok) ? 'tok-todo' : 'tok-cmt';
        hasil += '<span class="' + kelasKomentar + '">' + escapeHtml(tok) + '</span>';
      } else if (tok.startsWith('"')) {
        hasil += '<span class="tok-str">' + escapeHtml(tok) + '</span>';
      } else if (/^\d/.test(tok)) {
        hasil += '<span class="tok-num">' + escapeHtml(tok) + '</span>';
      } else if (kataKunci.has(tok)) {
        hasil += '<span class="tok-kw">' + escapeHtml(tok) + '</span>';
      } else if (/^[A-Z][A-Za-z0-9_]*$/.test(tok)) {
        hasil += '<span class="tok-type">' + escapeHtml(tok) + '</span>';
      } else {
        hasil += escapeHtml(tok);
      }
      indeks = tokenRegex.lastIndex;
    }
    if (indeks < kode.length) {
      hasil += escapeHtml(kode.slice(indeks));
    }
    return hasil;
  }

  function initBlokKode() {
    var blok = document.querySelectorAll('.blok-kode');
    blok.forEach(function (wadah) {
      var codeEl = wadah.querySelector('pre code');
      if (!codeEl) return;
      var teksAsli = codeEl.textContent;
      if (wadah.querySelector('pre.kode-java')) {
        codeEl.innerHTML = sorotJava(teksAsli);
      }
      var tombol = wadah.querySelector('.tombol-salin');
      if (!tombol) return;
      tombol.addEventListener('click', function () {
        var selesai = function () {
          var labelLama = tombol.textContent;
          tombol.textContent = 'Disalin';
          setTimeout(function () {
            tombol.textContent = labelLama;
          }, 1500);
        };
        if (navigator.clipboard && navigator.clipboard.writeText) {
          navigator.clipboard.writeText(teksAsli).then(selesai).catch(selesai);
        } else {
          var area = document.createElement('textarea');
          area.value = teksAsli;
          area.style.position = 'fixed';
          area.style.opacity = '0';
          document.body.appendChild(area);
          area.select();
          try {
            document.execCommand('copy');
          } catch (_e) {}
          document.body.removeChild(area);
          selesai();
        }
      });
    });
  }

  function initDaftarCek() {
    var kotak = document.querySelectorAll('input[type="checkbox"][data-simpan-cek]');
    if (!kotak.length) return;
    var kunci = 'modul_thread_cek_v1';
    var tersimpan = {};
    try {
      var mentah = window.localStorage.getItem(kunci);
      if (mentah) tersimpan = JSON.parse(mentah) || {};
    } catch (_e) {
      tersimpan = {};
    }

    kotak.forEach(function (cb) {
      var id = cb.getAttribute('data-simpan-cek');
      if (tersimpan[id]) {
        cb.checked = true;
      }
      cb.addEventListener('change', function () {
        tersimpan[id] = cb.checked;
        try {
          window.localStorage.setItem(kunci, JSON.stringify(tersimpan));
        } catch (_e) {}
      });
    });
  }

  function initSimulasiEdt() {
    var akar = document.getElementById('sim-edt');
    if (!akar) return;

    var pilihMode = document.getElementById('sim-edt-mode');
    var pilihDurasi = document.getElementById('sim-edt-durasi');
    var tombolMulai = document.getElementById('sim-edt-mulai');
    var tombolKlik = document.getElementById('sim-edt-klik');
    var tombolReset = document.getElementById('sim-edt-reset');
    var batangEdt = document.getElementById('sim-batang-edt');
    var batangPekerja = document.getElementById('sim-batang-pekerja');
    var labelEdt = document.getElementById('sim-label-edt');
    var labelPekerja = document.getElementById('sim-label-pekerja');
    var hasilStatus = document.getElementById('sim-edt-status');
    var hitungKlikEl = document.getElementById('sim-edt-jumlah-klik');

    var berjalan = false;
    var timerId = null;
    var jumlahKlik = 0;
    var klikTertahan = 0;

    function perbaruiTeksKlik() {
      hitungKlikEl.textContent = 'Klik diproses: ' + jumlahKlik + (klikTertahan > 0 ? ' (tertahan: ' + klikTertahan + ')' : '');
    }

    function resetSim() {
      if (timerId) clearInterval(timerId);
      berjalan = false;
      jumlahKlik = 0;
      klikTertahan = 0;
      batangEdt.style.width = '0%';
      batangEdt.classList.remove('beku');
      batangPekerja.style.width = '0%';
      labelEdt.textContent = 'SIAP — menanti interaksi';
      labelPekerja.textContent = 'DIAM — belum ada tugas';
      hasilStatus.className = 'sim-status';
      hasilStatus.textContent = 'Pilih mode lalu tekan "Mulai kerja database", kemudian tekan "Klik tombol UI" beberapa kali.';
      tombolMulai.disabled = false;
      perbaruiTeksKlik();
    }

    tombolKlik.addEventListener('click', function () {
      if (berjalan && pilihMode.value === 'edt') {
        klikTertahan++;
        hasilStatus.className = 'sim-status err';
        hasilStatus.textContent = 'BEKU: EDT sedang sibuk menjalankan query database. Klik tertahan (' + klikTertahan + ') hingga query selesai.';
      } else {
        jumlahKlik++;
        if (berjalan) {
          hasilStatus.className = 'sim-status ok';
          hasilStatus.textContent = 'RESPONSIF: Klik langsung diproses di EDT sementara thread pekerja masih mengakses database.';
        }
      }
      perbaruiTeksKlik();
    });

    tombolMulai.addEventListener('click', function () {
      if (berjalan) return;
      berjalan = true;
      klikTertahan = 0;
      tombolMulai.disabled = true;

      var mode = pilihMode.value;
      var durasi = parseInt(pilihDurasi.value, 10) || 2000;
      var mulai = Date.now();
      var reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

      if (mode === 'edt') {
        labelEdt.textContent = 'BEKU — menjalankan query JDBC di EDT';
        labelPekerja.textContent = 'DIAM — tidak dipakai';
        batangEdt.classList.add('beku');
        hasilStatus.className = 'sim-status err';
        hasilStatus.textContent = 'Query berjalan di EDT. Coba tekan "Klik tombol UI" sekarang.';
      } else {
        labelEdt.textContent = 'SIAP — tetap responsif menerima klik';
        labelPekerja.textContent = 'BERJALAN — query JDBC di thread pekerja';
        batangEdt.classList.remove('beku');
        hasilStatus.className = 'sim-status ok';
        hasilStatus.textContent = 'Query berjalan di thread pekerja. Coba tekan "Klik tombol UI" sekarang.';
      }

      timerId = setInterval(function () {
        var lewat = Date.now() - mulai;
        var persen = Math.min(100, Math.round((lewat / durasi) * 100));
        if (reduced && persen < 100) {
          persen = 50;
        }
        if (mode === 'edt') {
          batangEdt.style.width = persen + '%';
        } else {
          batangPekerja.style.width = persen + '%';
        }

        if (lewat >= durasi) {
          clearInterval(timerId);
          berjalan = false;
          tombolMulai.disabled = false;
          if (mode === 'edt') {
            jumlahKlik += klikTertahan;
            var dilepas = klikTertahan;
            klikTertahan = 0;
            batangEdt.classList.remove('beku');
            labelEdt.textContent = 'SELESAI — EDT kembali bebas';
            hasilStatus.className = 'sim-status';
            hasilStatus.textContent = 'Query selesai. ' + dilepas + ' klik yang sempat tertahan baru diproses sekarang.';
            perbaruiTeksKlik();
          } else {
            labelPekerja.textContent = 'SELESAI — kirim hasil ke EDT via invokeLater';
            labelEdt.textContent = 'DIPERBARUI — menerima hasil dari invokeLater';
            batangEdt.style.width = '100%';
            hasilStatus.className = 'sim-status ok';
            hasilStatus.textContent = 'Thread pekerja selesai dan memperbarui tampilan dengan aman lewat SwingUtilities.invokeLater(...).';
          }
        }
      }, 80);
    });

    tombolReset.addEventListener('click', resetSim);
    resetSim();
  }

  function initSimulasiStale() {
    var akar = document.getElementById('sim-stale');
    if (!akar) return;

    var cekPenanda = document.getElementById('sim-stale-cek');
    var tombolMulai = document.getElementById('sim-stale-mulai');
    var tombolReset = document.getElementById('sim-stale-reset');
    var labelAktif = document.getElementById('sim-stale-aktif');
    var labelP1 = document.getElementById('sim-stale-p1');
    var labelP2 = document.getElementById('sim-stale-p2');
    var batangP1 = document.getElementById('sim-stale-bar1');
    var batangP2 = document.getElementById('sim-stale-bar2');
    var isiTabel = document.getElementById('sim-stale-tabel');
    var statusEl = document.getElementById('sim-stale-status');

    var timers = [];

    function bersihkanTimer() {
      timers.forEach(function (t) { clearTimeout(t); clearInterval(t); });
      timers = [];
    }

    function resetSim() {
      bersihkanTimer();
      tombolMulai.disabled = false;
      labelAktif.textContent = 'idPermintaanAktif = 0 | Filter aktif: -';
      labelP1.textContent = 'Permintaan #1 (Lab Jaringan B, 2,4 dtk): belum jalan';
      labelP2.textContent = 'Permintaan #2 (Lab Pemrograman A, 0,9 dtk): belum jalan';
      batangP1.style.width = '0%';
      batangP2.style.width = '0%';
      isiTabel.textContent = '(Tabel kosong)';
      statusEl.className = 'sim-status';
      statusEl.textContent = 'Tekan "Jalankan dua permintaan" untuk melihat urutan tibanya hasil.';
    }

    function jalankanBar(batang, durasi) {
      var mulai = Date.now();
      var reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      var iv = setInterval(function () {
        var p = Math.min(100, Math.round(((Date.now() - mulai) / durasi) * 100));
        if (reduced && p < 100) p = 50;
        batang.style.width = p + '%';
        if (p >= 100) clearInterval(iv);
      }, 70);
      timers.push(iv);
    }

    tombolMulai.addEventListener('click', function () {
      resetSim();
      tombolMulai.disabled = true;
      var idAktif = 1;

      labelAktif.textContent = 'idPermintaanAktif = 1 | Filter aktif: Lab Jaringan B';
      labelP1.textContent = 'Permintaan #1 (Lab Jaringan B): sedang mengambil data...';
      isiTabel.textContent = 'Memuat Lab Jaringan B...';
      jalankanBar(batangP1, 2400);

      timers.push(setTimeout(function () {
        idAktif = 2;
        labelAktif.textContent = 'idPermintaanAktif = 2 | Filter aktif: Lab Pemrograman A';
        labelP2.textContent = 'Permintaan #2 (Lab Pemrograman A): sedang mengambil data...';
        isiTabel.textContent = 'Memuat Lab Pemrograman A...';
        jalankanBar(batangP2, 900);
      }, 500));

      timers.push(setTimeout(function () {
        labelP2.textContent = 'Permintaan #2: tiba di EDT (idPermintaan = 2)';
        isiTabel.textContent = 'Tabel berisi: [Lab Pemrograman A — 3 catatan]';
        statusEl.className = 'sim-status ok';
        statusEl.textContent = 'Permintaan #2 tiba lebih dulu dan cocok dengan idPermintaanAktif (2 == 2).';
      }, 1400));

      timers.push(setTimeout(function () {
        labelP1.textContent = 'Permintaan #1: tiba terlambat di EDT (idPermintaan = 1)';
        if (cekPenanda.checked) {
          statusEl.className = 'sim-status ok';
          statusEl.textContent = 'BENAR: idPermintaan (1) != idPermintaanAktif (2). Hasil lama dibuang; tabel tetap menampilkan Lab Pemrograman A.';
        } else {
          isiTabel.textContent = 'Tabel berisi: [Lab Jaringan B — 2 catatan] (SALAH FILTER!)';
          statusEl.className = 'sim-status err';
          statusEl.textContent = 'BUG: Tanpa pemeriksaan penanda, hasil permintaan #1 menimpa tabel padahal filter aktif adalah Lab Pemrograman A.';
        }
        tombolMulai.disabled = false;
      }, 2400));
    });

    tombolReset.addEventListener('click', resetSim);
    resetSim();
  }

  document.addEventListener('DOMContentLoaded', function () {
    initMenuMobile();
    tandaiNavAktif();
    initBlokKode();
    initDaftarCek();
    initSimulasiEdt();
    initSimulasiStale();
  });
})();
