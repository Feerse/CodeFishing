package com.example.codefishing.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Palet "Oceanic Deep Dive" (mode gelap)
val Primary = Color(0xFFF26A2E)      // oranye: aksi utama
val Secondary = Color(0xFF133C4F)    // biru laut: permukaan kartu
val Tertiary = Color(0xFF5FD3A0)     // hijau: berhasil
val Neutral = Color(0xFF0C2B3A)      // biru tua: latar
val OnDark = Color(0xFFF4F8F9)
val OnDarkMuted = Color(0xFF9DB5BF)
val ErrorRed = Color(0xFFFF6B81)

// Palet "Dermaga Pagi" (mode terang): kertas hangat, kartu putih, tinta biru laut.
// Dibuat sebagai wajah siang dari palet gelap, bukan inversi: aksen aksi tetap koral yang sama
// (#F26A2E) tetapi teks di atasnya memakai tinta gelap, sedangkan koral pekat dipakai untuk
// teks/ikon aksen agar tetap lolos kontras 4,5:1 di atas kertas.
val PrimaryLight = Color(0xFFB23A0A)   // koral tinta: teks & ikon aksen (6,0:1 di atas putih)
val OnPrimaryLight = Color(0xFFFFFFFF)
val AksiLight = Color(0xFFF26A2E)      // isi tombol utama, sama dengan koral tema gelap
val DiAksiLight = Color(0xFF06212B)    // teks di atas koral (5,5:1)
val SecondaryLight = Color(0xFF0E5568)
val TertiaryLight = Color(0xFF0F7A57)
val NeutralLight = Color(0xFFFDF7EC)   // kertas hangat
val OnLight = Color(0xFF0C2B3A)
val OnLightMuted = Color(0xFF4E6B74)

// Warna kelangkaan ikan (mode gelap)
val RarityCommon = Color(0xFFB7C2C6)
val RarityRare = Color(0xFF6EA8FF)
val RarityEpic = Color(0xFFB18CFF)
val RarityLegend = Color(0xFFFFD166)
val RarityMythic = Color(0xFFFF6B81)

/**
 * Token warna semantik untuk bagian aplikasi yang tidak tercakup
 * MaterialTheme (gradien latar, kartu status, kode, peta, akuarium).
 */
@Immutable
data class WarnaCodeFishing(
    val gelap: Boolean,
    /** Warna isi tombol utama. Tema terang tetap memakai koral pekat, teksnya tinta gelap. */
    val aksi: Color,
    val diAksi: Color,
    /** Label stage yang masih terkunci di peta; dibuat terbaca, bukan sekadar diredupkan. */
    val petaTeksTerkunci: Color,
    /** Warna bayangan lembut kartu; tema gelap tidak memakai bayangan. */
    val bayangan: Color,
    val latarAtas: Color,
    val latarBawah: Color,
    val kartu: Color,
    val kartuTinggi: Color,
    val kartuLembut: Color,
    val garis: Color,
    val suksesLatar: Color,
    val suksesTeks: Color,
    val peringatanLatar: Color,
    val peringatanTeks: Color,
    val bahayaLatar: Color,
    val bahayaTeks: Color,
    val kodeLatar: Color,
    val kodeTeks: Color,
    val kodeKataKunci: Color,
    val kodeKomentar: Color,
    val petaLatar: Color,
    val petaLatarBawah: Color,
    val petaTeks: Color,
    val petaTeksRedup: Color,
    val petaChipLatar: Color,
    val petaLabelLatar: Color,
    val petaGaris: Color,
    val petaNomorTeks: Color,
    val akuariumAtas: Color,
    val akuariumBawah: Color,
    val ombak: Color,
    val teksDiAdegan: Color,
    val teksDiAdeganRedup: Color,
    val rarityBiasa: Color,
    val rarityLangka: Color,
    val rarityEpik: Color,
    val rarityLegenda: Color,
    val rarityMitos: Color,
)

val WarnaGelap = WarnaCodeFishing(
    gelap = true,
    aksi = Primary,
    diAksi = Color(0xFF06212B),
    petaTeksTerkunci = Color(0x8C9DB5BF),
    bayangan = Color(0x00000000),
    latarAtas = Color(0xFF0B2C3B),
    latarBawah = Color(0xFF071923),
    kartu = Secondary,
    kartuTinggi = Color(0xFF173F4E),
    kartuLembut = Color(0xFF123B4A),
    garis = Color(0x14FFFFFF),
    suksesLatar = Color(0xFF113D34),
    suksesTeks = Color(0xFF8BF0C7),
    peringatanLatar = Color(0xFF2A2A17),
    peringatanTeks = Color(0xFFFFD98A),
    bahayaLatar = Color(0xFF3C2327),
    bahayaTeks = Color(0xFFFFB3B3),
    kodeLatar = Color(0xFF071E29),
    kodeTeks = Color(0xFFE8F4F6),
    kodeKataKunci = Color(0xFFFFC46B),
    kodeKomentar = Color(0xFF7FB3C8),
    petaLatar = Color(0xFF071923),
    petaLatarBawah = Color(0xFF07171F),
    petaTeks = Color(0xFFE8F4F6),
    petaTeksRedup = Color(0xFF9DB5BF),
    petaChipLatar = Color(0xCC081B26),
    petaLabelLatar = Color(0xB3081B26),
    petaGaris = Color(0xFF8FB2B8),
    petaNomorTeks = Color(0xFFFFE7B0),
    akuariumAtas = Color(0xFF07212C),
    akuariumBawah = Color(0xFF041820),
    ombak = Color(0xFF7FC9E0),
    teksDiAdegan = Color(0xFFFFFFFF),
    teksDiAdeganRedup = Color(0xBFFFFFFF),
    rarityBiasa = RarityCommon,
    rarityLangka = RarityRare,
    rarityEpik = RarityEpic,
    rarityLegenda = RarityLegend,
    rarityMitos = RarityMythic,
)

val WarnaTerang = WarnaCodeFishing(
    gelap = false,
    aksi = AksiLight,
    diAksi = DiAksiLight,
    petaTeksTerkunci = Color(0xFF4E6672),
    bayangan = Color(0x240C2B3A),
    latarAtas = Color(0xFFFFF8ED),
    latarBawah = Color(0xFFF6E7CF),
    kartu = Color(0xFFFFFFFF),
    kartuTinggi = Color(0xFFFFFBF2),
    kartuLembut = Color(0xFFF5EAD8),
    garis = Color(0xFFE7D8BF),
    suksesLatar = Color(0xFFE4F4EB),
    suksesTeks = Color(0xFF0E6A48),
    peringatanLatar = Color(0xFFFFF2D0),
    peringatanTeks = Color(0xFF745000),
    bahayaLatar = Color(0xFFFCE7E4),
    bahayaTeks = Color(0xFFA32A34),
    kodeLatar = Color(0xFFF6ECD9),
    kodeTeks = Color(0xFF14333D),
    kodeKataKunci = Color(0xFFA64700),
    kodeKomentar = Color(0xFF4A6B75),
    petaLatar = Color(0xFFE3F2F8),
    petaLatarBawah = Color(0xFFCFE9F4),
    petaTeks = Color(0xFF0B3340),
    petaTeksRedup = Color(0xFF46626E),
    petaChipLatar = Color(0xF2FFF8EC),
    petaLabelLatar = Color(0xF2FFFFFF),
    petaGaris = Color(0xFF0B3C52), // rute di atas laut biru siang peta terang (dulu pudar 3.6:1)
    petaNomorTeks = Color(0xFF7A5300),
    akuariumAtas = Color(0xFFE4F4F8),
    akuariumBawah = Color(0xFFBCE4EF),
    ombak = Color(0xFF8FBEC8),
    teksDiAdegan = Color(0xFF0C2B3A),
    teksDiAdeganRedup = Color(0xB30C2B3A),
    rarityBiasa = Color(0xFF566A72),
    rarityLangka = Color(0xFF2C63C4),
    rarityEpik = Color(0xFF7444C9),
    rarityLegenda = Color(0xFF8A5B00),
    rarityMitos = Color(0xFFC42A44),
)
