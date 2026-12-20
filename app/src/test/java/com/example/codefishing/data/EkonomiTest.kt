package com.example.codefishing.data

import com.example.codefishing.core.data.Ekonomi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EkonomiTest {
    private val tier = listOf("biasa", "langka", "epik", "legenda", "mitos")

    @Test
    fun hargaDasarNaikSesuaiKelangkaan() {
        val harga = tier.map { Ekonomi.hargaDasar(it) }
        assertEquals(harga.sorted(), harga)
        assertEquals(harga.toSet().size, harga.size)
        assertEquals(10, Ekonomi.hargaDasar("biasa"))
        assertEquals(500, Ekonomi.hargaDasar("mitos"))
        assertEquals(10, Ekonomi.hargaDasar("tidak dikenal"))
    }

    @Test
    fun hargaPasarDeterministikDanDalamRentang() {
        for (t in tier) for (hari in 20_000L..20_060L) {
            val p = Ekonomi.pengaliPasar(t, hari)
            assertEquals(p, Ekonomi.pengaliPasar(t, hari), 0.0)
            assertTrue("$t $hari $p", p >= 0.85 - 1e-9 && p <= 1.25 + 1e-9)
            assertTrue(Ekonomi.hargaJual(t, hari) >= 1)
        }
    }

    @Test
    fun hargaPasarBerubahAntarHari() {
        for (t in tier) {
            val nilai = (20_000L..20_030L).map { Ekonomi.pengaliPasar(t, it) }.toSet()
            assertTrue("$t tidak pernah berubah", nilai.size > 3)
        }
    }

    @Test
    fun ikanLangkaSelaluLebihMahalDiSetiapHari() {
        for (hari in 20_000L..20_200L) {
            assertTrue(Ekonomi.hargaJual("mitos", hari) > Ekonomi.hargaJual("legenda", hari))
            assertTrue(Ekonomi.hargaJual("legenda", hari) > Ekonomi.hargaJual("epik", hari))
            assertTrue(Ekonomi.hargaJual("epik", hari) > Ekonomi.hargaJual("langka", hari))
            assertTrue(Ekonomi.hargaJual("langka", hari) > Ekonomi.hargaJual("biasa", hari))
        }
    }

    @Test
    fun ikanDiAkuariumTidakBisaDijual() {
        assertEquals(3, Ekonomi.bisaDijual(stok = 5, diAkuarium = 2))
        assertEquals(0, Ekonomi.bisaDijual(stok = 2, diAkuarium = 2))
        assertEquals(0, Ekonomi.bisaDijual(stok = 1, diAkuarium = 3))
        assertEquals(1, Ekonomi.bisaDijual(stok = 1, diAkuarium = 0))
    }

    @Test
    fun jualDuplikatMenyisakanSatuEkor() {
        assertEquals(4, Ekonomi.duplikatDijual(stok = 5, diAkuarium = 0))
        assertEquals(0, Ekonomi.duplikatDijual(stok = 1, diAkuarium = 0))
        assertEquals(1, Ekonomi.duplikatDijual(stok = 5, diAkuarium = 4))
        assertEquals(0, Ekonomi.duplikatDijual(stok = 4, diAkuarium = 4))
    }

    @Test
    fun hadiahPakanHanyaSaatPertamaKali() {
        assertTrue(Ekonomi.hadiahStage(boss = false, pertamaKali = false).kosong)
        assertTrue(Ekonomi.hadiahStage(boss = true, pertamaKali = false).kosong)
        assertEquals(2, Ekonomi.hadiahStage(boss = false, pertamaKali = true).standar)
        val boss = Ekonomi.hadiahStage(boss = true, pertamaKali = true)
        assertEquals(3, boss.standar)
        assertEquals(1, boss.premium)
        assertTrue(Ekonomi.hadiahMisi(pertamaKali = false).kosong)
        assertEquals(1, Ekonomi.hadiahMisi(pertamaKali = true).standar)
    }

    @Test
    fun daftarPakanLengkapDanPremiumLebihMahalTapiLebihKenyang() {
        val standar = Ekonomi.pakan(Ekonomi.ITEM_PAKAN_STANDAR)
        val premium = Ekonomi.pakan(Ekonomi.ITEM_PAKAN_PREMIUM)
        assertNotNull(standar)
        assertNotNull(premium)
        assertNull(Ekonomi.pakan("tidak_ada"))
        assertTrue(premium!!.harga > standar!!.harga)
        assertTrue(premium.poinKenyang > standar.poinKenyang)
        assertTrue(Ekonomi.PAKAN.all { it.harga > 0 && it.poinKenyang in 1..100 })
    }

    @Test
    fun menjualSatuIkanBiasaMembeliSekurangnyaSatuPakanStandar() {
        val terburuk = (20_000L..20_400L).minOf { Ekonomi.hargaJual("biasa", it) }
        assertTrue(terburuk >= Ekonomi.pakan(Ekonomi.ITEM_PAKAN_STANDAR)!!.harga)
    }
}
