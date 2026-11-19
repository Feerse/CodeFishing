package com.example.codefishing

import androidx.compose.ui.unit.dp
import com.example.codefishing.frontend.BentukLayar
import com.example.codefishing.frontend.TataLetakResponsif
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tata letak adaptif Kuis/Sandbox: memastikan adegan dan papan selalu dapat ruang yang wajar
 * di semua ukuran layar, termasuk layar pendek dan keyboard terbuka.
 */
class TataLetakResponsifTest {
    @Test
    fun kelompokLayar() {
        assertEquals(BentukLayar.SEDANG, TataLetakResponsif.bentuk(360.dp, 640.dp))
        assertEquals(BentukLayar.RINGKAS, TataLetakResponsif.bentuk(360.dp, 568.dp))
        // HP miring tetap dua kolom karena lebarnya cukup, walau tingginya pendek.
        assertEquals(BentukLayar.LEBAR, TataLetakResponsif.bentuk(851.dp, 393.dp))
        assertEquals(BentukLayar.LEBAR, TataLetakResponsif.bentuk(600.dp, 960.dp))
    }

    @Test
    fun kuisHpBiasaTetapSatuKolomDenganAdeganWajar() {
        val tata = TataLetakResponsif.kuis(360.dp, 640.dp)
        assertFalse(tata.duaKolom)
        assertEquals(2, tata.kolomOpsi)
        assertTrue(tata.tinggiAdegan >= 130.dp)
        assertTrue(tata.tinggiAdegan <= 190.dp)
    }

    @Test
    fun kuisLayarPendekMengecilTetapiTidakHilang() {
        val tata = TataLetakResponsif.kuis(320.dp, 520.dp)
        assertTrue(tata.ringkas)
        assertTrue(tata.tinggiAdegan >= TataLetakResponsif.TINGGI_ADEGAN_MIN)
        assertTrue(tata.tinggiAdegan <= 130.dp)
        assertEquals(10.dp, tata.pad)
    }

    @Test
    fun kuisTabletMenjadiDuaKolom() {
        val tata = TataLetakResponsif.kuis(800.dp, 1000.dp)
        assertTrue(tata.duaKolom)
        assertTrue(tata.tinggiAdegan <= TataLetakResponsif.TINGGI_ADEGAN_MAKS)
        assertEquals(2, tata.kolomOpsi)
    }

    @Test
    fun sandboxKeyboardMengecilkanPapan() {
        val biasa = TataLetakResponsif.sandbox(360.dp, 700.dp, ime = false)
        val denganIme = TataLetakResponsif.sandbox(360.dp, 700.dp, ime = true)
        assertTrue(denganIme.tinggiPapan < biasa.tinggiPapan)
        assertTrue(denganIme.tinggiPapan <= 88.dp)
        assertTrue(denganIme.tinggiEditorMin >= 100.dp)
    }

    @Test
    fun sandboxLayarKecilTetapMenyisakanEditor() {
        val tata = TataLetakResponsif.sandbox(320.dp, 520.dp)
        assertFalse(tata.duaKolom)
        assertTrue(tata.ringkas)
        assertTrue(tata.tinggiPapan <= 165.dp)
        assertTrue(tata.tinggiEditorMin >= 100.dp)
    }

    @Test
    fun sandboxTabletDuaKolom() {
        val tata = TataLetakResponsif.sandbox(800.dp, 1000.dp)
        assertTrue(tata.duaKolom)
        assertTrue(tata.tinggiPapan >= 220.dp)
        assertEquals(16.dp, tata.pad)
    }
}
