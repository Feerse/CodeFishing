package com.example.codefishing.core.i18n

/**
 * Padanan bahasa Inggris untuk teks antarmuka.
 *
 * Kunci peta ini adalah teks Indonesianya, sama seperti yang dipakai `t("...")` di layar. Teks
 * yang tidak tercantum di sini otomatis tampil dalam bahasa Indonesia, jadi daftar ini boleh
 * bertumbuh bertahap tanpa membuat layar kosong.
 *
 * Yang diterjemahkan hanya teks antarmuka. Soal kuis, materi pelajaran, nama ikan, dan teks
 * keluaran program sengaja tetap berbahasa Indonesia.
 */
internal object KamusInggris {
    val peta: Map<String, String> = mapOf(
        // Navigasi dan judul layar
        "CodeFishing" to "CodeFishing",
        "Home" to "Home",
        "Peta" to "Map",
        "Expert" to "Expert",
        "Mode Belajar" to "Learn Mode",
        "Mode Expert" to "Expert Mode",
        "Pilih Mode" to "Choose Mode",
        "Peta Perairan" to "Waters Map",
        "Materi" to "Material",
        "Kuis" to "Quiz",
        "Hasil Stage" to "Stage Results",
        "Hasil Program" to "Program Results",
        "Koleksi" to "Collection",
        "Pengaturan" to "Settings",
        "Umpan Habis" to "Out of Bait",
        "Stage Boss" to "Boss Stage",
        "Akuarium" to "Aquarium",
        "Pengenalan" to "Introduction",
        "Galeri Aset" to "Asset Gallery",
        "Galeri Aset (debug)" to "Asset Gallery (debug)",
        "Buka menu" to "Open menu",

        // Home
        "Belajar Python sambil memancing" to "Learn Python while fishing",
        "Nakhoda Python" to "Python Skipper",
        "Level" to "Level",
        "Level {} · {}" to "Level {} · {}",
        "{} XP" to "{} XP",
        "{} umpan" to "{} bait",
        "{} emas" to "{} gold",
        "{} stage" to "{} stages",
        "Tantangan Harian" to "Daily Challenge",
        "Tangkap {}" to "Catch {}",
        "Klaim" to "Claim",
        "Hadiah hari ini sudah diklaim." to "Today's reward is already claimed.",
        "Selesai! Klaim 1 umpan emas." to "Done! Claim 1 golden bait.",
        "Umpan emas didapat dari tantangan harian." to "Golden bait comes from the daily challenge.",
        "Lanjutkan perjalanan" to "Continue the journey",
        "Petualangan Baru" to "New Adventure",
        "Stage {} · {}" to "Stage {} · {}",
        "Mulai Main" to "Start Playing",
        "Lanjutkan" to "Continue",
        "Koleksi {}/{} ikan" to "Collection {}/{} fish",
        "Semua ikan sudah berilustrasi. Lengkapi koleksimu!" to
            "Every fish now has artwork. Complete your collection!",
        "Selesaikan stage atau tangkap di Sandbox." to "Finish a stage or catch fish in the Sandbox.",
        "Hiu Merah" to "Red Shark",
        "Logo CodeFishing" to "CodeFishing logo",

        // Pilih Mode
        "Mau memancing bagaimana?" to "How do you want to fish?",
        "PILIH PERAN" to "CHOOSE A ROLE",
        "Belajar" to "Learn",
        "Sandbox" to "Sandbox",
        "2 peta · 20 stage · kuis pilihan ganda" to "2 maps · 20 stages · multiple-choice quizzes",
        "6 misi · mode bebas" to "6 missions · free mode",
        "Pemula" to "Beginner",
        "Nakhoda" to "Skipper",
        "Pilih mode Belajar" to "Choose Learn mode",
        "Pilih mode Sandbox" to "Choose Sandbox mode",
        "Pilih mode untuk mulai" to "Choose a mode to start",

        // Peringkat dan tier
        "Semut Laut" to "Sea Ant",
        "Ikan Kecil" to "Small Fish",
        "Nelayan" to "Fisherman",
        "Kapten" to "Captain",
        "Albatros" to "Albatross",
        "Paus Biru" to "Blue Whale",
        "Biasa" to "Common",
        "Langka" to "Rare",
        "Epik" to "Epic",
        "Legenda" to "Legendary",
        "Mitos" to "Mythic",
        "Trik Nelayan" to "Fisherman Tips",
        "Boss Gabus" to "Gabus Boss",

        // Pengenalan
        "Semua soal dan kode memakai Python." to "Every question and code uses Python.",
        "Pilih umpan kode yang benar" to "Pick the right code bait",
        "Jawaban benar menangkap ikan." to "A correct answer catches a fish.",
        "Tulis programmu sendiri" to "Write your own program",
        "Mode Expert: kodemu menggerakkan kapal." to "Expert Mode: your code moves the ship.",
        "Kumpulkan ikan di akuarium" to "Collect fish in the aquarium",
        "Semua jalan offline, tanpa internet." to "Everything runs offline, no internet.",
        "Kenali menumu" to "Know your menu",
        "Menu di kiri atas membuka semua bagian. Bilah bawah memindahkanmu cepat antar bagian." to
            "The menu at the top left opens every section. The bottom bar moves you quickly between parts.",
        "Menu" to "Menu",
        "Lewati" to "Skip",
        "Mulai" to "Start",
        "Lanjut" to "Next",

        // Panduan maskot
        "Halo, aku Nakhoda!" to "Hi, I'm the Skipper!",
        "Aku akan menunjukkan cara berlayar sebentar, ya." to "Let me show you the ropes for a moment.",
        "Menu utama" to "Main menu",
        "Semua menu ada di sini: Home, Mode Belajar, Mode Expert, Akuarium, dan Pengaturan." to
            "Everything lives here: Home, Learn Mode, Expert Mode, Aquarium, and Settings.",
        "Pindah cepat" to "Switch quickly",
        "Gunakan bilah bawah untuk berpindah bagian tanpa kehilangan progres." to
            "Use the bottom bar to switch sections without losing progress.",
        "Mulai memancing" to "Start fishing",
        "Tekan Mulai Main untuk memilih cara bermain. Progresmu tersimpan otomatis." to
            "Tap Start Playing to choose how to fish. Your progress is saved automatically.",
        "Selamat berlayar!" to "Happy sailing!",
        "Panduan ini bisa diputar lagi kapan saja dari Pengaturan." to
            "You can replay this guide anytime from Settings.",
        "Langkah {} dari {}" to "Step {} of {}",
        "Putar panduan lagi" to "Replay guide",
        "Panduan singkat tentang menu dan tombol utama." to
            "A quick guide to the menu and main buttons.",

        // Materi dan kuis
        "Baca Materi" to "Read Material",
        "Mulai Kuis" to "Start Quiz",
        "Lanjutkan Kuis" to "Continue Quiz",
        "Lihat Hasil" to "View Results",
        "Soal {} dari {} · {}" to "Question {} of {} · {}",
        "Soal Berikutnya" to "Next Question",
        "Jawaban benar" to "Correct answer",
        "Jawaban salah" to "Wrong answer",
        "Ketuk jawaban, lalu konfirmasi untuk menguncinya." to "Tap an answer, then confirm to lock it in.",
        "Kunci jawaban ini?" to "Lock this answer?",
        "Ya, kunci jawaban" to "Yes, lock answer",
        "Jawaban yang sudah dikunci tidak dapat diubah. Setiap jawaban salah memotong ½ kail; kail habis berarti stage gagal dan diulang dari soal pertama." to
            "A locked answer cannot be changed. Every wrong answer costs ½ bait; running out means the stage fails and restarts from the first question.",
        "Menyimpan jawaban..." to "Saving answer...",
        "Benar {} · Salah {} · Combo {}" to "Correct {} · Wrong {} · Combo {}",
        "Tepat!" to "Correct!",
        "Belum tepat" to "Not quite",
        "Periksa lagi" to "Check again",
        "{} soal · lulus min. {}/{} · +{} XP" to "{} questions · pass with {}/{} · +{} XP",
        "Lulus dengan minimal {} dari {} jawaban benar." to "Pass with at least {} of {} correct answers.",
        "Siapkan dirimu. Stage ini adalah ujian akhir perairan." to
            "Get ready. This stage is the final exam for these waters.",
        "Ujian Boss" to "Boss Exam",
        "Ujian Boss · minimal {} dari {} benar" to "Boss Exam · at least {} of {} correct",
        "Mulai Ujian Boss" to "Start Boss Exam",

        // Hasil stage dan hasil program
        "Lulus" to "Passed",
        "Belum lulus" to "Not passed",
        "Belum Lulus" to "Not Passed",
        "Stage Selesai!" to "Stage Complete!",
        "Boss Dikalahkan!" to "Boss Defeated!",
        "Skor" to "Score",
        "Benar" to "Correct",
        "Benar:" to "Correct:",
        "Skor terbaik" to "Best score",
        "Skor terbaik stage ini belum tersedia. Selesaikan kuis untuk melihat hasil lengkap." to
            "This stage's best score is not available yet. Finish the quiz to see the full results.",
        "Rekor baru!" to "New record!",
        "Bonus combo" to "Combo bonus",
        "Tangkapan sampingan" to "Side catches",
        "{} · ikan baru" to "{} · new fish",
        "Ikan naik tier!" to "Fish tier up!",
        "Ikan baru masuk koleksi" to "New fish added to collection",
        "Ikan target tertangkap" to "Target fish caught",
        "Umpan −{} · {} jawaban salah" to "Bait −{} · {} wrong answers",
        "Menuju Boss" to "To the Boss",
        "Stage Berikutnya" to "Next Stage",
        "Coba Lagi" to "Try Again",
        "Kembali ke Peta" to "Back to Map",
        "Misi selesai" to "Mission complete",
        "Program belum berhasil" to "Program not successful yet",
        "Program Berhasil" to "Program Successful",
        "Program Belum Berhasil" to "Program Not Successful Yet",
        "Tick" to "Ticks",
        "Ikan" to "Fish",
        "Hasil tangkapan" to "Catch results",
        "OUTPUT" to "OUTPUT",
        "Kode terakhir" to "Last code",
        "Ubah Kode" to "Edit Code",
        "Misi Berikutnya" to "Next Mission",
        "Daftar Misi" to "Mission List",
        "Buka Akuarium" to "Open Aquarium",
        "Ikan hasil tangkapan sudah masuk koleksi." to "The caught fish is now in your collection.",
        "Perbaiki kode lalu jalankan lagi." to "Fix the code and run it again.",
        "Memuat hasil program..." to "Loading program results...",
        "Memuat statistik..." to "Loading statistics...",

        // Koleksi
        "Koleksi Ikan" to "Fish Collection",
        "{} dari {} jenis ikan sudah dikoleksi · akuarium {}/{} ekor" to
            "{} of {} fish species collected · aquarium {}/{} fish",
        "Hadiah khusus" to "Special rewards",
        "Pasifik" to "Pacific",
        "Khusus" to "Special",
        "{}/{} jenis" to "{}/{} species",
        "Didapat di {}" to "Found in {}",
        "Belum ada ikan" to "No fish yet",
        "Selesaikan stage atau jalankan misi Sandbox untuk mengisi koleksi." to
            "Finish a stage or run a Sandbox mission to fill your collection.",
        "Ikan terkunci" to "Locked fish",
        "Terkunci" to "Locked",
        "Belum ditemukan" to "Not discovered",
        "Dimiliki" to "Owned",
        "Belum" to "Not owned",
        "Belum dimiliki" to "Not owned",
        "Saring" to "Filter",
        "Disaring: {}" to "Filtered: {}",
        "Belum ada ikan yang dimiliki di sini" to "No owned fish here yet",
        "Tangkap ikan di stage atau Sandbox, lalu kembali ke koleksi." to
            "Catch fish in a stage or Sandbox, then come back to the collection.",
        "Semua ikan di sini sudah dimiliki" to "You own every fish here",
        "Coba pilih saringan tier atau peta lain untuk mencari ikan yang belum tertangkap." to
            "Try another tier or map filter to find fish you have not caught yet.",
        "Selesaikan tantangan untuk membuka ikan ini." to "Complete the challenge to unlock this fish.",
        "Jumlah ×{}" to "Amount ×{}",
        "Terberat {} kg" to "Heaviest {} kg",
        "Kenyang {}%" to "Fullness {}%",
        "×{} · {} kg" to "×{} · {} kg",
        "{} · {} di akuarium" to "{} · {} in the aquarium",
        "{} dari {} ekor di akuarium · {}/{} ekor terisi" to
            "{} of {} in the aquarium · {}/{} slots filled",
        "− Kurangi" to "− Remove",
        "+ Tambah" to "+ Add",
        "Akuarium penuh ({}/{}). Keluarkan ikan lain dulu." to "Aquarium is full ({}/{}). Remove another fish first.",
        "Semua ekor jenis ini sudah ada di akuarium." to "Every one of this species is already in the aquarium.",
        "Ikan ini belum ada di koleksi." to "This fish is not in your collection yet.",
        "Akuarium penuh. Keluarkan ikan lain dulu." to "Aquarium is full. Remove another fish first.",
        "Konsep: {}" to "Concept: {}",
        "Beri Makan" to "Feed",
        "Lihat di Akuarium" to "View in Aquarium",
        "Tutup" to "Close",
        "Tutup informasi ikan" to "Close fish info",
        "Lihat ikan {}" to "View fish {}",

        // Akuarium
        "0/{} ikan · tambah dari Koleksi" to "0/{} fish · add from Collection",
        "{}/{} ikan · akuarium penuh" to "{}/{} fish · aquarium full",
        "{}/{} ikan berenang di sini" to "{}/{} fish swimming here",
        "Akuarium masih kosong" to "Aquarium is still empty",
        "Tambahkan ikan dari koleksimu, maksimal {} ekor." to "Add fish from your collection, up to {} in total.",
        "Pilih dari Koleksi" to "Choose from Collection",
        "Jumlah ×{} · {} kg · kenyang {}%" to "Amount ×{} · {} kg · fullness {}%",
        "Beri Nama" to "Name",
        "Ganti Nama" to "Rename",
        "Kenyang berlaku untuk seluruh {} ekor {}." to "Fullness applies to all {} {} in this group.",
        "Keluarkan dari Akuarium" to "Remove from Aquarium",
        "Beri nama ikan" to "Name the fish",
        "Ganti nama ikan" to "Rename the fish",
        "Nama di akuarium" to "Aquarium name",
        "Contoh: Si Kumis" to "Example: Whiskers",
        "Nama ini akan menggantikan nama yang tampil di akuarium." to
            "This name replaces the one shown in the aquarium.",
        "Kembalikan nama asli" to "Restore original name",
        "Simpan" to "Save",
        "Batal" to "Cancel",
        "Keluar" to "Quit",
        "Keluar dari CodeFishing?" to "Leave CodeFishing?",
        "Kamu yakin ingin meninggalkan permainan? Progres dan kode yang sudah tersimpan tetap aman." to
            "Are you sure you want to leave the game? Your saved progress and code are kept.",
        "Keluarkan ikan?" to "Remove fish?",
        "{} akan dikeluarkan dari akuarium. Ikan tetap tersimpan di Koleksi." to
            "{} will be removed from the aquarium. The fish stays in your Collection.",
        "Keluarkan" to "Remove",
        "Beri Makan Semua" to "Feed All",

        // Peta
        "PILIH PETA" to "CHOOSE A MAP",
        "DAFTAR PETA" to "MAP LIST",
        "Samudra Pasifik" to "Pacific Ocean",
        "Lautan Antartika" to "Antarctic Ocean",
        "Segitiga Bermuda" to "Bermuda Triangle",
        "Segera hadir" to "Coming soon",
        "Stage 1-10" to "Stages 1-10",
        "Stage 11-20" to "Stages 11-20",
        "PERAIRAN ANTARTIKA" to "ANTARCTIC WATERS",
        "PERAIRAN BERIKUTNYA" to "NEXT WATERS",
        "ANTARTIKA" to "ANTARCTICA",
        "Antartika" to "Antarctica",
        "SEGITIGA BERMUDA" to "BERMUDA TRIANGLE",
        "SEGERA HADIR" to "COMING SOON",
        "BOSS" to "BOSS",
        "STAGE {}" to "STAGE {}",
        "STAGE {} · BOSS" to "STAGE {} · BOSS",
        "BOSS STAGE {}" to "BOSS STAGE {}",
        "Ketuk untuk lanjut" to "Tap to continue",
        "Titik awal pelayaran" to "Starting point of the voyage",
        "Kapal pemain" to "Player ship",
        "Gunung es" to "Iceberg",
        "stage selesai" to "stages completed",
        "Stage selesai" to "Stages completed",
        "Geser ke soal terakhir" to "Scroll to the last question",
        "Geser peta ke soal terakhir dikerjakan" to "Scroll the map to the last question answered",
        "Daftar peta. Peta aktif: {}" to "Map list. Active map: {}",
        "Tampilkan daftar peta. Peta aktif: {}" to "Show map list. Active map: {}",
        "Sembunyikan toolbar peta" to "Hide map toolbar",
        "Tampilkan daftar peta" to "Show map list",
        "Peta perairan Antartika, stage 11 sampai 20" to "Antarctic waters map, stages 11 to 20",
        "Peta perairan Samudra Pasifik, stage 1 sampai 10" to "Pacific Ocean map, stages 1 to 10",
        "Lihat info peta {}" to "View info for map {}",
        "Berlayar ke peta {}" to "Sail to map {}",
        "Peta {}, {}" to "Map {}, {}",
        "segera hadir, belum bisa dimainkan" to "coming soon, not playable yet",
        "terkunci" to "locked",
        "sedang dibuka" to "currently open",
        "ketuk untuk berlayar" to "tap to sail",
        "aktif" to "active",
        "selesai" to "completed",
        "rute terbuka" to "route open",
        "Selesai" to "Done",
        "Belum dimulai" to "Not started",
        "Berlayar" to "Sail",
        "Coba Tantang Ulang" to "Challenge Again",
        "Hadapi Boss" to "Face the Boss",
        "Selesaikan Stage {} untuk membuka rute ini." to "Finish Stage {} to open this route.",
        "Tutup info stage" to "Close stage info",
        "Stage {}, {}, {}, skor {} persen" to "Stage {}, {}, {}, score {} percent",
        "Gerbang Antartika, rute terbuka" to "Antarctica gate, route open",
        "Gerbang Antartika, terkunci" to "Antarctica gate, locked",
        "Tutup info gerbang" to "Close gate info",
        "Berlayar ke Antartika" to "Sail to Antarctica",
        "Dingin, es mengapung. Seluruh Samudra Pasifik selesai — rute ke 10 stage Antartika sudah terbuka." to
            "Cold, drifting ice. The whole Pacific Ocean is complete — the route to the 10 Antarctic stages is open.",
        "Dingin, es mengapung. Selesaikan seluruh stage 1-10 di Samudra Pasifik untuk membuka rute ini." to
            "Cold, drifting ice. Finish all stages 1-10 in the Pacific Ocean to open this route.",
        "Segitiga Bermuda, segera hadir. Ketuk untuk melihat pratinjau" to
            "Bermuda Triangle, coming soon. Tap to see the preview",
        "segera hadir · ketuk untuk pratinjau" to "coming soon · tap for preview",
        "Pratinjau Segitiga Bermuda: laut berkabut dengan segitiga bercahaya dan kapal hantu" to
            "Bermuda Triangle preview: foggy sea with a glowing triangle and a ghost ship",
        "Perairan paling misterius: kompas berputar tanpa arah, kabut menelan kapal, dan arus sulit ditebak. Di sinilah pelayaranmu setelah Antartika berlanjut." to
            "The most mysterious waters: a compass spinning with no direction, fog swallowing ships, and currents impossible to predict. This is where your voyage continues after Antarctica.",
        "Pelayaran Antartika selesai. Nantikan pembaruan berikutnya." to
            "The Antarctic voyage is complete. Stay tuned for the next update.",
        "Kemajuan Antartika: {}/{} stage. Selesaikan semuanya sebelum peta ini dibuka." to
            "Antarctica progress: {}/{} stages. Finish them all before this map unlocks.",
        "Tutup pratinjau Segitiga Bermuda" to "Close Bermuda Triangle preview",
        "Mengerti" to "Got it",

        // Transisi berlayar
        "BERLAYAR MENUJU" to "SAILING TO",
        "MENUJU STAGE BERIKUTNYA" to "SAILING TO THE NEXT STAGE",
        "Siapkan kailmu, petualangan baru menanti…" to "Get your rod ready, a new adventure awaits…",
        "Menembus perairan dingin…" to "Crossing into cold waters…",
        "Kembali ke perairan hangat…" to "Back to warmer waters…",
        "Berlayar menuju {}" to "Sailing to {}",

        // Umpan habis
        "Umpan habis" to "Out of bait",
        "Umpan tersedia: {}" to "Bait available: {}",
        "Tukar 1 umpan emas" to "Exchange 1 golden bait",
        "Umpan emas" to "Golden bait",
        "Hitung mundur pemulihan umpan" to "Bait recovery countdown",
        "Setiap jawaban salah memotong ½ kail. Kail pulih ½ setiap 7,5 menit, jadi 1 kail penuh butuh 15 menit." to
            "Every wrong answer costs ½ bait. Bait recovers ½ every 7.5 minutes, so one full bait takes 15 minutes.",
        "Kail habis" to "Out of bait",
        "Kail habis!" to "Out of bait!",
        "Kail habis…" to "Out of bait…",
        "Stage {} gagal. Kamu harus mengulang dari soal pertama." to
            "Stage {} failed. You must restart from the first question.",
        "Benar {} dari {}" to "Correct {} of {}",
        "Kail {} dari {}" to "Bait {} of {}",
        "Kail penuh" to "Bait full",
        "½ kail berikutnya" to "Next ½ bait",
        "½ kail berikutnya: {}" to "Next ½ bait: {}",
        "1 kail penuh" to "One full bait",
        "1 kail penuh: 15 menit" to "One full bait: 15 minutes",
        "Semua penuh" to "Fully refilled",
        "Semua penuh: {}" to "Fully refilled in {}",

        // Pengaturan
        "Bahasa" to "Language",
        "Bahasa antarmuka. Soal kuis dan materi pelajaran masih berbahasa Indonesia." to
            "Interface language. Quiz questions and lesson material stay in Indonesian.",
        "Tampilan" to "Appearance",
        "Preferensi" to "Preferences",
        "Pengembang" to "Developer",
        "Tentang" to "About",
        "Musik" to "Music",
        "Efek suara" to "Sound effects",
        "Getar (haptik)" to "Vibration (haptics)",
        "Pewarnaan sintaks" to "Syntax highlighting",
        "Lagu utama" to "Main track",
        "Volume musik" to "Music volume",
        "Lagu utama dipakai di Home, Koleksi, dan Sandbox. Peta Pasifik memakai Jepang, peta Antartika memakai Piano, dan stage Boss memakai Badai." to
            "The main track plays on Home, Collection, and Sandbox. The Pacific map uses Japan, the Antarctic map uses Piano, and the Boss stage uses Storm.",
        "Piano terbuka setelah seluruh stage Samudra Pasifik selesai." to
            "Piano unlocks after every Pacific Ocean stage is complete.",
        "Efek visual" to "Visual effects",
        "Berjalan sekarang: {}. Mode Otomatis menyesuaikan sendiri dari waktu frame perangkat." to
            "Running now: {}. Auto mode adapts to your device's frame time.",
        "Pilih tema terang, gelap, atau ikuti pengaturan perangkat. Bila warna berubah, kamu langsung dibawa ke Beranda." to
            "Pick light, dark, or follow the device setting. If the colors change, you are taken straight to Home.",
        "Ketajaman gambar tetap sama di semua pilihan. Yang berkurang hanya jumlah animasi dan partikel." to
            "Image sharpness stays the same in every option. Only the amount of animation and particles is reduced.",
        "Otomatis" to "Automatic",
        "Penuh" to "Full",
        "Hemat" to "Saver",
        "Ikuti kemampuan perangkat. Paling aman untuk semua HP." to
            "Follows the device's capability. Safest for any phone.",
        "Semua efek aktif. Pilih bila perangkat Anda kuat." to
            "All effects on. Pick this if your device is powerful.",
        "Efek dikurangi agar tetap mulus di perangkat kelas bawah." to
            "Fewer effects to stay smooth on low-end devices.",
        "Sistem" to "System",
        "Terang" to "Light",
        "Gelap" to "Dark",
        "Lihat Pengenalan" to "View Introduction",
        "Reset" to "Reset",
        "Reset progres" to "Reset progress",
        "Reset progres?" to "Reset progress?",
        "Semua progres stage, ikan, hasil program, tantangan harian, dan nama ikan akan dihapus. Pengaturan tetap disimpan." to
            "All stage progress, fish, program results, daily challenges, and fish names will be deleted. Settings are kept.",
        "Buka semua progres (debug)" to "Unlock all progress (debug)",
        "Buka semua progres?" to "Unlock all progress?",
        "Buka semua" to "Unlock all",
        "Mode Cheat (debug)" to "Cheat Mode (debug)",
        "Tambah 1.000 koin" to "Add 1,000 coins",
        "Tambah 10 pakan standar" to "Add 10 standard feed",
        "Tambah 10 pakan premium" to "Add 10 premium feed",
        "Isi umpan penuh" to "Refill bait",
        "Tambah 1.000 XP (+10 level)" to "Add 1,000 XP (+10 levels)",
        "Koin +1.000. Sekarang {} koin." to "Coins +1,000. Now {} coins.",
        "Pakan standar +10. Sekarang {} di tas." to "Standard feed +10. Now {} in the bag.",
        "Pakan premium +10. Sekarang {} di tas." to "Premium feed +10. Now {} in the bag.",
        "Umpan diisi penuh." to "Bait refilled.",
        "XP +1.000. Sekarang level {}." to "XP +1,000. Now level {}.",
        "Alat bantu pengembangan; tidak muncul di build rilis." to
            "Development tooling; not included in release builds.",
        "Semua stage akan ditandai selesai sehingga peta Antartika terbuka dan pratinjau Bermuda menampilkan progres penuh. Semua ikan juga masuk koleksi dan umpan diisi penuh. Skor terbaik yang sudah lebih tinggi tetap disimpan; gunakan \"Reset progres\" untuk mengembalikannya." to
            "All stages will be marked complete so the Antarctic map opens and the Bermuda preview shows full progress. Every fish is also added to the collection and bait is refilled. A higher existing best score is kept; use \"Reset progress\" to clear it.",
        "Terbuka: {} stage, {} ikan baru, +{} XP." to "Unlocked: {} stages, {} new fish, +{} XP.",
        "CodeFishing · offline · data tersimpan di perangkat" to
            "CodeFishing · offline · data stored on device",

        // Mode Expert / Sandbox
        "Tulis Python, gerakkan kapal, tangkap ikan. Batas 1000 tick." to
            "Write Python, move the ship, catch fish. 1000 tick limit.",
        "Tulis Python, gerakkan kapal, tangkap ikan." to
            "Write Python, move the ship, catch fish.",
        "{} misi" to "{} missions",
        "Batas {} tick" to "{} tick limit",
        "{} / {} bintang" to "{} / {} stars",
        "Sempurna" to "Perfect",
        "Bintang Expert" to "Expert stars",
        "Misi Expert" to "Expert missions",
        "Panduan Expert" to "Expert Guide",
        "Perintah, sintaks Python, dan petunjuk semua misi" to
            "Commands, Python syntax, and hints for every mission",
        "Referensi perintah, sintaks Python, dan petunjuk semua misi. Kamu tidak perlu keluar dari editor." to
            "Command reference, Python syntax, and hints for every mission. You never have to leave the editor.",
        "Buka" to "Open",
        "Misi {}" to "Mission {}",
        "Misi {} · {}" to "Mission {} · {}",
        "Par {} tick" to "Par {} ticks",
        "Tanpa par" to "No par",
        "Semua program berjalan offline di perangkat. Tidak ada koneksi internet." to
            "All programs run offline on the device. No internet connection needed.",
        "Daftar" to "List",
        "Info" to "Info",
        "Lihat hasil" to "View result",
        "Buka panduan lengkap" to "Open full guide",
        "Butuh referensi perintah dan sintaks? Buka panduan lengkap." to
            "Need the command and syntax reference? Open the full guide.",
        "Tick {} · Tangkap {} · Sampah {}" to "Ticks {} · Catch {} · Trash {}",
        "Lanjut ke misi berikutnya" to "Continue to the next mission",
        "Semua misi selesai" to "All missions complete",
        "Kembali ke Daftar" to "Back to List",
        "Petunjuk" to "Hint",
        "Petunjuk: {}" to "Hint: {}",
        "Panduan" to "Guide",
        "Menjalankan..." to "Running...",
        "Jalankan" to "Run",
        "Program berjalan, tetapi hasil tidak dapat dibaca kembali dari penyimpanan." to
            "The program ran, but the result could not be read back from storage.",
        "Program berjalan, tetapi hasil gagal disimpan: {}" to "The program ran, but the result failed to save: {}",
        "Gagal menjalankan program: {}" to "Failed to run the program: {}",
        "Kode Awal" to "Starter Code",
        "Kode memang sudah memakai contoh awal." to "The code already uses the starter example.",
        "Kode awal dimuat." to "Starter code loaded.",
        "Kode error" to "Code error",
        "Misi berhasil!" to "Mission complete!",
        "Target belum tercapai" to "Target not reached yet",
        "Tick {}" to "Ticks {}",
        "Sampah {}" to "Trash {}",
        "Cari solusi di panduan" to "Find the solution in the guide",
        "Jejak gerak" to "Movement trace",
        "Tekan Jalankan untuk melihat hasil. Kamu bisa mengubah kode sesukanya." to
            "Press Run to see the result. You can change the code however you like.",
        "baris {} · {}{} · tick {}" to "line {} · {}{} · tick {}",
        "Baris {} · {}" to "Line {} · {}",
        "Baris {}" to "Line {}",
        "Petak belum diperiksa" to "Tile not inspected yet",
        "Tanda ? = petak belum diperiksa. Pakai lihat() untuk membukanya, gratis tanpa tick." to
            "? = tile not inspected yet. Use lihat() to reveal it \u2014 free, no ticks.",
        "Peta Misi" to "Mission Map",
        "Studi Kasus" to "Case Study",
        "Lihat studi kasus" to "View the case study",
        "Simulasi" to "Simulation",
        "Posisi Akhir" to "Final Position",
        "MEMUAT" to "LOADING",
        "SIAP" to "READY",
        "MEMUTAR" to "PLAYING",
        "ERROR" to "ERROR",
        "BERHASIL" to "SUCCESS",
        "BELUM TERCAPAI" to "NOT REACHED",
        "{} × {} petak · {} tick" to "{} × {} tiles · {} ticks",
        "Memuat peta misi..." to "Loading mission map...",
        "Menyiapkan petak laut..." to "Preparing the sea tiles...",
        "Kapal mulai di (0, 0). Baris bawah = start." to "The ship starts at (0, 0). Bottom row = start.",
        "Memutar simulasi program... tekan Lewati untuk langsung ke hasil." to
            "Playing the program simulation... press Skip to jump to the result.",
        "Kapal berakhir di ({}, {}) · {} ikan tersisa." to "The ship ends at ({}, {}) · {} fish left.",
        "Bingkai oranye = kapal · Petak berisi ikan = tangkapan · Sepatu bot = sampah" to
            "Orange frame = ship · Tile with a fish = catch · Boot = trash",
        "Program panjang: animasi dipercepat. Tekan Lewati untuk langsung ke hasil." to
            "Long program: the animation is sped up. Press Skip to jump straight to the result.",
        "Lewati animasi" to "Skip animation",
        "Kapal di ({}, {})" to "Ship at ({}, {})",
        "Ikan {} tertangkap" to "Fish {} caught",
        "Sampah terangkat" to "Trash hauled up",
        "sampah" to "trash",
        "+1" to "+1",
        "kosong" to "empty",
        "Perintah" to "Commands",
        "Sintaks" to "Syntax",
        "Misi" to "Missions",
        "Error umum" to "Common errors",
        "Cara kerja papan" to "How the board works",
        "Hasil: {}" to "Result: {}",
        "CONTOH" to "EXAMPLE",
        "Sisipkan" to "Insert",
        "Belum didukung" to "Not supported yet",
        "SEDANG DIBUKA" to "CURRENTLY OPEN",
        "Sisip cepat" to "Quick insert",
        "Pilih misi untuk membukanya. Draf kode tiap misi tetap tersimpan." to
            "Pick a mission to open it. Each mission keeps its own code draft.",

        // Adegan memancing (deskripsi aksesibilitas)
        "Nelayan di kapal memegang joran, kail berumpan siap dilempar" to
            "Fisherman on the boat holds a rod, baited hook ready to cast",
        "Nelayan di dermaga memegang joran, kail berumpan siap dilempar" to
            "Fisherman on the pier holds a rod, baited hook ready to cast",
        "Penjala di perahu cadik menggenggam jala, siap melempar" to
            "Net fisher on the outrigger boat grips the net, ready to throw",
        "Penyelam memegang senapan tombak dan mengintai ikan" to
            "Diver holds a speargun and watches for fish",
        "Nelayan es memegang joran pendek di tepi lubang es" to
            "Ice fisher holds a short rod at the edge of the ice hole",
        "Bubu terpasang di dasar laut dengan pelampung penanda" to
            "Trap sits on the seabed with a marker buoy",
        "Pukat tergantung di derek kapal yang bertahan di tengah badai" to
            "Trawl hangs from the boat's winch, holding on through the storm",
        "Penyelam membidik dan menembakkan tombak ke arah ikan" to
            "Diver aims and fires the spear at the fish",
        "Kail berumpan diturunkan ke dalam lubang es" to "The baited hook is lowered into the ice hole",
        "Tali bubu mulai ditarik dari dasar laut" to "The trap rope starts to pull up from the seabed",
        "Jala dilempar berputar dan mengembang di atas air" to "The net spins and spreads above the water",
        "Pukat diturunkan dari derek ke laut" to "The trawl is lowered from the winch into the sea",
        "Joran dilecutkan, kail berumpan dan pelampung mendarat di air" to
            "The rod snaps forward, baited hook and float land on the water",
        "Tombak mengenai ikan dan ditarik kembali dengan tali" to
            "The spear hits the fish and is pulled back on its line",
        "Ikan ditarik keluar dari lubang es" to "The fish is pulled out of the ice hole",
        "Bubu terangkat ke dek dan ikan berhasil ditangkap" to
            "The trap lifts onto the deck and the fish is caught",
        "Jala menutup dan ikan berhasil diangkat ke perahu" to
            "The net closes and the fish is lifted into the boat",
        "Pukat penuh ikan dihela naik dan diayun ke dek" to
            "The trawl full of fish is hauled up and swung onto the deck",
        "Ikan menyambar umpan lalu ditarik ke atas" to "The fish strikes the bait and is reeled up",
        "Tombak meleset dan ikan kabur" to "The spear misses and the fish escapes",
        "Kail terlepas dan ikan kabur di bawah es" to "The hook slips free and the fish escapes under the ice",
        "Bubu terangkat dan ikan lolos" to "The trap lifts up and the fish slips away",
        "Jala ditarik kosong, ikan lolos" to "The net comes up empty, the fish escapes",
        "Pukat terangkat kosong, ikan lolos" to "The trawl comes up empty, the fish escapes",
        "Tali pancing putus dan ikan kabur membawa kail" to
            "The line snaps and the fish escapes with the hook",
        "Pukat" to "Trawl",
        "Bubu" to "Trap",
        "Jala" to "Net",
        "Ikan tertangkap" to "Fish caught",
        "Salah" to "Wrong",
        "Salah:" to "Wrong:",
        "Bintang terisi" to "Filled star",
        "Bintang kosong" to "Empty star",
        "Umpan terisi" to "Filled bait slot",
        "Umpan kosong" to "Empty bait slot",
        "Lewati animasi pembuka" to "Skip intro animation",

        // Pemuat aset
        "Menyiapkan perairan..." to "Preparing the waters...",
        "Siap berlayar!" to "Ready to sail!",
        "Mempertajam gambar ikan..." to "Sharpening fish artwork...",
        "Menyiapkan peta..." to "Preparing maps...",
        "Memuat ilustrasi petualangan..." to "Loading adventure artwork...",
        "Menyiapkan latar laut..." to "Preparing the sea backdrop...",
        "Menyiapkan koleksi ikan..." to "Preparing the fish collection...",
        "Memuat lencana pencapaian..." to "Loading achievement badges...",
        "Menyiapkan antarmuka..." to "Preparing the interface...",
        "Menyiapkan album ikan..." to "Preparing the fish album...",
        "Menyiapkan halaman utama..." to "Preparing the home screen...",
        "Menyiapkan data permainan..." to "Preparing game data...",

        // Gerbang Mode Sandbox dan pertanyaan pengalaman Python
        "Mode Sandbox" to "Sandbox Mode",
        "Mode Sandbox masih terkunci" to "Sandbox Mode is still locked",
        "Selesaikan {} stage belajar dulu supaya kamu sudah mengenal variabel, tipe data, dan operator sebelum menulis program sendiri." to
            "Finish {} Learn stages first so you know variables, data types, and operators before writing your own programs.",
        "Kurang {} stage lagi." to "{} more stages to go.",
        "Syarat sudah terpenuhi." to "Requirement met.",
        "Ke Mode Belajar" to "Go to Learn Mode",
        "Saya sudah bisa Python" to "I already know Python",
        "Membuka Sandbox lebih awal tetap bisa dilakukan kapan saja." to
            "You can still open Sandbox early at any time.",
        "Buka Mode Sandbox?" to "Open Sandbox Mode?",
        "Mode Sandbox membebaskanmu menulis program Python sendiri. Pastikan kamu sudah paham variabel dan tipe data agar tidak bingung." to
            "Sandbox Mode lets you write your own Python programs. Make sure you understand variables and data types first.",
        "Ya, buka" to "Yes, open",
        "Selesai {} dari {} stage belajar" to "{} of {} Learn stages completed",
        "Lihat syarat Mode Sandbox" to "View Sandbox Mode requirements",
        "Mode Sandbox terbuka!" to "Sandbox Mode unlocked!",
        "Kamu sudah menyelesaikan {} stage belajar. Sekarang kamu bisa menulis program Python sendiri di tab Expert." to
            "You finished {} Learn stages. Now you can write your own Python programs in the Expert tab.",
        "Coba Sandbox" to "Try Sandbox",
        "Jawaban ini menentukan kapan Mode Sandbox terbuka." to
            "This answer decides when Sandbox Mode opens.",
        "Baru belajar" to "Just learning",
        "Sudah bisa" to "Already know",
        "Sandbox terbuka. Kamu bisa langsung menulis program." to
            "Sandbox is open. You can start writing programs right away.",
        "Terkunci · {} dari {} stage belajar selesai." to
            "Locked · {} of {} Learn stages completed.",
        "Apakah kamu baru belajar Python?" to "Are you new to Python?",
        "Jawabanmu menentukan kapan Mode Sandbox terbuka. Bisa diubah nanti di Pengaturan." to
            "Your answer decides when Sandbox Mode opens. You can change it later in Settings.",
        "Aku baru di Python" to "I'm new to Python",
        "Mulai dari dasar: Sandbox terbuka setelah {} stage kuis." to
            "Start from the basics: Sandbox opens after {} quiz stages.",
        "Aku sudah bisa Python" to "I already know Python",
        "Mode Sandbox langsung terbuka untukmu." to "Sandbox Mode opens right away for you.",

        // Sisa label kecil
        "Umpan" to "Bait",
        "Stage" to "Stage",
        "boss" to "boss",
        "Output: {}" to "Output: {}",
        "{} umpan emas" to "{} golden bait",
        "…" to "…",
        "Semua" to "All",
        "SOAL" to "QUESTION",
        "KODE · PYTHON" to "CODE · PYTHON",
        "Lanjutkan Kuis · soal {} dari {}" to "Continue quiz · question {} of {}",

        // Ekonomi, kantong, akuarium lapar, dan Toko
        "Toko" to "Shop",
        "Toko Pelabuhan" to "Harbor Shop",
        "Beli Pakan" to "Buy Feed",
        "Jual Ikan" to "Sell Fish",
        "Buka Toko" to "Open Shop",
        "Kantong: {} koin · {} pakan standar" to "Pouch: {} coins · {} standard feed",
        "Kantong: {} koin · {} pakan standar · {} pakan premium" to
            "Pouch: {} coins · {} standard feed · {} premium feed",
        "Seekor ikan mati" to "A fish died",
        "{} ikan mati" to "{} fish died",
        "• {} mati kelaparan" to "• {} starved to death",
        "• {} ({}) mati kelaparan" to "• {} ({}) starved to death",
        "Beri makan ikan secara rutin sebelum kenyangnya habis, atau beli pakan di Toko." to
            "Feed fish regularly before their fullness runs out, or buy feed at the Shop.",
        "Pakan Standar" to "Standard Feed",
        "Pakan Premium" to "Premium Feed",
        "Pelet biasa. Menambah 50% kenyang." to "Regular pellets. Adds 50% fullness.",
        "Pelet bergizi. Mengenyangkan penuh." to "Nutritious pellets. Fills fullness completely.",
        "Pakan gratis" to "Free feed",
        "Lulus stage untuk pertama kali: +2 Pakan Standar." to
            "Clear a stage for the first time: +2 Standard Feed.",
        "Kalahkan stage boss untuk pertama kali: +3 Pakan Standar dan +1 Pakan Premium." to
            "Defeat a boss stage for the first time: +3 Standard Feed and +1 Premium Feed.",
        "Misi Sandbox pertama kali berhasil: +1 Pakan Standar." to
            "Complete a Sandbox mission for the first time: +1 Standard Feed.",
        "Klaim tantangan harian: +2 Pakan Standar." to
            "Claim the daily challenge: +2 Standard Feed.",
        "Beli pakan untuk akuarium atau jual ikan dari koleksimu." to
            "Buy feed for your aquarium or sell fish from your collection.",
        "Pedagang pelabuhan menyodorkan koin di depan lapak ikan" to
            "Harbor merchant offering coins in front of a fish stall",
        "Kamu punya: {}" to "You have: {}",
        "{} koin / butir" to "{} coins each",
        "+{}% kenyang" to "+{}% fullness",
        "Beli 1" to "Buy 1",
        "Beli 5" to "Buy 5",
        "Koin belum cukup. Jual ikan di tab Jual Ikan." to
            "Not enough coins. Sell fish in the Sell Fish tab.",
        "{} ×{} dibeli." to "Bought {} ×{}.",
        "Pakan tidak tersedia." to "Feed not available.",
        "Harga pasar hari ini" to "Today's market prices",
        "Harga berubah tiap hari. Ikan yang sedang dipajang tidak ikut dijual." to
            "Prices change daily. Fish on display in the aquarium are not sold.",
        "{} koin" to "{} coins",
        "Harga naik" to "Price up",
        "Harga turun" to "Price down",
        "Jual semua duplikat ({} ekor · {} koin)" to "Sell all duplicates ({} fish · {} coins)",
        "Satu ekor tiap jenis tetap disimpan. Ikan yang dipajang di akuarium tidak ikut dijual." to
            "One fish of each species is kept. Fish on display in the aquarium are not sold.",
        "Belum ada ikan untuk dijual" to "No fish to sell yet",
        "Tangkap ikan di stage atau Sandbox, lalu jual duplikatnya di sini." to
            "Catch fish in stages or Sandbox, then sell the duplicates here.",
        "Stok {} · {} di akuarium" to "Stock {} · {} in aquarium",
        "{} koin / ekor" to "{} coins each",
        "Jual 1" to "Sell 1",
        "Semua ({})" to "All ({})",
        "Dipajang" to "On display",
        "Jual" to "Sell",
        "Jual Semua" to "Sell All",
        "Jual di Toko" to "Sell at Shop",
        "Jual ikan?" to "Sell fish?",
        "Jual duplikat?" to "Sell duplicates?",
        "{} tergolong ikan {}. Penjualan tidak bisa dibatalkan." to
            "{} is an {} fish. This sale cannot be undone.",
        "Ini ekor terakhir {}. Ikan tetap tercatat di koleksi, tetapi stoknya menjadi 0." to
            "This is the last {}. The fish stays recorded in the collection, but its stock becomes 0.",
        "{} ekor duplikat akan dijual ({} koin). Satu ekor tiap jenis tetap disimpan, dan ikan yang dipajang tidak ikut dijual." to
            "{} duplicate fish will be sold ({} coins). One fish of each species is kept, and fish on display are not sold.",
        "Terjual {} ekor, +{} koin" to "Sold {} fish, +{} coins",
        "Sehat" to "Healthy",
        "Lapar" to "Hungry",
        "Lemas" to "Weak",
        "Sekarat" to "Critical",
        "Mati" to "Dead",
        "· Lapar" to "· Hungry",
        "· Lemas" to "· Weak",
        "· Sekarat" to "· Critical",
        "{} diberi makan." to "{} fed.",
        "{} ikan diberi makan." to "{} fish fed.",
        "Ikan sudah kenyang." to "The fish is already full.",
        "Semua ikan sudah kenyang." to "All fish are already full.",
        "Pakan habis. Dapatkan dari stage atau beli di Toko." to
            "Out of feed. Get some from stages or buy at the Shop.",
        "Ikan tidak ditemukan di akuarium." to "Fish not found in the aquarium.",
        "Jumlah ×{} · {} kg" to "Amount ×{} · {} kg",
        "Kenyang {}% · {}" to "Fullness {}% · {}",
        "Mati dalam ±{} hari {} jam" to "Dies in ±{} days {} hours",
        "Pakan Standar (×{})" to "Standard Feed (×{})",
        "Pakan Premium (×{})" to "Premium Feed (×{})",
        "{} ikan lapar" to "{} hungry fish",
        "Selesai! Klaim 1 umpan emas dan 2 pakan." to "Done! Claim 1 golden bait and 2 feed.",
        "Peta ▾" to "Map ▾",
        "▴  Sembunyikan" to "▴  Hide",
        "+{} Pakan Standar" to "+{} Standard Feed",
        "+{} Pakan Premium" to "+{} Premium Feed",

        // Laporan ikan mati, karantina, dan pengingat pakan
        "Ketuk untuk melihat laporan lengkap di Akuarium." to
            "Tap to see the full report in the Aquarium.",
        "Mati kelaparan {}" to "Starved to death {}",
        "Boleh ditambahkan lagi mulai {}" to "Can be added again from {}",
        "Ikan dikeluarkan dari akuarium, tetapi stoknya tetap tersimpan di Koleksi. Spesies yang sama baru bisa ditambahkan lagi setelah masa karantina berakhir." to
            "The fish was removed from the aquarium, but its stock is still kept in the Collection. The same species can only be added again after the quarantine period ends.",
        "Spesies ini dikarantina sampai {}. Boleh ditambahkan lagi dalam {}." to
            "This species is quarantined until {}. It can be added again in {}.",
        "Ikan ini baru mati. Tunggu sampai {} untuk menambahkannya lagi." to
            "This fish just died. Wait until {} to add it again.",
        "Ikan ini baru mati dan masih dalam masa karantina." to
            "This fish just died and is still in quarantine.",
        "Spesies ini sedang dikarantina setelah ikan mati." to
            "This species is in quarantine after a fish died.",
        "Notifikasi" to "Notifications",
        "Kirim pengingat sekali sehari pukul 09.00 bila ada ikan lapar di akuarium." to
            "Send a daily reminder at 09:00 when there are hungry fish in the aquarium.",
        "Pengingat pakan" to "Feeding reminder",
        "Izin notifikasi belum aktif. Pengingat tidak akan tampil sampai notifikasi diizinkan." to
            "Notification permission is not active. Reminders will not appear until notifications are allowed.",
        "Buka pengaturan notifikasi" to "Open notification settings",
        "Izin notifikasi diperlukan" to "Notification permission needed",
        "Pengingat pakan membutuhkan izin notifikasi. Aktifkan notifikasi untuk CodeFishing di pengaturan sistem." to
            "Feeding reminders require notification permission. Enable notifications for CodeFishing in system settings.",
        "Nanti" to "Later",
        "Pengingat untuk memberi makan ikan di akuarium." to
            "Reminder to feed the fish in your aquarium.",
        "Seekor ikan di akuarium lapar. Buka CodeFishing untuk memberi makan." to
            "A fish in the aquarium is hungry. Open CodeFishing to feed it.",
        "{} ikan di akuarium lapar. Buka CodeFishing untuk memberi makan." to
            "{} fish in the aquarium are hungry. Open CodeFishing to feed them.",
        "Waktunya memberi makan ikan" to "Time to feed the fish",
        "Mode hemat daya" to "Power saving mode",
        "Mode hemat daya sedang aktif." to "Power saving mode is currently active.",
        "CodeFishing sudah dikecualikan dari optimasi baterai. Pengingat tetap berjalan saat mode hemat daya." to
            "CodeFishing is already excluded from battery optimization. Reminders keep running in power saving mode.",
        "Agar pengingat tidak tertunda saat mode hemat daya, kecualikan CodeFishing dari optimasi baterai." to
            "So reminders are not delayed in power saving mode, exclude CodeFishing from battery optimization.",
        "Kecualikan dari optimasi baterai" to "Exclude from battery optimization",
        "Buka pengaturan baterai" to "Open battery settings",
    )
}
