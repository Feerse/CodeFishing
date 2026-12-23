# CodeFishing

Game Android edukasi offline untuk satu pemain: **belajar Python sambil memancing**. Proyek PPBM Kelompok 1. Kotlin + Jetpack Compose + Room + AndroidSVG.

- **Mode Belajar (Pemula)**: peta perairan SVG vertikal yang digeser, 10 stage Python, kuis 15 soal per stage (boss 20), umpan (nyawa), lulus 12/15 dan boss 16/20, koleksi ikan.
- **Mode Expert (Sandbox)**: tulis program Python subset untuk menggerakkan kapal dan menyelesaikan 7 misi, hasil tampil inline, dinilai bintang dan XP per ekor.
- **Akuarium** dan **Koleksi 48 ikan**: 15 ikan berilustrasi dan 33 placeholder “Segera hadir — menunggu aset”.
- **Tantangan harian** dan umpan emas.
- Sepenuhnya offline; aplikasi tidak meminta izin internet.

## Lima folder tim

| # | Folder tim | Isi di repo | Kode Kotlin ada di |
|---|---|---|---|
| 1 | [`1_Frontend_Compose`](1_Frontend_Compose/README.md) | Panduan tim | `app/src/main/java/com/example/codefishing/frontend/` (14 layar, toolbar, drawer, bottom nav, komponen) |
| 2 | [`2_Aset_dan_Konten`](2_Aset_dan_Konten/README.md) | **Sumber** gambar, audio, logo, JSON seed, generator | hasil sinkron ke `app/src/main/res` dan `app/src/main/assets/seed` |
| 3 | [`3_Logika_Mode_Pemula`](3_Logika_Mode_Pemula/README.md) | Panduan tim | `.../pemula/` (kuis, umpan, level, kelangkaan/bonus ikan) |
| 4 | [`4_Logika_Mode_Expert`](4_Logika_Mode_Expert/README.md) | Panduan tim | `.../expert/` (dunia sandbox, interpreter Python subset, evaluasi misi, bintang) |
| 5 | [`5_Desainer_UIUX`](5_Desainer_UIUX/README.md) | Prototipe HTML, panduan desain | `.../ui/theme/` (warna, font) |

Kode bersama (navigasi, audio, Room/ERD, seed) ada di `.../core/` dan dikelola manajer repo (Alief).

> Folder 1, 3, 4 sengaja hanya berisi panduan, karena kode Android harus berada di dalam `app/` agar Gradle bisa membangunnya.

## Instal langsung di HP (tanpa Android Studio)

Unduh APK dari halaman **[Releases](https://github.com/Feerse/CodeFishing/releases/latest)**, lalu buka berkasnya di HP. Tidak perlu memasang Android Studio atau menghubungkan kabel.

| Berkas | Ukuran | Untuk |
|---|---|---|
| `CodeFishing-1.0-release.apk` | ±25 MB | **Disarankan** — sudah dioptimalkan (R8 + baseline profile), paling ringan dan paling mulus |
| `CodeFishing-1.0-debug.apk` | ±38 MB | Pengujian/QA — lebih lambat karena tanpa optimasi, menyertakan panel cheat khusus debug |

Syarat: Android 8.0 (API 26) ke atas. Saat pertama memasang dari luar Play Store, izinkan **Instal dari sumber tidak dikenal** untuk aplikasi file manager atau browser yang dipakai.

## Menjalankan

1. Buka folder ini di Android Studio, tunggu Gradle sync (butuh internet pertama kali).
2. Pilih emulator/HP (Android 8.0+), klik Run.
3. Tes logika: `./gradlew test`.
4. Build APK debug: `./gradlew assembleDebug`.

### Catatan rilis

Database Room sudah mencapai versi 6 dengan migrasi bertahap non-destruktif, jadi data pemain dari versi lama (termasuk progres stage, umpan, bintang misi, koleksi, dan ikan) tetap aman saat aplikasi diperbarui. Fitur terbaru: pengingat pakan harian jam 09:00 dengan izin notifikasi Android 13+, pengecualian optimasi baterai (mode hemat daya), laporan ikan mati dengan karantina 24 jam, serta animasi transisi siang-malam yang langsung terlihat di Beranda setelah mengganti tema.

## Dokumen

[Pembagian tugas](docs/PEMBAGIAN_TUGAS.md) · [Cara kontribusi Git](CONTRIBUTING.md) · [Navigasi 14 layar](docs/NAVIGASI.md) · [Aturan game](docs/ATURAN_GAME.md)

Skema database mengikuti `CodeFishing_DFD_ERD.md`: 16 tabel + 2 view Room. Konten kanonik ada di `2_Aset_dan_Konten/konten/seed/` dan dimuat oleh `core/db/SeedLoader`.
