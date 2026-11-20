package com.example.codefishing

import androidx.compose.ui.unit.dp
import com.example.codefishing.frontend.TataLetakResponsif
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tata letak Kuis/Sandbox: satu susunan proporsional untuk semua HP, dengan isi yang dibatasi
 * lebarnya. Adegan dan papan harus selalu terlihat, termasuk di layar pendek dan saat keyboard
 * terbuka.
 */
class TataLetakResponsifTest {
    private val ukuranHp = listOf(
        320.dp to 568.dp,
        360.dp to 640.dp,
        360.dp to 800.dp,
        411.dp to 891.dp,
        480.dp to 800.dp,
        800.dp to 1280.dp,
    )

    @Test
    fun lebarIsiSelaluDibatasiDanDikurangiJarakTepi() {
        assertEquals(288.dp, TataLetakResponsif.lebarKonten(320.dp))
        assertEquals(328.dp, TataLetakResponsif.lebarKonten(360.dp))
        // Tablet melebar, tetapi kolom isi tetap 480 - 32 = 448 dp.
        assertEquals(448.dp, TataLetakResponsif.lebarKonten(800.dp))
        assertEquals(448.dp, TataLetakResponsif.lebarKonten(1280.dp))
    }

    @Test
    fun strukturKuisSamaDiSemuaHp() {
        ukuranHp.forEach { (lebar, tinggi) ->
            val tata = TataLetakResponsif.kuis(TataLetakResponsif.lebarKonten(lebar), tinggi)
            assertEquals(2, tata.kolomOpsi)
            assertEquals(16.dp, tata.pad)
        }
    }

    @Test
    fun adeganMengikutiLebarIsiDanTidakMelebihiEmpatPuluhPersenTinggi() {
        val tata = TataLetakResponsif.kuis(TataLetakResponsif.lebarKonten(360.dp), 560.dp)
        assertTrue(tata.tinggiAdegan > 0.dp)
        assertTrue(tata.tinggiAdegan <= 560.dp * 0.40f)
        assertTrue(tata.tinggiAdegan >= TataLetakResponsif.TINGGI_ADEGAN_MIN)
    }

    @Test
    fun adeganTetapTerlihatDiLayarPendek() {
        val tata = TataLetakResponsif.kuis(TataLetakResponsif.lebarKonten(320.dp), 200.dp)
        assertEquals(TataLetakResponsif.TINGGI_ADEGAN_MIN, tata.tinggiAdegan)
    }

    @Test
    fun papanMengikutiLebarIsiDanTetapTerlihat() {
        val tata = TataLetakResponsif.sandbox(TataLetakResponsif.lebarKonten(360.dp), 560.dp)
        assertTrue(tata.tinggiPapan >= TataLetakResponsif.TINGGI_PAPAN_MIN)
        assertTrue(tata.tinggiPapan <= 560.dp * 0.40f)
        assertEquals(TataLetakResponsif.TINGGI_EDITOR_MIN, tata.tinggiEditorMin)
        assertEquals(16.dp, tata.pad)
    }

    @Test
    fun papanMenyusutSaatKeyboardTerbuka() {
        val lebar = TataLetakResponsif.lebarKonten(360.dp)
        val biasa = TataLetakResponsif.sandbox(lebar, 560.dp, ime = false)
        val denganIme = TataLetakResponsif.sandbox(lebar, 300.dp, ime = true)
        assertTrue(denganIme.tinggiPapan < biasa.tinggiPapan)
        assertEquals(TataLetakResponsif.TINGGI_PAPAN_IME, denganIme.tinggiPapan)
        assertEquals(TataLetakResponsif.TINGGI_EDITOR_MIN_IME, denganIme.tinggiEditorMin)
        assertTrue(denganIme.gulir)
    }

    @Test
    fun editorBolehMenggulirHanyaSaatRuangPendek() {
        val lebar = TataLetakResponsif.lebarKonten(360.dp)
        assertTrue(TataLetakResponsif.sandbox(lebar, 480.dp).gulir)
        assertFalse(TataLetakResponsif.sandbox(lebar, 640.dp).gulir)
    }

    @Test
    fun tabletMemakaiAturanYangSamaDenganHp() {
        val hp = TataLetakResponsif.sandbox(TataLetakResponsif.lebarKonten(360.dp), 640.dp)
        val tablet = TataLetakResponsif.sandbox(TataLetakResponsif.lebarKonten(800.dp), 1280.dp)
        assertEquals(hp.tinggiEditorMin, tablet.tinggiEditorMin)
        assertEquals(hp.pad, tablet.pad)
        assertTrue(tablet.tinggiPapan <= 448.dp * 0.52f)
    }
}
