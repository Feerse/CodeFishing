# 3. Logika Mode Pemula (Mode Belajar)

Kode: `app/src/main/java/com/example/codefishing/pemula/`

- `QuizEngine.kt`: model soal/pilihan dan sesi 15 soal (benar, combo, XP, lulus).
- `BaitRules.kt`: aturan umpan dalam satuan **setengah kail** — 5 kail = 10 setengah kail, tiap jawaban salah memotong ½, pulih ½ per 7,5 menit (1 kail penuh = 15 menit), plus perhitungan sisa waktu ½ kail berikutnya dan waktu sampai semua penuh.
- `UrutanSoal.kt`: mengacak urutan soal untuk setiap sesi, termasuk percobaan pertama.
- `LevelRules.kt`: level = XP/100 + 1, rank, progres level, bobot ikan, tier, bonus combo 3/4/5.
- `QuizSession.kt`: pembungkus lama; aplikasi utama memakai `GameRepository` dan `KuisScreen`.
- `Kelangkaan.kt`: label/warna kelangkaan.

Aturan lengkap: `docs/ATURAN_GAME.md`. Tes: `app/src/test/.../AturanGameTest.kt`, `BaitRulesTest`, `UrutanSoalTest`, `QuizSessionTest`, `SesiKuisJsonTest`.

Status: aturan sudah terhubung ke Room melalui `core/data/GameRepository`: progres stage, riwayat jawaban, XP, umpan, koleksi, bonus combo, Arwana, Hiu Merah, dan tantangan harian. Umpan disimpan dalam satuan setengah kail (`umpan.sisa` 0..10); migrasi Room v3→v4 mengalikan nilai lama dengan 2 agar umpan pemain tidak hilang.

Sumber soal kanonik ada di `2_Aset_dan_Konten/konten/seed/soal.json`; komposisi 15 soal per stage (20 untuk boss) di `komposisi_kuis.json`.
