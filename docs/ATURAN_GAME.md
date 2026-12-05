# Aturan game CodeFishing

Dokumen ini adalah acuan perilaku yang sudah diterapkan di kode Room + Compose.
Semua permainan berjalan **offline** di perangkat; aplikasi tidak meminta izin internet.

## Mode Belajar (tim Logika Mode Pemula)

- 20 stage dalam dua peta: **Samudra Pasifik** (stage 1-10, stage 10 = Boss) dan **Antartika** (stage 11-20, stage 20 = Boss). Antartika terbuka setelah seluruh stage 1-10 selesai; belum ada perairan lain.
- Tiap stage: Materi (satu kalimat, contoh kode, keluaran) lalu Kuis **15 soal** pilihan ganda (**20 soal** untuk Boss).
- **Konfirmasi jawaban**: mengetuk opsi hanya menandai pilihan (kail dilempar), jawaban belum tersubmit. Pemain harus menekan **Ya, kunci jawaban** pada lembar konfirmasi; **Periksa lagi** membatalkan tanpa mengunci jawaban atau mengubah umpan.
- **Animasi memancing**: di atas soal ada adegan vektor yang mengikuti studi kasus stage. Kapal/dermaga memakai joran lentur dengan tali, pelampung, dan kail berumpan cacing yang digambar kode (ilustrasi tidak lagi memuat alat), perahu cadik melempar jala, penyelam membidik lalu menembak tombak setelah ikan berenang masuk, lubang es memakai tali vertikal, bubu memakai tali pengangkat, dan boss trawler memakai pukat. Animasi aksi baru berjalan saat jawaban dikunci (bukan saat memilih opsi). Ikan tidak tampil saat adegan tenang dan menghilang setelah ditarik.
- **Studi kasus per peta**: setiap peta memakai studi kasus yang sama (kapal, dermaga, cadik, penyelam, bubu, boss) tetapi ilustrasinya menyesuaikan lokasi. Peta Antartika memakai varian `*_antartika` (bongkahan es, gunung es di cakrawala, salju, aurora) dengan titik jangkar dan animasi yang sama. Memancing di lubang es adalah ciri khas Antartika (stage 12, 15, 19); Pasifik stage 5 memakai kapal. Pemetaan ada di `MemancingAdegan.kt`. **Tema terang memakai suasana memancing pagi** (`adegan_*_pagi` + peta `_terang`), tema gelap tetap memancing malam; aktor, alat, dan titik jangkar sama di kedua varian.
- **Ikan dan kelangkaan**: bingkai kartu, aura, dan lambang tier berbeda bentuknya (bukan hanya warna). Lihat `Kelangkaan.kt`: Biasa polos, Langka siku kristal + permata, Epik cincin ganda + bintang mengorbit, Legenda bingkai emas + mahkota + sinar, Mitos bingkai pelangi berputar + api + pusaran.
- **Umpan (kail/nyawa)**: tampil sebagai **5 kail**, tetapi setiap kail punya dua tingkat (setengah kail), jadi totalnya **10 setengah kail**. Setiap jawaban salah yang dikunci memotong **½ kail**; jawaban benar tidak memotong. Kail pulih **½ setiap 7,5 menit** (1 kail penuh = 15 menit, dari kosong sampai penuh = 75 menit). Angka di indikator memakai satuan kail (`3½/5`), dan ikon setengah tampil dengan separuh gambar menghitam. Mengetuk indikator membuka ringkasan waktu: ½ kail berikutnya, 1 kail penuh, dan total sampai semua penuh.
- **Kail habis**: bila sisa kail mencapai 0 di tengah kuis, pembahasan jawaban terakhir tetap tampil sebentar, lalu overlay **Kail habis** muncul. Stage dicatat sebagai percobaan gagal (tanpa XP/ikan/bonus), sesi dihapus, dan kuis harus diulang dari soal 1. Stage baru tidak bisa dimulai selama kail masih 0. Kail habis tepat di soal terakhir tetap membuat stage gagal walau skor sudah mencukupi.
- **Lulus stage**: stage biasa lulus bila benar **≥ 12 dari 15 soal (75% → skor 80)**. **Boss Stage 10 dan Stage 20 lulus di 16 dari 20 (80% → skor 80)**. Skor stage = benar/jumlah soal × 100.
- Lulus membuka stage berikutnya. Skor terbaik, combo tertinggi, dan percobaan disimpan di `progres_stage`.
- **Transisi berlayar antar-stage**: menekan **Stage Berikutnya** / **Menuju Boss** menutup seluruh layar dengan animasi kapal berlayar (`TransisiStage`, ±2,2 dtk) sebelum layar Materi/Boss baru dipasang. Pasifik memakai laut tropis, Antartika laut es; reduce motion hanya memudar singkat. Animasi tidak dipicu tombol lain (Coba Lagi, Kembali ke Peta, pindah tab).
- **Layar Kuis dan Sandbox memakai satu kolom maks. 480 dp yang dipusatkan** (layar umum lain 560 dp) supaya tablet tidak melar. **Kuis** menggulir sebagai satu halaman: kepala ringkas dua baris (nama stage + XP, lalu progres + nomor soal), adegan memancing, kartu soal + kode, empat pilihan **A–D bertumpuk selebar layar**, lalu pembahasan. Setelah jawaban dikunci, adegan pancingan ditonton sampai ikan tertangkap atau kail putus, baru halaman bergeser otomatis ke kartu pembahasan; tiap pilihan ikut menampilkan penjelasan singkat (benar/salah) dari data kuis. Lencana peringatan boss hanya muncul ±2,2 dtk lalu memudar. **Sandbox** menyembunyikan papan misi saat keyboard terbuka (bukan mengecilkannya) dan menggantinya dengan baris `Misi X · judul` + tombol **Peta** yang membuka papan layar penuh; menekan **Jalankan** menutup mode mengetik supaya papan inline dan animasi kapal kembali terlihat, sedangkan menutup peta mengembalikan fokus dan keyboard sehingga mode mengetik tetap berjalan (`TataLetakResponsif`).
- **Dua peta**: gerbang di ujung Samudra Pasifik membuka peta Antartika setelah stage 1-10 selesai. Chip kiri atas di peta Antartika kembali ke Pasifik, dan progres dihitung per peta (`x/10`).
- **Sesi kuis tersimpan otomatis**: posisi soal, urutan soal, urutan opsi, jumlah benar/salah, combo, dan XP sesi disimpan sementara. Ikon kompas di Peta menggeser peta ke stage yang terakhir dikerjakan; membuka stage tersebut lewat node/Berlayar melanjutkan tepat di soal terakhir. Sesi dihapus setelah kuis selesai atau gagal karena kail habis, sehingga mengulang stage dimulai dari soal 1.
- **Mengetuk node di Peta** memindahkan kapal ke node itu dan membuka lembar info. Stage yang sudah selesai menampilkan tombol **Coba Tantang Ulang** untuk mengulang kuisnya.
- **Pengacakan soal**: urutan soal **selalu diacak**, termasuk pada percobaan pertama. Urutan opsi jawaban juga diacak per sesi dan disimpan di sesi, sehingga posisi jawaban tidak berpindah saat kuis dilanjutkan.
- Jawaban benar memberi **+10 XP** dan menaikkan combo; jawaban salah mereset combo ke 0. Satu stage normal maksimal 150 XP, boss 200 XP.
- Setiap stage memakai studi kasus (kapal, dermaga, selam, jala, es, bubu, trawler/boss).

### Ikan dan kelangkaan

Katalog berisi **58 ikan** dan seluruhnya sudah berilustrasi penuh (versi berwarna dan siluet terkunci): 20 ikan target stage (10 Pasifik + 10 Antartika), 33 tangkapan sampingan, dan 5 hadiah tantangan khusus.

| Kelangkaan | Warna | Cara dapat |
|---|---|---|
| Biasa | abu-abu | Ikan target Stage 1-7 dan 11-13 |
| Langka | biru | Jawaban benar beruntun 3 (Kerapu), 4 (Barakuda), 5 (Tenggiri) |
| Epik | ungu | Ikan target Stage 8-9 dan 14-18 |
| Legenda | emas | Gabus Stage 10, Naga Laut Stage 19, Paus Biru Stage 20; Arwana setelah seluruh stage 1-10 lulus |
| Mitos | merah | Gabus/Paus Biru saat boss sempurna (naik satu tier); Hiu Merah setelah seluruh 10 stage Pasifik sempurna (skor 100) |

- **Tangkapan sampingan**: setiap stage yang lulus punya peluang **35%** memberi satu ikan tambahan. Stage Pasifik (1–10) mengundi ikan Biasa/Langka, stage Antartika (11–20) mengundi Epik/Legenda/Mitos. Ikan yang sudah dimiliki tetap bisa muncul lagi; duplikat menambah jumlah dan bisa menaikkan bobot terbesar.

Urutan 25 ikan inti (target stage dan hadiah khusus): Teri, Bandeng, Bawal, Mujair, Nila, Lele, Patin, Gurame, Sepat, Krill, Penguin, Seal, Orca, Albatros, Hiu Paus, Lumba-lumba, Gurita, Naga Laut, Paus Biru, Gabus, Kerapu, Barakuda, Tenggiri, Arwana, Hiu Merah.
33 ikan tangkapan sampingan (Kakap Merah sampai Hiu Putih Raksasa) tidak menjadi target stage; kartunya menampilkan petunjuk cara mendapatkannya (perairan Pasifik atau laut dalam).
Karena satu stage normal berisi 15 soal (boss 20), ambang combo bonus tetap 3/4/5 dan semua bonus yang tercapai diberikan pada hasil stage.

Ikan yang sama boleh ditangkap berulang; jumlah, bobot terbesar, tier terbaik, dan level/kenyang disimpan di `koleksi_ikan`.

- **Nama panggilan Akuarium**: nama bisa diubah saat ikan diketuk di Akuarium dan disimpan **per ekor**, jadi beberapa ikan sejenis bisa punya nama berbeda. Nama custom **menggantikan** nama spesies pada satu label di bawah ikan; jika nama dikosongkan, nama spesies yang tampil. Nama menempel pada baris ikan di akuarium sehingga tidak berubah saat ikan lain ditambah/dikeluarkan.
- **Kapasitas dan isi Akuarium**: akuarium menampung maksimal 10 ekor. Pemain menambah atau mengurangi ikan dari detail ikan di Koleksi, lalu bisa mengeluarkan ikan tertentu dari detail ikan di Akuarium. Mengeluarkan ikan **tidak mengurangi koleksi**. Setelah pembaruan aplikasi, akuarium mulai kosong dan diisi ulang oleh pemain.
- **Kenyang di Akuarium**: status kenyang tetap disimpan per spesies. Memberi makan satu ekor memengaruhi seluruh ekor spesies yang sama, termasuk yang belum dipajang.

### Tantangan harian

- Satu target ikan per tanggal, dipilih dari ikan yang stage-nya sudah selesai (fallback Stage 1).
- Target dianggap selesai saat ikan tersebut **ditambahkan ke koleksi pada hari itu** (lewat stage atau Sandbox).
- Hadiah **1 umpan emas** harus diklaim manual dari Beranda.
- Umpan emas juga bisa ditukar menjadi **1 kail penuh** (2 setengah kail) saat kail belum penuh.

## Mode Expert / Sandbox (tim Logika Mode Expert)

Pemain menulis subset Python lalu menjalankan misi secara offline. Kapal bergerak pada petak laut sesuai kode; setiap eksekusi disimpan di `hasil_program` dan `hasil_tangkapan`.

- **Kunci akses**: Sandbox terbuka setelah **5 stage Mode Belajar selesai**, atau langsung bila pemain memilih **“Saya sudah bisa Python”** pada pertanyaan terakhir Pengenalan (disimpan sebagai `pengalaman_python = MAHIR`). Selama terkunci, layar Sandbox menampilkan gerbang progres, tombol ke Mode Belajar, dan tombol buka manual dengan satu konfirmasi (`sandbox_dibuka_manual`). Status ini tidak ikut terhapus saat reset progres.

- Biaya waktu (ticks): `gerak(arah)` = **1**, `lempar()` = **1**, `lihat()` = **0**. `gerak` yang menabrak tepi tetap dihitung 1 tick.
- **Bintang** (par = waktu acuan): ticks ≤ par → 3 bintang; ticks ≤ ceil(par × 1,5) → 2 bintang; selain itu 1 bintang. Misi tanpa par: 3 bintang bila berhasil.
- **Bonus 3 bintang**: misi yang **pertama kali** mencapai 3 bintang memberi **40 XP** tambahan (sekali per misi). Bonus dicatat bersama XP misi dan XP per ekor.
- **Sebelas misi** mengajarkan topik bertahap: `gerak()`/`lempar()` (m1-m2), `for` + sapuan papan (m3-m4), `lihat()` + target spesies (m5), `def` (m6), `while` (m7), `jumlah()` (m8), `get_x()`/`get_y()` (m9), `print()` (m10, tujuan `cetak` = semua ikan tertangkap dan ada output), dan **Bebas** (m11, tanpa par) untuk eksperimen. Par dikalibrasi dari rute terpendek sehingga 3 bintang menuntut program yang rapi.
- **Papan misi tampil penuh saat tidak mengetik**: sebelum program dijalankan, papan menampilkan posisi awal kapal, ikan, dan sampah; setelah dijalankan, papan menampilkan posisi akhir kapal beserta status misi. Saat pemain mengetik, papan hilang dari susunan supaya editor lega; baris `Misi X · judul` dengan tombol **Peta** membuka studi kasus layar penuh (papan besar + tombol Tutup) tanpa menutup editor; setelah peta ditutup, keyboard dan fokus editor dipulihkan sehingga pemain lanjut mengetik.
- **Panduan Expert (guidebook)**: bottom sheet dengan tiga tab — **Perintah** (fungsi game, biaya tick, nilai balik, contoh), **Sintaks** (subset Python, error umum, fitur yang belum didukung), dan **Misi** (tujuan, par, bintang, hint semua misi). Bisa dibuka dari daftar misi, kartu Petunjuk, dan kartu hasil error. Tab Misi juga bisa dipakai untuk berpindah misi tanpa keluar editor.
- **Tombol sisip cepat**: baris chip di bawah editor menyisipkan `Tab` (4 spasi), `gerak()`, `lempar()`, `lihat()`, `if`, `for`, `def`, arah, operator, dan potongan lain di posisi kursor. Kursor otomatis berada di dalam `()` atau `range()` pada potongan yang sesuai.
- **Auto-indent**: menekan Enter menyalin indentasi baris sebelumnya dan menambah 4 spasi setelah baris yang berakhir `:`. Tab fisik pada keyboard eksternal berfungsi; Shift+Tab mengurangi 4 spasi.
- **Tombol Kode Awal**: mengembalikan editor ke `kode_awal` misi aktif — snippet starter, bukan solusi — lalu menghapus hasil run dan mengembalikan papan ke status SIAP. Muncul pesan “Kode awal dimuat.” atau “Kode memang sudah memakai contoh awal.” jika kode sudah sama.
- **Kode contoh panduan diuji**: setiap contoh di `PanduanExpert` dijalankan lewat `SandboxEngine` pada unit test agar dokumentasi tidak melenceng dari perilaku interpreter.
- **Tombol Misi Berikutnya** ada di lembar hasil setelah misi dinyatakan berhasil, sehingga pemain bisa langsung lanjut ke misi berikutnya tanpa kembali ke daftar. Ringkasan singkat (status, tick, tangkapan, bintang, XP) tetap tampil di bawah papan dan membuka lembar hasil yang sama. Pada misi terakhir (Bebas), tombol menjadi **Kembali ke Daftar**.
- **Hasil lengkap di bottom sheet**: ringkasan misi, nomor baris error, output, dan jejak gerak ada di lembar hasil agar tidak mendorong editor keluar layar. Pemain tetap bisa langsung mengubah kode dan mencoba lagi setelah menutup lembar — tidak ada perpindahan layar.
- **XP Sandbox diberikan per ekor** sesuai `nilai_xp` ikan yang berhasil diangkat, tetapi hanya **sekali untuk setiap pasangan misi + spesies** dan hanya bila misinya sukses. XP misi (`xp_reward`) hanya diberikan saat misi pertama kali sukses. Mengulang misi tetap mengisi Akuarium/Koleksi, namun tidak lagi menambah XP sehingga XP tidak bisa dipanen tanpa batas.
- Draf kode per misi disimpan selama aplikasi berjalan, sehingga kode tidak kembali ke contoh saat berpindah misi/layar.
- Misi gagal/error menampilkan penjelasan, **nomor baris dan potongan baris yang bermasalah** (mis. `Baris 3 · lempar()x`) karena editor tidak memakai nomor baris. Misi berhasil menampilkan waktu, ikan, sampah (jika ada), keluaran `print`, dan jejak gerak.
- **Isi petak tertutup sebelum diperiksa**: papan menampilkan tanda `?` di setiap petak sampai program berjalan. Petak hanya terbuka bila pernah **`lihat()`** atau **`lempar()`**, dan terbuka bertahap mengikuti tick saat replay; `gerak()` tidak membuka apa pun. Sebelumnya seluruh posisi ikan dan sampah terlihat dari awal sehingga rute optimum bisa dihafal lalu ditulis apa adanya tanpa algoritma — `lihat()` yang gratis (0 tick) kini menjadi cara membuka peta. Posisi sampah pun tidak digambar sebelum diperiksa.
- Ikan yang tertangkap di Sandbox masuk ke Akuarium/Koleksi; hasil gagal tetap dicatat sebagai riwayat.
- Pada **m5**, mengangkat sampah juga menggagalkan misi, bukan hanya menangkap ikan lain.
- Batas aman eksekusi adalah 1000 tick dan 10.000 langkah.

| Id | Misi | Grid | Tujuan | Par |
|---|---|---|---|---|
| m1 | Lempar pertama | 3x3 | Tangkap 1 ikan | 2 |
| m2 | Sebaris ikan | 5x5 | Tangkap 5 ikan di baris bawah | 14 |
| m3 | Sapu seluruh petak | 4x4 | Tangkap semua ikan (16) | 48 |
| m4 | Pilih-pilih | 5x5 | Tangkap semua nila, jangan angkat sampah | 36 |
| m5 | Berburu gurame | 6x6 | Tangkap semua gurame, jangan yang lain | 40 |
| m6 | Fungsi panen | 4x4 | Tangkap semua ikan memakai `def` | 36 |
| bebas | Bebas | 6x6 | Bebas: tangkap sesukamu untuk mengisi akuarium | tanpa par |

Tata letak petak ada di `2_Aset_dan_Konten/konten/seed/misi.json` (field `cells`), dan disalin ke `app/src/main/assets/seed/misi.json` oleh generator.

## Progres, reset, dan penyimpanan

- Data permainan (16 tabel + 2 view ERD) disimpan di Room `codefishing.db`.
- Onboarding dan preferensi audio tetap memakai SharedPreferences agar tema/pengenalan tidak ikut terhapus saat reset. Pengaturan audio (saklar musik/efek, volume, lagu global) tinggal di berkas `codefishing_audio` tersendiri lewat `AudioStore`.
- Reset progres menghapus progres stage, koleksi, hasil program, tantangan harian, dan riwayat jawaban; pengaturan tetap disimpan.
- Seed konten dimuat sekali dari `app/src/main/assets/seed/`. Naikkan `SeedLoader.SEED_VERSION` bila konten berubah.
