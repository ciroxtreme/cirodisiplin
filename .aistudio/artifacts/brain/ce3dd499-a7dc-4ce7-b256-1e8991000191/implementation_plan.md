# Rencana Implementasi: Pembersihan Teks Multiplier di Seluruh Tier & Sistem Pencapaian Samurai

Revisi rencana: Memastikan teks multiplier dihapus secara menyeluruh dari subtitle kartu rank di **semua tingkatan tier** (Ashigaru hingga Tenno), serta menghadirkan tab baru **Pencapaian (Achievements)** bertema Samurai di halaman Rank.

## Keputusan & Revisi Pengguna
- **Pembersihan Subtitle**: Teks `• Mult X.Xx` dihapus dari subtitle kartu rank untuk **semua tier**, sehingga kartu rank selalu menampilkan subtitle kehormatan samurai yang bersih dan elegan (misal: *Prajurit Tombak Pemula*, *Pendekar Tanpa Tuan*, *Ksatria Bushido Tangguh*, *Pengawal Elit Kehormatan*, dst.). Multiplier tier tetap aktif dan dapat dipantau di dialog rincian jenjang rank.
- **Penempatan Pencapaian**: Tab ketiga di halaman Rank, sejajar dengan *Riwayat RP* dan *Riwayat Season*.
- **Cakupan Pencapaian**:
  1. **Disiplin Akhir Season** (100% disiplin sempurna & target konsistensi tinggi).
  2. **Streak Kedisiplinan** (beruntun tanpa tilt).
  3. **Total Pertempuran / Match** (jam terbang samurai).
- **Tema & Istilah**: Menggunakan istilah klasik Samurai & filosofi Bushido Jepang kuno (lengkap dengan kanji, romaji, dan makna bahasa Indonesia).

---

## 1. Pembersihan Subtitle di Seluruh Tier Samurai
- **Implementasi**:
  - Pada `RankScreen.kt`, ubah baris teks subtitle rank dari:
    `"${rankProfile.currentTier.subtitle} • Mult ${rankProfile.currentTier.multiplier}x"`
    menjadi:
    `rankProfile.currentTier.subtitle`
  - Berlaku universal untuk seluruh 8 tingkatan tier (*Ashigaru, Ronin, Samurai, Hatamoto, Daimyo, Taisho, Shogun, Tenno*).
  - Tampilan kartu rank menjadi proporsional, rapi, dan estetis tanpa teks tambahan yang menumpuk.

---

## 2. Fitur Pencapaian Samurai (Budo & Bushido Achievements)

### Navigasi Tab di Halaman Rank
Navigasi sub-tab di halaman Rank akan terbagi menjadi 3:
1. **Riwayat RP** (*Catatan perolehan RP tiap match*)
2. **Riwayat Season** (*Arsip peringkat bulanan*)
3. **Pencapaian** (*Badge kehormatan Samurai*)

### Daftar Badge Pencapaian Samurai (Otomatis Terbuka Berdasarkan Data Nyata)

```
┌────────────────────────────────────────────────────────────────────────┐
│                      PENCAPAIAN SAMURAI (ACHIEVEMENTS)                │
├────────────────────────────────────────────────────────────────────────┤
│ 1. KATEGORI KEDISIPLINAN SEASON (SEISHIN - 精神)                       │
│    • Kenshin no Kokoro (献身の心) - Jiwa Pengabdian Sempurna           │
│      Syarat: Tembus 100% disiplin checklist di akhir season.          │
│    • Meiyo (名誉) - Kehormatan Ksatria                                 │
│      Syarat: Kedisiplinan checklist season ≥ 90%.                      │
│    • Giri no Michi (義理の道) - Jalan Kewajiban                        │
│      Syarat: Kedisiplinan checklist season ≥ 80%.                      │
│                                                                        │
│ 2. KATEGORI STREAK DISIPLIN (RENPA / FUDOSHIN - 不動心)                │
│    • Ichi-Geki (一撃) - Langkah Awal Pendekar                          │
│      Syarat: Mencapai 3x streak checklist berturut-turut.              │
│    • Fudoshin (不動心) - Pikiran Tak Tergoyahkan (No Tilt)             │
│      Syarat: Mencapai 5x streak checklist berturut-turut.              │
│    • Musashi (武蔵) - Konsistensi Sang Legenda                         │
│      Syarat: Mencapai 10x streak checklist tanpa putus.                │
│    • Kensei (剣圣) - Santo Pedang Disiplin Tertinggi                   │
│      Syarat: Mencapai 15x streak checklist berturut-turut.             │
│                                                                        │
│ 3. KATEGORI JAM TERBANG & PERTEMPURAN (KASSEN - 合戦)                  │
│    • Hatsujin (初陣) - Pertempuran Perdana                             │
│      Syarat: Mencatat match pertama di aplikasi.                       │
│    • Hyakusen Renma (百戦錬磨) - Veteran Teruji                        │
│      Syarat: Mencatat total 25 & 50 match sepanjang masa.              │
│    • Hatamoto no Hokori (旗本の誇り) - Pengawal Elit                   │
│      Syarat: Berhasil meraih tier Hatamoto atau lebih tinggi.          │
└────────────────────────────────────────────────────────────────────────┘
```

### Visual & Interaksi UI
- **Banner Ringkasan**: Menampilkan jumlah kehormatan yang telah diraih (contoh: `🏆 6 dari 10 Kehormatan Samurai Terbuka`).
- **Badge Terbuka (Unlocked)**: Kartu dengan ornamen emas/aksen tier, border menyala lembut, ikon piala/pedang/perisai, dan keterangan tanggal/status aktif.
- **Badge Terkunci (Locked)**: Kartu elegan dengan indikator progress bar nyata (contoh: `Streak Saat Ini: 5 / 10`) dan ikon gembok samurai.

---

## 3. Arsitektur Teknis & Komponen

```
┌────────────────────────────────────────────────────────┐
│                   Data Model & Kalkulasi               │
│  - Model `SamuraiAchievement` (id, title, desc, icon)  │
│  - Helper evaluasi progress achievement otomatis dari  │
│    highestStreak, pastSeasons, currentTier, totalMatch │
└──────────────────────────┬─────────────────────────────┘
                           │
                           ▼
┌────────────────────────────────────────────────────────┐
│             RankScreen (3 Sub-Tab Navigation)          │
│  - RankSubTab enum: RP_HISTORY, SEASON_HISTORY,        │
│    ACHIEVEMENTS                                        │
│  - Header banner ringkasan total badge terbuka         │
│  - LazyColumn rendering kartu pencapaian per kategori  │
└────────────────────────────────────────────────────────┘
```

## 4. Rencana Verifikasi
1. **Verifikasi Visual**:
   - Pastikan teks subtitle pada kartu rank di **semua tier** tampil bersih tanpa embel-embel multiplier.
2. **Verifikasi Fungsional**:
   - Tab *Pencapaian* dapat diakses dengan lancar di samping *Riwayat Season*.
   - Evaluasi streak (misal streak 5x) dan tier Hatamoto I langsung membuka badge kehormatan yang sesuai secara realtime.
3. **Verifikasi Build & Test**:
   - Menjalankan `compile_applet` dan unit test lokal untuk menjamin bebas regresi.
