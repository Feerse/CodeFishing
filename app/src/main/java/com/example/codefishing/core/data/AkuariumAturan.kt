package com.example.codefishing.core.data

import com.example.codefishing.core.db.KoleksiLengkapView

/** Kapasitas akuarium: maksimal 10 ekor ikan. */
const val KAPASITAS_AKUARIUM = 10

/**
 * Satu ekor ikan yang dipajang di akuarium. [slotId] adalah identitas barisnya di database.
 * [kenyangPoin] adalah tingkat kenyang saat dicatat pada [kenyangWaktu]; nilai saat ini dihitung dari
 * waktu yang berlalu lewat [kenyang] dan [status] (tidak perlu proses latar).
 */
data class IkanAkuarium(
    val slotId: Long,
    val ikan: KoleksiLengkapView,
    val nama: String?,
    val kenyangPoin: Int = KENYANG_MAKS,
    val kenyangWaktu: Long = 0L,
) {
    fun kenyang(sekarang: Long): Int = kenyangSekarang(kenyangPoin, kenyangWaktu, sekarang)
    fun status(sekarang: Long): StatusIkan = statusIkan(kenyangPoin, kenyangWaktu, sekarang)
}

// ---------------------------------------------------------------------------------------------
// Kelaparan. Tiap ikan punya tingkat kenyang 0..100 yang turun seiring waktu nyata. Tingkat
// kenyang disimpan sebagai (poin, waktu dicatat) sehingga cukup dihitung saat dibutuhkan.
//
//   Kenyang   >= 40      sehat
//   Lapar     15..39     perlu diberi makan
//   Kelaparan 1..14      lemas (tampilan memudar)
//   Sekarat   0          kenyang habis; masih bisa diselamatkan selama masa tenggang
//   Mati      0 + 24 jam ikan keluar dari akuarium, tetapi stok koleksi tetap tersimpan dan
//            ikan tidak bisa ditambahkan kembali selama masa karantina
//
// Dari kenyang penuh sampai habis butuh 72 jam, ditambah 24 jam tenggang: ikan mati paling cepat
// 4 hari setelah terakhir diberi makan penuh. Setelah mati, karantina 24 jam lagi sebelum ikan
// yang sama boleh dipajang kembali di akuarium.
// ---------------------------------------------------------------------------------------------

const val KENYANG_MAKS = 100
const val JAM_PENUH_KE_KOSONG = 72
const val JAM_TENGGANG = 24

/** Lama ikan yang mati tidak bisa ditambahkan kembali ke akuarium. */
const val JAM_KARANTINA_MATI = 24

const val BATAS_KENYANG = 40
const val BATAS_LAPAR = 15

/** Ikan yang kenyangnya sudah di atas batas ini menolak makan lagi (mencegah pakan terbuang). */
const val BATAS_MAU_MAKAN = 90

private const val MS_PER_JAM = 3_600_000L

/** Lama (ms) kenyang turun satu poin. */
const val MS_PER_POIN_KENYANG: Long = JAM_PENUH_KE_KOSONG * MS_PER_JAM / KENYANG_MAKS

/** Lama (ms) karantina ikan mati sebelum boleh ditambahkan lagi ke akuarium. */
const val MS_KARANTINA_MATI: Long = JAM_KARANTINA_MATI * MS_PER_JAM

enum class StatusIkan { Kenyang, Lapar, Kelaparan, Sekarat, Mati }

/** Tingkat kenyang saat [sekarang] untuk ikan yang kenyangnya [poin] pada waktu [dicatatPada]. */
fun kenyangSekarang(poin: Int, dicatatPada: Long, sekarang: Long): Int {
    val lewat = (sekarang - dicatatPada).coerceAtLeast(0L)
    return (poin - (lewat / MS_PER_POIN_KENYANG).toInt()).coerceIn(0, KENYANG_MAKS)
}

/** Saat kenyang mencapai nol. */
fun waktuKenyangHabis(poin: Int, dicatatPada: Long): Long = dicatatPada + poin.coerceAtLeast(0) * MS_PER_POIN_KENYANG

/** Saat ikan mati bila tidak diberi makan. */
fun waktuMati(poin: Int, dicatatPada: Long): Long =
    waktuKenyangHabis(poin, dicatatPada) + JAM_TENGGANG * MS_PER_JAM

fun statusIkan(poin: Int, dicatatPada: Long, sekarang: Long): StatusIkan {
    if (sekarang >= waktuMati(poin, dicatatPada)) return StatusIkan.Mati
    val k = kenyangSekarang(poin, dicatatPada, sekarang)
    return when {
        k >= BATAS_KENYANG -> StatusIkan.Kenyang
        k >= BATAS_LAPAR -> StatusIkan.Lapar
        k > 0 -> StatusIkan.Kelaparan
        else -> StatusIkan.Sekarat
    }
}

/** Sisa waktu (ms) sebelum ikan mati bila tidak diberi makan; 0 jika sudah lewat. */
fun sisaHidupMs(poin: Int, dicatatPada: Long, sekarang: Long): Long =
    (waktuMati(poin, dicatatPada) - sekarang).coerceAtLeast(0L)

fun bolehMakan(kenyang: Int): Boolean = kenyang < BATAS_MAU_MAKAN

/** Poin kenyang baru setelah makan: tidak pernah lebih dari penuh. */
fun poinSetelahMakan(kenyang: Int, tambah: Int): Int = (kenyang + tambah).coerceIn(0, KENYANG_MAKS)

/**
 * Rencana "Beri Makan Semua": ikan yang masih mau makan, paling lapar dulu, sebanyak [stok] pakan
 * (satu pakan per ekor). Mengembalikan daftar slotId yang akan diberi makan.
 */
fun rencanaMakanSemua(kenyangPerSlot: List<Pair<Long, Int>>, stok: Int): List<Long> =
    kenyangPerSlot
        .filter { (_, k) -> bolehMakan(k) }
        .sortedBy { (_, k) -> k }
        .take(stok.coerceAtLeast(0))
        .map { (slot, _) -> slot }

/** Hasil percobaan menambah ikan dari koleksi ke akuarium. */
enum class HasilTambahAkuarium {
    Berhasil,
    Penuh,
    StokHabis,
    TidakDimiliki,

    /** Spesies ini baru saja mati dan masih dalam masa karantina. */
    Karantina,
}

/** Apakah ikan masih dalam masa karantina setelah mati pada waktu [sekarang]? */
fun sedangKarantina(karantinaSampai: Long?, sekarang: Long): Boolean =
    karantinaSampai != null && sekarang < karantinaSampai

/**
 * Cek apakah masih boleh menambah satu ekor dari spesies ini.
 * Kapasitas penuh didahulukan sebelum karantina dan stok spesies habis.
 */
fun cekTambahAkuarium(
    jumlahDiAkuarium: Int,
    stokKoleksi: Int,
    totalDiAkuarium: Int,
    kapasitas: Int = KAPASITAS_AKUARIUM,
    karantinaSampai: Long? = null,
    sekarang: Long = 0L,
): HasilTambahAkuarium = when {
    totalDiAkuarium >= kapasitas -> HasilTambahAkuarium.Penuh
    sedangKarantina(karantinaSampai, sekarang) -> HasilTambahAkuarium.Karantina
    jumlahDiAkuarium >= stokKoleksi.coerceAtLeast(0) -> HasilTambahAkuarium.StokHabis
    else -> HasilTambahAkuarium.Berhasil
}

/**
 * Bagi [total] ikan ke beberapa baris merata, maksimal [maksPerBaris] per baris.
 * Contoh 10 ikan, 3 per baris -> 3, 3, 2, 2.
 */
fun jumlahPerBaris(total: Int, maksPerBaris: Int = 3): List<Int> {
    if (total <= 0 || maksPerBaris <= 0) return emptyList()
    val baris = (total + maksPerBaris - 1) / maksPerBaris
    val dasar = total / baris
    val sisa = total % baris
    return List(baris) { r -> dasar + if (r < sisa) 1 else 0 }
}