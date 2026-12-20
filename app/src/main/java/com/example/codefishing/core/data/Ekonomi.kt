package com.example.codefishing.core.data

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Aturan ekonomi: koin, harga pakan, harga jual ikan, dan hadiah pakan.
 *
 * Koin HANYA didapat dengan menjual ikan ke pedagang (ikan apa pun, duplikat atau bukan, selama tidak
 * sedang dipajang di akuarium). Pakan didapat dari menyelesaikan stage, misi sandbox, tantangan harian,
 * atau dibeli di toko dengan koin. Semua angka ada di sini supaya mudah disetel dan dites.
 */
object Ekonomi {
    const val ITEM_PAKAN_STANDAR = "pakan_standar"
    const val ITEM_PAKAN_PREMIUM = "pakan_premium"

    /** Pakan standar yang diterima pemain baru (dan pemain lama saat migrasi) agar akuarium tidak langsung lapar. */
    const val PAKAN_AWAL = 5

    /** Hadiah pakan standar saat klaim tantangan harian. */
    const val HADIAH_HARIAN_PAKAN = 2

    data class ItemPakan(
        val id: String,
        val nama: String,
        val deskripsi: String,
        val harga: Int,
        /** Poin kenyang yang ditambahkan (maks 100). */
        val poinKenyang: Int,
    )

    val PAKAN: List<ItemPakan> = listOf(
        ItemPakan(
            ITEM_PAKAN_STANDAR, "Pakan Standar",
            "Pelet biasa. Menambah 50% kenyang.", harga = 8, poinKenyang = 50,
        ),
        ItemPakan(
            ITEM_PAKAN_PREMIUM, "Pakan Premium",
            "Pelet bergizi. Mengenyangkan penuh.", harga = 25, poinKenyang = 100,
        ),
    )

    fun pakan(id: String): ItemPakan? = PAKAN.firstOrNull { it.id == id }

    private val HARGA_DASAR = mapOf(
        "biasa" to 10,
        "langka" to 30,
        "epik" to 80,
        "legenda" to 200,
        "mitos" to 500,
    )

    /** Harga dasar per ekor menurut kelangkaan (sebelum fluktuasi pasar harian). */
    fun hargaDasar(tier: String): Int = HARGA_DASAR[tier] ?: HARGA_DASAR.getValue("biasa")

    /**
     * Pengali harga pasar untuk [tier] pada hari [hariEpoch] (LocalDate.toEpochDay()). Deterministik:
     * semua orang melihat harga yang sama di hari yang sama, dan berubah tiap hari antara 0,85x dan 1,25x.
     */
    fun pengaliPasar(tier: String, hariEpoch: Long): Double {
        val acak = Math.floorMod(tier.hashCode().toLong() * 1_000_003L + hariEpoch * 7_919L, 9L)
        return 0.85 + 0.05 * acak
    }

    /** Harga jual satu ekor pada hari tertentu (minimal 1 koin). */
    fun hargaJual(tier: String, hariEpoch: Long): Int =
        (hargaDasar(tier) * pengaliPasar(tier, hariEpoch)).roundToInt().coerceAtLeast(1)

    /** Berapa ekor yang boleh dijual: stok dikurangi yang sedang dipajang di akuarium. */
    fun bisaDijual(stok: Int, diAkuarium: Int): Int = (stok - diAkuarium).coerceAtLeast(0)

    /** Jumlah duplikat yang bisa dijual dengan menyisakan satu ekor (atau yang dipajang jika lebih banyak). */
    fun duplikatDijual(stok: Int, diAkuarium: Int): Int = (stok - max(diAkuarium, 1)).coerceAtLeast(0)

    data class Hadiah(val standar: Int, val premium: Int) {
        val kosong: Boolean get() = standar == 0 && premium == 0
    }

    /** Hadiah pakan menyelesaikan stage. Hanya saat pertama kali lulus agar tidak bisa diulang-ulang. */
    fun hadiahStage(boss: Boolean, pertamaKali: Boolean): Hadiah = when {
        !pertamaKali -> Hadiah(0, 0)
        boss -> Hadiah(standar = 3, premium = 1)
        else -> Hadiah(standar = 2, premium = 0)
    }

    /** Hadiah pakan misi sandbox, hanya saat pertama kali misi itu berhasil. */
    fun hadiahMisi(pertamaKali: Boolean): Hadiah = if (pertamaKali) Hadiah(1, 0) else Hadiah(0, 0)
}
