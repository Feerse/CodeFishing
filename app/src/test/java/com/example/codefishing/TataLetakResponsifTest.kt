package com.example.codefishing

import androidx.compose.ui.unit.dp
import com.example.codefishing.frontend.TataLetakResponsif
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tata letak Sandbox: isi dibatasi lebarnya, papan tetap penuh saat terlihat, dan papan
 * disembunyikan (bukan dikecilkan) saat keyboard terbuka.
 */
class TataLetakResponsifTest {
    @Test
    fun lebarIsiSelaluDibatasiDanDikurangiJarakTepi() {
        assertEquals(288.dp, TataLetakResponsif.lebarKonten(320.dp))
        assertEquals(328.dp, TataLetakResponsif.lebarKonten(360.dp))
        // Tablet melebar, tetapi kolom isi tetap 480 - 32 = 448 dp.
        assertEquals(448.dp, TataLetakResponsif.lebarKonten(800.dp))
        assertEquals(448.dp, TataLetakResponsif.lebarKonten(1280.dp))
    }

    @Test
    fun papanMengikutiLebarIsiDanTetapTerlihat() {
        val tata = TataLetakResponsif.sandbox(TataLetakResponsif.lebarKonten(360.dp), 560.dp)
        assertTrue(tata.tinggiPapan >= TataLetakResponsif.TINGGI_PAPAN_MIN)
        assertTrue(tata.tinggiPapan <= 560.dp * 0.40f)
        assertEquals(TataLetakResponsif.TINGGI_EDITOR_MIN, tata.tinggiEditorMin)
        assertEquals(16.dp, tata.pad)
        assertTrue(tata.tampilPapan)
    }

    @Test
    fun papanDisembunyikanSaatKeyboardTerbuka() {
        val lebar = TataLetakResponsif.lebarKonten(360.dp)
        val biasa = TataLetakResponsif.sandbox(lebar, 560.dp, ime = false)
        val denganIme = TataLetakResponsif.sandbox(lebar, 300.dp, ime = true)
        assertTrue(biasa.tampilPapan)
        assertFalse(denganIme.tampilPapan)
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
        assertTrue(tablet.tampilPapan)
    }
}
