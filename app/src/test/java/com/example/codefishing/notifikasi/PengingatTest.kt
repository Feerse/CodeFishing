package com.example.codefishing.notifikasi

import com.example.codefishing.core.data.BATAS_MAU_MAKAN
import com.example.codefishing.core.notifikasi.jadwalPengingatBerikutnya
import com.example.codefishing.core.notifikasi.jumlahIkanPerluDiingat
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class PengingatTest {
    private val zona = ZoneId.of("Asia/Jakarta")

    private fun waktu(
        tahun: Int,
        bulan: Int,
        hari: Int,
        jam: Int,
        menit: Int,
    ): Long = ZonedDateTime.of(tahun, bulan, hari, jam, menit, 0, 0, zona)
        .toInstant()
        .toEpochMilli()

    @Test
    fun jadwalHariIniBilaBelumPukulSembilan() {
        val sekarang = waktu(2026, 12, 23, 8, 0)
        assertEquals(
            waktu(2026, 12, 23, 9, 0),
            jadwalPengingatBerikutnya(sekarang, zona),
        )
    }

    @Test
    fun jadwalBesokTepatAtauSetelahPukulSembilan() {
        assertEquals(
            waktu(2026, 12, 24, 9, 0),
            jadwalPengingatBerikutnya(waktu(2026, 12, 23, 9, 0), zona),
        )
        assertEquals(
            waktu(2026, 12, 24, 9, 0),
            jadwalPengingatBerikutnya(waktu(2026, 12, 23, 9, 1), zona),
        )
    }

    @Test
    fun hanyaIkanHidupYangBelumKenyangYangDiingatkan() {
        val sekarang = 1_000_000_000L
        val jam = 3_600_000L
        val slots = listOf(
            100 to sekarang, // kenyang penuh, tidak perlu diingatkan
            85 to sekarang, // lapar, diingatkan
            BATAS_MAU_MAKAN to sekarang, // tepat di batas, menolak makan
            0 to sekarang, // sekarat, masih hidup dan lapar
            0 to sekarang - 200 * jam, // sudah mati, diabaikan
        )
        assertEquals(2, jumlahIkanPerluDiingat(slots, sekarang))
    }

    @Test
    fun akuariumTanpaIkanTidakDiingatkan() {
        assertEquals(0, jumlahIkanPerluDiingat(emptyList(), 1_000_000_000L))
    }
}
