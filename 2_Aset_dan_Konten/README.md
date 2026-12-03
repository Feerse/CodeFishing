# 2. Aset dan Konten

Sumber kebenaran untuk semua gambar, audio, logo, dan data konten.

## Aset gambar/audio

Setelah mengubah aset, jalankan dari root repo:

    python3 2_Aset_dan_Konten/tools/sync_assets.py

Skrip menyalin ke `app/src/main/res` (gambar, audio), menyalin `peta_perairan.svg` ke `app/src/main/assets/peta`, membuat ulang `core/art/Art.kt`, dan menolak nama tidak valid (huruf kecil, angka, underscore, diawali huruf).

Ikon launcher memakai **Vector Drawable** `app/src/main/res/drawable/ic_launcher_foreground.xml` (dan `ic_launcher_monochrome.xml` untuk ikon bertema). Artwork diskalakan ke safe zone 72 × 72 dp di tengah kanvas 108 × 108 dp, jadi ikon tetap center dan utuh di semua bentuk masker (bulat, squircle, kotak, teardrop) serta semua kerapatan layar. Jangan mengganti layer foreground dengan bitmap: bitmap 432 px di `drawable-xxxhdpi` masih bergantung pada kepadatan perangkat dan mudah terzoom/terpotong di launcher tertentu.

`assets-source/10_Pendukung_UI/ic_logo_fg_launcher.png` kini hanya dipakai sebagai aset galeri (`Art.ic_logo_fg`) dan disalin ke `drawable-xxxhdpi/ic_logo_fg.png`. Jangan memindahkannya ke `drawable-nodpi`: berkas 432 px di `nodpi` dianggap 432 dp sehingga tampil terzoom.

Peta perairan vertikal dibuat ulang dengan:

    node 2_Aset_dan_Konten/tools/generate_peta_svg.js

Skrip tersebut menulis SVG sumber di `assets-source/01_Peta_Perairan/peta_perairan.svg` sekaligus salinan yang dibaca aplikasi di `app/src/main/assets/peta/peta_perairan.svg`.

| Folder | Isi |
|---|---|
| `assets-source/NN_Fitur/` | 197 PNG transparan (10 folder fitur + logo) + `peta_perairan.svg` + `ic_logo_fg_launcher.png`. Pakai PNG di kode: `Art.nama_file` |
| `audio/` | 17 audio: 6 musik latar (lagu utama + tema peta Pasifik/Antartika + trek khusus Boss/Akuarium) dan 11 efek suara |
| `logo/` | Logo resmi: SVG (sumber) dan PNG transparan |
| `tools/` | `sync_assets.py`, `generate_seed.js`, `generate_peta_svg.js` |

## Konten seed (Room)

Sumber kanonik: `konten/seed/*.json`.

    node 2_Aset_dan_Konten/tools/generate_seed.js

Generator membaca konten prototipe di `app/src/main/assets/content/`, lalu menulis:
- `2_Aset_dan_Konten/konten/seed/` — salinan untuk tim konten.
- `app/src/main/assets/seed/` — yang dibaca `SeedLoader` saat aplikasi pertama dibuka.

Isi seed: 20 stage, 18 materi, 110 soal, 110 komposisi kuis, 58 ikan, dan 7 misi Sandbox. Setelah mengubah seed, naikkan `SeedLoader.SEED_VERSION` di `core/db/SeedLoader.kt` agar konten diperbarui saat aplikasi dibuka kembali.

Semua 58 ikan punya aset berwarna `ikan_<slug>` dan siluet `ikan_terkunci_<slug>`. Fauna non-ikan (penguin, seal, albatros, krill, gurita) digambar dengan jalur `lapisan` di `generate_ikan.py`.

## Audio

| Nama | Dipakai untuk (`Sfx` di `core/audio/AudioManager.kt`) |
|---|---|
| `bgm_umum` | Trek "Laut"; lagu utama **bawaan** dan pilihan bebas di Pengaturan |
| `bgm_jepang` | Tema peta Pasifik (stage 1-10, termasuk kuis); juga pilihan bebas lagu utama |
| `bgm_piano` | Tema peta Antartika (stage 11-20, termasuk kuis); pilihan lagu utama terbuka setelah Pasifik selesai |
| `bgm_klasik` | Pilihan bebas lagu utama |
| `bgm_badai` | Khusus stage Boss; dipakai otomatis di layar Boss, tidak muncul di daftar pilihan |
| `bgm_aquarium` | Ambience air khusus layar Akuarium (diputar lebih pelan); tidak muncul di daftar pilihan |
| `sfx_klik_1` / `sfx_klik_2` | Klik biasa / hamburger, drawer, tombol utama (`sfx_klik_1` kini versi final UI_Click1.mp3, bukan .ogg kasar) |
| `sfx_benar` / `sfx_salah_1` / `sfx_salah_2` | Jawaban benar / salah / stage gagal |
| `sfx_error` | Kode Sandbox error |
| `sfx_cipratan` | Lempar kail |
| `sfx_sukses_4` / `_2` / `_1` / `_3` | Ikan baru / misi selesai / stage lulus / 3 bintang dan Boss |

Pemetaan ke peristiwa adalah usulan awal; ubah di enum `Sfx`. Layar non-peta memakai lagu utama (bawaan: Laut) yang bisa diganti di Pengaturan; peta Pasifik memakai Jepang, peta Antartika memakai Piano (termasuk kuis), Boss memakai Badai, dan Akuarium memakai ambience-nya sendiri. Pilihan lagu, volume, dan saklar disimpan di `AudioStore` (`SharedPreferences` `codefishing_audio`).

Lihat semua gambar di app: build debug, Pengaturan, Galeri Aset.
