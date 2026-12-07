package com.example.codefishing.frontend.panduan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Logika perpindahan halaman panduan diuji tanpa Android supaya batas akhir tidak pernah
 * menghasilkan indeks di luar daftar halaman (yang akan membuat overlay crash).
 */
class PanduanLangkahTest {

    @Test
    fun berikutnya_maju_satu_per_halaman() {
        assertEquals(1, PanduanLangkah.berikutnya(0, 5))
        assertEquals(4, PanduanLangkah.berikutnya(3, 5))
    }

    @Test
    fun berikutnya_tidak_pernah_melewati_halaman_terakhir() {
        assertEquals(4, PanduanLangkah.berikutnya(4, 5))
        assertEquals(4, PanduanLangkah.berikutnya(9, 5))
    }

    @Test
    fun selesai_hanya_pada_halaman_terakhir() {
        assertFalse(PanduanLangkah.selesai(0, 5))
        assertFalse(PanduanLangkah.selesai(3, 5))
        assertTrue(PanduanLangkah.selesai(4, 5))
    }

    @Test
    fun daftar_kosong_diperlakukan_sebagai_selesai() {
        assertEquals(0, PanduanLangkah.berikutnya(0, 0))
        assertTrue(PanduanLangkah.selesai(0, 0))
    }
}
